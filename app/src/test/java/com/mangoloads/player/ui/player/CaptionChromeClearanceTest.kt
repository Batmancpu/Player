package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptionChromeClearanceTest {
    @Test fun bottomChromeUsesTheViewportHeightAndDoesNotAddToSavedPlacement() {
        assertEquals(.20f, captionBottomFraction(.08f, 0f, 60, 300), .0001f)
        assertEquals(.28f, captionBottomFraction(.08f, .20f, 60, 300), .0001f)
        assertEquals(.08f, captionBottomFraction(.08f, 0f, 0, 300), .0001f)
        assertEquals(.08f, captionBottomFraction(.08f, 0f, 60, 0), .0001f)
    }

    @Test fun evenUnusuallyShortViewportsDoNotPushCuesIntoTheUpperHalf() {
        assertEquals(.48f, captionBottomFraction(.10f, 0f, 80, 90), .0001f)
    }
}
