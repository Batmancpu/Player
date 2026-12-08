"""Keep Android instrumentation state deterministic and non-destructive."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
PREVIEW = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
PLAYBACK = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt").read_text()
SNAPSHOT = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/SharedPreferencesSnapshot.kt").read_text()


class AndroidTestIsolationTest(unittest.TestCase):
    def test_production_fixture_owns_model_and_restores_target_app_preferences(self):
        self.assertIn("ViewModelProvider(activity", PREVIEW)
        self.assertIn("restorePersistedFolder = false", PREVIEW)
        self.assertIn('it.paneTitle?.toString() == "Library"', PREVIEW)
        self.assertIn("private fun isolateUiPreferences()", PREVIEW)
        self.assertIn("@After", PREVIEW)
        self.assertIn("uiPreferencesSnapshot?.restore()", PREVIEW)

    def test_preferences_snapshot_restores_each_android_supported_value_type(self):
        self.assertIn("preferences.all.mapValues", SNAPSHOT)
        self.assertIn("requireNotNull(value)", SNAPSHOT)
        self.assertIn("fun clearForTest()", SNAPSHOT)
        self.assertIn("fun restore()", SNAPSHOT)
        for value_type in ("String", "Boolean", "Int", "Long", "Float", "Set<*>"):
            self.assertIn(f"is {value_type}", SNAPSHOT)

    def test_settings_and_cache_mutations_restore_the_previous_values(self):
        self.assertIn("SharedPreferencesSnapshot(prefs)", PREVIEW)
        self.assertIn("prefsSnapshot.restore()", PREVIEW)
        self.assertIn("SharedPreferencesSnapshot(preferences)", PLAYBACK)
        self.assertIn("uiPreferencesSnapshot?.restore()", PLAYBACK)


if __name__ == "__main__":
    unittest.main()
