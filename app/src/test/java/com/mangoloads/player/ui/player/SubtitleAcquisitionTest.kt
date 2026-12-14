package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SubtitleAcquisitionTest {
    private val identity = WatchPublicIdentity.fromMatch("tt1234567", false)!!
    private val search = EnglishSubtitleSearch.forExactMatch(identity)!!
    private val primary = SubtitleSource.OPEN_SUBTITLES
    private val alternate = SubtitleSource.SUB_DL

    private fun asset(id: String, source: SubtitleSource = primary) = SubtitleCandidate(
        source, id, identity, "en", SubtitleReleaseAgreement.UNKNOWN, null, null, null,
    )
    private fun payload(text: String, onClose: () -> Unit = {}): SubtitleTransfer.Document =
        SubtitleTransfer.Document("synthetic.srt", object : ByteArrayInputStream(
            "1\n00:00:00,000 --> 00:00:00,900\n$text\n".encodeToByteArray(),
        ) {
            override fun close() { onClose(); super.close() }
        })

    @Test fun deduplicatesCanonicalBytesAndClosesEveryAcceptedAndDuplicateStream() = runBlocking {
        var closeCount = 0
        val got = SubtitleAcquisition.collect(search, null, listOf(asset("1"), asset("2"), asset("3"), asset("4")),
            true, { true }, { SubtitleTransferGate.READY }, { request ->
                payload(if (request.assetId in listOf("1", "2")) "First" else "Alternate") { closeCount++ }
            }) { _, _ -> error("Unexpected rate change") }
        assertTrue(got is SubtitleAcquisitionResult.Ready)
        assertEquals(2, (got as SubtitleAcquisitionResult.Ready).tracks.map { it.digest }.distinct().size)
        assertEquals(3, closeCount)
    }

    @Test fun persistsCooldownBeforeASeparatelyAuthorizedAlternateAndNeverRetriesTheLimitedProvider() = runBlocking {
        val requests = mutableListOf<String>()
        val got = SubtitleAcquisition.collect(search, null, listOf(asset("1"), asset("2"), asset("3", alternate)),
            true, { true }, { SubtitleTransferGate.READY }, { request ->
                requests += request.assetId
                if (request.source == primary) SubtitleTransfer.Limited("120") else payload("Alternate")
            }) { source, _ -> assertEquals(primary, source); requests += "persist" }
        assertTrue(got is SubtitleAcquisitionResult.Ready)
        assertEquals(listOf("1", "persist", "3"), requests)
    }

    @Test fun staleScopeDiscardsReadyBytesAndNoAuthorizationDoesNotRunATransfer() = runBlocking {
        var current = true
        var closed = false
        val stale = SubtitleAcquisition.collect(search, null, listOf(asset("1")), true, { current },
            { SubtitleTransferGate.READY }, { current = false; payload("Discard") { closed = true } }) { _, _ -> }
        assertEquals(SubtitleAcquisitionResult.StaleScope, stale)
        assertTrue(closed)
        val missing = SubtitleAcquisition.collect(search, null, listOf(asset("1")), true, { true },
            { SubtitleTransferGate.AUTHORIZATION_REQUIRED }, { error("No credentials must mean no request") }) { _, _ -> }
        assertEquals(SubtitleAcquisitionResult.AuthorizationNeeded, missing)
    }

    @Test fun unfinishedSearchAndAttemptCapCannotBecomePermanentNegativeResults() = runBlocking {
        suspend fun collect(complete: Boolean, assets: List<SubtitleCandidate>): Pair<SubtitleAcquisitionResult, Int> {
            var requests = 0
            val result = SubtitleAcquisition.collect(search, null, assets, complete, { true }, { SubtitleTransferGate.READY },
                { requests++; SubtitleTransfer.Missing }) { _, _ -> }
            return result to requests
        }
        assertEquals(SubtitleAcquisitionResult.Deferred to 0, collect(false, emptyList()))
        assertEquals(SubtitleAcquisitionResult.NoCompatibleResults to 1, collect(true, listOf(asset("1"))))
        assertEquals(SubtitleAcquisitionResult.Deferred to 6, collect(true, (1..8).map { asset(it.toString()) }))
    }

    @Test fun transportExceptionIsDeferredRatherThanNegative() = runBlocking {
        val got = SubtitleAcquisition.collect(search, null, listOf(asset("1")), true, { true },
            { SubtitleTransferGate.READY }, { throw IOException("owned disconnected fixture") }) { _, _ -> }
        assertEquals(SubtitleAcquisitionResult.Deferred, got)
    }

    @Test fun interruptedBodyIsDeferredButMalformedCompleteBytesAreNotRetried() = runBlocking {
        val opened = mutableListOf<String>()
        var closed = false
        val interrupted = SubtitleAcquisition.collect(
            search, null, listOf(asset("1"), asset("2")), true, { true }, { SubtitleTransferGate.READY },
            { candidate ->
                opened += candidate.assetId
                SubtitleTransfer.Document("incomplete.srt", object : InputStream() {
                    override fun read(): Int = throw IOException("owned interrupted body")
                    override fun close() { closed = true }
                })
            },
        ) { _, _ -> error("Unexpected rate change") }
        assertEquals(SubtitleAcquisitionResult.Deferred, interrupted)
        assertEquals(listOf("1"), opened)
        assertTrue(closed)

        val malformed = SubtitleAcquisition.collect(
            search, null, listOf(asset("1")), true, { true }, { SubtitleTransferGate.READY },
            { SubtitleTransfer.Document("malformed.srt", "no caption".byteInputStream()) },
        ) { _, _ -> error("Unexpected rate change") }
        assertEquals(SubtitleAcquisitionResult.NoCompatibleResults, malformed)
    }


    @Test fun fillsOnlyRemainingEnglishSlotsWithoutReplacingKnownBytes() = runBlocking {
        fun digest(text: String): String = payload(text).stream.use {
            SubtitleDownloadValidation.readTransfer("synthetic.srt", it)!!.single().digest
        }
        val local = digest("Known local")
        val cached = digest("Known download")
        assertEquals(2, EnglishCaptionDemand.forEdition(false, emptyList()).newSlots)
        assertEquals(1, EnglishCaptionDemand.forEdition(true, emptyList()).newSlots)
        assertEquals(0, EnglishCaptionDemand.forEdition(true, listOf(cached)).newSlots)
        assertEquals(1, EnglishCaptionDemand.forEdition(true, listOf(local), listOf(local)).newSlots)
        val demand = EnglishCaptionDemand.forEdition(false, listOf(cached), listOf(local))
        val requests = mutableListOf<String>()
        val got = SubtitleAcquisition.collect(search, null, listOf(asset("1"), asset("2"), asset("3"), asset("4")),
            true, { true }, { SubtitleTransferGate.READY }, { request ->
                requests += request.assetId
                payload(when (request.assetId) { "1" -> "Known download"; "2" -> "Known local"; else -> "Better alternative" })
            }, demand) { _, _ -> error("Unexpected rate change") }
        assertEquals(listOf(digest("Better alternative")), (got as SubtitleAcquisitionResult.Ready).tracks.map { it.digest })
        assertEquals(listOf("1", "2", "3"), requests)
    }

    @Test fun sufficientCachedEnglishNeverChecksProviderAndRetainsExactScopeGate() = runBlocking {
        val demand = EnglishCaptionDemand.forEdition(true, listOf("b".repeat(64)))
        suspend fun collect(current: Boolean) = SubtitleAcquisition.collect(search, null, listOf(asset("1")), true,
            { current }, { error("Satisfied work must not enter a provider gate") },
            { error("Satisfied work must not use the network") }, demand) { _, _ -> error("Unexpected rate change") }
        assertEquals(SubtitleAcquisitionResult.AlreadySatisfied, collect(true))
        assertEquals(SubtitleAcquisitionResult.StaleScope, collect(false))
    }

}
