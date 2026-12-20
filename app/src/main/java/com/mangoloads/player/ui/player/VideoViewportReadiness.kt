package com.mangoloads.player.ui.player

import kotlin.math.abs

/** FIT must have a laid-out picture with the media's display aspect before
 * removing opening art. Other framing modes deliberately crop or stretch. */
internal fun videoViewportReady(
    width: Int, height: Int, videoWidth: Int, videoHeight: Int,
    pixelRatio: Float, fit: Boolean,
): Boolean {
    if (width <= 0 || height <= 0 || videoWidth <= 0 || videoHeight <= 0 ||
        !pixelRatio.isFinite() || pixelRatio <= 0f) return false
    if (!fit) return true
    val expected = videoWidth.toDouble() * pixelRatio / videoHeight
    val actual = width.toDouble() / height
    // AspectRatioFrameLayout permits a small deformation before remeasurement.
    return abs(actual / expected - 1.0) <= .025
}
