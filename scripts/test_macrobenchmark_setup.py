import pathlib
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[1]


class MacrobenchmarkSetupContractTest(unittest.TestCase):
    def test_benchmark_is_a_separate_opt_in_gradle_module(self):
        settings = (ROOT / "settings.gradle.kts").read_text()
        module = (ROOT / "macrobenchmark/build.gradle.kts").read_text()
        self.assertIn('include(":macrobenchmark")', settings)
        self.assertIn('id("com.android.test")', module)
        self.assertIn('targetProjectPath = ":app"', module)
        self.assertIn('androidx.benchmark:benchmark-macro-junit4:1.5.0', module)

    def test_only_benchmark_app_variant_is_profileable_and_installs_profiler(self):
        app = (ROOT / "app/build.gradle.kts").read_text()
        benchmark_manifest = (ROOT / "app/src/benchmark/AndroidManifest.xml").read_text()
        release_manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text()
        self.assertIn('create("benchmark")', app)
        self.assertIn('initWith(getByName("release"))', app)
        self.assertIn('applicationIdSuffix = ".benchmark"', app)
        self.assertIn('signingConfig = signingConfigs.getByName("debug")', app)
        self.assertIn('add("benchmarkImplementation", "androidx.profileinstaller:profileinstaller:1.4.1")', app)
        self.assertIn('android:enabled="true" android:shell="true"', benchmark_manifest)
        self.assertIn('android:label="brrPlayer Benchmark"', benchmark_manifest)
        self.assertIn('tools:replace="android:label"', benchmark_manifest)
        self.assertNotIn("profileable", release_manifest)

    def test_benchmark_module_adds_only_target_package_visibility(self):
        manifest = (ROOT / "macrobenchmark/src/main/AndroidManifest.xml").read_text()
        self.assertIn('<package android:name="com.mangoloads.player.benchmark"', manifest)
        self.assertNotIn("uses-permission", manifest)
        self.assertNotIn("INTERNET", manifest)

    def test_journeys_compare_startup_and_glass_on_off_scroll(self):
        source = (ROOT / "macrobenchmark/src/main/kotlin/com/mangoloads/player/benchmark/LibraryMacrobenchmark.kt").read_text()
        self.assertIn("StartupTimingMetric()", source)
        self.assertIn("FrameTimingMetric()", source)
        self.assertIn("benchmarkLibraryScroll(glassEnabled = true)", source)
        self.assertIn("benchmarkLibraryScroll(glassEnabled = false)", source)
        self.assertIn("restoreOriginalGlassSetting()", source)
        self.assertIn("StartupMode.COLD", source)
        self.assertIn("StartupMode.WARM", source)

    def test_player_seek_journeys_compare_glass_and_capture_peak_memory(self):
        source = (ROOT / "macrobenchmark/src/main/kotlin/com/mangoloads/player/benchmark/LibraryMacrobenchmark.kt").read_text()
        guide = (ROOT / "docs/MACROBENCHMARK_GUIDE.md").read_text()
        self.assertIn("playerSeekingWithGlassEnabled", source)
        self.assertIn("playerSeekingWithGlassDisabled", source)
        self.assertIn("MemoryUsageMetric(mode = MemoryUsageMetric.Mode.Max)", source)
        self.assertIn('By.desc(PLAYBACK_POSITION_LABEL)', source)
        self.assertIn('slider.getVisibleBounds()', source)
        self.assertNotIn('slider.bounds', source)
        self.assertIn('const val PLAYBACK_POSITION_LABEL = "Playback position"', source)
        self.assertIn('const val VIDEO_SURFACE_LABEL = "Video surface"', source)
        self.assertIn("at least one playable video with a known duration", guide)
        self.assertIn("peak app memory", guide.lower())

    def test_title_details_sheet_transition_is_measured_with_glass_on_and_off(self):
        source = (ROOT / "macrobenchmark/src/main/kotlin/com/mangoloads/player/benchmark/LibraryMacrobenchmark.kt").read_text()
        guide = (ROOT / "docs/MACROBENCHMARK_GUIDE.md").read_text()
        self.assertIn("titleDetailsTransitionWithGlassEnabled", source)
        self.assertIn("titleDetailsTransitionWithGlassDisabled", source)
        self.assertIn("FrameTimingMetric()", source)
        self.assertIn("TRANSITION_ITERATIONS", source)
        self.assertIn("SHEET_TRANSITION_SETTLE_MS", source)
        self.assertIn("details-sheet open and close", guide)
        self.assertIn("Details-sheet scenarios need at least one recognized title.", guide)
        self.assertIn("at least one playable video with a known duration", guide)

    def test_benchmark_targets_production_cinema_not_legacy_library(self):
        source = (ROOT / "macrobenchmark/src/main/kotlin/com/mangoloads/player/benchmark/LibraryMacrobenchmark.kt").read_text()
        self.assertIn('const val HOME_LIST_ID = "cinema-catalogue-HOME"', source)
        self.assertIn('const val PROFILE_LABEL = "Open settings"', source)
        self.assertIn('const val DETAILS_LABEL = "Title details"', source)
        self.assertIn('const val DETAILS_CLOSE_LABEL = "Back to library"', source)
        self.assertIn("requireHomeProfile().click()", source)
        self.assertIn("Direction.UP", source)
        self.assertIn("Liquid Glass on", source)
        self.assertIn("Liquid Glass off", source)
        self.assertNotIn('LIBRARY_MANAGE_LABEL = "Manage"', source)

    def test_ci_compiles_benchmark_but_does_not_report_emulator_timings(self):
        workflow = (ROOT / ".github/workflows/ci.yml").read_text()
        guide = (ROOT / "docs/MACROBENCHMARK_GUIDE.md").read_text()
        self.assertIn(":app:assembleBenchmark", workflow)
        self.assertIn(":macrobenchmark:assemble", workflow)
        self.assertNotIn(":macrobenchmark:assembleBenchmark", workflow)
        self.assertNotIn(":macrobenchmark:connectedCheck", workflow)
        self.assertIn("physical Reno10", guide)
        self.assertIn("discourages emulator Macrobenchmark results", guide)
        self.assertIn("Perfetto", guide)


if __name__ == "__main__":
    unittest.main()
