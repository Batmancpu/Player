package com.mangoloads.player.ui.player

import kotlin.math.roundToInt

/** Accumulate substep movement and only request writes at a real stream index boundary. */
internal class MediaVolumeDrag(initial: MediaVolumeLevel) {
    var current = initial
        private set
    private var cursor = initial.index.toFloat()
    private var pending: Int? = null

    fun move(normalizedDelta: Float): Int? {
        if (current.fixed || current.max <= current.min || !normalizedDelta.isFinite()) return null
        cursor = (cursor + normalizedDelta * (current.max - current.min))
            .coerceIn(current.min.toFloat(), current.max.toFloat())
        val target = cursor.roundToInt()
        pending = target.takeUnless { it == current.index }
        return pending
    }

    fun observed(level: MediaVolumeLevel) {
        // DND, safe-volume policy or an output route can constrain the write.
        // Re-anchor instead of reporting the requested value as if it occurred.
        if (pending != level.index || current.min != level.min || current.max != level.max || level.fixed) {
            cursor = level.index.toFloat()
        }
        current = level
        pending = null
    }
}
