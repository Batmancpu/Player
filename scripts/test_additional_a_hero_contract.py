from pathlib import Path
import unittest

UI = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player/ui"

class AdditionalAHeroContract(unittest.TestCase):
    def test_portrait_role_and_decoded_orientation(self):
        cinema = (UI / "cinema/Cinema.kt").read_text()
        home = (UI / "cinema/CinemaPresentation.kt").read_text()
        hero = cinema.split("internal fun rememberHeroArtwork(", 1)[1].split("private fun CinemaArtwork(", 1)[0]
        self.assertIn("findHeroPosterCandidates(title, preferTextless = hasSeparateLogo, heroRole = heroRole)", hero)
        self.assertIn("orderHeroPosters(it, approvedCatalogueArtwork(remotePoster), hasSeparateLogo, pinnedPoster, heroRole)", hero)
        self.assertIn("approvedCatalogueArtwork(remoteBackdrop)", hero)
        self.assertNotIn("listing?.backdrop", hero)
        self.assertIn("upgradeMetaHubPosterUrl(", home)
        self.assertIn("rememberHeroArtwork(tree, title, resolver, heroPosterUrl,", home)
        detail = cinema.split("private fun DetailHeader(", 1)[1].split("private fun SeasonSelector(", 1)[0]
        self.assertIn("rememberHeroArtwork(tree, title, resolver, upgradeMetaHubPosterUrl(", detail)
        self.assertIn("PortraitHeroRole.HOME, remoteBackdrop = addonMeta?.backdropUrl ?: listing?.backdrop", home)
        self.assertIn("PortraitHeroRole.DETAILS, remoteBackdrop = addonMeta?.backdropUrl ?: listing?.backdrop", detail)
        self.assertIn("HeroLandscapeArtwork(path)", hero)
        self.assertIn("if (wideFallback) ContentScale.Fit else ContentScale.Crop", cinema)
        self.assertIn("val wideEnough = decoded.width > decoded.height", cinema)
        for surface in (home, detail):
            self.assertIn("rememberTitleLogoCandidates(title, resolver, listing?.logo)", surface)
            self.assertIn("CinemaTitleMark(title.title, logoCandidates, showLogo = separateLogoAllowed,", surface)
            self.assertIn("branding = heroPresentation.branding", surface)
            self.assertIn("heroPresentation.crop", surface)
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
        self.assertIn("val appearance = LocalPlayerAppearance.current", background)
        self.assertIn("!appearance.reduceBlur", background)
        self.assertIn("cinemaCanvasColor(appearance.amoledBackgrounds)", background)
        self.assertIn("1f to canvas", background)
        self.assertIn(".heightIn(min = height).reserveArtworkPull(pull)", home)
        self.assertNotIn(".zoomArtworkOnPull(pull)", home)
        self.assertNotIn("0f to Color.Black.copy(alpha", background)
        self.assertIn("RenderEffect.createBlurEffect", edge)
        self.assertIn("Shader.TileMode.CLAMP", edge)
        self.assertIn("source.record", edge)
        self.assertIn("progressiveBlurBackdrop(", edge)
        self.assertNotIn("(.6f + .4f * t)", edge)

    def test_platform_blur_has_two_feathered_levels(self):
        edge = (UI / "cinema/CinemaScrollEdge.kt").read_text()
        self.assertIn("8.dp.toPx(), 16.dp.toPx()", edge)
        self.assertIn("overlay(soft, .35f, .68f)", edge)
        self.assertIn("overlay(softer, .68f, .98f)", edge)
        self.assertIn("blendMode = BlendMode.DstIn", edge)
        # Normalized Gaussian reference preserves a flat field and suppresses stripes.
        import math
        weights = [math.exp(-x*x / 8) for x in range(-8, 9)]
        weights = [w / sum(weights) for w in weights]
        self.assertAlmostEqual(sum(weights), 1)
        filtered = sum(w * (x % 2) for x, w in zip(range(-8, 9), weights))
        self.assertLess(abs(filtered - .5), .001)

    def test_title_reveal_does_not_gate_play_or_recompose_the_scan_label(self):
        cinema = (UI / "cinema/Cinema.kt").read_text()
        detail = cinema.split("private fun DetailHeader(", 1)[1].split("private fun SeasonSelector(", 1)[0]
        self.assertNotIn("delayMillis", detail)
        self.assertIn("LaunchedEffect(reveal, reduceMotion)", detail)
        self.assertIn("if (reduceMotion) 1f else reveal.value", detail)
        self.assertIn(".heightIn(min = 600.dp).reserveArtworkPull(pull)", detail)
        self.assertNotIn(".graphicsLayer { translationY = pull() }", detail)
        self.assertLess(detail.index("alpha = .58f"), detail.index("CinemaTitleMark("))
        self.assertLess(detail.index("Text(title.caption()"), detail.index("Button("))
        presentation = (UI / "cinema/CinemaPresentation.kt").read_text()
        scan = presentation.split("internal fun ScanIndicator(", 1)[1].split("internal class CinemaProfile", 1)[0]
        self.assertIn("tween(1_250", scan)
        self.assertLess(scan.index("Canvas("), scan.index("phase?.value"))
        self.assertIn("!LocalReduceMotion.current", scan)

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
