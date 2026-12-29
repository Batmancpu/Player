import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class GlassIntegrationTest(unittest.TestCase):
    def test_top_blur_pixel_comparison_uses_one_frame_and_one_inset(self):
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        fixture = test.split("fun progressiveTopBlurHalvesRenderedBandWithoutChangingSource()", 1)[1].split("@Test", 1)[0]
        self.assertIn("listOf(null, 1f, .5f)", fixture)
        self.assertIn("WindowInsets.statusBars.getTop(density)", fixture)
        self.assertIn("g.insetPx > 0", fixture)
        self.assertIn("stableSamples >= 5", fixture)
        self.assertEqual(fixture.count("awaitStableScreenshot(areas)"), 1)
        self.assertIn("assertEquals(expectedHalf, newHeight.toFloat(), 1f)", fixture)
        self.assertIn("newHeight >= g.insetPx", fixture)
        self.assertIn("after < before", fixture)
        self.assertNotIn("assertEquals(oldHeight / 2f", fixture)

    def test_batch4_separates_top_edge_search_and_video_materials(self):
        root = ROOT / "app/src/main/java/com/mangoloads/player/ui"
        edge = (root / "cinema/CinemaScrollEdge.kt").read_text()
        geometry = (root / "cinema/CinemaEdgeGeometry.kt").read_text()
        cinema = (root / "cinema/Cinema.kt").read_text()
        player = (root / "player/LocalPlayerScreen.kt").read_text()
        video = (root / "player/LiveVideoGlass.kt").read_text()
        self.assertIn("extentFraction: Float = 0.5f", edge)
        self.assertIn("maxOf(statusInsetDp, (statusInsetDp + 34f) * extentFraction)", geometry)
        self.assertNotIn("CinemaStatusGlyphContrast(", cinema)
        self.assertIn("alpha * 0.075f", edge)
        self.assertIn("progressiveBlurBackdrop(", edge)
        self.assertNotIn("layerBackdrop(edgeSource)", cinema)
        self.assertNotIn("0x4028282E", player)
        self.assertNotIn("0x4015151B", player)
        self.assertNotIn("0x6518181C", player)
        self.assertIn("smoothstep(0.55, 1.0, luminance)", video)
        self.assertIn("sampleVideo(p)", video)
        self.assertIn("current.visible && visiblePatches.isNotEmpty()", video)

    def test_haze_path_is_removed_and_one_renderer_is_used(self):
        gradle = (ROOT / "app/build.gradle.kts").read_text()
        sources = "\n".join(p.read_text() for p in (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass").rglob("*.kt"))
        cinema = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CinemaGlass.kt").read_text()
        self.assertNotIn("dev.chrisbanes.haze", gradle + sources)
        self.assertNotIn("io.github.kyant0:backdrop-android", gradle)
        self.assertNotIn("mango-glass", gradle)
        self.assertIn("io.github.neoruaa.glasmio.core.GlassAppearance", sources)
        self.assertIn("navigationGlassBackground(", cinema)

    def test_music_reference_is_limited_to_glass_dock_and_licenses_are_visible(self):
        dock = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CinemaDock.kt").read_text()
        notices = (ROOT / "THIRD_PARTY_NOTICES.md").read_text()
        self.assertIn("R.string.nav_movies", dock)
        self.assertIn("R.string.nav_shows", dock)
        self.assertNotIn("Song", dock)
        self.assertIn("ca4c25c71a9ffeb26a7802e04e6b4fc27c3e4b78", notices)
        self.assertIn("Keyboard-app reference is limited", notices)
        self.assertTrue((ROOT / "LICENSE").is_file())
        self.assertTrue((ROOT / "app/src/main/assets/licenses/GPL-3.0.txt").is_file())
        self.assertTrue((ROOT / "app/src/main/assets/licenses/MIT_LIQUID_GLASS_EASY.txt").is_file())

    def test_glass_keeps_effect_off_and_system_motion_paths(self):
        appearance = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerAppearance.kt").read_text()
        renderer = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CinemaGlass.kt").read_text()
        motion = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/SystemMotionPreference.kt").read_text()
        self.assertIn("liquidGlassEnabled = glassEnabled && isGlassSupported()", appearance)
        self.assertIn("reduceTransparency = reduceBlur || reduceBlurOverride || !glassEnabled", appearance)
        self.assertIn("reduceTransparency", renderer)
        self.assertIn("ANIMATOR_DURATION_SCALE", motion)
        self.assertIn("unregisterContentObserver", motion)

    def test_scroll_collapses_dock_and_instrumentation_covers_it(self):
        source = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalLibraryScreen.kt").read_text()
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        self.assertIn("rememberCinemaDockScrollState", source)
        self.assertIn("CinemaDock(", source)
        self.assertIn("glassEnabled && isGlassSupported()", source)
        self.assertIn("legacyLocalLibraryNavigationAndPlaybackContract", test)
        self.assertIn("productionCinemaNavigationUsesVisibleDestinationsAndKeepsSelectionState", test)
        self.assertIn("Legacy dock tabs do not overlap", test)
        self.assertIn("Legacy dock collapses while scrolling down", test)
        self.assertIn("Legacy dock expands on reverse scroll", test)
        self.assertIn('paneTitle = "Library"', (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt").read_text())
        self.assertIn("restorePersistedFolder = false", test)
        self.assertNotIn("GlassLabScreen", source + test)

    def test_home_search_journey_restores_the_header_before_opening_settings(self):
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        journey = test.split("fun rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails()", 1)[1].split("@Test(timeout = 35_000)", 1)[0]
        self.assertIn("for (attempt in 0 until 4)", journey)
        self.assertIn('it.contentDescription?.toString() == "Open profile"', journey)
        self.assertIn("reverse scroll to reveal its header", journey)
        self.assertIn("Home returns to its header after reverse scrolling", journey)
        self.assertIn('stateDescription?.toString() == "Dock scroll 0:0"', journey)
        self.assertIn("Actual top expands all four dock destinations", journey)
        self.assertIn('resume = mapOf(movie.documentId to PlaybackResumePoint', journey)
        self.assertIn('click(text("Search"))', journey)
        self.assertIn('"amelie 2001"', journey)
        self.assertIn('it.contentDescription?.toString()?.startsWith("Amélie,") == true', journey)
        self.assertIn('find { it.contentDescription?.toString()?.startsWith("Arrival,") == true } == null', journey)
        detail_path = [
            "dismissKeyboard(activity)",
            'click(awaitNode { it.contentDescription?.toString()?.startsWith("Amélie,") == true })',
            'awaitNode { it.contentDescription?.toString() == "Back to library" }',
            'click(revealByScrolling("Resume"))',
            "assertEquals(movie, played.get())",
        ]
        for step in detail_path:
            self.assertIn(step, journey)
        positions = [journey.index(step) for step in detail_path]
        self.assertEqual(positions, sorted(positions), "Resume journey must open the detail and verify the played document after activating Resume")

    def test_player_glass_is_preference_gated_and_capture_stops_when_chrome_hides(self):
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        track_sheet = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerTrackSelectionSheet.kt").read_text()
        caption_sheet = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt").read_text()
        self.assertIn("uiSettings.glassEnabled()", player)
        self.assertIn(".windowInsetsPadding(WindowInsets.safeDrawing)", player)
        self.assertIn("Box(Modifier.fillMaxSize().background(Color.Black))", player)
        live = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LiveVideoGlass.kt").read_text()
        self.assertIn("LiveVideoGlassView", player)
        self.assertIn("videoControlGlass(controlPatches", player)
        self.assertIn("updateTexImage()", live)
        self.assertIn("current.visible && visiblePatches.isNotEmpty()", live)
        self.assertNotIn("copyVideoFrameForGlass", player + live)
        self.assertNotIn("PixelCopy", live)
        self.assertIn("LaunchedEffect(player, shouldAutoHideControls, chromeInteractionEpoch", player)
        self.assertIn("LocalLiquidGlassEnabled provides glassEnabled", player)
        self.assertIn("AnimatedVisibility(", player)
        self.assertIn("slideInVertically", player)
        self.assertIn("slideOutVertically", player)
        self.assertIn("GlasmioBottomSheet(", track_sheet)
        self.assertIn("GlasmioBottomSheet(", caption_sheet)

    def test_player_glass_does_not_stack_an_opaque_fallback_beneath_the_lens(self):
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        renderer = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CinemaGlass.kt").read_text()
        self.assertIn("navigationGlassBackground(", renderer)
        self.assertIn("if (!optical) {", renderer)
        self.assertIn("return background(Color(0xCC14161B), shape)", renderer)
        self.assertNotIn(".background(Color.Black.copy(alpha = .76f), topChromeShape)\n                        .liquidGlass", player)
        self.assertNotIn(".background(Color.Black.copy(alpha = .82f), transportShape)\n        .liquidGlass", player)
        self.assertIn('captureSyntheticScreenshot("player-subtitle-picker")', (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt").read_text())

    def test_player_subtitles_are_an_inline_nested_glass_menu_page(self):
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        tracks = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerTrackSelectionSheet.kt").read_text()
        tests = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt").read_text()
        selector = player.split("PlayerMenuPage.AUDIO, PlayerMenuPage.SUBTITLES -> PlayerTrackSelectionSheet(", 1)[1].split("PlayerMenuPage.CAPTIONS ->", 1)[0]
        journey = tests.split("fun playerOverlayFollowsTransportControllerVisibility()", 1)[1].split("@Test", 1)[0]
        self.assertIn("inline = true", selector)
        self.assertIn("CompositionLocalProvider(LocalContentColor provides PlayerPalette.textPrimary)", tracks)
        self.assertIn('clickPlayerOption("Subtitles")', journey)
        self.assertIn('clickPlayerOption("Back to playback options", description = true)', journey)
        self.assertIn('captureSyntheticScreenshot("player-subtitles-inline-live-glass")', journey)

    def test_player_sliders_use_accessible_active_glass_thumbs_and_motion_fallback(self):
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        transport = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlaybackTransportMotion.kt").read_text()
        seek_value = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlaybackSliderValue.kt").read_text()
        captions = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt").read_text()
        self.assertIn("PlayerScrubBar(", player)
        self.assertIn("PlaybackVolumeControl(", transport)
        self.assertIn("videoControlGlass(patches", player)
        self.assertIn("if (isScrubbing) scrubPositionMs else positionMs", seek_value)
        self.assertEqual(3, captions.count("GlasmioSlider("))

    def test_production_glass_is_the_only_user_facing_glass_route(self):
        activity = (ROOT / "app/src/main/java/com/mangoloads/player/MainActivity.kt").read_text()
        library = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalLibraryScreen.kt").read_text()
        strings = (ROOT / "app/src/main/res/values/strings.xml").read_text()
        gradle = (ROOT / "app/build.gradle.kts").read_text()
        captions = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt").read_text()
        self.assertFalse((ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/GlassLabScreen.kt").exists())
        self.assertNotIn("GlassLabScreen", activity + library)
        self.assertNotIn("Glass preview", strings)
        self.assertIn("Liquid Glass effects", strings)
        self.assertIn("CinemaDock(", library)
        self.assertNotIn("kyant0", gradle)
        self.assertNotIn("mango-glass", gradle)
        for module in ("glasmio-core", "glasmio-icons", "glasmio-glass", "glasmio-ui", "glasmio-preference", "glasmio-scaffold"):
            self.assertIn(f"io.github.neoruaa.glasmio:{module}:", gradle)
        self.assertGreaterEqual(captions.count("color = PlayerPalette.textPrimary"), 5)

    def test_water_dock_uses_adaptive_style_and_motion_opt_out(self):
        dock = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CinemaDock.kt").read_text()
        self.assertIn("GlasmioBackdropProvider(backdrop = source)", dock)
        self.assertIn("GlasmioNavigationBarWithTrailingItem(", dock)
        self.assertIn("style = glasmioNavigationBarStyle()", dock)
        self.assertIn("detachTrailingItem = !mergeSearchIntoDock", dock)
        self.assertIn("LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion", dock)
        self.assertIn("compactProgress = compactProgress", dock)

    def test_glass_enabled_capture_waits_for_the_catalogue_to_draw(self):
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        case = test.split("fun legacyLocalLibraryGlassPreferenceSurvivesReopen()", 1)[1].split("@Test(timeout = 45_000)", 1)[0]
        self.assertLess(
            case.index("awaitNode { it.text?.toString() == context.getString(com.mangoloads.player.R.string.catalogue_title) }"),
            case.index('screenshot("catalogue-glass-on")'),
        )


if __name__ == "__main__":
    unittest.main()
