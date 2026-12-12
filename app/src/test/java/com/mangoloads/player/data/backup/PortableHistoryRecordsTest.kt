package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import java.nio.ByteBuffer
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test

class PortableHistoryRecordsTest {
    private val original = UUID(19L, 22L)
    private val transfer = portableHistorySessionKey(original)
    private val movie = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", false))
    private val episode = checkNotNull(WatchPublicIdentity.fromMatch("tt7654321", true, 0, 12))
    private val first = PortableHistoryRecord(transfer, 125_000, null, true, false, movie)

    @Test fun preservesKnownAndUnknownIdentityWithoutExportingLocalSessionId() {
        val unknown = first.copy(transferKey = UUID(13, 17), title = null)
        val dated = first.copy(transferKey = UUID(7, 8), recordedAtEpochMs = 1_788_000_000_000L,
            title = episode, naturallyCompleted = true)
        val records = listOf(first, unknown, dated)
        val encoded = PortableHistoryRecords.encode(records)
        assertNotEquals(original, transfer)
        assertEquals(transfer, portableHistorySessionKey(original))
        assertNotEquals(transfer, portableHistorySessionKey(UUID(19, 23)))
        assertEquals(records, PortableHistoryRecords.decode(encoded))
        assertEquals(emptyList<PortableHistoryRecord>(), PortableHistoryRecords.decode(PortableHistoryRecords.encode(emptyList())))
    }

    @Test fun rejectsDuplicateSessionsAndMalformedHistory() {
        assertThrows(IOException::class.java) { PortableHistoryRecords.encode(listOf(first, first)) }
        assertThrows(IOException::class.java) {
            PortableHistoryRecords.encode(List(PortableHistoryRecords.MAX_RECORDS + 1) { first })
        }
        val valid = PortableHistoryRecords.encode(listOf(first))
        val malformed = listOf(
            valid.copyOf(7),
            valid + 0.toByte(),
            valid.copyOf().apply { ByteBuffer.wrap(this).putInt(4, Int.MAX_VALUE) },
            valid.copyOf().apply { ByteBuffer.wrap(this).putLong(24, -1) },
            valid.copyOf().apply { ByteBuffer.wrap(this).putLong(32, -1) },
            valid.copyOf().apply { this[40] = 7 },
            valid.copyOf().apply { this[41] = 4 },
            valid.copyOf().apply { this[42] = 127 },
            valid.copyOf().apply { this[43] = 47 },
        )
        malformed.forEach { bytes ->
            assertThrows(IOException::class.java) { PortableHistoryRecords.decode(bytes) }
        }
        val duplicateOnDisk = valid + valid.copyOfRange(8, valid.size)
        ByteBuffer.wrap(duplicateOnDisk).putInt(4, 2)
        assertThrows(IOException::class.java) { PortableHistoryRecords.decode(duplicateOnDisk) }
    }
}
