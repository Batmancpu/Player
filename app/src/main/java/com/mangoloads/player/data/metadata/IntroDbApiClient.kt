package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal data class SkipSegments(
    val introStartMs: Long? = null,
    val introEndMs: Long? = null,
    val recapStartMs: Long? = null,
    val recapEndMs: Long? = null,
    val outroStartMs: Long? = null,
    val outroEndMs: Long? = null,
    val postCreditsStartMs: Long? = null,
    val postCreditsEndMs: Long? = null,
) {
    val hasAny: Boolean
        get() = introStartMs != null || recapStartMs != null || outroStartMs != null || postCreditsStartMs != null
}

/** Keyless IntroDB client with silent api.theintrodb.org/v3 fallback for offline skip timestamps. */
internal object IntroDbApiClient {
    private const val TIMEOUT_MS = 10_000

    suspend fun fetchMovieSegments(imdbId: String): SkipSegments? =
        fetch(
            primaryUrl = "https://api.introdb.app/segments?imdb_id=${URLEncoder.encode(imdbId, "UTF-8")}&is_movie=true",
            fallbackUrl = "https://api.theintrodb.org/v3/media?imdb_id=${URLEncoder.encode(imdbId, "UTF-8")}",
        )

    suspend fun fetchEpisodeSegments(imdbId: String, season: Int, episode: Int): SkipSegments? =
        fetch(
            primaryUrl = "https://api.introdb.app/segments?imdb_id=${URLEncoder.encode(imdbId, "UTF-8")}&season=$season&episode=$episode",
            fallbackUrl = "https://api.theintrodb.org/v3/media?imdb_id=${URLEncoder.encode(imdbId, "UTF-8")}&season=$season&episode=$episode",
        )

    private suspend fun fetch(primaryUrl: String, fallbackUrl: String): SkipSegments? =
        withContext(Dispatchers.IO) {
            parse(get(primaryUrl))?.takeIf { it.hasAny }
                ?: parse(get(fallbackUrl))?.takeIf { it.hasAny }
        }

    private fun parse(body: String?): SkipSegments? {
        if (body.isNullOrBlank()) return null
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return null
        val intro = readRange(json, "intro")
        val recap = readRange(json, "recap")
        val outro = readRange(json, "outro") ?: readRange(json, "credits")
        val post = readRange(json, "post_credits")
        return SkipSegments(
            introStartMs = intro?.first,
            introEndMs = intro?.second,
            recapStartMs = recap?.first,
            recapEndMs = recap?.second,
            outroStartMs = outro?.first,
            outroEndMs = outro?.second,
            postCreditsStartMs = post?.first,
            postCreditsEndMs = post?.second,
        )
    }

    private fun readRange(json: JSONObject, key: String): Pair<Long, Long>? {
        val obj = json.optJSONObject(key)
        if (obj != null) {
            val s = obj.optLong("start_ms", -1L)
            val e = obj.optLong("end_ms", -1L)
            if (s >= 0L && e > s) return s to e
        }
        val arr: JSONArray? = json.optJSONArray(key)
        if (arr != null && arr.length() > 0) {
            val first = arr.optJSONObject(0) ?: return null
            val s = first.optLong("start_ms", -1L)
            val e = first.optLong("end_ms", -1L)
            if (s >= 0L && e > s) return s to e
        }
        return null
    }

    private fun get(urlStr: String): String? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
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
    }.getOrNull()
}
