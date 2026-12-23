package com.mangoloads.player.data.metadata

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal data class WikiEditorialData(
    val summary: String? = null,
    val production: String? = null,
    val reception: String? = null,
    val legacy: String? = null,
    val rawJson: String? = null,
)

/**
 * Keyless Wikipedia REST & Action API client.
 * Sends mandatory User-Agent header and sanitizes all extracted text via MetadataSanitizer.
 */
internal object WikipediaApiClient {
    private const val USER_AGENT = "OfflineCinemaPlayer/1.0 (Android; PersonalMediaLibrary)"
    private const val TIMEOUT_MS = 12_000

    suspend fun fetchEditorial(
        title: String,
        year: Int?,
        isTv: Boolean,
        wikidataId: String? = null,
    ): WikiEditorialData? = withContext(Dispatchers.IO) {
        val pageTitle = resolvePageTitle(title, year, isTv, wikidataId) ?: return@withContext null
        val encodedTitle = URLEncoder.encode(pageTitle.replace(' ', '_'), "UTF-8")

        val summaryJson = get("https://en.wikipedia.org/api/rest_v1/page/summary/$encodedTitle")
        val summary = summaryJson?.let {
            runCatching { MetadataSanitizer.sanitizeText(JSONObject(it).optString("extract")) }.getOrNull()
        }

        val extractsJson = get(
            "https://en.wikipedia.org/w/api.php?action=query&prop=extracts&explaintext=1&titles=" +
                "${URLEncoder.encode(pageTitle, "UTF-8")}&format=json",
        )
        val fullText = extractsJson?.let { extractPageText(it) }.orEmpty()
        val production = extractSection(fullText, listOf("Production", "Development"))
        val reception = extractSection(fullText, listOf("Reception", "Critical response"))
        val legacy = extractSection(fullText, listOf("Legacy"))

        if (summary == null && production == null && reception == null && legacy == null) {
            return@withContext null
        }
        WikiEditorialData(
            summary = summary,
            production = production,
            reception = reception,
            legacy = legacy,
            rawJson = summaryJson,
        )
    }

    private fun resolvePageTitle(title: String, year: Int?, isTv: Boolean, wikidataId: String?): String? {
        if (!wikidataId.isNullOrBlank()) {
            val body = get("https://www.wikidata.org/wiki/Special:EntityData/$wikidataId.json")
            if (body != null) {
                val enwikiTitle = runCatching {
                    JSONObject(body)
                        .optJSONObject("entities")
                        ?.optJSONObject(wikidataId)
                        ?.optJSONObject("sitelinks")
                        ?.optJSONObject("enwiki")
                        ?.optString("title")
                        ?.takeIf { it.isNotBlank() }
                }.getOrNull()
                if (enwikiTitle != null) return enwikiTitle
            }
        }
        val hint = if (isTv) "TV series" else "film"
        val query = if (year != null) "\"$title\" ($year $hint)" else "\"$title\" $hint"
        val searchBody = get(
            "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=${URLEncoder.encode(query, "UTF-8")}&format=json&srlimit=1",
        ) ?: return null
        return runCatching {
            JSONObject(searchBody)
                .optJSONObject("query")
                ?.optJSONArray("search")
                ?.optJSONObject(0)
                ?.optString("title")
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    private fun extractPageText(rawJson: String): String = runCatching {
        val pages = JSONObject(rawJson).optJSONObject("query")?.optJSONObject("pages") ?: return ""
        val keys = pages.keys()
        if (!keys.hasNext()) return ""
        val firstKey = keys.next()
        pages.optJSONObject(firstKey)?.optString("extract").orEmpty()
    }.getOrDefault("")

    private fun extractSection(fullText: String, sectionNames: List<String>): String? {
        if (fullText.isBlank()) return null
        for (name in sectionNames) {
            val regex = Regex("(?im)^==\\s*${Regex.escape(name)}\\s*==\\s*$")
            val match = regex.find(fullText) ?: continue
            val after = fullText.substring(match.range.last + 1)
            val nextHeader = Regex("(?m)^==\\s*[^=]+\\s*==\\s*$").find(after)
            val rawSection = if (nextHeader != null) after.substring(0, nextHeader.range.first) else after
            val cleaned = MetadataSanitizer.sanitizeText(rawSection)
            if (!cleaned.isNullOrBlank()) {
                return cleaned.take(1200).let {
                    if (cleaned.length > 1200) it.substringBeforeLast(' ', it) + "…" else it
                }
            }
        }
        return null
    }

    private fun get(urlStr: String): String? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/json")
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
}
