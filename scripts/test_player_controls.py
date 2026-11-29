"""Regression checks for accessibility across Compose popup windows."""

from pathlib import Path
import unittest


ROOT = Path(__file__).resolve().parents[1]


class PlayerControlAccessibilityTest(unittest.TestCase):
    def test_speed_popup_test_checks_underlying_player_window(self):
        test = (
            ROOT
            / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt"
        ).read_text(encoding="utf-8")
        self.assertIn("automation.windows.any", test)
        self.assertIn("private fun containsTextAcrossWindows", test)
        self.assertIn("awaitTextAcrossWindows(\"Synthetic feature\", true, 1_000)", test)
        self.assertIn("Open speed menu keeps player chrome visible across popup windows", test)


if __name__ == "__main__":
    unittest.main()
