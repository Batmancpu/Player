from pathlib import Path
import unittest

UI = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player/ui"

class AdditionalAHeroContract(unittest.TestCase):
    def test_portrait_role_and_decoded_orientation(self):
        cinema = (UI / "cinema/Cinema.kt").read_text()
        home = (UI / "cinema/CinemaPresentation.kt").read_text()
        hero = cinema.split("internal fun rememberHeroArtwork(", 1)[1].split("private fun CinemaArtwork(", 1)[0]
        self.assertIn("findHeroPosterCandidates(title)", hero)
        self.assertIn("listing?.poster", hero)
        self.assertNotIn("listing?.backdrop", hero)
        self.assertIn("rememberHeroArtwork(tree, title, resolver)", home)
        detail = cinema.split("private fun DetailHeader(", 1)[1].split("private fun SeasonSelector(", 1)[0]
        self.assertIn("rememberHeroArtwork(tree, title, resolver)", detail)
        self.assertIn("isPortraitArtwork(decoded.width, decoded.height)", cinema)
        self.assertNotIn("ContentScale.FillBounds", cinema + home)
        self.assertIn("rememberCinemaArtwork(tree, entry.title, resolver, wide = true)", cinema)

    def test_background_and_foreground_separation(self):
        cinema = (UI / "cinema/Cinema.kt").read_text()
        home = (UI / "cinema/CinemaPresentation.kt").read_text()
        background = (UI / "cinema/CinemaHeroBackground.kt").read_text()
        edge = (UI / "cinema/CinemaScrollEdge.kt").read_text()
        for section in (home.split("internal fun FeaturedPager(", 1)[1].split("internal fun CinemaTitleMark(", 1)[0],
                        cinema.split("private fun DetailHeader(", 1)[1].split("private fun SeasonSelector(", 1)[0]):
            self.assertLess(section.index("CinemaHeroBackground("), section.index("cinemaArtworkRunout("))
            self.assertLess(section.index("CinemaHeroArtwork("), section.index("Column("))
            self.assertIn("resolvedArtwork", section)
        self.assertIn("artwork: @Composable BoxScope.() -> Unit", background)
        self.assertIn("!LocalPlayerAppearance.current.reduceBlur", background)
        self.assertIn('createRuntimeShaderEffect(shader, "page")', edge)
        self.assertIn("smoothstep(0.35, 0.94, edge)", edge)
        self.assertIn("t to Color.Black.copy(alpha = 1f - EaseInOut.transform(t))", edge)
        self.assertNotIn("(.6f + .4f * t)", edge)

    def test_bounded_read_only_header_probes(self):
        source = (UI / "library/LocalArtworkResolver.kt").read_text()
        hero = source.split("suspend fun findHeroPosterCandidates(", 1)[1].split("private suspend fun find(", 1)[0]
        for token in ("Dispatchers.IO", "persistedUriPermissions", "MAX_HERO_POSTER_PROBES",
                      "MAX_HERO_POSTER_DIRECTORIES", "LocalArtworkMatcher.ranked",
                      "inJustDecodeBounds = true", "isChild(parent, uri)", "isChild(rootUri, uri)"):
            self.assertIn(token, hero)
        self.assertNotIn("openOutputStream", hero)

if __name__ == "__main__":
    unittest.main()
