package com.mangoloads.player.ui.glass

internal data class GlassBudgetTransition(
    val uptimeMs: Long,
    val from: GlassQualityBudget,
    val to: GlassQualityBudget,
    val missedInWindow: Int,
    val windowSize: Int,
)

/** Transient response to Android-reported frame deadlines; never disables glass during normal blur frame pacing. */
internal class SustainedGlassBudget {
    var budget: GlassQualityBudget = GlassQualityBudget.FULL
        private set
    private var warmupLeft = WARMUP_FRAMES
    private var frames = 0
    private var missed = 0
    private var severeMissed = 0
    private var badWindows = 0
    private var severeWindows = 0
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
        // Only genuinely frozen frames (>= 1.2s) jump straight to LIGHT fallback.
        severeFrames = if (durationNs >= 1_200_000_000L) severeFrames + 1 else 0
        if (severeFrames >= 4 && budget != GlassQualityBudget.LIGHT) {
            val prev = budget
            budget = GlassQualityBudget.LIGHT
            lastChangeMs = nowMs
            resetCounters()
            recordGlassBudgetTransition(GlassBudgetTransition(nowMs, prev, budget, 4, 4))
            return budget
        }
        frames++
        val missedFrame = dropped > 0 || durationNs > deadlineNs + deadlineNs / 12L
        if (missedFrame) missed++
        // Mid-range GPUs running real multi-pass glass blur often pace around 22–28 ms on 60 Hz panels.
        // Reserve LIGHT (which turns off backdrop blur) for sustained severe stalls (> 2.5x deadline or dropped).
        if (dropped > 0 || durationNs > (deadlineNs * 5L) / 2L) severeMissed++
        if (frames < WINDOW) return null

        val windowMissed = missed
        val windowSevere = severeMissed
        when {
            windowSevere >= SEVERE_DROP_THRESHOLD -> {
                severeWindows++
                badWindows++
                goodWindows = 0
            }
            windowMissed >= BALANCED_DROP_THRESHOLD -> {
                badWindows++
                severeWindows = 0
                goodWindows = 0
            }
            windowMissed <= RECOVER_MISSED_MAX -> {
                badWindows = 0
                severeWindows = 0
                goodWindows++
            }
            else -> {
                badWindows = 0
                severeWindows = 0
                goodWindows = 0
            }
        }
        frames = 0
        missed = 0
        severeMissed = 0

        val tier = when {
            budget == GlassQualityBudget.FULL && badWindows >= 3 && nowMs - lastChangeMs >= DROP_GAP_MS ->
                GlassQualityBudget.BALANCED
            budget == GlassQualityBudget.BALANCED && severeWindows >= 5 && nowMs - lastChangeMs >= LIGHT_DROP_GAP_MS ->
                GlassQualityBudget.LIGHT
            goodWindows >= 2 && nowMs - lastChangeMs >= RISE_GAP_MS -> when (budget) {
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
        severeWindows = 0
        goodWindows = 0
        val reportedMissed = if (tier == GlassQualityBudget.LIGHT) windowSevere else windowMissed
        recordGlassBudgetTransition(GlassBudgetTransition(nowMs, prev, tier, reportedMissed, WINDOW))
        return tier
    }

    private fun resetCounters() {
        frames = 0
        missed = 0
        severeMissed = 0
        badWindows = 0
        severeWindows = 0
        goodWindows = 0
        severeFrames = 0
    }

    private companion object {
        const val WARMUP_FRAMES = 12
        const val WINDOW = 24
        const val BALANCED_DROP_THRESHOLD = 14
        const val SEVERE_DROP_THRESHOLD = 18
        const val RECOVER_MISSED_MAX = 4
        const val DROP_GAP_MS = 2_000L
        const val LIGHT_DROP_GAP_MS = 4_000L
        const val RISE_GAP_MS = 2_000L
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
