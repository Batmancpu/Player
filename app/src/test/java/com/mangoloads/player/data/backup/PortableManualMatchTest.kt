package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test

class PortableManualMatchTest {
    private val movie = PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", false)))
    private val series = PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt012345678901", true)))

    @Test fun roundTripContainsOnlyCanonicalUnboundPublicChoices() {
        val first = PortableManualMatches.encode(listOf(series, movie))
        assertEquals(listOf(movie, series), PortableManualMatches.decode(first))
        assertArrayEquals(first, PortableManualMatches.encode(listOf(movie, series)))
        assertEquals(emptyList<PortableManualMatch>(), PortableManualMatches.decode(PortableManualMatches.encode(emptyList())))
    }

    @Test fun refusesEpisodesBoundsAndCorruptOrDuplicateSections() {
        assertThrows(IllegalArgumentException::class.java) {
            PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 1)))
        }
        assertThrows(IOException::class.java) { PortableManualMatches.encode(listOf(series, series)) }
        val conflictingType = PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch(movie.identity.imdbId, true)))
        assertThrows(IOException::class.java) { PortableManualMatches.encode(listOf(movie, conflictingType)) }
        val one = PortableManualMatches.encode(listOf(movie))
        assertThrows(IOException::class.java) { PortableManualMatches.decode(one + byteArrayOf(0)) }
        assertThrows(IOException::class.java) { PortableManualMatches.decode(one.copyOf(one.size - 1)) }
        assertThrows(IOException::class.java) {
            PortableManualMatches.decode(one.copyOf().also { ByteBuffer.wrap(it).putInt(4, Int.MAX_VALUE) })
        }
        assertThrows(IOException::class.java) {
            val duplicate = one + one.copyOfRange(8, one.size)
            PortableManualMatches.decode(duplicate.also { ByteBuffer.wrap(it).putInt(4, 2) })
        }
        assertThrows(IOException::class.java) {
            PortableManualMatches.decode(one.copyOf().apply { this[10] = '/'.code.toByte() })
        }
    }
}
