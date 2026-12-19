from pathlib import Path
import unittest

BASE = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player/ui/player"


class PlayerSideAdjustmentContract(unittest.TestCase):
    def test_control_owns_native_absolute_side_and_readback(self):
        screen = (BASE / "LocalPlayerScreen.kt").read_text()
        model = (BASE / "PlaybackSideAdjustment.kt").read_text()
        gesture = screen.split("var zone: PlaybackAdjustmentKind?", 1)[1].split("errorContent = {", 1)[0]
        self.assertIn("xFraction < .25f -> MEDIA_VOLUME", model)
        self.assertIn("xFraction > .75f -> WINDOW_BRIGHTNESS", model)
        self.assertIn("MEDIA_VOLUME(true)", model)
        self.assertIn("WINDOW_BRIGHTNESS(false)", model)
        self.assertIn("AbsoluteAlignment.CenterLeft", gesture)
        self.assertIn("AbsoluteAlignment.CenterRight", gesture)
        self.assertIn("mediaVolume?.request(requested)?.let(drag::observed)", gesture)
        self.assertIn("setWindowBrightness(value)", gesture)
        self.assertNotIn("player.volume", gesture)
        self.assertLess(gesture.index("detectVerticalDragGestures("), gesture.index("PlaybackSideSlider("))
        self.assertIn("videoControlGlass(controlPatches", gesture)
        self.assertIn("rawEpoch != sideDirectEpoch || sideDirectTouch", gesture)
        self.assertNotIn("readPixels", gesture)

    def test_input_geometry_does_not_stretch_and_range_supports_accessibility(self):
        widget = (BASE / "PlaybackSideSlider.kt").read_text()
        self.assertLess(widget.index("pointerInput("), widget.index(".graphicsLayer {"))
        self.assertIn("first.consume()", widget)
        self.assertIn("ProgressBarRangeInfo(fraction, 0f..1f, steps)", widget)
        self.assertIn("setProgress { next ->", widget)
        self.assertIn("testTagsAsResourceId = true", widget)
        self.assertNotIn("mergeDescendants = true", widget)
        self.assertIn("stateDescription = readbackLabel", widget)
        self.assertIn("contentDescription = label", widget)
        self.assertIn("player-side-slider-volume", widget)
        self.assertIn("player-side-slider-brightness", widget)
        self.assertIn("if (reduceMotion) 0f", widget)
        self.assertIn("pulling = null", widget)
        self.assertIn("activity(false)", widget)


if __name__ == "__main__":
    unittest.main()
