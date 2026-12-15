package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LetterboxViewportTest {
    @Test fun symmetricHorizontalCropKeepsWidthAndFitsCorrectedAspect() {
        val window = checkNotNull(LetterboxInsets(96, 54, 0, 7, 0, 8).toViewport())
        assertEquals(0f, window.left, 0f)
        assertEquals(8f / 54f, window.bottom, .0001f)
        assertEquals(1f, window.width, 0f)
        assertEquals(39f / 54f, window.height, .0001f)
        assertEquals((16f / 9f) * 54f / 39f, window.adjustAspect(16f / 9f), .0001f)
    }

    @Test fun verticalCropKeepsHeightAndRejectsMixedExcessOrOneSidedMasks() {
        val window = checkNotNull(LetterboxInsets(96, 54, 9, 0, 8, 0).toViewport())
        assertEquals(9f / 96f, window.left, .0001f)
        assertEquals(1f, window.height, 0f)
        assertEquals(79f / 96f, window.width, .0001f)
        assertNull(LetterboxInsets(96, 54, 9, 7, 9, 7).toViewport())
        assertNull(LetterboxInsets(96, 54, 0, 7, 0, 0).toViewport())
        assertNull(LetterboxInsets(96, 54, 0, 16, 0, 16).toViewport())
        assertEquals(16f / 9f, LetterboxViewport.ORIGINAL.adjustAspect(16f / 9f), 0f)
    }
}
