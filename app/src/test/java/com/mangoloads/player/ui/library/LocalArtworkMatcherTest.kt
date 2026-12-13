package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalArtworkMatcherTest {
    @Test fun prefersExactAdjacentArtworkOverGenericCover() {
        val title = movie("Example Film", 2020, "Example.Film.2020.mkv")
        val candidates = listOf(
            image("poster.jpg"),
            image("Example.Film.2020-poster.png"),
            image("Example.Film.2020.webp"),
        )
        assertEquals("art-Example.Film.2020", LocalArtworkMatcher.choose(title, title.files.single(), candidates))
    }

    @Test fun backdropRequiresAnExplicitWideArtNameAndPrefersExactTitle() {
        val title = movie("Example Film", 2020, "Example.Film.2020.mkv")
        val candidates = listOf(
            image("poster.jpg"),
            image("Another Film-fanart.jpg"),
            image("Example.Film.2020-backdrop.webp"),
            image("fanart.jpg"),
        )
        assertEquals(
            "art-Example.Film.2020-backdrop",
            LocalArtworkMatcher.choose(title, title.files.single(), candidates, LocalArtworkRole.BACKDROP),
        )
        assertNull(LocalArtworkMatcher.choose(title, title.files.single(), listOf(image("poster.jpg")), LocalArtworkRole.BACKDROP))
    }

    @Test fun genericBackdropIsOnlySafeForAnUnambiguousSingleMovieFolder() {
        val oneMovie = movie("Solo Film", 2021, "Solo.Film.2021.mkv")
        assertEquals(
            "art-fanart",
            LocalArtworkMatcher.choose(
                oneMovie, oneMovie.files.single(),
                listOf(videoCandidate(oneMovie.files.single()), image("fanart.jpg")),
                LocalArtworkRole.BACKDROP,
            ),
        )
        val pair = LocalTitle("pair", "Collection", null, false, listOf(video("One.mkv"), video("Two.mkv")))
        assertNull(
            LocalArtworkMatcher.choose(
                pair, pair.files.first(),
                pair.files.map(::videoCandidate) + image("fanart.jpg"),
                LocalArtworkRole.BACKDROP,
            ),
        )
    }

    @Test fun doesNotApplyAnAmbiguousGenericPosterToMultipleMovies() {
        val title = LocalTitle(
            "pair", "Collection", null, false,
            listOf(video("One.mkv"), video("Two.mkv")),
        )
        val siblings = title.files.map(::videoCandidate) + listOf(image("poster.jpg"), image("cover.png"))
        assertNull(LocalArtworkMatcher.choose(title, title.files.first(), siblings))
    }

    @Test fun seriesCanUseOneFolderPosterAndImageMustBeSupported() {
        val episode = video("Example.Show.S01E01.mkv")
        val title = LocalTitle("series:example", "Example Show", null, true, listOf(episode))
        assertEquals("art-poster", LocalArtworkMatcher.choose(title, episode, listOf(videoCandidate(episode), image("poster.jpg"))))
        assertNull(LocalArtworkMatcher.choose(title, episode, listOf(image("poster.svg"))))
    }

    @Test fun seriesDoesNotInheritGenericArtFromAnotherShowInSharedFolder() {
        val episode = video("Example.Show.S01E01.mkv")
        val otherShow = videoCandidate(video("Another.Show.S01E01.mkv"))
        val title = LocalTitle("series:example", "Example Show", null, true, listOf(episode))
        assertNull(LocalArtworkMatcher.choose(title, episode, listOf(otherShow, image("poster.jpg"))))
    }

    @Test fun seriesDoesNotUseGenericBackdropWhenSiblingEpisodesCannotBeIdentified() {
        val episode = video("Example.Show.S01E01.mkv")
        val title = LocalTitle("series:example", "Example Show", null, true, listOf(episode))
        assertNull(
            LocalArtworkMatcher.choose(
                title, episode,
                listOf(videoCandidate(video("unrecognized-video.mp4")), image("fanart.jpg")),
                LocalArtworkRole.BACKDROP,
            ),
        )
    }

    @Test fun heroCanTryOtherExactlyAssociatedPosterCandidates() {
        val title = movie("Example Film", 2020, "Example.Film.2020.mkv")
        val candidates = listOf(image("poster.jpg"), image("Example.Film.2020-poster.png"),
            image("Example.Film.2020.webp"), image("Example.Film.2020-fanart.jpg"),
            image("Another.Film-poster.png"), videoCandidate(title.files.single()))
        assertEquals(listOf("art-Example.Film.2020", "art-Example.Film.2020-poster", "art-poster"),
            LocalArtworkMatcher.ranked(title, title.files.single(), candidates).map { it.documentId })
    }

    @Test fun onlyHeroWithIndependentMarkPrefersAnExplicitExactTextlessSidecar() {
        val title = movie("Example Film", 2020, "Example.Film.2020.mkv")
        val video = title.files.single()
        val sidecars = listOf(image("Example.Film.2020-poster.png"), image("Example.Film.2020-poster-textless.png"),
            image("Example.Film.2018-textless-poster.jpg"), image("poster-textless.png"), image("Example.Film.2020-textless-poster.svg"),
            image("Another Film-textless-poster.png"), videoCandidate(video))
        assertEquals(listOf("art-Example.Film.2020-poster"), LocalArtworkMatcher.ranked(title, video, sidecars).map { it.documentId })
        assertEquals(listOf("art-Example.Film.2020-poster-textless", "art-Example.Film.2020-poster"),
            LocalArtworkMatcher.ranked(title, video, sidecars, preferTextlessHero = true).map { it.documentId })
        assertNull(LocalArtworkMatcher.choose(title, video, sidecars, LocalArtworkRole.BACKDROP))
    }

    @Test fun explicitHeroTagPreservesTitlePunctuationAndYearWithoutMatchingAPartialTitle() {
        val title = movie("Dr. Example", 2020, "Dr.Example.2020.Edition.mkv")
        val video = title.files.single()
        val candidates = listOf(image("Dr.-poster-textless.png"), image("Dr. Example 2018-poster-textless.png"),
            image("Dr. Example 2020-poster-textless.png"), videoCandidate(video))
        assertEquals(listOf("art-Dr. Example 2020-poster-textless"),
            LocalArtworkMatcher.ranked(title, video, candidates, preferTextlessHero = true).map { it.documentId })
    }

    @Test fun independentLogoRequiresExactExplicitTitleNotGenericOrEpisodeLogo() {
        val movie = movie("Example Film", 2020, "Example.Film.2020.mkv")
        val clip = movie.files.single()
        val candidates = listOf(image("Example.Film.2020-clearlogo.png"),
            image("Example.Film.2020-logo.webp"), image("Example.Film.2018-logo.png"),
            image("Example.Film.2020.png"), image("Example.Film.2020-poster.png"),
            image("Example.Film.2020-logo.svg"), image("logo.png"))
        assertEquals(listOf("art-Example.Film.2020-clearlogo", "art-Example.Film.2020-logo"),
            LocalArtworkMatcher.ranked(movie, clip, candidates, LocalArtworkRole.LOGO).map { it.documentId })
        val episode = video("North.Star.S02E01.mp4")
        val show = LocalTitle("north", "North Star", null, true, listOf(episode))
        assertEquals(listOf("art-North.Star-clear-logo"), LocalArtworkMatcher.ranked(show, episode,
            listOf(image("North.Star-clear-logo.png"), image("North.Star.S02E01-logo.png"), image("logo.png")),
            LocalArtworkRole.LOGO).map { it.documentId })
    }

    @Test fun logoGeometryRejectsPortraitUnknownAndExtremeDimensions() {
        assertEquals(true, isTitleLogoArtwork(600, 240))
        assertEquals(false, isTitleLogoArtwork(480, 720))
        assertEquals(false, isTitleLogoArtwork(640, 640))
        assertEquals(false, isTitleLogoArtwork(12_000, 2_000))
        assertEquals(false, isTitleLogoArtwork(640, 0))
    }

    @Test fun portraitHeroAcceptsTheatricalAndTallPostersButNotLandscapeOrUnknown() {
        assertEquals(2, heroPosterQuality(1000, 1500))
        assertEquals(2, heroPosterQuality(1080, 1920))
        assertEquals(1, heroPosterQuality(240, 360))
        assertEquals(0, heroPosterQuality(1920, 1080))
        assertEquals(0, heroPosterQuality(480, 480))
        assertEquals(0, heroPosterQuality(-1, -1))
        assertEquals(0, heroPosterQuality(0, 1000))
    }

    private fun movie(title: String, year: Int, name: String) = LocalTitle(
        key = "movie", title = title, year = year, isSeries = false, files = listOf(video(name)),
    )

    private fun video(name: String) = DiscoveredLocalMedia(name, name, LocalMediaKind.VIDEO, "parent")

    private fun image(name: String) = LocalArtworkCandidate(
        documentId = "art-${name.substringBeforeLast('.')}", displayName = name, mimeType = "image/${name.substringAfterLast('.')}"
            .replace("jpg", "jpeg"),
    )

    private fun videoCandidate(media: DiscoveredLocalMedia) = LocalArtworkCandidate(
        documentId = media.documentId,
        displayName = media.displayName,
        mimeType = "video/x-matroska",
    )
}
