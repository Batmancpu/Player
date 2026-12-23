package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Optional Trakt API v2 client for taglines, certifications, and backup IDs. */
internal object TraktApiClient {
    private const val TIMEOUT_MS = 10_000

    suspend fun fetchExtended(imdbId: String, isTv: Boolean, clientId: String): JSONObject? =
        withContext(Dispatchers.IO) {
            val key = clientId.trim()
            if (key.isEmpty() || imdbId.isBlank()) return@withContext null
            val type = if (isTv) "shows" else "movies"
            val urlStr = "https://api.trakt.tv/$type/${URLEncoder.encode(imdbId, "UTF-8")}?extended=full"
            val body = runCatching {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("trakt-api-version", "2")
                    setRequestProperty("trakt-api-key", key)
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
            runCatching { JSONObject(body) }.getOrNull()
        }
}
