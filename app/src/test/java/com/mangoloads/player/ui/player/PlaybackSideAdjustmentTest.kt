package com.mangoloads.player.ui.player

import kotlin.math.abs
import org.junit.Assert.*
import org.junit.Test

class PlaybackSideAdjustmentTest {
    @Test fun oppositePhysicalSidesKeepTheCentreUnclaimed() {
        val brightness = PlaybackAdjustmentKind.forSurfaceStart(.1f)
        val volume = PlaybackAdjustmentKind.forSurfaceStart(.9f)
        assertEquals(PlaybackAdjustmentKind.WINDOW_BRIGHTNESS, brightness)
        assertEquals(PlaybackAdjustmentKind.MEDIA_VOLUME, volume)
        assertFalse(brightness!!.sliderOnLeft)
        assertTrue(volume!!.sliderOnLeft)
        for (x in listOf(.25f, .50f, .75f, Float.NaN, -1f, 2f)) {
            assertNull(PlaybackAdjustmentKind.forSurfaceStart(x))
        }
    }

    @Test fun directDragClampsValueButStretchesAndReversesContinuously() {
        fun p(value: Float) = PlaybackSidePosition.fromFraction(value)
        assertEquals(1f, p(1.30f).fraction, 0f)
        assertEquals(0f, p(-.30f).fraction, 0f)
        assertEquals(-p(.0f - .30f).stretch, p(1.30f).stretch, .0001f)
        assertTrue(p(1.20f).stretch > p(1.10f).stretch)
        assertTrue(p(1.20f).stretch - p(1.10f).stretch < p(1.10f).stretch)
        assertTrue(p(500f).stretch < 1f)
        assertTrue(abs(p(1.0001f).stretch) < .001f)
        assertEquals(0f, p(.991f).stretch, 0f)
    }

    @Test fun yCoordinatesUseTheRealTrackAndIgnoreInvalidGeometry() {
        assertEquals(.5f, PlaybackSidePosition.fromY(40f, 20f, 60f)!!.fraction, 0f)
        assertEquals(1f, PlaybackSidePosition.fromY(17f, 20f, 60f)!!.fraction, 0f)
        assertTrue(PlaybackSidePosition.fromY(64f, 20f, 60f)!!.stretch < 0f)
        assertNull(PlaybackSidePosition.fromY(Float.NaN, 20f, 60f))
        assertNull(PlaybackSidePosition.fromY(20f, 60f, 60f))
    }

    @Test fun volumeMapsAgainstLiveRangeAndTreatsFixedOrInvalidValuesAsReadOnly() {
        val level = MediaVolumeLevel(min = 2, max = 10, index = 4, fixed = false)
        assertEquals(.25f, mediaSliderFraction(level), 0f)
        assertEquals(2, mediaSliderIndex(level, -1f))
        assertEquals(6, mediaSliderIndex(level, .5f))
        assertEquals(10, mediaSliderIndex(level, 2f))
        assertNull(mediaSliderIndex(level.copy(fixed = true), .5f))
        assertNull(mediaSliderIndex(level.copy(max = 2), .5f))
        assertNull(mediaSliderIndex(level, Float.NaN))
    }
}
