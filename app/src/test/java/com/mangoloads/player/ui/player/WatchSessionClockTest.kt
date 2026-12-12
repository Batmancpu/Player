package com.mangoloads.player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Test

class WatchSessionClockTest {
    @Test fun onlyConfirmedPlaybackContributesAcrossBufferAndPause() {
        val clock = WatchSessionClock()
        clock.observe(false, 500)
        assertEquals(0L, clock.playedAt(10_000))
        clock.observe(true, 10_000)
        clock.observe(false, 11_200)
        clock.observe(false, 20_000)
        clock.observe(true, 25_000)
        clock.observe(false, 26_400)
        assertEquals(2_600L, clock.playedAt(90_000))
    }

    @Test fun repeatedSignalsAndSnapshotsDoNotDoubleCount() {
        val clock = WatchSessionClock()
        clock.observe(true, 1_000)
        assertEquals(500L, clock.playedAt(1_500))
        assertEquals(500L, clock.playedAt(1_500))
        clock.observe(true, 2_000)
        clock.observe(true, 2_000)
        assertEquals(2_000L, clock.playedAt(3_000))
        assertEquals(2_000L, clock.finish(3_000))
        clock.observe(true, 3_001)
        assertEquals(2_000L, clock.finish(50_000))
    }

    @Test fun outOfOrderSignalsCannotReopenAClosedPlayingInterval() {
        val clock = WatchSessionClock()
        clock.observe(true, -1)
        assertEquals(0L, clock.playedAt(100))
        clock.observe(true, 200)
        clock.observe(false, 500)
        clock.observe(true, 300)
        assertEquals(300L, clock.finish(1_000))
    }

    @Test fun aNewSessionCannotInheritPlayingTimeFromAnEarlierSession() {
        val first = WatchSessionClock()
        first.observe(true, 100)
        assertEquals(400L, first.finish(500))
        val second = WatchSessionClock()
        assertEquals(0L, second.playedAt(600))
        second.observe(true, 800)
        assertEquals(200L, second.finish(1_000))
    }

    @Test fun totalsRemainBoundedAtExtremeMonotonicTimes() {
        val clock = WatchSessionClock()
        clock.observe(true, 0)
        clock.observe(true, Long.MAX_VALUE - 2)
        assertEquals(Long.MAX_VALUE, clock.finish(Long.MAX_VALUE))
        assertEquals(Long.MAX_VALUE, clock.playedAt(Long.MAX_VALUE))
    }
}
