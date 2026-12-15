package com.mangoloads.player.ui.player

/** Delay for unobstructed playback only; essential overlays and accessibility never lose controls. */
internal fun playbackChromeIdleDelayMillis(
    visible: Boolean,
    playing: Boolean,
    pausedReady: Boolean,
    blocked: Boolean,
): Long? = when {
    !visible || blocked -> null
    playing -> 3_000L
    pausedReady -> 5_000L
    else -> null
}
