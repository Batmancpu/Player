package com.mangoloads.player.ui.library

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class LocalTrailerSidecarTest {
    private val movie = DiscoveredLocalMedia("movie", "Example.4K.mkv", LocalMediaKind.VIDEO, "parent", 50_000L, 21L)
    private val trailer = DiscoveredLocalMedia("clip", "Example.4K.brr-trailer.mp4", LocalMediaKind.TRAILER, "parent", 4_000L, 26L)

    @Test fun choosesOnlyTheExactCommittedEditionAndSameParent() {
        assertEquals(trailer, LocalTrailerSidecar.select(movie, listOf(movie, trailer)))
        assertNull(LocalTrailerSidecar.select(movie.copy(modifiedAtEpochMs = 22L), listOf(movie, trailer)))
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer.copy(parentDocumentId = "other"))))
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer.copy(displayName = "Example.brr-trailer.mp4"))))
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer.copy(documentId = "movie"))))
    }

    @Test fun refusesDuplicatesAndInvalidOrUnknownRevisions() {
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer, trailer.copy(documentId = "double", displayName = trailer.displayName.uppercase()))))
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer, movie.copy(documentId = "mp4", displayName = "Example.4K.mp4"))))
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer.copy(sizeBytes = null))))
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer.copy(sizeBytes = 0L))))
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer.copy(sizeBytes = 256L * 1024 * 1024 + 1))))
        assertNull(LocalTrailerSidecar.select(movie, listOf(movie, trailer.copy(modifiedAtEpochMs = null))))
    }

    @Test fun scannerSeparatesOptedInClipsFromLocalMoviesAndRejectsTheWrongMime() = runBlocking {
        val entries = listOf(
            TreeEntry("movie", movie.displayName, "video/x-matroska", false, 50_000L, 21L),
            TreeEntry("clip", trailer.displayName, "video/mp4", false, 4_000L, 26L),
            TreeEntry("bad", "Other.brr-trailer.mp4", "text/html", false, 4_000L, 27L),
            TreeEntry("normal", "Actual Trailer.mp4", "video/mp4", false, 4_000L, 28L),
        )
        val scanner = MediaTreeScanner({ TreeListing(entries) }, { _, _ -> true })
        val indexed = scanner.scan("parent")
        assertEquals(listOf(movie, trailer, DiscoveredLocalMedia("normal", "Actual Trailer.mp4", LocalMediaKind.VIDEO, "parent", 4_000L, 28L)), indexed)
        assertEquals(trailer, LocalTrailerSidecar.select(movie, indexed))
        assertEquals(setOf("movie", "normal"), LocalCatalogue.build(indexed).flatMap { it.files }.map { it.documentId }.toSet())
    }
}
