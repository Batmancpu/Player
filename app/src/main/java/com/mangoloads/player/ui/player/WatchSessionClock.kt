package com.mangoloads.player.ui.player

/**
 * One local playback session, confined to its owner thread. Times must come from the
 * same monotonic clock (Android elapsedRealtime), not playback position or civil time.
 * Feed actual Media3 isPlaying, not the user's playWhenReady intent.
 * Snapshots are absolute totals, so persistence can replace rather than re-add a checkpoint.
 */
internal class WatchSessionClock {
    private var lastTransitionMs = -1L
    private var settledPlayedMs = 0L
    private var playing = false
    private var finished = false
    val isPlaying: Boolean get() = playing

    fun observe(isPlaying: Boolean, nowMs: Long) {
        if (finished || nowMs < 0L || nowMs < lastTransitionMs) return
        settledPlayedMs = playedAt(nowMs)
        lastTransitionMs = nowMs
        playing = isPlaying
    }

    fun playedAt(nowMs: Long): Long {
        if (!playing || nowMs <= lastTransitionMs) return settledPlayedMs
        // Non-overlapping intervals on one monotonic clock: the sum cannot exceed nowMs.
        return settledPlayedMs + (nowMs - lastTransitionMs)
    }

    /** Stop at a real lifecycle boundary; late player callbacks cannot restart this session. */
    fun finish(nowMs: Long): Long {
        if (!finished) {
            settledPlayedMs = playedAt(nowMs)
            playing = false
            finished = true
        }
        return settledPlayedMs
    }
}

/** Renderer replacements (including rotation) stay in the same logical playback session. */
internal sealed interface WatchRendererSignal {
    val renderer: Any
    data class Attached(override val renderer: Any, val playing: Boolean) : WatchRendererSignal
    data class Playing(override val renderer: Any, val playing: Boolean) : WatchRendererSignal
    data class Detached(override val renderer: Any) : WatchRendererSignal
}

internal class LocalWatchSession(val ticket: Long) {
    private val clock = WatchSessionClock()
    private var renderer: Any? = null
    val isPlaying: Boolean get() = clock.isPlaying

    fun observe(signal: WatchRendererSignal, nowMs: Long) {
        when (signal) {
            is WatchRendererSignal.Attached -> {
                renderer = signal.renderer
                clock.observe(signal.playing, nowMs)
            }
            is WatchRendererSignal.Playing -> if (renderer === signal.renderer) {
                clock.observe(signal.playing, nowMs)
            }
            is WatchRendererSignal.Detached -> if (renderer === signal.renderer) {
                clock.observe(false, nowMs)
                renderer = null
            }
        }
    }

    fun playedAt(nowMs: Long): Long = clock.playedAt(nowMs)

    fun finish(nowMs: Long): Long {
        renderer = null
        return clock.finish(nowMs)
    }
}
