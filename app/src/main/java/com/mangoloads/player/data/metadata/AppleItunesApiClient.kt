package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal data class AppleItunesMovie(
    val previewUrl: String? = null,
    val contentAdvisoryRating: String? = null,
    val highResPosterUrl: String? = null,
    val longDescription: String? = null,
)

/** Keyless Apple iTunes Search client for direct .m4v/MP4 trailers, posters, and age ratings. */
internal object AppleItunesApiClient {
    private const val TIMEOUT_MS = 10_000

    suspend fun searchMovie(title: String, year: Int?): AppleItunesMovie? =
        withContext(Dispatchers.IO) {
            val urlStr = "https://itunes.apple.com/search?media=movie&entity=movie&limit=5&term=${URLEncoder.encode(title, "UTF-8")}"
            val body = runCatching {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                }
                try {
                    if (conn.responseCode in 200..299) {
                        conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    } else {
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull() ?: return@withContext null

            val results = runCatching { JSONObject(body).optJSONArray("results") }.getOrNull()
                ?: return@withContext null
            val normTarget = title.lowercase().trim()
            var best: JSONObject? = null
            for (i in 0 until results.length()) {
                val obj = results.optJSONObject(i) ?: continue
                val trackName = obj.optString("trackName").lowercase().trim()
                val releaseYear = obj.optString("releaseDate").take(4).toIntOrNull()
                val yearOk = year == null || releaseYear == null || abs(releaseYear - year) <= 1
                if (yearOk && (trackName == normTarget || trackName.contains(normTarget))) {
                    best = obj
                    break
                }
                if (best == null && yearOk) best = obj
            }
            val chosen = best ?: return@withContext null
            val art100 = chosen.optString("artworkUrl100").takeIf { it.isNotBlank() }
            AppleItunesMovie(
                previewUrl = chosen.optString("previewUrl").takeIf { it.isNotBlank() },
                contentAdvisoryRating = chosen.optString("contentAdvisoryRating").takeIf { it.isNotBlank() },
                highResPosterUrl = art100?.replace("100x100bb", "1200x1800bb"),
                longDescription = chosen.optString("longDescription").takeIf { it.isNotBlank() },
            )
        }
}
