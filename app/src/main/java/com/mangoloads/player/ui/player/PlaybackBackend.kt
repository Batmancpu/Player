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
    private var seekInFlight = false
    private var seekStartedAtMs = 0L
    private var pendingSeekMs: Long? = null
    private val seekDeadlineMs = 600L
    val lastRelativeTarget: Long? get() = seekIntent.acceptedTarget
    val hasPendingSeek: Boolean get() = pendingSeekMs != null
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
                val upper = current.durationMs?.coerceAtLeast(0L) ?: Long.MAX_VALUE
                PlaybackCommand.Seek(command.positionMs.coerceIn(0L, upper))
            } else null
            is PlaybackCommand.Speed -> command.takeIf { caps.speed && command.value.isFinite() && command.value > 0f }
        } ?: return false
        return backend.execute(accepted)
    }

    fun resetSeekIntent() {
        seekIntent.clear()
        pendingSeekMs = null
        seekInFlight = false
    }

    fun play(): Boolean = execute(PlaybackCommand.Play)
    fun pause(): Boolean {
        resetSeekIntent()
        return execute(PlaybackCommand.Pause)
    }
    fun seekTo(positionMs: Long): Boolean {
        resetSeekIntent()
        return execute(PlaybackCommand.Seek(positionMs))
    }
    fun setSpeed(speed: Float): Boolean = execute(PlaybackCommand.Speed(speed))
    fun retry(): Boolean {
        resetSeekIntent()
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
        if (seekInFlight && now - seekStartedAtMs < seekDeadlineMs) {
            pendingSeekMs = target
            seekIntent.accepted(target, now)
            seekTrace.record(SeekTraceEntry(now, target, true))
            return true
        }
        val accepted = qualityTrace(QualityTracePoint.SEEK_ACCEPT) { execute(PlaybackCommand.Seek(target)) }
        seekTrace.record(SeekTraceEntry(now, target, accepted))
        if (accepted) {
            seekInFlight = true
            seekStartedAtMs = now
            pendingSeekMs = null
            seekIntent.accepted(target, now)
        } else {
            resetSeekIntent()
        }
        return accepted
    }

    fun markSeekSettled(): Boolean {
        val next = pendingSeekMs ?: run {
            seekInFlight = false
            return false
        }
        val now = nowMs()
        pendingSeekMs = null
        val accepted = qualityTrace(QualityTracePoint.SEEK_ACCEPT) { execute(PlaybackCommand.Seek(next)) }
        seekTrace.record(SeekTraceEntry(now, next, accepted))
        if (accepted) {
            seekInFlight = true
            seekStartedAtMs = now
        } else {
            seekInFlight = false
        }
        return accepted
    }

    fun canSeekRelative(deltaMs: Long): Boolean =
        snapshot()?.let { seekIntent.propose(it, deltaMs, nowMs()) != null } == true

    fun release() {
        if (released) return
        released = true
        resetSeekIntent()
        backend.release()
    }
}
