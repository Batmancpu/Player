package com.mangoloads.player.ui.privacy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppAtoZDiagnosticTest {
    @Test
    fun v6ReportIncludesAllowlistedAtoZFieldsAndRedactsInvalidStrings() {
        val sample = AppAtoZDiagnostic(
            applicationId = "com.mangoloads.player",
            minSdk = 31,
            targetSdk = 37,
            waterPin = "v0.2.140 (ca4c25c)",
            liquidGlassEnabled = true,
            reduceTransparency = false,
            glassDiffusion = 0.5f,
            adaptiveColorScheme = false,
            dockFinish = "FROSTED",
            panelFinish = "bad/path/movie.mkv",
            progressiveBlur = true,
            amoledBackgrounds = false,
            glassMotion = true,
            reduceMotion = false,
            qualityBudget = "FULL",
            adaptiveCap = "NONE",
            navigationLayout = "HORIZONTAL",
            sdfNativePresent = true,
            sdfNativeBytes = 524_288L,
            gcCount = 12L,
            gcTimeMs = 45L,
            blockingGcCount = 1L,
            blockingGcTimeMs = 15L,
            bytesAllocated = 64L * 1_048_576L,
            bytesFreed = 48L * 1_048_576L,
            activeThreads = 28,
            openFdCount = 64,
            coilMemUsedBytes = 8L * 1_048_576L,
            coilMemMaxBytes = 32L * 1_048_576L,
            coilDiskUsedBytes = 12L * 1_048_576L,
            coilDiskMaxBytes = 64L * 1_048_576L,
            filesDirBytes = 2L * 1_048_576L,
            cacheDirBytes = 14L * 1_048_576L,
            noBackupDirBytes = 1L * 1_048_576L,
            dbDirBytes = 1L * 1_048_576L,
            catalogueCounts = CatalogueCountsSummary(
                totalTitles = 10,
                movies = 7,
                series = 3,
                episodes = 24,
                hiddenTitles = 1,
                resumePoints = 4,
            ),
            frameStages = FrameStageSummary(
                samples = 20,
                missed = 2,
                droppedReports = 0,
                total = StagePercentiles(8_000_000, 16_000_000, 22_000_000),
                layoutMeasure = StagePercentiles(1_000_000, 2_000_000, 3_000_000),
                draw = StagePercentiles(2_000_000, 4_000_000, 6_000_000),
                sync = StagePercentiles(1_000_000, 2_000_000, 2_000_000),
                commandIssue = StagePercentiles(2_000_000, 5_000_000, 7_000_000),
                swapBuffers = StagePercentiles(1_000_000, 2_000_000, 4_000_000),
            ),
            decoders = listOf(
                CodecCapabilitySummary("video/hevc", hardwareDecoders = 1, softwareDecoders = 1),
                CodecCapabilitySummary("/secret/movie.mkv", hardwareDecoders = 99, softwareDecoders = 99),
            ),
        )
        val report = ScanDiagnostics().report(versionCode = 1999, androidApi = 35, aToZ = sample)
        assertTrue(report.startsWith("brrPlayer diagnostic report v6"))
        assertTrue(report.contains("Package: com.mangoloads.player"))
        assertTrue(report.contains("SDK floor / target: 31 / 37"))
        assertTrue(report.contains("Water/Glasmio pin: v0.2.140 (ca4c25c)"))
        assertTrue(report.contains("Water SDF native lib present / size: on / 0.5 MiB"))
        assertTrue(report.contains("Dock / panel finish: FROSTED / unknown"))
        assertTrue(report.contains("Catalogue counts (titles/movies/series/episodes/hidden/resume): 10/7/3/24/1/4"))
        assertTrue(report.contains("Layout/Measure: p50/p95/worst = 1.00 / 2.00 / 3.00 ms"))
        assertTrue(report.contains("video/hevc: hw=1 sw=1"))
        assertFalse(report.contains("movie.mkv"))
        assertFalse(report.contains("/secret/"))
    }

    @Test
    fun diagnosticClipboardAllowsV6ReportsUpTo48KiB() {
        val report = "a".repeat(30_000)
        val bounded = boundedDiagnosticReport(report)
        assertTrue(bounded.length == 30_000)
        val oversized = "b".repeat(52_000)
        assertTrue(boundedDiagnosticReport(oversized).endsWith("[Report truncated]\n"))
    }
}
