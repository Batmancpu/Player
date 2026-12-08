"""Regression checks for playback chrome auto-hide and large-library selection."""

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
        self.assertIn("!playerMenuExpanded", screen)
        self.assertIn("An open nested player menu remains available after the idle timeout", test)
        self.assertIn('awaitText("Full screen", true, 2_000)', test)
        self.assertIn("menu = null; onToggleFullScreen(); chromeInteractionEpoch++", screen)

    def test_transport_option_actions_use_fresh_visible_control_nodes(self):
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt").read_text(encoding="utf-8")
        helper = test.split("fun clickPlayerOption(", 1)[1].split('clickPlayerOption("Playback options"', 1)[0]
        self.assertIn("candidate.refresh()", helper)
        self.assertIn("node.actionList.any { it.id == actionId }", helper)
        self.assertIn("node.performAction(actionId)", helper)
        self.assertIn("bounds == rootBounds", helper)
        self.assertIn("awaitControlsState(false)", test)
        self.assertIn("awaitControlsState(true)", test)

    def test_large_playback_selection_is_background_and_cancellable(self):
        view_model = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LibraryViewModel.kt").read_text(
            encoding="utf-8"
        )
        selection = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalPlaybackSelection.kt").read_text(
            encoding="utf-8"
        )
        playback_request = view_model.split("fun playDocument(documentId: String)", 1)[1].split(
            "fun checkpoint(", 1
        )[0]
        self.assertIn("playDocument(media.documentId)", view_model)
        self.assertIn("viewModelScope.launch", playback_request)
        self.assertIn("resolveLocalPlaybackSelection(documentId, libraryMedia)", playback_request)
        self.assertIn("withContext(Dispatchers.Default)", selection)
        self.assertIn("context.ensureActive()", selection)
        self.assertIn("checkActive()", selection)
        self.assertIn("playbackSelectionJob?.cancel()", playback_request)
        close = view_model.split("fun closePlayback()", 1)[1].split("fun restoreFolder", 1)[0]
        self.assertIn("playbackSelectionJob?.cancel()", close)


if __name__ == "__main__":
    unittest.main()
