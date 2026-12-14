package com.mangoloads.player.ui.player

/** Verified local candidates only. A filename may narrow lookup, never decide a transition. */
internal data class VerifiedEpisodeSlot(
    val series: String,
    val season: Int,
    val number: Int,
    val documentId: String,
    val revision: String,
)

internal fun nextVerifiedEpisode(current: VerifiedEpisodeSlot, candidates: List<VerifiedEpisodeSlot>): VerifiedEpisodeSlot? {
    if (current.series.isBlank() || current.season !in 1..999 || current.number !in 1..9998 ||
        current.documentId.isBlank() || current.revision.isBlank() || candidates.size > 32) return null
    return candidates.filter {
        it.series == current.series && it.season == current.season && it.number == current.number + 1
    }.singleOrNull()?.takeIf { it.documentId.isNotBlank() && it.documentId != current.documentId &&
        it.revision.isNotBlank() && it.revision != current.revision }
}

/** Play renders must be continuous through the end. Commands/discontinuities reset the anchor. */
internal class NaturalEpisodeEndGate {
    private data class Start(val position: Long, val elapsed: Long, val speed: Float)
    private var start: Start? = null

    fun reset() { start = null }

    fun observe(
        positionMs: Long, durationMs: Long, elapsedMs: Long, speed: Float,
        playing: Boolean, naturalEnd: Boolean, foreground: Boolean, interrupted: Boolean,
    ): Boolean {
        if (interrupted || !foreground || durationMs < 60_000L ||
            positionMs !in 0..durationMs || !speed.isFinite() || speed !in .25f..4f
        ) {
            reset()
            return false
        }
        if (naturalEnd) {
            val anchor = start
            reset()
            if (anchor == null || anchor.speed != speed || elapsedMs < anchor.elapsed || positionMs < anchor.position)
                return false
            val elapsed = elapsedMs - anchor.elapsed
            val advanced = positionMs - anchor.position
            return elapsed >= 2_500L && advanced >= 2_000L &&
                advanced <= elapsed.toDouble() * speed + 750.0 &&
                positionMs in (durationMs - 750L)..durationMs
        }
        if (!playing) reset()
        else if (start?.let { it.speed != speed || it.elapsed > elapsedMs || it.position > positionMs } != false)
            start = Start(positionMs, elapsedMs, speed)
        return false
    }
}
