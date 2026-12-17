package com.mangoloads.player.ui.cinema

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeActivationTest {
    private fun HomeActivationState.tap(compact: Boolean = false, top: Boolean = true,
                                       returning: Boolean = false, busy: Boolean = false, now: Long = 1000) =
        activate(compact, top, returning, busy, now, 300)

    @Test fun compactDeepHomeRequiresThreeDistinctActivations() {
        val (expand, afterExpand) = HomeActivationState().tap(compact = true, top = false)
        assertEquals(HomeActivationAction.EXPAND, expand)
        val (scroll, afterScroll) = afterExpand.tap(top = false, now = 1200)
        assertEquals(HomeActivationAction.RETURN_TO_TOP, scroll)
        assertEquals(HomeActivationState(), afterScroll)
        val (refresh, reset) = HomeActivationState.armAfterStep(1800).tap(now = 1900)
        assertEquals(HomeActivationAction.REFRESH, refresh)
        assertEquals(HomeActivationState(), reset)
    }

    @Test fun compactTopExpandsThenRefreshesAndExpandedTopRequiresQuickPair() {
        val (expand, afterExpand) = HomeActivationState().tap(compact = true)
        assertEquals(HomeActivationAction.EXPAND, expand)
        assertEquals(HomeActivationAction.REFRESH, afterExpand.tap(now = 2200).first)
        val (arm, armed) = HomeActivationState().tap()
        assertEquals(HomeActivationAction.ARM, arm)
        assertEquals(HomeActivationAction.REFRESH, armed.tap(now = 1250).first)
        assertEquals(HomeActivationAction.ARM, armed.tap(now = 1301).first)
    }

    @Test fun interruptedReturnAndBusyRefreshCannotScan() {
        val armed = HomeActivationState.armAfterStep(1000)
        assertEquals(HomeActivationAction.RETURN_TO_TOP, armed.tap(top = false, returning = true).first)
        assertEquals(HomeActivationAction.NONE, armed.tap(busy = true).first)
        assertEquals(HomeActivationAction.ARM, HomeActivationState().tap().first)
    }
}
