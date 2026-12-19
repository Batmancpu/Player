package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.privacy.PlaybackPresentationMetrics
import com.mangoloads.player.ui.privacy.PlaybackPresentationPhase
import org.junit.Assert.*
import org.junit.Test

class PlaybackPresentationMetricsTest {
    @Test fun aggregatesByPhaseWithoutRetainingInput() {
        var time = 100L
        val metrics = PlaybackPresentationMetrics { time }
        time = 150
        metrics.phase(PlaybackPresentationPhase.SCRUB)
        metrics.frame(20_000_000, 16_666_667, 0)
        metrics.frame(12_000_000, 16_666_667, 2)
        time = 175
        metrics.firstFrame()
        metrics.attach()
        metrics.shaderFailure()
        val snapshot = metrics.snapshot()
        assertEquals(75L, snapshot.firstFrameMs)
        assertEquals(50L, snapshot.phases.first { it.phase == PlaybackPresentationPhase.HIDDEN }.ms)
        val scrub = snapshot.phases.first { it.phase == PlaybackPresentationPhase.SCRUB }
        assertEquals(25L, scrub.ms)
        assertEquals(1, scrub.frames?.missed)
        assertEquals(2L, scrub.frames?.droppedReports)
        val report = StringBuilder().also(snapshot::appendTo).toString()
        assertTrue(report.contains("UI missed/total=1/1"))
        assertFalse(report.contains("content://"))
    }
}
