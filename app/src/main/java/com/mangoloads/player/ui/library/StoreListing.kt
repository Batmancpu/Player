package com.mangoloads.player.ui.library

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal data class StoreListing(val poster: String, val backdrop: String, val summary: String, val genre: String)

private fun preferences(context: Context) =
    context.getSharedPreferences("cinemeta_title_listings", Context.MODE_PRIVATE)

@Composable
internal fun rememberStoreListing(title: LocalTitle): StoreListing? {
    val prefs = preferences(LocalContext.current)
    fun read(): StoreListing? = prefs.getString(title.key, null)?.let {
        val row = JSONObject(it)
        StoreListing(row.optString("poster"), row.optString("backdrop"), row.optString("summary"), row.optString("genre"))
    }
    var listing by remember(title.key) { mutableStateOf(read()) }
    DisposableEffect(title.key) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == title.key) listing = read()
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return listing
}

internal suspend fun lookupListing(context: Context, title: LocalTitle): Boolean = withContext(Dispatchers.IO) {
    val type = if (title.isSeries) "series" else "movie"
    val root = "https://v3-cinemeta.strem.io"
    val rows = fetchObject("$root/catalog/$type/top/search=${Uri.encode(title.title)}.json").getJSONArray("metas")
    for (index in 0 until rows.length()) {
        val row = rows.getJSONObject(index)
        if (!row.optString("name").equals(title.title, ignoreCase = true)) continue
        if (title.year != null && row.optString("releaseInfo").take(4) != title.year.toString()) continue
        val id = row.optString("imdb_id")
        if (!Regex("tt[0-9]+").matches(id)) continue
        val details = fetchObject("$root/meta/$type/$id.json").getJSONObject("meta")
        val genres = details.optJSONArray("genres")
        val result = JSONObject()
            .put("poster", artwork(details, "poster"))
            .put("backdrop", artwork(details, "background"))
            .put("summary", details.optString("description"))
            .put("genre", genres?.let { (0 until it.length()).joinToString(" · ") { i -> it.optString(i) } }.orEmpty())
        preferences(context).edit().putString(title.key, result.toString()).apply()
        return@withContext true
    }
    false
}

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
