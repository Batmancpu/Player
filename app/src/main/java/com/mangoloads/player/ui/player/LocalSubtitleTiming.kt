package com.mangoloads.player.ui.player

import com.mangoloads.player.data.CaptionPreferenceBounds

/** Shared caption-delay bounds; NextLib applies the offset at the renderer for text and bitmap cues. */
internal object SubtitleDelayPolicy {
    const val MIN_DELAY_MS = CaptionPreferenceBounds.MIN_CAPTION_DELAY_MS
    const val MAX_DELAY_MS = CaptionPreferenceBounds.MAX_CAPTION_DELAY_MS
    const val STEP_DELAY_MS = CaptionPreferenceBounds.CAPTION_DELAY_STEP_MS
    const val SLIDER_STEPS = (MAX_DELAY_MS - MIN_DELAY_MS) / STEP_DELAY_MS - 1

    fun normalizeDelayMs(delayMs: Int): Int = CaptionPreferenceBounds.normalizeDelayMs(delayMs)
}
