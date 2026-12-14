package com.mangoloads.player.ui.cinema

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CinemaPosterTransitionTest {
    private val home = CinemaRoute(CinemaTab.HOME, null, false, false, false)
    private val movies = home.copy(tab = CinemaTab.MOVIES)
    private val a = home.copy(title = "A")
    private val b = home.copy(title = "B")
    private val root = PosterLink("home-movies:A", home, a)
    private val ab = PosterLink("related:A:B", a, b)
    private val ba = PosterLink("related:B:A", b, a)

    @Test fun sceneKeysSeparateOverlappingDetailsFromBrowseAndKeepTheSameTabState() {
        val details = movies.copy(title = "A")
        assertEquals("MOVIES", movies.sceneKey)
        assertEquals("title:A", details.sceneKey)
        assertFalse(movies.sceneKey == details.sceneKey)
        assertEquals(details.sceneKey, details.copy(tab = CinemaTab.SEARCH).sceneKey)
        assertEquals("files", details.copy(files = true, settings = true).sceneKey)
        assertEquals("settings", details.copy(settings = true).sceneKey)
        assertEquals("settings:appearance", details.copy(settings = true, appearance = true).sceneKey)
    }

    @Test fun repeatedTitleVisitsUnwindToTheirOwnSourceOccurrence() {
        val stack = PosterLinkStack().push(root).push(ab).push(ba)
        val (s2, l3) = stack.pop(a, b)
        assertEquals(ba, l3)
        val (s1, l2) = s2.pop(b, a)
        assertEquals(ab, l2)
        val (s0, l1) = s1.pop(a, home)
        assertEquals(root, l1)
        assertNull(s0.pop(a, home).second)
    }

    @Test fun sharedArtworkMatchesBothExactRouteAndOccurrence() {
        assertTrue(root.connects(home, a))
        assertTrue(root.connects(a, home))
        assertFalse(root.connects(movies, a))
        assertTrue(root.matchesArtwork(home, "home-movies:A"))
        assertFalse(root.matchesArtwork(home, "featured:A"))
        assertFalse(root.matchesArtwork(movies, "home-movies:A"))
        assertTrue(root.matchesArtwork(a, "hero:A"))
        assertFalse(root.matchesArtwork(a.copy(tab = CinemaTab.SEARCH), "hero:A"))
    }

    @Test fun mismatchedOrRecreatedHistoryFallsBackAndNewRootResetsStack() {
        val stack = PosterLinkStack().push(root).push(ab).push(ba)
        assertNull(stack.pop(a, home).second)
        assertNull(PosterLinkStack().pop(a, home).second)
        val files = home.copy(files = true)
        val fileLink = PosterLink("files:A", files, a)
        assertEquals(fileLink, stack.push(fileLink).pop(a, files).second)
        assertNull(stack.push(fileLink).pop(a, home).second)
    }
}
