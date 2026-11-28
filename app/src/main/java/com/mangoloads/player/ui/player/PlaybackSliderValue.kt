package com.mangoloads.player.ui.player

/** Returns the value the seek UI should render, including the in-progress scrub position. */
internal fun playbackSliderPositionMs(
    positionMs: Long,
    scrubPositionMs: Long,
    isScrubbing: Boolean,
    durationMs: Long,
): Long {
    val end = durationMs.coerceAtLeast(0L)
    return (if (isScrubbing) scrubPositionMs else positionMs).coerceIn(0L, end)
}
