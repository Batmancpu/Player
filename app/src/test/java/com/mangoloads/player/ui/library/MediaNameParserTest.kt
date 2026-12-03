package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaNameParserTest {
    @Test fun parsesMovieYearWithoutReleaseNoise() {
        assertEquals(
            ParsedMediaName.Movie("The Matrix", 1999),
            MediaNameParser.parse("The.Matrix.1999.1080p.BluRay.x265.mkv"),
        )
    }

    @Test fun stripsEveryIndexedVideoContainerIncludingAsfAndDivx() {
        for (extension in LocalMediaFileTypes.videoExtensions) {
            assertEquals(
                ParsedMediaName.Movie("Aurora", 2022),
                MediaNameParser.parse("Aurora.2022.$extension"),
            )
            assertEquals(
                ParsedMediaName.Movie("Aurora", 2022),
                MediaNameParser.parse("Aurora.2022.${extension.uppercase()}"),
            )
        }
    }

    @Test fun extractsTitleBeforeReleaseTagsAndRecognizesCompactYears() {
        assertEquals(ParsedMediaName.Movie("Heat", 1995), MediaNameParser.parse("Heat 90-95 AVC 2X RUS English.mkv"))
        assertEquals(ParsedMediaName.Movie("Heat", null), MediaNameParser.parse("Heat.Dolby.4K.2000.mkv"))
        assertEquals(ParsedMediaName.Movie("Rush", 2002), MediaNameParser.parse("Rush 2002 full movie.mp4"))
    }

    @Test fun parsesSxxExx() {
        assertEquals(
            ParsedMediaName.Episode("Breaking Bad", 1, 2),
            MediaNameParser.parse("Breaking.Bad.S01E02.1080p.WEB-DL.mkv"),
        )
    }

    @Test fun identifiesDatedSeriesAndPreservesNumericShowTitles() {
        assertEquals(ParsedMediaName.Episode("Severance", 2, 3, 2022), MediaNameParser.parse("Severance.2022.S02E03.2160p.mkv"))
        assertEquals(ParsedMediaName.Episode("1923", 1, 2), MediaNameParser.parse("1923.S01E02.mkv"))
    }

    @Test fun parsesOneByTwoAndSeasonEpisode() {
        assertEquals(
            ParsedMediaName.Episode("Fringe", 2, 5),
            MediaNameParser.parse("Fringe.2x05.mkv"),
        )
        assertEquals(
            ParsedMediaName.Episode("Fringe", 2, 5),
            MediaNameParser.parse("Fringe Season 2 05.mp4"),
        )
    }

    @Test fun preservesUnicodeAndNoYear() {
        assertEquals(
            ParsedMediaName.Movie("千と千尋の神隠し", null),
            MediaNameParser.parse("千と千尋の神隠し.mkv"),
        )
    }

    @Test fun neverMakesUpAnEpisodeWithoutSeries() {
        assertTrue(MediaNameParser.parse("S01E03.mkv") is ParsedMediaName.Unrecognized)
    }

    @Test fun preservesLeadingNumericTitlesAndUsesTrailingReleaseYear() {
        assertEquals(ParsedMediaName.Movie("2001 A Space Odyssey", 1968), MediaNameParser.parse("2001.A.Space.Odyssey.1968.mkv"))
        assertEquals(ParsedMediaName.Movie("1917", null), MediaNameParser.parse("1917.mkv"))
        assertEquals(ParsedMediaName.Movie("Blade Runner 2049", 2017), MediaNameParser.parse("Blade.Runner.2049.2017.mp4"))
    }

    @Test fun leavesMultiEpisodeAmbiguityUnderOriginalName() {
        for (name in listOf("Show.S01E01E02.mkv", "Show.S01E01-E02.mp4", "Show.S01E01-02.mkv", "Show.1x01-02.mkv")) {
            assertEquals(ParsedMediaName.Unrecognized(name), MediaNameParser.parse(name))
        }
    }
}

