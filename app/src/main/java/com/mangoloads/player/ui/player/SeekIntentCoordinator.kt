package com.mangoloads.player.ui.player

/**
 * Accumulates relative input against the last accepted request during a burst.
 * Backend snapshots may remain at the old position while decoding or buffering.
 * This object is confined to the playback application thread.
 */
internal class SeekIntentCoordinator(private val burstWindowMs: Long = 1_500L) {
    init { require(burstWindowMs > 0) }
    private var target: Long? = null
    private var lastInputMs: Long? = null

    fun propose(snapshot: PlaybackSnapshot, deltaMs: Long, nowMs: Long): Long? {
        if (!snapshot.capabilities.seek || snapshot.readiness == PlaybackReadiness.ERROR) return null
        val duration = snapshot.durationMs?.takeIf { it > 0L } ?: return null
        val last = lastInputMs
        val continuing = last != null && nowMs >= last && (nowMs - last <= burstWindowMs || snapshot.readiness == PlaybackReadiness.BUFFERING)
        val base = if (continuing) target else null
        val position = (base ?: snapshot.positionMs).coerceIn(0L, duration)
        val next = position + deltaMs.coerceIn(-position, duration - position)
        return next.takeIf { it != position }
    }

    val acceptedTarget: Long? get() = target

    fun accepted(positionMs: Long, nowMs: Long) {
        target = positionMs
        lastInputMs = nowMs
    }

    fun clear() {
        target = null
        lastInputMs = null
    }
}

/** Bounded, in-memory timing only. No paths, titles or media identity. */
internal data class SeekTraceEntry(val timeMs: Long, val targetMs: Long, val accepted: Boolean)
internal class SeekTrace(private val capacity: Int = 32) {
    init { require(capacity > 0) }
    private val entries = ArrayDeque<SeekTraceEntry>()
    fun record(entry: SeekTraceEntry) {
        if (entries.size == capacity) entries.removeFirst()
        entries.addLast(entry)
    }
    fun snapshot(): List<SeekTraceEntry> = entries.toList()
}
