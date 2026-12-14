package com.mangoloads.player.ui.player

import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AndroidSubtitleQueueRuntimeTest {
    @Test fun deniedNetworkNeverCallsAdapterThenVerifiedWorkCommitsOnlyTwoPrivateTrackChoices() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val nonce = UUID.randomUUID().toString()
        val key = SubtitleQueueKey(WatchEditionIdentity.fromVerifiedDocument("owned-worker-tree", nonce, 100, 200)!!,
            WatchPublicIdentity.fromMatch("tt1234567", false)!!)
        val root = File(app.cacheDir, "caption-runtime-$nonce")
        assertTrue(root.mkdir())
        val generated = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(key).binding}")
        try {
            val file = SubtitleLedgerDisk(root)
            val disk = object : SubtitleQueueStateAccess {
                override suspend fun <T> transact(nowMs: Long, change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>): T =
                    file.transact(nowMs, change)
            }
            val runtime = AndroidSubtitleQueueRuntime(app, disk) { 100 }
            fun candidate(id: Int) = SubtitleCandidate(SubtitleSource.OPEN_SUBTITLES, id.toString(), key.identity,
                "en", SubtitleReleaseAgreement.UNKNOWN, null, null, null)
            assertTrue(runtime.enqueueVerified(key, { true }, { key }))
            assertEquals(SubtitleQueueRunResult.NOT_READY,
                runtime.processVerified(key, { key }, { false }) { error("Offline or unapproved must never call a provider") })
            assertEquals(1, file.transact(100) { it to it }.rows.size)
            var calls = 0
            val elapsed = runtime.processVerified(key, { key }, { true }) { search ->
                assertEquals(key.identity, search.identity)
                assertEquals("en", search.language)
                SubtitleAcquisition.collect(search, null, (1..4).map(::candidate), true, { true },
                    { SubtitleTransferGate.READY }, { next ->
                        calls++
                        val content = if (next.assetId == "1" || next.assetId == "2") "Owned first" else "Owned alternate"
                        SubtitleTransfer.Document("fixture.srt",
                            "1\n00:00:00,020 --> 00:00:01,000\n$content\n".byteInputStream())
                    }) { _, _ -> error("No lookup or quota is involved in this fixture") }
            }
            assertEquals(SubtitleQueueRunResult.READY, elapsed)
            assertEquals(3, calls)
            val tracks = GeneratedCaptionMediaStore.tracks(app, key)
            assertEquals(2, tracks.map { it.contentDigest }.distinct().size)
            assertTrue(file.transact(100) { it to it }.rows.isEmpty())

            assertTrue(runtime.enqueueVerified(key, { true }, { key }))
            var stillCurrent = true
            val stale = runtime.processVerified(key, { key.takeIf { stillCurrent } }, { true }) {
                stillCurrent = false
                SubtitleAcquisitionResult.Ready(emptyList())
            }
            assertEquals(SubtitleQueueRunResult.STALE_SCOPE, stale)
            assertEquals(tracks, GeneratedCaptionMediaStore.tracks(app, key))
            assertNull(file.transact(100) { it to it }.lease)
        } finally {
            root.deleteRecursively()
            generated.deleteRecursively()
        }
    }

    @Test fun finalScopeGuardRefusesNewReadyMarkerAndPreservesPreviousTrack() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val nonce = UUID.randomUUID().toString()
        val key = SubtitleQueueKey(WatchEditionIdentity.fromVerifiedDocument("owned-marker-tree", nonce, 100, 200)!!,
            WatchPublicIdentity.fromMatch("tt1234567", false)!!)
        val generated = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(key).binding}")
        fun owned(text: String) = SubtitleDownloadValidation.read("owned.srt",
            "1\n00:00:00,000 --> 00:00:02,000\n$text\n".byteInputStream())!!.single()
        try {
            val previous = GeneratedCaptionMediaStore.save(app, key, listOf(owned("Previous"))) { true }
            var verification = 0
            val rejected = GeneratedCaptionMediaStore.save(app, key, listOf(owned("Late result"))) {
                ++verification == 1
            }
            assertEquals(2, verification)
            assertTrue(rejected.isEmpty())
            assertEquals(previous, GeneratedCaptionMediaStore.tracks(app, key))
        } finally {
            generated.deleteRecursively()
        }
    }


    @Test fun optInFixtureReservesBeforeTransportAndNeverFetchesAFullExactEdition() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val nonce = UUID.randomUUID().toString()
        val key = SubtitleQueueKey(WatchEditionIdentity.fromVerifiedDocument("owned-subdl-tree", nonce, 100, 200)!!,
            WatchPublicIdentity.fromMatch("tt0000001", false)!!)
        val root = File(app.cacheDir, "owned-subdl-runtime-$nonce")
        assertTrue(root.mkdir())
        val generated = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(key).binding}")
        try {
            val file = SubtitleLedgerDisk(root)
            val disk = object : SubtitleQueueStateAccess {
                override suspend fun <T> transact(nowMs: Long, change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>): T =
                    file.transact(nowMs, change)
            }
            val runtime = AndroidSubtitleQueueRuntime(app, disk) { 100 }
            val keyFixture = checkNotNull(SubDlKey.parse("owned-android-test-token"))
            val response = """{"status":true,"results":[{"imdb_id":"tt0000001","type":"movie"}],"subtitles":[{"n_id":"owned","language":"en"}]}"""
            val fixture = ByteArrayOutputStream().also { bytes ->
                ZipOutputStream(bytes).use {
                    it.putNextEntry(ZipEntry("owned.srt"))
                    it.write("1\n00:00:00,000 --> 00:00:01,000\nOwned SubDL fixture.\n".encodeToByteArray())
                    it.closeEntry()
                }
            }.toByteArray()
            val calls = ArrayList<String>()
            val provider = SubDlProvider { uri ->
                calls += uri.path
                val state = runBlocking { file.transact(100) { it to it } }
                val isSearch = uri.path.endsWith("/search")
                assertEquals(listOf(100L), if (isSearch) state.subDlQuota.searches else state.subDlQuota.downloads)
                SubDlProviderAndroidTest.FakeConnection(uri, 200, if (isSearch) response.encodeToByteArray() else fixture)
            }
            suspend fun run(allowed: Boolean) = runtime.processSubDl(
                key, { key }, { allowed }, keyFixture, provider,
                runtimeMs = null, frameRate = null, hasUsableLocalEnglish = true, knownLocalDigests = emptyList(),
                markCredentialsRejected = { error("Owned stub must not reject its synthetic key") },
            )
            assertTrue(runtime.enqueueVerified(key, { true }, { key }))
            assertEquals(SubtitleQueueRunResult.NOT_READY, run(false))
            assertTrue(calls.isEmpty())
            assertEquals(SubDlRequestQuota(), file.transact(100) { it to it }.subDlQuota)
            assertEquals(SubtitleQueueRunResult.READY, run(true))
            assertEquals(listOf("/api/v2/subtitles/search", "/api/v2/subtitles/owned/download"), calls)
            val first = GeneratedCaptionMediaStore.tracks(app, key)
            assertEquals(1, first.size)
            assertTrue(runtime.enqueueVerified(key, { true }, { key }))
            assertEquals(SubtitleQueueRunResult.READY, run(true))
            assertEquals(first, GeneratedCaptionMediaStore.tracks(app, key))
            assertEquals(2, calls.size)
        } finally {
            root.deleteRecursively()
            generated.deleteRecursively()
        }
    }

}
