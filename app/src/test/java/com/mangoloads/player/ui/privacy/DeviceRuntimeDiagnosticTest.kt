package com.mangoloads.player.ui.privacy

import org.junit.Assert.*
import org.junit.Test

class DeviceRuntimeDiagnosticTest {
    private val baseline = DeviceRuntimeDiagnostic(
        "a".repeat(40), DiagnosticPixels(1080, 2412), DiagnosticPixels(2412, 1080),
        DiagnosticInsets(21, 4, 30, 12), 120f, 420, true, .5f, false, DiagnosticThermal.LIGHT,
        70L shl 20, 512L shl 20, "OPPO", "CPH2531", "MediaTek", "MT6877",
    )

    @Test fun reportsMeasuredOrientationRefreshAndInsetsWithoutConfusingRenderedFps() {
        val full = baseline.copy(
            androidRelease = "15", securityPatch = "2026-12-01",
            supportedAbis = listOf("arm64-v8a"),
            supportedRefreshRatesHz = listOf(60f, 120f),
            fontScale = 1.0f, nightMode = true,
            deviceRamTotalBytes = 8192L shl 20, deviceRamAvailBytes = 3072L shl 20, deviceLowMemory = false,
            internalFreeBytes = 20_000L shl 20, internalTotalBytes = 100_000L shl 20,
            networkTransport = "WIFI", networkMetered = false,
            processUptimeMs = 42_000L,
            recentExits = listOf("NATIVE_CRASH main=yes status=0 importance=400 pss=0kB rss=135236kB age=120s"),
        )
        val text = ScanDiagnostics().report(650, 35, device = full)
        assertTrue(text.startsWith("brrPlayer diagnostic report v5"))
        assertTrue(text.contains("Display mode: 1080x2412 px"))
        assertTrue(text.contains("Rendered window: 2412x1080 px"))
        assertTrue(text.contains("Build hardware class: OPPO / CPH2531"))
        assertTrue(text.contains("21/4/30/12"))
        assertTrue(text.contains("Display refresh (not rendered FPS): 120.00 Hz"))
        assertTrue(text.contains("Supported refresh modes: 60/120 Hz"))
        assertTrue(text.contains("System animator scale: 0.50x"))
        assertTrue(text.contains("App reduced motion: off"))
        assertTrue(text.contains("System battery saver: on"))
        assertTrue(text.contains("70 MiB / 512 MiB"))
        assertTrue(text.contains("Network transport (metered): WIFI (off)"))
        assertTrue(text.contains("NATIVE_CRASH main=yes status=0 importance=400"))
    }

    @Test fun unavailableOrCorruptObservationsDoNotBecomeMisleadingDefaultsOrPrivateText() {
        val malformed = baseline.copy(
            sourceCommit = "content://private/library\nraw-password",
            displayMode = DiagnosticPixels(-2, 500_000), renderedWindow = null,
            insets = DiagnosticInsets(-1, 3, 1, 4), refreshHz = Float.NaN,
            densityDpi = 0, powerSaver = null, systemAnimationScale = -1f,
            effectiveReducedMotion = true, thermal = null, heapUsedBytes = 900, heapLimitBytes = 100,
            deviceModel = "private.local/unsafe", chipsetModel = "owner\ncontent",
            networkTransport = "https://evil.example",
            recentExits = listOf("CRASH /private/path/movie.mkv"),
        )
        val text = buildString { malformed.appendTo(this) }
        assertTrue(text.contains("Source commit: unknown"))
        assertTrue(text.contains("Display mode: unknown"))
        assertTrue(text.contains("Rendered window: unknown"))
        assertTrue(text.contains("App reduced motion: on"))
        assertTrue(text.contains("Thermal status: unknown"))
        assertTrue(text.contains("JVM heap used / limit: unknown"))
        assertTrue(text.contains("Network transport (metered): unknown"))
        assertFalse(text.contains("content://"))
        assertFalse(text.contains("raw-password"))
        assertFalse(text.contains("private.local"))
        assertFalse(text.contains("owner"))
        assertFalse(text.contains("NaN"))
        assertFalse(text.contains("evil.example"))
        assertFalse(text.contains("movie.mkv"))
    }
}
