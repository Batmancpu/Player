package com.mangoloads.player.ui.library

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal data class StoreListing(val poster: String, val backdrop: String, val summary: String, val genre: String)

private fun preferences(context: Context, tree: String) =
    context.getSharedPreferences("cinemeta_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE)

@Composable
internal fun rememberStoreListing(tree: String, title: LocalTitle): StoreListing? {
    val prefs = preferences(LocalContext.current, tree)
    fun read(): StoreListing? = prefs.getString(title.key, null)?.let {
        val row = JSONObject(it)
        StoreListing(row.optString("poster"), row.optString("backdrop"), row.optString("summary"), row.optString("genre"))
    }
    var listing by remember(prefs, title.key) { mutableStateOf(read()) }
    DisposableEffect(prefs, title.key) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == title.key) listing = read()
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return listing
}

internal data class ListingMatch(val id: String, val name: String, val year: String, val poster: String)

private const val Cinemeta = "https://v3-cinemeta.strem.io"
private val ListingId = Regex("tt[0-9]+")
private fun LocalTitle.catalogueType() = if (isSeries) "series" else "movie"

internal suspend fun findListings(
    title: LocalTitle,
    term: String,
    fetch: (String) -> JSONObject = ::fetchObject,
): List<ListingMatch> = withContext(Dispatchers.IO) {
    val rows = fetch("$Cinemeta/catalog/${title.catalogueType()}/top/search=${Uri.encode(term)}.json")
        .getJSONArray("metas")
    buildList {
        for (index in 0 until minOf(rows.length(), 30)) {
            val row = rows.optJSONObject(index) ?: continue
            val id = row.optString("imdb_id").ifBlank { row.optString("id") }
            val name = row.optString("name")
            if (ListingId.matches(id) && name.isNotBlank()) {
                add(ListingMatch(id, name, row.optString("releaseInfo"), artwork(row, "poster")))
            }
        }
    }.distinctBy(ListingMatch::id).sortedByDescending { match ->
        val sameName = match.name.equals(term, ignoreCase = true)
        val sameYear = title.year != null && match.year.take(4) == title.year.toString()
        (if (sameName) 2 else 0) + (if (sameYear) 1 else 0)
    }
}

internal suspend fun saveListing(
    context: Context,
    tree: String,
    title: LocalTitle,
    match: ListingMatch,
    automatic: Boolean = false,
    fetch: (String) -> JSONObject = ::fetchObject,
) = withContext(Dispatchers.IO) {
    require(ListingId.matches(match.id))
    val details = fetch("$Cinemeta/meta/${title.catalogueType()}/${match.id}.json").getJSONObject("meta")
    val genres = details.optJSONArray("genres")
    val result = JSONObject()
        .put("poster", artwork(details, "poster").ifBlank { match.poster })
        .put("backdrop", artwork(details, "background"))
        .put("summary", details.optString("description"))
        .put("genre", genres?.let { (0 until it.length()).joinToString(" · ") { index -> it.optString(index) } }.orEmpty())
    currentCoroutineContext().ensureActive()
    val prefs = preferences(context, tree)
    synchronized<Unit>(prefs) {
        if (!automatic || !prefs.contains(title.key)) {
            prefs.edit().putString(title.key, result.toString()).apply()
        }
    }
}

internal suspend fun lookupListing(
    context: Context,
    tree: String,
    title: LocalTitle,
    term: String = title.title,
    fetch: (String) -> JSONObject = ::fetchObject,
): Boolean {
    val match = findListings(title, term, fetch).firstOrNull {
        it.name.equals(term, ignoreCase = true) && (title.year == null || it.year.take(4) == title.year.toString())
    } ?: return false
    saveListing(context, tree, title, match, fetch = fetch)
    return true
}

internal fun automaticMatch(title: LocalTitle, matches: List<ListingMatch>): ListingMatch? {
    val titleWords = searchWords(title.title)
    val exact = matches.filter { searchWords(it.name) == titleWords }
    if (title.year == null) return exact.firstOrNull()
    return exact.singleOrNull { it.year.take(4) == title.year.toString() }
}

internal suspend fun enrichCatalogue(context: Context, tree: String, titles: List<LocalTitle>) {
    val prefs = preferences(context, tree)
    for (title in titles) {
        currentCoroutineContext().ensureActive()
        // Unrecognized files can still be searched manually without sending a raw filename.
        if (title.files.all { MediaNameParser.parse(it.displayName) is ParsedMediaName.Unrecognized }) continue
        val attemptKey = "attempt:${title.key}"
        val now = System.currentTimeMillis()
        if (prefs.contains(title.key) || now - prefs.getLong(attemptKey, 0L) < 24 * 60 * 60 * 1000L) continue
        try {
            val match = automaticMatch(title, findListings(title, title.title))
            if (match != null) saveListing(context, tree, title, match, automatic = true)
            currentCoroutineContext().ensureActive()
            prefs.edit().putLong(attemptKey, now).apply()
        } catch (_: java.io.IOException) {
            // A network failure leaves subsequent titles eligible for a future scan.
            return
        } catch (_: org.json.JSONException) {
            return
        }
        kotlinx.coroutines.delay(300)
    }
}

private val NameMarks = Regex("""\p{M}+""")
private val NameSeparators = Regex("""[^\p{L}\p{N}]+""")

internal fun searchWords(value: String): List<String> =
    java.text.Normalizer.normalize(value.lowercase(), java.text.Normalizer.Form.NFD)
        .replace(NameMarks, "").split(NameSeparators).filter(String::isNotEmpty)

private fun artwork(details: JSONObject, key: String): String {
    val uri = Uri.parse(details.optString(key))
    return if (uri.scheme == "https" && uri.host == "images.metahub.space") uri.toString() else ""
}

private fun fetchObject(address: String): JSONObject {
    val connection = URL(address).openConnection() as HttpsURLConnection
    connection.connectTimeout = 8000
    connection.readTimeout = 8000
    return try {
        connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
    } finally {
        connection.disconnect()
    }
}

// SAF sidecars are content URIs. Generated video frames are private file URIs.
internal fun catalogueArtwork(local: Uri?, remote: String?): Any? =
    local?.takeIf { it.scheme == "content" } ?: remote?.takeIf { it.isNotBlank() } ?: local

internal fun clearTitleListings(context: Context, tree: String) {
    preferences(context, tree).edit().clear().apply()
}
