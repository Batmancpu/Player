import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class LocalSubtitleTimingContractTest(unittest.TestCase):
    def test_nextlib_renderer_timing_covers_text_and_bitmap_captions(self):
        source = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalSubtitleTiming.kt").read_text()
        playback = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayback.kt").read_text()
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        self.assertIn("NextLib applies the offset at the renderer for text and bitmap cues", source)
        self.assertIn("player.subtitleDelayMilliseconds = SubtitleDelayPolicy.normalizeDelayMs(initialSubtitleDelayMs).toLong()", playback)
        self.assertIn("player.subtitleDelayMilliseconds = normalizedDelayMs.toLong()", player)
        self.assertIn("FfmpegSubtitleExtractorsFactory", playback)
        self.assertIn("withFfmpegSubtitles(localDataSourceFactory)", playback)

    def test_delay_is_local_bounded_and_applied_in_supported_100ms_steps(self):
        timing = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalSubtitleTiming.kt").read_text()
        settings = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerUiSettingsStore.kt").read_text()
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        bounds = (ROOT / "app/src/main/java/com/mangoloads/player/data/CaptionPreferenceBounds.kt").read_text()
        self.assertIn("MIN_CAPTION_DELAY_MS = -10_000", bounds)
        self.assertIn("MAX_CAPTION_DELAY_MS = 10_000", bounds)
        self.assertIn("CAPTION_DELAY_STEP_MS = 100", bounds)
        self.assertIn("CaptionPreferenceBounds.normalizeDelayMs", timing)
        self.assertIn("CaptionPreferenceBounds.normalizeDelayMs", settings)
        self.assertIn("fun captionDelayMs(): Int", settings)
        self.assertIn("fun setCaptionDelayMs(delayMs: Int)", settings)
        self.assertIn("createLocalPlaybackEngine(context, uiSettings.captionDelayMs(), localSidecars = target.sidecarSubtitles)", player)
        self.assertNotIn("player.setMediaItem(createLocalMediaItem(target), resumePositionMs)", player)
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
        self.assertIn("createLocalPlaybackEngine(context, initialSubtitleDelayMs = 500)", test)
        self.assertIn("The +0.5-second subtitle adjustment must delay the sidecar cue", test)
        self.assertIn("reference.get()?.currentPosition ?: 0L", test)
        self.assertIn("subtitleCue.await(5, TimeUnit.SECONDS)", test)
        self.assertIn("localAssSidecarUsesNativeRendererAndHonorsSubtitleDelay", test)
        self.assertIn("ASS is rendered as an independent bitmap cue", test)
        self.assertIn("ASS cues share the independent subtitle overlay", test)
        unit_tests = (ROOT / "app/src/test/java/com/mangoloads/player/ui/library/LocalSubtitleTimingTest.kt").read_text()
        self.assertIn("decoderRetryIsOfferedOnlyForCodecFailures", unit_tests)
        self.assertIn("assertFalse(isDecoderFallbackError(\"ERROR_CODE_IO_FILE_NOT_FOUND\"))", unit_tests)


if __name__ == "__main__":
    unittest.main()
