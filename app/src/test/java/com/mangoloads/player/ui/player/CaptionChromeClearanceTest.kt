package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptionChromeClearanceTest {
    @Test fun reserveClearsBottomAnchorsAndDoesNotAddToSavedPlacement() {
        assertEquals(CaptionViewportLayout(60, 0f), captionViewportLayout(.08f, 0f, 60, 300))
        val withLetterbox = captionViewportLayout(.08f, .20f, 60, 300)
        assertEquals(60, withLetterbox.bottomInsetPx)
        assertEquals(.10f, withLetterbox.remainingBottomFraction, .0001f)
        assertEquals(CaptionViewportLayout(0, .08f), captionViewportLayout(.08f, 0f, 0, 300))
        assertEquals(CaptionViewportLayout(0, .08f), captionViewportLayout(.08f, 0f, 60, 0))
    }

    @Test fun capLeavesMoreThanHalfEvenOnAnUnusuallyShortViewport() {
        assertEquals(CaptionViewportLayout(43, 0f), captionViewportLayout(.10f, 0f, 80, 90))
    }
}
