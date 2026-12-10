package com.mangoloads.player.ui.cinema

/**
 * Consumed vertical pixels, not gesture displacement or LazyColumn item indices.
 * Negative deltas move towards later items. Once compact, only the actual
 * leading list boundary can request expansion; reverse distance is irrelevant.
 */
internal class CinemaDockDirection(private val collapsePx: Float) {
    init { require(collapsePx > 0f) }

    private var distance = 0f
    private var lastCollapsed: Boolean? = null

    fun reset() {
        distance = 0f
        lastCollapsed = null
    }

    /** Null means retain the current target; never restarts its spring. */
    fun consume(deltaY: Float, collapsed: Boolean, atTop: Boolean): Boolean? {
        if (lastCollapsed != collapsed) {
            distance = 0f
            lastCollapsed = collapsed
        }
        if (!deltaY.isFinite()) return null
        if (atTop) {
            distance = 0f
            return if (collapsed) false else null
        }
        if (collapsed || deltaY > 0f) {
            distance = 0f
            return null
        }
        if (deltaY == 0f) return null
        distance += -deltaY
        if (distance < collapsePx) return null
        distance = 0f
        return true
    }
}
