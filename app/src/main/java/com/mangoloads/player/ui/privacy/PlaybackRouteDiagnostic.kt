package com.mangoloads.player.ui.privacy

import com.mangoloads.player.ui.player.VideoGlassFormat
import com.mangoloads.player.ui.player.VideoGlassMode

/** Main-thread, screen-local history of policy transitions, not frames or media activity. */
internal class PlaybackRouteDiagnostic {
    private data class Route(val mode: VideoGlassMode, val format: VideoGlassFormat)
    private val recent = ArrayDeque<Route>()

    fun record(mode: VideoGlassMode, format: VideoGlassFormat) {
        if (recent.lastOrNull()?.let { it.mode == mode && it.format == format } == true) return
        if (recent.size == MAX_ROUTES) recent.removeFirst()
        recent.addLast(Route(mode, format))
    }

    fun snapshot(): Snapshot = Snapshot(recent.map { it.mode to it.format })

    internal class Snapshot(private val routes: List<Pair<VideoGlassMode, VideoGlassFormat>>) {
        fun appendTo(report: StringBuilder) {
            report.append("  Recent render decisions (oldest first): ")
            report.appendLine(routes.joinToString(" → ") { (mode, format) -> "${mode.name}/${format.name}" }
                .ifEmpty { "none observed" })
        }
    }

    private companion object {
        const val MAX_ROUTES = 8
    }
}
