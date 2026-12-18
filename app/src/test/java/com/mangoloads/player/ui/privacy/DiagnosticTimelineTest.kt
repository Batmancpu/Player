package com.mangoloads.player.ui.privacy

import org.junit.Assert.*
import org.junit.Test

class DiagnosticTimelineTest {
    @Test fun ringBoundsCountsAndRetainsNewestEvents() {
        val timeline = BoundedDiagnosticTimeline(2)
        timeline.record(DiagnosticStage.RESTORING, -1)
        timeline.record(DiagnosticStage.SEARCH_COMMITTED, 20, listOf(-1, 2, 3, 4))
        timeline.record(DiagnosticStage.CATALOGUE, 100_000_000)
        val events = timeline.snapshot()
        assertEquals(2, events.size)
        assertEquals(listOf(0, 2, 3), events.first().counts)
        assertEquals(86_400_000L, events.last().elapsedMs)
    }
}
