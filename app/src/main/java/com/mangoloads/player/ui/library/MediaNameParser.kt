package com.mangoloads.player.ui.library

/**
 * Deterministic local filename interpretation. This parser never accesses the network
 * and deliberately leaves ambiguous or unrecognizable files under their original names.
 */
internal sealed interface ParsedMediaName {
    data class Movie(val title: String, val year: Int?) : ParsedMediaName
    data class Episode(
        val series: String,
        val season: Int,
        val episode: Int,
        val year: Int? = null,
    ) : ParsedMediaName
    data class Unrecognized(val originalName: String) : ParsedMediaName
}

internal object MediaNameParser {
    private val sxxExx = Regex("""(?i)\bS(\d{1,2})[ ._-]*E(\d{1,3})\b""")
    private val oneByTwo = Regex("""(?i)\b(\d{1,2})x(\d{1,3})\b""")
    private val seasonNumber = Regex("""(?i)\bseason[ ._-]*(\d{1,2})[ ._-]+(?:episode[ ._-]*)?(\d{1,3})\b""")
    private val yearPattern = Regex("""\b(19\d{2}|20\d{2})\b""")
    private val multiEpisode = Regex(
        """(?i)\b(?:S\d{1,2}[ ._-]*E\d{1,3}[ ._-]*(?:E\d{1,3}|-[ ._-]*E?\d{1,3})|\d{1,2}x\d{1,3}[ ._-]*(?:x\d{1,3}|-[ ._-]*\d{1,3}))\b"""
    )
    private val releaseNoise = Regex(
        """(?i)\b(?:2160p|1080p|720p|480p|4k|uhd|hdr10\+?|hdr|dv|bluray|brrip|bdrip|web[ ._-]?dl|webrip|dvdrip|remux|x264|x265|h264|h265|hevc|av1|aac|ac3|dts|atmos|dolby|avc|mpe?g4|divx|xvid|10bit|dual[ ._-]+audio|multi[ ._-]+audio|(?:full|complete)[ ._-]+movie|proper|repack|extended|yify|rarbg)\b"""
    )
    private val releaseYear = Regex("""(?i)\b(?:19|20|[7-9]\d)\s*[-–]\s*(\d{2})\b""")
    private val spaces = Regex("""\s+""")
    fun parse(fileName: String): ParsedMediaName {
        val extension = LocalMediaFileTypes.extensionOf(fileName)
        val stem = if (extension in LocalMediaFileTypes.videoExtensions) fileName.dropLast(extension.length + 1) else fileName
        val cleanStem = stem.replace(Regex("""[._]+"""), " ")
            .replace(Regex("""[\[\]()]"""), " ")
            .replace(spaces, " ")
            .trim()

        if (multiEpisode.containsMatchIn(cleanStem)) return ParsedMediaName.Unrecognized(fileName)
        val match = sxxExx.find(cleanStem) ?: oneByTwo.find(cleanStem) ?: seasonNumber.find(cleanStem)
        if (match != null) {
            val label = normalizeTitle(cleanStem.substring(0, match.range.first))
            val yearMatch = yearPattern.findAll(label).lastOrNull { it.range.first > 0 && it.range.last == label.lastIndex }
            val title = yearMatch?.let { label.substring(0, it.range.first).trim() } ?: label
            val season = match.groupValues[1].toIntOrNull()
            val episode = match.groupValues[2].toIntOrNull()
            if (title.isNotBlank() && season != null && episode != null && episode > 0) {
                return ParsedMediaName.Episode(title, season, episode, yearMatch?.value?.toInt())
            }
            return ParsedMediaName.Unrecognized(fileName)
        }

        // Tags after the title often contain encoding, language and upload information.
        val releasePart = releaseNoise.find(cleanStem)?.range?.first?.let(cleanStem::take) ?: cleanStem
        val compactYear = releaseYear.find(releasePart)?.takeIf { it.range.first > 0 }
        val fullYear = yearPattern.findAll(releasePart).lastOrNull { it.range.first > 0 }
        val yearMatch = compactYear ?: fullYear
        val title = normalizeTitle(yearMatch?.let { releasePart.substring(0, it.range.first) } ?: releasePart)
        val year = compactYear?.let { match ->
            val startTwo = match.value.take(2).toIntOrNull() ?: 0
            val endTwo = match.groupValues[1].toInt()
            val century = when {
                match.value.startsWith("20") -> 2000
                match.value.startsWith("19") -> if (endTwo < 50 && startTwo >= 19) 2000 else 1900
                endTwo < startTwo -> 2000
                else -> 1900
            }
            century + endTwo
        } ?: fullYear?.value?.toInt()
        if (title.isBlank()) return ParsedMediaName.Unrecognized(fileName)
        return ParsedMediaName.Movie(title, year)
    }

    private fun normalizeTitle(raw: String): String {
        val beforeNoise = releaseNoise.find(raw)?.range?.first?.let(raw::take) ?: raw
        return beforeNoise.replace(Regex("""[._\-]+"""), " ")
            .replace(spaces, " ")
            .trim(' ', '-', '.', '[', ']', '(', ')')
    }
}

