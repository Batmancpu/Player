package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SubDlLeaseAcquisitionTest {
    private val identity = WatchPublicIdentity.fromMatch("tt0000001", false)!!
    private val key = SubtitleQueueKey(WatchEditionIdentity.fromDigest(ByteArray(32) { 1 }), identity)
    private val search = EnglishSubtitleSearch.forExactMatch(identity)!!

    private class OwnedDisk(var state: SubtitleDurableLedger) : SubtitleQueueStateAccess {
        var afterCommit: (SubtitleDurableLedger) -> Unit = {}
        override suspend fun <T> transact(nowMs: Long, change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>): T {
            val (next, value) = change(state)
            state = next
            afterCommit(next)
            return value
        }
    }

    private fun readyDisk() = OwnedDisk(SubtitleDurableLedger().enqueue(key, 100))
    private fun candidate(id: String) =
        SubtitleCandidate(SubtitleSource.SUB_DL, id, identity, "en", SubtitleReleaseAgreement.UNKNOWN, null, null, null)
    private fun ownedDocument() = SubtitleTransfer.Document("owned.srt",
        "1\n00:00:00,000 --> 00:00:01,000\nOwned English cue.\n".byteInputStream())

    @Test fun commitsBothReservationsBeforeIoAndPublishesOneMissingSlot() = runBlocking {
        val disk = readyDisk()
        val requests = mutableListOf<String>()
        val outcome = SubtitleQueueWorker(disk) { 100 }.run(key, { true }, { access ->
            acquireSubDlCaptions(search, null, EnglishCaptionDemand.forEdition(true, emptyList()), access, {
                assertEquals(listOf(100L), disk.state.subDlQuota.searches)
                requests += "search"
                SubDlSearchResult.Complete(listOf(candidate("first"), candidate("second")))
            }, {
                assertEquals(listOf(100L), disk.state.subDlQuota.downloads)
                requests += it.assetId
                ownedDocument()
            }, { error("Synthetic credentials were not rejected") })
        }) { captions, stillEligible ->
            assertTrue(stillEligible())
            assertEquals(1, captions.size)
            true
        }
        assertEquals(SubtitleQueueRunResult.READY, outcome)
        assertEquals(listOf("search", "first"), requests)
        assertNull(disk.state.lease)
    }

    @Test fun noNeedDoesNotSearchAndLostConsentAfterCommitNeverConnects() = runBlocking {
        val already = readyDisk()
        val cached = EnglishCaptionDemand.forEdition(true, listOf("f".repeat(64)))
        val ready = SubtitleQueueWorker(already) { 100 }.run(key, { true }, { access ->
            acquireSubDlCaptions(search, null, cached, access, { error("Cache was already sufficient") },
                { error("No download") }, { error("No rejected key") })
        }) { _, _ -> error("No publication") }
        assertEquals(SubtitleQueueRunResult.READY, ready)
        assertEquals(SubDlRequestQuota(), already.state.subDlQuota)

        val disk = readyDisk()
        var allowed = true
        disk.afterCommit = { if (it.subDlQuota.searches.isNotEmpty()) allowed = false }
        val lost = SubtitleQueueWorker(disk) { 100 }.run(key, { allowed }, { access ->
            acquireSubDlCaptions(search, null, EnglishCaptionDemand.Empty, access,
                { error("Consent was revoked between reservation and transport") },
                { error("No download") }, { error("No rejected key") })
        }) { _, _ -> error("No publication") }
        assertEquals(SubtitleQueueRunResult.STALE_SCOPE, lost)
        assertEquals(listOf(100L), disk.state.subDlQuota.searches)
        assertNull(disk.state.lease)
    }

    @Test fun retryAfterAndCredentialRejectionStopTheProviderLaneWithoutPublishing() = runBlocking {
        val limitedDisk = readyDisk()
        val limited = SubtitleQueueWorker(limitedDisk) { 100 }.run(key, { true }, { access ->
            acquireSubDlCaptions(search, null, EnglishCaptionDemand.Empty, access,
                { SubDlSearchResult.Complete(listOf(candidate("first"), candidate("second"))) },
                { assertEquals("first", it.assetId); SubtitleTransfer.Limited("99") },
                { error("No rejection") })
        }) { _, _ -> error("No bytes") }
        assertEquals(SubtitleQueueRunResult.DEFERRED, limited)
        assertEquals(setOf(SubtitleOperation.SEARCH, SubtitleOperation.DOWNLOAD), limitedDisk.state.rates.map { it.operation }.toSet())
        assertTrue(limitedDisk.state.rates.all { it.allowedAfter.durationMs == 99_000L })

        val rejected = readyDisk()
        var marked = 0
        val recovery = SubtitleQueueWorker(rejected) { 100 }.run(key, { true }, { access ->
            acquireSubDlCaptions(search, null, EnglishCaptionDemand.Empty, access, { SubDlSearchResult.CredentialsRejected },
                { error("Rejected credential cannot download") }, { marked++ })
        }) { _, _ -> error("No bytes") }
        assertEquals(SubtitleQueueRunResult.NEEDS_AUTHORIZATION, recovery)
        assertEquals(1, marked)
    }
}
