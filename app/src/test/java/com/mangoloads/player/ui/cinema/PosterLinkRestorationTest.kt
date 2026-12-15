package com.mangoloads.player.ui.cinema

import org.junit.Assert.*
import org.junit.Test

class PosterLinkRestorationTest {
    @Test fun repeatedNavigationRestoresExactEdgesAcrossPlayback() {
        val home = CinemaRoute(CinemaTab.HOME, null, false, false, false)
        val a = home.copy(title = "a")
        val b = home.copy(title = "b")
        val first = PosterLink("home:a", home, a)
        val second = PosterLink("related:a:b", a, b)
        val third = PosterLink("related:b:a", b, a)
        val restored = PosterLinkStack.restoreFields(PosterLinkStack().push(first).push(second).push(third).saveFields())
        val (afterThird, returnedThird) = restored.pop(a, b)
        val (afterSecond, returnedSecond) = afterThird.pop(b, a)
        val (_, returnedFirst) = afterSecond.pop(a, home)
        assertEquals(third, returnedThird)
        assertEquals(second, returnedSecond)
        assertEquals(first, returnedFirst)
    }

    @Test fun malformedSavedStackFallsBackWithoutWrongPoster() {
        assertEquals(PosterLinkStack(), PosterLinkStack.restoreFields(listOf("incomplete")))
    }
    @Test fun artworkAnchorAlreadyExistsAtItsExactSourceBeforeTap() {
        val from = CinemaRoute(CinemaTab.MOVIES, null, false, false, false)
        val to = from.copy(title = "movie:sample")
        val poster = "grid:movie:sample"
        val link = PosterLink(poster, from, to)
        val before = posterTransitionAnchor(from, poster, null)
        assertEquals(PosterArtworkAnchor(from.sceneKey, poster), before)
        assertEquals(before, posterTransitionAnchor(from, poster, link))
        assertEquals(before, posterTransitionAnchor(to, "hero:movie:sample", link))
        assertNull(posterTransitionAnchor(to, "hero:movie:sample", null))
        assertNull(posterTransitionAnchor(to, "hero:movie:other", link))
        val home = from.copy(tab = CinemaTab.HOME)
        assertEquals(PosterArtworkAnchor(home.sceneKey, poster), posterTransitionAnchor(home, poster, link))
    }
}
