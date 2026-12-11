package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class PlaybackLaunchOriginTest {
    @Test fun revealStartsAtCapturedButtonAndEndsAtViewport() {
        val origin = requireNotNull(PlaybackLaunchOrigin.fromPixels(100f, 400f, 300f, 460f, 400, 800))
        assertEquals(PlaybackRevealBounds(.25f, .5f, .75f, .575f), origin.expanded(0f))
        assertEquals(PlaybackRevealBounds(0f, 0f, 1f, 1f), origin.expanded(1f))
        assertEquals(.125f, origin.expanded(.5f).left, .00001f)
        assertTrue(origin.compatible(800f, 1600f))
        assertFalse(origin.compatible(800f, 400f))
    }

    @Test fun detachedOrClippedSourceCannotProduceBogusOrigin() {
        assertNull(PlaybackLaunchOrigin.fromPixels(1f, 1f, 0f, 0f, 400, 800))
        assertNull(PlaybackLaunchOrigin.fromPixels(0f, 0f, 10f, 10f, 0, 0))
        assertNull(PlaybackLaunchOrigin.fromPixels(Float.NaN, 0f, 10f, 10f, 400, 800))
        assertNull(PlaybackLaunchOrigin.fromPixels(-20f, 1f, -10f, 10f, 400, 800))
    }
}
