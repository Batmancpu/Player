package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import org.junit.Assert.*
import org.junit.Test

class WatchPublicMetadataTest {
    @Test fun episodesHaveDistinctKeysAndShareStableSeriesIdentity() {
        val a = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 0, 1))
        val b = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1, 1))
        assertNotEquals(a.key, b.key)
        assertEquals(a.groupKey, b.groupKey)
        assertNotEquals(a.groupKey, WatchPublicIdentity.fromMatch("tt1234567", false)?.groupKey)
        assertNull(WatchPublicIdentity.fromMatch("tt1234567", false, 1, 1))
        assertNull(WatchPublicIdentity.fromMatch("tt1234567", true, 1))
        assertNull(WatchPublicIdentity.fromMatch("tt1234567:1:1", true))
    }

    @Test fun explicitUserEvidenceWinsButConflictingCachesAreNotSilentlyReconciled() {
        fun match(manual: Boolean?) = chooseArchivedPublicMatch(
            false, null, null, "tt1234567", manual, "tt9999999",
        )
        assertEquals(WatchMatchEvidence.USER_CONFIRMED, match(true)?.provenance)
        assertNull(match(false))
        assertNull(match(null))
        assertNull(chooseArchivedPublicMatch(false, null, null, "tt1234567", null, null))
        assertEquals(WatchMatchEvidence.CACHED_CATALOGUE_MATCH,
            chooseArchivedPublicMatch(false, null, null, "tt1234567", false, null)?.provenance)
        assertEquals(WatchMatchEvidence.CACHED_LOCAL_SIDECAR,
            chooseArchivedPublicMatch(true, 1, 1, "tt1234567", false, "tt1234567")?.provenance)
    }

    @Test fun cachedArtworkCannotCarryPathsCredentialsQueryTokensOrExternalHosts() {
        val good = WatchPublicArtwork.fromCachedReference("https://images.metahub.space/poster/medium/tt1234567/img")
        assertEquals(WatchPublicArtworkSource.METAHUB, good?.source)
        for (bad in listOf(
            "content://com.android.externalstorage.documents/tree/private",
            "file:///storage/emulated/0/example.jpg",
            "https://person:password@images.metahub.space/poster/img",
            "https://images.metahub.space/poster/img?token=private",
            "https://images.metahub.space/poster/img#private",
            "https://images.metahub.space.example.invalid/poster/img",
            "https://images.metahub.space:444/poster/img",
            "https://images.metahub.space/poster/private-looking-reference.jpg",
            "https://images.metahub.space/poster/tt1234567/../img",
        )) assertNull(bad, WatchPublicArtwork.fromCachedReference(bad))
    }

    @Test fun aPublicReferenceMustMatchOneUnambiguousTitle() {
        val source = "https://images.metahub.space/poster"
        val id = checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", false))
        assertTrue(checkNotNull(WatchPublicArtwork.fromCachedReference("$source/tt1234567/img")).belongsTo(id))
        assertFalse(checkNotNull(WatchPublicArtwork.fromCachedReference("$source/tt12345678/img")).belongsTo(id))
        assertFalse(checkNotNull(WatchPublicArtwork.fromCachedReference("$source/tt1234567/tt7654321/img")).belongsTo(id))
    }

    @Test fun legacyAndReplacedMovieCachesCannotEnrichTheCurrentArchiveEdition() {
        val original = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 100, 200))
        val replacement = checkNotNull(WatchEditionIdentity.fromVerifiedDocument("tree", "doc", 100, 201))
        fun snapshot(binding: String?, current: WatchEditionIdentity, manual: Boolean?) =
            revisionBoundMovieWatchMetadata(
                current, binding, "tt1234567", manual, "https://images.metahub.space/poster/tt1234567/img",
                "file:///tmp/private", "",
            )
        assertNull(snapshot(null, original, true))
        assertNull(snapshot(original.cacheBindingToken(), replacement, true))
        assertNull(snapshot(original.cacheBindingToken(), original, null))
        val valid = checkNotNull(snapshot(original.cacheBindingToken(), original, true))
        assertEquals(WatchMatchEvidence.USER_CONFIRMED, valid.match.provenance)
        assertEquals(WatchPublicArtworkSource.METAHUB, valid.poster?.source)
        assertNull(valid.backdrop)
    }

}
