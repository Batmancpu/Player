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
        self.assertIn("extentFraction: Float = .5f", edge)
        self.assertIn("maxOf(statusInsetDp, (statusInsetDp + 34f) * extentFraction)", geometry)
        self.assertIn("CinemaStatusGlyphContrast", cinema)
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
        self.assertNotIn("dev.chrisbanes.haze", gradle + sources)
        self.assertIn("drawBackdrop(", sources)
        self.assertIn("LocalAppBackdrop", sources)

    def test_music_reference_is_limited_to_glass_dock_and_licenses_are_visible(self):
        dock = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerGlassDock.kt").read_text()
        notices = (ROOT / "THIRD_PARTY_NOTICES.md").read_text()
        self.assertIn("R.string.nav_movies", dock)
        self.assertIn("R.string.nav_shows", dock)
        self.assertNotIn("Song", dock)
        self.assertIn("654aecdb7b2777363db3585d1f59f3952aabb603", notices)
        self.assertIn("Keyboard-app reference is limited", notices)
        self.assertTrue((ROOT / "LICENSE").is_file())
        self.assertTrue((ROOT / "app/src/main/assets/licenses/GPL-3.0.txt").is_file())
        self.assertTrue((ROOT / "app/src/main/assets/licenses/MIT_LIQUID_GLASS_EASY.txt").is_file())

    def test_glass_keeps_effect_off_and_system_motion_paths(self):
        renderer = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerLiquidGlass.kt").read_text()
        motion = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/SystemMotionPreference.kt").read_text()
        self.assertIn("!LocalLiquidGlassEnabled.current", renderer)
        self.assertIn("LocalReduceMotion", renderer)
        self.assertIn("ANIMATOR_DURATION_SCALE", motion)
        self.assertIn("unregisterContentObserver", motion)

    def test_scroll_collapses_dock_and_instrumentation_covers_it(self):
        source = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalLibraryScreen.kt").read_text()
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        self.assertIn("rememberFloatingTabBarScrollConnection", source)
        self.assertIn("scrollConnection = dockScroll", source)
        self.assertIn("glassEnabled && isGlassSupported()", source)
        self.assertIn("legacyLocalLibraryNavigationAndPlaybackContract", test)
        self.assertIn("productionCinemaNavigationUsesVisibleDestinationsAndKeepsSelectionState", test)
        self.assertIn("Legacy dock tabs do not overlap", test)
        self.assertIn("Legacy dock collapses while scrolling down", test)
        self.assertIn("Legacy dock expands on reverse scroll", test)
        self.assertIn('paneTitle = "Library"', (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt").read_text())
        self.assertIn("restorePersistedFolder = false", test)
        self.assertNotIn("GlassLabScreen", source + test)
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
        self.assertIn(".liquidGlassOrFallback(", track_sheet)
        self.assertIn(".liquidGlassOrFallback(", caption_sheet)

    def test_player_glass_does_not_stack_an_opaque_fallback_beneath_the_lens(self):
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        renderer = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerLiquidGlass.kt").read_text()
        self.assertIn("if (LocalLiquidGlassEnabled.current && isGlassSupported())", renderer)
        self.assertIn("liquidGlass(shape, surfaceTint)", renderer)
        self.assertIn("background(fallbackColor, shape)", renderer)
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
        thumb = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerGlassSliderThumb.kt").read_text()
        player = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt").read_text()
        seek_value = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlaybackSliderValue.kt").read_text()
        captions = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt").read_text()
        for interaction in ("collectIsPressedAsState", "collectIsDraggedAsState", "collectIsFocusedAsState"):
            self.assertIn(interaction, thumb)
        self.assertIn("LocalReduceMotion.current", thumb)
        self.assertIn("liquidGlassOrFallback(", thumb)
        self.assertIn("playerSliderColors()", player)
        self.assertRegex(player, r"Slider\(\s+value = displayedPositionMs\.toFloat\(\)")
        self.assertIn("track = { sliderState ->", player)
        self.assertIn("if (active) Box(", player)
        self.assertIn("videoControlGlass(patches, CircleShape", player)
        self.assertIn("if (isScrubbing) scrubPositionMs else positionMs", seek_value)
        self.assertEqual(3, captions.count("PlayerGlassSliderThumb("))
        self.assertIn("colors = sliderColors", captions)

    def test_production_glass_is_the_only_user_facing_glass_route(self):
        activity = (ROOT / "app/src/main/java/com/mangoloads/player/MainActivity.kt").read_text()
        library = (ROOT / "app/src/main/java/com/mangoloads/player/ui/library/LocalLibraryScreen.kt").read_text()
        strings = (ROOT / "app/src/main/res/values/strings.xml").read_text()
        dock = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerGlassDock.kt").read_text()
        captions = (ROOT / "app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt").read_text()
        self.assertFalse((ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/GlassLabScreen.kt").exists())
        self.assertNotIn("GlassLabScreen", activity + library)
        self.assertNotIn("Glass preview", strings)
        self.assertIn("Liquid Glass effects", strings)
        self.assertIn("PlayerGlassDock(", library)
        self.assertIn("if (glass) Modifier.liquidSurface(shape, LocalAppBackdrop.current, tint = null, dockMaterial = true)", dock)
        self.assertIn("io.github.kyant0:backdrop-android:2.0.2", (ROOT / "app/build.gradle.kts").read_text())
        self.assertIn("backgroundColor = if (glass) Color.Transparent", dock)
        self.assertIn("accessoryBackgroundColor = Color.Transparent", dock)
        self.assertIn("inlineElevation = 0.dp", dock)
        self.assertIn("expandedElevation = 0.dp", dock)
        self.assertGreaterEqual(captions.count("color = PlayerPalette.textPrimary"), 5)

    def test_dock_records_visible_lower_material_before_selection(self):
        folder = ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/floatingtabbar"
        dock = (folder / "FloatingTabBar.kt").read_text()
        lens = (folder / "GlassSelectionPill.kt").read_text()
        capture = dock.split("private fun Modifier.recordDockMaterial", 1)[1].split("/**", 1)[0]
        self.assertIn(".layerBackdrop(backdrop).padding(12.dp)", capture)
        self.assertLess(capture.index("!constraints.hasBoundedHeight"), capture.index("Constraints.fixed("))
        self.assertIn("!constraints.hasBoundedWidth", capture)
        self.assertIn("measurable.measure(constraints)", capture)
        expanded = dock.split("private fun SharedTransitionScope.ExpandedTabs(", 1)[1]
        self.assertLess(expanded.index("Modifier.recordDockMaterial(barGlass)"), expanded.index("FlatSelectionPill("))
        self.assertLess(expanded.index("Modifier.recordDockMaterial(barGlass)"), expanded.index("GlassSelectionPill("))
        self.assertLess(expanded.index("GlassSelectionPill("), expanded.index(".dockForegroundMask("))
        self.assertNotIn("LocalGlassExport provides barGlass", expanded)
        composition = lens.split("private class PageAndBarBackdrop(", 1)[1].split("@Composable", 1)[0]
        self.assertLess(composition.index("with(page) { drawBackdrop"), composition.index("bar?.let"))
        self.assertNotIn("PillTabsBackdrop", lens)
        self.assertNotIn("SelectionPillBackdrop", lens)
        self.assertIn("pointerInLens = { pill.contactPosition - livePillBounds().topLeft }", expanded)
        self.assertIn("center = pointerInLens()", lens)
        mask = lens.split("internal fun Modifier.dockForegroundMask(", 1)[1].split("/**", 1)[0]
        self.assertIn("rowLayer.record", mask)
        self.assertIn("clipPath(mask, ClipOp.Difference)", mask)
        self.assertIn("clipPath(mask)", mask)
        self.assertIn("RoundRect(capsule, CornerRadius(radius))", mask)
        self.assertIn("bounds = livePillBounds", expanded)
        self.assertIn("center = livePillCenter", expanded)
        self.assertIn("size = livePillSize", expanded)
        self.assertNotIn("drawBarRim", lens)
        self.assertNotIn("BAR_HALO_STEPS", lens)

    def test_dock_pointer_has_one_owner_and_no_per_event_animation_launch(self):
        folder = ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/floatingtabbar"
        dock = (folder / "FloatingTabBar.kt").read_text()
        motion = (folder / "GlassSelectionPill.kt").read_text()
        expanded = dock.split("private fun SharedTransitionScope.ExpandedTabs(", 1)[1].split("private fun SharedTransitionScope.ExpandedStandaloneTab", 1)[0]
        self.assertEqual(1, expanded.count(".pointerInput(Unit)"))
        self.assertIn("pill.position + inverseRubberOvershoot(pill.over)", expanded)
        self.assertIn("initialPosition + delta.x * direction / step", expanded)
        self.assertIn("if (!normalUp)", expanded)
        self.assertIn("it.id != down.id && it.pressed", expanded)
        for method, following in (("fun dragTo(", "private fun decayStoppedVelocity"), ("fun pullVertically(", "fun endContact"), ("fun pullOver(", "private fun releaseOver")):
            body = motion.split(method, 1)[1].split(following, 1)[0]
            self.assertNotIn("scope.launch", body)
            self.assertNotIn(".snapTo(", body)
        self.assertIn("if (!contactActive) return", motion)
        self.assertIn("decayStoppedVelocity()", motion)
        self.assertIn("initialVelocity = initialVelocity", motion)
        appearance = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/PlayerAppearance.kt").read_text()
        self.assertIn('ICON_LIFT("Icon lift", 0f..2f, .7f)', appearance)
        self.assertIn('LIFT("Indicator lift", 0f..2f, .75f)', appearance)
        self.assertIn("value in field.range", appearance)

    def test_dock_fallback_skips_optical_layers_and_respects_motion_opt_out(self):
        folder = ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/floatingtabbar"
        dock = (folder / "FloatingTabBar.kt").read_text()
        lens = (folder / "GlassSelectionPill.kt").read_text()
        expanded = dock.split("private fun SharedTransitionScope.ExpandedTabs(", 1)[1].split("private fun SharedTransitionScope.ExpandedStandaloneTab", 1)[0]
        self.assertIn("LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion", expanded)
        self.assertIn("if (glassPill) rememberLayerBackdrop() else null", expanded)
        self.assertIn("if (barGlass != null) Modifier.recordDockMaterial(barGlass) else Modifier", expanded)
        self.assertIn("if (glassPill && (!reduceAnimation || raisedAtRest)) Modifier.dockForegroundMask(", expanded)
        self.assertIn("LaunchedEffect(selectedTabIndex, reduceAnimation)", expanded)
        self.assertIn("if (reduceAnimation) {", expanded)
        self.assertIn("pill.snapTo(selectedTabIndex)", expanded)
        self.assertIn("private fun stretch(): Float = if (reduceMotion) 0f else", lens)
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        self.assertIn("dockContactHazeFollowsDifferentTouchOffsetsAtTheSameHeldGeometry", test)
        self.assertIn("dockMotionOptOutAndSolidFallbackRetainAccessibleNavigation", test)
        self.assertIn("leftDelta > 1.0 && rightDelta > 1.0", test)
        self.assertIn("heldIcon > restIcon && heldLabel > restLabel", test)
        self.assertIn("indication = if (glassPill && !reduceAnimation && (isSelected || !pill.isFlat)) null", expanded)
        self.assertIn("else tab.indication?.invoke()", expanded)
        self.assertIn("if (home.contains(px, py)) continue", test)
        self.assertIn("changedOutside <= maxOf(4, testedOutside / 100)", test)
        self.assertIn("clickDockTab(1)", test)
        self.assertIn("commits.get() == setting + 1 && hasCommittedDockSelection(1)", test)

    def test_dock_optics_use_bounded_nonfolding_sampling_and_local_contrast(self):
        folder = ROOT / "app/src/main/java/com/mangoloads/player/ui/glass"
        optics = (folder / "floatingtabbar/DockOptics.kt").read_text()
        lens = (folder / "floatingtabbar/GlassSelectionPill.kt").read_text()
        material = (folder / "PlayerLiquidGlass.kt").read_text()
        self.assertIn("band * .55f", optics)
        self.assertIn("runtimeShaderEffect(", optics)
        self.assertIn("1.0 - t * t * (3.0 - 2.0 * t)", optics)
        self.assertIn("content.eval(sampled)", optics)
        self.assertIn("lowerMaterialBounds: Rect? = null", optics)
        self.assertIn("float2 outerPoint = nearest + normal * radius", optics)
        self.assertIn("localAmount = mix(amount, min(amount, budget), boundaryPresence)", optics)
        self.assertIn("float2 sampled = coord - normal * localAmount * edge - p * magnification", optics)
        self.assertIn("float softened = shoulder + (luma - shoulder) * 0.38", optics)
        self.assertIn("lowerMaterialBounds = lowerMaterialBounds()", lens)
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        self.assertIn("exposed > interior + 12 && exposed <= rawExposed - 24", test)
        self.assertIn("The lower-material boundary survives within the upper lens", test)
        self.assertIn("optics.displacement * .06f", optics)
        self.assertGreaterEqual(lens.count("dockCapsuleLens("), 2)
        self.assertIn("foregroundContrast: Float = 1f", material)
        self.assertIn("if (dockMaterial) .46f else foregroundContrast.coerceIn(0f, 1f)", material)
        self.assertIn("brightness = -(1f - contrast) * .5f", material)

    def test_glass_enabled_capture_waits_for_the_catalogue_to_draw(self):
        test = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text()
        case = test.split("fun legacyLocalLibraryGlassPreferenceSurvivesReopen()", 1)[1].split("@Test(timeout = 45_000)", 1)[0]
        self.assertLess(
            case.index("awaitNode { it.text?.toString() == context.getString(com.mangoloads.player.R.string.catalogue_title) }"),
            case.index('screenshot("catalogue-glass-on")'),
        )


if __name__ == "__main__":
    unittest.main()
