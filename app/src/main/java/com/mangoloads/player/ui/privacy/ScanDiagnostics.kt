package com.mangoloads.player.ui.privacy

import com.mangoloads.player.ui.glass.GlassDeadlineDiagnostic

internal enum class ScanMode { MANUAL_OR_INITIAL, BACKGROUND }
internal enum class ScanOutcome { COMPLETED, FAILED, CANCELLED }
internal enum class LibraryWork { LOADING_INDEX, FOREGROUND_SCAN, SILENT_REFRESH, UPDATING_INDEX, IDLE }

internal data class ScanObservation(
    val mode: ScanMode,
    val outcome: ScanOutcome,
    val elapsedMs: Long,
    val visibleEntries: Int?,
)

/** No raw errors, URLs, paths, document identifiers or user-defined text enter this buffer. */
internal class ScanDiagnostics {
    private val recent = ArrayDeque<ScanObservation>(MAX_EVENTS)

    @Synchronized
    fun record(observation: ScanObservation) {
        if (recent.size == MAX_EVENTS) recent.removeFirst()
        recent.addLast(observation)
    }

    @Synchronized
    fun report(
        versionCode: Int,
        androidApi: Int,
        playback: PlaybackDiagnostic? = null,
        device: DeviceRuntimeDiagnostic? = null,
        cache: GeneratedCacheDiagnostic? = null,
        libraryWork: LibraryWork? = null,
        glassDeadline: GlassDeadlineDiagnostic? = null,
        aToZ: AppAtoZDiagnostic? = null,
    ): String = buildString {
        if (device != null || cache != null || aToZ != null) {
            appendLine(if (aToZ != null) "brrPlayer diagnostic report v6" else "brrPlayer diagnostic report v5")
            append(PreviewEvidence.report())
            append(DiagnosticTimeline.report())
            val frames = uiFrameDeadlineSamples.summary()
            if (frames == null) appendLine("Android UI frame deadlines: unavailable")
            else {
                val pct = if (frames.samples > 0) (frames.missed * 100.0) / frames.samples else 0.0
                val p50Ms = frames.p50Ns / 1_000_000.0
                val p95Ms = frames.p95Ns / 1_000_000.0
                val p99Ms = frames.p99Ns / 1_000_000.0
                val worstMs = frames.worstNs / 1_000_000.0
                appendLine(
                    String.format(
                        java.util.Locale.ROOT,
                        "Android UI frame deadlines (last %d): missed=%d (%.1f%%), dropped reports=%d, p50/p95/p99/worst ms=%.2f/%.2f/%.2f/%.2f (ns=%d/%d/%d/%d)",
                        frames.samples, frames.missed, pct, frames.droppedReports,
                        p50Ms, p95Ms, p99Ms, worstMs,
                        frames.p50Ns, frames.p95Ns, frames.p99Ns, frames.worstNs,
                    ),
                )
            }
            appendLine("Build commit: ${com.mangoloads.player.BuildConfig.SOURCE_COMMIT}")
            appendLine("Build variant: ${if (com.mangoloads.player.BuildConfig.DEBUG) "debug" else "release"}")
        } else appendLine("brrPlayer diagnostic report v1")
        appendLine("Build versionName: ${com.mangoloads.player.BuildConfig.VERSION_NAME}")
        appendLine("Build versionCode: ${versionCode.coerceAtLeast(0)}")
        appendLine("Android API: ${androidApi.coerceAtLeast(0)}")
        libraryWork?.let { appendLine("Observed library work at copy: ${it.name}") }
        appendLine("Recent library scans (oldest first):")
        if (recent.isEmpty()) appendLine("  No scan observed in this app session.")
        for (event in recent) {
            val visible = event.visibleEntries
                ?.takeIf { event.outcome == ScanOutcome.COMPLETED && it >= 0 }
                ?.toString()
                ?: "unknown"
            appendLine("  ${event.mode.name}: ${event.outcome.name}; ${event.elapsedMs.coerceAtLeast(0)} ms; visible entries: $visible")
        }
        device?.appendTo(this)
        if (cache != null) cache.appendTo(this)
        else if (device != null) appendLine("Observed selected-library generated cache: unavailable")
        glassDeadline?.let {
            val reason = if (it.recovered) "sustained recovered Android UI deadlines" else "sustained missed Android UI deadlines"
            appendLine("Last adaptive optical cap this session: ${it.cap.name}; $reason")
        }
        aToZ?.appendTo(this)
        playback?.appendTo(this)
    }

    private companion object {
        const val MAX_EVENTS = 12
    }
}
