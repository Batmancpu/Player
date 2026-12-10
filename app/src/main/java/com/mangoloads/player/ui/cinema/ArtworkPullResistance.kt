package com.mangoloads.player.ui.cinema

/** Keep the established pull resistance but repay only visible artwork displacement on reversal. */
internal class ArtworkPullResistance(private val maximumPull: Float) {
    init { require(maximumPull.isFinite() && maximumPull > 0f) }

    fun visible(raw: Float): Float = maximumPull * (1f - 1f / (1f + raw / maximumPull))

    fun repay(raw: Float, reverseDistance: Float): Repayment {
        val displayed = visible(raw)
        val paid = minOf(displayed, reverseDistance.coerceAtLeast(0f))
        if (paid == 0f) return Repayment(raw, 0f)
        val remaining = displayed - paid
        val remainingRaw = if (remaining <= 0f) 0f else
            (maximumPull.toDouble() * remaining / (maximumPull - remaining)).toFloat().coerceIn(0f, raw)
        return Repayment(remainingRaw, paid)
    }

    data class Repayment(val raw: Float, val consumed: Float)
}
