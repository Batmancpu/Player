package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import java.nio.ByteBuffer
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class PortableReplayCatalogueFactsTest {
    private val title = checkNotNull(WatchPublicIdentity.fromMatch("tt22446688", false))
    private val facts = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(title = "Owned Story",
        releaseYear = 2012, genres = listOf("Mystery"), originalLanguage = "it"))
    private val old = PortableHistoryRecord(UUID(0L, 1L), 90_000L, 1_800_000_000_000L, true, true, title)

    @Test fun baselineRemainsBrh1AndTypedFactsUseBoundedBrh2() {
        val legacy = PortableHistoryRecords.encode(listOf(old))
        assertEquals(0x42524831, ByteBuffer.wrap(legacy).int)
        val legacyRead = PortableHistoryRecords.decode(legacy).single()
        assertEquals(old, legacyRead)
        assertNull(legacyRead.catalogue)
        val expanded = old.copy(catalogue = facts)
        val payload = PortableHistoryRecords.encode(listOf(expanded))
        assertEquals(0x42524832, ByteBuffer.wrap(payload).int)
        assertEquals(listOf(expanded), PortableHistoryRecords.decode(payload))
        assertThrows(IOException::class.java) { PortableHistoryRecords.decode(payload.copyOf(payload.size - 1)) }
        assertThrows(IOException::class.java) { PortableHistoryRecords.decode(payload + 0.toByte()) }
        assertThrows(IOException::class.java) { PortableHistoryRecords.encode(listOf(expanded, expanded)) }
    }

    @Test fun finalizedRecordsCanGainMissingFactsButNotBeRelabeledReopenedOrUndone() {
        val expanded = old.copy(catalogue = facts)
        assertEquals(PortableHistoryChange.ADVANCES, comparePortableHistory(old, expanded))
        assertEquals(PortableHistoryChange.LOCAL_NEWER, comparePortableHistory(expanded, old))
        assertEquals(listOf(expanded), combinePortableHistory(listOf(old), listOf(expanded)))
        assertEquals(listOf(expanded), combinePortableHistory(listOf(expanded), listOf(old)))
        assertEquals(PortableHistoryChange.LOCAL_NEWER, comparePortableHistory(expanded, expanded.copy(finalized = false)))
        assertEquals(PortableHistoryChange.CONFLICT, comparePortableHistory(expanded, expanded.copy(playedMs = 300_000L)))
        val conflict = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(title = "Unrelated title"))
        assertEquals(PortableHistoryChange.CONFLICT, comparePortableHistory(expanded, expanded.copy(catalogue = conflict)))
        assertThrows(IOException::class.java) { combinePortableHistory(listOf(expanded), listOf(expanded.copy(catalogue = conflict))) }
    }
}
