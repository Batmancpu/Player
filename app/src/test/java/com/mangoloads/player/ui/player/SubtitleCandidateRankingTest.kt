package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleCandidateRankingTest {
    private val film = WatchPublicIdentity.fromMatch("tt1234567", false)!!
    private val series = WatchPublicIdentity.fromMatch("tt1234567", true)!!
    private val episode1 = WatchPublicIdentity.fromMatch("tt1234567", true, 1, 1)!!
    private val episode2 = WatchPublicIdentity.fromMatch("tt1234567", true, 1, 2)!!
    private fun candidate(id: String) = SubtitleCandidate(
        SubtitleSource.OPEN_SUBTITLES, id, film, "en",
        SubtitleReleaseAgreement.UNKNOWN, null, null, null,
    )

    @Test fun requiresAnExactMovieOrEpisodeTargetAndAnEnglishCaption() {
        assertNull(EnglishSubtitleSearch.forExactMatch(series))
        val search = EnglishSubtitleSearch.forExactMatch(episode1)!!
        assertEquals("en", search.language)
        val output = SubtitleCandidateRanking.rank(search, null, listOf(
            candidate("wrong-film"), candidate("wrong-episode").copy(identity = episode2),
            candidate("wrong-language").copy(identity = episode1, language = "fr"),
            candidate("right").copy(identity = episode1, language = "EN-gb"),
        ))
        assertEquals(listOf("right"), output.map { it.assetId })
    }

    @Test fun exactReleaseAndNearRuntimeOutrankPopularityAndConflictsNeverWin() {
        val search = EnglishSubtitleSearch.forExactMatch(film)!!
        val output = SubtitleCandidateRanking.rank(search, 6_000_000L, listOf(
            candidate("popular").copy(trustedRatingPercent = 100, downloads = 1_000_000),
            candidate("exact").copy(release = SubtitleReleaseAgreement.EXACT),
            candidate("near").copy(reportedMediaRuntimeMs = 6_005_000),
            candidate("wrong-release").copy(release = SubtitleReleaseAgreement.CONFLICT, downloads = 10_000_000),
            candidate("wrong-runtime").copy(release = SubtitleReleaseAgreement.EXACT, reportedMediaRuntimeMs = 3_600_000),
        ))
        assertEquals(listOf("exact", "near", "popular"), output.map { it.assetId })
    }

    @Test fun stableDedupAndCapsNeverUseAnAssetPathOrAcrossProviderIdentity() {
        val search = EnglishSubtitleSearch.forExactMatch(film)!!
        val a = candidate("2")
        val b = candidate("1")
        val c = b.copy(source = SubtitleSource.SUB_DL)
        val values = listOf(c, a, a, b, candidate("files/unsafe.srt"))
        val want = listOf(b, a, c)
        assertEquals(want, SubtitleCandidateRanking.rank(search, null, values))
        assertEquals(want, SubtitleCandidateRanking.rank(search, null, values.reversed()))
        assertEquals(12, SubtitleCandidateRanking.rank(search, null, (1..150).map { candidate("id_$it") }).size)
        assertTrue(SubtitleCandidateRanking.rank(search, null, List(251) { a }).isEmpty())
    }
}
