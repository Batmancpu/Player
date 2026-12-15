package com.mangoloads.player.data.backup

import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.WatchPublicIdentity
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
    @Test(timeout = 60_000)
    fun maximumTypedPlanSurvivesSealedReadbackWithoutBecomingLive() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val settings = PlayerUiSettingsStore(app)
        val live = checkNotNull(settings.portableCaptionSnapshot())
        val glass = settings.glassEnabled()
        fun id(index: Int) = "tt" + index.toString().padStart(12, '0')
        // BRH1's maximum-count fixture cannot fill the new BRH2 byte budget without facts.
        // Vary only a validated ASCII title to reach the exact envelope limit, not just a large file.
        fun facts(titleBytes: Int) = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(
            title = "T".repeat(titleBytes), releaseYear = 2000, runtimeMs = 90_000L,
            originalLanguage = "en",
            genres = List(6) { index -> "G".repeat(51) + index },
            actors = List(6) { index -> "A".repeat(95) + index },
        ))
        fun record(index: Int, catalogue: ReplayCatalogueFacts) = PortableHistoryRecord(
            UUID(0L, index.toLong()), 1500L, null, true, false,
            checkNotNull(WatchPublicIdentity.fromMatch(id(index), true, 999, 9999)),
            catalogue,
        )
        val headerBytes = PortableHistoryRecords.encode(emptyList()).size
        val recordBytesAtOneTitleByte = PortableHistoryRecords.encode(listOf(record(0, facts(1)))).size - headerBytes
        val count = PortableHistoryRecords.MAX_RECORDS
        val bodyBudget = PortableHistoryRecords.MAX_BYTES - headerBytes
        val shortTitleBytes = bodyBudget / count - recordBytesAtOneTitleByte + 1
        assertTrue("Both synthetic titles fit the validated catalogue fields", shortTitleBytes in 1..159)
        val shorter = facts(shortTitleBytes)
        val longer = facts(shortTitleBytes + 1)
        val history = List(count) { index -> record(index, if (index < bodyBudget % count) longer else shorter) }
        val matches = List(PortableManualMatches.MAX_RECORDS) { index ->
            PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch(id(index), false)))
        }
        val target = PortableBackupBundle(live, history, PortableGeneralSettings(!glass), matches)
        val plan = PendingPortableRestore(UUID.randomUUID(), target)
        assertEquals(PortableBackupBundleCodec.MAX_PLAINTEXT_BYTES, PortableBackupBundleCodec.encodePlaintext(target).size)
        assertNull("Use an isolated emulator with no pending user restore", PortableRestoreJournal.read(app))
        try {
            PortableRestoreJournal.stage(app, plan)
            assertTrue(File(app.noBackupFilesDir, "portable-restore-v1.pending").length() > PortableBackupBundleCodec.MAX_PLAINTEXT_BYTES.toLong())
            assertEquals(plan, AndroidPortableRestoreDurability(app).read())
            assertEquals(live, settings.portableCaptionSnapshot())
            assertEquals(glass, settings.glassEnabled())
            assertTrue(runCatching {
                PortableRestoreJournal.acknowledgeApplied(app, plan.copy(target = target.copy(general = null)))
            }.exceptionOrNull() is IOException)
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
