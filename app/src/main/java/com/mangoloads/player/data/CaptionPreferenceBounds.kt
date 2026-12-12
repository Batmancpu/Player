package com.mangoloads.player.data

/** Shared limits for live playback settings and strictly validated portability. */
internal object CaptionPreferenceBounds {
    const val MIN_CAPTION_TEXT_SIZE = 0.035f
    const val MAX_CAPTION_TEXT_SIZE = 0.09f
    const val MIN_CAPTION_BOTTOM_PADDING = 0f
    const val MAX_CAPTION_BOTTOM_PADDING = 0.28f
    const val MIN_CAPTION_DELAY_MS = -10_000
    const val MAX_CAPTION_DELAY_MS = 10_000
    const val CAPTION_DELAY_STEP_MS = 100

    fun normalizeDelayMs(delayMs: Int): Int =
        delayMs.coerceIn(MIN_CAPTION_DELAY_MS, MAX_CAPTION_DELAY_MS).let { bounded ->
            val adjustment = if (bounded >= 0) CAPTION_DELAY_STEP_MS / 2 else -(CAPTION_DELAY_STEP_MS / 2)
            ((bounded + adjustment) / CAPTION_DELAY_STEP_MS) * CAPTION_DELAY_STEP_MS
        }
}
