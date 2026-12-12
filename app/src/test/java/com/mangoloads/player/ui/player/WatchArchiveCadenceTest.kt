package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class WatchArchiveCadenceTest {
    @Test fun verificationBoundaryAndPausesProduceOnlyObservedAbsoluteTime() {
        val cadence = WatchArchiveCadence(5_000)
        val offered = mutableListOf<Pair<Long, Boolean>>()
        fun offer(total: Long, closed: Boolean): Boolean = offered.add(total to closed)
        assertFalse(cadence.consider(4_000, force = true, final = false, admit = ::offer))
        assertFalse(cadence.consider(25_000, force = false, final = false, admit = ::offer))
        assertTrue(cadence.consider(30_000, force = false, final = false, admit = ::offer))
        assertFalse(cadence.consider(30_000, force = true, final = false, admit = ::offer))
        assertTrue(cadence.consider(30_150, force = true, final = false, admit = ::offer))
        assertTrue(cadence.consider(30_150, force = true, final = true, admit = ::offer))
        assertFalse(cadence.consider(40_000, force = true, final = false, admit = ::offer))
        assertEquals(listOf(25_000L to false, 25_150L to false, 25_150L to true), offered)
    }

    @Test fun aRejectedQueueOfferDoesNotLoseTheUncommittedTotal() {
        val cadence = WatchArchiveCadence(0)
        assertFalse(cadence.consider(25_000, force = false, final = false) { _, _ -> false })
        assertTrue(cadence.consider(25_500, force = false, final = false) { total, closed ->
            total == 25_500L && !closed
        })
    }

    @Test fun newlyObservedCompletionFlushesWithoutInventingAnotherMillisecond() {
        val cadence = WatchArchiveCadence(0)
        assertTrue(cadence.consider(30_000, force = false, final = false) { time, _ -> time == 30_000L })
        assertTrue(cadence.consider(30_000, force = false, final = false, completed = true) { time, _ -> time == 30_000L })
        assertFalse(cadence.consider(30_000, force = true, final = false, completed = true) { _, _ -> true })
    }

}
