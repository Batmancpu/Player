package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal data class OmdbDetails(
    val awards: String? = null,
    val boxOffice: String? = null,
    val imdbRating: Float? = null,
    val metascore: Int? = null,
    val rtCriticsScore: Int? = null,
    val rawJson: String? = null,
)

/** Optional OMDb client for Oscars/awards summary, Box Office, and fallback ratings. */
internal object OmdbApiClient {
    private const val TIMEOUT_MS = 10_000

    suspend fun fetchByImdbId(imdbId: String?, apiKey: String): OmdbDetails? =
        withContext(Dispatchers.IO) {
            val id = imdbId?.trim().orEmpty()
            val key = apiKey.trim()
            if (id.isEmpty() || key.isEmpty()) return@withContext null
            val urlStr = "https://www.omdbapi.com/?i=${URLEncoder.encode(id, "UTF-8")}&apikey=${URLEncoder.encode(key, "UTF-8")}&plot=short"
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

            val json = runCatching { JSONObject(body) }.getOrNull() ?: return@withContext null
            if (json.optString("Response") != "True") return@withContext null

            val awards = json.optString("Awards").takeIf { it.isNotBlank() && it != "N/A" }
            val boxOffice = json.optString("BoxOffice").takeIf { it.isNotBlank() && it != "N/A" }
            val imdbRating = json.optString("imdbRating").toFloatOrNull()
            val metascore = json.optString("Metascore").toIntOrNull()
            var rtScore: Int? = null
            val ratings = json.optJSONArray("Ratings")
            if (ratings != null) {
                for (i in 0 until ratings.length()) {
                    val entry = ratings.optJSONObject(i) ?: continue
                    if (entry.optString("Source").equals("Rotten Tomatoes", true)) {
                        rtScore = entry.optString("Value").removeSuffix("%").toIntOrNull()
                    }
                }
            }
            OmdbDetails(
                awards = awards,
                boxOffice = boxOffice,
                imdbRating = imdbRating,
                metascore = metascore,
                rtCriticsScore = rtScore,
                rawJson = body,
            )
        }
}
