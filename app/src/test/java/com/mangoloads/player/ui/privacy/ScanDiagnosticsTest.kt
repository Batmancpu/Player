package com.mangoloads.player.ui.privacy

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
