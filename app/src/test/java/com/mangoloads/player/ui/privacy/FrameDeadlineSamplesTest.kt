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

    @Test fun stageWindowComputesPercentilesAndTracksDroppedReports() {
        val stages = FrameStageSamples(3)
        assertNull(stages.summary())
        stages.record(totalNs = 20, layoutMeasureNs = 5, drawNs = 4, syncNs = 3, commandIssueNs = 2, swapBuffersNs = 1, deadlineNs = 10, droppedReports = 1)
        stages.record(totalNs = 5, layoutMeasureNs = -2, drawNs = 1, syncNs = 1, commandIssueNs = 1, swapBuffersNs = 1, deadlineNs = 10, droppedReports = 0)
        stages.record(totalNs = 12, layoutMeasureNs = 3, drawNs = 2, syncNs = 2, commandIssueNs = 4, swapBuffersNs = 1, deadlineNs = 10, droppedReports = 0)
        stages.record(totalNs = 24, layoutMeasureNs = 9, drawNs = 7, syncNs = 3, commandIssueNs = 2, swapBuffersNs = 3, deadlineNs = 10, droppedReports = 0)
        val summary = stages.summary()!!
        assertEquals(3, summary.samples)
        assertEquals(2, summary.missed)
        assertEquals(1L, summary.droppedReports)
        assertEquals(StagePercentiles(p50Ns = 12, p95Ns = 24, worstNs = 24), summary.total)
        assertEquals(StagePercentiles(p50Ns = 3, p95Ns = 9, worstNs = 9), summary.layoutMeasure)
        assertEquals(StagePercentiles(p50Ns = 2, p95Ns = 7, worstNs = 7), summary.draw)
        assertEquals(StagePercentiles(p50Ns = 2, p95Ns = 3, worstNs = 3), summary.sync)
        assertEquals(StagePercentiles(p50Ns = 2, p95Ns = 4, worstNs = 4), summary.commandIssue)
        assertEquals(StagePercentiles(p50Ns = 1, p95Ns = 3, worstNs = 3), summary.swapBuffers)
    }
}
