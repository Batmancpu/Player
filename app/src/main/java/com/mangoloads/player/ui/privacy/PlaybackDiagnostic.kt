package com.mangoloads.player.ui.privacy

import com.mangoloads.player.ui.player.MediaVolumeLevel
import com.mangoloads.player.ui.player.VideoGlassFormat
import com.mangoloads.player.ui.player.VideoGlassMode

/** Snapshot captured only when the user taps Copy; not a stream of playback activity. */
internal data class PlaybackDiagnostic(
    val renderMode: VideoGlassMode,
    val format: VideoGlassFormat,
    val firstFrameRendered: Boolean,
    val liveTextureReady: Boolean?,
    val registeredRegions: Int?,
    val widthPx: Int,
    val heightPx: Int,
    val positionMs: Long,
    val isPlaying: Boolean,
    val systemVolume: MediaVolumeLevel?,
    val playerGain: Float,
    val mediaRuntime: PlaybackMediaRuntimeFacts? = null,
    val liveOptical: LiveOpticalDiagnostic? = null,
    val recentRoutes: PlaybackRouteDiagnostic.Snapshot? = null,
    val presentation: PlaybackPresentationMetrics.Snapshot? = null,
) {
    fun appendTo(report: StringBuilder) = with(report) {
        val resolution = if (widthPx > 0 && heightPx > 0) "${widthPx}x${heightPx} px" else "unknown"
        val stream = systemVolume?.takeIf { it.index in it.min..it.max }?.let {
            "${it.index} (range ${it.min}–${it.max}; fixed: ${it.fixed})"
        } ?: "unknown"
        val gain = if (playerGain.isFinite() && playerGain in 0f..1f) playerGain.toString() else "unknown"
        appendLine("Active playback:")
        appendLine("  Selected render path: ${renderMode.name}")
        appendLine("  Observed format class: ${format.name}")
        appendLine("  First frame callback seen: $firstFrameRendered")
        appendLine("  Live texture ready: ${liveTextureReady?.toString() ?: "unknown/not applicable"}")
        appendLine("  Registered live regions: ${registeredRegions?.takeIf { it >= 0 }?.toString() ?: "unknown/not applicable"}")
        appendLine("  Source video size: $resolution")
        appendLine("  Playing: $isPlaying; position (ms): ${positionMs.takeIf { it >= 0 }?.toString() ?: "unknown"}")
        appendLine("  Android media volume index: $stream")
        appendLine("  Player gain: $gain")
        recentRoutes?.appendTo(this)
        presentation?.appendTo(this)
        mediaRuntime?.appendTo(this)
        if (liveOptical != null) liveOptical.appendTo(this)
        else if (renderMode == VideoGlassMode.LIVE) appendLine("  Live glass submitted draw: unavailable")
    }
}
