package com.mangoloads.player.ui.player

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.security.GeneralSecurityException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class WatchSessionArchiveAndroidTest {
    private val app get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun file(id: UUID) = File(app.noBackupFilesDir, "watch-history-v1/$id.checkpoint")

    @Test(timeout = 15_000)
    fun reopensAbsoluteCheckpointAndDoesNotReopenFinishedSession() = runBlocking {
        val id = UUID.randomUUID()
        try {
            assertNull(WatchSessionArchive.load(app, id))
            val first = WatchArchiveCheckpoint(18_700L, closed = false)
            assertEquals(first, WatchSessionArchive.checkpoint(app, id, first))
            val ciphertext = file(id).readBytes()
            assertEquals(first, WatchSessionArchive.load(app, id))
            assertEquals(first, WatchSessionArchive.checkpoint(app, id, first.copy(playedMs = 1L)))
            assertArrayEquals(ciphertext, file(id).readBytes())
            val closed = first.copy(closed = true)
            assertEquals(closed, WatchSessionArchive.checkpoint(app, id, closed))
            assertFalse(ciphertext.copyOfRange(4, 16).contentEquals(file(id).readBytes().copyOfRange(4, 16)))
            assertEquals(closed, WatchSessionArchive.checkpoint(app, id, first.copy(playedMs = 80_000L)))
            assertEquals(closed, WatchSessionArchive.load(app, id))
        } finally {
            file(id).delete()
        }
        Unit
    }

    @Test(timeout = 15_000)
    fun rejectsCopiedOrCorruptCiphertextWithoutOverwritingIt() = runBlocking {
        val id = UUID.randomUUID()
        val other = UUID.randomUUID()
        val checkpoint = WatchArchiveCheckpoint(450L, closed = false)
        try {
            WatchSessionArchive.checkpoint(app, id, checkpoint)
            val original = file(id).readBytes()
            file(other).writeBytes(original)
            assertTrue(runCatching { WatchSessionArchive.load(app, other) }.exceptionOrNull() is GeneralSecurityException)
            val corrupted = original.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
            file(id).writeBytes(corrupted)
            assertTrue(runCatching {
                WatchSessionArchive.checkpoint(app, id, checkpoint.copy(playedMs = 900L))
            }.exceptionOrNull() is GeneralSecurityException)
            assertArrayEquals(corrupted, file(id).readBytes())
        } finally {
            file(id).delete()
            file(other).delete()
        }
        Unit
    }
}
