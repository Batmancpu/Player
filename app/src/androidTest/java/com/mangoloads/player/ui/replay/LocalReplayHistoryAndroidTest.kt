package com.mangoloads.player.ui.replay

import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import com.mangoloads.player.ui.player.WatchArchiveCheckpoint
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.WatchSessionArchive
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalReplayHistoryAndroidTest {
    @Test(timeout = 25_000)
    fun readsOwnedEncryptedHistoryAfterTheFixtureIsRemovedAndRejectsCorruption() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext
        val owned = File.createTempFile("replay-owned-proof", ".mp4", app.cacheDir)
        val session = UUID.randomUUID()
        val ownedRecord = File(app.noBackupFilesDir, "watch-history-v1/$session.checkpoint")
        // A distinct synthetic week isolates the test from other Android fixture sessions.
        val clock = Instant.parse("2099-10-20T12:00:00Z")
        val whenPlayed = Instant.parse("2099-10-20T10:00:00Z")
        val zone = ZoneId.of("Asia/Kolkata")
        suspend fun replay() = readLocalReplay(app, ReplayPeriod.WEEK, clock, zone, DayOfWeek.MONDAY)
        try {
            instrumentation.context.assets.open("synthetic-video.mp4").use { input ->
                owned.outputStream().use { input.copyTo(it) }
            }
            val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("owned-replay-tree",
                "owned-synthetic-playback", owned.length(), owned.lastModified()))
            val title = checkNotNull(WatchPublicIdentity.fromMatch("tt10101010", false))
            val metadata = RevisionBoundMovieWatchMetadata(WatchPublicMatch(title, WatchMatchEvidence.USER_CONFIRMED),
                null, null, null)
            val baseline = replay()
            val fact = WatchArchiveCheckpoint(playedMs = 18_700L, closed = true, edition = edition,
                movie = metadata, recordedAtEpochMs = whenPlayed.toEpochMilli())
            PortableBackupRuntime.recovery(app).withSettledStores {
                WatchSessionArchive.checkpoint(app, session, fact)
            }
            val cipher = ownedRecord.readBytes()
            val before = replay()
            assertEquals(baseline.playedMs + 18_700L, before.playedMs)
            assertEquals(baseline.playedSessions + 1, before.playedSessions)
            assertEquals(baseline.completedSessions, before.completedSessions)
            assertTrue(before.history.any { it.title == title && it.playedMs == 18_700L })
            assertTrue("Delete only the test-owned cache fixture", owned.delete())
            assertFalse(owned.exists())
            assertEquals(before, replay())
            assertArrayEquals(cipher, ownedRecord.readBytes())

            val damaged = cipher.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
            ownedRecord.writeBytes(damaged)
            val error = runCatching { replay() }.exceptionOrNull()
            assertTrue("Authenticated archive failure must not look like empty Replay",
                error is GeneralSecurityException || error is IOException)
            assertArrayEquals(damaged, ownedRecord.readBytes())
        } finally {
            ownedRecord.delete()
            owned.delete()
        }
        Unit
    }
    @Test(timeout = 25_000)
    fun newMovieAndEpisodeFactsReopenAlongsideLegacyWithoutRelabeling() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val ids = List(4) { UUID.randomUUID() }
        val files = ids.map { File(app.noBackupFilesDir, "watch-history-v1/$it.checkpoint") }
        val movieId = checkNotNull(WatchPublicIdentity.fromMatch("tt10101011", false))
        val conflictingId = checkNotNull(WatchPublicIdentity.fromMatch("tt10101012", false))
        val episodeId = checkNotNull(WatchPublicIdentity.fromMatch("tt10101013", true, 1, 3))
        fun match(identity: WatchPublicIdentity) = WatchPublicMatch(identity, WatchMatchEvidence.USER_CONFIRMED)
        val movie = RevisionBoundMovieWatchMetadata(match(movieId), null, null, null)
        val another = RevisionBoundMovieWatchMetadata(match(conflictingId), null, null, null)
        val stamp = Instant.parse("2099-11-20T10:00:00Z").toEpochMilli()
        fun edition(marker: Int) = WatchEditionIdentity.fromDigest(ByteArray(WatchEditionIdentity.BYTE_COUNT) { marker.toByte() })
        val filmFacts = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(
            title = "Owned Film", releaseYear = 2009, runtimeMs = 6_600_000L, originalLanguage = "fr",
            genres = listOf("Drama"), actors = listOf("Owned Actor"), directors = listOf("Owned Director"),
        ))
        val showFacts = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(
            title = "Owned Show", releaseYear = 2014, runtimeMs = 2_100_000L,
            genres = listOf("Mystery"), actors = listOf("Owned Actor"),
        ))
        try {
            val legacy = WatchArchiveCheckpoint(playedMs = 1_300L, closed = true)
            val archivedFilm = WatchArchiveCheckpoint(20_000L, true, edition(17), movie = movie,
                recordedAtEpochMs = stamp, catalogue = filmFacts)
            val archivedEpisode = WatchArchiveCheckpoint(30_000L, true, edition(18), recordedAtEpochMs = stamp,
                episode = match(episodeId), catalogue = showFacts)
            val firstBound = WatchArchiveCheckpoint(5_000L, false, edition(19), movie = movie, recordedAtEpochMs = stamp)
            PortableBackupRuntime.recovery(app).withSettledStores {
                WatchSessionArchive.checkpoint(app, ids[0], legacy)
                WatchSessionArchive.checkpoint(app, ids[1], archivedFilm)
                WatchSessionArchive.checkpoint(app, ids[2], archivedEpisode)
                WatchSessionArchive.checkpoint(app, ids[3], firstBound)
                val merged = WatchSessionArchive.checkpoint(app, ids[3],
                    firstBound.copy(playedMs = 6_000L, movie = another, catalogue = filmFacts))
                assertEquals(movie, merged.movie)
                assertEquals(null, merged.catalogue)
            }
            assertEquals(0x42525731, ByteBuffer.wrap(files[0].readBytes()).int)
            assertEquals(0x42525737, ByteBuffer.wrap(files[1].readBytes()).int)
            assertEquals(0x42525737, ByteBuffer.wrap(files[2].readBytes()).int)
            assertEquals(legacy, WatchSessionArchive.load(app, ids[0]))
            assertEquals(archivedFilm, WatchSessionArchive.load(app, ids[1]))
            assertEquals(archivedEpisode, WatchSessionArchive.load(app, ids[2]))
            val replay = readLocalReplay(app, ReplayPeriod.MONTH, Instant.parse("2099-11-22T12:00:00Z"),
                ZoneId.of("Asia/Kolkata"), DayOfWeek.MONDAY)
            assertTrue(replay.history.any { it.catalogueTitle == "Owned Film" && it.title == movieId })
            assertTrue(replay.history.any { it.catalogueTitle == "Owned Show" && it.title == episodeId })
            assertEquals(ReplayRank("Owned Actor", 2, 50_000L), replay.catalogue.actors.first())
            assertEquals(ReplayRank("Owned Director", 1, 20_000L), replay.catalogue.directors.first())
            assertEquals(2, replay.catalogue.sessionsWithFacts)
        } finally {
            files.forEach { it.delete() }
        }
        Unit
    }

}
