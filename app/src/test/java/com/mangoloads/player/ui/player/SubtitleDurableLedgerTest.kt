package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test

class SubtitleDurableLedgerTest {
    private val key = SubtitleQueueKey(WatchEditionIdentity.fromDigest(ByteArray(32) { 1 }),
        WatchPublicIdentity.fromMatch("tt1234567", false)!!)
    private val corrected = key.copy(identity = WatchPublicIdentity.fromMatch("tt1234568", false)!!)
    private val revised = key.copy(edition = WatchEditionIdentity.fromDigest(ByteArray(32) { 2 }))
    private val first = UUID(0, 1)
    private val second = UUID(0, 2)

    @Test fun codecContainsNoPlaintextPublicIdentityAndRejectsAnInvalidSnapshot() {
        val queued = SubtitleDurableLedger().enqueue(key, 100)
        val withRate = queued.copy(rates = listOf(SubtitleProviderRate(SubtitleSource.OPEN_SUBTITLES,
            SubtitleOperation.DOWNLOAD, SubtitleQueueDelay(123, 654))))
        val claimed = withRate.claim(withRate.rows.single().restoreFor(key)!!, 200, first)!!
        val bytes = SubtitleDurableLedgerCodec.encode(claimed)
        assertEquals(claimed, SubtitleDurableLedgerCodec.decode(bytes))
        assertFalse(bytes.decodeToString().contains("tt1234567"))
        assertThrows(IOException::class.java) { SubtitleDurableLedgerCodec.decode(bytes.copyOf(bytes.size - 1)) }
        assertThrows(IOException::class.java) { SubtitleDurableLedgerCodec.decode(bytes + byteArrayOf(0)) }
        assertThrows(IOException::class.java) {
            SubtitleDurableLedgerCodec.decode(bytes.copyOf().apply { this[4] = 127 })
        }
    }

    @Test fun restartRecoversOneLeaseWithoutReleasingExistingProviderCooldowns() {
        val longRate = SubtitleProviderRate(SubtitleSource.SUB_DL, SubtitleOperation.SEARCH, SubtitleQueueDelay(100, 500_000))
        val queued = SubtitleDurableLedger(rates = listOf(longRate)).enqueue(key, 100)
        val work = queued.rows.single().restoreFor(key)!!
        val claim = queued.claim(work, 100, first)!!
        assertNull(claim.claim(work, 200, second))
        val recovered = SubtitleDurableLedgerCodec.decode(SubtitleDurableLedgerCodec.encode(claim)).recoverInterrupted(200)
        assertNull(recovered.lease)
        assertEquals(listOf(longRate), recovered.rates)
        assertFalse(recovered.rates.single().allowedAfter.isDue(30_200))
        val retry = recovered.rows.single().restoreFor(key)!!
        assertNull(recovered.claim(retry, 30_199, second))
        val reClaim = recovered.claim(retry, 30_200, second)!!
        assertNull(reClaim.settle(claim.lease!!, null))
        assertEquals(emptyList<SubtitleLedgerRow>(), reClaim.settle(reClaim.lease!!, null)!!.rows)
    }

    @Test fun correctionReplacementAndCancellationInvalidateTheOldClaim() {
        val queued = SubtitleDurableLedger().enqueue(key, 100)
        val item = queued.rows.single()
        assertNull(item.restoreFor(corrected))
        assertNull(item.restoreFor(revised))
        val claimed = queued.claim(item.restoreFor(key)!!, 100, first)!!
        val changed = claimed.enqueue(corrected, 200)
        assertNull(changed.settle(claimed.lease!!, null))
        assertNull(changed.rows.single().restoreFor(key))
        val cancelled = queued.cancel(key)
        assertNull(cancelled.rows.single().restoreFor(key))
        assertEquals(cancelled, cancelled.enqueue(key, 200))
        assertNotNull(cancelled.enqueue(key, 200, explicitRetry = true).rows.single().restoreFor(key))
    }
}
