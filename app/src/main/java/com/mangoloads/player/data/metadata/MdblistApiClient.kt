package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal data class MdblistRatings(
    val tmdbId: Int,
    val imdbRating: Float? = null,
    val imdbVotes: Int? = null,
    val rtCriticsScore: Int? = null,
    val rtCriticsState: String? = null,
    val rtAudienceScore: Int? = null,
    val metacriticScore: Int? = null,
    val letterboxdRating: Float? = null,
    val traktScore: Int? = null,
    val tmdbRating: Float? = null,
    val rawJson: String? = null,
)

/** MDBList batch client (chunks up to 50 TMDB IDs per POST request). */
internal object MdblistApiClient {
    private const val TIMEOUT_MS = 15_000

    suspend fun fetchBatch(
        apiKey: String,
        tmdbIds: List<Int>,
        isTv: Boolean,
    ): Map<Int, MdblistRatings> = withContext(Dispatchers.IO) {
        val key = apiKey.trim()
        if (key.isEmpty() || tmdbIds.isEmpty()) return@withContext emptyMap()
        val endpoint = if (isTv) "show" else "movie"
        val out = mutableMapOf<Int, MdblistRatings>()
        tmdbIds.distinct().chunked(50).forEach { chunk ->
            val payload = JSONObject().put("ids", JSONArray(chunk)).toString()
            val urlStr = "https://api.mdblist.com/tmdb/$endpoint/?apikey=${URLEncoder.encode(key, "UTF-8")}"
            val responseText = postJson(urlStr, payload) ?: return@forEach
            val arr = runCatching { JSONArray(responseText) }.getOrNull() ?: return@forEach
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val id = item.optJSONObject("ids")?.optInt("tmdb", -1) ?: item.optInt("id", -1)
                if (id <= 0) continue
                out[id] = parseRatings(id, item)
            }
        }
        out
    }

    private fun parseRatings(tmdbId: Int, item: JSONObject): MdblistRatings {
        var imdbRating: Float? = null
        var imdbVotes: Int? = null
        var rtCritics: Int? = null
        var rtState: String? = null
        var rtAudience: Int? = null
        var metacritic: Int? = null
        var letterboxd: Float? = null
        var trakt: Int? = null
        var tmdb: Float? = null
        val ratings = item.optJSONArray("ratings") ?: JSONArray()
        for (i in 0 until ratings.length()) {
            val r = ratings.optJSONObject(i) ?: continue
            val value = r.optDouble("value", Double.NaN).takeUnless { it.isNaN() }
            val votes = r.optInt("votes", -1).takeIf { it >= 0 }
            when (r.optString("source").lowercase()) {
                "imdb" -> {
                    imdbRating = value?.toFloat()
                    imdbVotes = votes
                }
                "tomatoes" -> {
                    rtCritics = value?.toInt()
                    rtState = when {
                        rtCritics == null -> null
                        rtCritics >= 75 && (votes ?: 0) >= 40 -> "certified_fresh"
                        rtCritics >= 60 -> "fresh"
                        else -> "rotten"
                    }
                }
                "tomatoesaudience" -> rtAudience = value?.toInt()
                "metacritic" -> metacritic = value?.toInt()
                "letterboxd" -> letterboxd = value?.toFloat()
                "trakt" -> trakt = value?.toInt()
                "tmdb" -> tmdb = value?.toFloat()
            }
        }
        return MdblistRatings(
            tmdbId = tmdbId,
            imdbRating = imdbRating,
            imdbVotes = imdbVotes,
            rtCriticsScore = rtCritics,
            rtCriticsState = rtState,
            rtAudienceScore = rtAudience,
            metacriticScore = metacritic,
            letterboxdRating = letterboxd,
            traktScore = trakt,
            tmdbRating = tmdb,
            rawJson = item.toString(),
        )
    }

    private fun postJson(urlStr: String, body: String): String? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            conn.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body) }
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
