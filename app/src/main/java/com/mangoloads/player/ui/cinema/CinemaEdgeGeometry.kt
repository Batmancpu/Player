package com.mangoloads.player.ui.cinema

/** Preserve the real system inset while shrinking only the drawable effect extent. */
internal fun progressiveEdgeExtentDp(statusInsetDp: Float, extentFraction: Float = .5f): Float {
    require(statusInsetDp.isFinite() && statusInsetDp >= 0f)
    require(extentFraction.isFinite() && extentFraction in 0f..1f)
    return maxOf(statusInsetDp, (statusInsetDp + 34f) * extentFraction)
}


internal data class HomeHeaderPose(val translationDp: Float, val alpha: Float, val blurTier: Int, val interactive: Boolean)

/** Scroll input, not animation time: reverse movement retraces the same pose. */
internal fun homeHeaderPose(displacementDp: Float): HomeHeaderPose {
    val d = if (displacementDp.isFinite()) displacementDp.coerceIn(0f, 80f) else 80f
    val t = ((d - 12f) / 58f).coerceIn(0f, 1f)
    val eased = t * t * (3f - 2f * t)
    return HomeHeaderPose(-.67f * d, 1f - eased, when {
        d < 16f -> 0
        d < 32f -> 1
        d < 48f -> 2
        else -> 3
    }, d < 12f)
}
