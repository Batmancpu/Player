package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.privacy.LibraryWork
import com.mangoloads.player.ui.privacy.ScanDiagnostics
import com.mangoloads.player.ui.privacy.ScanMode
import com.mangoloads.player.ui.privacy.ScanObservation
import com.mangoloads.player.ui.privacy.ScanOutcome
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class LibrarySessionState(
    val tree: String? = null,
    val media: List<DiscoveredLocalMedia> = emptyList(),
    val isLoading: Boolean = false,
    val isScanning: Boolean = false,
    val isMutating: Boolean = false,
    val hasError: Boolean = false,
    val mutationFailed: Boolean = false,
    val hasCompletedScan: Boolean = false,
    val wasCancelled: Boolean = false,
    val isRefreshing: Boolean = false,
    val refreshFailed: Boolean = false,
    val committedScanRevision: Long = 0L,
    val committedManualRefreshRevision: Long = 0L,
)

internal enum class LibraryLoadScan { NONE, VISIBLE, AUTOMATIC }

/**
 * Main-thread session commands; injected operations never publish UI state directly.
 * A mutex waits for cancelled work to unwind before starting another operation.
 * Generation checks also reject late results/finalizers from obsolete operations.
 */
internal class LibrarySession(
    private val scope: CoroutineScope,
    private val load: suspend (String) -> List<DiscoveredLocalMedia>,
    private val scan: suspend (String) -> List<DiscoveredLocalMedia>,
    private val save: suspend (String, List<DiscoveredLocalMedia>) -> List<DiscoveredLocalMedia>,
    initialState: LibrarySessionState = LibrarySessionState(),
    private val onCompletedScan: (suspend (String, List<DiscoveredLocalMedia>, () -> Boolean) -> Unit)? = null,
) {
    private val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<LibrarySessionState> = mutableState.asStateFlow()
    val scanDiagnostics = ScanDiagnostics()

    /** Report the serialized active operation, not a guessed queue or any document identity. */
    fun workAtCopy(): LibraryWork = with(state.value) {
        when {
            isLoading -> LibraryWork.LOADING_INDEX
            isScanning -> LibraryWork.FOREGROUND_SCAN
            isRefreshing -> LibraryWork.SILENT_REFRESH
            isMutating -> LibraryWork.UPDATING_INDEX
            else -> LibraryWork.IDLE
        }
    }
    private val operationMutex = Mutex()
    private var operation: Job? = null
    @Volatile private var generation = 0L
    private var backgroundSinceMs: Long? = null

    fun select(tree: String?, scanOnLoad: LibraryLoadScan = LibraryLoadScan.NONE) {
        if (tree == state.value.tree) return
        if (tree == null) {
            generation++
            operation?.cancel()
            mutableState.value = LibrarySessionState()
            return
        }
        launchOperation(
            LibrarySessionState(tree = tree, isLoading = true),
            onSuccess = {
                when (scanOnLoad) {
                    LibraryLoadScan.NONE -> Unit
                    LibraryLoadScan.VISIBLE -> runScan(silent = false)
                    LibraryLoadScan.AUTOMATIC -> runScan(silent = state.value.media.isNotEmpty())
                }
            },
        ) { load(tree) }
    }

    fun onBackground(nowElapsedMs: Long) {
        if (backgroundSinceMs == null) backgroundSinceMs = nowElapsedMs
    }

    fun onForeground(nowElapsedMs: Long, playbackActive: Boolean) {
        val since = backgroundSinceMs ?: return // First launch has its own scan.
        backgroundSinceMs = null
        if (playbackActive || nowElapsedMs - since < MIN_BACKGROUND_REFRESH_MS) return
        // No folder reset: preserve play state, scroll, cached titles and grants.
        // Busy work already owns the generation, so never queue a second scan.
        runScan(silent = true)
    }

    fun startScan() = runScan(silent = false, manualRefresh = true)

    private fun runScan(silent: Boolean, manualRefresh: Boolean = false) {
        val current = state.value
        val tree = current.tree ?: return
        // Finish cache restoration first so cancellation/failure retains that snapshot.
        if (current.isLoading || current.isScanning || current.isMutating) return
        if (silent && current.isRefreshing) return
        // An explicit scan supersedes an automatic one. Both share the same lock
        // and generation, so a superseded enumeration cannot publish late rows.
        var completedRows: List<DiscoveredLocalMedia>? = null
        val observe = onCompletedScan
        launchOperation(current.copy(
            isScanning = !silent, isRefreshing = silent, hasError = false,
            mutationFailed = false, wasCancelled = false, refreshFailed = false,
        ), scanMode = if (silent) ScanMode.BACKGROUND else ScanMode.MANUAL_OR_INITIAL,
            manualRefresh = manualRefresh,
            afterPublication = if (observe == null) null else { stillCurrent ->
                completedRows?.let { observe(tree, it, stillCurrent) }
            },
        ) {
            val results = scan(tree)
            currentCoroutineContext().ensureActive()
            val visible = save(tree, results)
            // Retain the actual complete enumeration; the visible Room projection excludes hidden files.
            if (observe != null) completedRows = results
            visible
        }
    }

    fun cancelScan() {
        if (!state.value.isScanning) return
        generation++
        operation?.cancel()
        mutableState.value = state.value.copy(isScanning = false, wasCancelled = true)
    }

    /** Run a short Player-owned index mutation through the same serializer as scans. */
    fun mutate(action: suspend (String) -> List<DiscoveredLocalMedia>) {
        val current = state.value
        val tree = current.tree ?: return
        if (current.isLoading || current.isScanning || current.isMutating) return
        launchOperation(current.copy(isMutating = true, isRefreshing = false, hasError = false, mutationFailed = false)) {
            action(tree)
        }
    }

    private fun launchOperation(
        initial: LibrarySessionState,
        onSuccess: (() -> Unit)? = null,
        scanMode: ScanMode? = null,
        manualRefresh: Boolean = false,
        afterPublication: (suspend (() -> Boolean) -> Unit)? = null,
        action: suspend () -> List<DiscoveredLocalMedia>,
    ) {
        val ticket = ++generation
        operation?.cancel()
        mutableState.value = initial
        val job = scope.launch(start = CoroutineStart.LAZY) {
            var succeeded = false
            var startedAt: TimeMark? = null
            var outcome = ScanOutcome.CANCELLED
            var visibleEntries: Int? = null
            try {
                operationMutex.withLock {
                    currentCoroutineContext().ensureActive()
                    if (scanMode != null) startedAt = TimeSource.Monotonic.markNow()
                    val results = action()
                    currentCoroutineContext().ensureActive()
                    if (scanMode != null) {
                        outcome = ScanOutcome.COMPLETED
                        visibleEntries = results.size
                    }
                    if (ticket == generation) {
                        mutableState.value = state.value.copy(
                            media = results,
                            hasCompletedScan = initial.isScanning || initial.isRefreshing || state.value.hasCompletedScan,
                            committedScanRevision = state.value.committedScanRevision + if (scanMode != null) 1L else 0L,
                            committedManualRefreshRevision = state.value.committedManualRefreshRevision + if (manualRefresh) 1L else 0L,
                            isScanning = state.value.isScanning && afterPublication == null,
                            isRefreshing = state.value.isRefreshing && afterPublication == null,
                        )
                        succeeded = true
                        // The committed index stays valid even if the separate private archive fails.
                        // Keep the archive behind the same ordered scope/generation fence.
                        if (afterPublication != null) {
                            try {
                                afterPublication { ticket == generation }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                // No raw paths or provider exceptions are reported.
                            }
                        }
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                outcome = ScanOutcome.FAILED
                if (ticket == generation) {
                    mutableState.value = state.value.copy(
                        hasError = !initial.isMutating && !initial.isRefreshing,
                        refreshFailed = initial.isRefreshing || state.value.refreshFailed,
                        mutationFailed = initial.isMutating,
                    )
                }
            } finally {
                val start = startedAt
                if (scanMode != null && start != null) {
                    scanDiagnostics.record(ScanObservation(scanMode, outcome, start.elapsedNow().inWholeMilliseconds, visibleEntries))
                }
                if (ticket == generation) {
                    mutableState.value = state.value.copy(isLoading = false, isScanning = false, isMutating = false, isRefreshing = false)
                }
            }
            if (succeeded && ticket == generation) onSuccess?.invoke()
        }
        // Save the handle before running any work on an immediate dispatcher.
        operation = job
        job.start()
    }

    private companion object {
        const val MIN_BACKGROUND_REFRESH_MS = 60_000L
    }
}
