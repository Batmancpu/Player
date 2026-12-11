package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaVolumeDragTest {
    @Test fun startsAtActualMediaIndexAndAccumulatesMotion() {
        val drag = MediaVolumeDrag(MediaVolumeLevel(0, 20, 2, false))
        assertEquals(10, drag.current.percent)
        assertNull(drag.move(.01f))
        assertEquals(3, drag.move(.02f))
        drag.observed(MediaVolumeLevel(0, 20, 3, false))
        assertEquals(15, drag.current.percent)
    }

    @Test fun fixedAndRestrictedOutputReportsPlatformReadback() {
        val fixed = MediaVolumeDrag(MediaVolumeLevel(0, 20, 8, true))
        assertNull(fixed.move(.75f))
        assertEquals(40, fixed.current.percent)
        val constrained = MediaVolumeDrag(MediaVolumeLevel(0, 20, 2, false))
        assertEquals(12, constrained.move(.5f))
        constrained.observed(MediaVolumeLevel(0, 20, 4, false))
        assertEquals(20, constrained.current.percent)
        assertNull(constrained.move(.01f))
        assertEquals(5, constrained.move(.02f))
    }

    @Test fun respectsStreamBoundsAndFollowsReversal() {
        val drag = MediaVolumeDrag(MediaVolumeLevel(2, 12, 4, false))
        assertEquals(12, drag.move(5f))
        drag.observed(MediaVolumeLevel(2, 12, 12, false))
        assertEquals(2, drag.move(-5f))
    }
}
