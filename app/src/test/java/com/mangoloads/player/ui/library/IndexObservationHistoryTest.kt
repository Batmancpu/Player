package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.io.IOException
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class IndexObservationHistoryTest {
    private val a = edition("fixture-a")
    private val b = edition("fixture-b")
    private val start = LocalDate.of(2026, 12, 12)
    private fun edition(id: String) = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("test-scope", id, 51, 27))

    @Test fun repeatedCompleteScansAreStableAndMissingItemsKeepTheirLastObservedDay() {
        val original = IndexObservationHistory().afterCommittedScan(listOf(a, b), start)
        assertSame(original, original.afterCommittedScan(listOf(b, a), start))
        val disappeared = original.afterCommittedScan(listOf(b), start.plusDays(1))
        assertEquals(EditionIndexObservation(start, start, false), disappeared.editions[a])
        assertEquals(EditionIndexObservation(start, start.plusDays(1), true), disappeared.editions[b])
        val returned = disappeared.afterCommittedScan(listOf(a, b), start.plusDays(2))
        assertEquals(EditionIndexObservation(start, start.plusDays(2), true), returned.editions[a])
    }

    @Test fun missingOrBackwardClockNeverInventsFirstDatesOrRedatesHistory() {
        val original = IndexObservationHistory().afterCommittedScan(listOf(a), start)
        val rolledBack = original.afterCommittedScan(listOf(a, b), start.minusDays(1))
        assertEquals(start, rolledBack.lastTrustedDay)
        assertEquals(EditionIndexObservation(start, start, true), rolledBack.editions[a])
        assertEquals(EditionIndexObservation(null, null, true), rolledBack.editions[b])
        assertSame(rolledBack, rolledBack.afterCommittedScan(listOf(a, b), null))
        val restoredClock = rolledBack.afterCommittedScan(listOf(a, b), start.plusDays(1))
        assertEquals(EditionIndexObservation(null, start.plusDays(1), true), restoredClock.editions[b])
    }

    @Test fun boundRefusalAndDuplicateInputsLeaveThePreviousHistoryIntact() {
        val original = IndexObservationHistory().afterCommittedScan(listOf(a), start, 1)
        assertThrows(IOException::class.java) {
            original.afterCommittedScan(listOf(b), start.plusDays(1), 1)
        }
        assertThrows(IOException::class.java) {
            original.afterCommittedScan(listOf(a, a), start)
        }
        assertEquals(mapOf(a to EditionIndexObservation(start, start, true)), original.editions)
    }
}
