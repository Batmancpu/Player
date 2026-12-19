package com.mangoloads.player.ui.glass

/** Transient response to Android-reported frame deadlines; no source-video or saved-setting authority. */
internal class SustainedGlassBudget {
    var budget: GlassQualityBudget = GlassQualityBudget.FULL
        private set
    private var frames = 0
    private var missed = 0
    private var badWindows = 0
    private var goodWindows = 0
    private var lastChangeMs = 0L
    private var severeFrames = 0

    /** Returns a new cap only on a real tier transition, so raw measurements never recompose UI. */
    fun record(durationNs: Long, deadlineNs: Long, nowMs: Long, dropped: Int = 0): GlassQualityBudget? {
        if (deadlineNs !in 4_000_000L..100_000_000L || durationNs !in 1L..10_000_000_000L ||
            nowMs < lastChangeMs) return null
        // A multi-second frame makes a normal 24-frame window take minutes.
        severeFrames = if (durationNs >= 1_000_000_000L) severeFrames + 1 else 0
        if (severeFrames >= 4 && budget != GlassQualityBudget.LIGHT) {
            budget = GlassQualityBudget.LIGHT
            lastChangeMs = nowMs
            frames = 0
            missed = 0
            badWindows = 0
            goodWindows = 0
            severeFrames = 0
            return budget
        }
        frames++
        if (dropped > 0 || durationNs > deadlineNs + deadlineNs / 12L) missed++
        if (frames < WINDOW) return null

        when {
            missed >= WINDOW / 3 -> {
                badWindows++
                goodWindows = 0
            }
            missed <= 1 -> {
                badWindows = 0
                goodWindows++
            }
            else -> {
                badWindows = 0
                goodWindows = 0
            }
        }
        frames = 0
        missed = 0

        val tier = when {
            badWindows >= 2 && nowMs - lastChangeMs >= DROP_GAP_MS -> when (budget) {
                GlassQualityBudget.FULL -> GlassQualityBudget.BALANCED
                GlassQualityBudget.BALANCED, GlassQualityBudget.LIGHT -> GlassQualityBudget.LIGHT
            }
            goodWindows >= 6 && nowMs - lastChangeMs >= RISE_GAP_MS -> when (budget) {
                GlassQualityBudget.LIGHT -> GlassQualityBudget.BALANCED
                GlassQualityBudget.BALANCED, GlassQualityBudget.FULL -> GlassQualityBudget.FULL
            }
            else -> budget
        }
        if (tier == budget) return null
        budget = tier
        lastChangeMs = nowMs
        badWindows = 0
        goodWindows = 0
        return tier
    }

    private companion object {
        const val WINDOW = 24
        const val DROP_GAP_MS = 500L
        const val RISE_GAP_MS = 4_500L
    }
}
