package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.revisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.player.WatchArchiveCheckpoint
import com.mangoloads.player.ui.player.WatchArchiveEntry
import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.io.IOException
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test

class PortableHistoryProjectionTest {
    @Test fun exportsTypedHistoryWithoutItsLocalArchiveOrEditionIdentity() {
        val local = UUID(11, 17)
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("private-tree", "private-document", 25, 40))
        val movie = checkNotNull(revisionBoundMovieWatchMetadata(
            edition, edition.cacheBindingToken(), "tt1234567", true,
            "https://images.metahub.space/poster/tt1234567/img", "", "",
        ))
        val checkpoint = WatchArchiveCheckpoint(1_200L, true, edition, true, movie, 1_788_000_000_000L)
        val records = projectPortableHistory(listOf(WatchArchiveEntry(local, checkpoint)))
        val record = records.single()
        assertNotEquals(local, record.transferKey)
        assertEquals(portableHistorySessionKey(local), record.transferKey)
        assertEquals(checkpoint.recordedAtEpochMs, record.recordedAtEpochMs)
        assertEquals(movie.match.identity, record.title)
        assertEquals(1_200L, record.playedMs)
        assertTrue(record.finalized)
        assertTrue(record.naturallyCompleted)
        val encoded = PortableHistoryRecords.encode(records)
        val opaque = encoded.decodeToString()
        assertFalse(opaque.contains("private-tree"))
        assertFalse(opaque.contains("private-document"))
        assertFalse(opaque.contains("https://"))
        assertFalse(opaque.contains(edition.cacheBindingToken()))
        assertEquals(records, PortableHistoryRecords.decode(encoded))
    }

    @Test fun refusesAnEmptyLegacyObservationWithoutSilentlyDroppingIt() {
        val invalid = WatchArchiveEntry(UUID(1, 2), WatchArchiveCheckpoint(0L, true))
        assertThrows(IOException::class.java) { projectPortableHistory(listOf(invalid)) }
    }
}
