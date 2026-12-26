package com.mangoloads.player.ui.privacy

/** Bounded Android UI frame measurements. Display refresh rate is a separate observation. */
internal data class FrameDeadlineSummary(
    val samples: Int, val missed: Int, val droppedReports: Long,
    val p50Ns: Long, val p95Ns: Long, val p99Ns: Long, val worstNs: Long,
)

internal class FrameDeadlineSamples(private val capacity: Int = 240) {
    private val durations = LongArray(capacity.also { require(it > 0) })
    private val misses = BooleanArray(capacity)
    private var size = 0
    private var next = 0
    private var dropped = 0L

    @Synchronized fun record(durationNs: Long, deadlineNs: Long, droppedReports: Int) {
        dropped = (dropped + droppedReports.coerceAtLeast(0)).coerceAtMost(1_000_000_000L)
        if (durationNs <= 0 || deadlineNs <= 0 || droppedReports != 0) return
        durations[next] = durationNs
        misses[next] = durationNs > deadlineNs
        next = (next + 1) % capacity
        size = (size + 1).coerceAtMost(capacity)
    }

    @Synchronized fun summary(): FrameDeadlineSummary? {
        if (size == 0) return null
        val sorted = durations.copyOf(size).sortedArray()
        fun percentile(p: Int) = sorted[((size * p + 99) / 100 - 1).coerceIn(0, size - 1)]
        return FrameDeadlineSummary(size, misses.take(size).count { it }, dropped,
            percentile(50), percentile(95), percentile(99), sorted.last())
    }
}

internal data class StagePercentiles(val p50Ns: Long, val p95Ns: Long, val worstNs: Long)

internal data class FrameStageSummary(
    val samples: Int,
    val missed: Int,
    val droppedReports: Long,
    val total: StagePercentiles,
    val layoutMeasure: StagePercentiles,
    val draw: StagePercentiles,
    val sync: StagePercentiles,
    val commandIssue: StagePercentiles,
    val swapBuffers: StagePercentiles,
)

internal class FrameStageSamples(private val capacity: Int = 240) {
    private val total = LongArray(capacity.also { require(it > 0) })
    private val layoutMeasure = LongArray(capacity)
    private val draw = LongArray(capacity)
    private val sync = LongArray(capacity)
    private val commandIssue = LongArray(capacity)
    private val swapBuffers = LongArray(capacity)
    private val misses = BooleanArray(capacity)
    private var size = 0
    private var next = 0
    private var dropped = 0L

    @Synchronized fun record(
        totalNs: Long,
        layoutMeasureNs: Long,
        drawNs: Long,
        syncNs: Long,
        commandIssueNs: Long,
        swapBuffersNs: Long,
        deadlineNs: Long,
        droppedReports: Int,
    ) {
        dropped = (dropped + droppedReports.coerceAtLeast(0)).coerceAtMost(1_000_000_000L)
        if (totalNs <= 0 || deadlineNs <= 0 || droppedReports != 0) return
        total[next] = totalNs
        layoutMeasure[next] = layoutMeasureNs.coerceAtLeast(0L)
        draw[next] = drawNs.coerceAtLeast(0L)
        sync[next] = syncNs.coerceAtLeast(0L)
        commandIssue[next] = commandIssueNs.coerceAtLeast(0L)
        swapBuffers[next] = swapBuffersNs.coerceAtLeast(0L)
        misses[next] = totalNs > deadlineNs
        next = (next + 1) % capacity
        size = (size + 1).coerceAtMost(capacity)
    }

    @Synchronized fun summary(): FrameStageSummary? {
        if (size == 0) return null
        fun stats(values: LongArray): StagePercentiles {
            val sorted = values.copyOf(size).sortedArray()
            fun pct(p: Int) = sorted[((size * p + 99) / 100 - 1).coerceIn(0, size - 1)]
            return StagePercentiles(pct(50), pct(95), sorted.last())
        }
        return FrameStageSummary(
            samples = size,
            missed = misses.take(size).count { it },
            droppedReports = dropped,
            total = stats(total),
            layoutMeasure = stats(layoutMeasure),
            draw = stats(draw),
            sync = stats(sync),
            commandIssue = stats(commandIssue),
            swapBuffers = stats(swapBuffers),
        )
    }
}

internal val uiFrameDeadlineSamples = FrameDeadlineSamples()
internal val uiFrameStageSamples = FrameStageSamples()
