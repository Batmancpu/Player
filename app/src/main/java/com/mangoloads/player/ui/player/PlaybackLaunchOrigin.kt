package com.mangoloads.player.ui.player

import kotlin.math.abs

/** Captured from the selected, currently attached Play/Resume control. */
internal data class PlaybackLaunchOrigin private constructor(
    val left: Float, val top: Float, val right: Float, val bottom: Float,
    private val aspect: Float,
) {
    fun compatible(width: Float, height: Float): Boolean =
        width > 0f && height > 0f && abs(width / height / aspect - 1f) <= .15f

    fun expanded(progress: Float): PlaybackRevealBounds {
        val fraction = progress.coerceIn(0f, 1f)
        return PlaybackRevealBounds(left * (1f - fraction), top * (1f - fraction),
            right + (1f - right) * fraction, bottom + (1f - bottom) * fraction)
    }

    companion object {
        fun fromPixels(left: Float, top: Float, right: Float, bottom: Float, width: Int, height: Int): PlaybackLaunchOrigin? {
            if (width <= 0 || height <= 0 || !left.isFinite() || !top.isFinite() || !right.isFinite() || !bottom.isFinite()) return null
            val l = (left / width).coerceIn(0f, 1f)
            val t = (top / height).coerceIn(0f, 1f)
            val r = (right / width).coerceIn(0f, 1f)
            val b = (bottom / height).coerceIn(0f, 1f)
            if (r <= l || b <= t) return null
            return PlaybackLaunchOrigin(l, t, r, b, width.toFloat() / height)
        }
    }
}

internal data class PlaybackRevealBounds(val left: Float, val top: Float, val right: Float, val bottom: Float)
