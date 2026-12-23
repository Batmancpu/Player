package com.mangoloads.player.data.addons

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Lightweight live validation calls for each keyed metadata add-on. */
internal object AddonConnectionTester {
    private const val TIMEOUT_MS = 10_000

    suspend fun testTmdb(rawKey: String): AddonConnectionState = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isEmpty()) return@withContext AddonConnectionState.NOT_CONFIGURED
        val isJwt = key.startsWith("eyJ") && key.length > 60
        val url = if (isJwt) {
            "https://api.themoviedb.org/3/configuration"
        } else {
            "https://api.themoviedb.org/3/configuration?api_key=${enc(key)}"
        }
        val headers = if (isJwt) mapOf("Authorization" to "Bearer $key") else emptyMap()
        if (getCode(url, headers) == 200) AddonConnectionState.CONNECTED else AddonConnectionState.INVALID_KEY
    }

    suspend fun testFanart(personalKey: String, projectKey: String = ""): AddonConnectionState =
        withContext(Dispatchers.IO) {
            val key = personalKey.trim()
            if (key.isEmpty()) return@withContext AddonConnectionState.NOT_CONFIGURED
            val headers = buildMap {
                put("client-key", key)
                if (projectKey.isNotBlank()) put("api-key", projectKey.trim())
            }
            val code = getCode("https://webservice.fanart.tv/v3.2/movies/550", headers)
            if (code == 200) AddonConnectionState.CONNECTED else AddonConnectionState.INVALID_KEY
        }

    suspend fun testMdblist(rawKey: String): AddonConnectionState = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isEmpty()) return@withContext AddonConnectionState.NOT_CONFIGURED
        val code = postCode(
            "https://api.mdblist.com/imdb/movie/?apikey=${enc(key)}",
            """{"ids":["tt0137523"]}""",
        )
        if (code == 200) AddonConnectionState.CONNECTED else AddonConnectionState.INVALID_KEY
    }

    suspend fun testTrakt(rawClientId: String): AddonConnectionState = withContext(Dispatchers.IO) {
        val key = rawClientId.trim()
        if (key.isEmpty()) return@withContext AddonConnectionState.NOT_CONFIGURED
        val headers = mapOf(
            "trakt-api-version" to "2",
            "trakt-api-key" to key,
        )
        val code = getCode("https://api.trakt.tv/movies/tt0137523?extended=full", headers)
        if (code == 200) AddonConnectionState.CONNECTED else AddonConnectionState.INVALID_KEY
    }

    suspend fun testOmdb(rawKey: String): AddonConnectionState = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isEmpty()) return@withContext AddonConnectionState.NOT_CONFIGURED
        val body = getBody("https://www.omdbapi.com/?i=tt0137523&apikey=${enc(key)}")
            ?: return@withContext AddonConnectionState.INVALID_KEY
        val ok = runCatching { JSONObject(body).optString("Response") == "True" }.getOrDefault(false)
        if (ok) AddonConnectionState.CONNECTED else AddonConnectionState.INVALID_KEY
    }

    suspend fun testSubdl(rawKey: String): AddonConnectionState = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isEmpty()) return@withContext AddonConnectionState.NOT_CONFIGURED
        val body = getBody("https://api.subdl.com/api/v1/subtitles?api_key=${enc(key)}&imdb_id=tt0137523&languages=EN")
            ?: return@withContext AddonConnectionState.INVALID_KEY
        val ok = runCatching { JSONObject(body).optBoolean("status", false) }.getOrDefault(false)
        if (ok) AddonConnectionState.CONNECTED else AddonConnectionState.INVALID_KEY
    }

    private fun getCode(urlStr: String, headers: Map<String, String> = emptyMap()): Int =
        runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            try {
                conn.responseCode
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(-1)

    private fun postCode(urlStr: String, body: String): Int =
        runCatching {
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
                conn.responseCode
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(-1)

    private fun getBody(urlStr: String, headers: Map<String, String> = emptyMap()): String? =
        runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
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

    private fun enc(value: String): String = URLEncoder.encode(value, Charsets.UTF_8.name())
}
