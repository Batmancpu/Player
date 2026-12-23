package com.mangoloads.player.data.metadata

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MetadataSanitizerAndParserTest {

    @Test
    fun sanitizer_stripsAttributionAndCitations() {
        val raw = "A brilliant heist film [1]. From Wikipedia, the free encyclopedia.\n" +
            "This article is licensed under CC-BY-SA 4.0.\n" +
            "Description above from the Wikipedia article Inception, licensed under CC-BY-SA."
        val cleaned = MetadataSanitizer.sanitizeText(raw)!!
        assertFalse(cleaned.contains("Wikipedia", ignoreCase = true))
        assertFalse(cleaned.contains("CC-BY-SA", ignoreCase = true))
        assertFalse(cleaned.contains("[1]"))
        assertTrue(cleaned.startsWith("A brilliant heist film"))
    }

    @Test
    fun sanitizer_stripsHtmlTagsAndEntities() {
        val raw = "<p>Walter White &amp; Jesse Pinkman&#39;s <i>wild</i> ride.</p>"
        val cleaned = MetadataSanitizer.sanitizeText(raw)!!
        assertEquals("Walter White & Jesse Pinkman's wild ride.", cleaned)
    }

    @Test
    fun parser_extractsMovieTitleAndYear() {
        val parsed = ReleaseFilenameParser.parse("Dunkirk.2017.2160p.UHD.BluRay.x265.HDR.Atmos-RARBG.mkv")
        assertFalse(parsed.isTv)
        assertEquals("Dunkirk", parsed.title)
        assertEquals(2017, parsed.year)
    }

    @Test
    fun parser_preservesYearTitleMovies() {
        val parsed = ReleaseFilenameParser.parse("1917.2019.1080p.BluRay.x264.mp4")
        assertFalse(parsed.isTv)
        assertEquals("1917", parsed.title)
        assertEquals(2019, parsed.year)
    }

    @Test
    fun parser_extractsTvEpisodeNumbers() {
        val parsed = ReleaseFilenameParser.parse("Breaking.Bad.S01E02.1080p.WEB-DL.mkv")
        assertTrue(parsed.isTv)
        assertEquals("Breaking Bad", parsed.title)
        assertEquals(1, parsed.season)
        assertEquals(2, parsed.episode)
    }

    @Test
    fun subdl_joinsDownloadUrlWithoutDoubleSlash() {
        assertEquals(
            "https://dl.subdl.com/subtitle/123-456.zip",
            SubdlApiClient.buildDownloadUrl("/subtitle/123-456.zip"),
        )
    }
}
