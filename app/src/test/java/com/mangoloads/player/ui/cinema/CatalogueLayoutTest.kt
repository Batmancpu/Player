package com.mangoloads.player.ui.cinema

import org.junit.Assert.*
import org.junit.Test

class CatalogueLayoutTest {
    @Test fun episodeCardsUseTwoThirdsOfInsetWidthAndCapOnTablets() {
        assertEquals(232, catalogueEpisodeWidth(393))
        assertEquals(184, catalogueEpisodeWidth(320))
        assertEquals(440, catalogueEpisodeWidth(1200))
        assertEquals(144, catalogueEpisodeWidth(100))
    }
    @Test fun phoneAndWideWindowsKeepReadableCards() {
        val phone = CatalogueLayout.resolve(393, 850, 1f)
        assertEquals(2, phone.gridColumns)
        assertEquals(3, phone.genreColumns)
        assertTrue(phone.posterWidthDp * 2 + 36 < 393)
        assertTrue(phone.resumeWidthDp < 393 - 36)
        assertEquals(4, CatalogueLayout.resolve(800, 440, 1f).gridColumns)
        assertEquals(5, CatalogueLayout.resolve(1200, 800, 1f).genreColumns)
    }

    @Test fun largeTypeAndNarrowWindowReduceDensity() {
        val compact = CatalogueLayout.resolve(320, 640, 1.6f)
        assertEquals(2, compact.gridColumns)
        assertEquals(2, compact.genreColumns)
        assertTrue(compact.posterWidthDp >= 116)
        assertTrue(catalogueTitleMarkHeight(1.6f) > catalogueTitleMarkHeight(1f))
        assertEquals(340, CatalogueLayout.resolve(0, 0, Float.NaN).heroHeightDp)
    }

    @Test fun resumeProgressIsTruthfulAndBounded() {
        assertNull(catalogueResumeProgress(5000L, 0L))
        assertEquals(.25f, catalogueResumeProgress(250L, 1000L)!!, .0001f)
        assertEquals(1f, catalogueResumeProgress(2000L, 1000L)!!, .0001f)
        assertEquals(0f, catalogueResumeProgress(-10L, 1000L)!!, .0001f)
    }
}
