package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * TMDB v3/v4 auto-detecting client.
 * Always passes include_image_language=en,null so textless backdrops and posters are returned.
 */
internal object TmdbApiClient {
    private const val BASE = "https://api.themoviedb.org/3"
    private const val IMG_POSTER = "https://image.tmdb.org/t/p/w780"
    private const val IMG_BACKDROP = "https://image.tmdb.org/t/p/w1280"
    private const val IMG_ORIGINAL = "https://image.tmdb.org/t/p/original"
    private const val IMG_PROFILE = "https://image.tmdb.org/t/p/h632"
    private const val TIMEOUT_MS = 12_000

    fun posterUrl(path: String?): String? = path?.takeIf { it.isNotBlank() }?.let { "$IMG_POSTER$it" }
    fun backdropUrl(path: String?): String? = path?.takeIf { it.isNotBlank() }?.let { "$IMG_BACKDROP$it" }
    fun logoUrl(path: String?): String? = path?.takeIf { it.isNotBlank() }?.let { "$IMG_ORIGINAL$it" }
    fun profileUrl(path: String?): String? = path?.takeIf { it.isNotBlank() }?.let { "$IMG_PROFILE$it" }

    suspend fun search(
        key: String,
        query: String,
        year: Int?,
        isTv: Boolean,
    ): List<JSONObject> = withContext(Dispatchers.IO) {
        val type = if (isTv) "tv" else "movie"
        val yearParam = when {
            year == null -> ""
            isTv -> "&first_air_date_year=$year"
            else -> "&year=$year"
        }
        val body = get(key, "/search/$type?query=${enc(query)}$yearParam&include_adult=false")
            ?: return@withContext emptyList()
        val arr = runCatching { JSONObject(body).optJSONArray("results") }.getOrNull()
            ?: return@withContext emptyList()
        buildList {
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let(::add)
        }
    }

    suspend fun fetchMovieDetail(key: String, tmdbId: Int): JSONObject? = withContext(Dispatchers.IO) {
        val body = get(
            key,
            "/movie/$tmdbId?append_to_response=credits,images,videos,keywords,release_dates,external_ids,recommendations&include_image_language=en,null",
        ) ?: return@withContext null
        runCatching { JSONObject(body) }.getOrNull()
    }

    suspend fun fetchTvDetail(key: String, tmdbId: Int): JSONObject? = withContext(Dispatchers.IO) {
        val body = get(
            key,
            "/tv/$tmdbId?append_to_response=credits,aggregate_credits,images,videos,keywords,content_ratings,external_ids,recommendations&include_image_language=en,null",
        ) ?: return@withContext null
        runCatching { JSONObject(body) }.getOrNull()
    }

    suspend fun fetchSeasonDetail(key: String, tvId: Int, seasonNumber: Int): JSONObject? =
        withContext(Dispatchers.IO) {
            val body = get(key, "/tv/$tvId/season/$seasonNumber?append_to_response=images")
                ?: return@withContext null
            runCatching { JSONObject(body) }.getOrNull()
        }

    suspend fun fetchPersonDetail(key: String, personId: Int): JSONObject? =
        withContext(Dispatchers.IO) {
            val body = get(key, "/person/$personId?append_to_response=images")
                ?: return@withContext null
            runCatching { JSONObject(body) }.getOrNull()
        }

    fun pickBestTextlessBackdrop(images: JSONObject?): String? {
        val arr = images?.optJSONArray("backdrops") ?: return null
        val candidates = mutableListOf<JSONObject>()
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { obj ->
                if (obj.optDouble("aspect_ratio", 0.0) >= 1.7) candidates.add(obj)
            }
        }
        val textless = candidates.filter { it.isNull("iso_639_1") || it.optString("iso_639_1").isBlank() }
        val pool = textless.ifEmpty { candidates }
        val best = pool.maxWithOrNull(compareBy({ it.optDouble("vote_average", 0.0) }, { it.optInt("width", 0) }))
        return backdropUrl(best?.optString("file_path"))
    }

    fun pickBestLogo(images: JSONObject?): String? {
        val arr = images?.optJSONArray("logos") ?: return null
        val en = mutableListOf<JSONObject>()
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { obj ->
                if (obj.optString("iso_639_1") == "en") en.add(obj)
            }
        }
        val best = en.maxWithOrNull(compareBy({ it.optString("file_path").endsWith(".png", true) }, { it.optDouble("vote_average", 0.0) }))
        return logoUrl(best?.optString("file_path"))
    }

    fun pickCertification(detail: JSONObject, isTv: Boolean): String? {
        val root = if (isTv) detail.optJSONObject("content_ratings") else detail.optJSONObject("release_dates")
        val results = root?.optJSONArray("results") ?: return null
        for (country in listOf("IN", "US")) {
            for (i in 0 until results.length()) {
                val entry = results.optJSONObject(i) ?: continue
                if (entry.optString("iso_3166_1") != country) continue
                if (isTv) {
                    val rating = entry.optString("rating").trim()
                    if (rating.isNotEmpty()) return rating
                } else {
                    val releases: JSONArray = entry.optJSONArray("release_dates") ?: continue
                    for (j in 0 until releases.length()) {
                        val cert = releases.optJSONObject(j)?.optString("certification")?.trim().orEmpty()
                        if (cert.isNotEmpty()) return cert
                    }
                }
            }
        }
        return null
    }

    private fun get(rawKey: String, pathAndQuery: String): String? {
        val key = rawKey.trim()
        if (key.isEmpty()) return null
        val isJwt = key.startsWith("eyJ") && key.length > 60
        val sep = if (pathAndQuery.contains('?')) '&' else '?'
        val fullUrl = if (isJwt) "$BASE$pathAndQuery" else "$BASE$pathAndQuery${sep}api_key=${enc(key)}"
        return runCatching {
            val conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                if (isJwt) setRequestProperty("Authorization", "Bearer $key")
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

    private fun enc(value: String): String = URLEncoder.encode(value, Charsets.UTF_8.name())
}
