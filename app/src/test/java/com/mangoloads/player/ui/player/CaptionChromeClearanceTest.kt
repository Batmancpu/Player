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

    @Test fun openingPillCanReserveMoreSpaceInLandscape() {
        assertEquals(CaptionViewportLayout(60, 0f), captionViewportLayout(.10f, 0f, 60, 90, .75f))
    }

    @Test fun capsOnlyAutomaticLiftBelowCenterTransport() {
        val lift = limitCaptionLetterboxLift(.08f, .28f, 600, 336f, .0533f)
        assertEquals(.2001f, lift, .0001f)
        assertEquals(.12f, limitCaptionLetterboxLift(.08f, .12f, 600, 336f, .0533f), .0001f)
        assertEquals(0f, limitCaptionLetterboxLift(.30f, .28f, 600, 336f, .0533f), .0001f)
        assertEquals(.28f, limitCaptionLetterboxLift(.08f, .28f, 0, 36f, .0533f), .0001f)
        assertEquals(0f, limitCaptionLetterboxLift(.08f, 0f, 600, 336f, .0533f), .0001f)
    }

    @Test fun transportUsesSideLaneOnlyWhenBelowSpaceIsInsufficient() {
        assertEquals(CaptionExclusionInsets(right = 550),
            captionTransportExclusion(804, 312, 104, 196f, 140, 180, 40, 8))
        assertEquals(CaptionExclusionInsets(),
            captionTransportExclusion(400, 640, 104, 360f, 140, 180, 64, 8))
        assertEquals(CaptionExclusionInsets(bottom = 149),
            captionTransportExclusion(360, 312, 104, 196f, 140, 180, 40, 8))
    }
}
