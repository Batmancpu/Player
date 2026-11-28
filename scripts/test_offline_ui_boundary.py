import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class OfflineUiBoundaryTest(unittest.TestCase):
    def test_online_provider_code_credentials_and_routes_are_removed(self):
        source = ROOT / "app/src/main/java"
        self.assertFalse((source / "com/mangoloads/player/ui/metadata").exists())
        source_text = "\n".join(path.read_text(encoding="utf-8") for path in source.rglob("*.kt"))
        for forbidden in (
            "MetadataSettingsStore", "MetadataLookupController", "TmdbClient",
            "TMDB_READ_ACCESS_TOKEN", "api.themoviedb.org", "image.tmdb.org",
        ):
            self.assertNotIn(forbidden, source_text)
        build = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
        self.assertNotIn("TMDB_READ_ACCESS_TOKEN", build)
        self.assertNotIn("metadata_strings.xml", build)

    def test_legacy_provider_residue_cleanup_is_private_and_bounded(self):
        cleanup = (ROOT / "app/src/main/java/com/mangoloads/player/ui/privacy/LegacyProviderDataCleanup.kt").read_text()
        self.assertIn('"metadata-settings.bin"', cleanup)
        self.assertIn('"tmdb-artwork"', cleanup)
        self.assertIn('"com.mangoloads.player.metadata"', cleanup)
        self.assertIn("noBackupFilesDir", (ROOT / "app/src/main/java/com/mangoloads/player/MainActivity.kt").read_text() + cleanup)
        self.assertIn("Files.isSymbolicLink", cleanup)

    def test_release_contract_remains_network_free_and_documents_the_decision(self):
        manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text()
        audit = (ROOT / "docs/APPLE_TV_REFERENCE_AUDIT.md").read_text()
        self.assertNotIn("android.permission.INTERNET", manifest)
        self.assertIn("airplane mode", audit.lower())


if __name__ == "__main__":
    unittest.main()
