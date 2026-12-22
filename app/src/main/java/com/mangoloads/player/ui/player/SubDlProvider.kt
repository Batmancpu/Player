package com.mangoloads.player.ui.player

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.nio.charset.CharacterCodingException
import java.util.Locale
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** Fixed SubDL v2 URLs. The wire boundary does not accept a filename, folder, or arbitrary URL. */
internal object SubDlRequestScope {
    private const val HOST = "api.subdl.com"
    private val safeDownloadID = Regex("[A-Za-z0-9_-]{1,120}")

    fun search(query: EnglishSubtitleSearch): java.net.URI {
        val id = query.identity
        val fields = buildList {
            add("imdb_id=${id.imdbId}")
            add("type=${if (id.isSeries) "tv" else "movie"}")
            add("languages=en")
            add("unpack=0")
            if (id.isSeries) {
                add("season=${checkNotNull(id.season)}")
                add("episode=${checkNotNull(id.episode)}")
            }
        }
        return java.net.URI("https", HOST, "/api/v2/subtitles/search", fields.joinToString("&"), null)
    }

    fun archive(candidate: SubtitleCandidate): java.net.URI? {
        if (candidate.source != SubtitleSource.SUB_DL || !safeDownloadID.matches(candidate.assetId)) return null
        return java.net.URI("https", HOST, "/api/v2/subtitles/${candidate.assetId}/download", "format=zip", null)
    }
}

internal sealed interface SubDlSearchResult {
    class Complete(val candidates: List<SubtitleCandidate>) : SubDlSearchResult
    data object Deferred : SubDlSearchResult
    data class Limited(val retryAfter: String?) : SubDlSearchResult
    data object CredentialsRejected : SubDlSearchResult
}

/** Bounded adapter only. Caller owns opt-in, pacing, exact current scope and queue ownership. */
internal class SubDlProvider(
    private val openConnection: (URI) -> HttpsURLConnection = { it.toURL().openConnection() as HttpsURLConnection },
) {
    suspend fun search(query: EnglishSubtitleSearch, key: SubDlKey, sourceFps: Double? = null): SubDlSearchResult {
        val response = get(SubDlRequestScope.search(query), key, "application/json", 512 * 1024)
            ?: return SubDlSearchResult.Deferred
        return when (response.code) {
            200 -> response.bytes?.let { parseSubDlSearch(query, it, sourceFps) } ?: SubDlSearchResult.Deferred
            401, 403 -> SubDlSearchResult.CredentialsRejected
            429 -> SubDlSearchResult.Limited(response.retryAfter)
            503 -> response.retryAfter?.let { SubDlSearchResult.Limited(it) } ?: SubDlSearchResult.Deferred
            else -> SubDlSearchResult.Deferred
        }
    }

    suspend fun download(candidate: SubtitleCandidate, key: SubDlKey): SubtitleTransfer {
        val uri = SubDlRequestScope.archive(candidate) ?: return SubtitleTransfer.Missing
        val response = get(uri, key, "application/zip", 3 * 1024 * 1024)
            ?: return SubtitleTransfer.TransientFailure
        return when (response.code) {
            200 -> response.bytes?.let { SubtitleTransfer.Document("subtitle.zip", it.inputStream()) }
                ?: SubtitleTransfer.TransientFailure
            404, 410 -> SubtitleTransfer.Missing
            401, 403 -> SubtitleTransfer.CredentialsRejected
            429 -> SubtitleTransfer.Limited(response.retryAfter)
            503 -> response.retryAfter?.let { SubtitleTransfer.Limited(it) } ?: SubtitleTransfer.TransientFailure
            else -> SubtitleTransfer.TransientFailure
        }
    }

    private data class Reply(val code: Int, val retryAfter: String?, val bytes: ByteArray?)

    private suspend fun get(uri: URI, key: SubDlKey, accept: String, maxBytes: Int): Reply? =
        withContext(Dispatchers.IO) {
            val scope = currentCoroutineContext()
            scope.ensureActive()
            try {
                val connection = openConnection(uri)
                val cancelHook = scope[kotlinx.coroutines.Job]?.invokeOnCompletion {
                    if (it != null) runCatching { connection.disconnect() }
                }
                try {
                    connection.requestMethod = "GET"
                    connection.instanceFollowRedirects = false
                    connection.useCaches = false
                    connection.connectTimeout = 5_000
                    connection.readTimeout = 5_000
                    connection.setRequestProperty("Authorization", key.authorizationHeader())
                    connection.setRequestProperty("Accept", accept)
                    connection.setRequestProperty("Accept-Encoding", "identity")
                    val started = System.nanoTime()
                    val code = connection.responseCode
                    scope.ensureActive()
                    val retryAfter = connection.getHeaderField("Retry-After")?.takeIf {
                        it.length in 1..96 && it.all { c -> c in ' '..'~' }
                    }
                    val bytes = if (code == 200) {
                        if (connection.contentLengthLong > maxBytes) return@withContext null
                        connection.inputStream.use { stream ->
                            readSubDlBytes(stream, maxBytes) {
                                scope.ensureActive()
                                if (System.nanoTime() - started > 12_000_000_000L) throw IOException("Subtitle response timed out")
                            }
                        }
                    } else null
                    Reply(code, retryAfter, bytes)
                } finally {
                    cancelHook?.dispose()
                    connection.disconnect()
                }
            } catch (_: IOException) {
                scope.ensureActive()
                null
            } catch (_: SecurityException) {
                scope.ensureActive()
                null
            }
        }
}

private fun readSubDlBytes(input: InputStream, limit: Int, tick: () -> Unit): ByteArray {
    val buffer = ByteArray(8_192)
    val stream = ByteArrayOutputStream(minOf(limit, buffer.size))
    var remaining = limit
    while (true) {
        tick()
        val count = input.read(buffer, 0, minOf(buffer.size, remaining + 1))
        tick()
        if (count < 0) return stream.toByteArray()
        if (count == 0 || count > remaining) throw IOException("Invalid subtitle response size")
        stream.write(buffer, 0, count)
        remaining -= count
    }
}

private val subDlID = Regex("[A-Za-z0-9_-]{1,120}")
private val englishCode = Regex("(?:en|eng)(?:[-_][a-z]{2})?")
private val forcedRelease = Regex("(?:^|[^a-z0-9])forced(?:[^a-z0-9]|$)", RegexOption.IGNORE_CASE)

/** Reject fallback matches and malformed envelopes. Never interpret an error as a successful empty search. */
private fun parseSubDlSearch(query: EnglishSubtitleSearch, body: ByteArray, sourceFps: Double?): SubDlSearchResult {
    val root = try {
        val raw = body.decodeToString(throwOnInvalidSequence = true)
        if (!boundedSubDlJson(raw)) return SubDlSearchResult.Deferred
        val token = org.json.JSONTokener(raw)
        val objectValue = token.nextValue() as? JSONObject ?: return SubDlSearchResult.Deferred
        if (token.nextClean() != '\u0000') return SubDlSearchResult.Deferred
        objectValue
    } catch (_: JSONException) {
        return SubDlSearchResult.Deferred
    } catch (_: CharacterCodingException) {
        return SubDlSearchResult.Deferred
    }
    if (root.opt("status") != true) return SubDlSearchResult.Deferred
    val results = root.optJSONArray("results") ?: return SubDlSearchResult.Deferred
    val rows = root.optJSONArray("subtitles") ?: return SubDlSearchResult.Deferred
    if (results.length() == 0 && rows.length() == 0) return SubDlSearchResult.Complete(emptyList())
    val identity = query.identity
    val title = results.optJSONObject(0) ?: return SubDlSearchResult.Deferred
    if (results.length() != 1 || title.opt("imdb_id") != identity.imdbId ||
        title.opt("type") != (if (identity.isSeries) "tv" else "movie") || rows.length() > 250
    ) return SubDlSearchResult.Deferred
    var structurallyUnknown = false
    val disqualifiedIDs = HashSet<String>()
    val candidates = (0 until rows.length()).mapNotNull { index ->
        val row = rows.optJSONObject(index)
        val id = row?.opt("n_id") as? String
        val language = row?.opt("language") as? String
        if (row == null || id == null || !subDlID.matches(id) || language == null || language.length > 12) {
            structurallyUnknown = true
            if (id != null && subDlID.matches(id)) disqualifiedIDs += id
            return@mapNotNull null
        }
        if (!englishCode.matches(language.lowercase(Locale.ROOT)) ||
            !row.absentOrFalse("full_season") || !row.absentOrFalse("forced") || row.hasForcedRelease() ||
            !row.matchesSubDlEdition(query, sourceFps)
        ) {
            disqualifiedIDs += id
            return@mapNotNull null
        }
        // The verified title and episode are not proof of a particular cut or local sync.
        SubtitleCandidate(SubtitleSource.SUB_DL, id, identity, "en", SubtitleReleaseAgreement.UNKNOWN,
            reportedMediaRuntimeMs = null, trustedRatingPercent = null, downloads = null)
    }
    val clean = candidates.filterNot { it.assetId in disqualifiedIDs }.distinctBy(SubtitleCandidate::assetId)
    if (structurallyUnknown && clean.isEmpty()) return SubDlSearchResult.Deferred
    return SubDlSearchResult.Complete(clean)
}

private fun JSONObject.matchesSubDlEdition(query: EnglishSubtitleSearch, sourceFps: Double?): Boolean {
    val identity = query.identity
    if (identity.isSeries) {
        val season = identity.season ?: return false
        val episode = identity.episode ?: return false
        if (wholeInt("season") != season || wholeInt("episode") != episode ||
            (!isNull("episode_from") && wholeInt("episode_from") != episode) ||
            (!isNull("episode_end") && wholeInt("episode_end") != episode)
        ) return false
    } else if (listOf("season", "episode", "episode_from", "episode_end").any {
        !isNull(it) && wholeInt(it) != 0
    }) return false
    val videoFps = sourceFps?.takeIf(::validSubDlFps)
    val captionFps = when (val raw = opt("fps")) {
        is String -> raw.takeIf { it.length <= 12 }?.toDoubleOrNull()
        is Number -> raw.toDouble()
        else -> null
    }?.takeIf(::validSubDlFps)
    return videoFps == null || captionFps == null || kotlin.math.abs(videoFps - captionFps) < .15
}

private fun JSONObject.absentOrFalse(key: String): Boolean = isNull(key) || opt(key) == false

private fun JSONObject.wholeInt(key: String): Int? = when (val v = opt(key)) {
    is Number -> v.toInt().takeIf { v.toDouble() == it.toDouble() }
    is String -> v.takeIf { it.length <= 4 && it.all { c -> c in '0'..'9' } }?.toIntOrNull()
    else -> null
}

private fun JSONObject.hasForcedRelease(): Boolean = listOf("release_name", "name").any {
    (opt(it) as? String)?.let { hint -> hint.length > 512 || forcedRelease.containsMatchIn(hint) } == true
}

private fun validSubDlFps(value: Double): Boolean = value.isFinite() && value in 10.0..120.0

/** Limit parser recursion before the platform's lenient JSON parser consumes any response. */
private fun boundedSubDlJson(raw: String): Boolean {
    val stack = CharArray(24)
    var depth = 0
    var quoted = false
    var escaped = false
    for (char in raw) {
        if (quoted) {
            if (char < ' ') return false
            when {
                escaped -> escaped = false
                char == '\\' -> escaped = true
                char == '"' -> quoted = false
            }
            continue
        }
        when (char) {
            '"' -> quoted = true
            '{', '[' -> {
                if (depth == stack.size) return false
                stack[depth++] = char
            }
            '}', ']' -> {
                if (depth == 0 || stack[--depth] != (if (char == '}') '{' else '[')) return false
            }
            '\'', '/', '#', '=', ';' -> return false // no lenient strings, comments, or separators
            else -> if (char < ' ' && char !in "\n\r\t") return false
        }
    }
    return depth == 0 && !quoted
}
