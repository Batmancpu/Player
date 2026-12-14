package com.mangoloads.player.ui.player

import androidx.media3.common.Player

/** Read-only samples from one attached Media3 renderer; no polling or player mutation. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal class WatchMedia3Sampler {
    val renderer: Any = Any()
    private var continuity = 0L

    fun onPositionDiscontinuity() {
        continuity++
    }

    fun sample(
        player: Player, foreground: Boolean, forcePaused: Boolean = false, naturalEnd: Boolean = false,
    ): WatchRendererSignal.Position = WatchRendererSignal.Position(
        renderer, archivePositionInTimeline(player.currentPosition, player.duration), player.duration,
        player.isPlaying && foreground && !forcePaused,
        player.playbackParameters.speed, continuity, naturalEnd && foreground,
    )

    fun onEvents(player: Player, events: Player.Events, foreground: Boolean): WatchRendererSignal.Position? {
        val changedItem = events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
        val jumped = changedItem || events.contains(Player.EVENT_POSITION_DISCONTINUITY)
        if (changedItem) continuity++
        val playbackChanged = events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED)
        if (!jumped && !playbackChanged && !events.contains(Player.EVENT_IS_PLAYING_CHANGED) &&
            !events.contains(Player.EVENT_PLAYBACK_PARAMETERS_CHANGED)
        ) return null
        return sample(
            player, foreground,
            naturalEnd = !jumped && playbackChanged && player.playbackState == Player.STATE_ENDED,
        )
    }
}

/** A small output clock tail is not extra watched content and must not discard valid continuity. */
internal fun archivePositionInTimeline(positionMs: Long, durationMs: Long): Long =
    if (durationMs > 0L && positionMs > durationMs && positionMs - durationMs <= 100L) durationMs else positionMs
