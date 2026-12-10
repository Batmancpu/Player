package com.mangoloads.player.ui.cinema

/**
 * Consumed vertical pixels, not gesture displacement or LazyColumn item indices.
 * Negative deltas move the catalogue towards later items. A direction change
 * starts a fresh threshold; distance in the already-requested direction is ignored.
 */
internal class CinemaDockDirection(
    private val collapsePx: Float,
    private val expandPx: Float,
) {
    init { require(collapsePx > 0f && expandPx > 0f) }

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
        if (!deltaY.isFinite() || deltaY == 0f) return null
        if (atTop && deltaY > 0f) {
            distance = 0f
            return if (collapsed) false else null
        }
        val towardOtherState = if (collapsed) deltaY > 0f else deltaY < 0f
        if (!towardOtherState) {
            distance = 0f
            return null
        }
        distance += kotlin.math.abs(deltaY)
        val threshold = if (collapsed) expandPx else collapsePx
        if (distance < threshold) return null
        distance = 0f
        return !collapsed
    }
}
