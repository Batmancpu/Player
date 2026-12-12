package com.mangoloads.player.data.backup

import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import java.io.File
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PortableRestoreJournalAndroidTest {
    @Test(timeout = 15_000)
    fun authenticatedPendingRestoreSurvivesReadbackAndRefusesUnverifiedClear() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val live = checkNotNull(PlayerUiSettingsStore(app).portableCaptionSnapshot())
        val changed = live.copy(delayMs = if (live.delayMs == 500) -500 else 500)
        val history = listOf(PortableHistoryRecord(UUID.randomUUID(), 1_500, null, true, false, null))
        val plan = PendingPortableRestore(UUID.randomUUID(), PortableBackupBundle(changed, history))
        assertNull("Use an isolated emulator with no pending user restore", PortableRestoreJournal.read(app))
        try {
            PortableRestoreJournal.stage(app, plan)
            assertEquals(plan, PortableRestoreJournal.read(app))
            val file = File(app.noBackupFilesDir, "portable-restore-v1.pending")
            val sealed = file.readBytes()
            val interrupted = File(app.noBackupFilesDir, "portable-restore-v1.pending.new")
            interrupted.writeBytes(byteArrayOf(12, 34, 56))
            assertEquals(plan, AndroidPortableRestoreDurability(app).read())
            assertArrayEquals(sealed, file.readBytes())

            PortableRestoreJournal.stage(app, plan)
            assertArrayEquals(sealed, file.readBytes())
            assertTrue(runCatching {
                PortableRestoreJournal.stage(app, plan.copy(id = UUID.randomUUID()))
            }.exceptionOrNull() is IOException)
            assertTrue(runCatching {
                PortableRestoreJournal.acknowledgeApplied(app, plan.copy(target = plan.target.copy(captions = live)))
            }.exceptionOrNull() is IOException)
            val corrupt = sealed.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
            file.writeBytes(corrupt)
            try {
                assertTrue(runCatching { PortableRestoreJournal.read(app) }.exceptionOrNull() is GeneralSecurityException)
                assertArrayEquals(corrupt, file.readBytes())
            } finally {
                file.writeBytes(sealed)
            }
            assertEquals(live, PlayerUiSettingsStore(app).portableCaptionSnapshot())
            PortableRestoreJournal.acknowledgeApplied(app, plan)
            assertNull(PortableRestoreJournal.read(app))
        } finally {
            if (runCatching { PortableRestoreJournal.read(app) }.getOrNull() == plan) {
                PortableRestoreJournal.acknowledgeApplied(app, plan)
            }
        }
        Unit
    }
}
