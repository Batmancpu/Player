package com.mangoloads.player.ui.library

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeFramePolicyTest {
    @Test fun boundsDecodedSizeAndRejectsExtremeAspectRatios() {
        assertTrue(ResumeFramePolicy.safeShape(1920, 1080))
        assertTrue(ResumeFramePolicy.safeShape(1080, 1920))
        assertFalse(ResumeFramePolicy.safeShape(1920, 1200))
        assertFalse(ResumeFramePolicy.safeShape(1, 1920))
        assertFalse(ResumeFramePolicy.safeShape(0, 0))
    }

    @Test fun inaccurateOrUnknownObservedFrameDoesNotReplaceArtwork() {
        assertTrue(ResumeFramePolicy.acceptsObservedTime(8_000L, 5_500L))
        assertTrue(ResumeFramePolicy.acceptsObservedTime(8_000L, 10_500L))
        assertFalse(ResumeFramePolicy.acceptsObservedTime(8_000L, 10_501L))
        assertFalse(ResumeFramePolicy.acceptsObservedTime(8_000L, -1L))
        assertFalse(ResumeFramePolicy.acceptsObservedTime(0L, 0L))
        assertFalse(ResumeFramePolicy.acceptsObservedTime(Long.MAX_VALUE, 0L))
    }
}
