package com.mangoloads.player.ui.privacy

import com.mangoloads.player.ui.player.MediaVolumeLevel
import com.mangoloads.player.ui.player.VideoGlassFormat
import com.mangoloads.player.ui.player.VideoGlassMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanDiagnosticsTest {
    @Test
    fun emptyHistoryDoesNotInventAnObservedScan() {
        val report = ScanDiagnostics().report(versionCode = 534, androidApi = 35)
        assertTrue(report.contains("diagnostic report v1"))
        assertTrue(report.contains("Build versionCode: 534"))
        assertTrue(report.contains("Android API: 35"))
        assertTrue(report.contains("No scan observed"))
    }

    @Test
    fun playbackReportDistinguishesSelectedPathObservedTextureAndSystemVolume() {
        val noFrame = PlaybackDiagnostic(VideoGlassMode.LIVE, VideoGlassFormat.SDR, false,
            null, null, 0, 0, -1L, false, null, Float.NaN)
        val pending = ScanDiagnostics().report(534, 35, noFrame)
        assertTrue(pending.contains("Selected render path: LIVE"))
        assertTrue(pending.contains("Live texture ready: unknown/not applicable"))
        assertTrue(pending.contains("Source video size: unknown"))
        assertTrue(pending.contains("Player gain: unknown"))

        val active = noFrame.copy(firstFrameRendered = true, liveTextureReady = true,
            registeredRegions = 3, widthPx = 1920, heightPx = 1080, positionMs = 1234L,
            isPlaying = true, systemVolume = MediaVolumeLevel(0, 15, 7, false), playerGain = 0.5f)
        val report = ScanDiagnostics().report(534, 35, active)
        assertTrue(report.contains("Live texture ready: true"))
        assertTrue(report.contains("1920x1080 px"))
        assertTrue(report.contains("Playing: true; position (ms): 1234"))
        assertTrue(report.contains("Android media volume index: 7 (range 0–15; fixed: false)"))
        assertTrue(report.contains("Player gain: 0.5"))
    }

    @Test
    fun historyKeepsOnlyNewestEventsAndMasksCountsForNonCompletedScans() {
        val history = ScanDiagnostics()
        repeat(15) { index ->
            history.record(ScanObservation(ScanMode.MANUAL_OR_INITIAL, ScanOutcome.COMPLETED, 100L + index, index))
        }
        history.record(ScanObservation(ScanMode.BACKGROUND, ScanOutcome.FAILED, 7L, 9001))
        val report = history.report(534, 35)
        assertFalse(report.contains("103 ms"))
        assertTrue(report.contains("104 ms"))
        assertTrue(report.contains("114 ms"))
        assertTrue(report.contains("BACKGROUND: FAILED; 7 ms; visible entries: unknown"))
        assertFalse(report.contains("9001"))
        assertTrue(report.length < 2_500)
    }
}
