"""Scope contracts only; the real SAF/Media3 journey runs as Android instrumentation."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player/ui"

class OwnedTrailerBoundaryTest(unittest.TestCase):
    def test_owned_trailer_uses_only_a_scoped_progressive_content_source(self):
        p = (ROOT / "player/LocalTrailerDialog.kt").read_text()
        self.assertIn('uri.authority == "com.android.externalstorage.documents"', p)
        self.assertIn('ProgressiveMediaSource.Factory(contentOnly)', p)
        self.assertIn('ContentDataSource(context)', p)
        self.assertIn('UniversalPlaybackPresentation(', p)
        self.assertIn('transport.release()', p)
        self.assertIn('Lifecycle.Event.ON_PAUSE', p)
        for unrelated in ("ResumePositions", "WatchArchive", "PlaybackPreference", "HttpDataSource", "WebView"):
            self.assertNotIn(unrelated, p)

    def test_selection_waits_for_explicit_action_and_revalidates_local_scope(self):
        p = (ROOT / "cinema/Cinema.kt").read_text()
        self.assertIn("ownedTrailer?.takeIf { pendingTrailer }", p)
        self.assertIn(".resolveTrailer(playFile, source)", p)
        self.assertIn("if (active) localTrailerUri?.let", p)
        self.assertIn("currentCoroutineContext().ensureActive()", p)
        self.assertIn('Text(if (pendingTrailer) "Opening trailer…" else "Watch local trailer"', p)

if __name__ == "__main__":
    unittest.main()
