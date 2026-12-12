package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.revisionBoundMovieWatchMetadata
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class WatchMovieRecordCodecTest {
    @Test fun roundTripPreservesOnlyTypedPublicFields() {
        val edition = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 1, 1))
        val movie = checkNotNull(revisionBoundMovieWatchMetadata(
            edition, edition.cacheBindingToken(), "tt1234567", true,
            "https://images.metahub.space/poster/tt1234567/img", "", "",
        ))
        val bytes = WatchMovieRecordCodec.encode(movie)
        assertEquals(movie, WatchMovieRecordCodec.decode(bytes))
        assertTrue(runCatching { WatchMovieRecordCodec.decode(bytes + byteArrayOf(0)) }.exceptionOrNull() is IOException)
        assertTrue(runCatching { WatchMovieRecordCodec.decode(bytes.copyOf(bytes.size - 1)) }.exceptionOrNull() is IOException)
    }

    @Test fun olderReferenceForAnotherTitleDoesNotEraseHistory() {
        val legacy = ByteArrayOutputStream()
        DataOutputStream(legacy).use {
            it.writeUTF("tt1234567")
            it.writeByte(1)
            it.writeUTF("https://images.metahub.space/poster/tt7654321/img")
            it.writeUTF("https://images.metahub.space/background/tt1234567/img")
            it.writeUTF("")
        }
        val movie = WatchMovieRecordCodec.decode(legacy.toByteArray())
        assertEquals("tt1234567", movie.match.identity.imdbId)
        assertNull(movie.poster)
        assertNotNull(movie.backdrop)
    }

    @Test fun rejectsPrivateAndUnsupportedPayloads() {
        val bad = ByteArrayOutputStream()
        DataOutputStream(bad).use {
            it.writeUTF("tt1234567")
            it.writeByte(1)
            it.writeUTF("file:///tmp/synthetic.jpg")
            it.writeUTF("")
            it.writeUTF("")
        }
        assertTrue(runCatching { WatchMovieRecordCodec.decode(bad.toByteArray()) }.exceptionOrNull() is IOException)
        val oversized = ByteArray(WatchMovieRecordCodec.MAX_BYTES + 1)
        assertTrue(runCatching { WatchMovieRecordCodec.decode(oversized) }.exceptionOrNull() is IOException)
    }
}
