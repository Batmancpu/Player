from pathlib import Path
import unittest

UI = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player/ui"

class AdditionalAHeroContract(unittest.TestCase):
    def test_portrait_role_and_decoded_orientation(self):
        cinema = (UI / "cinema/Cinema.kt").read_text()
        home = (UI / "cinema/CinemaPresentation.kt").read_text()
        hero = cinema.split("internal fun rememberHeroArtwork(", 1)[1].split("private fun CinemaArtwork(", 1)[0]
        self.assertIn("findHeroPosterCandidates(title, preferTextless = hasSeparateLogo, heroRole = heroRole)", hero)
        self.assertIn("orderHeroPosters(it, remotePoster, hasSeparateLogo, pinnedPoster, heroRole)", hero)
        self.assertNotIn("listing?.backdrop", hero)
        self.assertIn("rememberHeroArtwork(tree, title, resolver, listing?.poster, logoReady,", home)
        detail = cinema.split("private fun DetailHeader(", 1)[1].split("private fun SeasonSelector(", 1)[0]
        self.assertIn("rememberHeroArtwork(tree, title, resolver, listing?.poster, logoReady,", detail)
        self.assertIn("PortraitHeroRole.HOME, remoteBackdrop = listing?.backdrop", home)
        self.assertIn("PortraitHeroRole.DETAILS, remoteBackdrop = listing?.backdrop", detail)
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
        self.assertIn('createRuntimeShaderEffect(shader, "page")', edge)
        self.assertIn("smoothstep(0.35, 0.94, edge)", edge)
        self.assertIn("t to Color.Black.copy(alpha = 1f - EaseInOut.transform(t))", edge)
        self.assertNotIn("(.6f + .4f * t)", edge)

    def test_staggered_kernel_preserves_color_and_softens_synthetic_stripes(self):
        # CPU reference of the vertical-stripe fixture. It verifies the source coefficients,
        # not GPU rendering, sampling precision, frame times or handset visual acceptance.
        import math
        import re
        edge = (UI / "cinema/CinemaScrollEdge.kt").read_text()
        shader = edge.split("private val spatialBlur", 1)[1]
        offsets = [float(re.search(r"float2 " + name + r" = float2\(r \* ([0-9.]+)", shader).group(1))
                   for name in ("d", "f", "q", "k")]
        center, axial_near, axial_far, diagonal_near, diagonal_far = [
            float(v) for v in re.findall(r"\) \* ([0-9.]+)", shader)]
        self.assertAlmostEqual(center + 4 * (axial_near + axial_far + diagonal_near + diagonal_far), 1.0)
        # Vertical stripes: vertical taps share x; diagonal taps contribute twice per side.
        taps = [(0.0, center + 2 * (axial_near + axial_far))]
        for offset, weight in zip(offsets, (axial_near, axial_far, 2 * diagonal_near, 2 * diagonal_far)):
            taps.extend(((offset, weight), (-offset, weight)))
        def sample(x):
            left = math.floor(x - .5) + .5
            t = x - left
            return (math.floor(left / 6) % 2) * (1 - t) + (math.floor((left + 1) / 6) % 2) * t
        def energy(fraction):
            t = min(1.0, max(0.0, (fraction - .35) / (.94 - .35)))
            radius = 46 * t * t * (3 - 2 * t)
            def filtered(x):
                return sum(weight * sample(x + radius * offset) for offset, weight in taps)
            return sum(abs(filtered(x + .5) - filtered(x - .5)) for x in range(91, 270))
        raw = energy(.20)
        self.assertGreater(raw, 0)
        self.assertAlmostEqual(energy(.35), raw)
        self.assertLess(energy(.82), raw * .70)
        self.assertLess(energy(.94), raw * .70)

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
