package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class WatchEpisodeRecordCodecTest {
    @Test fun preservesExactEpisodeAndProvenanceAtSupportedBounds() {
        for (identity in listOf(
            checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 0, 1)),
            checkNotNull(WatchPublicIdentity.fromMatch("tt123456789012", true, 999, 9999)),
        )) for (evidence in WatchMatchEvidence.entries) {
            val original = WatchPublicMatch(identity, evidence)
            val encoded = WatchEpisodeRecordCodec.encode(original)
            assertEquals(original, WatchEpisodeRecordCodec.decode(encoded))
        }
    }

    @Test fun rejectsNonEpisodesAndMalformedTypedFields() {
        val series = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true))
        assertThrows(IOException::class.java) {
            WatchEpisodeRecordCodec.encode(WatchPublicMatch(series, WatchMatchEvidence.USER_CONFIRMED))
        }
        val id = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 2, 3))
        val record = WatchEpisodeRecordCodec.encode(WatchPublicMatch(id, WatchMatchEvidence.USER_CONFIRMED))
        assertThrows(IOException::class.java) { WatchEpisodeRecordCodec.decode(record.dropLast(1).toByteArray()) }
        assertThrows(IOException::class.java) { WatchEpisodeRecordCodec.decode(record + byteArrayOf(0)) }
        assertThrows(IOException::class.java) {
            WatchEpisodeRecordCodec.decode(record.copyOf().apply { this[0] = 7 })
        }
        assertThrows(IOException::class.java) {
            WatchEpisodeRecordCodec.decode(record.copyOf().apply { this[2] = 'x'.code.toByte() })
        }
        assertThrows(IOException::class.java) {
            WatchEpisodeRecordCodec.decode(record.copyOf().apply { this[lastIndex] = 0 })
        }
    }
}
