"""Final integration guards. These are source checks, not device performance claims."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player"

class Batch9IntegrationTest(unittest.TestCase):
    def test_artwork_provider_access_is_dispatched_and_still_read_only(self):
        a = (ROOT / "ui/library/LocalArtworkResolver.kt").read_text()
        self.assertIn("findOnWorker(title, role, frameOnly, allowFrame)", a)
        self.assertIn("withContext(Dispatchers.IO)", a)
        self.assertIn("currentCoroutineContext().ensureActive()", a)
        self.assertIn("isChild(rootUri, videoUri)", a)
        self.assertNotIn("openOutputStream", a)

    def test_file_filters_are_applied_before_lazy_rows(self):
        f = (ROOT / "ui/cinema/CinemaFileManager.kt").read_text()
        self.assertIn("val candidates = titles.filter", f)
        self.assertIn("items(rows.orEmpty(), key = LocalTitle::key)", f)
        self.assertIn("file-filter-empty", f)
        self.assertIn("pendingHide = title", f)
        self.assertNotIn("if (visible)", f)

    def test_superseded_loads_are_cancelled_and_hidden_errors_are_explicit(self):
        v = (ROOT / "ui/library/LibraryViewModel.kt").read_text()
        c = (ROOT / "ui/cinema/Cinema.kt").read_text()
        self.assertIn(".mapLatest { (tree, media)", v)
        self.assertIn("resumeLoadJob?.cancel()", v)
        self.assertIn("hiddenLoadJob?.cancel()", v)
        self.assertIn('item(key = "hidden-error")', c)
        self.assertIn("onClick = onRetryHidden", c)
        self.assertIn('else if (section == "Hidden Titles" && hidden.isEmpty()) item(key = "hidden-empty")', c)

if __name__ == "__main__":
    unittest.main()
