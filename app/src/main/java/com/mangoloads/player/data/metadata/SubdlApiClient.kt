package com.mangoloads.player.data.metadata

import android.content.Context
import android.net.Uri
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.zip.ZipInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal data class SubdlResult(
    val releaseName: String,
    val lang: String,
    val downloadUrl: String,
)

/**
 * Optional SubDL client with safe dl.subdl.com URL joining (no double slashes)
 * and automatic ZIP extraction for .srt / .ass / .vtt files.
 */
internal object SubdlApiClient {
    private const val TIMEOUT_MS = 12_000

    fun buildDownloadUrl(relativeUrl: String): String =
        "https://dl.subdl.com/" + relativeUrl.trimStart('/')

    suspend fun search(
        apiKey: String,
        imdbId: String,
        isTv: Boolean,
        season: Int? = null,
        episode: Int? = null,
        languages: String = "EN",
    ): List<SubdlResult> = withContext(Dispatchers.IO) {
        val key = apiKey.trim()
        if (key.isEmpty() || imdbId.isBlank()) return@withContext emptyList()
        val type = if (isTv) "tv" else "movie"
        val epParams = if (isTv && season != null && episode != null) {
            "&season_number=$season&episode_number=$episode"
        } else {
            ""
        }
        val urlStr = "https://api.subdl.com/api/v1/subtitles?api_key=${URLEncoder.encode(key, "UTF-8")}" +
            "&imdb_id=${URLEncoder.encode(imdbId, "UTF-8")}&type=$type$epParams&languages=${URLEncoder.encode(languages, "UTF-8")}&unpack=1"
        val body = getText(urlStr) ?: return@withContext emptyList()
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return@withContext emptyList()
        if (!json.optBoolean("status", false)) return@withContext emptyList()
        val subs = json.optJSONArray("subtitles") ?: return@withContext emptyList()
        buildList {
            for (i in 0 until subs.length()) {
                val item = subs.optJSONObject(i) ?: continue
                val relUrl = item.optString("url").takeIf { it.isNotBlank() } ?: continue
                add(
                    SubdlResult(
                        releaseName = item.optString("release_name", item.optString("name", "Subtitle")),
                        lang = item.optString("lang", languages),
                        downloadUrl = buildDownloadUrl(relUrl),
                    ),
                )
            }
        }
    }

    suspend fun downloadSubtitle(
        context: Context,
        mediaId: String,
        lang: String,
        downloadUrl: String,
    ): Uri? = withContext(Dispatchers.IO) {
        val bytes = getBytes(downloadUrl) ?: return@withContext null
        val dir = File(context.filesDir, "subtitles").apply { if (!exists()) mkdirs() }
        val isZip = bytes.size >= 4 &&
            bytes[0] == 'P'.code.toByte() &&
            bytes[1] == 'K'.code.toByte() &&
            bytes[2] == 3.toByte() &&
            bytes[3] == 4.toByte()

        if (isZip) {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name.lowercase()
                    if (!entry.isDirectory && (name.endsWith(".srt") || name.endsWith(".ass") || name.endsWith(".vtt"))) {
                        val ext = name.substringAfterLast('.')
                        val outFile = File(dir, "${mediaId}_${lang}.$ext")
                        outFile.outputStream().use { zis.copyTo(it) }
                        return@withContext Uri.fromFile(outFile)
                    }
                    entry = zis.nextEntry
                }
            }
            null
        } else {
            val outFile = File(dir, "${mediaId}_${lang}.srt")
            outFile.writeBytes(bytes)
            Uri.fromFile(outFile)
        }
    }

    private fun getText(urlStr: String): String? = getBytes(urlStr)?.toString(Charsets.UTF_8)

    private fun getBytes(urlStr: String): ByteArray? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
        }
        try {
            if (conn.responseCode in 200..299) conn.inputStream.readBytes() else null
        } finally {
            conn.disconnect()
        }
    }.getOrNull()
}
