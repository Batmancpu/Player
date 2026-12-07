## 2026-12-06 — CI 47675926369 retained a failed player frame check; dock and blue transition remain for run 47675969944

- **Evidence:** CI 47675926369 passed release preparation but Android 15 stopped at 37/61 after the emulator went offline; QEMU logged invalid color-buffer errors, with no proved trigger. Run 47675969944 passed release preparation and completed all 61 Android tests with the emulator connected; 59 passed. PixelCopy from the actual GL surface made the red-frame and blur-edge checks pass. The blue-frame check timed out because playback was paused for the patch checks and the 10-second red section nearly elapsed before blue sampling began. The dock failure screenshot shows the collapsed Home and Search buttons at opposite screen edges; the assertion was still checking whether the accessible child node itself was clickable.
- **Correction:** Seek to the synthetic blue section before resuming, keeping the live patch open. Resolve dock semantics to a clickable ancestor and use that node for both detection and Home activation. Keep emulator/crash/ADB/host diagnostics in the run artifact.
- **Verification:** Prior patch passed Android-test Kotlin compilation, JVM task, all 75 Python checks and `git diff --check`; Android-test Kotlin compilation and JVM tasks pass locally; all 75 Python checks and `git diff --check` pass. A new complete Android 15/signing workflow is required. No APK was signed, and the emulator remains only CI evidence, not a Reno10 result.

## 2026-12-06 — CI #417 hit a live-glass assertion and Android emulator loss

- **Evidence:** Workflow 47673926369 passed its optimized release candidate and all release-preparation checks, but Android 15 stopped at 37/61 tests. The live playback-glass test timed out trying to see a red frame in repeated UI screenshots. The player test looked for the page header while the nested Video menu replaced that header. During `rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails`, the emulator went offline without an app exception; the CI log later printed repeated QEMU `Failed to find ColorBuffer: 0` / `invalid color buffer` diagnostics. This does not prove the exact trigger for emulator loss.
- **Correction:** Use PixelCopy on the actual GLSurfaceView surface at reduced resolution, inspect nine interior samples, allow enough red fixture duration, and pause only after the red frame is observed. During the nested menu timeout check, assert the `Full screen` menu action remains available rather than asserting the obscured screen title.
- **Verification:** Android-test Kotlin compilation and JVM task pass locally. All 75 Python contracts and `git diff --check` pass; a full Android 15 workflow is required. CI now retains emulator, crash, milestone, ADB and filtered host OOM logs in the test artifact. No APK was signed/published, and no Reno10 check is claimed.

## 2026-12-06 — CI #416 found three Android-test issues in dock, player, and frame sampling

- **Evidence:** Workflow 47671819227 passed native packaging, Room v1–v6, offline policy, JVM and optimized unsigned APK verification; Android 15 passed 58/61 tests. The Cinema dock screenshot showed Home/Search edge controls, but the test reported the first matching Home/Search semantics node as non-clickable. The player test found Lock playback just after leaving the nested Video menu, while its one-shot accessibility action returned false. The live Glass test sampled only (1,1) in a SurfaceView frame and classified the decoded blue frame as black.
- **Root-cause confidence:** Medium for stale/duplicate dock semantics during the morph: the recorded frame shows the endpoint controls, and the diagnostic had selected only the first matching node. Medium for a transient player accessibility node as the test immediately queried controls on menu dismissal; the menu already suspends the three-second auto-hide for every menu page. High for the color assertion being over-specific: a single boundary pixel does not establish the content color of the captured video surface.
- **Fix:** The dock regression evaluates all matching Home/Search nodes at opposite edges and requires a clickable one, then activates Home. The player test re-reads the accessibility tree until it can click the current control, and waits through a nested menu longer than the timeout. The fullscreen menu action increments the interaction epoch when returning to playback. Glass checks nine interior frame samples and requires at least five to retain the known blue test frame.
- **Fix commit:** `3a4ad36`.
- **Verification:** Android-test Kotlin compilation and JVM tasks pass locally; all 75 Python checks and `git diff --check` pass. Run a complete Android 15 and signing workflow next. No APK was signed/published; v0.1.409 remains the latest signed release. No CPH2531 evidence is implied.

## 2026-12-06 — CI #415 dock gesture had too little content to scroll

- **Evidence:** CI #415 passed all release-side checks and 60/61 Android tests. Its only failure was `rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails`; the saved frame remained on the original two-movie Home page with the full dock visible. Moving the center swipe above the dock in #415 did not change the page.
- **Root cause and confidence:** High for the test setup. The test fixture had only a hero and one two-poster movie shelf, so the vertical content ended just above the dock and could not scroll the 28 dp threshold that triggers collapse. The failure does not show a production dock defect; the separate production navigation test has longer content and passes collapse and reverse expansion.
- **Fix:** Add one synthetic resume position to the fixture so Home renders a Continue Watching shelf and enough vertical content for a real swipe. Keep the gesture clear of the dock/inset and assert that the shelf is present before scrolling.
- **Verification:** Local Android-test Kotlin compilation, JVM task, all 75 Python checks and `git diff --check` pass. Fresh Android 15 and signing validation remain pending. No APK was signed; v0.1.409 remains latest. Reno10 motion remains unverified.

## 2026-12-06 — CI #414 swipe started inside dock hit area

- **Evidence:** Optimized build, generated Room v1–v6, offline-policy and JVM jobs passed. Android 15 passed 60/61 tests; only `rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails` failed. Its failure tree showed the expanded Movies/Shows rail still at the bottom and no Details route. The gesture helper's computed start was y=548 on a 320×640 display, while `CinemaDock` is positioned above the navigation inset and its hit area begins higher.
- **Root cause and confidence:** Medium based on that run's y=548 start. CI #415 moved the gesture to y=480, above the dock, but the same assertion still failed while the two-movie Home page remained unchanged. The stronger explanation is insufficient scrollable content in this synthetic fixture; see the CI #415 entry above.
- **Fix:** Reserve the viewport bottom quarter in the shared center-page swipe helper and add a synthetic Continue Watching shelf so the list exceeds the collapse threshold.
- **Verification:** Android-test Kotlin compilation, the JVM Gradle task, all 75 Python source checks and `git diff --check` pass locally. Fresh Android 15 coverage and signing remain pending. The signed v0.1.409 remains current; phone motion remains unverified.

## 2026-12-06 — CI #413 dock test did not collapse Home navigation

- **Evidence:** The run passed all playback cases but failed the synthetic Cinema Home dock check. Home and Search remained present at the bottom but `isClickable=false`; the accessibility tree showed the Home hero and no `Back to library` action, so no title was opened. The test's x=8 gesture was not a reliable scroll path for this short layout.
- **Root cause and confidence:** Medium that the regression is in the test gesture, not production dock behavior. This run disproves the prior #412 explanation that the same test opened Amélie Details. Existing production navigation coverage already uses a center-page gesture and validates collapse and reverse expansion.
- **Fix:** Reuse the center-page catalogue swipe for artwork pull, collapse and expansion. Save an on-device screenshot before asserting and include Movies/Shows bounds in any failure snapshot.
- **Verification:** The changed Android-test source compiles locally; the JVM Gradle task is up-to-date; all 75 Python source checks and `git diff --check` pass. A complete Android 15 rerun is pending. No APK from this candidate was signed or published. Reno10 testing remains pending.

## 2026-12-06 — CI #412 dock test opened the clickable feature hero

- **Evidence:** CI #412 passed all 16 playback tests after the menu fix. The Home/Search collapse test still failed, and its Android accessibility snapshot showed the Amélie `Title details` pane open during the dock assertion.
- **Root cause and confidence:** High for the test path. Its fixed upward swipe began inside the full-width clickable featured artwork; the short synthetic list and gesture timing could deliver the hero click instead of a reliable list scroll. The test now scrolls from the clear page gutter and prints endpoint clickability/bounds if the dock check fails.
- **Regression coverage:** The same 61-case Android 15 suite checks Home/Search positions, full dock labels, player controls, subtitles and artwork search.
- **Status:** The corrected gutter gesture is compiled locally. Android 15 rerun and APK signing remain pending. This does not establish real handset swipe behavior; check poster pull and dock collapse on Reno10.

## 2026-12-06 — CI #411 found player-menu timeout and dock assertion failures

- **Evidence:** The integrated Android 15 run completed 61 tests with 59 passing. `playerOverlayFollowsTransportControllerVisibility` observed controls hidden after opening the speed menu; `rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails` could not satisfy the collapsed dock predicate even though its captured tree contained Home and Search at the screen edges.
- **Root cause and confidence:** The menu route relied on the existing visibility state while a three-second timeout could already be queued. A top-level menu action now restores controls and increments the interaction epoch. The dock predicate searched for tab labels across the entire accessibility tree; it now limits the full-tab check to the dock's bottom region. Verify both changes in the next full emulator run.
- **Regression coverage:** Existing player timeout/menu interaction and Home/Search collapse journeys.
- **Status:** Development and Android-test Kotlin compilation passed; all 75 Python source checks passed. The Android 15 rerun and release signing are pending. Reno10 remains unverified.

## 2026-12-05 — Live-glass regression sampled before video startup

CI 408 passed the catalogue and dock regressions and missed the first red frame in the existing playback fixture. The test used main-thread idleness as a proxy for GL and decoder readiness. It now explicitly awaits first-frame rendering, verifies viewport size, and preserves the original red and blue checks against the same open patch.

## 2026-12-05 — Clear-dock check failed after Search joined the dock

CI 407 reported one warm-pixel assertion failure. The new four-tab layout and corner controls were present in the synthetic captures, and the Bugonia fixture passed. The previous check depended on a single screen pixel. The current check waits for a rendered frame and verifies a bounded interior patch, with a screenshot and coordinates for diagnosis.

## 2026-12-05 — Bugonia may crash on Search or title opening

Reported on the user's handset. No handset trace or source media was available. A deterministic cache fixture covers a title-specific failure on opening optional movie credits. An unexpected preference type formerly escaped the background coroutine. Out-of-scope or unavailable artwork documents now also fail closed if the provider raises a supported URI or permission error. Regression uses synthetic indexed media and credits cache. The exact handset trigger remains unverified.

## 2026-12-05 — Cinema dock and season popup failed in the first parity run

The recovery passed all 60 Android 15 tests in run 47508189782 and published verified v0.1.404.

Run 47506575031 passed the moving glass and rotation cases. The generic tab-bar handoff left the expanded controls present after a scroll. The emulator later disconnected after the season menu opened. Restored the known measured endpoint path, with one underdamped spring for the fold. The in-list season popup now uses the lightweight material. Verify via the existing Home and series journeys.

## 2026-12-05 — Frozen player glass and progressive blur mapped to artwork

In v0.1.402, video behind the glass continued playing while the menu and buttons sampled a still. The Progressive Blur option controlled a second hero image in the title page. The live playback candidate renders the current video texture and the visible glass patches together, with direct HDR and device fallback. Progressive Blur now affects the status and toolbar region based on scroll. Android CI exercises changing video colors under an already-open patch. Reno10 optical, HDR and GPU behavior remain pending.

## 2026-12-05 — Series route emulator disconnect

Run 47481103264 completed 39 Android tests without a failure, then lost the emulator in the series detail journey. The earlier PixelCopy failure did not recur. Removed redundant capture on the nested hero surfaces and gave each route its own backdrop lifetime. CI now collects explicit step markers and reports host memory or emulator process errors when available.

## 2026-12-05 — Dock masked page color and the CI emulator lost graphics buffers

The live Player dock installed an opaque fill ahead of the glass material for its grouped and standalone controls. brrMusic uses a transparent base with a theme tint and a single glass shadow. Player now follows that arrangement and exercises it against a synthetic warm backdrop. Runs 399 and 400 showed invalid color buffers before the test device disconnected in the Cinema route. The art pull now scales only the artwork drawing and CI uses the supported SwiftShader mode with Vulkan disabled. Real Reno10 optics and motion remain to be checked.

## 2026-12-04 — First local video still unavailable and Android runner disconnected

Run 47389043478 reached the Android 15 suite. The H.264 path decoded a first frame but returned a null PixelCopy still. Later, the emulator disconnected during the Cinema UI test. SurfaceFlinger latching after the decoder callback is a plausible cause of the first failure. The disconnect cause is unconfirmed. Video capture now retries within one bounded interaction. CI collects emulator and crash logs before reporting the signed gate.

## 2026-12-04 — Legacy top pull, dock switch and ambiguous yearless matches

- v0.1.397 used a scan gesture on Home, platform stretch on title pages and separate dock animations. The production Compose routes now run a visual-only brrMusic spring and one dock transition based on actual consumed vertical scroll. Android instrumentation covers both gestures. Recheck optical and motion timing on Reno10.
- Yearless exact-name matching took the first result when several distinct IMDb IDs matched. The automatic path now requires a unique result. The catalogue regression fixture covers two Heat releases and a confirmed year. Users can still correct ambiguous matches manually.

## 2026-11-29 — H-089: Checkout-free publisher omitted repository target

- **Evidence:** CI #353 passed every Android, Python, JVM, offline/privacy/license/ABI/alignment, Room v1–v6, unsigned-release and isolated-signing gate. The publish job then failed at `gh release create` with `fatal: not a git repository`.
- **Root cause and confidence:** High. The publishe