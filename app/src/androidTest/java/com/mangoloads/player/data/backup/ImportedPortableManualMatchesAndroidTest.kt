package com.mangoloads.player.data.backup

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.File
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ImportedPortableManualMatchesAndroidTest {
    @Test(timeout = 25_000)
    fun sealedAdditiveUnboundChoicesRejectUnauthenticatedOrDestructiveUpdates() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val folder = File(app.noBackupFilesDir, "brr-manual-suggestion-test-${UUID.randomUUID()}")
        assertTrue(folder.mkdir())
        fun isolated(): Context = object : ContextWrapper(app) {
            override fun getApplicationContext(): Context = this
            override fun getNoBackupFilesDir(): File = folder
        }
        fun suggestion(id: String, series: Boolean) =
            PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch(id, series)))
        val first = suggestion("tt1234567", false)
        val second = suggestion("tt2345678", true)
        val target = listOf(first, second)
        val path = File(folder, "imported-manual-matches-v1.sealed")
        try {
            assertTrue(ImportedPortableManualMatches.read(isolated()).isEmpty())
            ImportedPortableManualMatches.merge(isolated(), listOf(first))
            val before = path.readBytes()
            ImportedPortableManualMatches.merge(isolated(), listOf(first))
            assertArrayEquals(before, path.readBytes())
            assertTrue(runCatching {
                ImportedPortableManualMatches.merge(isolated(), listOf(suggestion(first.identity.imdbId, true)))
            }.exceptionOrNull() is IOException)
            assertTrue(runCatching {
                ImportedPortableManualMatches.merge(isolated(), listOf(second))
            }.exceptionOrNull() is IOException)
            assertArrayEquals(before, path.readBytes())
            ImportedPortableManualMatches.merge(isolated(), target)
            assertEquals(target, ImportedPortableManualMatches.read(isolated()))
            val newest = path.readBytes()
            assertFalse(newest.decodeToString().contains(first.identity.imdbId))
            assertFalse(newest.decodeToString().contains(second.identity.imdbId))
            val invalid = newest.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
            path.writeBytes(invalid)
            try {
                assertTrue(runCatching { ImportedPortableManualMatches.read(isolated()) }.exceptionOrNull() is GeneralSecurityException)
                assertTrue(runCatching {
                    ImportedPortableManualMatches.merge(isolated(), target)
                }.exceptionOrNull() is GeneralSecurityException)
                assertArrayEquals(invalid, path.readBytes())
            } finally {
                path.writeBytes(newest)
            }
            assertEquals(target, ImportedPortableManualMatches.read(isolated()))
        } finally {
            assertTrue(folder.deleteRecursively())
        }
        Unit
    }
    @Test(timeout = 25_000)
    fun gatedRestoreLeavesManualSuggestionsUnboundAndRequiresIndependentSelection() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val token = UUID.randomUUID().toString()
        val folder = File(app.noBackupFilesDir, "brr-manual-restore-test-$token")
        val preferenceName = "brr_manual_fixture_$token"
        assertTrue(folder.mkdir())
        fun isolated(): Context = object : ContextWrapper(app) {
            override fun getApplicationContext(): Context = this
            override fun getNoBackupFilesDir(): File = folder
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences {
                // Restoring unbound suggestions must never open an active catalogue preferences file.
                check(name == PlayerUiSettingsStore.PREFERENCES_NAME)
                return app.getSharedPreferences(preferenceName, mode)
            }
        }
        fun grants() = app.contentResolver.persistedUriPermissions.map {
            Triple(it.uri, it.isReadPermission, it.isWritePermission)
        }.toSet()
        val originalGrants = grants()
        val confirmedPublicChoice = PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", false)))
        try {
            val first = isolated()
            val destination = AndroidPortableRestoreDestination(first)
            val journal = AndroidPortableRestoreDurability(first)
            val recovery = PortableRestoreRecovery(journal, destination)
            val original = recovery.readForBackup()
            val incoming = original.copy(manualMatches = listOf(confirmedPublicChoice))
            val preview = previewPortableRestore(original, incoming)
            assertEquals(original, recovery.confirmPreview(preview, includeIncomingCaptions = false))
            assertFalse(File(folder, "imported-manual-matches-v1.sealed").exists())
            assertEquals(incoming, recovery.confirmPreview(
                preview, includeIncomingCaptions = false, includeIncomingManualMatches = true,
            ))
            assertNull(journal.read())
            assertEquals(incoming, AndroidPortableRestoreDestination(isolated()).snapshot())
            assertEquals(originalGrants, grants())
        } finally {
            app.deleteSharedPreferences(preferenceName)
            assertTrue(folder.deleteRecursively())
        }
        Unit
    }

}
