package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal data class ImdbSuggestHit(
    val imdbId: String,
    val title: String,
    val year: Int?,
    val posterUrl: String?,
)

/** Keyless IMDb suggestion API fallback resolver for regional/obscure/newer titles. */
internal object ImdbSuggestApiClient {
    private const val TIMEOUT_MS = 10_000

    suspend fun searchBestMatch(title: String, year: Int?): ImdbSuggestHit? =
        withContext(Dispatchers.IO) {
            val slug = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
            if (slug.isEmpty()) return@withContext null
            val firstChar = slug.first()
            val urlStr = "https://v3.sg.media-imdb.com/suggestion/$firstChar/${URLEncoder.encode(slug, "UTF-8")}.json"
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

            val arr = runCatching { JSONObject(body).optJSONArray("d") }.getOrNull()
                ?: return@withContext null
            val candidates = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    if (!id.startsWith("tt")) continue
                    add(
                        ImdbSuggestHit(
                            imdbId = id,
                            title = obj.optString("l"),
                            year = obj.optInt("y", -1).takeIf { it > 1800 },
                            posterUrl = obj.optJSONObject("i")?.optString("imageUrl")?.takeIf { it.isNotBlank() },
                        ),
                    )
                }
            }
            if (year != null) {
                candidates.firstOrNull { it.year == year }
                    ?: candidates.firstOrNull { it.year != null && kotlin.math.abs(it.year - year) <= 1 }
                    ?: candidates.firstOrNull()
            } else {
                candidates.firstOrNull()
            }
        }
}
