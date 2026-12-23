package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Keyless TVmaze client for TV seasons, episode ratings, 16:9 stills, cast portraits & TVDB IDs. */
internal object TvmazeApiClient {
    private const val BASE = "https://api.tvmaze.com"
    private const val TIMEOUT_MS = 12_000

    suspend fun lookupByImdb(imdbId: String): JSONObject? = withContext(Dispatchers.IO) {
        val body = getWithRateRetry("$BASE/lookup/shows?imdb=${URLEncoder.encode(imdbId, "UTF-8")}")
            ?: return@withContext null
        runCatching { JSONObject(body) }.getOrNull()
    }

    suspend fun fetchShowDetailWithEmbeds(tvmazeId: Int): JSONObject? = withContext(Dispatchers.IO) {
        val body = getWithRateRetry("$BASE/shows/$tvmazeId?embed[]=episodes&embed[]=cast&embed[]=crew&embed[]=images")
            ?: return@withContext null
        runCatching { JSONObject(body) }.getOrNull()
    }

    private suspend fun getWithRateRetry(urlStr: String): String? {
        val first = get(urlStr)
        if (first.first == 429) {
            delay(10_000L)
            return get(urlStr).second
        }
        return first.second
    }

    private fun get(urlStr: String): Pair<Int, String?> = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            val body = if (code in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
            code to body
        } finally {
            conn.disconnect()
        }
    }.getOrDefault(-1 to null)
}
