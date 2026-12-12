package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import org.junit.Assert.*
import org.junit.Test

class CompletedIndexObservationTest {
    private val movie = DiscoveredLocalMedia(
        "movie", "Fixture.mp4", LocalMediaKind.VIDEO, sizeBytes = 1_020, modifiedAtEpochMs = 200L,
    )

    @Test fun usesOnlyGenuineQualifiedVideoRevisionsAndNeverNamesThemInTheArchive() {
        val result = completeObservedEditions("scope", listOf(
            movie, DiscoveredLocalMedia("sub", "Fixture.srt", LocalMediaKind.SUBTITLE),
        ))
        assertEquals(listOf(WatchEditionIdentity.fromVerifiedDocument("scope", "movie", 1_020L, 200L)), result)
    }

    @Test fun defersEntireObservationWhenAnyVideoLacksStableRevision() {
        assertNull(completeObservedEditions("scope", listOf(movie, movie.copy(documentId = "other", sizeBytes = null))))
        assertNull(completeObservedEditions("scope", listOf(movie.copy(modifiedAtEpochMs = null))))
        assertEquals(emptyList<WatchEditionIdentity>(), completeObservedEditions("scope", emptyList()))
    }
}
