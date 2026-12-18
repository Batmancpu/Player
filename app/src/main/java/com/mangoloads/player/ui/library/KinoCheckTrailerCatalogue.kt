package com.mangoloads.player.ui.library

import android.os.SystemClock
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONException
import org.json.JSONObject

/** One public identity, no title guessing or playback/file information in the request. */
internal data class OnlineTrailerTitle(val imdbId: String, val series: Boolean)
internal data class KinoCheckTrailer(val youtubeId: String, val otherOfficialIds: List<String> = emptyList()) {
    val orderedIds: List<String> get() = listOf(youtubeId) + otherOfficialIds
}

internal object KinoCheckTrailerCatalogue {
    private const val ROOT = "https://api.kinocheck.com"
    private const val MAX_BODY = 256 * 1024
    private const val MAX_CACHE_ENTRIES = 32
    private val imdbId = Regex("tt[0-9]{7,12}")
    private val youtubeId = Regex("[A-Za-z0-9_-]{11}")
    private val lock = Mutex()
    private data class Result(val trailer: KinoCheckTrailer?, val expiresAt: Long)
    private val cache = LinkedHashMap<OnlineTrailerTitle, Result>(16, .75f, true)
    private var nextRequestAfter = 0L

    internal fun requestUrl(title: OnlineTrailerTitle): String? {
        if (!imdbId.matches(title.imdbId)) return null
        val entity = if (title.series) "shows" else "movies"
        return "$ROOT/$entity?imdb_id=${title.imdbId}&language=en&categories=Trailer&limit=3"
    }

    internal fun parse(body: JSONObject, title: OnlineTrailerTitle): KinoCheckTrailer? {
        if (requestUrl(title) == null || body.opt("imdb_id") != title.imdbId ||
            body.opt("language") != "en") return null
        fun officialId(trailer: JSONObject?): String? {
            if (trailer == null || trailer.opt("language") != "en") return null
            val categories = trailer.optJSONArray("categories") ?: return null
            if (categories.length() != 1 || categories.opt(0) != "Trailer") return null
            if (!Regex("UC[A-Za-z0-9_-]{22}").matches(trailer.optString("youtube_channel_id"))) return null
            run {
                val resource = trailer.optJSONObject("resource") ?: return null
                if (resource.opt("imdb_id") != title.imdbId ||
                    resource.opt("type") != (if (title.series) "show" else "movie")) return null
            }
            val id = trailer.opt("youtube_video_id") as? String ?: return null
            return id.takeIf(youtubeId::matches)
        }
        // Always honor the preferred exact official match first. The response's separate
        // documented same-title videos array may offer a distinct official upload.
        val ids = linkedSetOf<String>()
        officialId(body.optJSONObject("trailer"))?.let(ids::add)
        val videos = body.optJSONArray("videos")
        if (videos != null) for (i in 0 until minOf(videos.length(), 3)) {
            officialId(videos.optJSONObject(i))?.let(ids::add)
            if (ids.size >= 3) break
        }
        val ordered = ids.toList()
        return ordered.firstOrNull()?.let { KinoCheckTrailer(it, ordered.drop(1)) }
    }

    /** Small, in-memory-only, exact public-ID cache. Called only for a settled visible hero. */
    suspend fun find(title: OnlineTrailerTitle): KinoCheckTrailer? {
        val url = requestUrl(title) ?: return null
        return lock.withLock {
            val now = SystemClock.elapsedRealtime()
            cache[title]?.takeIf { now < it.expiresAt }?.let { return@withLock it.trailer }
            if (now < nextRequestAfter) return@withLock null
            nextRequestAfter = now + 1_500L
            val resolved = try {
                runInterruptible(Dispatchers.IO) { download(url)?.let { parse(it, title) } }
            } catch (_: IOException) {
                null
            } catch (_: JSONException) {
                null
            } catch (_: SecurityException) {
                null
            }
            cache[title] = Result(resolved, SystemClock.elapsedRealtime() +
                if (resolved == null) 90_000L else 30 * 60_000L)
            while (cache.size > MAX_CACHE_ENTRIES) cache.remove(cache.keys.first())
            resolved
        }
    }

    private fun download(url: String): JSONObject? {
        val connection = URL(url).openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 3_500
            connection.readTimeout = 3_500
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json")
            val status = connection.responseCode
            if (status == 429) {
                // Provider quota: coast at least fifteen minutes, honor valid Retry-After seconds.
                val seconds = connection.getHeaderField("Retry-After")?.toLongOrNull()
                nextRequestAfter = SystemClock.elapsedRealtime() +
                    (seconds?.coerceIn(900L, 86_400L) ?: 900L) * 1_000L
            }
            if (status != 200 || connection.contentLengthLong > MAX_BODY) return null
            return connection.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val chunk = ByteArray(8_192)
                val deadline = SystemClock.elapsedRealtime() + 5_000L
                while (true) {
                    if (Thread.currentThread().isInterrupted || SystemClock.elapsedRealtime() >= deadline) return null
                    val count = input.read(chunk)
                    if (count == -1) break
                    if (out.size() + count > MAX_BODY) return null
                    out.write(chunk, 0, count)
                }
                JSONObject(out.toByteArray().toString(Charsets.UTF_8))
            }
        } finally {
            connection.disconnect()
        }
    }
}
