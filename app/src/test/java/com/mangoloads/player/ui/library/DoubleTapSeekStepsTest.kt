package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.DoubleTapSeekDirection
import com.mangoloads.player.ui.player.DoubleTapSeekSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DoubleTapSeekStepsTest {
    @Test fun keepsTenSecondDefaultsForExistingInstallations() {
        val options = DoubleTapSeekSteps(null, null)
        assertEquals(-10_000L, options.deltaMs(DoubleTapSeekDirection.BACK))
        assertEquals(10_000L, options.deltaMs(DoubleTapSeekDirection.FORWARD))
    }

    @Test fun supportsDifferentSignedDistancesForTouchAndAccessibility() {
        val options = DoubleTapSeekSteps(5, 20)
        assertEquals(5, options.seconds(DoubleTapSeekDirection.BACK))
        assertEquals(20, options.seconds(DoubleTapSeekDirection.FORWARD))
        assertEquals(-5_000L, options.deltaMs(DoubleTapSeekDirection.BACK))
        assertEquals(20_000L, options.deltaMs(DoubleTapSeekDirection.FORWARD))
    }

    @Test fun invalidSavedValuesFallBackOnlyForThatDirection() {
        val options = DoubleTapSeekSteps(Int.MIN_VALUE, 60)
        assertEquals(-10_000L, options.deltaMs(DoubleTapSeekDirection.BACK))
        assertEquals(60_000L, options.deltaMs(DoubleTapSeekDirection.FORWARD))
        assertFalse(DoubleTapSeekSteps.isSupported(0))
        assertFalse(DoubleTapSeekSteps.isSupported(99))
    }
}
