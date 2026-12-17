package com.mangoloads.player.ui.player

import androidx.media3.common.C
import org.junit.Assert.*
import org.junit.Test

class TrailerHeroPolicyTest {
    @Test fun onlyBoundedSeekableSourcesUseTheMiddleEightyPercent() {
        assertEquals(TrailerHeroWindow(3_000, 27_000), trailerHeroWindow(30_000, seekable = true))
        assertEquals(TrailerHeroWindow(251, 2_260), trailerHeroWindow(2_511, seekable = true))
        assertNull(trailerHeroWindow(30_000, seekable = false))
        assertNull(trailerHeroWindow(C.TIME_UNSET, seekable = true))
        assertNull(trailerHeroWindow(2_499, seekable = true))
        assertNull(trailerHeroWindow(300_001, seekable = true))
    }

    @Test fun wideFootageUsesBoundedMovingRegionInsteadOfReflectedLowerBand() {
        val wide = heroVideoFraming(360f, 667f, 16f / 9f, true)
        assertEquals(354.375f, wide.height, .01f)
        assertTrue(wide.feather)
        val portrait = heroVideoFraming(360f, 667f, 9f / 16f, true)
        assertEquals(667f, portrait.height, .01f)
        assertFalse(portrait.feather)
        val landscape = heroVideoFraming(667f, 360f, 16f / 9f, true)
        assertEquals(360f, landscape.height, .01f)
        assertFalse(landscape.feather)
        assertEquals(HeroVideoFraming(667f, false), heroVideoFraming(360f, 667f, 16f / 9f, false))
    }

    @Test fun visibilityUsesActualIntersectionAndHandlesShortLandscapeViewport() {
        assertTrue(trailerHeroViewportReady(600, 0, 0, 320))
        assertTrue(trailerHeroViewportReady(400, -100, 0, 500))
        assertFalse(trailerHeroViewportReady(400, -101, 0, 500))
        assertFalse(trailerHeroViewportReady(400, 600, 0, 500))
        assertFalse(trailerHeroViewportReady(0, 0, 0, 500))
        assertFalse(trailerHeroViewportReady(400, 0, 500, 0))
    }
}
