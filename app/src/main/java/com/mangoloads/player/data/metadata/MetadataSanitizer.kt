package com.mangoloads.player.data.metadata

/**
 * Mandatory sanitizer run on all fetched text BEFORE saving and BEFORE rendering.
 * Strips Wikipedia/CC-BY-SA attribution lines and citation markers.
 */
internal object MetadataSanitizer {
    private val attributionPatterns = listOf(
        Regex("(?im)\\s*Description above from the Wikipedia article[\\s\\S]*$"),
        Regex("(?im)\\s*From Wikipedia,?\\s*the free encyclopedia\\.?"),
        Regex("(?im)^.*licensed under\\s+CC[- ]?BY[- ]?SA.*$"),
        Regex("(?im)^.*Full list of contributors on Wikipedia.*$"),
        Regex("(?im)\\s*Source:\\s*Wikipedia.*$"),
        Regex("(?i)\\[citation needed\\]"),
        Regex("(?i)\\[note \\d+\\]"),
        Regex("\\[\\d+\\]"),
    )

    private val htmlTagPattern = Regex("<[^>]*>")
    private val extraNewlines = Regex("\\n{3,}")

    fun sanitizeText(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        var cleaned: String = htmlTagPattern.replace(raw, "")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
        for (pattern in attributionPatterns) {
            cleaned = pattern.replace(cleaned, "")
        }
        cleaned = extraNewlines.replace(cleaned, "\n\n").trim()
        return cleaned.ifBlank { null }
    }

    fun extractSpoilerFreeHook(tagline: String?, overview: String?, maxChars: Int = 180): String {
        val cleanOverview = sanitizeText(overview).orEmpty()
        val sentences = cleanOverview.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        val opener = buildString {
            for (sentence in sentences.take(2)) {
                val candidate = if (isEmpty()) sentence else "$this $sentence"
                if (candidate.length <= maxChars || isEmpty()) {
                    clear()
                    append(candidate)
                } else {
                    break
                }
            }
        }.trim()
        val cleanTagline = sanitizeText(tagline)
        return when {
            !cleanTagline.isNullOrBlank() && opener.isNotBlank() -> "$cleanTagline — $opener"
            !cleanTagline.isNullOrBlank() -> cleanTagline
            else -> opener
        }
    }
}
