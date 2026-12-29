package com.mangoloads.player.data.metadata

import com.mangoloads.player.network.SharedMetadataHttp
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Optional Trakt API v2 client for taglines, certifications, and backup IDs. */
internal object TraktApiClient {
    suspend fun fetchExtended(imdbId: String, isTv: Boolean, clientId: String): JSONObject? =
        withContext(Dispatchers.IO) {
            val key = clientId.trim()
            if (key.isEmpty() || imdbId.isBlank()) return@withContext null
            val type = if (isTv) "shows" else "movies"
            val urlStr = "https://api.trakt.tv/$type/${URLEncoder.encode(imdbId, "UTF-8")}?extended=full"
            val body = runCatching {
                val res = SharedMetadataHttp.getBounded(
                    url = urlStr,
                    provider = "trakt",
                    headers = mapOf(
                        "Accept" to "application/json",
                        "trakt-api-version" to "2",
                        "trakt-api-key" to key,
                    ),
                )
                if (res.code in 200..299) res.body else null
            }.getOrNull() ?: return@withContext null
            runCatching { JSONObject(body) }.getOrNull()
        }
}
