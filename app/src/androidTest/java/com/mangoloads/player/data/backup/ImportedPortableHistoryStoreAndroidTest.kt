package com.mangoloads.player.data.backup

import android.content.Context
import android.content.ContextWrapper
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ImportedPortableHistoryStoreAndroidTest {
    @Test(timeout = 35_000)
    fun authenticatesImportedFactsWithoutCloningNativeRows() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(app.noBackupFilesDir, "imported-history-test-${UUID.randomUUID()}")
        assertTrue(root.mkdir())
        fun isolated(): Context = object : ContextWrapper(app) {
            override fun getApplicationContext(): Context = this
            override fun getNoBackupFilesDir(): File = root
        }
        fun record(id: Long) = PortableHistoryRecord(UUID(0L, id), 1_500L, null, false, false, null)
        val native = record(8)
        val imported = record(9)
        val advanced = native.copy(playedMs = 4_500L)
        val store = ImportedPortableHistoryStore
        try {
            runBlocking {
                assertEquals(emptyList<PortableHistoryRecord>(), store.read(isolated()))
                store.merge(isolated(), listOf(native), listOf(native))
                assertEquals(emptyList<String>(), checkNotNull(root.list()).toList())

                store.merge(isolated(), listOf(native), listOf(native, imported))
                assertEquals(listOf(imported), store.read(isolated()))
                val active = checkNotNull(root.listFiles()).single()
                val first = active.readBytes()
                store.merge(isolated(), listOf(native), listOf(imported, native))
                assertArrayEquals(first, active.readBytes())

                assertTrue(runCatching { store.merge(isolated(), listOf(native), listOf(native)) }.exceptionOrNull() is IOException)
                assertArrayEquals(first, active.readBytes())
                store.merge(isolated(), listOf(native), listOf(advanced, imported))
                assertEquals(listOf(advanced, imported), combinePortableHistory(listOf(native), store.read(isolated())))
                val second = active.readBytes()
                assertFalse(first.copyOfRange(4, 16).contentEquals(second.copyOfRange(4, 16)))

                // When native catches up, persist only the external-only record.
                store.merge(isolated(), listOf(advanced), listOf(advanced, imported))
                assertEquals(listOf(imported), store.read(isolated()))
                val altered = active.readBytes()
                altered[altered.lastIndex] = (altered.last().toInt() xor 1).toByte()
                active.writeBytes(altered)
                val failure = runCatching { store.read(isolated()) }.exceptionOrNull()
                assertTrue(failure is javax.crypto.AEADBadTagException ||
                    failure is java.security.GeneralSecurityException)
                assertTrue(runCatching { store.merge(isolated(), listOf(native), listOf(native)) }.isFailure)
                assertArrayEquals(altered, active.readBytes())
            }
        } finally {
            // This random directory was created by the test, not the production destination.
            assertTrue(root.deleteRecursively())
        }
    }
}
