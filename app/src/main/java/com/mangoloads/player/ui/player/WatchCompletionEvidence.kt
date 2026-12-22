package com.mangoloads.player.ui.player

/**
 * Completion evidence for one verified movie or episode edition. This is media coverage,
 * not watch time. A rewind can replay wall time without increasing unique coverage.
 * The caller must increment continuity before any player position discontinuity.
 */
internal class WatchCompletionEvidence(private val durationMs: Long) {
    data class Sample(
        val elapsedMs: Long,
        val positionMs: Long,
        val isPlaying: Boolean,
        val speed: Float,
        val continuity: Long,
        val naturallyEnded: Boolean = false,
    )

    private data class Span(val start: Long, val end: Long)
    private val spans = ArrayList<Span>()
    private var prior: Sample? = null
    var completed: Boolean = false
        private set

    val coveredMs: Long
        get() = spans.sumOf { it.end - it.start }

    fun cutContinuity() { prior = null }

    fun observe(sample: Sample) {
        if (completed || durationMs <= 0L || sample.elapsedMs < 0L) return
        val previous = prior
        if (previous != null && sample.elapsedMs < previous.elapsedMs) return
        // Media3 can report a last clock tick just past the container duration
        // (4001 ms for a 4000 ms fixture). Only normalize a genuine stopped end;
        // the existing continuity/advance checks still exclude seek jumps.
        val endOverrun = minOf(50L, maxOf(1L, durationMs / 100L))
        val endpoint = if (sample.positionMs > durationMs && sample.naturallyEnded && !sample.isPlaying &&
            sample.positionMs - durationMs <= endOverrun
        ) sample.copy(positionMs = durationMs) else sample
        if (endpoint.positionMs !in 0L..durationMs || !endpoint.speed.isFinite() || endpoint.speed !in .25f..4f) {
            prior = null
            return
        }
        prior = endpoint
        val endTolerance = minOf(500L, durationMs / 100L)
        if (endpoint.naturallyEnded && !endpoint.isPlaying && endpoint.positionMs >= durationMs - endTolerance &&
            coveredMs >= durationMs - durationMs / 10L
        ) {
            completed = true
            return
        }
        if (previous == null || !previous.isPlaying || previous.continuity != endpoint.continuity) return
        // Speed changes break the interval instead of inferring approximate coverage.
        if (previous.speed != endpoint.speed) return
        val interval = endpoint.elapsedMs - previous.elapsedMs
        val advance = endpoint.positionMs - previous.positionMs
        if (interval !in 1L..10_000L || advance <= 0L ||
            advance > interval * previous.speed.toDouble() + 250.0
        ) return
        if (!addSpan(previous.positionMs, endpoint.positionMs)) return
        if (endpoint.naturallyEnded && !endpoint.isPlaying && endpoint.positionMs >= durationMs - endTolerance &&
            coveredMs >= durationMs - durationMs / 10L
        ) completed = true
    }

    private fun addSpan(start: Long, end: Long): Boolean {
        var index = 0
        while (index < spans.size && spans[index].end < start) index++
        var mergedStart = start
        var mergedEnd = end
        var after = index
        while (after < spans.size && spans[after].start <= mergedEnd) {
            mergedStart = minOf(mergedStart, spans[after].start)
            mergedEnd = maxOf(mergedEnd, spans[after].end)
            after++
        }
        // Saturation can undercount fragmented viewing; never merge through unobserved gaps.
        if (index == after && spans.size >= 128) return false
        spans.subList(index, after).clear()
        spans.add(index, Span(mergedStart, mergedEnd))
        return true
    }
}
