package com.mangoloads.player.ui.replay

import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import com.mangoloads.player.ui.player.WatchArchiveCheckpoint
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.WatchSessionArchive
import java.io.File
import java.io.IOException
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
}
