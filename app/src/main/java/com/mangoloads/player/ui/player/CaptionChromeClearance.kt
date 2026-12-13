package com.mangoloads.player.ui.player

/** Raise normally positioned cues only when user placement would intersect bottom controls. */
internal fun captionBottomFraction(
    preferred: Float,
    letterbox: Float,
    chromeClearancePx: Int,
    viewportHeightPx: Int,
): Float {
    val original = (preferred + letterbox).coerceIn(0f, .48f)
    val chrome = if (viewportHeightPx > 0 && chromeClearancePx > 0)
        (chromeClearancePx.toFloat() / viewportHeightPx).coerceAtMost(.48f) else 0f
    return maxOf(original, chrome)
}
