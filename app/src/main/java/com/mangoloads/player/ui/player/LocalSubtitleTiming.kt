package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.glass.PlayerUiSettingsStore

/** Shared caption-delay bounds; NextLib applies the offset at the renderer for text and bitmap cues. */
internal object SubtitleDelayPolicy {
    const val MIN_DELAY_MS = PlayerUiSettingsStore.MIN_CAPTION_DELAY_MS
    const val MAX_DELAY_MS = PlayerUiSettingsStore.MAX_CAPTION_DELAY_MS
    const val STEP_DELAY_MS = PlayerUiSettingsStore.CAPTION_DELAY_STEP_MS
    const val SLIDER_STEPS = (MAX_DELAY_MS - MIN_DELAY_MS) / STEP_DELAY_MS - 1

    fun normalizeDelayMs(delayMs: Int): Int =
        delayMs.coerceIn(MIN_DELAY_MS, MAX_DELAY_MS).let { bounded ->
            val adjustment = if (bounded >= 0) STEP_DELAY_MS / 2 else -(STEP_DELAY_MS / 2)
            ((bounded + adjustment) / STEP_DELAY_MS) * STEP_DELAY_MS
        }
}
