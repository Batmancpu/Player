package com.mangoloads.player.data.backup

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.WatchArchiveCheckpoint
import com.mangoloads.player.ui.player.WatchSessionArchive
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AndroidPortableRestoreDestinationTest {
    @Test(timeout = 35_000)
    fun resumesPartiallyAppliedRestoreAcrossNewAdaptersAndPreservesLocalRows() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val token = UUID.randomUUID().toString()
        val root = File(app.noBackupFilesDir, "portable-restore-destination-test-$token")
        assertTrue(root.mkdir())
        val fixturePreferences = "portable_restore_test_$token"
        fun isolated(): Context = object : ContextWrapper(app) {
            override fun getApplicationContext(): Context = this
            override fun getNoBackupFilesDir(): File = root
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences {
                check(name == PlayerUiSettingsStore.PREFERENCES_NAME)
                return app.getSharedPreferences(fixturePreferences, mode)
            }
        }
        val nativeSession = UUID.randomUUID()
        val imported = PortableHistoryRecord(UUID.randomUUID(), 4_500L, null, true, false, null)
        try {
            runBlocking {
                val first = isolated()
                val unrelated = first.getSharedPreferences(PlayerUiSettingsStore.PREFERENCES_NAME, Context.MODE_PRIVATE)
                assertTrue(unrelated.edit().putBoolean(PlayerUiSettingsStore.GLASS_ENABLED_KEY, false).commit())
                val history = WatchArchiveCheckpoint(2_250L, closed = true)
                WatchSessionArchive.checkpoint(first, nativeSession, history)
                val initial = AndroidPortableRestoreDestination(first)
                val starting = initial.snapshot()
                val native = starting.history.single()
                assertEquals(portableHistorySessionKey(nativeSession), native.transferKey)
                val replacement = starting.captions.copy(delayMs = 400)
                val incoming = PortableBackupBundle(replacement, listOf(imported))
                val target = previewPortableRestore(starting, incoming).mergeCandidate(true)
                    .let { it.copy(history = it.history.sortedBy { row -> row.transferKey }) }
                // Recreate a BRB1 pending file on a destination that now reads the Glass preference.
                val plan = PendingPortableRestore(UUID.randomUUID(), target.copy(general = null))
                val firstJournal = AndroidPortableRestoreDurability(first)
                firstJournal.stage(plan)
                initial.writeCaptions(replacement) // Model process interruption before history commit.
                assertEquals(plan, firstJournal.read())
                assertEquals(listOf(native), initial.snapshot().history)

                val reopened = isolated()
                val journal = AndroidPortableRestoreDurability(reopened)
                val recovery = PortableRestoreRecovery(journal, AndroidPortableRestoreDestination(reopened))
                recovery.withSettledStores {
                    assertNull(journal.read())
                    assertEquals(replacement, PlayerUiSettingsStore(reopened).portableCaptionSnapshot())
                    assertEquals(listOf(imported), ImportedPortableHistoryStore.read(reopened))
                }
                assertEquals(target, recovery.readVisible())
                assertNull(journal.read())
                assertEquals(history, WatchSessionArchive.load(reopened, nativeSession))
                assertEquals(listOf(imported), ImportedPortableHistoryStore.read(reopened))
                assertFalse(PlayerUiSettingsStore(reopened).glassEnabled())
                val glassOnly = target.copy(general = PortableGeneralSettings(true))
                val beforeGlass = recovery.readForBackup()
                val unselected = recovery.confirmMerge(beforeGlass, glassOnly, false)
                assertEquals(beforeGlass, unselected)
                val selected = recovery.confirmMerge(beforeGlass, glassOnly, false, includeIncomingGeneral = true)
                assertEquals(glassOnly, selected)
                assertTrue(PlayerUiSettingsStore(isolated()).glassEnabled())
                assertEquals(history, WatchSessionArchive.load(reopened, nativeSession))
                assertEquals(listOf(imported), ImportedPortableHistoryStore.read(reopened))
            }
        } finally {
            app.deleteSharedPreferences(fixturePreferences)
            assertTrue(root.deleteRecursively())
        }
    }
}
