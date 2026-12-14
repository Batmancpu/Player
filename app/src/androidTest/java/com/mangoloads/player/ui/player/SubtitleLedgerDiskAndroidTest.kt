package com.mangoloads.player.ui.player

import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleLedgerDiskAndroidTest {
    @Test fun claimsOnlyOnceThenRecoversAndPreservesCancellationAcrossColdOpen() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(app.cacheDir, "caption-ledger-test-${UUID.randomUUID()}")
        assertTrue(dir.mkdir())
        try {
            val key = SubtitleQueueKey(WatchEditionIdentity.fromDigest(ByteArray(32) { 1 }),
                WatchPublicIdentity.fromMatch("tt1234567", false)!!)
            val disk = SubtitleLedgerDisk(dir)
            disk.transact(100) { it.enqueue(key, 100) to Unit }
            val claims = (1..2).map { contender ->
                async {
                    disk.transact(100) { state ->
                        val restored = state.rows.single().restoreFor(key)!!
                        val claimed = state.claim(restored, 100, UUID(0, contender.toLong()))
                        (claimed ?: state) to claimed?.lease
                    }
                }
            }.awaitAll()
            assertEquals(1, claims.count { it != null })
            val reopened = SubtitleLedgerDisk(dir)
            val state = reopened.transact(200) { it to it }
            assertNull(state.lease)
            assertFalse(state.rows.single().delay!!.isDue(30_199))
            assertTrue(state.rows.single().delay!!.isDue(30_200))
            assertNull(state.settle(claims.filterNotNull().single(), null))
            reopened.transact(30_200) { it.cancel(key) to Unit }
            val replay = SubtitleLedgerDisk(dir).transact(30_201) { it.enqueue(key, 30_201) to it }
            assertTrue(replay.rows.single().cancelled)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test fun interruptedFirstWriteNeverAppearsAsCommittedWork() = runBlocking {
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,
            "caption-ledger-test-${UUID.randomUUID()}")
        assertTrue(dir.mkdir())
        try {
            val staged = File(dir, SubtitleLedgerDisk.FILENAME + ".new")
            staged.writeText("unfinished synthetic first write")
            assertEquals(SubtitleDurableLedger(), SubtitleLedgerDisk(dir).transact(100) { it to it })
            assertFalse(staged.exists())
            assertFalse(File(dir, SubtitleLedgerDisk.FILENAME).exists())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test fun malformedPrivateStateFailsClosedWithoutInvokingAChangeOrOverwritingBytes() = runBlocking {
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,
            "caption-ledger-test-${UUID.randomUUID()}")
        assertTrue(dir.mkdir())
        try {
            val file = File(dir, SubtitleLedgerDisk.FILENAME)
            val damaged = "synthetic incomplete caption journal".encodeToByteArray()
            file.writeBytes(damaged)
            var called = false
            val result = runCatching { SubtitleLedgerDisk(dir).transact(100) { called = true; it to Unit } }
            assertTrue(result.exceptionOrNull() is IOException)
            assertFalse(called)
            assertTrue(file.readBytes().contentEquals(damaged))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test fun providerReservationAndServerDelaySurviveProcessReopenAndLeaseRecovery() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(app.cacheDir, "caption-quota-test-${UUID.randomUUID()}")
        assertTrue(dir.mkdir())
        try {
            val key = SubtitleQueueKey(WatchEditionIdentity.fromDigest(ByteArray(32) { 9 }),
                WatchPublicIdentity.fromMatch("tt0000001", false)!!)
            val disk = SubtitleLedgerDisk(dir)
            val claim = disk.transact(100) { value ->
                val queued = value.enqueue(key, 100)
                val next = queued.claim(queued.rows.single().restoreFor(key)!!, 100, UUID(0, 1))!!
                next to next.lease!!
            }
            assertTrue(disk.transact(110) { it.reserveSubDl(claim, SubtitleOperation.DOWNLOAD, 110) }
                is SubDlReservation.Reserved)
            // This response may arrive after the media lease ends, but its account delay stays in force.
            val server = SubtitleQueueDelay(120, 120_000)
            disk.transact(120) { it.recordSubDlCooldown(SubtitleOperation.DOWNLOAD, server) to Unit }
            val reopened = SubtitleLedgerDisk(dir)
            val recovered = reopened.transact(130) { it to it }
            assertNull(recovered.lease)
            assertEquals(listOf(110L), recovered.subDlQuota.downloads)
            assertEquals(server, recovered.rates.single().allowedAfter)
            assertEquals(SubDlReservation.StaleLease,
                reopened.transact(30_130) { it.reserveSubDl(claim, SubtitleOperation.DOWNLOAD, 30_130) })
            val replacement = reopened.transact(30_130) { value ->
                val next = value.claim(value.rows.single().restoreFor(key)!!, 30_130, UUID(0, 2))!!
                next to next.lease!!
            }
            assertEquals(SubDlReservation.Wait(server),
                reopened.transact(30_131) { it.reserveSubDl(replacement, SubtitleOperation.DOWNLOAD, 30_131) })
        } finally {
            dir.deleteRecursively()
        }
    }

}
