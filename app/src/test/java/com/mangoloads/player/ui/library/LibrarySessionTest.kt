package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.privacy.LibraryWork
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibrarySessionTest {
    private fun media(id: String) = listOf(DiscoveredLocalMedia(id, "$id.mp4", LocalMediaKind.VIDEO))

    @Test(timeout = 10_000)
    fun aSuccessfulUnchangedRefreshCanRecheckSidecarsWithoutRebuildingTheProjection() = runBlocking {
        val cached = media("cached")
        var failing = false
        var blocked: CompletableDeferred<Unit>? = null
        val session = LibrarySession(this, { cached }, {
            blocked?.await()
            if (failing) throw IOException("synthetic unavailable provider")
            cached.toList()
        }, { _, rows -> rows })
        val snapshot = CatalogueSnapshot("A", LocalCatalogue.build(cached), cached)
        session.select("A")
        assertEquals(0L, snapshot.enrichmentRevision(session.state.first { !it.isLoading }))

        session.onBackground(1L)
        session.onForeground(120_001L, playbackActive = false)
        val complete = session.state.first { it.committedScanRevision == 1L && !it.isRefreshing }
        assertEquals(cached, complete.media)
        assertEquals(1L, snapshot.enrichmentRevision(complete))
        assertEquals(null, snapshot.enrichmentRevision(complete.copy(media = media("new index"))))

        failing = true
        session.onBackground(120_002L)
        session.onForeground(240_002L, playbackActive = false)
        val failed = session.state.first { it.refreshFailed && !it.isRefreshing }
        assertEquals(1L, failed.committedScanRevision)
        assertEquals(null, snapshot.enrichmentRevision(failed))

        blocked = CompletableDeferred()
        try {
            session.startScan()
            val scanning = session.state.first { it.isScanning }
            assertEquals(null, snapshot.enrichmentRevision(scanning))
            session.cancelScan()
            val cancelled = session.state.first { it.wasCancelled && !it.isScanning }
            assertEquals(1L, cancelled.committedScanRevision)
            assertEquals(null, snapshot.enrichmentRevision(cancelled))
        } finally {
            blocked?.complete(Unit)
        }
    }

    @Test(timeout = 10_000)
    fun selectingAFolderIndexesItWithoutASecondUserAction() = runBlocking {
        val cache = CompletableDeferred<List<DiscoveredLocalMedia>>()
        val scanned = media("movie")
        var scans = 0
        val session = LibrarySession(this, { cache.await() }, { scans++; scanned }, { _, rows -> rows })
        session.select("fresh-folder", scanOnLoad = LibraryLoadScan.VISIBLE)
        assertTrue(session.state.value.isLoading)
        assertEquals(LibraryWork.LOADING_INDEX, session.workAtCopy())
        assertEquals(0, scans)
        cache.complete(emptyList())
        val indexed = session.state.first { it.hasCompletedScan && !it.isScanning }
        assertEquals(scanned, indexed.media)
        assertEquals(1, scans)
    }

    @Test(timeout = 10_000)
    fun coldRestoreRefreshesExistingRowsWithoutVisibleScanState() = runBlocking {
        val scanned = CompletableDeferred<List<DiscoveredLocalMedia>>()
        val cached = media("cached")
        var scans = 0
        val session = LibrarySession(this, { cached }, { scans++; scanned.await() }, { _, rows -> rows })
        session.select("A", LibraryLoadScan.AUTOMATIC)
        val active = session.state.first { it.isRefreshing }
        assertEquals(LibraryWork.SILENT_REFRESH, session.workAtCopy())
        assertEquals(cached, active.media)
        assertFalse(active.isLoading)
        assertFalse(active.isScanning)
        session.select("A", LibraryLoadScan.AUTOMATIC)
        scanned.complete(media("fresh"))
        val done = session.state.first { it.hasCompletedScan && !it.isRefreshing }
        assertEquals(LibraryWork.IDLE, session.workAtCopy())
        assertEquals(media("fresh"), done.media)
        assertEquals(1, scans)
    }

    @Test(timeout = 10_000)
    fun failedAutomaticRefreshKeepsCachedRowsWithoutVisibleError() = runBlocking {
        val cached = media("cached")
        var saves = 0
        val session = LibrarySession(this, { cached }, {
            throw IOException("incomplete listing: content://private-provider/my-movie.mkv")
        }, { _, rows -> saves++; rows })
        session.select("A", LibraryLoadScan.AUTOMATIC)
        val done = session.state.first { it.refreshFailed && !it.isRefreshing }
        val report = session.scanDiagnostics.report(534, 35)
        assertTrue(report.contains("BACKGROUND: FAILED"))
        assertFalse(report.contains("content://"))
        assertFalse(report.contains("my-movie"))
        assertEquals(cached, done.media)
        assertFalse(done.hasError)
        assertFalse(done.hasCompletedScan)
        assertEquals(0, saves)
    }

    @Test(timeout = 10_000)
    fun manualScanSupersedesSilentWorkWithoutSavingItsLateResults() = runBlocking {
        val firstStarted = CompletableDeferred<Unit>()
        val releaseFirst = CompletableDeferred<Unit>()
        var attempts = 0
        val saved = mutableListOf<List<DiscoveredLocalMedia>>()
        val session = LibrarySession(this, { media("cached") }, {
            if (++attempts == 1) {
                firstStarted.complete(Unit)
                withContext(NonCancellable) { releaseFirst.await() }
                media("obsolete")
            } else media("manual")
        }, { _, rows -> saved.add(rows); rows })
        session.select("A", LibraryLoadScan.AUTOMATIC)
        firstStarted.await()
        session.startScan()
        assertTrue(session.state.value.isScanning)
        assertFalse(session.state.value.isRefreshing)
        releaseFirst.complete(Unit)
        val done = session.state.first { it.hasCompletedScan && !it.isScanning }
        assertEquals(media("manual"), done.media)
        assertEquals(listOf(media("manual")), saved)
    }

    @Test(timeout = 10_000)
    fun automaticScanWithNoCachedRowsShowsExplicitProgress() = runBlocking {
        val scanned = CompletableDeferred<List<DiscoveredLocalMedia>>()
        val session = LibrarySession(this, { emptyList() }, { scanned.await() }, { _, rows -> rows })
        session.select("A", LibraryLoadScan.AUTOMATIC)
        val active = session.state.first { it.isScanning }
        assertFalse(active.isRefreshing)
        scanned.complete(emptyList())
        assertTrue(session.state.first { !it.isScanning }.hasCompletedScan)
    }

    @Test(timeout = 10_000)
    fun foregroundRefreshCoalescesLifecycleBouncesAndKeepsTheSameSnapshot() = runBlocking {
        val cached = media("cached")
        val fresh = CompletableDeferred<List<DiscoveredLocalMedia>>()
        var loads = 0
        var scans = 0
        val session = LibrarySession(this, { loads++; cached }, { scans++; fresh.await() }, { _, rows -> rows })
        session.select("A")
        session.state.first { !it.isLoading }
        session.onForeground(1_000L, playbackActive = false)
        session.onBackground(2_000L)
        session.onForeground(5_000L, playbackActive = false)
        assertFalse(session.state.value.isRefreshing)
        session.onBackground(10_000L)
        session.onForeground(70_000L, playbackActive = true)
        assertFalse(session.state.value.isRefreshing)
        session.onForeground(71_000L, playbackActive = false)
        assertFalse(session.state.value.isRefreshing)

        session.onBackground(80_000L)
        session.onForeground(140_000L, playbackActive = false)
        val running = session.state.first { it.isRefreshing }
        assertEquals("A", running.tree)
        assertEquals(cached, running.media)
        assertFalse(running.isScanning)
        session.onBackground(141_000L)
        session.onForeground(201_000L, playbackActive = false)
        fresh.complete(media("new"))
        assertEquals(media("new"), session.state.first { !it.isRefreshing }.media)
        assertEquals(1, loads)
        assertEquals(1, scans)
    }

    @Test(timeout = 10_000)
    fun finishesCacheRestorationBeforeAcceptingScan() = runBlocking {
        val cache = CompletableDeferred<List<DiscoveredLocalMedia>>()
        val scanned = media("new")
        var scans = 0
        val saved = mutableListOf<List<DiscoveredLocalMedia>>()
        val session = LibrarySession(this, { cache.await() }, { scans++; scanned }, { _, rows -> saved.add(rows); rows })
        session.select("A")
        session.startScan()
        assertEquals(0, scans)
        cache.complete(media("cached"))
        session.state.first { !it.isLoading }
        session.startScan()
        val done = session.state.first { !it.isScanning }
        assertEquals(scanned, done.media)
        assertEquals(listOf(scanned), saved)
    }

    @Test(timeout = 10_000)
    fun scanPublishesOnlyCommittedProjectionInItsStableOrder() = runBlocking {
        val visible = media("a") + media("b")
        val raw = media("b") + media("hidden") + media("a")
        val session = LibrarySession(this, { emptyList() }, { raw }, { _, discovered ->
            assertEquals(raw, discovered)
            visible
        })
        session.select("A")
        session.state.first { !it.isLoading }
        session.startScan()
        assertEquals(visible, session.state.first { it.hasCompletedScan && !it.isScanning }.media)
        val report = session.scanDiagnostics.report(534, 35)
        assertTrue(report.contains("COMPLETED"))
        assertTrue(report.contains("visible entries: 2"))
        assertFalse(report.contains("hidden.mp4"))
    }

    @Test(timeout = 10_000)
    fun scanFailurePreservesPreviouslyLoadedLibrary() = runBlocking {
        val cached = media("cached")
        var saves = 0
        val session = LibrarySession(this, { cached }, { throw IOException("synthetic failure") }, { _, rows -> saves++; rows })
        session.select("A")
        session.state.first { !it.isLoading }
        session.startScan()
        val done = session.state.first { !it.isScanning }
        assertTrue(done.hasError)
        assertEquals(cached, done.media)
        assertEquals(0, saves)
    }

    @Test(timeout = 10_000)
    fun cancelledOldScanCannotSaveOrClearNewScanStatus() = runBlocking {
        val oldStarted = CompletableDeferred<Unit>()
        val oldRelease = CompletableDeferred<Unit>()
        val newStarted = CompletableDeferred<Unit>()
        val newRelease = CompletableDeferred<Unit>()
        val saved = mutableListOf<List<DiscoveredLocalMedia>>()
        var scans = 0
        val session = LibrarySession(this, { media("cached") }, {
            if (++scans == 1) {
                oldStarted.complete(Unit)
                withContext(NonCancellable) { oldRelease.await() }
                media("obsolete")
            } else {
                newStarted.complete(Unit)
                newRelease.await()
                media("new")
            }
        }, { _, rows -> saved.add(rows); rows })
        session.select("A")
        session.state.first { !it.isLoading }
        session.startScan()
        oldStarted.await()
        session.cancelScan()
        assertTrue(session.state.value.wasCancelled)
        assertEquals(media("cached"), session.state.value.media)
        session.startScan()
        oldRelease.complete(Unit)
        newStarted.await()
        assertTrue(session.state.value.isScanning)
        assertTrue(saved.isEmpty())
        newRelease.complete(Unit)
        session.state.first { !it.isScanning }
        assertEquals(listOf(media("new")), saved)
        assertEquals(media("new"), session.state.value.media)
        assertFalse(session.state.value.wasCancelled)
    }

    @Test(timeout = 10_000)
    fun emptyCacheDoesNotClaimCompletedScanButSuccessfulEmptyScanDoes() = runBlocking {
        val session = LibrarySession(this, { emptyList() }, { emptyList() }, { _, rows -> rows })
        session.select("A")
        session.state.first { !it.isLoading }
        assertFalse(session.state.value.hasCompletedScan)
        session.startScan()
        session.state.first { !it.isScanning }
        assertTrue(session.state.value.hasCompletedScan)
    }

    @Test(timeout = 10_000)
    fun rapidAToBToARejectsOldResultsEvenThoughTreeIdentityMatchesAgain() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val loads = mutableListOf<String>()
        val session = LibrarySession(this, { tree ->
            loads.add(tree)
            if (loads.size == 1) {
                started.complete(Unit)
                withContext(NonCancellable) { release.await() }
                media("old-A")
            } else media("fresh-A")
        }, { error("no scan expected") }, { _, _ -> error("no save expected") })
        session.select("A")
        started.await()
        session.select("B")
        session.select("A")
        assertTrue(session.state.value.media.isEmpty())
        release.complete(Unit)
        val done = session.state.first { !it.isLoading }
        assertEquals("A", done.tree)
        assertEquals(media("fresh-A"), done.media)
        assertFalse(done.hasError)
    }

    @Test(timeout = 10_000)
    fun switchingFolderWaitsForOldSaveToUnwindAndNeverPublishesItsRows() = runBlocking {
        val saving = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val order = mutableListOf<String>()
        val session = LibrarySession(this, { tree ->
            order.add("load-$tree")
            media(tree)
        }, { media("scanned-A") }, { _, rows ->
            order.add("save-start")
            saving.complete(Unit)
            withContext(NonCancellable) { release.await() }
            order.add("save-end")
            rows
        })
        session.select("A")
        session.state.first { !it.isLoading }
        session.startScan()
        saving.await()
        session.select("B")
        assertEquals("B", session.state.value.tree)
        assertTrue(session.state.value.media.isEmpty())
        assertFalse("load-B" in order)
        release.complete(Unit)
        val done = session.state.first { !it.isLoading }
        assertEquals(listOf("load-A", "save-start", "save-end", "load-B"), order)
        assertEquals(media("B"), done.media)
    }

    @Test(timeout = 10_000)
    fun reattachingSameFolderKeepsRunningScanAndOwnerCancellationPreventsSave() = runBlocking {
        val owner = SupervisorJob()
        val scope = CoroutineScope(coroutineContext + owner)
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var loads = 0
        var saves = 0
        val session = LibrarySession(scope, { loads++; media("cached") }, {
            started.complete(Unit)
            try {
                CompletableDeferred<Unit>().await()
                media("unreachable")
            } finally { finished.complete(Unit) }
        }, { _, rows -> saves++; rows })
        try {
            session.select("A")
            session.state.first { !it.isLoading }
            session.startScan()
            started.await()
            session.select("A")
            assertEquals(1, loads)
            assertTrue(session.state.value.isScanning)
            scope.cancel()
            finished.await()
            owner.join()
            assertEquals(0, saves)
        } finally { scope.cancel() }
    }

    @Test(timeout = 10_000)
    fun indexMutationSerializesWithScansAndPublishesOnlyCommittedRows() = runBlocking {
        val mutationStarted = CompletableDeferred<Unit>()
        val finishMutation = CompletableDeferred<Unit>()
        var scans = 0
        val visible = media("movie")
        val session = LibrarySession(this, { visible }, { scans++; media("scanned") }, { _, rows -> rows })
        session.select("A")
        session.state.first { !it.isLoading }

        session.mutate {
            mutationStarted.complete(Unit)
            finishMutation.await()
            emptyList()
        }
        mutationStarted.await()
        assertTrue(session.state.value.isMutating)
        session.startScan()
        assertEquals("A mutation must keep the operation serializer", 0, scans)
        assertEquals(visible, session.state.value.media)

        finishMutation.complete(Unit)
        val done = session.state.first { !it.isMutating }
        assertTrue(done.media.isEmpty())
        assertFalse(done.mutationFailed)
        assertEquals(0, scans)
    }

    @Test(timeout = 10_000)
    fun failedIndexMutationKeepsCatalogueAndReportsMutationFailure() = runBlocking {
        val cached = media("still-visible")
        val session = LibrarySession(this, { cached }, { error("not used") }, { _, rows -> rows })
        session.select("A")
        session.state.first { !it.isLoading }

        session.mutate { throw IOException("synthetic database failure") }
        val done = session.state.first { !it.isMutating }
        assertEquals(cached, done.media)
        assertTrue(done.mutationFailed)
        assertFalse(done.hasError)
    }
    @Test(timeout = 10_000)
    fun onlyCommittedScanObservationReceivesFullRowsEvenWhenTheVisibleIndexHidesOne() = runBlocking {
        val cached = media("cached")
        val full = media("visible") + media("hidden")
        val observations = mutableListOf<List<DiscoveredLocalMedia>>()
        var writeFails = false
        lateinit var session: LibrarySession
        session = LibrarySession(
            this, load = { cached }, scan = { full },
            save = { _, rows ->
                if (writeFails) throw IOException("synthetic index write refused")
                rows.take(1)
            },
            onCompletedScan = { tree, rows, stillCurrent ->
                assertEquals("A", tree)
                assertTrue(stillCurrent())
                assertEquals(1L, session.state.value.committedScanRevision)
                assertEquals(full.take(1), session.state.value.media)
                observations += rows
            },
        )
        session.select("A")
        session.state.first { !it.isLoading }
        assertTrue(observations.isEmpty())
        session.startScan()
        session.state.first { it.committedScanRevision == 1L && !it.isScanning }
        // The separate observer follows state publication and remains behind the scan serializer.
        while (observations.isEmpty()) kotlinx.coroutines.yield()
        assertEquals(listOf(full), observations)

        writeFails = true
        session.startScan()
        session.state.first { it.hasError && !it.isScanning }
        assertEquals(listOf(full), observations)
    }

    @Test(timeout = 10_000)
    fun supersededArchiveObserverCannotTreatOldTreeAsCurrent() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val continueOld = CompletableDeferred<Unit>()
        val admitted = CompletableDeferred<Boolean>()
        val session = LibrarySession(
            this, load = { media("cached-$it") }, scan = { media("scan-$it") },
            save = { _, rows -> rows },
            onCompletedScan = { _, _, stillCurrent ->
                withContext(NonCancellable) {
                    started.complete(Unit)
                    continueOld.await()
                    admitted.complete(stillCurrent())
                }
            },
        )
        session.select("A")
        session.state.first { !it.isLoading }
        session.startScan()
        started.await()
        session.select("B")
        continueOld.complete(Unit)
        assertFalse(admitted.await())
        val current = session.state.first { it.tree == "B" && !it.isLoading }
        assertEquals(media("cached-B"), current.media)
    }

}
