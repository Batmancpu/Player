package com.mangoloads.player.ui.library

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Test

class HeroArtworkPolicyAndroidTest {
    @Test fun portraitTaggedSidecarLeadsOnlyWithTheIndependentTitleMark() {
        val standard = LocalHeroPosterCandidate(Uri.parse("content://fixture/standard"), 720, 1080)
        val tagged = LocalHeroPosterCandidate(Uri.parse("content://fixture/tagged"), 360, 540, textless = true)
        val wide = LocalHeroPosterCandidate(Uri.parse("content://fixture/wide"), 1080, 720, textless = true)
        val small = LocalHeroPosterCandidate(Uri.parse("content://fixture/small"), 240, 360)
        val remote = "https://example.invalid/ordinary-poster.jpg"
        val local = listOf(wide, small, standard, tagged, tagged)

        assertEquals(listOf(tagged.uri, standard.uri, remote, small.uri), orderHeroPosters(local, remote, true))
        assertEquals(listOf(standard.uri, remote, small.uri), orderHeroPosters(local, remote, false))
        assertEquals(listOf(tagged.uri, standard.uri, small.uri), orderHeroPosters(local, "", true))
    }
    @Test fun largeExplicitPortraitsStayInTheirRoleAndPinnedArtworkIsRespected() {
        val home = LocalHeroPosterCandidate(Uri.parse("content://fixture/home"), 800, 1320, dedicatedRole = PortraitHeroRole.HOME)
        val details = LocalHeroPosterCandidate(Uri.parse("content://fixture/details"), 960, 1400, dedicatedRole = PortraitHeroRole.DETAILS)
        val pinned = LocalHeroPosterCandidate(Uri.parse("content://fixture/pinned"), 180, 270)
        val ordinary = LocalHeroPosterCandidate(Uri.parse("content://fixture/ordinary"), 620, 930)
        val local = listOf(details, ordinary, pinned, home)
        assertEquals(listOf(home.uri, ordinary.uri, pinned.uri),
            orderHeroPosters(local, null, false, role = PortraitHeroRole.HOME))
        assertEquals(listOf(pinned.uri, details.uri, ordinary.uri),
            orderHeroPosters(local, null, false, localPosterToken(pinned.uri), PortraitHeroRole.DETAILS))
    }
}
