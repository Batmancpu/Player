package com.mangoloads.player.data.metadata

internal data class ParsedReleaseName(
    val title: String,
    val year: Int?,
    val isTv: Boolean,
    val season: Int? = null,
    val episode: Int? = null,
)

/**
 * Pure Kotlin parser for movie/TV filenames.
 * Handles TV episode patterns (S01E02, 1x02, Season 1 Episode 2),
 * strips release/codec/resolution tokens, and extracts 4-digit years safely.
 */
internal object ReleaseFilenameParser {
    private val tvPatterns = listOf(
        Regex("(?i)(?:^|[.\\s_\\-])S(\\d{1,2})E(\\d{1,3})(?:$|[.\\s_\\-])"),
        Regex("(?i)(?:^|[.\\s_\\-])(\\d{1,2})x(\\d{1,2})(?:$|[.\\s_\\-])"),
        Regex("(?i)Season[.\\s_]*(\\d{1,2})[.\\s_\\-]*Episode[.\\s_]*(\\d{1,3})"),
    )

    private val techTokenPattern = Regex(
        "(?i)(?:^|[.\\s_\\-\\[\\(])(" +
            "2160p|1080p|720p|480p|4K|UHD|BluRay|BDRip|BRRip|WEB-DL|WEBRip|HDRip|DVDRip|REMUX|" +
            "HDR10\\+?|HDR|DoVi|DV|Atmos|TrueHD|DTS(?:-HD)?|x264|x265|HEVC|H\\.?264|H\\.?265|AV1|" +
            "10bit|AAC|EAC3|DDP|YTS|RARBG|PSA|Pahe|GalaxyRG" +
            ")(?:$|[.\\s_\\-\\]\\)])",
    )

    private val yearPattern = Regex("(?<!\\d)(19\\d{2}|20\\d{2})(?!\\d)")

    fun parse(rawFileName: String): ParsedReleaseName {
        val withoutExt = rawFileName.substringBeforeLast('.')
        var isTv = false
        var season: Int? = null
        var episode: Int? = null
        var cutIndex = withoutExt.length

        for (pattern in tvPatterns) {
            val match = pattern.find(withoutExt)
            if (match != null) {
                isTv = true
                season = match.groupValues[1].toIntOrNull()
                episode = match.groupValues[2].toIntOrNull()
                cutIndex = minOf(cutIndex, match.range.first)
                break
            }
        }

        val techMatch = techTokenPattern.find(withoutExt)
        if (techMatch != null) {
            cutIndex = minOf(cutIndex, techMatch.range.first)
        }

        var working = withoutExt.substring(0, cutIndex)
            .replace('.', ' ')
            .replace('_', ' ')
            .replace(Regex("[\\[\\]()]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        var year: Int? = null
        val yearMatches = yearPattern.findAll(working).toList()
        if (yearMatches.isNotEmpty()) {
            val candidate = yearMatches.last()
            // Preserve titles that begin with a year like "1917" or "2001 A Space Odyssey".
            if (candidate.range.first > 0) {
                year = candidate.value.toIntOrNull()
                working = working.substring(0, candidate.range.first).trim()
            }
        }

        val cleanTitle = working.trim('-', ' ').ifBlank {
            withoutExt.replace('.', ' ').replace('_', ' ').trim()
        }

        return ParsedReleaseName(
            title = cleanTitle,
            year = year,
            isTv = isTv,
            season = season,
            episode = episode,
        )
    }
}
