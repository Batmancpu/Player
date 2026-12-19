package com.mangoloads.player.ui.player

internal data class CaptionViewportLayout(val bottomInsetPx: Int, val remainingBottomFraction: Float)

/** Reserve transport space for line-anchored and bitmap cues without compounding the text margin. */
internal fun captionViewportLayout(
    preferred: Float,
    letterbox: Float,
    chromeClearancePx: Int,
    viewportHeightPx: Int,
    maxInsetFraction: Float = .48f,
): CaptionViewportLayout {
    val original = (preferred + letterbox).coerceIn(0f, .48f)
    if (viewportHeightPx <= 0 || chromeClearancePx <= 0) return CaptionViewportLayout(0, original)
    val inset = chromeClearancePx.coerceAtMost((viewportHeightPx * maxInsetFraction.coerceIn(0f, .75f)).toInt())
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

/** Insets in the subtitle view's own coordinates. Prefer a side lane when it remains readable. */
internal data class CaptionExclusionInsets(val right: Int = 0, val bottom: Int = 0)

internal fun captionMenuExclusion(
    width: Int, height: Int, menuLeft: Int, menuTop: Int, menuRight: Int, menuBottom: Int,
    minimumLaneWidth: Int, gap: Int,
): CaptionExclusionInsets {
    if (width <= 0 || height <= 0 || menuRight <= 0 || menuLeft >= width ||
        menuBottom <= 0 || menuTop >= height) return CaptionExclusionInsets()
    val leftLane = (menuLeft - gap).coerceIn(0, width)
    if (leftLane >= minimumLaneWidth && menuRight >= width - gap) {
        return CaptionExclusionInsets(right = width - leftLane)
    }
    return CaptionExclusionInsets(bottom = (height - menuTop + gap).coerceIn(0, (height * .48f).toInt()))
}

/** Reserve a side lane when a two-line cue cannot fit below the transport. */
internal fun captionTransportExclusion(
    width: Int, height: Int, bottomClearance: Int, centerBottom: Float,
    transportHalfWidth: Int, minimumLane: Int, cueHeight: Int, gap: Int,
): CaptionExclusionInsets {
    if (width <= 0 || height <= 0 || centerBottom <= 0f ||
        height - bottomClearance - centerBottom >= cueHeight + gap) return CaptionExclusionInsets()
    val leftLane = (width / 2 - transportHalfWidth - gap).coerceAtLeast(0)
    return if (leftLane >= minimumLane) CaptionExclusionInsets(right = width - leftLane)
    else CaptionExclusionInsets(bottom = (centerBottom + gap).toInt().coerceAtMost((height * .48f).toInt()))
}
