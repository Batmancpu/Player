package com.mangoloads.player.data.metadata

import com.mangoloads.player.network.SharedMetadataHttp
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Keyless TVmaze client for TV seasons, episode ratings, 16:9 stills, cast portraits & TVDB IDs. */
internal object TvmazeApiClient {
    private const val BASE = "https://api.tvmaze.com"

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
        val res = SharedMetadataHttp.getBounded(
            url = urlStr,
            provider = "tvmaze",
            headers = mapOf("Accept" to "application/json"),
        )
        res.code to if (res.code in 200..299) res.body else null
    }.getOrDefault(-1 to null)
}
