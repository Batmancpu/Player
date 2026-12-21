"""Batch 8 presentation contracts; no device acceptance inferred."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player"

class Batch8PresentationContractTest(unittest.TestCase):
    def test_local_facts_and_external_trailers_are_distinct(self):
        c = (ROOT / "ui/cinema/Cinema.kt").read_text()
        self.assertIn('DetailFact("Local file run time", localRuntimeLabel', c)
        self.assertIn('DetailFact("Listed run time"', c)
        self.assertIn("OnlinePreviewAction(it, title.isSeries", c)
        self.assertNotIn("Uri.parse(trailer.url)", c)
        self.assertNotIn('appendQueryParameter("search_query", "${title.title}', c)
        self.assertIn("No local trailer is available.", c)
        self.assertIn("onPlayFromControl(playFile, image, coordinates.playbackOrigin())", c)
        self.assertIn("onPlayFromControl(it, localFrame, episodeCoordinates.playbackOrigin())", c)

    def test_synopsis_and_hidden_titles_have_explicit_controls(self):
        c = (ROOT / "ui/cinema/Cinema.kt").read_text()
        detail = (ROOT / "ui/cinema/DetailText.kt").read_text()
        self.assertIn("measurer.measure", detail)
        self.assertIn("hasVisualOverflow", detail)
        self.assertIn("ExpandableSynopsis", c)
        self.assertIn("clickable(role = Role.Button, onClick = onOpen)", detail)
        self.assertIn('CinemaSynopsisSheet(title.title, metadata.synopsis.orEmpty())', c)
        policy = (ROOT / "ui/library/CinemaMetadataPolicy.kt").read_text()
        self.assertIn("usefulFact(listing?.summary)", policy)
        sheet = (ROOT / "ui/cinema/CinemaSynopsisSheet.kt").read_text()
        self.assertIn("fillMaxHeight(.92f)", sheet)
        self.assertIn("verticalScroll(rememberScrollState())", sheet)
        self.assertNotIn("heightIn(max = 560.dp)", sheet)
        self.assertIn('item(key = "hidden-empty")', c)
        self.assertLess(c.index('item(key = "hidden-header")'), c.index('Text("Updates"'))

    def test_player_menu_close_and_caption_live_values(self):
        p = (ROOT / "ui/player/LocalPlayerScreen.kt").read_text()
        self.assertIn('"Close playback menu"', p)
        morph = (ROOT / "ui/player/PlayerMenuMorph.kt").read_text()
        self.assertIn("PlayerMenuMorphSurface(menuAnchor", p)
        self.assertIn("heightIn(max = heightLimit)", morph)
        self.assertIn("playerMenuShell(source, target, progress)", morph)
        cap = (ROOT / "ui/player/PlayerCaptionSettingsSheet.kt").read_text()
        self.assertIn("(currentTextSize * 100).roundToInt()", cap)
        self.assertIn("(currentBottomPadding * 100).roundToInt()", cap)

if __name__ == "__main__":
    unittest.main()
