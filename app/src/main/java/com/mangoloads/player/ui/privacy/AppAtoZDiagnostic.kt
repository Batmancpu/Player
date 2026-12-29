package com.mangoloads.player.ui.privacy

import java.util.Locale

internal data class CodecCapabilitySummary(
    val mime: String,
    val hardwareDecoders: Int,
    val softwareDecoders: Int,
)

internal data class NativeLibrarySummary(
    val name: String,
    val abi: String,
    val bytes: Long,
)

internal data class ProcessMemorySummary(
    val totalPssKiB: Int,
    val dalvikPssKiB: Int,
    val nativePssKiB: Int,
    val graphicsPssKiB: Int?,
    val codePssKiB: Int?,
    val stackPssKiB: Int?,
    val otherPssKiB: Int,
    val totalPrivateDirtyKiB: Int,
)

internal data class DiagnosticWindowInfo(
    val hardwareAccelerated: Boolean?,
    val colorMode: String?,
    val hdrSupportedTypes: String?,
    val cutoutPresent: Boolean?,
)

internal data class CatalogueCountsSummary(
    val totalTitles: Int,
    val movies: Int,
    val series: Int,
    val episodes: Int,
    val hiddenTitles: Int,
    val resumePoints: Int,
)

internal data class AddonFlagsSummary(
    val cinemetaEnabled: Boolean,
    val tvmazeEnabled: Boolean,
    val wikipediaEnabled: Boolean,
    val tmdbEnabled: Boolean,
    val tmdbConfigured: Boolean,
    val fanartEnabled: Boolean,
    val fanartConfigured: Boolean,
    val mdblistEnabled: Boolean,
    val mdblistConfigured: Boolean,
    val traktEnabled: Boolean,
    val traktConfigured: Boolean,
    val omdbEnabled: Boolean,
    val omdbConfigured: Boolean,
    val subdlEnabled: Boolean,
    val subdlConfigured: Boolean,
    val trailersAutoplayEnabled: Boolean,
    val trailersWifiOnly: Boolean,
    val offlineLocalPreviewEnabled: Boolean,
)

internal data class AppAtoZDiagnostic(
    val applicationId: String?,
    val minSdk: Int?,
    val targetSdk: Int?,
    val waterPin: String,
    val liquidGlassEnabled: Boolean?,
    val reduceTransparency: Boolean?,
    val glassDiffusion: Float?,
    val adaptiveColorScheme: Boolean?,
    val dockFinish: String?,
    val panelFinish: String?,
    val progressiveBlur: Boolean?,
    val amoledBackgrounds: Boolean?,
    val glassMotion: Boolean?,
    val reduceMotion: Boolean?,
    val qualityBudget: String?,
    val adaptiveCap: String?,
    val navigationLayout: String?,
    val sdfNativePresent: Boolean?,
    val sdfNativeBytes: Long?,
    val gcCount: Long?,
    val gcTimeMs: Long?,
    val blockingGcCount: Long?,
    val blockingGcTimeMs: Long?,
    val bytesAllocated: Long?,
    val bytesFreed: Long?,
    val activeThreads: Int?,
    val openFdCount: Int?,
    val coilMemUsedBytes: Long?,
    val coilMemMaxBytes: Long?,
    val coilDiskUsedBytes: Long?,
    val coilDiskMaxBytes: Long?,
    val filesDirBytes: Long?,
    val cacheDirBytes: Long?,
    val noBackupDirBytes: Long?,
    val dbDirBytes: Long?,
    val catalogueCounts: CatalogueCountsSummary? = null,
    val frameStages: FrameStageSummary? = null,
    val decoders: List<CodecCapabilitySummary> = emptyList(),
    // v7 all-inclusive fields
    val userGlassEnabled: Boolean? = null,
    val userReduceBlur: Boolean? = null,
    val systemPowerSaver: Boolean? = null,
    val thermalGate: String? = null,
    val windowBudget: String? = null,
    val adaptiveFallback: Boolean? = null,
    val effectiveUsesBackdrop: Boolean? = null,
    val effectiveUsesRefraction: Boolean? = null,
    val activeAccent: String? = null,
    val glassBudgetTransitions: List<String> = emptyList(),
    val isLowRamDevice: Boolean? = null,
    val backgroundRestricted: Boolean? = null,
    val ignoringBatteryOptimizations: Boolean? = null,
    val appStandbyBucket: String? = null,
    val extractNativeLibs: Boolean? = null,
    val nativeLibraries: List<NativeLibrarySummary> = emptyList(),
    val processMemory: ProcessMemorySummary? = null,
    val glEsVersion: String? = null,
    val windowInfo: DiagnosticWindowInfo? = null,
    val lastCrashSummary: String? = null,
    val addonFlags: AddonFlagsSummary? = null,
) {
    fun appendTo(output: StringBuilder) = with(output) {
        fun flag(v: Boolean?) = when (v) { true -> "on"; false -> "off"; null -> UNKNOWN }
        fun mib(v: Long?) = v?.takeIf { it >= 0L }?.let { String.format(Locale.ROOT, "%.1f MiB", it / MIB) } ?: UNKNOWN
        fun kibMib(v: Int?) = v?.takeIf { it >= 0 }?.let { String.format(Locale.ROOT, "%.1f MiB", it / 1024.0) } ?: UNKNOWN
        fun num(v: Long?) = v?.takeIf { it >= 0L }?.toString() ?: UNKNOWN
        fun stage(name: String, s: StagePercentiles) = appendLine(
            String.format(
                Locale.ROOT,
                "  %-15s p50/p95/worst = %.2f / %.2f / %.2f ms",
                name, s.p50Ns / 1_000_000.0, s.p95Ns / 1_000_000.0, s.worstNs / 1_000_000.0,
            ),
        )
        fun pair(enabled: Boolean, configured: Boolean) = "${if (enabled) "on" else "off"}/${if (configured) "cfg" else "none"}"

        appendLine("A-to-Z app & Water diagnostics:")
        appendLine("  Package: ${applicationId?.takeIf(pkgPattern::matches) ?: UNKNOWN}")
        appendLine("  SDK floor / target: ${minSdk?.takeIf { it in 1..99 } ?: UNKNOWN} / ${targetSdk?.takeIf { it in 1..99 } ?: UNKNOWN}")
        appendLine("  Water/Glasmio pin: ${waterPin.takeIf(pinPattern::matches) ?: UNKNOWN}")
        appendLine("  Glass enabled / reduceTransparency / adaptiveScheme: ${flag(liquidGlassEnabled)} / ${flag(reduceTransparency)} / ${flag(adaptiveColorScheme)}")
        appendLine("  Glass gates (userGlass/userReduceBlur/powerSaver/thermal/windowBudget/fallback): " +
            "${flag(userGlassEnabled)} / ${flag(userReduceBlur)} / ${flag(systemPowerSaver)} / " +
            "${safeEnum(thermalGate)} / ${safeEnum(windowBudget)} / ${flag(adaptiveFallback)}")
        appendLine("  Effective optics (usesBackdrop / usesRefraction / accent): " +
            "${flag(effectiveUsesBackdrop)} / ${flag(effectiveUsesRefraction)} / ${activeAccent?.takeIf(accentPattern::matches) ?: UNKNOWN}")
        appendLine("  Glass diffusion / progressiveBlur / amoled: ${glassDiffusion?.takeIf { it.isFinite() && it in 0f..1f }?.let { String.format(Locale.ROOT, "%.2f", it) } ?: UNKNOWN} / ${flag(progressiveBlur)} / ${flag(amoledBackgrounds)}")
        appendLine("  Dock / panel finish: ${safeEnum(dockFinish)} / ${safeEnum(panelFinish)}")
        appendLine("  Glass motion / reduceMotion: ${flag(glassMotion)} / ${flag(reduceMotion)}")
        appendLine("  Quality budget / adaptive cap: ${safeEnum(qualityBudget)} / ${safeEnum(adaptiveCap)}")
        appendLine("  Glass budget transitions: " +
            if (glassBudgetTransitions.isEmpty()) "none"
            else glassBudgetTransitions.take(8).mapNotNull { it.takeIf(transitionPattern::matches) }.joinToString(", ").ifBlank { "none" })
        appendLine("  Navigation layout: ${safeEnum(navigationLayout)}")
        appendLine("  Power/system policy (lowRam/bgRestricted/ignoreBattOpt/standby): " +
            "${flag(isLowRamDevice)} / ${flag(backgroundRestricted)} / ${flag(ignoringBatteryOptimizations)} / ${safeEnum(appStandbyBucket)}")
        appendLine("  Graphics/window (glEs/hwAccel/colorMode/hdr/cutout): " +
            "${glEsVersion?.takeIf(glPattern::matches) ?: UNKNOWN} / ${flag(windowInfo?.hardwareAccelerated)} / " +
            "${safeEnum(windowInfo?.colorMode)} / ${windowInfo?.hdrSupportedTypes?.takeIf(hdrPattern::matches) ?: UNKNOWN} / " +
            flag(windowInfo?.cutoutPresent))
        appendLine("  extractNativeLibs / Water SDF lib present / size: ${flag(extractNativeLibs)} / ${flag(sdfNativePresent)} / ${mib(sdfNativeBytes)}")

        if (nativeLibraries.isNotEmpty()) {
            appendLine("Packaged native libraries (name / abi / MiB):")
            nativeLibraries.filter { libNamePattern.matches(it.name) && abiPattern.matches(it.abi) }.take(32).forEach {
                appendLine("  ${it.name} [${it.abi}]: ${mib(it.bytes)}")
            }
        }

        appendLine("Last uncaught Java/Kotlin crash:")
        val safeCrash = lastCrashSummary?.let { AppCrashRecorder.sanitizeCrashLines(it.lines()) }
        if (safeCrash == null) appendLine("  none recorded")
        else safeCrash.lines().forEach { appendLine("  $it") }

        appendLine("Frame stage breakdown (no media data):")
        if (frameStages == null) {
            appendLine("  unavailable (scroll or interact before copying)")
        } else {
            val pct = if (frameStages.samples > 0) (frameStages.missed * 100.0) / frameStages.samples else 0.0
            appendLine(
                String.format(
                    Locale.ROOT,
                    "  Samples: %d; missed=%d (%.1f%%); dropped=%d",
                    frameStages.samples, frameStages.missed, pct, frameStages.droppedReports,
                ),
            )
            stage("Total:", frameStages.total)
            stage("Layout/Measure:", frameStages.layoutMeasure)
            stage("Draw:", frameStages.draw)
            stage("Sync:", frameStages.sync)
            stage("Command/GPU:", frameStages.commandIssue)
            stage("SwapBuffers:", frameStages.swapBuffers)
        }

        appendLine("Process, GC, cache & storage health:")
        processMemory?.let { m ->
            appendLine(
                "  PSS memory (total/dalvik/native/graphics/code/stack/other/privateDirty): " +
                    "${kibMib(m.totalPssKiB)} / ${kibMib(m.dalvikPssKiB)} / ${kibMib(m.nativePssKiB)} / " +
                    "${kibMib(m.graphicsPssKiB)} / ${kibMib(m.codePssKiB)} / ${kibMib(m.stackPssKiB)} / " +
                    "${kibMib(m.otherPssKiB)} / ${kibMib(m.totalPrivateDirtyKiB)}",
            )
        }
        appendLine("  ART GC count / time ms: ${num(gcCount)} / ${num(gcTimeMs)} (blocking: ${num(blockingGcCount)} / ${num(blockingGcTimeMs)})")
        appendLine("  ART bytes allocated / freed: ${mib(bytesAllocated)} / ${mib(bytesFreed)}")
        appendLine("  Active threads / open FDs: ${activeThreads?.takeIf { it >= 0 } ?: UNKNOWN} / ${openFdCount?.takeIf { it >= 0 } ?: UNKNOWN}")
        appendLine("  Coil memory used / max: ${mib(coilMemUsedBytes)} / ${mib(coilMemMaxBytes)}")
        appendLine("  Coil disk used / max: ${mib(coilDiskUsedBytes)} / ${mib(coilDiskMaxBytes)}")
        appendLine("  App storage (files / cache / noBackup / db): ${mib(filesDirBytes)} / ${mib(cacheDirBytes)} / ${mib(noBackupDirBytes)} / ${mib(dbDirBytes)}")

        catalogueCounts?.let { c ->
            appendLine(
                "  Catalogue counts (titles/movies/series/episodes/hidden/resume): " +
                    "${c.totalTitles.coerceAtLeast(0)}/${c.movies.coerceAtLeast(0)}/${c.series.coerceAtLeast(0)}/" +
                    "${c.episodes.coerceAtLeast(0)}/${c.hiddenTitles.coerceAtLeast(0)}/${c.resumePoints.coerceAtLeast(0)}",
            )
        }

        addonFlags?.let { a ->
            appendLine("Addon flags (booleans only, no keys/URLs):")
            appendLine(
                "  cinemeta=${flag(a.cinemetaEnabled)} tvmaze=${flag(a.tvmazeEnabled)} wiki=${flag(a.wikipediaEnabled)} " +
                    "tmdb=${pair(a.tmdbEnabled, a.tmdbConfigured)} fanart=${pair(a.fanartEnabled, a.fanartConfigured)} " +
                    "mdblist=${pair(a.mdblistEnabled, a.mdblistConfigured)} trakt=${pair(a.traktEnabled, a.traktConfigured)} " +
                    "omdb=${pair(a.omdbEnabled, a.omdbConfigured)} subdl=${pair(a.subdlEnabled, a.subdlConfigured)}",
            )
            appendLine(
                "  trailersAutoplay=${flag(a.trailersAutoplayEnabled)} trailersWifiOnly=${flag(a.trailersWifiOnly)} " +
                    "offlineLocalPreview=${flag(a.offlineLocalPreviewEnabled)}",
            )
        }

        if (decoders.isNotEmpty()) {
            appendLine("Device MediaCodec decoder inventory (HW / SW counts):")
            decoders.filter { mimePattern.matches(it.mime) }.take(20).forEach {
                appendLine("  ${it.mime}: hw=${it.hardwareDecoders.coerceAtLeast(0)} sw=${it.softwareDecoders.coerceAtLeast(0)}")
            }
        }
    }

    private companion object {
        const val UNKNOWN = "unknown"
        const val MIB = 1_048_576.0
        val pkgPattern = Regex("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+")
        val pinPattern = Regex("[a-zA-Z0-9._ ()/-]{1,48}")
        val enumPattern = Regex("[A-Za-z0-9_-]{1,32}")
        val mimePattern = Regex("(video|audio)/[a-z0-9.+-]{1,32}")
        val accentPattern = Regex("[A-Za-z0-9#_-]{1,24}")
        val transitionPattern = Regex("[0-9]{1,8}s:[A-Z_]{1,12}->[A-Z_]{1,12}\\([0-9]{1,3}/[0-9]{1,3}\\)")
        val glPattern = Regex("[0-9]{1,2}\\.[0-9]{1,2}")
        val hdrPattern = Regex("[A-Z0-9_,]{1,64}")
        val libNamePattern = Regex("[A-Za-z0-9._-]{1,64}\\.so")
        val abiPattern = Regex("[a-z0-9_-]{1,24}")
        fun safeEnum(v: String?): String = v?.takeIf(enumPattern::matches) ?: UNKNOWN
    }
}
