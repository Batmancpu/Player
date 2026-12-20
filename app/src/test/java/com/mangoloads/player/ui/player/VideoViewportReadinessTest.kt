package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class VideoViewportReadinessTest {
    @Test fun fitWaitsForActualPictureGeometry() {
        assertFalse(videoViewportReady(0, 0, 1920, 1080, 1f, true))
        assertFalse(videoViewportReady(1080, 2400, 1920, 1080, 1f, true))
        assertTrue(videoViewportReady(1080, 608, 1920, 1080, 1f, true))
        assertTrue(videoViewportReady(1080, 1920, 1080, 1920, 1f, true))
        assertFalse(videoViewportReady(1080, 608, 0, 0, 1f, true))
        assertFalse(videoViewportReady(1080, 608, 1920, 1080, Float.NaN, true))
        assertTrue(videoViewportReady(1080, 2400, 1920, 1080, 1f, false))
    }
}
