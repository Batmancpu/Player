package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import org.junit.Assert.*
import org.junit.Test

class PlaybackTitleScopeTest {
    private fun match(id: String, series: Boolean, episode: Int? = null,
        evidence: WatchMatchEvidence = WatchMatchEvidence.USER_CONFIRMED): WatchPublicMatch =
        WatchPublicMatch(checkNotNull(WatchPublicIdentity.fromMatch(id, series, episode?.let { 1 }, episode)), evidence)

    @Test fun seriesEpisodesShareOneOpaqueScopeButDifferentTitlesAndLibrariesDoNot() {
        val pilot = checkNotNull(PlaybackTitleScope.fromVerifiedMatch("owned-tree-A", match("tt1234567", true, 1)))
        val followUp = PlaybackTitleScope.fromVerifiedMatch("owned-tree-A", match("tt1234567", true, 2))
        assertEquals(pilot, followUp)
        assertNotEquals(pilot, PlaybackTitleScope.fromVerifiedMatch("owned-tree-A", match("tt1234567", false)))
        assertNotEquals(pilot, PlaybackTitleScope.fromVerifiedMatch("owned-tree-A", match("tt7654321", true, 1)))
        assertNotEquals(pilot, PlaybackTitleScope.fromVerifiedMatch("owned-tree-B", match("tt1234567", true, 1)))
        assertTrue(pilot.key.matches(Regex("[0-9a-f]{64}")))
        assertFalse(pilot.toString().contains("tt1234567"))
    }

    @Test fun guessedOrMissingTitleDoesNotCreateAPreferenceKey() {
        assertNull(PlaybackTitleScope.fromVerifiedMatch("owned-tree-A", null))
        assertNull(PlaybackTitleScope.fromVerifiedMatch("", match("tt1234567", false)))
        assertNull(PlaybackTitleScope.fromVerifiedMatch("owned-tree-A",
            match("tt1234567", false, evidence = WatchMatchEvidence.CACHED_CATALOGUE_MATCH)))
        assertNotNull(PlaybackTitleScope.fromVerifiedMatch("owned-tree-A",
            match("tt1234567", false, evidence = WatchMatchEvidence.CACHED_LOCAL_SIDECAR)))
    }
}
