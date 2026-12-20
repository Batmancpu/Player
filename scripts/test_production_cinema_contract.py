"""Guards for the production Cinema route and the tests that exercise it."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
CINEMA = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt").read_text(encoding="utf-8")
POSTER_TRANSITION = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPosterTransition.kt").read_text(encoding="utf-8")
MAIN_ACTIVITY = (ROOT / "app/src/main/java/com/mangoloads/player/MainActivity.kt").read_text(encoding="utf-8")
DOCK = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CinemaDock.kt").read_text(encoding="utf-8")
FLOATING = (ROOT / "app/src/main/java/com/mangoloads/player/ui/glass/floatingtabbar/FloatingTabBar.kt").read_text(encoding="utf-8")
ANDROID_TEST = (ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/PreviewUiAndroidTest.kt").read_text(encoding="utf-8")


class ProductionCinemaContractTest(unittest.TestCase):
    def test_posters_have_stable_accessible_identity_and_button_role(self):
        poster = CINEMA.split("private fun Poster(", 1)[1].split("private fun rememberCinemaArtwork", 1)[0]
        self.assertIn("add(title.title)", poster)
        self.assertIn("title.year?.let", poster)
        self.assertIn('if (title.isSeries) "TV show" else "Movie"', poster)
        self.assertIn('"${title.files.size} episodes"', poster)
        self.assertIn("semantics { contentDescription = accessibilityLabel }", poster)
        self.assertIn("clickable(role = Role.Button, onClick = onOpen)", poster)

    def test_home_preserves_the_named_playback_artwork_callback(self):
        self.assertIn("Cinema(libraryModel, onPlaybackArtwork = {", MAIN_ACTIVITY)

    def test_production_fixture_waits_for_seeded_catalogue_before_interaction(self):
        fixture = ANDROID_TEST.split("private fun setProductionCinema(", 1)[1].split("@Test", 1)[0]
        self.assertIn("model.session.state.value.tree == tree", fixture)
        self.assertIn("model.catalogue.value.tree == tree", fixture)
        self.assertIn("model.catalogue.value.titles.size == expectedTitleCount", fixture)
        self.assertIn("productionCinemaSeriesDetailsPlaySelectedEpisode", ANDROID_TEST)
        self.assertNotIn("legacyLocalLibrarySeriesDetailsPlaySelectedEpisode", ANDROID_TEST)

    def test_gesture_helpers_target_the_catalogue_not_fullscreen_decor(self):
        helper = ANDROID_TEST.split("private fun scrollLargestVerticalCatalogueForward()", 1)[1]
        helper = helper.split("private fun swipeUpFromVisibleSheetText()", 1)[0]
        self.assertIn("bounds.height() < screen.height() * .96f", helper)
        self.assertIn("bounds.bottom <= screen.bottom - screen.height() / 12", helper)
        self.assertIn("catalogueCandidates.ifEmpty { candidates }", helper)

    def test_home_dock_journey_uses_the_tagged_list_and_observes_pull_settling(self):
        helper = ANDROID_TEST.split("private fun swipeProductionHome(", 1)[1].split("private fun searchFieldBounds", 1)[0]
        self.assertIn('freshVisibleBounds("cinema-catalogue-HOME")', helper)
        self.assertIn("dockTop - margin", helper)
        self.assertNotIn("node.actionList", helper)
        journey = ANDROID_TEST.split("fun rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails()", 1)[1].split("@Test", 1)[0]
        self.assertIn("isolateUiPreferences()", journey)
        self.assertIn("settledSamples >= 3", journey)
        self.assertIn("current.top < resting.top - 28", journey)
        self.assertIn("swipeProductionHome(upward = true)", journey)
        self.assertIn("dockAtEdges()", journey)
        collapse = journey.split("fun dockAtEdges()", 1)[1].split("fun dockEvidence()", 1)[0]
        self.assertIn("visibleDockTabs()", collapse)
        self.assertIn("listOf(dockTabId(0), dockTabId(3))", collapse)
        self.assertIn("hasCommittedDockSelection(0)", collapse)
        self.assertNotIn("it.text", collapse)
        self.assertNotIn("tabLabelsRemainAtDock", journey)
        self.assertIn('assertEquals("The artwork pull never rescans the folder", 0, scans.get())', journey)
        self.assertNotIn("swipeLargestVerticalCatalogue", journey)

    def test_search_swipes_target_tagged_production_viewport_and_verify_results(self):
        self.assertIn('testTag = "cinema-catalogue-${tab.name}"', CINEMA)
        helper = ANDROID_TEST.split("private fun swipeProductionSearch(", 1)[1].split("private fun swipeUpFromVisibleSheetText", 1)[0]
        self.assertIn('freshVisibleBounds("cinema-catalogue-SEARCH")', helper)
        self.assertIn("field.bottom + margin", helper)
        self.assertNotIn("node.actionList", helper)
        search = ANDROID_TEST.split("fun searchFieldFloatsOverResultsAndReturnsWithReverseScroll()", 1)[1].split("@Test", 1)[0]
        self.assertIn("resultsMoved()", search)
        self.assertIn("kotlin.math.abs(first.top - firstPoster.top) <= 12", search)
        self.assertIn("swipeProductionSearch(upward = false)", search)

    def test_production_search_focuses_and_hides_ime_without_navigation_back(self):
        self.assertIn('"Search your library",', CINEMA)
        self.assertIn("focusOnMount = searchAutoFocus", CINEMA)
        self.assertIn("searchAutoFocus = destination == CinemaTab.SEARCH", CINEMA)
        opening = CINEMA.split("fun openTitle(item: LocalTitle, slot: String)", 1)[1].split("val link =", 1)[0]
        self.assertIn("searchAutoFocus = false", opening)
        self.assertIn("focusManager.clearFocus(force = true)", opening)
        self.assertIn("Modifier.focusRequester(focusRequester)", CINEMA)
        search = ANDROID_TEST.split("fun searchFieldFloatsOverResultsAndReturnsWithReverseScroll()", 1)[1].split("@Test", 1)[0]
        dismiss = ANDROID_TEST.split("private fun dismissKeyboard(", 1)[1].split("private fun hasSelectedSemanticsOnLabelOrParent", 1)[0]
        self.assertIn("WindowInsetsControllerCompat(activity.window, activity.window.decorView)", dismiss)
        self.assertIn(".hide(WindowInsetsCompat.Type.ime())", dismiss)
        self.assertIn("ViewCompat.getRootWindowInsets(activity.window.decorView)", dismiss)
        self.assertIn("?.isVisible(WindowInsetsCompat.Type.ime()) == false", dismiss)
        self.assertIn("shownSamples >= 3", dismiss)
        self.assertIn("hiddenSamples >= 4", dismiss)
        self.assertIn("imeHidden && dockReady", dismiss)
        self.assertIn("hasCommittedDockSelection(3)", dismiss)
        self.assertLess(dismiss.index("shownSamples >= 3"), dismiss.index(".hide(WindowInsetsCompat.Type.ime())"))
        self.assertIn("dismissKeyboard(activity)", search)
        self.assertIn("hasCommittedDockSelection(3)", search)
        self.assertNotIn("focusedInput.windowToken", search)
        self.assertNotIn('executeShellCommand("input keyevent 4")', ANDROID_TEST)

    def test_collapsed_dock_preserves_selected_destination_semantics(self):
        # Cinema now delegates both modes to the same real renderer.
        self.assertIn("selected = selected", DOCK)
        self.assertIn("collapseProgress = readProgress", DOCK)
        self.assertIn("compactMainIndex(selectedTabIndex, tabCount)", FLOATING)
        self.assertIn("if (compactNavigation) Modifier.clearAndSetSemantics { hideFromAccessibility() }", FLOATING)
        compact = FLOATING.split("if (compactNavigation && morph != null)", 1)[1].split("@Composable", 1)[0]
        self.assertIn("listOf(compactMain, tabCount - 1)", compact)
        self.assertIn("val isSelected = tab.key == selectedTabKey", compact)
        self.assertIn("selected = isSelected", compact)
        self.assertIn("onClick = tab.onClick", compact)
        fixture = ANDROID_TEST.split("fun continuousDockRendererRetainsCommittedIdentityAndReverses()", 1)[1].split("@Test", 1)[0]
        self.assertIn("for (selected in 0..3)", fixture)
        self.assertIn("hasCommittedDockSelection(selected)", fixture)
        self.assertIn("nodes.size == expected.size", fixture)
        self.assertIn("clickDockTab(3)", fixture)

    def test_dock_controls_expose_actual_selection_and_stable_ids(self):
        expanded = FLOATING.split("if (compactNavigation) Modifier.clearAndSetSemantics", 1)[1].split("if (compactNavigation && morph != null)", 1)[0]
        compact = FLOATING.split("if (compactNavigation && morph != null)", 1)[1].split("@Composable", 1)[0]
        self.assertIn(".selectable(", expanded)
        self.assertIn(".clickable(", compact)
        for source in (expanded, compact):
            self.assertIn("selected = isSelected", source)
            self.assertIn('testTag = "player-dock-tab-${tab.key}"', source)
            self.assertIn("testTagsAsResourceId = true", source)
            self.assertIn("stateDescription = selectionState", source)
        self.assertIn("selectedTabs.size == 1", ANDROID_TEST)
        self.assertIn("viewIdResourceName == dockTabId(index)", ANDROID_TEST)
        self.assertIn("AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS", ANDROID_TEST)
        state_lookup = ANDROID_TEST.split("private fun visibleDockTabs()", 1)[1].split("private fun hasCommittedDockSelection", 1)[0]
        self.assertNotIn("isClickable", state_lookup, "Selected Role.Tab nodes need not expose ACTION_CLICK")
        action_lookup = ANDROID_TEST.split("private fun clickDockTab(", 1)[1].split("private fun dismissKeyboard", 1)[0]
        self.assertIn("action.isClickable", action_lookup)
        self.assertIn("Rect.intersects(it, screen)", action_lookup)
        self.assertIn("Dock target $index has rendered bounds", action_lookup)
        self.assertIn("hasCommittedDockSelection(index)", action_lookup)
        self.assertIn("tapPosterForCapture", action_lookup)

    def test_search_result_computation_preserves_scroll_on_route_reentry(self):
        matches = CINEMA.split("var searchProjection by remember(tree)", 1)[1].split("val route =", 1)[0]
        self.assertNotIn("CinemaTab", matches)
        self.assertIn("LaunchedEffect(tree, titles, query)", matches)
        self.assertIn("findCinemaTitles(titles, input) { work.ensureActive() }", matches)
        self.assertNotIn("searchProjection = null", matches)
        self.assertIn("retainedSearchRows(searchProjection, titles)", matches)
        self.assertIn("searchProjection?.isCurrent(query, titles)", matches)
        self.assertIn("Returning to the destination retains its actual list position", ANDROID_TEST)

    def test_production_dock_expands_only_at_authoritative_list_boundary(self):
        observer = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CatalogueDockObserver.kt").read_text(encoding="utf-8")
        direction = (ROOT / "app/src/main/java/com/mangoloads/player/ui/cinema/CinemaDockDirection.kt").read_text(encoding="utf-8")
        self.assertIn("firstVisibleItemIndex == 0 && firstVisibleItemScrollOffset == 0 && !canScrollBackward", observer)
        self.assertIn("snapshotFlow { state.isAtDockTop() }", observer)
        self.assertIn("state.isAtDockTop()", observer)
        self.assertIn("else if (entering && !dock.isInline && !expandedOverride())", observer)
        self.assertIn("if (expandedOverride()) return Offset.Zero", observer)
        self.assertIn("if (collapsed || deltaY > 0f)", direction)
        self.assertNotIn("expandPx", direction)
        choose = CINEMA.split("val chooseTab:", 1)[1].split("val capture", 1)[0]
        self.assertNotIn("dockScroll.expand()", choose)
        self.assertIn("nestedScroll(detailDockObserver)", CINEMA)
        for destination, tag in enumerate(("HOME", "MOVIES", "SHOWS", "SEARCH")):
            self.assertIn(f'exerciseProductionDockBoundary({destination}, "{tag}")', ANDROID_TEST)
        journey = ANDROID_TEST.split("private fun exerciseProductionDockBoundary(", 1)[1].split("@Test", 1)[0]
        self.assertIn("position(tag) == atTop", journey)
        self.assertIn("partial != deep && partial != atTop", journey)
        self.assertIn("hasCommittedDockSelection(destination)", journey)
        self.assertIn("flingEnd != flingStart && flingEnd != atTop", journey)
        self.assertIn("enterSearch(populate = false)", journey)
        self.assertIn("retained, stablePosition(tag)", journey)
        self.assertIn("Horizontal artwork movement cannot displace the vertical list", journey)

    def test_poster_links_use_navigation_edges_and_exact_route_occurrences(self):
        self.assertIn("mutableStateOf(PosterLinkStack())", CINEMA)
        self.assertIn("posterLinks.push(link)", CINEMA)
        self.assertIn("posterLinks.pop(route, parent)", CINEMA)
        self.assertIn("link?.connects(initialState, targetState)", CINEMA)
        self.assertIn("posterTransitionAnchor(displayedRoute, key, link)", CINEMA)
        self.assertIn("rememberSharedContentState(anchor)", CINEMA)
        self.assertIn("PosterArtworkAnchor(route.sceneKey, artwork)", POSTER_TRANSITION)
        self.assertIn("!edge.matchesArtwork(route, artwork)", POSTER_TRANSITION)
        self.assertIn("PosterArtworkAnchor(edge.source.sceneKey, edge.key)", POSTER_TRANSITION)
        self.assertIn("detailFallback || initialState.tab != targetState.tab -> fadeIn(tween(160))", CINEMA)
        self.assertNotIn("mutableStateMapOf<String, PosterLink>()", CINEMA)
        self.assertNotIn("posterLinks[item.key]", CINEMA)

    def test_detail_hero_has_accessible_geometry_and_episode_tests_scroll(self):
        self.assertIn('contentDescription = "Title artwork for ${title.title}"', CINEMA)
        self.assertIn('heroBounds.width() > sourceBounds.width() && heroBounds.height() > sourceBounds.height()', ANDROID_TEST)
        self.assertIn('revealByScrolling("Episode 2 · Play")', ANDROID_TEST)
        self.assertIn('revealByScrolling("Season 1 ▾", forward = false)', ANDROID_TEST)

    def test_g08_synchronizes_to_rendered_glass_instead_of_fixed_sleeps(self):
        gesture = ANDROID_TEST.split("fun glassDockTracksContactThroughVerticalPullWithoutChangingDestination()", 1)[1]
        gesture = gesture.split("@Test", 1)[0]
        self.assertIn("awaitStableScreenshot(listOf(bounds))", gesture)
        self.assertNotIn("SystemClock.sleep", gesture)


if __name__ == "__main__":
    unittest.main()
