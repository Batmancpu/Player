package com.mangoloads.player.ui.privacy

import org.junit.Assert.*
import org.junit.Test

class FrameDeadlineSamplesTest {
    @Test fun boundedWindowSeparatesDroppedReportsFromMissedDeadlines() {
        val frames = FrameDeadlineSamples(4)
        assertNull(frames.summary())
        frames.record(20, 10, 2)
        frames.record(-1, 10, 0)
        for (duration in listOf(5L, 10L, 11L, 20L, 30L)) frames.record(duration, 10, 0)
        assertEquals(FrameDeadlineSummary(4, 3, 2, 11, 30, 30, 30), frames.summary())
    }
}
