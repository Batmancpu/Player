import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class LocalSubtitleTimingContractTest(unittest.TestCase):
    def test_media3_parser_offsets_cues_without_mutating_cue_payload_or_duration(self):
        source = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalSubtitleTiming.kt").read_text()
        self.assertIn("DefaultSubtitleParserFactory()", source)
        self.assertIn("androidx.media3.extractor.text.CuesWithTiming", source)
        self.assertIn("cues.cues,", source)
        self.assertIn("cues.durationUs", source)
        self.assertIn("SubtitleDelayPolicy.shiftStartTimeUs(cues.startTimeUs, offsetUs)", source)
        self.assertIn("adjustParserStartTimeUs(outputOptions.startTimeUs, offsetUs)", source)
        self.assertIn("outputOptions.outputAllCues || offsetUs < 0L", source)
        self.assertIn("delegate.reset()", source)

    def test_delay_is_local_bounded_and_applied_in_supported_100ms_steps(self):
        timing = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalSubtitleTiming.kt").read_text()
        settings = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerUiSettingsStore.kt").read_text()
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        self.assertIn("MIN_CAPTION_DELAY_MS = -10_000", settings)
        self.assertIn("MAX_CAPTION_DELAY_MS = 10_000", settings)
        self.assertIn("CAPTION_DELAY_STEP_MS = 100", settings)
        self.assertIn("fun captionDelayMs(): Int", settings)
        self.assertIn("fun setCaptionDelayMs(delayMs: Int)", settings)
        self.assertIn("LocalSubtitleDelay(uiSettings.captionDelayMs())", player)
        self.assertIn("subtitleDelay.setDelayMs(delayMs)", player)
        self.assertIn("player.setMediaItem(createLocalMediaItem(target), resumePositionMs)", player)
        self.assertIn("steps = SubtitleDelayPolicy.SLIDER_STEPS", (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt").read_text())
        self.assertIn("NumberFormat.getNumberInstance", (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt").read_text())

    def test_caption_controls_keep_delay_independent_accessible_and_resettable(self):
        sheet = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt").read_text()
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        self.assertIn("contentDescription = delayLabel", sheet)
        self.assertIn("stateDescription = delayValueLabel", sheet)
        self.assertIn("setProgress { requested", sheet)
        self.assertIn("onSubtitleDelayChangeFinished(DEFAULT_CAPTION_DELAY_MS)", sheet)
        self.assertIn("Subtitle timing exposes an adjustable range", test)
        self.assertIn("committedDelay.get()", test)
        self.assertIn("import androidx.compose.runtime.mutableIntStateOf", test)

    def test_android_playback_fixture_asserts_delayed_local_sidecar_cue(self):
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt").read_text()
        self.assertIn("createLocalPlayer(context, LocalSubtitleDelay(500))", test)
        self.assertIn("The +0.5-second subtitle adjustment must delay the sidecar cue", test)
        self.assertIn("reference.get()?.currentPosition ?: 0L", test)
        self.assertIn("subtitleCue.await(5, TimeUnit.SECONDS)", test)
        self.assertIn("negativeDelayRetainsPreSeekCuesThatMayStillBeVisibleAtTheSeekPosition", (ROOT / "app/src/test/java/com/mangoloads/player/ui/library/LocalSubtitleTimingTest.kt").read_text())
        unit_tests = (ROOT / "app/src/test/java/com/mangoloads/player/ui/library/LocalSubtitleTimingTest.kt").read_text()
        self.assertIn("val parserFactory = FixedCueParserFactory()", unit_tests)
        self.assertIn("LocalSubtitleParserFactory(delay::delayUs, parserFactory)", unit_tests)
        self.assertIn("parserFactory.fixtureCue, results[0].cues.single()", unit_tests)
        self.assertIn("parserFactory.fixtureCue, results[1].cues.single()", unit_tests)
        self.assertNotIn("LocalSubtitleParserFactory(delay::delayUs)\n", unit_tests)


if __name__ == "__main__":
    unittest.main()
