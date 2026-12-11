package com.mangoloads.player.ui.player

import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi

/** Adapts the existing local Media3/NextLib engine without changing its source
 * factory, decoder management, or SAF and offline restrictions. */
@androidx.annotation.OptIn(UnstableApi::class)
internal class Media3PlaybackBackend(
    override val identity: PlaybackIdentity,
    private val player: Player,
    private val releaseEngine: () -> Unit,
) : PlaybackBackend {
    override fun snapshot(): PlaybackSnapshot = PlaybackSnapshot(
        identity = identity,
        positionMs = player.currentPosition.coerceAtLeast(0L),
        durationMs = player.duration.takeIf { it > 0L && it != C.TIME_UNSET },
        bufferedPositionMs = player.bufferedPosition.takeIf { it >= 0L },
        playRequested = player.playWhenReady,
        playing = player.isPlaying,
        readiness = when {
            player.playerError != null -> PlaybackReadiness.ERROR
            player.playbackState == Player.STATE_BUFFERING -> PlaybackReadiness.BUFFERING
            player.playbackState == Player.STATE_READY -> PlaybackReadiness.READY
            player.playbackState == Player.STATE_ENDED -> PlaybackReadiness.ENDED
            else -> PlaybackReadiness.IDLE
        },
        speed = player.playbackParameters.speed,
        videoWidth = player.videoSize.width,
        videoHeight = player.videoSize.height,
        capabilities = PlaybackCapabilities(
            playPause = player.isCommandAvailable(Player.COMMAND_PLAY_PAUSE),
            seek = player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM),
            speed = player.isCommandAvailable(Player.COMMAND_SET_SPEED_AND_PITCH),
            retry = player.isCommandAvailable(Player.COMMAND_PREPARE),
            trackSelection = player.isCommandAvailable(Player.COMMAND_GET_TRACKS) &&
                player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS),
        ),
    )

    override fun execute(command: PlaybackCommand): Boolean {
        val required = when (command) {
            PlaybackCommand.Play, PlaybackCommand.Pause -> Player.COMMAND_PLAY_PAUSE
            is PlaybackCommand.Seek -> Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM
            is PlaybackCommand.Speed -> Player.COMMAND_SET_SPEED_AND_PITCH
            PlaybackCommand.Retry -> Player.COMMAND_PREPARE
        }
        if (!player.isCommandAvailable(required)) return false
        return try {
            when (command) {
                PlaybackCommand.Play -> player.play()
                PlaybackCommand.Pause -> player.pause()
                is PlaybackCommand.Seek -> player.seekTo(command.positionMs)
                is PlaybackCommand.Speed -> player.setPlaybackParameters(PlaybackParameters(command.value, player.playbackParameters.pitch))
                PlaybackCommand.Retry -> player.prepare()
            }
            true
        } catch (_: IllegalStateException) {
            false
        }
    }

    override fun release() = releaseEngine()
}
