package com.mangoloads.player.ui.cinema

/** Preserve the real system inset while shrinking only the drawable effect extent. */
internal fun progressiveEdgeExtentDp(statusInsetDp: Float, extentFraction: Float = .5f): Float {
    require(statusInsetDp.isFinite() && statusInsetDp >= 0f)
    require(extentFraction.isFinite() && extentFraction in 0f..1f)
    return maxOf(statusInsetDp, (statusInsetDp + 34f) * extentFraction)
}
