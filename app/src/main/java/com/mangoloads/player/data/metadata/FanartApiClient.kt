package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Fanart.tv v3.2 client.
 * Uses tmdbId for movies and tvdbId for TV shows. Treats HTTP 404 as empty result (no artwork yet).
 */
internal object FanartApiClient {
    private const val BASE = "https://webservice.fanart.tv/v3.2"
    private const val TIMEOUT_MS = 12_000

    fun previewUrl(fullUrl: String): String = fullUrl.replace("/fanart/", "/preview/")

    suspend fun fetchMovie(tmdbId: Int, personalKey: String, projectKey: String = ""): JSONObject? =
        fetch("$BASE/movies/$tmdbId", personalKey, projectKey)

    suspend fun fetchTv(tvdbId: Int?, personalKey: String, projectKey: String = ""): JSONObject? {
        if (tvdbId == null || tvdbId <= 0) return null
        return fetch("$BASE/tv/$tvdbId", personalKey, projectKey)
    }

    fun pickBestBackdrop(json: JSONObject?, isTv: Boolean): String? {
        if (json == null) return null
        val keys = if (isTv) listOf("show4kbackground", "showbackground") else listOf("movie4kbackground", "moviebackground")
        for (k in keys) {
            val best = pickHighestLikes(json.optJSONArray(k), preferTextless = true)
            if (best != null) return best
        }
        return null
    }

    fun pickBestClearLogo(json: JSONObject?, isTv: Boolean): String? {
        if (json == null) return null
        val keys = if (isTv) listOf("hdtvlogo", "clearlogo") else listOf("hdmovielogo", "movielogo")
        for (k in keys) {
            val best = pickHighestLikes(json.optJSONArray(k), preferTextless = false)
            if (best != null) return best
        }
        return null
    }

    fun pickBestThumb(json: JSONObject?, isTv: Boolean): String? {
        if (json == null) return null
        val key = if (isTv) "tvthumb" else "moviethumb"
        return pickHighestLikes(json.optJSONArray(key), preferTextless = false)
    }

    private fun pickHighestLikes(arr: JSONArray?, preferTextless: Boolean): String? {
        if (arr == null || arr.length() == 0) return null
        val items = buildList {
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let(::add)
        }
        val filtered = if (preferTextless) {
            items.filter { it.optString("lang") in listOf("00", "", "en") }.ifEmpty { items }
        } else {
            items.filter { it.optString("lang") == "en" }.ifEmpty { items }
        }
        return filtered.maxByOrNull { it.optString("likes").toIntOrNull() ?: 0 }?.optString("url")
    }

    private suspend fun fetch(urlStr: String, personalKey: String, projectKey: String): JSONObject? =
        withContext(Dispatchers.IO) {
            val key = personalKey.trim()
            if (key.isEmpty()) return@withContext null
            runCatching {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("client-key", key)
                    if (projectKey.isNotBlank()) setRequestProperty("api-key", projectKey.trim())
                }
                try {
                    when (conn.responseCode) {
                        in 200..299 -> JSONObject(conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
                        404 -> null // Normal: title has no Fanart.tv uploads yet.
                        else -> null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }
}
