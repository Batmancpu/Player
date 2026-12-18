"""Batch 7 production catalogue contracts."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1] / "app/src/main"

class Batch7CatalogueContractTest(unittest.TestCase):
    def test_featured_resume_is_not_limited_to_visible_shelf(self):
        cinema = (ROOT / "java/com/mangoloads/player/ui/cinema/Cinema.kt").read_text()
        self.assertIn("allRecent.take(12)", cinema)
        self.assertIn("allRecent.associate { it.title.key to it.media }", cinema)
        self.assertIn("resume = featuredResume", cinema)
        self.assertIn("coordinates.playbackOrigin()", cinema)

    def test_title_mark_reserves_height_and_uses_identity(self):
        p = (ROOT / "java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt").read_text()
        self.assertIn("remember(title, logoRequest)", p)
        self.assertIn("catalogueArtworkRequest(logo)", p)
        self.assertIn("catalogueTitleMarkHeight(LocalDensity.current.fontScale)", p)
        self.assertIn("onError = { if (attempt == index) index++ }", p)
        self.assertIn("branding == HeroBranding.PRINTED_TITLE", p)
        self.assertIn("branding == HeroBranding.SYSTEM_TITLE || !showLogo || !loaded", p)
        self.assertIn("if (loaded && showLogo && branding == HeroBranding.AUTOMATIC) 1f else 0f", p)
        self.assertIn("logoRequest, if (loaded && showLogo && branding == HeroBranding.AUTOMATIC) title else null", p)
        self.assertIn("isTitleLogoArtwork(decoded.width, decoded.height)", p)

    def test_grid_and_filter_empty_use_actual_results(self):
        c = (ROOT / "java/com/mangoloads/player/ui/cinema/Cinema.kt").read_text()
        self.assertIn("displayed.chunked(catalogueLayout.gridColumns)", c)
        self.assertIn("!filtering && displayed.isEmpty()", c)
        self.assertIn("if (tab == CinemaTab.SEARCH && genre != null) results.filter", c)
        self.assertIn('resolver, onOpen = onRelated)', c)
        self.assertIn("onBrowse = { chooseTab(CinemaTab.MOVIES) }", c)
        self.assertIn("onBrowse = { chooseTab(CinemaTab.SHOWS) }", c)

    def test_original_navigation_symbols_are_valid_vectors(self):
        ns = "{http://schemas.android.com/apk/res/android}"
        for name in ("ic_player_chevron_right", "ic_player_close"):
            vector = ET.parse(ROOT / "res/drawable" / (name + ".xml")).getroot()
            self.assertEqual("vector", vector.tag)
            self.assertEqual("24", vector.get(ns + "viewportWidth"))
            self.assertEqual("24", vector.get(ns + "viewportHeight"))
            self.assertTrue(vector.find("path").get(ns + "pathData"))

if __name__ == "__main__":
    unittest.main()
