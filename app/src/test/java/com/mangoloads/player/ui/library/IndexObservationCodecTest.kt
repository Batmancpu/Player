package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.io.IOException
import java.nio.ByteBuffer
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class IndexObservationCodecTest {
    private val initially = LocalDate.of(2026, 12, 12)
    private val a = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("synthetic-scope", "synthetic-a", 20, 10))
    private val b = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("synthetic-scope", "synthetic-b", 22, 10))

    @Test fun preservesUnknownDatesAndCanonicalizesOnlyOpaqueRevisions() {
        val state = IndexObservationHistory().afterCommittedScan(listOf(a), initially)
            .afterCommittedScan(listOf(b), initially.minusDays(1))
        val encoded = IndexObservationCodec.encode(state)
        assertEquals(state, IndexObservationCodec.decode(encoded))
        assertArrayEquals(encoded, IndexObservationCodec.encode(state.copy(editions = state.editions.entries.reversed().associate { it.toPair() })))
        assertFalse(encoded.decodeToString().contains("synthetic"))
        assertEquals(IndexObservationHistory(), IndexObservationCodec.decode(IndexObservationCodec.encode(IndexObservationHistory())))
    }

    @Test fun rejectsTrailingTruncatedDuplicatedAndUntrustworthyState() {
        val state = IndexObservationHistory().afterCommittedScan(listOf(a, b), initially)
        val encoded = IndexObservationCodec.encode(state)
        assertThrows(IOException::class.java) { IndexObservationCodec.decode(encoded + byteArrayOf(0)) }
        assertThrows(IOException::class.java) { IndexObservationCodec.decode(encoded.copyOf(encoded.size - 1)) }
        val rowBytes = (encoded.size - 12) / 2
        assertThrows(IOException::class.java) {
            IndexObservationCodec.decode(encoded.copyOf().apply { copyInto(this, 12 + rowBytes, 12, 12 + rowBytes) })
        }
        assertThrows(IOException::class.java) {
            IndexObservationCodec.decode(encoded.copyOf().apply { this[lastIndex] = 4 })
        }
        assertThrows(IOException::class.java) {
            IndexObservationCodec.decode(encoded.copyOf().also { ByteBuffer.wrap(it).putInt(4, 0) })
        }
        assertThrows(IOException::class.java) { IndexObservationCodec.encode(state.copy(lastTrustedDay = null)) }
    }
}
