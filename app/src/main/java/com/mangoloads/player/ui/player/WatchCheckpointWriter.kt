package com.mangoloads.player.ui.player

import android.app.Application
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.data.backup.ReplayHistoryReset
import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.WatchPublicMatch
import java.security.GeneralSecurityException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Only the latest absolute checkpoint matters, never accumulate on top of a retry. */
internal class WatchArchiveCadence(private val verifiedAtPlayedMs: Long) {
    private var admittedMs = 0L
    private var admittedCompletion = false
    private var closed = false

    fun consider(
        observedPlayedMs: Long, force: Boolean, final: Boolean, completed: Boolean = false,
        admit: (Long, Boolean) -> Boolean,
    ): Boolean {
        if (closed || observedPlayedMs <= verifiedAtPlayedMs) return false
        val total = observedPlayedMs - verifiedAtPlayedMs
        val newCompletion = completed && !admittedCompletion
        if (total < admittedMs || (!final && !newCompletion && total == admittedMs)) return false
        if (!force && !final && !newCompletion && total - admittedMs < 25_000L) return false
        if (!admit(total, final)) return false
        admittedMs = total
        admittedCompletion = admittedCompletion || completed
        closed = final
        return true
    }
}

internal class WatchCheckpointTarget(
    val id: UUID, val edition: WatchEditionIdentity, val movie: RevisionBoundMovieWatchMetadata? = null,
    val episode: WatchPublicMatch? = null,
    val catalogue: ReplayCatalogueFacts? = null,
) {
    internal val historyGeneration = ReplayHistoryReset.currentGeneration()
    // Written only by the single queue consumer. Read by producers to avoid futile work.
    @Volatile internal var disabled = false
    internal var consecutiveFailures = 0
    // Accessed only under the pending queue lock. Do not relabel a session after a clock change.
    private var observationCaptured = false
    private var observationEpochMs: Long? = null

    internal fun firstObservation(epochMs: Long?): Long? {
        if (!observationCaptured) {
            observationCaptured = true
            observationEpochMs = epochMs?.takeIf(::isWatchObservationTime)
        }
        return observationEpochMs
    }
}

internal enum class WatchCheckpointWriteStatus { SAVED, BUSY, UNAVAILABLE }

/** Process-owned writer; Activity destruction/rotation cannot cancel an already queued close. */
internal object WatchCheckpointWriter {
    private const val MAX_PENDING_SESSIONS = 32
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val signal = Channel<Unit>(Channel.CONFLATED)
    private val pending = LinkedHashMap<UUID, Pending>()
    private val mutableStatus = MutableStateFlow(WatchCheckpointWriteStatus.SAVED)
    val status = mutableStatus.asStateFlow()

    private data class Pending(
        val app: Application, val target: WatchCheckpointTarget, val checkpoint: WatchArchiveCheckpoint,
    )

    init {
        scope.launch {
            for (wake in signal) {
                while (true) {
                    val item = synchronized(pending) {
                        val id = pending.keys.firstOrNull()
                        if (id == null) null else pending.remove(id)
                    } ?: break
                    if (item.target.disabled) continue
                    try {
                        val committed = PortableBackupRuntime.recovery(item.app).withSettledStores {
                            if (!ReplayHistoryReset.acceptsGeneration(item.target.historyGeneration))
                                return@withSettledStores false
                            WatchSessionArchive.checkpoint(item.app, item.target.id, item.checkpoint)
                            true
                        }
                        if (!committed) {
                            item.target.disabled = true
                            continue
                        }
                        item.target.consecutiveFailures = 0
                        mutableStatus.value = WatchCheckpointWriteStatus.SAVED
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        if (failure is GeneralSecurityException) {
                            item.target.disabled = true
                        } else {
                            item.target.consecutiveFailures = (item.target.consecutiveFailures + 1).coerceAtMost(10)
                        }
                        mutableStatus.value = WatchCheckpointWriteStatus.UNAVAILABLE
                    }
                }
            }
        }
    }

    fun offer(
        app: Application, target: WatchCheckpointTarget, playedMs: Long, closed: Boolean,
        completed: Boolean = false, observedAtEpochMs: Long? = null,
    ): Boolean {
        if (target.disabled || playedMs <= 0L) return false
        val accepted = synchronized(pending) {
            val previous = pending[target.id]?.checkpoint
            if (previous?.closed == true) return@synchronized true
            if (previous == null && pending.size >= MAX_PENDING_SESSIONS) return@synchronized false
            pending[target.id] = Pending(app, target, WatchArchiveCheckpoint(
                maxOf(playedMs, previous?.playedMs ?: 0L), closed, target.edition,
                naturallyCompleted = completed || previous?.naturallyCompleted == true,
                movie = target.movie,
                recordedAtEpochMs = target.firstObservation(observedAtEpochMs),
                episode = target.episode,
                catalogue = target.catalogue,
            ))
            true
        }
        if (accepted) signal.trySend(Unit)
        else mutableStatus.value = WatchCheckpointWriteStatus.BUSY
        return accepted
    }
}
