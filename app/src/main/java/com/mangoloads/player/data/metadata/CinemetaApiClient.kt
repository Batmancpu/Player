package com.mangoloads.player.data.metadata

import com.mangoloads.player.network.SharedMetadataHttp
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Keyless Cinemeta client (primary search, IMDb IDs, plot, genres, runtime, baseline art & trailers). */
internal object CinemetaApiClient {
    private const val BASE = "https://v3-cinemeta.strem.io"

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
        val res = SharedMetadataHttp.getBounded(
            url = urlStr,
            provider = "cinemeta",
            headers = mapOf("Accept" to "application/json"),
        )
        if (res.code in 200..299) res.body else null
    }.getOrNull()
}
