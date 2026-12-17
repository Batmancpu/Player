package com.mangoloads.player.ui.privacy

import org.junit.Assert.assertEquals
import org.junit.Test

class PreviewExitPolicyTest {
    private val native = PreviewExitRecord(true, 17, 200, PreviewIncident.NATIVE_CRASH)

    @Test fun requiresUniqueMainProcessExitInRecordedWindow() {
        val foreign = native.copy(mainProcess = false)
        val stale = native.copy(timestampMs = 99)
        val future = native.copy(timestampMs = 301)
        val otherPid = native.copy(pid = 18)
        assertEquals(PreviewIncident.NATIVE_CRASH,
            classifyPreviewExit(listOf(native, foreign, stale, future, otherPid), 17, 100, 300))
        assertEquals(PreviewIncident.UNKNOWN, classifyPreviewExit(listOf(native, native.copy(timestampMs = 201)), 17, 100, 300))
        assertEquals(PreviewIncident.UNKNOWN, classifyPreviewExit(listOf(otherPid), 17, 100, 300))
        assertEquals(PreviewIncident.UNKNOWN, classifyPreviewExit(listOf(stale, future), 17, 100, 300))
        assertEquals(PreviewIncident.UNKNOWN, classifyPreviewExit(listOf(native), 17, 300, 100))
    }

    @Test fun doesNotInferNativeFromOtherExitReason() {
        for (reason in listOf(PreviewIncident.ANR, PreviewIncident.LOW_MEMORY, PreviewIncident.CRASH,
            PreviewIncident.SIGNALED, PreviewIncident.USER_STOP, PreviewIncident.UPDATE)) {
            assertEquals(reason, classifyPreviewExit(listOf(native.copy(incident = reason)), 17, 100, 300))
        }
        assertEquals(PreviewIncident.UNKNOWN, classifyPreviewExit(emptyList(), 17, 100, 300))
    }
}
