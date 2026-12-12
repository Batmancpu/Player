package com.mangoloads.player.ui.player

/** Civil-time label recorded when verified positive playback is first admitted, never a duration. */
internal fun isWatchObservationTime(epochMs: Long): Boolean =
    epochMs in 946_684_800_000L..253_402_300_799_999L
