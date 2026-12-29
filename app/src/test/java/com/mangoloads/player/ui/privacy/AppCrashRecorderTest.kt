package com.mangoloads.player.ui.privacy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCrashRecorderTest {
    @Test
    fun formatCrashSummaryStripsMessagesAndKeepsOnlyClassAndFrames() {
        val boom = IllegalStateException("Failed to open /storage/emulated/0/Movies/secret_movie.mkv")
        boom.initCause(SecurityException("https://user:pass@example.com/key=123"))
        val summary = AppCrashRecorder.formatCrashSummary(
            versionCode = 2001,
            uptimeSec = 42L,
            threadName = "main",
            throwable = boom,
            maxFrames = 5,
        )
        assertTrue(summary.startsWith("build=2001 uptime=42s thread=main type=java.lang.IllegalStateException cause=java.lang.SecurityException"))
        assertTrue(summary.contains("at com.mangoloads.player.ui.privacy.AppCrashRecorderTest."))
        assertFalse(summary.contains("secret_movie"))
        assertFalse(summary.contains("storage"))
        assertFalse(summary.contains("example.com"))
        assertFalse(summary.contains("key=123"))
    }

    @Test
    fun sanitizeCrashLinesRejectsTamperedContent() {
        assertNull(AppCrashRecorder.sanitizeCrashLines(listOf("raw exception /secret/path")))
        val cleaned = AppCrashRecorder.sanitizeCrashLines(
            listOf(
                "build=2001 uptime=5s thread=main type=java.lang.NullPointerException",
                "  at com.mangoloads.player.Foo.bar:12",
                "  injected /secret/movie.mkv",
            ),
        )
        assertTrue(cleaned != null && cleaned.contains("Foo.bar:12"))
        assertFalse(cleaned!!.contains("secret"))
    }
}
