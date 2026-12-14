package com.mangoloads.player.ui.library

import android.media.MediaExtractor
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningAudioDecodeAndroidTest {
    @Test(timeout = 30_000)
    fun ownedAacProducesBoundedMarksWithoutStartingPlayback() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val clip = File.createTempFile("owned-opening-fixture-", ".mp4", instrument.targetContext.cacheDir)
        try {
            instrument.context.assets.open("synthetic-video.mp4").use { source ->
                clip.outputStream().use(source::copyTo)
            }
            var diagnostic = "no reason"
            val found = runBlocking { withContext(Dispatchers.IO) {
                withOwnedExtractor(clip) { extractor ->
                    decodeOpeningMarks(extractor, 30_000L, diagnostic = { diagnostic = it }) { true }
                }
            } }
            assertNotNull("Own-fixture AAC must decode to real local spectral marks: $diagnostic", found)
            assertTrue("The owned decoder must expose actual packet and timestamp evidence", diagnostic.startsWith("decoded marks:"))
            android.util.Log.i("OwnedOpeningFixture", diagnostic)
            val marks = checkNotNull(found)
            assertTrue("The grid has at most 60 half-second marks for a 30-second source", marks.size in 26..60)
            assertTrue("The expected tone yields at least 24 usable local marks", marks.count { it != null } >= 24)
            assertNull(withOwnedExtractor(clip) { decodeOpeningMarks(it, 35_000L) { true } })
            assertNull(withOwnedExtractor(clip) { decodeOpeningMarks(it, 30_000L) { false } })
        } finally { clip.delete() }
    }

    @Test(timeout = 150_000)
    fun threeOwnedEpisodesFindAndRestoreOnlyTheirRealOpening() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val context = instrument.targetContext
        val privateTree = "owned-opening-test-" + java.util.UUID.randomUUID()
        val cache = LocalOpeningIntervalStore(context, privateTree)
        val files = mutableListOf<File>()
        val decodeDetails = mutableListOf<String>()
        fun temp() = File.createTempFile("owned-episode-", ".mp4", context.cacheDir).also(files::add)
        try {
            val video = temp()
            instrument.context.assets.open("synthetic-video.mp4").use { source -> video.outputStream().use(source::copyTo) }
            val results = runBlocking { withContext(Dispatchers.IO) {
                (1..3).map { episode ->
                    val clip = temp()
                    OwnedOpeningEpisodeFixture.write(video, clip, episode)
                    var detail = "no extraction reason"
                    val marks = withOwnedExtractor(clip) { extractor ->
                        decodeOpeningMarks(extractor, OwnedOpeningEpisodeFixture.DurationMs, diagnostic = { detail = it }) { true }
                    }
                    decodeDetails.add(detail)
                    val key = LocalEpisodeFingerprintKey("a".repeat(64), 2, episode, episode.toString().repeat(64),
                        OwnedOpeningEpisodeFixture.DurationMs)
                    EpisodeOpeningPrint(key, checkNotNull(marks) { "Owned episode $episode returned no marks: $detail" })
                }
            } }
            val target = results.first()
            val found = checkNotNull(detectRecurringEpisodeIntro(target, results.drop(1))) {
                val firstBin = (OwnedOpeningEpisodeFixture.StartMs / 500).toInt()
                val lastBin = (OwnedOpeningEpisodeFixture.EndMs / 500).toInt()
                val contrast = results.drop(1).joinToString("; ") { peer ->
                    val aligned = (firstBin - 3..lastBin + 3).map { bin ->
                        val a = target.audioMarks.getOrNull(bin)
                        val b = peer.audioMarks.getOrNull(bin)
                        if (a == null || b == null) "-" else java.lang.Long.bitCount(a xor b).toString()
                    }
                    "peer ${peer.key.episode}: dist@bin${firstBin - 3}=$aligned"
                }
                val variants = target.audioMarks.drop(firstBin).take(lastBin - firstBin).distinct().size
                "Shared opening not found: decode=$decodeDetails; variety=$variants; $contrast"
            }
            assertTrue("Opening start drifted: ${found.startMs}",
                found.startMs in OwnedOpeningEpisodeFixture.StartMs - 500L..OwnedOpeningEpisodeFixture.StartMs + 500L)
            assertTrue("Opening end drifted: ${found.endMs}",
                found.endMs in OwnedOpeningEpisodeFixture.EndMs - 500L..OwnedOpeningEpisodeFixture.EndMs + 500L)
            assertNull("No action before the actual window", found.targetFor(target.key, 0))
            assertNull("Same series but replaced source cannot use the result",
                found.targetFor(target.key.copy(editionRevision = "f".repeat(64)), 10_000L))
            runBlocking {
                assertTrue("Qualified timing saves locally", cache.save(found))
                assertEquals(found, LocalOpeningIntervalStore(context, privateTree).load(target.key))
                assertNull(LocalOpeningIntervalStore(context, privateTree)
                    .load(target.key.copy(editionRevision = "f".repeat(64))))
                assertTrue("The selected library's timing cache clears", cache.clear())
                assertNull(cache.load(target.key))
                assertTrue("A cancelled route leaves no late cache entry", !cache.save(found, permitted = { false }))
                assertNull(cache.load(target.key))
            }
        } finally {
            runBlocking { cache.clear() }
            files.asReversed().forEach(File::delete)
        }
    }

    private fun <T> withOwnedExtractor(clip: File, action: (MediaExtractor) -> T): T {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(clip.absolutePath)
            action(extractor)
        } finally { extractor.release() }
    }
}
