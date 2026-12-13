package com.mangoloads.player.ui.library

import android.os.SystemClock
import com.mangoloads.player.io.readBoundedUtf8
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection

private const val MAX_TVMAZE_RESPONSE_BYTES = 2 * 1024 * 1024

internal data class TitleCredit(
    val name: String,
    val role: String,
    val portrait: String,
    val portraitCredit: String = "",
    val portraitPage: String = "",
)

internal suspend fun fetchSeriesCredits(imdbId: String): JSONArray {
    require(imdbId.matches(Regex("tt[0-9]+")))
    val lookup = tvMazeResponse("/lookup/shows?imdb=$imdbId", allowMissing = true) ?: return JSONArray()
    val show = JSONObject(lookup)
    if (show.optJSONObject("externals")?.optString("imdb") != imdbId) return JSONArray()
    val id = show.getInt("id")
    require(id > 0)
    val cast = JSONArray(checkNotNull(tvMazeResponse("/shows/$id/cast")))
    val crew = JSONArray(checkNotNull(tvMazeResponse("/shows/$id/crew")))
    return parseSeriesCredits(cast, crew)
}

internal fun parseSeriesCredits(cast: JSONArray, crew: JSONArray): JSONArray {
    val credits = JSONArray()
    val seen = mutableSetOf<Pair<Int, String>>()
    for ((source, acting) in listOf(cast to true, crew to false)) {
        for (index in 0 until minOf(source.length(), 60)) {
            val row = source.optJSONObject(index) ?: continue
            val person = row.optJSONObject("person") ?: continue
            val personId = person.optInt("id")
            val name = person.optString("name")
            val character = row.optJSONObject("character")
            val role = if (acting) character?.optString("name").orEmpty() else row.optString("type")
            if (personId <= 0 || name.isBlank() || !seen.add(personId to role)) continue
            val address = person.optJSONObject("image")?.optString("medium").orEmpty()
            val uri = runCatching { URI(address) }.getOrNull()
            val portrait = address.takeIf {
                uri?.scheme == "https" && uri.host == "static.tvmaze.com" && uri.userInfo == null
            }.orEmpty()
            credits.put(JSONObject().put("personId", personId.toString())
                .put("name", name).put("role", role).put("portrait", portrait)
                .put("portraitResolved", portrait.isNotBlank() || (person.has("image") && person.isNull("image"))))
        }
    }
    return credits
}

private val tvMazeRequests = TvMazeRequestGate(SystemClock::elapsedRealtime)

private suspend fun tvMazeResponse(path: String, allowMissing: Boolean = false): String? {
    val url = URI("https://api.tvmaze.com$path")
    var redirectPath: String? = null
    val result = tvMazeRequests.request {
        val connection = url.toURL().openConnection() as HttpsURLConnection
        connection.instanceFollowRedirects = false
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        try {
            when (val status = connection.responseCode) {
                200 -> connection.inputStream.use { it.readBoundedUtf8(MAX_TVMAZE_RESPONSE_BYTES) }
                301, 302 -> {
                    val target = url.resolve(connection.getHeaderField("Location") ?: throw IOException("Missing redirect"))
                    if (allowMissing && target.scheme == "https" && target.host == url.host &&
                        target.path.matches(Regex("/shows/[0-9]+")) && target.rawQuery == null &&
                        target.userInfo == null && (target.port == -1 || target.port == 443) && target.rawFragment == null
                    ) redirectPath = target.path else throw IOException("Unexpected TVmaze redirect")
                    null
                }
                404 -> if (allowMissing) null else throw IOException("TVmaze credits absent")
                429 -> throw TvMazeRateLimited(connection.getHeaderField("Retry-After"), System.currentTimeMillis())
                else -> throw IOException("TVmaze returned $status")
            }
        } finally {
            connection.disconnect()
        }
    }
    // A valid lookup may redirect once, and both physical requests use the same gate.
    return redirectPath?.let { tvMazeResponse(it) } ?: result
}
