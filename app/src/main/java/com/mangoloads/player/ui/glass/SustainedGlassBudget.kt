package com.mangoloads.player.ui.glass

internal data class GlassBudgetTransition(
    val uptimeMs: Long,
    val from: GlassQualityBudget,
    val to: GlassQualityBudget,
    val missedInWindow: Int,
    val windowSize: Int,
)

/** Transient response to Android-reported frame deadlines; no source-video or saved-setting authority. */
internal class SustainedGlassBudget {
    var budget: GlassQualityBudget = GlassQualityBudget.FULL
        private set
    private var warmupLeft = WARMUP_FRAMES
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
        if (warmupLeft > 0) {
            warmupLeft--
            return null
        }
        // A multi-second frame makes a normal 24-frame window take minutes.
        severeFrames = if (durationNs >= 1_000_000_000L) severeFrames + 1 else 0
        if (severeFrames >= 4 && budget != GlassQualityBudget.LIGHT) {
            val prev = budget
            budget = GlassQualityBudget.LIGHT
            lastChangeMs = nowMs
            frames = 0
            missed = 0
            badWindows = 0
            goodWindows = 0
            severeFrames = 0
            recordGlassBudgetTransition(GlassBudgetTransition(nowMs, prev, budget, 4, 4))
            return budget
        }
        frames++
        if (dropped > 0 || durationNs > deadlineNs + deadlineNs / 12L) missed++
        if (frames < WINDOW) return null

        val windowMissed = missed
        when {
            windowMissed >= WINDOW / 2 -> {
                badWindows++
                goodWindows = 0
            }
            windowMissed <= 2 -> {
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
            badWindows >= 3 && nowMs - lastChangeMs >= DROP_GAP_MS -> when (budget) {
                GlassQualityBudget.FULL -> GlassQualityBudget.BALANCED
                GlassQualityBudget.BALANCED, GlassQualityBudget.LIGHT -> GlassQualityBudget.LIGHT
            }
            goodWindows >= 3 && nowMs - lastChangeMs >= RISE_GAP_MS -> when (budget) {
                GlassQualityBudget.LIGHT -> GlassQualityBudget.BALANCED
                GlassQualityBudget.BALANCED, GlassQualityBudget.FULL -> GlassQualityBudget.FULL
            }
            else -> budget
        }
        if (tier == budget) return null
        val prev = budget
        budget = tier
        lastChangeMs = nowMs
        badWindows = 0
        goodWindows = 0
        recordGlassBudgetTransition(GlassBudgetTransition(nowMs, prev, tier, windowMissed, WINDOW))
        return tier
    }

    private companion object {
        const val WARMUP_FRAMES = 12
        const val WINDOW = 24
        const val DROP_GAP_MS = 1_500L
        const val RISE_GAP_MS = 2_500L
    }
}

private val glassBudgetTransitionLock = Any()
private val glassBudgetTransitions = ArrayDeque<GlassBudgetTransition>(8)

internal fun recordGlassBudgetTransition(event: GlassBudgetTransition) {
    synchronized(glassBudgetTransitionLock) {
        if (glassBudgetTransitions.size == 8) glassBudgetTransitions.removeFirst()
        glassBudgetTransitions.addLast(event)
    }
}

internal fun recentGlassBudgetTransitions(): List<GlassBudgetTransition> =
    synchronized(glassBudgetTransitionLock) { glassBudgetTransitions.toList() }
