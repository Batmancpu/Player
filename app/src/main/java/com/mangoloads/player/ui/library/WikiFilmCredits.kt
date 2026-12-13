package com.mangoloads.player.ui.library

import com.mangoloads.player.io.readBoundedUtf8
import android.net.Uri
import android.text.Html
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URL
import javax.net.ssl.HttpsURLConnection

private const val MAX_WIKIDATA_RESPONSE_BYTES = 2 * 1024 * 1024

private val itemId = Regex("Q[1-9][0-9]*")

/** Uses a verified film ID and the exact person IDs on its Wikidata statements. */
internal fun fetchWikiFilmCredits(imdbId: String): JSONArray {
    require(imdbId.matches(Regex("tt[0-9]+")))
    val matches = wikiObject("www.wikidata.org", "action" to "query", "list" to "search",
        "srsearch" to "haswbstatement:P345=$imdbId", "srlimit" to "5")
        .getJSONObject("query").getJSONArray("search")
    val ids = matches.objects().map { it.optString("title") }.filter(itemId::matches)
    if (ids.isEmpty()) return JSONArray()
    val titles = wikiEntities(ids)
    val movie = ids.mapNotNull { titles.optJSONObject(it)?.optJSONObject("claims") }
        .singleOrNull { imdbId in it.statementValues("P345").filterIsInstance<String>() } ?: return JSONArray()
    val credits = listOf("P161" to "Cast", "P57" to "Director", "P58" to "Writer").flatMap { (property, role) ->
        movie.optJSONArray(property).objects().take(if (property == "P161") 18 else 4).mapNotNull { statement ->
            val id = statement.optJSONObject("mainsnak")?.optJSONObject("datavalue")
                ?.optJSONObject("value")?.optString("id")?.takeIf(itemId::matches) ?: return@mapNotNull null
            val roleLabel = statement.optJSONObject("qualifiers")?.optJSONArray("P4633").objects()
                .firstNotNullOfOrNull { it.optJSONObject("datavalue")?.optString("value")?.takeIf(String::isNotBlank) }
            id to (roleLabel ?: role)
        }
    }.distinct()
    if (credits.isEmpty()) return JSONArray()
    val people = wikiEntities(credits.map { it.first }.distinct())
    val files = credits.mapNotNull { (id) -> people.optJSONObject(id)?.photoFile() }.distinct()
    val portraits = if (files.isNotEmpty()) commonsPortraits(files) else emptyMap()
    return JSONArray().apply {
        for ((id, role) in credits) {
            val person = people.optJSONObject(id) ?: continue
            val labels = person.optJSONObject("labels")
            val name = listOf("en", "en-gb", "mul").firstNotNullOfOrNull { language ->
                labels?.optJSONObject(language)?.optString("value")?.takeIf(String::isNotBlank)
            }.orEmpty()
            if (name.isBlank()) continue
            val file = person.photoFile()
            val photo = portraits[file]
            val claims = person.optJSONObject("claims")
            put(JSONObject().put("personId", id).put("name", name).put("role", role)
                .put("portraitResolved", photo != null || (claims != null && !claims.has("P18")))
                .put("portrait", photo?.url.orEmpty())
                .put("portraitCredit", photo?.credit.orEmpty())
                .put("portraitPage", photo?.page.orEmpty()))
        }
    }
}

private fun wikiEntities(ids: List<String>): JSONObject =
    wikiObject("www.wikidata.org", "action" to "wbgetentities", "ids" to ids.joinToString("|"),
        "props" to "claims|labels", "languages" to "en|en-gb|mul").getJSONObject("entities")

private fun JSONObject.photoFile(): String? =
    optJSONObject("claims")?.statementValues("P18")?.filterIsInstance<String>()
        ?.firstOrNull { it.isNotBlank() && it.length <= 220 && '|' !in it }
        ?.replace('_', ' ')

private fun JSONObject.statementValues(property: String): List<Any> =
    optJSONArray(property).objects().mapNotNull {
        it.optJSONObject("mainsnak")?.optJSONObject("datavalue")?.opt("value")
    }

private data class CommonsPortrait(val url: String, val credit: String, val page: String)

private fun commonsPortraits(files: List<String>): Map<String, CommonsPortrait> {
    val query = wikiObject("commons.wikimedia.org", "action" to "query", "prop" to "imageinfo",
        "titles" to files.joinToString("|") { "File:$it" }, "iiprop" to "url|extmetadata", "iiurlwidth" to "240",
        "redirects" to "1").getJSONObject("query")
    val pages = query.getJSONObject("pages")
    val aliases = (query.optJSONArray("normalized").objects() + query.optJSONArray("redirects").objects())
        .associate { it.optString("from") to it.optString("to") }
    val canonical = buildMap {
        for (key in pages.keys()) {
            val entry = pages.optJSONObject(key) ?: continue
            val photo = entry.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
            val metadata = photo.optJSONObject("extmetadata") ?: continue
            val credit = commonsPortraitCredit(metadata) ?: continue
            val url = photo.optString("thumburl").substringBefore('?')
            val page = photo.optString("descriptionurl")
            if (!onHttpsHost(url, "upload.wikimedia.org", "thumb.wikimedia.org") ||
                !onHttpsHost(page, "commons.wikimedia.org")
            ) continue
            put(entry.optString("title"), CommonsPortrait(url, credit, page))
        }
    }
    return buildMap {
        for (file in files) {
            var title = "File:$file"
            repeat(5) { title = aliases[title] ?: title }
            canonical[title]?.let { put(file, it) }
        }
    }
}

private val commonsAttributionLicense = Regex("""CC BY(?:-SA)? (?:1[.]0|2[.][05]|3[.]0|4[.]0)""")
private val commonsCcZero = setOf("CC0", "CC0 1.0", "CC0 1.0 Universal")

/** A verified file page is still required separately; this validates the complete readable credit. */
internal fun commonsPortraitCredit(metadata: JSONObject): String? {
    fun field(name: String): String =
        (metadata.optJSONObject(name)?.opt("value") as? String).orEmpty().trim()

    fun plain(html: String): String? {
        if (html.length > 4_096) return null
        val text = Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT).toString().trim()
        return text.takeIf { it.length <= 480 }
    }

    // File-specific reuse restrictions are distinct from the copyright license.
    if (metadata.has("Restrictions")) {
        val restrictions = metadata.optJSONObject("Restrictions")?.opt("value")
        if (restrictions !is JSONArray || restrictions.length() != 0) return null
    }
    val license = field("LicenseShortName")
    val attributionLicense = commonsAttributionLicense.matches(license)
    if (!attributionLicense && license !in commonsCcZero &&
        !license.equals("Public domain", ignoreCase = true)
    ) return null
    val needsCredit = attributionLicense ||
        metadata.optJSONObject("AttributionRequired")?.optString("value").equals("true", ignoreCase = true)
    val customField = metadata.optJSONObject("Attribution")?.opt("value")
    if (metadata.has("Attribution") && customField !is String) return null
    val custom = (customField as? String).orEmpty().trim()
    val credit = if (custom.isNotEmpty()) {
        // A designated credit replaces the Artist + Credit pair, not just the artist.
        plain(custom) ?: return null
    } else {
        val artist = plain(field("Artist")) ?: return null
        if (needsCredit && artist.isBlank()) return null
        val source = plain(field("Credit")) ?: return null
        listOf(artist, source).filter(String::isNotBlank).distinct().joinToString(" · ")
    }
    if (needsCredit && credit.isBlank()) return null
    // Do not truncate a required creator line to make the photo fit.
    return listOf(credit, license).filter(String::isNotBlank).joinToString(" · ").takeIf { it.length <= 480 }
}

private fun onHttpsHost(address: String, vararg hosts: String): Boolean {
    val uri = runCatching { URI(address) }.getOrNull() ?: return false
    return uri.scheme == "https" && uri.host in hosts && uri.userInfo == null
}

private fun JSONArray?.objects(): List<JSONObject> =
    (0 until (this?.length() ?: 0)).mapNotNull { this?.optJSONObject(it) }

private fun wikiObject(host: String, vararg parameters: Pair<String, String>): JSONObject {
    val uri = Uri.Builder().scheme("https").authority(host).path("w/api.php").appendQueryParameter("format", "json")
    for ((name, value) in parameters) uri.appendQueryParameter(name, value)
    val connection = URL(uri.build().toString()).openConnection() as HttpsURLConnection
    connection.instanceFollowRedirects = false
    connection.connectTimeout = 6000
    connection.readTimeout = 6000
    connection.setRequestProperty("User-Agent", "brrPlayer/1.0 (https://github.com/Batmancpu/Player) Android")
    return try {
        if (connection.responseCode != 200) throw java.io.IOException("Wikimedia metadata response ${connection.responseCode}")
        connection.inputStream.use { JSONObject(it.readBoundedUtf8(MAX_WIKIDATA_RESPONSE_BYTES)) }
    } finally {
        connection.disconnect()
    }
}
