package com.mangoloads.player.ui.library

import com.mangoloads.player.io.readSmallDocument
import android.util.Xml
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.InputStream

internal const val MAX_TITLE_SIDECAR_BYTES = 64 * 1024

/** Read-only Kodi NFO subset. All text is local and only validated IMDb IDs can affect lookup. */
internal fun readLocalTitleSidecar(input: InputStream, expectedRoot: String): JSONObject? = runCatching {
    val bytes = input.readSmallDocument(MAX_TITLE_SIDECAR_BYTES)
    val parser = Xml.newPullParser()
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
    parser.setInput(ByteArrayInputStream(bytes), null)
    val result = JSONObject()
    val genres = linkedSetOf<String>()
    val credits = JSONArray()
    val idCandidates = linkedSetOf<String>()
    var actorName = ""
    var actorRole = ""
    var rootSeen = false
    var field: String? = null
    var actor = false
    var text = StringBuilder()
    val imdbId = Regex("tt[0-9]{5,12}")
    while (true) {
        when (parser.nextToken()) {
            XmlPullParser.END_DOCUMENT -> break
            XmlPullParser.DOCDECL, XmlPullParser.ENTITY_REF -> {
                // Built-in and numeric XML entities resolve to text; custom entities have no place here.
                val resolved = parser.text
                require(parser.eventType != XmlPullParser.DOCDECL && resolved != null)
                if (field != null) text.append(resolved)
            }
            XmlPullParser.START_TAG -> {
                require(parser.depth <= 12)
                val name = parser.name
                if (parser.depth == 1) {
                    require(!rootSeen && name == expectedRoot)
                    rootSeen = true
                }
                if (parser.depth == 2 && name == "actor") {
                    actor = true
                    actorName = ""
                    actorRole = ""
                }
                field = when {
                    parser.depth == 3 && actor && name in setOf("name", "role") -> name
                    parser.depth != 2 -> null
                    name == "uniqueid" && parser.getAttributeValue(null, "type").equals("imdb", true) -> "imdb"
                    name == "imdbid" || name == "id" -> "imdb"
                    name in setOf("plot", "genre", "title", "year", "studio", "premiered", "mpaa") -> name
                    else -> null
                }
                text = StringBuilder()
            }
            XmlPullParser.TEXT, XmlPullParser.CDSECT -> if (field != null) text.append(parser.text)
            XmlPullParser.END_TAG -> {
                val value = text.toString().trim().take(4000)
                if (value.isNotEmpty()) when (val key = field) {
                    "imdb" -> if (imdbId.matches(value)) idCandidates += value
                    "genre" -> if (genres.size < 20) genres += value.take(80)
                    "name" -> actorName = value.take(160)
                    "role" -> actorRole = value.take(160)
                    "plot" -> result.put("summary", value)
                    null -> Unit
                    else -> result.put(key, value.take(250))
                }
                field = null
                if (parser.depth == 2 && parser.name == "actor") {
                    if (actorName.isNotBlank() && credits.length() < 80) {
                        credits.put(JSONObject().put("name", actorName).put("role", actorRole))
                    }
                    actor = false
                }
            }
        }
    }
    require(rootSeen)
    idCandidates.singleOrNull()?.let { result.put("id", it) }
    if (genres.isNotEmpty()) result.put("genre", genres.joinToString(" · "))
    if (credits.length() > 0) result.put("credits", credits)
    result.takeIf { it.length() > 0 }
}.getOrNull()
