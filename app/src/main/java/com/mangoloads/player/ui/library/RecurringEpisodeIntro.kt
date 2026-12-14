package com.mangoloads.player.ui.library

import kotlin.math.abs

/** Opaque verified local library binding, not a title or a provider request. */
internal data class LocalEpisodeFingerprintKey(
    val seriesBinding: String,
    val season: Int,
    val episode: Int,
    val editionRevision: String,
    val durationMs: Long,
) {
    val valid: Boolean get() = OpaqueSegmentKey.matches(seriesBinding) &&
        OpaqueSegmentKey.matches(editionRevision) && season in 1..999 && episode in 1..9999 &&
        durationMs in 60_000L..(8L * 60L * 60L * 1_000L)
}

/** A bounded half-second grid starting at source position zero. Null means no usable audio evidence. */
internal data class EpisodeOpeningPrint(val key: LocalEpisodeFingerprintKey, val audioMarks: List<Long?>)

internal data class RecurringEpisodeIntro(
    val key: LocalEpisodeFingerprintKey,
    val startMs: Long,
    val endMs: Long,
) {
    fun targetFor(current: LocalEpisodeFingerprintKey, positionMs: Long): Long? =
        endMs.takeIf { current == key && positionMs >= startMs && positionMs < endMs }
}

private val OpaqueSegmentKey = Regex("[a-f0-9]{64}")
private const val GridMs = 500L
private const val MaxMarks = 360
private const val MinRun = 24
private const val MaxRun = 240
private const val MaxOffset = 150
private const val MatchBits = 7
private const val BoundaryBits = 13

private data class RecurringRun(val target: Int, val peer: Int, val length: Int) {
    val end: Int get() = target + length
}

/**
 * Find one strong recurring opening across three or more distinct episodes of a confirmed local
 * season. Only returned as an eligible user action; no cache writes, decode, network or seeks.
 */
internal fun detectRecurringEpisodeIntro(
    target: EpisodeOpeningPrint,
    peers: List<EpisodeOpeningPrint>,
): RecurringEpisodeIntro? {
    if (!target.hasBoundedAudio() || peers.size !in 2..5 ||
        peers.any { !it.hasBoundedAudio() || it.key.seriesBinding != target.key.seriesBinding ||
            it.key.season != target.key.season || it.key.episode == target.key.episode
        } || peers.map { it.key.episode }.distinct().size != peers.size
    ) return null

    val runs = peers.map { uniqueMatchingRun(target.audioMarks, it.audioMarks) ?: return null }
    if (runs.maxOf { it.target } - runs.minOf { it.target } > 2 ||
        runs.maxOf { it.end } - runs.minOf { it.end } > 2
    ) return null

    val start = runs.maxOf { it.target }
    val end = runs.minOf { it.end }
    if (end - start < MinRun || end * GridMs > target.key.durationMs / 3) return null
    return RecurringEpisodeIntro(target.key, start * GridMs, end * GridMs)
}

private fun EpisodeOpeningPrint.hasBoundedAudio(): Boolean = key.valid &&
    audioMarks.size in (MinRun + 2)..MaxMarks && audioMarks.size * GridMs <= key.durationMs

private fun uniqueMatchingRun(targetMarks: List<Long?>, peerMarks: List<Long?>): RecurringRun? {
    val candidates = mutableListOf<RecurringRun>()
    for (offset in -MaxOffset..MaxOffset) {
        val low = maxOf(0, -offset)
        val high = minOf(targetMarks.size, peerMarks.size - offset)
        var start = low
        var length = 0
        for (i in low until high) {
            val distance = audioDistance(targetMarks[i], peerMarks[i + offset])
            if (distance != null && distance <= MatchBits) {
                if (length == 0) start = i
                length++
            } else {
                // One measured AAC transition can straddle the cut. A second independently
                // contrasting bin may corroborate the boundary, but neither bin is skippable.
                val endContrasts = distance != null && (distance >= BoundaryBits ||
                    (distance > MatchBits && i + 1 < high &&
                        (audioDistance(targetMarks[i + 1], peerMarks[i + 1 + offset]) ?: -1) >= BoundaryBits))
                if (length in MinRun..MaxRun && start > low && endContrasts) {
                    val before = audioDistance(targetMarks[start - 1], peerMarks[start - 1 + offset])
                    if (before != null && before >= BoundaryBits &&
                        targetMarks.subList(start, i).distinct().size >= 10
                    ) candidates += RecurringRun(start, start + offset, length)
                }
                length = 0
            }
        }
        // A run still matching at an observation edge has no verified end.
    }

    val longest = candidates.maxByOrNull { it.length } ?: return null
    if (candidates.any { it !== longest && it.length >= longest.length - 3 &&
            (abs(it.target - longest.target) > 2 || abs(it.peer - longest.peer) > 2) }
    ) return null
    return longest
}

private fun audioDistance(a: Long?, b: Long?): Int? =
    if (a == null || b == null) null else java.lang.Long.bitCount(a xor b)
