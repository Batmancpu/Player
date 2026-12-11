package com.mangoloads.player.ui.player

import android.media.AudioManager

/** The current Android stream range, never Media3's independent gain scalar. */
internal data class MediaVolumeLevel(val min: Int, val max: Int, val index: Int, val fixed: Boolean) {
    val percent: Int
        get() = if (max <= 0) 0 else (index.coerceIn(0, max) * 100L / max).toInt()
}

/** Device adapter: no privileged flags and no overrides for OS volume limits. */
internal class SystemMediaVolume(private val audio: AudioManager) {
    private val stream = AudioManager.STREAM_MUSIC

    fun snapshot(): MediaVolumeLevel? = try {
        val min = audio.getStreamMinVolume(stream)
        val max = audio.getStreamMaxVolume(stream)
        if (min > max) null else MediaVolumeLevel(min, max, audio.getStreamVolume(stream), audio.isVolumeFixed)
    } catch (_: RuntimeException) {
        null
    }

    fun request(index: Int): MediaVolumeLevel? {
        val before = snapshot() ?: return null
        val target = index.coerceIn(before.min, before.max)
        if (target != before.index && !before.fixed) {
            try {
                audio.setStreamVolume(stream, target, 0)
            } catch (_: RuntimeException) {
                // Policy or routing may change in the middle of a gesture.
                // Report the observed value; don't retry with different flags.
            }
        }
        return snapshot() ?: before
    }
}
