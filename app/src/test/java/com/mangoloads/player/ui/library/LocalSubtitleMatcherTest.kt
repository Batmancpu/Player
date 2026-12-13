package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalSubtitleMatcherTest {
    private fun video(id: String, name: String, parent: String = "opaque-parent-A") =
        DiscoveredLocalMedia(id, name, LocalMediaKind.VIDEO, parent)

    private fun subtitle(id: String, name: String, parent: String = "opaque-parent-A") =
        DiscoveredLocalMedia(id, name, LocalMediaKind.SUBTITLE, parent)

    @Test
    fun matchesExactAndLanguageForcedNamesOnlyInSameImmediateParent() {
        val film = video("v1", "The.Movie.2020.mkv")
        val files = listOf(
            subtitle("exact", "The.Movie.2020.srt"),
            subtitle("localized", "The.Movie.2020.en.forced.srt"),
            subtitle("region", "The.Movie.2020.pt-BR.vtt"),
            subtitle("wrong-parent", "The.Movie.2020.srt", "opaque-parent-B"),
            subtitle("near-name", "The.Movie.2020.extra.srt"),
            subtitle("unsupported", "The.Movie.2020.sub"),
            video("other-video", "The.Movie.2020.mp4"),
        )

        assertEquals(
            listOf("localized", "region", "exact"),
            LocalSubtitleMatcher.forVideo(film, files).map { it.documentId },
        )
    }

    @Test
    fun doesNotGuessParentFromDisplayNameOrDocumentId() {
        val noParent = video("folder/Film.mkv", "Film.mkv", "")
        val candidates = listOf(subtitle("folder/Film.srt", "Film.srt", ""))

        assertTrue(LocalSubtitleMatcher.forVideo(noParent, candidates).isEmpty())
    }

    @Test
    fun simpleMovieStemSurvivesLanguageSuffixRemoval() {
        val film = video("movie", "Film.mp4")
        val caption = subtitle("caption", "Film.en.srt")

        assertEquals(listOf("caption"), LocalSubtitleMatcher.forVideo(film, listOf(caption)).map { it.documentId })
    }

    @Test
    fun matchesEachIndexedVideoContainerAgainstLocalSidecars() {
        for (extension in LocalMediaFileTypes.videoExtensions) {
            val video = video("video-$extension", "Aurora.2022.$extension")
            val sidecar = subtitle("subtitle-$extension", "Aurora.2022.en.SRT")
            assertEquals(
                "Container $extension must match a playable same-parent sidecar",
                listOf(sidecar.documentId),
                LocalSubtitleMatcher.forVideo(video, listOf(sidecar)).map { it.documentId },
            )
        }
    }

    @Test
    fun onlyUnambiguousMatchingEnglishSidecarsGetADefaultLanguage() {
        val film = "A Film.2026.mkv"
        assertEquals("en", LocalSubtitleMatcher.verifiedEnglishLanguage(film, "A Film.2026.EN-in.srt"))
        assertEquals("en", LocalSubtitleMatcher.verifiedEnglishLanguage(film, "A Film.2026.eng.SDH.vtt"))
        for (name in listOf("A Film.2026.srt", "A Film.2026.en.forced.srt", "A Film.2026.en.es.srt",
            "A Film.2026.en-junk.srt", "A Film.2026.fr.vtt", "Another.Film.en.srt", "A Film.2026.en.exe")) {
            assertNull(name, LocalSubtitleMatcher.verifiedEnglishLanguage(film, name))
        }
    }

    @Test
    fun capsSubtitleCandidates() {
        val film = video("movie", "Film.mp4")
        val candidates = (1..12).map { subtitle("s$it", "Film.en.srt") }

        assertEquals(8, LocalSubtitleMatcher.forVideo(film, candidates, maxResults = 8).size)
    }
}
