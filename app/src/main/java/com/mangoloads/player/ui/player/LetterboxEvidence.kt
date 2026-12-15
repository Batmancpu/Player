package com.mangoloads.player.ui.player

/** Per-axis crop measured in downsampled grid cells. Null means that no automatic crop is safe. */
internal data class LetterboxInsets(
    val width: Int,
    val height: Int,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

internal data class LetterboxSample(val actualTimestampMs: Long, val luma: ByteArray)

/**
 * Strict detector for centered, continuous, black baked-in borders. Keep a cell of safety
 * and never infer a crop from a narrow shadow band, single frame, all-dark scene or duplicate
 * decode result. Inputs are SDR luma samples from the exact file revision, never UI pixels.
 * A candidate only describes sampled pixels; it cannot prove that later credits or a frame
 * outside the samples are safe. Do not apply it to playback without separate presentation policy.
 */
internal object LetterboxEvidence {
    private const val minSampleCount = 5
    private const val maxSampleCount = 8
    private const val minTimeSeparationMs = 500L
    private const val black = 18
    private const val content = 44
    private const val interiorBright = 50

    fun detect(width: Int, height: Int, runtimeMs: Long, samples: List<LetterboxSample>): LetterboxInsets? {
        if (width !in 48..128 || height !in 32..96 || samples.size !in minSampleCount..maxSampleCount) return null
        if (runtimeMs < 5_000L || samples.any { it.actualTimestampMs !in 0L until runtimeMs || it.luma.size != width * height }) return null
        val timestamps = samples.map { it.actualTimestampMs }.sorted()
        if (timestamps.first() > runtimeMs / 4 || timestamps.last() < runtimeMs - runtimeMs / 4) return null
        if (timestamps.zipWithNext().any { (a, b) -> b - a < minTimeSeparationMs }) return null
        val frames = samples.map { inset(width, height, it.luma) ?: return null }
        val first = frames.first()
        val horizontal = first.top > 0
        if (frames.any { (it.top > 0) != horizontal }) return null
        fun stable(read: (LetterboxInsets) -> Int): Int? {
            val values = frames.map(read)
            val low = values.min()
            return low.takeIf { values.max() - it <= 1 }
        }
        return LetterboxInsets(width, height, stable { it.left } ?: return null, stable { it.top } ?: return null,
            stable { it.right } ?: return null, stable { it.bottom } ?: return null)
    }

    private fun inset(width: Int, height: Int, luma: ByteArray): LetterboxInsets? {
        fun value(x: Int, y: Int) = luma[y * width + x].toInt() and 255
        val middleX = (width / 4) until (3 * width / 4)
        val middleY = (height / 4) until (3 * height / 4)
        val centerBright = middleY.sumOf { y -> middleX.count { x -> value(x, y) >= interiorBright } }
        if (centerBright * 3 < middleY.count() * middleX.count()) return null
        fun bounds(extent: Int, cross: Int, at: (Int, Int) -> Int): Pair<Int, Int>? {
            fun depth(reverse: Boolean): Int? {
                fun pixel(row: Int, span: Int) = at(if (reverse) extent - 1 - row else row, span)
                val capped = extent / 5
                var depth = 0
                while (depth <= capped && (0 until cross).all { pixel(depth, it) <= black }) depth++
                if (depth < 3 || depth > capped) return null
                // A broad bright edge in the next two rows is strong evidence of a matte
                // boundary, unlike general shadows/vignettes. False negatives are acceptable.
                val interior = (depth until depth + 2).sumOf { row ->
                    (0 until cross).count { span -> pixel(row, span) >= content }
                }
                if (interior < cross) return null
                return depth
            }
            val start = depth(false) ?: return null
            val end = depth(true) ?: return null
            if (kotlin.math.abs(start - end) > 1) return null
            return (start - 1) to (end - 1)
        }
        val rows = bounds(height, width) { y, x -> value(x, y) }
        val cols = bounds(width, height) { x, y -> value(x, y) }
        return when {
            rows != null && cols == null -> LetterboxInsets(width, height, 0, rows.first, 0, rows.second)
            rows == null && cols != null -> LetterboxInsets(width, height, cols.first, 0, cols.second, 0)
            else -> null
        }
    }
}
