package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Keyless Cinemeta client (primary search, IMDb IDs, plot, genres, runtime, baseline art & trailers). */
internal object CinemetaApiClient {
    private const val BASE = "https://v3-cinemeta.strem.io"
    private const val TIMEOUT_MS = 12_000

    suspend fun search(title: String, isTv: Boolean): List<JSONObject> = withContext(Dispatchers.IO) {
        val type = if (isTv) "series" else "movie"
        val body = get("$BASE/catalog/$type/top/search=${URLEncoder.encode(title, "UTF-8")}.json")
            ?: return@withContext emptyList()
        val arr = runCatching { JSONObject(body).optJSONArray("metas") }.getOrNull()
            ?: return@withContext emptyList()
        buildList {
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let(::add)
        }
    }

    suspend fun fetchMeta(imdbId: String, isTv: Boolean): JSONObject? = withContext(Dispatchers.IO) {
        val type = if (isTv) "series" else "movie"
        val body = get("$BASE/meta/$type/${URLEncoder.encode(imdbId, "UTF-8")}.json")
            ?: return@withContext null
        runCatching { JSONObject(body).optJSONObject("meta") }.getOrNull()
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
