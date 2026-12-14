package com.mangoloads.player.ui.library

import java.util.Locale

/** A reserved, explicit owner-supplied local clip, never a guessed remote trailer. */
internal object LocalTrailerSidecar {
    private const val SUFFIX = ".brr-trailer.mp4"
    private const val MAX_BYTES = 256L * 1024L * 1024L

    fun isReservedName(name: String): Boolean = name.length > SUFFIX.length &&
        !name.startsWith('.') && name.endsWith(SUFFIX, ignoreCase = true)

    fun select(movie: DiscoveredLocalMedia, indexed: List<DiscoveredLocalMedia>): DiscoveredLocalMedia? {
        if (movie.kind != LocalMediaKind.VIDEO || movie.documentId.isBlank() ||
            movie.parentDocumentId.isBlank() || isReservedName(movie.displayName)
        ) return null
        val stem = movie.displayName.substringBeforeLast('.', "").takeIf(String::isNotBlank) ?: return null
        val key = stem.lowercase(Locale.ROOT)
        val expectedName = key + SUFFIX
        val parent = movie.parentDocumentId
        val siblings = indexed.asSequence().filter { it.parentDocumentId == parent }
        // Two different containers with the same stem cannot both own a single trailer.
        val exactMovie = siblings.filter {
            it.kind == LocalMediaKind.VIDEO &&
                it.displayName.substringBeforeLast('.', "").lowercase(Locale.ROOT) == key
        }.take(2).toList().singleOrNull()
        if (exactMovie != movie) return null
        val trailer = siblings.filter {
            it.displayName.equals(expectedName, ignoreCase = true)
        }.take(2).toList().singleOrNull() ?: return null
        return trailer.takeIf {
            it.kind == LocalMediaKind.TRAILER && it.documentId.isNotBlank() && it.documentId != movie.documentId &&
                it.sizeBytes?.let { bytes -> bytes in 1L..MAX_BYTES } == true &&
                it.modifiedAtEpochMs?.let { modified -> modified > 0L } == true
        }
    }
}
