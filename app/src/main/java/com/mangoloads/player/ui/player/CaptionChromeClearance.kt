package com.mangoloads.player.ui.player

internal data class CaptionViewportLayout(val bottomInsetPx: Int, val remainingBottomFraction: Float)

/** Reserve transport space for line-anchored and bitmap cues without compounding the text margin. */
internal fun captionViewportLayout(
    preferred: Float,
    letterbox: Float,
    chromeClearancePx: Int,
    viewportHeightPx: Int,
): CaptionViewportLayout {
    val original = (preferred + letterbox).coerceIn(0f, .48f)
    if (viewportHeightPx <= 0 || chromeClearancePx <= 0) return CaptionViewportLayout(0, original)
    val inset = chromeClearancePx.coerceAtMost((viewportHeightPx * .48f).toInt())
    val visibleHeight = viewportHeightPx - inset
    val remaining = ((original * viewportHeightPx - inset).coerceAtLeast(0f) / visibleHeight)
    return CaptionViewportLayout(inset, remaining)
}

/** Limit only the automatic lift for a typical two-line cue below the center transport. */
internal fun limitCaptionLetterboxLift(
    preferred: Float,
    letterbox: Float,
    viewportHeightPx: Int,
    centerTransportBottomPx: Float,
    textSizeFraction: Float,
): Float {
    if (viewportHeightPx <= 0 || letterbox <= 0f) return letterbox
    // Two line heights plus font padding; fixed-size captions use the original viewport.
    val automaticHeadroom = 1f - centerTransportBottomPx / viewportHeightPx - 3f * textSizeFraction - preferred
    return letterbox.coerceAtMost(automaticHeadroom.coerceAtLeast(0f))
}
