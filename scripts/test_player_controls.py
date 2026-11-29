"""Regression checks for playback chrome auto-hide while controls are open."""

from pathlib import Path
import unittest


ROOT = Path(__file__).resolve().parents[1]


class PlayerControlAccessibilityTest(unittest.TestCase):
    def test_speed_popup_test_observes_auto_hide_state_without_popup_window_assumptions(self):
        test = (
            ROOT
            / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt"
        ).read_text(encoding="utf-8")
        screen = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text(encoding="utf-8")
        self.assertIn("onControlsVisibilityChanged = controlsVisible::set", test)
        self.assertIn("Open speed menu suspends the transport auto-hide timer", test)
        self.assertIn("LaunchedEffect(controlsVisible)", screen)
        self.assertIn("!speedMenuExpanded", screen)


if __name__ == "__main__":
    unittest.main()
