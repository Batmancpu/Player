package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptionMenuExclusionTest {
    @Test fun prefersReadableSideLane() {
        assertEquals(CaptionExclusionInsets(right = 308),
            captionMenuExclusion(800, 400, 500, 100, 792, 380, 180, 8))
    }
    @Test fun reservesBoundedBottomWhenNarrow() {
        assertEquals(CaptionExclusionInsets(bottom = 192),
            captionMenuExclusion(360, 400, 100, 100, 352, 380, 180, 8))
        assertEquals(CaptionExclusionInsets(), captionMenuExclusion(360, 400, 400, 100, 500, 380, 180, 8))
    }
}
