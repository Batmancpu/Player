package com.mangoloads.player.ui.privacy

/** Screen-local aggregates. No media identity, input coordinates or frame contents are retained. */
internal enum class PlaybackPresentationPhase { HIDDEN, CHROME, PRESS, SCRUB, MENU, ERROR }

internal class PlaybackPresentationMetrics(private val clock: () -> Long) {
    private var phase = PlaybackPresentationPhase.HIDDEN
    private var since = clock()
    private val elapsed = LongArray(PlaybackPresentationPhase.entries.size)
    private val transitions = LongArray(PlaybackPresentationPhase.entries.size)
    private val frames = Array(PlaybackPresentationPhase.entries.size) { FrameDeadlineSamples(240) }
    private val started = since
    private var firstFrameMs: Long? = null
    private var attaches = 0L
    private var detaches = 0L
    private var shaderFailures = 0L
    private var playbackChanges = 0L

    @Synchronized fun phase(next: PlaybackPresentationPhase) {
        if (phase == next) return
        val now = clock()
        elapsed[phase.ordinal] += (now - since).coerceAtLeast(0)
        phase = next
        since = now
        transitions[next.ordinal]++
    }
    @Synchronized fun frame(duration: Long, deadline: Long, dropped: Int) =
        frames[phase.ordinal].record(duration, deadline, dropped)
    @Synchronized fun firstFrame() {
        if (firstFrameMs == null) firstFrameMs = (clock() - started).coerceAtLeast(0)
    }
    @Synchronized fun attach() { attaches++ }
    @Synchronized fun detach() { detaches++ }
    @Synchronized fun shaderFailure() { shaderFailures++ }
    @Synchronized fun playbackChange() { playbackChanges++ }

    @Synchronized fun snapshot(): Snapshot {
        val now = clock()
        return Snapshot(PlaybackPresentationPhase.entries.map { p ->
            PhaseSample(p, elapsed[p.ordinal] + if (p == phase) (now - since).coerceAtLeast(0) else 0,
                transitions[p.ordinal], frames[p.ordinal].summary())
        }, firstFrameMs, attaches, detaches, shaderFailures, playbackChanges)
    }

    internal data class PhaseSample(val phase: PlaybackPresentationPhase, val ms: Long, val transitions: Long,
        val frames: FrameDeadlineSummary?)
    internal data class Snapshot(val phases: List<PhaseSample>, val firstFrameMs: Long?, val attaches: Long,
        val detaches: Long, val shaderFailures: Long, val playbackChanges: Long) {
        fun appendTo(out: StringBuilder) {
            out.appendLine("Playback presentation aggregates:")
            out.appendLine("  First frame ms=${firstFrameMs ?: "unknown"}; surface attach/detach=$attaches/$detaches; renderer failures=$shaderFailures; playback changes=$playbackChanges")
            for (p in phases) {
                val f = p.frames
                out.appendLine("  ${p.phase.name}: ms=${p.ms}; transitions=${p.transitions}; " +
                    if (f == null) "UI frames unavailable" else
                        "UI missed/total=${f.missed}/${f.samples}; missing reports=${f.droppedReports}; p50/p95/p99/worst ns=${f.p50Ns}/${f.p95Ns}/${f.p99Ns}/${f.worstNs}")
            }
        }
    }
}
