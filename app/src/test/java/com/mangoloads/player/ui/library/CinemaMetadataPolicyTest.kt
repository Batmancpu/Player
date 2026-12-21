package com.mangoloads.player.ui.library

import org.junit.Assert.*
import org.junit.Test

class CinemaMetadataPolicyTest {
    @Test fun approvedHostsOnly() {
        assertNotNull(approvedCatalogueArtwork("https://images.metahub.space/poster/a.jpg"))
        assertNull(approvedCatalogueArtwork("https://images.cinemeta.strem.io/logo.png"))
        assertNotNull(approvedCatalogueArtwork("https://images.cinemeta.strem.io/logo.png", true))
        for (url in listOf("http://images.metahub.space/a", "https://images.metahub.space.evil/a",
            "https://user@images.metahub.space/a", "https://images.metahub.space:8443/a",
            "https://images.metahub.space/a#fragment", "file:///private/a")) {
            assertNull(url, approvedCatalogueArtwork(url, true))
        }
    }
    @Test fun artworkMustMatchTheConfirmedIdentity() {
        val good = "https://images.metahub.space/poster/medium/tt0123456/img"
        assertEquals(good, boundCatalogueArtwork(good, "tt0123456"))
        assertNull(boundCatalogueArtwork(good, "tt7654321"))
        assertNull(boundCatalogueArtwork(good, null))
        assertNull(boundCatalogueArtwork(good + "?token=private", "tt0123456"))
        assertNull(boundCatalogueArtwork(good.replace("/img", "/../img"), "tt0123456"))
    }
    @Test fun absentFactsAndLocalVariants() {
        assertTrue(cinemaMetadata(null, null).genres.isEmpty())
        assertNull(cinemaMetadata(null, null).score)
        val unknown = LocalTrackFacts(null, emptyList(), emptyList(), false)
        assertTrue(editionTrackSummary(unknown).isEmpty())
        assertEquals(listOf("Audio: English", "No local subtitles detected"),
            editionTrackSummary(unknown.copy(audio = listOf("English"), complete = true)))
        assertEquals("Film Extended 2160p", localEditionLabel("Film.Extended.2160p.mkv"))
    }
}
