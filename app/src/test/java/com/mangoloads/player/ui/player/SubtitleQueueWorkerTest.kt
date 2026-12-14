package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.*
import org.junit.Test

class SubtitleQueueWorkerTest {
    private val key = SubtitleQueueKey(WatchEditionIdentity.fromDigest(ByteArray(32) { 7 }),
        WatchPublicIdentity.fromMatch("tt1234567", false)!!)
    private class OwnedDisk(initial: SubtitleDurableLedger) : SubtitleQueueStateAccess {
        private val lock = Mutex()
        private var current = initial
        override suspend fun <T> transact(nowMs: Long, change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger,T>): T =
            lock.withLock { val (next, result) = change(current); current = next; result }
        suspend fun snapshot() = transact(100) { it to it }
    }

    @Test fun cancelledTransportRetainsExclusiveLaneAndCannotPublishStaleResults() = runBlocking {
        val disk = OwnedDisk(SubtitleDurableLedger().enqueue(key, 100))
        val worker = SubtitleQueueWorker(disk) { 100 }
        val entered = CompletableDeferred<Unit>()
        val closed = CompletableDeferred<Unit>()
        val running = async { worker.run(key, { true }, {
            entered.complete(Unit)
            closed.await()
            SubtitleAcquisitionResult.Ready(emptyList())
        }) { _, _ -> error("Cancelled work must not publish") } }
        entered.await()
        assertNotNull(disk.snapshot().lease)
        worker.cancel(key)
        assertNull(disk.snapshot().lease)
        assertEquals(SubtitleQueueRunResult.BUSY, worker.run(key, { true }, { error("Second request") }) { _, _ -> false })
        closed.complete(Unit)
        assertEquals(SubtitleQueueRunResult.STALE_SCOPE, running.await())
        assertTrue(disk.snapshot().rows.single().cancelled)
    }

    @Test fun completeNegativeResponseAndTransportFailureHaveDistinctDurableDelays() = runBlocking {
        suspend fun check(result: SubtitleAcquisitionResult): Pair<SubtitleQueueRunResult, Long> {
            val disk = OwnedDisk(SubtitleDurableLedger().enqueue(key, 100))
            val run = SubtitleQueueWorker(disk) { 100 }.run(key, { true }, { result }) { _, _ -> error("Not ready") }
            val checkpoint = disk.snapshot()
            assertNull(checkpoint.lease)
            return run to checkpoint.rows.single().delay!!.durationMs
        }
        assertEquals(SubtitleQueueRunResult.NO_MATCH to 86_400_000L, check(SubtitleAcquisitionResult.NoCompatibleResults))
        val transient = check(SubtitleAcquisitionResult.Deferred)
        assertEquals(SubtitleQueueRunResult.DEFERRED, transient.first)
        assertTrue(transient.second in 30_000L..33_810L)
    }

    @Test fun verifiedResultMustUsePublicationGuardBeforeCompletingClaim() = runBlocking {
        val disk = OwnedDisk(SubtitleDurableLedger().enqueue(key, 100))
        val worker = SubtitleQueueWorker(disk) { 100 }
        val caption = SubtitleDownloadValidation.read("owned.srt",
            "1\n00:00:00,000 --> 00:00:01,000\nOwned worker cue\n".byteInputStream())!!.single()
        val got = worker.run(key, { true }, { SubtitleAcquisitionResult.Ready(listOf(caption)) }) { tracks, guard ->
            assertTrue(guard())
            assertEquals(listOf(caption.digest), tracks.map { it.digest })
            true
        }
        assertEquals(SubtitleQueueRunResult.READY, got)
        assertNull(disk.snapshot().lease)
        assertTrue(disk.snapshot().rows.isEmpty())
    }
    @Test fun coroutineCancellationSettlesItsOwnClaimWithoutNegativeCaching() = runBlocking {
        val disk = OwnedDisk(SubtitleDurableLedger().enqueue(key, 100))
        val worker = SubtitleQueueWorker(disk) { 100 }
        val entered = CompletableDeferred<Unit>()
        val notReturning = CompletableDeferred<SubtitleAcquisitionResult>()
        val operation = async {
            worker.run(key, { true }, { entered.complete(Unit); notReturning.await() }) { _, _ -> false }
        }
        entered.await()
        operation.cancelAndJoin()
        val restored = disk.snapshot()
        assertNull(restored.lease)
        assertEquals(30_000L, restored.rows.single().delay!!.durationMs)
        assertEquals(SubtitleQueueRunResult.NOT_READY, worker.run(key, { true }, { error("Backoff") }) { _, _ -> false })
    }

    @Test fun ineligibleScopeDoesNotOpenTheQueueOrCallProvider() = runBlocking {
        val disk = object : SubtitleQueueStateAccess {
            override suspend fun <T> transact(nowMs: Long, change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>): T =
                error("Ineligible work must not touch the durable queue")
        }
        val worker = SubtitleQueueWorker(disk) { 100 }
        assertEquals(SubtitleQueueRunResult.NOT_READY, worker.run(key, { false }, { error("Provider called") }) { _, _ -> false })
    }


    @Test fun aSatisfiedClaimCompletesWithoutPublishingOverTheExistingCaptions() = runBlocking {
        val disk = OwnedDisk(SubtitleDurableLedger().enqueue(key, 100))
        val worker = SubtitleQueueWorker(disk) { 100 }
        val result = worker.run(key, { true }, { SubtitleAcquisitionResult.AlreadySatisfied }) { _, _ ->
            error("A filled cache must not be republished")
        }
        assertEquals(SubtitleQueueRunResult.READY, result)
        assertNull(disk.snapshot().lease)
        assertTrue(disk.snapshot().rows.isEmpty())
    }

}
