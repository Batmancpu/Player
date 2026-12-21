package com.mangoloads.player.ui.player

import com.mangoloads.player.diagnostics.QualityTracePoint
import com.mangoloads.player.diagnostics.qualityTrace

/** Identity is in-memory only. Never publish local media identifiers. */
internal data class PlaybackIdentity(val sessionId: Long, val mediaKey: String, val displayTitle: String)

internal enum class PlaybackReadiness { IDLE, BUFFERING, READY, ENDED, ERROR }

internal data class PlaybackCapabilities(
    val playPause: Boolean = false,
    val seek: Boolean = false,
    val speed: Boolean = false,
    val retry: Boolean = false,
    val trackSelection: Boolean = false,
    val customControls: Boolean = true,
)

internal data class PlaybackSnapshot(
    val identity: PlaybackIdentity,
    val positionMs: Long = 0L,
    val durationMs: Long? = null,
    val bufferedPositionMs: Long? = null,
    val playRequested: Boolean = false,
    val playing: Boolean = false,
    val readiness: PlaybackReadiness = PlaybackReadiness.IDLE,
    val speed: Float = 1f,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val capabilities: PlaybackCapabilities = PlaybackCapabilities(),
)

internal sealed interface PlaybackCommand {
    data object Play : PlaybackCommand
    data object Pause : PlaybackCommand
    data class Seek(val positionMs: Long) : PlaybackCommand
    data class Speed(val value: Float) : PlaybackCommand
    data object Retry : PlaybackCommand
}

/** Application-thread backend contract. An accepted command is not a promise
 * of a future playback outcome. Source-specific features use capability-gated
 * extension slots; platform-controlled surfaces prohibit custom controls. */
internal interface PlaybackBackend {
    val identity: PlaybackIdentity
    fun snapshot(): PlaybackSnapshot
    fun execute(command: PlaybackCommand): Boolean
    fun release()
}

/** Shared, session-bound transport; all commands recheck actual capabilities. */
internal class PlaybackController(
    private val backend: PlaybackBackend,
    private val nowMs: () -> Long = { System.nanoTime() / 1_000_000L },
) {
    private val seekIntent = SeekIntentCoordinator()
    private val seekTrace = SeekTrace()
    val lastRelativeTarget: Long? get() = seekIntent.acceptedTarget
    val identity = backend.identity
    private var released = false

    fun snapshot(): PlaybackSnapshot? =
        if (released) null else backend.snapshot().takeIf { it.identity == identity }

    private fun execute(command: PlaybackCommand): Boolean {
        val current = snapshot() ?: return false
        val caps = current.capabilities
        val accepted = when (command) {
            PlaybackCommand.Play, PlaybackCommand.Pause -> command.takeIf { caps.playPause }
            PlaybackCommand.Retry -> command.takeIf { caps.retry }
            is PlaybackCommand.Seek -> if (caps.seek) {
                PlaybackCommand.Seek(command.positionMs.coerceIn(0L, current.durationMs?.coerceAtLeast(0L) ?: Long.MAX_VALUE))
            } else null
            is PlaybackCommand.Speed -> command.takeIf { caps.speed && command.value.isFinite() && command.value > 0f }
        } ?: return false
        return backend.execute(accepted)
    }

    fun play(): Boolean = execute(PlaybackCommand.Play)
    fun pause(): Boolean {
        seekIntent.clear()
        return execute(PlaybackCommand.Pause)
    }
    fun seekTo(positionMs: Long): Boolean {
        seekIntent.clear()
        return execute(PlaybackCommand.Seek(positionMs))
    }
    fun setSpeed(speed: Float): Boolean = execute(PlaybackCommand.Speed(speed))
    fun retry(): Boolean {
        seekIntent.clear()
        return execute(PlaybackCommand.Retry)
    }

    fun toggle(): Boolean {
        val current = snapshot() ?: return false
        if (!current.capabilities.playPause) return false
        return when {
            current.readiness == PlaybackReadiness.ENDED -> seekTo(0L) && play()
            current.playRequested -> pause()
            else -> play()
        }
    }

    fun seekRelative(deltaMs: Long): Boolean {
        val current = snapshot() ?: return false
        val now = nowMs()
        val target = seekIntent.propose(current, deltaMs, now) ?: return false
        val accepted = qualityTrace(QualityTracePoint.SEEK_ACCEPT) { execute(PlaybackCommand.Seek(target)) }
        seekTrace.record(SeekTraceEntry(now, target, accepted))
        if (accepted) seekIntent.accepted(target, now)
        else seekIntent.clear()
        return accepted
    }

    fun canSeekRelative(deltaMs: Long): Boolean =
        snapshot()?.let { seekIntent.propose(it, deltaMs, nowMs()) != null } == true

    fun release() {
        if (released) return
        released = true
        seekIntent.clear()
        backend.release()
    }
}
