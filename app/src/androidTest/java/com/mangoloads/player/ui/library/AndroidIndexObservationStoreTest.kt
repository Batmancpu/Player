package com.mangoloads.player.ui.library

import android.content.Context
import android.content.ContextWrapper
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.io.File
import java.security.GeneralSecurityException
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AndroidIndexObservationStoreTest {
    @Test(timeout = 40_000)
    fun protectsScopeAndRetainsObservedDatesWithoutRewritingAnUnchangedScan() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(app.noBackupFilesDir, "observed-index-test-${UUID.randomUUID()}")
        assertTrue(root.mkdir())
        fun isolated(): Context = object : ContextWrapper(app) {
            override fun getApplicationContext(): Context = this
            override fun getNoBackupFilesDir(): File = root
        }
        val first = "synthetic-library-root-A"
        val second = "synthetic-library-root-B"
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(first, "synthetic-movie", 25, 3))
        val another = checkNotNull(WatchEditionIdentity.fromVerifiedDocument(second, "synthetic-episode", 30, 9))
        val clock = LocalDate.of(2026, 12, 12)
        val stored = AndroidIndexObservationStore
        val dir = File(root, "index-observations-v1")
        try {
            runBlocking {
                assertEquals(IndexObservationHistory(), stored.load(isolated(), first))
                assertFalse(stored.recordCommittedScan(isolated(), first, listOf(edition), clock) { false })
                assertFalse(dir.exists())
                assertTrue(stored.recordCommittedScan(isolated(), first, listOf(edition), clock) { true })
                val a = checkNotNull(dir.listFiles()).single()
                assertTrue(a.name.matches(Regex("[a-f0-9]{64}\\.brx")))
                val firstCiphertext = a.readBytes()
                assertFalse(firstCiphertext.decodeToString().contains("synthetic"))
                assertTrue(stored.recordCommittedScan(isolated(), first, listOf(edition), clock) { true })
                assertArrayEquals(firstCiphertext, a.readBytes())

                assertTrue(stored.recordCommittedScan(isolated(), first, emptyList(), clock.plusDays(1)) { true })
                val reopened = stored.load(isolated(), first)
                assertEquals(EditionIndexObservation(clock, clock, false), reopened.editions[edition])
                assertEquals(clock.plusDays(1), reopened.lastTrustedDay)
                assertEquals(IndexObservationHistory(), stored.load(isolated(), second))
                assertTrue(stored.recordCommittedScan(isolated(), second, listOf(another), clock) { true })
                val b = checkNotNull(dir.listFiles()).single { it != a }
                val ciphertextA = a.readBytes()
                val ciphertextB = b.readBytes()
                b.writeBytes(ciphertextA) // The copied frame must not authenticate in a different library scope.
                assertTrue(runCatching { stored.load(isolated(), second) }.exceptionOrNull() is GeneralSecurityException)
                assertArrayEquals(ciphertextA, b.readBytes())
                assertEquals(reopened, stored.load(isolated(), first))
                b.writeBytes(ciphertextB)
                assertEquals(setOf(another), stored.load(isolated(), second).editions.keys)
            }
        } finally {
            // Only this test-created, uniquely named directory; keep KeyStore aliases intact.
            assertTrue(root.deleteRecursively())
        }
    }
}
