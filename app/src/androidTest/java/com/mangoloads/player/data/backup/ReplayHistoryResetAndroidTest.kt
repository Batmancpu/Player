package com.mangoloads.player.data.backup

import android.content.Context
import android.content.ContextWrapper
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import com.mangoloads.player.ui.player.WatchArchiveCheckpoint
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.WatchSessionArchive
import java.io.File
import java.io.IOException
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplayHistoryResetAndroidTest {
    @Test(timeout = 25_000)
    fun confirmedResetRecoversBetweenStoresWithoutRemovingMediaAndRejectsPriorWriters() = runBlocking {
        val application = InstrumentationRegistry.getInstrumentation().targetContext
        // Keep both fixtures under their own namespace. The test never clears an app's existing data.
        val owned = File(application.cacheDir, "owned-replay-reset-${UUID.randomUUID()}")
        check(owned.mkdir())
        val scope = object : ContextWrapper(application) {
            override fun getApplicationContext(): Context = this
            override fun getNoBackupFilesDir(): File = owned
        }
        val untouched = File(owned, "owned-media-not-a-watch-record").apply { writeText("KEEP") }
        try {
            val id = UUID.randomUUID()
            val identity = checkNotNull(WatchPublicIdentity.fromMatch("tt88112233", false))
            val match = WatchPublicMatch(identity, WatchMatchEvidence.USER_CONFIRMED)
            val movie = RevisionBoundMovieWatchMetadata(match, null, null, null)
            val facts = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(title = "Owned Fixture Film", releaseYear = 2004))
            val date = Instant.parse("2025-04-05T10:00:00Z").toEpochMilli()
            val edition = WatchEditionIdentity.fromDigest(ByteArray(WatchEditionIdentity.BYTE_COUNT) { 4 })
            WatchSessionArchive.checkpoint(scope, id, WatchArchiveCheckpoint(
                playedMs = 18_000L, closed = true, edition = edition, movie = movie,
                recordedAtEpochMs = date, catalogue = facts,
            ))
            val live = projectPortableHistory(WatchSessionArchive.loadSnapshot(scope))
            val imported = PortableHistoryRecord(UUID.randomUUID(), 7_000L, date, true, false, identity, facts)
            val wire = PortableHistoryRecords.encode(live + imported)
            assertEquals(live + imported, PortableHistoryRecords.decode(wire))
            ImportedPortableHistoryStore.merge(scope, live, live + imported)
            assertEquals(listOf(imported), ImportedPortableHistoryStore.read(scope))

            val priorGeneration = ReplayHistoryReset.currentGeneration()
            ReplayHistoryReset.stageConfirmed(scope)
            // Simulate interruption after the first store commits, before the portable overlay.
            WatchSessionArchive.purgeConfirmedReplayHistory(scope)
            assertTrue(WatchSessionArchive.loadSnapshot(scope).isEmpty())
            assertEquals(listOf(imported), ImportedPortableHistoryStore.read(scope))
            assertTrue(runCatching { ReplayHistoryReset.requireNoPending(scope) }.exceptionOrNull() is IOException)
            ReplayHistoryReset.finishPending(scope)
            ReplayHistoryReset.requireNoPending(scope)
            assertTrue(WatchSessionArchive.loadSnapshot(scope).isEmpty())
            assertTrue(ImportedPortableHistoryStore.read(scope).isEmpty())
            assertFalse(ReplayHistoryReset.acceptsGeneration(priorGeneration))
            assertEquals("KEEP", untouched.readText())

            // A fresh recorded session after the reset can still use the device's existing vault key.
            val next = UUID.randomUUID()
            val current = WatchArchiveCheckpoint(playedMs = 650L, closed = true)
            WatchSessionArchive.checkpoint(scope, next, current)
            assertEquals(current, WatchSessionArchive.load(scope, next))
            assertEquals("KEEP", untouched.readText())
        } finally {
            // Only this test-generated random folder, never the user's tree.
            owned.deleteRecursively()
        }
        Unit
    }
}
