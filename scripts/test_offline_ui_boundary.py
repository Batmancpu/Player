import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class OfflineUiBoundaryTest(unittest.TestCase):
    def test_no_reachable_metadata_screen_or_lookup_controller(self):
        activity = (ROOT / "app/src/main/java/com/mangoloads/player/MainActivity.kt").read_text()
        screen = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalLibraryScreen.kt").read_text()
        view_model = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LibraryViewModel.kt").read_text()
        for forbidden in ("MetadataSettingsScreen", "MetadataCreditsScreen", "showMetadataSettings"):
            self.assertNotIn(forbidden, activity)
        for forbidden in ("MetadataLookup", "MetadataSettings", "Tmdb", "Search TMDB", "metadata_open_settings"):
            self.assertNotIn(forbidden, screen)
        for forbidden in ("MetadataLookupController", "MetadataSettingsStore", "TmdbClient"):
            self.assertNotIn(forbidden, view_model)

    def test_release_contract_remains_network_free_and_documents_the_decision(self):
        manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text()
        build = (ROOT / "app/build.gradle.kts").read_text()
        audit = (ROOT / "docs/APPLE_TV_REFERENCE_AUDIT.md").read_text()
        self.assertNotIn("android.permission.INTERNET", manifest)
        self.assertIn("Online metadata is intentionally unavailable", build)
        self.assertIn("airplane mode", audit.lower())


if __name__ == "__main__":
    unittest.main()
