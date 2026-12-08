Warning: truncated output (original token count: 117236)
Total output lines: 2534

# Development log

2026-12-08 — CI 443 (`47985134103`) verified app/JVM source and offline playback; ARM64 run 28 (`47985134149`) succeeded for commit `9553d2ec9f6ee7f76b1895f79917080b3f65debf`. The Search y clamp alone did not move the field: its test still reports resting=148/floating=148 and the post-scroll screenshot shows the field fixed at y=148 with content moving underneath. The current follow-up makes the placeholder a regular `LazyColumn.item` so global position tracks scroll, then clamps the sibling overlay to the status-bar inset. Shard 1 failed the G08 initial tint count; the test now waits 450 ms for the mount-time material reveal before measuring. Shard 0 was still in R8 launch when inspected; complete its result.

2026-12-08 — CI 442 (`47983745196`) on diagnostic commit `1afdc53ae40a03166647c0254d511f7b5c253707` passed source/JVM and offline playback, but the Search UI test showed the list scrolled and the field overlay vanished beyond the viewport; its accessibility bounds remained at 148 px. The captured `search-after-scroll.png` confirms cards moved while the field was absent. A production source fix now clamps the overlay y position to at least the status-bar inset and continues deriving float progress from that clamped position. Android CI also recorded a Pixel Launcher ANR and unrelated route/playback assertion failures on shard 0, plus one search-journey failure on shard 1 with no assertion details; rerun before attributing these to app source. No device/Reno performance evidence.

2026-12-08 — CI 441 (`47982489746`) on `58e2e733a89033dbc00f8818f4a2194bbdf0f15c` confirms the G08 test now passes after waiting for the pill spring to settle; shard 1 passed. The G21 test now scrolls after dismissing IME, but fails the floating-position assertion, so G21 is not verified. Shard 0 separately reports `playerOverlayFollowsTransportControllerVisibility`: Playback speed was absent during its 4-second lookup; investigate via retry before changing playback code. The next diagnostic test records the actual resting/floating field bounds and captures the post-scroll screen before asserting. Android app/JVM verification and offline playback passed. No new ARM64 workflow was triggered for this instrumentation-only change; the app source is unchanged from the successful ARM64 run 27.

2026-12-08 — G21 Search overlay and material are on main at `3342dcf8371ca4fc147957661bdb92d1433eecbb`; Kotlin correction is on main at `2a2699c00081ee0334fdda9b01473d1c905c5382`. CI 439 (`47979761229`) failed compiling the earlier G21 commit. CI 440 (`47980608940`) compiled the corrected source and passed JVM/source checks and offline playback, but shard 1 failed a G08 tint-pixel assertion sampled during the selection spring and shard 2 failed G21 scroll setup because Search's IME reduced usable list space. The saved G08 capture shows Movies tinted and Home visually neutral after settling. The regression now dismisses the keyboard before testing Search scroll/reverse, and the G08 test waits 560 ms after drag to measure the stable destination. Python tests pass 79/79; py_compile and diff hygiene pass. ARM64 development APK run 27 (`47980608955`) succeeded and emitted an installable artifact; no signed release was initiated. CI 438 remains queued with zero jobs since 2026-12-07 19:29 UTC. Next: commit the two test fixes and handoff updates, poll fresh CI to success, then inspect Search captures. No Reno10/device performance evidence.

2026-12-07 — User authorized documentation handoff for one separate ChatGPT Work execution prompt and three internal UI-fidelity batches. Read `docs/ui-fidelity/UI_FIDELITY_MASTER_PLAN.md` and linked specification/checklist/evidence/ledger/launch prompt; original Issue #9 audit preserved verbatim. Goal is one-to-one observable Apple TV fidelity on Android, especially lower-dock compound refraction, finger-following haze, hold/drag, floating Search/top-edge blur, transitions and full typography/icon/layout, with lawful assets/local-first constraints. User launches implementation separately with six original videos. Do not interrupt the existing agent, overwrite changes, or begin implementation solely because docs exist. Baseline current main, reconcile overlapping work, then proceed through all internal batches and record measured results. Documentation-only commit; no app changes/build/device/release test; physical acceptance pending.

2026-12-06 — CI 47677246034 passed native preparation, Room v1–v6 export/validation, offline NextLib policy, JVM tests and optimized unsigned APK verification. Android 15 passed 60/61; `rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails` looked for the settings avatar after selecting Home, but Home intentionally retained its catalogue scroll offset. The failure snapshot showed the Home content at a scrolled position and no `Open settings` semantics. Updated the synthetic journey to reverse-scroll up to four times, waiting for the real settings action before clicking, and extended the static source contract; this preserves the no-rescan assertion. Screenshot review confirmed the artifact's bottom-sheet image belongs to the isolated selector component test; the production route already passes `inline = true`. Added an integrated More → Subtitles → Back UI journey and a live-glass screenshot so CI verifies the actual nested menu. No production UI code changed. Commit `424a7a2` contains the test corrections. Local Android-test Kotlin compilation and JVM tasks pass (24s with Cloud network permission; Gradle could not enumerate a wildcard address under the default sandbox); Python 77/77 and `git diff --check` pass. The fresh Android run is pending. Signing/publication were skipped, so v0.1.409 remains latest; Reno10 checks remain unverified. Next push `424a7a2` and run the full signed workflow.

2026-12-06 — CI run 47675969944 passed release preparation and executed all 61 Android 15 tests, with 59 passing and the emulator still connected. The live Glass test correctly detected the red decoded frame but waited beyond the end of the 10-second red segment before seeing blue. It now seeks to the blue segment after validating the red frame and open patch. The remaining dock test failure is an accessibility-node issue: the captured screenshot shows collapsed Home/Search, while the test only considered each description node rather than its clickable parent. The helper now walks to and invokes the parent. Android-test Kotlin compilation and JVM tasks pass locally; all 75 Python checks and `git diff --check` pass. Diagnostics are preserved in the artifact. No APK was signed/published; v0.1.409 remains latest. Next run full signed CI.

2026-12-06 — CI run 47673926369 built the optimized unsigned candidate and passed release preparation, but Android 15 did not complete its 61-test suite. The live-glass check failed to observe a red frame, the nested player menu check incorrectly looked for the screen header, and the emulator went offline while the library search test was running (37/61 completed). The archived run reported QEMU “invalid color buffer” errors after the disconnect; it does not establish whether the test or emulator caused the renderer loss. Changed the glass regression to sample the actual GLSurfaceView output with reduced-size PixelCopy, a 3×3 interior grid, and a longer red fixture that is paused only after a visible red frame. The nested menu assertion now checks the `Full screen` action. Local Android-test Kotlin compilation and JVM task pass. All 75 Python contracts and `git diff --check` pass. Emulator, crash, milestone, ADB-device and host OOM diagnostics are now retained in the Android test artifact for the next run. No APK was signed/published; v0.1.409 remains the latest release. Next run full signed CI and inspect any Android emulator diagnostics.

2026-12-06 — Fix commit `3a4ad36` follows CI run 47671819227, which passed native packaging, Room v1–v6, offline policy, JVM and optimized unsigned release checks, but Android 15 passed 58/61 tests. The dock screenshot displayed the Home/Search endpoints while its check encountered an inactive duplicate accessibility node; the player test clicked Lock during the controls' return from the Video menu; the Glass test sampled pixel (1,1), outside the blue video region. Updated the dock test to inspect all matching nodes and activate Home, retry player actions against fresh accessible nodes, and sample a 3×3 interior frame patch. The player now resets its idle epoch after fullscreen selection and names the state for all menus. Local Android-test compilation, JVM tests, 75 Python contracts and `git diff --check` pass. No APK was signed. Next: run the complete signed workflow and inspect the downloaded release.

2026-12-06 — CI #415 passed production packaging, Room v1–v6, offline policy, JVM and optimized release checks; Android 15 passed 60/61 tests. The only failure was the Cinema dock regression, whose captured Home screen did not move after the center swipe. The synthetic fixture held only two movies, leaving less vertical scroll range than the 28 dp collapse threshold. Added a synthetic Continue Watching shelf via a local resume checkpoint so the test scrolls a real overflowing list. The shared helper still keeps its touch start above the dock. No production UI change. Local Android-test compilation, JVM task, all 75 Python checks and `git diff --check` pass. Next rerun full Android and signing gates; no APK has been signed or published.

2026-12-06 — CI #414 passed native packaging, Room v1–v6, offline policy, JVM and optimized release APK checks. Android 15 passed 60/61 tests; the sole failure remained the Cinema Home collapse test. Its detailed frame showed the upward swipe starting at y=548 while the dock hit area began above that point, leaving Movies/Shows visible in the full rail. The shared real-swipe helper now reserves the viewport's bottom quarter for dock plus navigation inset, so the gesture starts on the catalogue. No production UI change. Next locally recompile the Android tests, run source checks, and repeat the signed workflow. No APK was signed or published; Reno10 remains unverified.

2026-12-06 — CI #413 confirmed the player menu correction and all 16 playback checks pass, but the Cinema dock regression still did not reach clickable Home/Search corner actions. The accessibility snapshot showed Home remained on screen, with no Details back action, so the previous hero-click explanation was not the cause of this run. The x=8 edge swipe could not reliably scroll the short synthetic Home layout. Updated the test to use the same center-page vertical gesture already used by the production dock-collapse regression, and save the failure frame plus visible Movies/Shows label bounds. Local Android-test Kotlin compilation and JVM task pass; all 75 Python checks pass. Next run Android 15 and the signed release workflow. v0.1.409 remains the latest public release; Reno10 checks remain pending.

2026-12-06 — CI #412 verified the player-menu timeout correction: all 16 local playback tests passed. One dock test still failed, with the Android accessibility snapshot showing that its upward swipe had opened Amélie details. The automated gesture began on the clickable feature hero and did not reliably scroll the short synthetic home page. Moved this collapse-only test gesture to the page gutter and added Home/Search clickability, bounds and active-title diagnostics. The dock assertion now scopes full-tab labels to the bottom region. Next run the full Android 15 and signing gates.

2026-12-06 — Traced the two Android 15 failures in CI #411. Opening the speed selector could race a previously started three-second player timeout, so every top-level player menu now restores control visibility and advances the interaction epoch before showing. The Home/Search dock regression had used a whole-tree search for a tab label; it now checks that full-tab labels are absent specifically in the dock region while retaining the endpoint-position checks. Locally compiled the development app and Android tests, passed JVM tests and all 75 Python source checks. Full emulator and signing validation are pending; no release was published. Next run the complete Android 15 suite and signed release workflow.

2026-12-06 — Reviewed the phone transport dimensions before publication. The main action now uses a 56 dp icon button and original Play, Pause and Replay vectors, with a localized Replay label. This leaves the glyph room at phone sizes.

2026-12-06 — Verified public Wiki identity/portrait data for Bugonia and Heat. Movie portrait lookup now records its cooldown after completing the optional request, repairs eligible legacy credits, and resolves Commons normalization and redirects while retaining licensing checks. The TVmaze path is unaffected.

2026-12-06 — Title detail draws a shorter softened top band into the page source before toolbar and corner dock lenses sample it. The pinned title remains a separate foreground layer. The dock transfers its endpoint glyphs from measured anchors before the rail fades, and Files uses the existing elastic dropdown. Verify on Android and on the physical screen.

2026-12-06 — Added three-second playback controls, a circular lock and transport, touch seeks and temporary 2×, an anchored nested optical menu, and independent caption style/position. Explicit subtitle import copies a bounded supported file to private storage; Download opens the official provider in the system browser. Player glass takes the current video texture and inherits shared appearance inputs. HDR/Dolby Vision retain the direct decoder path. Android validation and phone measurements are pending.

2026-12-06 — The signed development workflow built brrPlayer Dev v0.1.9 from b66ab9a in 4m21s. Local compilation, 87 JVM tests and 75 Python checks passed. The downloaded ARM64 APK matched its checksum and permanent certificate. Phone appearance remains unverified. [Workflow](https://github.com/Batmancpu/Player/actions/runs/47609987598) · [Signed artifact](https://github.com/Batmancpu/Player/actions/runs/47609987598/artifacts/15970922346)

2026-12-06 — Implemented the scoped iPad-inspired timeline update. A custom 5 dp continuous track keeps elapsed and duration labels, a 48 dp seek target, and the existing Material3 range semantics and seek-on-release handler. The idle thumb disappears and press, drag or focus uses a circular indicator with the live video source when available. Playback engine and caption controls carry forward. The broader Arc phone layout, nested menu and caption changes have a separate implementation handoff. Next validate the optimized device build and compare proportions and motion on Reno10.

2026-12-05 — Published production v0.1.409 from df974c9 in run 47543021408. Full CI, signing and release publication took 9m53s. All 61 Android 15 tests, 87 JVM tests and 75 source checks passed, including Bugonia search and Play, the two dock states, clear material, and live red-to-blue playback glass. Downloaded the public APK and verified tag, APK size 21,001,405 bytes, SHA-256 `28bbb8eab2370019bf52994651ce836dd5d5cb1352143eb99f855b93d886846f`, ARM64, 16 KiB alignment, privacy and native notices. The permanent signing certificate and all eight native ARM64 libraries match v0.1.404. Current-source signed development run 47543044080 took 5m36s. The exact Reno10 Bugonia trigger and physical motion and artwork rendering remain unverified.

2026-12-05 — CI 408 verified the new dock pixel region and Bugonia regression. The pre-existing live playback fixture failed to observe the initial red frame. It previously computed its sample after main-thread idleness, before the decoder or GL viewport was guaranteed ready, while the player remained paused during initial surface attachment. It now starts the fixture, pauses on the decoder's first-frame event, verifies the viewport and samples red before checking blue during continued playback. Production decoder and rendering code are unchanged.

2026-12-05 — CI 407 passed 60 of 61 Android cases, including the Bugonia credits fixture and the expanded and corner dock journeys. The clear-material test still sampled one pixel using placement learned from the detached Search geometry. Wait for the composed frame and check a bounded sample inside the new capsule. Added a synthetic screenshot and pixel diagnostics so any further failure can distinguish layout from material. The test still uses its original warmth threshold and opaque fallback would fail.

2026-12-05 — Removed the detached Search option and placed Search with Home, Movies and Shows. The dock's spring now drives rail stretch, glyph handoff and both corner controls. Layer properties interpolate without per-frame composition or placement. The brrMusic-derived jelly follows drags on the entire dock. The title poster applies spatial blur to the existing artwork layer and keeps the tone fade fixed at the title boundary while the poster moves. Unsupported or reduced-blur paths keep the fixed tone fade. Next verify the synthetic details and dock journeys in one signed workflow.

2026-12-05 — The reported Bugonia crash prompted a review of the title and Search paths. Opening a film with a malformed cached credits timestamp could throw a ClassCastException from an optional coroutine. Unavailable SAF artwork parent checks also needed to fail safely without dropping tree bounds. Hardened both paths and added a deterministic Bugonia search, detail and Play journey. The fixture does not establish the cause of the reported phone crash.

2026-12-05 — CI 406 completed comprehensive validation in 12m13s, including an unsigned optimized production candidate, all 60 Android tests and the optimized launch. The separately manually requested signed ARM64 development build completed in 3m57s from 9636ee4, run 47515533333. Verified the downloaded APK, package, ABI, alignment, licenses and permanent signature. Its SHA-256 is `6799ff9bda89f66fb54f4e8217aa0d907b71411b36181fc7026d7ad575a42b41`.

2026-12-05 — The corrective commit's ARM64 measurements were 5m58s cold and 3m28s with exact native and Gradle cache hits. The warm artifact restored 30 tasks, passed download verification, and matched all eight v0.1.404 ARM64 libraries byte for byte. Added the optional isolated signer to the manually requested development workflow so it produces an upgradeable development-package APK without invoking production release validation or exposing the existing signing secrets to Gradle. Added a workflow isolation regression. Next verify and time the signed device artifact.

2026-12-05 — Fast ARM64 cold completed in 9m16s end to end, and the first native cache hit in 5m19s. The subsequent run restored the same basic Gradle cache populated by the native producer, then hit Maven Central HTTP 429 when needed app dependencies were absent. The open-source cache now scopes Gradle dependencies/transforms/task outputs to each workflow and job. Dependency repository transport failures receive bounded retries. The native cache remains unchanged and valid.

2026-12-05 — Signed v0.1.404 from 56a5735 passed all 60 Android tests and permanent signing. The published APK download confirmed the expected tag, ARM64 and certificate. CI audit found 40m35s–52m45s across recent signed runs, including repeated four-ABI source compile during instrumentation, verification and forced Room export. Added a separate optimized ARM64 development workflow and an exact native payload cache. Comprehensive verification and instrumentation now share one producer and run in parallel. Release signing still waits for both. Baseline and measurement method are in docs/CI_BUILD_PERFORMANCE.md.

2026-12-05 — CI 403 verified the live texture color change and playback rotation. The shared dock container did not reach its collapsed state in the Cinema fixture. Android then lost the emulator after the season popup opened. Restored the measured Cinema endpoint path with a stronger source-derived spring and an arc on the endpoint travel. The season popup uses inset material without replaying the live list across windows. The release is gated on the full test suite.

2026-12-05 — Added a single decoder SurfaceTexture and GLES composer for SDR playback. The current texture feeds both the video and scissored menu/control patches. HDR and renderer failures keep direct local playback. Removed PixelCopy from production. The instrumentation fixture proves that an open patch changes after a cut without reopening it. Kotlin, JVM and source checks passed before the final viewport-coordinate refinement. Android CI and Reno10 validation remain pending.

2026-12-05 — Cinema uses the brrMusic floating-tab transition for Home and Search at opposite edges, spring-anchored draggable menus, artwork-only zoom with reserved space, and progressive top-edge blur. Grouped settings rows and the capsule switch follow the brrMusic reference, and appearance previews respond to slider edits before persistence. Android CI and Reno10 interaction validation remain pending.

2026-12-05 — Published signed ARM64 v0.1.402 from f75577a. All 59 Android 15 tests, 87 JVM and 71 Python checks passed. The optimized build launched, and the R8, Room, license, release manifest and signing checks passed. Downloaded the public APK and verified tag target, package, version, SHA-256 and permanent certificate. APK size 20,980,869 bytes, SHA-256 `12f53e386bd70681fc71256c798cf616d7ad2a0b50fa4657833288ae381022c0`. The emulator confirmed synthetic local playback, rotation, the transparent dock, artwork pull without rescan, and series season selection. Reno10 in-place install and hardware measurements remain pending. [Workflow](https://github.com/Batmancpu/Player/actions/runs/47482665625) · [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.402/brrPlayer-release-402.apk)

2026-12-05 — CI 401 passed the first-frame still and reached 39 of 59 Android tests before the emulator disconnected during the series detail test. Removed the second capture inside recorded library artwork. Hero actions use the shared lightweight material and the transparent dock samples one route-owned layer. The dock no longer exports a second glass surface into its selector. Added synthetic UI milestone and host crash reporting to distinguish source and runner failures.

2026-12-05 — The dock now uses the already authorized brrMusic transparent fill, theme-tinted optics, single shadow and selected accent. This affects the grouped rail, separate Search and moving corner controls. The spring applies uniform scaling only to artwork and no longer places the scroll container in a hardware layer. Runs 399 and 400 lost the emulator in the same rebuilt library test and logged invalid graphics buffers. CI now uses supported SwiftShader mode with Vulkan disabled and verifies that a warm background remains visible through the live dock. Preserved the branding maintenance already on main.

## 2026-12-04 — Amber glass brand refresh

2026-12-04 — User approved the orange/amber glass clapperboard (no center play symbol) as the default brrPlayer identity. The exact approved artwork is cropped to transparent edges and encoded as a 256×256 WebP for the launcher, round launcher, Android 12+ splash and README. Adaptive light/dark backplates and API 33+ monochrome vector use the same clapperboard silhouette. Editable simplified amber/monochrome SVGs and the previous artwork are retained outside the APK. Package, signer, playback, permissions and UI controls are unchanged. Static resource checks added; Android CI and Reno10 launcher/splash/themed-icon verification remain pending. No standalone release requested or published.

The runtime uses one compact shared WebP (Git blob 474cde3ce280a00291742f123e5a0452ae8c50a6), not separate per-density bitmaps. The v26 adaptive fallback remains; the v33 overrides supply a single-color vector. Startup uses the same art with mask-safe inset on the dark cinematic surface. The repo retains the old PNGs in `docs/branding/archive/`; the SVGs are simplified editable alternatives, not exact vector traces. Next: inspect CI on this commit and verify all mask variants on the actual Reno10.

2026-12-04 — CI 47389043478 ran 58 Android tests until the emulator went offline. An earlier test observed a decoded frame without a PixelCopy still. Added three maximum event-driven attempts spaced 45 ms, disabled the unconsumed backdrop capture while Settings and Files are shown, and retained emulator/crash logs as synthetic CI diagnostics. The certificate and release manifest remain gated.

2026-12-04 — Integrated visual-only, interruptible brrMusic artwork zoom on Home and Details. Replaced the independent dock swap with one spring driven by consumed vertical scroll. Ported the reference clear-glass defaults supported by Backdrop 2.0.2, resting indicator defaults, separate Search, searchable appearance settings and bounded appearance-only presets. Added indexed Files, local marks and multiple-edition browsing. Scoped NFO to validated movie/show siblings and required an unambiguous automatic identity. Artwork falls through local, remote and generated sources. Kotlin/Android test compilation and Android 15 signed CI are the verification gates.

2026-12-04 — Signed v0.1.388 includes brrMusic-derived navigation, the artist-inspired title reveal and the season picker. Added real touch handling and scrolling to track selection, visible buffering, and correct pause/replay transport behavior. The Android test now physically taps the subtitle row. Reviewed LibVLC 3.7.8 as a candidate behind the existing skin. Next verify Android and ship one signed run.

2026-12-03 — Restored the brrMusic-derived collapsing navigation on the live library and adapted the artist title reveal and season pill interaction. Cinemeta caches title logos, cast, trailers and episode art. Season artwork uses a representative episode still or the show poster. Local episode identity controls Play. Verify the dated-series parser, metadata cache and Android UI.

2026-12-03 — Corrected release-tag truncation to keep the filename prefix. JVM tests caught a substring call that retained the suffix. Standalone Kotlin compilation and six filename fixtures pass. Rerun Android and release verification.

2026-12-03 — All 49 Android 15 tests passed with the FreeType mirror. The release runner then hit repeated Fontconfig origin 503s. Pinned its unchanged 2.16.0 archive on the OSU mirror using the upstream SHA-256 reported by Buildroot. Verify and sign the release.

2026-12-03 — The signed workflow hit repeated 504s downloading FreeType and one corrupted emulator download. Switched the unchanged FreeType 2.14.1 source archive to the OSU mirror with SHA-256 verification against the official release bytes. Rerun the release gates.

2026-12-03 — Made the guarded cache write explicitly return Unit so the automatic no-write path and manual save share one return type. Rerun Android CI.

2026-12-03 — Automatically enrich loaded and rescanned titles via Cinemeta. The parser strips release suffixes and recognizes compact years. Manual picks take precedence. Details can show a playable local video frame alongside the fetched art. Reviewed [Plex movie naming](https://support.plex.tv/articles/naming-and-organizing-your-movie-media-files/) and [GuessIt](https://github.com/guessit-io/guessit) and selected AndroidLiquidGlass 2.0.2 for a later device comparison. Next verify parser, Android CI and signed release.

2026-12-03 — Restored the listener import reported missing by CI. Rerun the signed workflow.

2026-12-03 — The rebuilt title page now lists Cinemeta matches with posters and years and saves artwork only after the user picks a result. Verified live Blade Runner results and all 71 source checks. Added synthetic result ranking, malformed ID and selected-listing coverage. Next verify Android CI and publish the signed update.

2026-12-01 — Reviewed the emulator library screenshot and corrected inherited black text on the dark background. Verify the new screenshot and accessible switch in the same signed build.

2026-12-01 — Made the Glass settings row an accessible switch with visible state. The initial emulator run reached Manage but could not identify the unlabelled switch. Rerun the interaction test using its visible label.

2026-12-01 — Restored the speed menu material import after Android CI reported an unresolved reference. Rerun Android instrumentation and signed release gates.

2026-12-01 — Added a shared source-backed glass material for the new navigation, feature actions and floating playback panels. Library filtering runs off the interface thread. Extended the Android test to toggle Glass on the new route. Verify APK and synthetic screenshots in CI.

2026-12-01 — The user reported broken search and Glass after v0.1.363 and requested a fresh app. Cinema replaces the production library, title details, search, navigation, folder setup and settings. SAF, catalogue storage, decoder compatibility and shipment plumbing carry forward. Added Android instrumentation on the new library search and navigation route. Verify the replacement in Android CI before publishing.

2026-12-01 — Run 46676832355 completed all 48 Android 15 tests and timed out during optimized build verification after a cold native build. Raised the instrumentation job budget to 55 minutes. Rerun the gated release.

2026-12-01 — Scoped Cinemeta listings to the selected folder, clear them on folder retirement, and updated catalogue copy, dependency notices and privacy guidance. Added deterministic lookup coverage. Verify with Android CI.

2026-12-01 — Separated source and consumer Glass layers, gave fetched art priority over generated frames, and updated the Android merged-manifest test and README. Android verification pending.

2026-12-01 — Title details now offer an explicit Cinemeta lookup. The parsed title and media type enter search. Matched listings add a synopsis, genres, poster and backdrop. Local artwork takes priority and playback remains local. The featured hero is taller and uses the existing Glass material on Details. This supersedes D-039 for title lookup and artwork only. All 71 Python contracts passed. Next verify the Android build and the OPPO handset experience.

## 2026-11-30 — Bring the library search and actions into the Glass system

Added a shared `glassControl` modifier built on the existing licensed Backdrop renderer, with a translucent surface tint and explicit solid fallback. Applied it to the library search field and Manage/Rescan actions; this makes the first library interaction surfaces use the same material family as the dock while preserving offline behavior and avoiding added dependencies. Android compilation, screenshot review, accessibility, and Reno10 performance are pending CI/device evidence. Next: extend the same interaction language to details and player menus, then inspect real integrated screenshots before deciding whether to adjust renderer parameters.


## 2026-11-29 — Publish verified brrPlayer v0.1.354 phone-test candidate

CI #354 (`46278088462`, commit `77e00a7`) completed successfully. Android instrumentation passed 47/47; R8 launch passed; all 71 Python source contracts and JVM tests passed. Debug/benchmark builds passed. NextLib offline policy, benchmark ABI and 16 KiB alignment, native license/privacy manifest checks, Room v1–v6 export/validation, and unsigned arm64 Release inspection passed. The isolated signer checked the permanent JKS and signed APK; the contents-write publisher used explicit `--repo "$GITHUB_REPOSITORY"` and created the Release.

Published [brrPlayer v0.1.354](https://github.com/Batmancpu/Player/releases/tag/v0.1.354), versionCode 354, asset `brrPlayer-release-354.apk`, size 20,697,682 bytes. APK SHA-256: `0647e783c72fd8d4d5a843bfcd3b568f8814bd9983bf9f1297265b9cdaf02e06`. Certificate SHA-256 remains `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. This is a signed phone-test candidate, not actual CPH2531 acceptance or performance evidence; no FPS, codec breadth, battery/thermal claim is made.


## 2026-11-29 — Pass candidate validation and fix checkout-free release publishing

CI #353 (`46271382964`, source `99733d3`) passed 47/47 Android 15 tests, R8 optimized launch, all 71 Python source contracts, JVM tests, debug/benchmark builds, NextLib offline-policy verification, benchmark ABI and 16 KiB alignment, native license/privacy checks, and Room v1–v6 export/structural comparison. It built and validated the unsigned arm64 Release APK. The isolated signer then passed alignment, permanent JKS identity, APK signature and certificate SHA-256 checks. Signed candidate artifact size is 20,697,682 bytes; APK SHA-256 is `1ef666cd85bf18fcbc28627004bd7d693ef6b86fd4de18bf4a79680824416d91`. Certificate SHA-256 matches the permanent identity `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.

Publication alone failed. The publisher job deliberately has no checkout and calls `gh release create` without a repository argument, so GitHub CLI exits with “not a git repository.” No Release/tag was created and no APK is published. Add `--repo "$GITHUB_REPOSITORY"` to the command and a static regression assertion, then run the corrected release-gated pipeline. No app/runtime code changes.

## 2026-11-29 — Make macrobenchmark prose contract case-insensitive

CI #351 (`46268484779`, commit `ae868a9`) passed its 47 Android 15 instrumentation tests and optimized R8 launch smoke, then the release verifier failed one of 71 Python checks. `test_player_seek_journeys_compare_glass_and_capture_peak_memory` searched for lowercase `peak app memory`, while the guide starts the same sentence with `Peak app memory`. This is an assertion case mismatch; the guide is accurate, and no app code or runtime behavior failed.

Changed the source contract to normalize the guide with `.lower()` before matching. Materialized the exact files from current main in `/tmp/brrplayer-macrocheck`; all seven `test_macrobenchmark_setup` checks pass locally after the correction. CI #352 started before this assertion fix and is expected to evaluate its old test source. The next release-gated run must pass the full source suite and remaining privacy/schema/license/size/alignment/signing stages. No APK has been published.

## 2026-11-29 — Wait for visible details action before requiring scroll

CI #350 (commit d5a9d93) executed all 47 Android 15 tests; 46 passed. The only failure was the new hide-title test: its helper immediately demanded a forward-scroll action after detecting the details pane, even though the single-title details content fits in the synthetic viewport. The failure snapshot showed “Hide from brrPlayer” already visible at y=555–573 within the safe app bounds, while no scrollable node existed. This is a test timing/assumption defect; the snapshot is evidence the product action was reachable, not device acceptance.

Updated the helper to allow ModalBottomSheet/LazyColumn accessibility semantics to settle for up to one second and return when the target action is visible. It requests forward scrolling only when the action remains offscreen. Release-workflow static tests (4/4) and YAML parsing pass locally. CI #351 began before this fix and may repeat the old failure. The next release-gated run must verify the updated instrumentation and all downstream release checks. No APK has been published.


This is the chronological record of work actually performed. Planned work belongs in `docs/ROADMAP.md`; never record a plan as completed implementation.

## 2026-11-29 — Correct the apksigner command assertion in the new release guard

Review after release-triggered run #350 started found a deterministic mismatch in the new static test: it searched for the literal `apksigner sign`, but the workflow correctly invokes `"$tools/apksigner" sign`. The corresponding verify assertion had the same mismatch. Updated both assertions to match the path-qualified executable command. This is a test-only change; the release command, permanent key, app code and package are unchanged.

CI #349 had passed 47/47 Android 15 tests, R8 launch, offline/privacy/license/ABI checks, and Room v1–v6 export. Run #350 is still bound to the preceding commit and may fail at the static fixture step after its instrumentation job; the corrected release-triggered run is queued by this follow-up. No APK has been published.

## 2026-11-29 — Verify Room v6 and isolate final release signing

CI #349 (`46259917351`, source `eccd446`) passed 47/47 Android 15 integration tests, R8 optimized first-launch, release-checker Python fixtures, JVM tests, debug/benchmark builds, generated NextLib offline-policy validation, benchmark native ABI and license/privacy manifest checks, serialized KSP schema export, and Room v1–v6 structural validation. The release-like benchmark package measured 40,516,283 bytes across arm64-v8a and x86_64. This is a CI artifact size, not the single-ABI release size and not a handset performance result.

The exact generated Room v6 `hidden_media` snapshot is checked in. It contains only the tree URI and SAF document ID; `indexed_media` preserves all v5 fields. H-083's shared KSP output race and H-085's modal dismissal test timing are verified fixed by this run.

The workflow now performs source build and validation with read-only contents permissions and no signing secrets. It builds an unsigned arm64 Release candidate only after all checks, then a separate job downloads that artifact, verifies 16 KiB native-library alignment, signs with the existing JKS, and verifies the permanent certificate. A final job alone receives contents-write permission and publishes the signed APK. Static tests guard these boundaries; the release workflow itself is pending its release-triggered run. CI #349 produced no Release APK.

Privacy remains offline-only: one persisted read-only SAF tree, no Internet/provider/credentials/telemetry/cloud/backup or source-file writes. Real CPH2531 visuals, playback compatibility, 60/120-Hz timing, battery, thermals and acceptance are still unverified.

## 2026-11-29 — Wait for the hide-confirmation sheet to dismiss in the UI test

CI #348 (46258309276) compiled the missing `com.mangoloads.player.R` import and completed 46/47 Android 15 instrumentation tests. The only failure was `hidingATitleExplainsOriginalFilesStayUntouchedAndRequiresConfirmation`: after tapping **Keep library**, the test began its second accessibility scroll before the confirmation ModalBottomSheet had left the active window. The failure snapshot still contained the confirmation dialog and its two controls; it did not show a production hide failure.

The test now waits until the confirmation label is absent and the details sheet's **Play video** action is visible before scrolling again. This is instrumentation synchronization only; app runtime code is unchanged. CI stopped before R8/KSP/schema/privacy/license/size gates, so the Room writer fix remains unverified. No APK was created.


## 2026-11-29 — Fix missing app resource import in Android instrumentation

CI #346 (46253602796) completed its Room/SAF job with a Kotlin Android-test compilation error in `PreviewUiAndroidTest.kt:781`: unresolved reference `R` in the accessible details-pane assertion. The new accessibility test referenced `R.string.catalogue_detail_pane_title` without importing the app's generated resource class, so no instrumentation assertions ran. Added `import com.mangoloads.player.R`; this changes test compilation only, not app runtime behavior.

CI #347 (46256530259) had started from the same pre-import source before this fix. It is not evidence for this correction; the next full run must compile and execute the details/hide journey and then continue through the Room v6 schema and offline/security gates. This environment cannot run local Gradle/Android commands. No APK was published; v0.1.272 remains latest.


## 2026-11-29 — Serialize Room schema writers after CI exposed a v6 race

CI #345 (46252459380) passed all 47 Android 15 instrumentation tests and launched the R8-optimized first-run screen. The verification job then failed in :app:kspDebugKotlin. KSP reported a generated Room v6 JSON document ending immediately after database version 6 and identityHash. Debug, benchmark and Release variants all write Room history to the same app/schemas directory; the truncated generated v6 snapshot and overlapping variant task graph identify a schema-writer race. Unit/build and all later schema/privacy/license/ABI/size checks were skipped. No signed APK was created.

Ordered kspDebugKotlin before kspBenchmarkKotlin, then both before kspReleaseKotlin, using task ordering only. A regression asserts these constraints. This preserves a canonical Room snapshot directory while preventing concurrent variant writers. Check in the exact generated v6 snapshot only after every structural schema assertion passes.

This workspace has no usable local Gradle/Android execution environment; the Kotlin Gradle configuration and regression await the next full GitHub Actions run. CI #346 is queued on the pre-fix source and will be superseded by this main correction. No Release APK; v0.1.272 remains latest. Next: inspect the new run, copy the generated schema exactly after all gates pass, then isolate release signing credentials before the one final signed release.

## 2026-11-29 — Release signing workflow security finding

Review found that a requested-release job writes signing secrets to GITHUB_ENV before running project-controlled Gradle and verification code. This creates an avoidable key/password exposure path during builds; no evidence shows that the key has been accessed or leaked. Tracked as H-082. After restoring green CI, build and verify unsigned output in a read-only job, sign in a no-checkout/no-Gradle job with secrets scoped to one step, and publish in a separate contents-write job that has no signing secrets.


## 2026-11-29 — Expose the title-details pane to accessibility and deterministic scrolling

CI #344 (`46250836504`, commit `3c4969a`) completed 46/47 Android 15 tests. The Movies-grid correction now opened Details successfully, but the test's gesture fallback could dismiss the modal before it clicked “Hide from brrPlayer”; the final synthetic accessibility snapshot showed the underlying catalogue. No production UI defect is established by this result.

The details LazyColumn now has a descriptive `paneTitle` semantic naming the selected title. The test asserts that pane is exposed and advances only its accessibility scroll action; it no longer sends a generic swipe when locating details actions. Failure snapshots now include pane and scrollable nodes, making future provider/layout issues easier to diagnose. This improves screen-reader context and avoids unreliable test gestures. Media behavior, permissions, playback and privacy boundaries are unchanged.

CI #345 (`46252459380`) is running the parent before this change; it contains the schema log but not the pane fix. The follow-up full run must verify this pane plus playback cancellation and the complete test/privacy/license/size gates. No APK; v0.1.272 remains latest. Next: inspect that full run and copy the exact validated KSP v6 JSON only after all gates pass.


## 2026-11-29 — Move playback selection off main and cancel obsolete requests

Source review found that opening a title synchronously searched the indexed media list, parsed and sorted recognized episodes for previous/next actions, and matched adjacent caption files before playback work began. These O(n) / O(n log n) operations could stall a large library at the primary Play action.

The main update adds LocalPlaybackSelection, which resolves the requested video, same-parent supported subtitles, and episode neighbors on cancellable Dispatchers.Default work. The view model enters a coroutine before this work, and the index, neighbor, and sidecar loops check cancellation every 256 rows. A follow-up cancels the previous selection job when a new title is requested or playback closes, preventing stale requests from competing for worker time after a rapid tap, close, or folder change. SAF grant/ancestry validation remains on the existing IO path, and the original folder remains read-only.

JVM tests cover canonical selection, stale/non-video IDs, same-parent captions, episode ordering, and cancellation. The Python source contract guards the dispatcher and job-cancellation boundaries. Before the final cancellation guard, local verification passed Python 65/65, 22 XML files, compileall, and diff hygiene; the script was then extended and has not been rerun locally because the executor detached. CI #337 is fully green. CI #340 (46246469920) is running Android Room/cursor tests for hide/restore; #341 (46248117685) queued the first selection implementation and may be superseded by the current follow-up. No local Gradle/Android SDK is available; the next main Actions run is the Kotlin/JVM/Android check. No APK was produced; v0.1.272 remains latest. Next: inspect #340 and the latest full run, commit the exact exported Room v6 schema, repair findings, then continue the integrated final audit.


## 2026-11-29 — Add movie-details transition performance coverage

CI #329 (46231857466, commit ee4c7cd) completed 38/39 Android 15 tests. The remaining Xvid/SRT test again failed only when its timeout message read ExoPlayer state from the timeout thread; this confirms the test harness defect but leaves the native AVI frame/caption result unknown. The looper-safe correction is present on main in 6f600a9 and is being exercised by CI #331 (46232874243, source 54d2635), currently in Android integration tests.

The Macrobenchmark now adds five-iteration details-sheet open/close journeys with Liquid Glass enabled and disabled. It records FrameTimingMetric and peak per-process memory, waits for modal entry/exit to settle, restores the user's original Glass setting, dismisses any stranded sheet even when a benchmark assertion fails, and requires only a recognized local title. It does not seed or read extra media. This fills the details-transition gap in the previous cold/warm start, library-scroll and seek harness; it is not an actual timing result.

Verification after this refinement: Python 58/58, 24 Android XML parses, Python compilation, CI YAML parsing, shell syntax and git diff hygiene pass. Test failures now report only the atomic player state/track/error snapshots; there is no timeout-thread player getter. CI #331 (46232874243) is still running the earlier looper-safe test code; the current macrobenchmark and richer assertion messages await the next Android compile/runtime. No timing claims, APK or Release. Next: inspect #331 and the current batch's full CI, repair any real AVI/SRT finding, then finish the release gates. v0.1.272 remains latest; CPH2531 measurements/acceptance remain unavailable.

## 2026-11-29 — Repair player-thread access in the legacy AVI regression

CI #328 (run 46230848226, commit 4810694) completed 38/39 Android 15 instrumentation tests. The AVI timeout assertion attempted to read ExoPlayer state on JUnit's timeout thread; Media3 rejected the wrong-thread call, hiding the actual first-frame outcome and any decoder error. CI #329 (run 46231857466) later exercised the caption-through-AVI test as it existed before this correction and reproduced the same wrong-thread failure.

The regression now captures playback state, tracks and decoder mode from callbacks on the player's application looper, reports only atomic snapshots from the test thread, and waits independently for the local subtitle track. A Python source-contract test rejects the prior unsafe diagnostic and requires the snapshots. No production playback behavior changed.

Verification: Python 57/57, all 24 Android XML files parsed, Python compilation, shell syntax and git diff hygiene pass. Android/Kotlin compile/runtime is not available locally because this workspace has no Android SDK or Gradle; CI #329 later confirmed the same harness defect; it still could not report the AVI outcome. The correction was committed and pushed to main as 6f600a9. CI #331 (46232874243) is now running the looper-safe test source. Next: inspect #331 and the current batch's next full Android run, then diagnose the actual frame/caption outcome. No APK or Release has been produced; v0.1.272 remains latest. Reno10 behavior, thermals, battery and acceptance remain unverified.

## 2026-11-29 — CI #327 decoder-routing and popup-state corrections (pending Android verification)

CI #327 (`46228858353`, source `70c8a54`) proved native build and production compilation, then ran 39 Android 15 instrumentation tests: 37 passed. The Xvid synthetic AVI timed out without an error because brrPlayer had enabled the MPEG-4 Part 2 software decoder but was still using Media3's ordinary container extractor. Codec availability and container demuxing are separate; no first frame means the previous support claim was not yet demonstrated. The other failing test tried both the active accessibility root and `UiAutomation.windows` to confirm the player header underneath a Compose speed popup. The captured image shows the title/transport rendered, while those accessibility roots omit them, so the query still was not a trustworthy oracle.

The source correction uses an explicit, narrow local routing policy: AVI/DIVX map to `video/x-msvideo`, ASF/WMV to their Microsoft MIME types, and FLV to `video/x-flv`. Only those MIME types use pinned NextLib's `FfmpegMediaSourceFactory`; standard Media3 containers remain on the existing Media3 factory. Both share the existing SAF `ContentDataSource.Factory`; the same-tree subtitle configurations are handled by NextLib's local merge implementation. Scanner, adjacent-art and sibling-caption extension handling now include DIVX/ASF and the already advertised WMV/FLV set. Unit and Android tests assert routing, file discovery, local MIME and actual synthetic Xvid video track/first-frame decode. The legacy path also attaches a synthetic same-tree SRT sidecar, selects its text track and waits for the expected cue, reporting playback state, tracks and errors on failure, because its separate source factory could otherwise regress caption playback. No network source or provider permission is introduced.

The speed-menu test now observes Compose's actual `controlsVisible` Boolean via an optional internal callback with a no-op default. This is a test seam; controls and timeout behavior are unchanged. Existing Android UI assertions still verify speed-menu availability and selection. Screenshot artifacts remain required.

Local verification after source edits: Python 57/57, all 24 Android XML resources parsed, `py_compile`, `bash -n scripts/smoke_minified_app.sh`, and `git diff --check` pass. The Android source is not locally compiled because this workspace has no Gradle executable or Android SDK. CI #327 did not run R8 startup, JVM/Room, privacy manifest, native notices, package-size or signer checks and created no Release APK. v0.1.272 remains latest signed Release. H-073/H-074 and active handoff/roadmap/architecture/decisions/upstream context now record the exact failure and next step. Next: complete review, commit/push to main, run the complete Android/native and secondary gates, inspect every screenshot, fix findings; only after final integrated privacy/size/efficiency review trigger one signed higher-version Release. Do not claim CPH2531 format/Glass/performance or acceptance evidence.

## 2026-11-29 — Extend legacy AVI playback regression to local captions

Source review found that the new AVI demux route uses a separate NextLib `FfmpegMediaSourceFactory`. Existing SRT cue coverage exercises Media3's normal source factory, so a regression could have rendered Xvid while silently losing local captions. Expanded the synthetic Xvid SAF Android case to attach a local SRT document, assert a supported text track, select it, seek back and wait for its cue. The fixture remains entirely local and the provider is read-only. Renamed the case and updated the Python source-contract assertion.

Static Python tests initially caught that stale method-name contract; after correction all 57 tests pass. This follow-up is not part of CI #328 because that run already checked out commit `4810694`; a later CI must compile and exercise it. No Android/Kotlin compile result for the new assertion, no Release APK and no handset result. Next: inspect #328; then push this test/doc follow-up and inspect its full CI and screenshots.

## 2026-11-29 — Add measured legacy-format scope to the local decoder fallback

The explicit NextLib FFmpeg allowlist previously omitted several familiar local files even though FFmpeg was already included: MPEG-4 Part 2/Xvid, Microsoft MPEG-4, VC-1/WMV, MJPEG, H.263/FLV, Cinepak, DV and MPEG-1. Platform MediaCodec remains first; this expands only the local software fallback and does not promise every container/profile or run decoding in the background.

Gradle now exact-patches the pinned NextLib script's one decoder-list line and bumps the generated-source policy signature. `verify_nextlib_source.py` rejects a generated allowlist missing any required modern or legacy decoder. CI creates a 320×180, 4-second Xvid-tagged AVI and an Android test forces FFmpeg to render it through the synthetic SAF `content://` source, checking the reported decoder and supported video track. The fixture was independently generated and probed with the host FFmpeg: MPEG-4 Part 2, `XVID`, 12,178 bytes. No upstream module source or decoder library was copied/changed, and source-media/network/privacy rules are unchanged.

Local verification passes the Python suite 57/57, 24 Android XML parses, workflow YAML parsing, Python compilation, smoke-script syntax and `git diff --check`. The exact NextLib patch was simulated against its pinned source and passed the offline/decoder verifier; host FFmpeg generated, probed and fully decoded the Xvid fixture. CI #326 (`46226752636`, commit `70a7f11`) completed with 37/38 Android 15 tests; its sole failure is a popup test querying only the active accessibility window. The after-idle screenshot shows title and transport still rendered under the menu, so the test helper now inspects all visible window roots for this assertion. The expanded codec test/config is also local and awaits Android CI. #326 skipped R8/JVM/Room/privacy/license/size. No APK/release. Next: push this combined test/decoder batch, then run the complete Android/native/R8/security suite. Device codec compatibility, software-decoding power/heat and Reno10 performance remain unverified.

## 2026-11-29 — Correct Media3 extractor package after native-backed CI compile

CI #324 (`46224175675`, commit `50e45aa`) configured the generated NextLib build, compiled native FFmpeg/dav1d sources, generated its owned fixture and started the Android test task. Kotlin compilation failed because `LocalPlayback.kt` imported `DefaultExtractorsFactory` from `androidx.media3.exoplayer.source`; the pinned NextLib extension imports the public type from `androidx.media3.extractor`. Therefore instrumentation, optimized app launch, and downstream JVM/build/schema/privacy/license/size checks were skipped. Native build completion is not Kotlin/player-runtime verification.

Changed the import to the package used by pinned NextLib and added a source-contract regression; the reviewed submodule stays unchanged. Local checks pass: Python 53/53, Android XML 24/24, workflow YAML, Python compilation, smoke-script syntax and `git diff --check`. Commit `b40bcd6` is pushed to `main`; CI #325 compiled the corrected Kotlin and its Android 15 integration suite is running. This workspace has no Android SDK/Gradle. No APK/release; signed v0.1.272/versionCode 272 remains latest. Next: inspect instrumentation/screenshots and R8 launch, JVM/Room, privacy, notices and size gates; fix findings. Reno10 and acceptance evidence remain absent.

The current handset runbook contained a stale instruction to open the removed Glass Lab and compare a nonexistent third “frosted” mode. Replaced it with the production dock, settings toggle, playback sheets, reduced-motion and fallback journeys. This is a documentation correction; no application behavior changed.

### CI #325 Android-test compilation and repair

CI #325 (`46225675237`, commit `b40bcd6`) successfully configured NextLib, built the native FFmpeg/dav1d libraries, and compiled production Kotlin. It then failed `:app:compileDebugAndroidTestKotlin`: the decoder-switch test referenced `MediaItem` without importing `androidx.media3.common.MediaItem`. This is an Android-test compile failure; instrumentation, R8 startup, JVM/Room/privacy/license/size gates did not run, and no screenshots were captured.

Added the explicit import and a Python source regression requiring both the import and its local-media fixture use. Python suite passes 54/54; XML 24/24, Python compilation, smoke-script syntax and `git diff --check` pass. Commit `70a7f11` is pushed to `main`; CI #326 is running. No APK/release; v0.1.272 is latest. Next: inspect CI #326 through Android tests, screenshots, R8, Room and privacy/license/size checks; repair any concrete failures. CPH2531 behavior/performance remains unknown.

### CI #326 Android test report and accessibility-window correction

CI #326 (`46226752636`, commit `70a7f11`) compiled the app/native engine and ran all 38 Android 15 cases: 37 passed. The single failure, `playerOverlayFollowsTransportControllerVisibility`, could not find the title through `rootInActiveWindow` while a Compose dropdown popup was open. Its `player-speed-menu-after-idle-glass.png` capture visibly contains the title/header, speed popup and bottom transport, confirming no hide bug in this run. The speed menu is a separate accessibility popup window; the test now inspects each visible `AccessibilityWindowInfo` root for this overlapping-window assertion while existing checks keep their active-window behavior.

The same local batch expands NextLib's explicit software decoder allowlist with MPEG-1/2/4, Microsoft MPEG-4, VC-1/WMV, MJPEG, H.263/FLV, Cinepak and DV and adds a generated Xvid-tagged AVI test through the SAF content source. CI #326 did not contain or verify that batch and failed before the dependent R8/JVM/Room/privacy/license/size job. The combined changes are still local. Python 57/57, XML 24/24, workflow YAML, Python compilation, smoke syntax and `git diff --check` pass; host FFmpeg confirms the 12,178-byte fixture is MPEG-4 Part 2/XVID. No APK/release; v0.1.272 remains latest. Next: review all 17 screenshots, push the corrected test + decoder batch with context, then inspect native compilation, 39-case Android instrumentation, optimized startup, notices, privacy and size. CPH2531 rendering, codec matrix, frame time, heat and battery remain unknown.

## 2026-11-29 — Align the generated NextLib build with the app AGP

CI #323 (`46223139647`, source `7389291`) passed checkout, toolchain setup, synthetic-device startup and fixture generation, then failed while resolving the app's Android-test classpath. Gradle reported two Android Gradle Plugin versions in the same build: app/benchmark root `9.3.1`, versus the included NextLib composite build `9.5.1`. No app Kotlin/native compile, instrumentation, optimized launch, second-job verification or package-size result came from #323.

Keep the pinned upstream submodule unchanged. The content-addressed generated copy now rewrites its single pinned `agp = "9.5.1"` catalog entry to the one version declared identically for the root app and benchmark plugins. The patch signature was bumped, and Gradle fails early if either the root plugin declarations disagree or the pinned catalog anchor drifts. The generated-source CI verifier now checks that the catalog actually matches the root script, with valid/mismatching fixture coverage.

Verification: Python 53/53, Android XML 22/22, Python compilation, CI YAML parse and `git diff --check` pass. Android/Gradle integration is unverified until a fresh CI run. No APK was produced; v0.1.272/versionCode 272 remains latest. Next: update all current handoff records, commit/push this fix directly on `main`, inspect full Android/native/R8/privacy/license/size CI and repair the next concrete failure.

## 2026-11-29 — Align CI with NextLib Android Gradle Plugin

CI #322 (`46222647312`, commit `030a7d5`) passed source checkout, toolchain setup and synthetic Android 15 startup, then failed at Gradle configuration before app compilation. The pinned NextLib source applies Android Gradle Plugin 9.5.1, whose explicit minimum is Gradle 9.6.0; the workflow installed Gradle 9.5.1. Updated both CI jobs to 9.6.0 and added a Python regression that ties the checked-in upstream AGP version to both workflow toolchain declarations.

CI #322 did not run Kotlin, Android tests, R8, privacy manifests, native notices, or APK-size checks. Local verification for this follow-up is pending rerun. No APK/release was made; v0.1.272 remains current. Next: run Python/XML/YAML/diff checks, commit/push directly on `main`, then inspect full CI/native build and fix any actual integration/runtime defects.

## 2026-11-29 — Correct pinned NextLib patch and check optimized manifest

CI #321 (`46221788703`, commit `cc5415b`) stopped during Gradle settings evaluation, before Android tests or APK assembly. The exact failure was an anchor mismatch: NextLib 1.11.1-0.19.0 quotes `"$MBEDTLS_DIR"` in its `buildCmake` invocation, while the generated-source patch expected the variable without quotes. Corrected the source transformation and strengthened the test to verify that exact quoted command occurs once in the pinned tag.

The security review also found that the merged-manifest checker ran on a signed Release APK only. It now accepts an explicit `--benchmark` identity, and CI applies the same permission, backup-rule, and debug-provider checks to the release-like R8 variant on every push. Tests cover the benchmark package suffix, its variant-specific receiver permission, rejection of `INTERNET`, and rejection of a production package masquerading as benchmark. The signed-release path remains strict and unchanged.

Verification: Python 52/52, 24 Android XML parses, Python compilation, CI YAML parse, and `git diff --check` pass. CI #321 did not reach Kotlin compilation, Android 15 instrumentation, R8 launch, native notices, or APK sizing. No signed or installable APK was generated; v0.1.272 remains current. Next: commit/push on `main`, inspect the complete fresh run, fix Android/native findings, then continue integration and the final privacy/license/size/efficiency review.

## 2026-11-29 — Pin and harden local playback source integration

Completed a focused source/build-policy extension to the local Media3 player batch. The speed popup now controls player-chrome visibility at the screen level, preventing the title/transport from being removed while a menu is open. The player adds a software/device decoder retry only after codec/format errors, renderer-level delay for text and bitmap cues, and synthetic owned-content cases for local ASS bitmap subtitles, caption/video zoom independence and FFmpeg-to-platform decoder switching. All video/subtitle reads remain behind the same `ContentDataSource.Factory`.

Dependency review found the prebuilt NextLib 1.11.1-0.19.0 AAR's native setup was fixed at FFmpeg 9.0.1 and enabled HTTP/HTTPS/RTMP/TLS internally. I replaced the AAR consumption path with the exact pinned source submodule (`539411ccb4740251252a2cc8896c6579d0c43c3d`) and a content-addressed generated Gradle copy. The generated FFmpeg 9.0 setup moves to 9.0.3, explicitly disables network protocols and enables only `file`/`pipe`; the unused mbedTLS download/build and license asset were removed. CI checks out the submodule recursively, validates the generated policy after Gradle config, and checks all direct/transitive license assets inside both the release-like and signed APKs. FFmpeg's official release page identifies 9.0.3 as the stable patch for the 9.0 branch ([release status](https://ffmpeg.org/download.html)); 9.1 is a separate newer branch, so the native integration remains on the compatible patch line.

Verification in this workspace: 51/51 Python tests, 24 Android XML files parse, workflow YAML parses, exact upstream setup patch was exercised against the pinned tagged script, and `git diff --check` is clean. The UI regressions now wait for the settings sheet to leave the accessibility tree and retry bounded swipes while checking animated dock height. CI installs NextLib's required Android SDK CLI and native host tools (Meson 1.12.0 pinned) in both jobs; the module then installs the exact NDK/CMake versions from its catalog. This machine has no Gradle executable or Android SDK; Kotlin/Android/NDK, emulator tests, generated APK, merged-manifest, actual archive size and signing remain pending CI. Latest CI #320 had 33/36 Android tests pass and remains the last run; all three failure paths now have source/test corrections pending fresh CI. No Release APK or OPPO claim. Next exact action: push this source/documentation batch to main, inspect all CI output and screenshots, fix confirmed failures, then continue remaining product and final security/performance/size work.

## 2026-11-29 — CI #320 and hardware-first decoder extension

CI #320 (`46216693464`, commit `4652e45`) compiled production and ran 36 Android 15 tests; 33 passed, 3 failed. H-064 still reproduced after idle, so the timer's live-state guard was insufficient as the only protection. A follow-up keeps header/transport composed whenever the speed menu is expanded and restores the 2.5-second grace period when it dismisses. The same run had a settings-sheet Back assertion and a dock-collapse assertion fail; both need fresh CI diagnosis. R8, JVM, Room and privacy jobs were skipped after instrumentation failure.

To satisfy the user's broad offline local-codec goal while keeping the existing player/UI, added pinned NextLib `media3ext` 1.11.1-0.19.0 (`539411ccb4740251252a2cc8896c6579d0c43c3d`). `LocalPlaybackEngine` owns a `DecoderManager`/`NextRenderersFactory`, attaches before prepare and detaches before release. The app still uses Media3 `ContentDataSource` only; no NextLib media-info module, HTTP source or `INTERNET` permission is added. Added an Android 15 owned-content H.264 test forcing FFmpeg then returning to AUTO on the same surface, and a Python pin/offline-source contract. D-042, third-party native-notice/footprint record, architecture, upstream privacy and handoff are updated. Local compile/instrumentation, package notice survival and exact release-size impact are pending. No APK. Next: run available static tests, correct real CI failures, inspect release-like build size/no-INTERNET/attribution, then continue independent subtitle/caption and visual/reliability work.

## 2026-11-29 — CI #319 exposed a stale auto-hide guard

Commit `ff6e86d` compiled, but CI #319 (`46215777690`) ran 36 Android 15 tests and failed the same speed-popup journey at its post-idle header assertion. The artifact's `player-speed-menu-after-idle-glass.png` confirms both the popup and title chrome disappeared. Although the prior repair rechecked conditions after the timer, the coroutine read values captured when it launched; those values could be stale while Compose cancelled/restarted the effect. Added `shouldAutoHideControls` through `rememberUpdatedState` and re-read that live predicate after the delay. Local static verification now passes 40/40 Python contracts, all 22 Android XML parses and `git diff --check`; this workspace has no Gradle/Android SDK. CI skipped minified startup, JVM, Room and privacy jobs after instrumentation failed. No APK. Next: commit/push this fix plus context, verify H-064 in full CI, and continue the offline playback-engine/license/size review.

## 2026-11-29 — CI #318 found active-player speed popup auto-hide bug

CI #318 (`46214655320`, source `a9d61e7d8ba657faf01ba2ec116b5742ee9e5c3a`) compiled production and ran 36 Android 15 tests; 35 passed. `playerOverlayFollowsTransportControllerVisibility` failed after opening the playback-speed menu, waiting three seconds and finding the title chrome hidden. This confirms H-064 was a real behavior defect. The uploaded screenshot shows the popup at opening; no after-idle capture existed, and the R8/JVM/schema/privacy job was skipped.

The local repair makes speed-menu expansion controlled by the parent player screen so auto-hide and popup visibility share one source of truth. Opening explicitly restores and pins chrome; the timeout rechecks current state after its delay to avoid a stale timeout racing a popup click. Preview coverage now supplies controlled menu state, and the playback regression checks menu visibility before title chrome and captures an after-idle synthetic screenshot. Local verification passes 40/40 Python contracts, 22 Android XML parses and `git diff --check`. Android/Kotlin behavior is unverified until CI #319. Next: push the focused repair/context to `main`, inspect CI #319 logs and after-idle screenshot, correct remaining findings, then continue the offline playback-engine/license/size review. No APK; latest signed release remains v0.1.272.

## 2026-11-14 — Project bootstrap and source reconnaissance

### User goal captured
- User wants a very simple local media-library app inspired by AfuseKt/Infuse-style poster scraping.
- User selects one folder only; the app finds movie/series files, retrieves matching posters and metadata, and displays a high-fidelity Apple TV / iOS 27-inspired Liquid Glass interface.
- No streaming through Player's servers or any other media-hosting service. No media upload.
- User expects AI agents to act as technical owners, make small GitHub commits, inspect workflow outcomes, correct defects, and keep a durable handoff so development can continue after chat context is lost.
- Repository name `Player` is temporary; user may rename later.

### Repository facts verified
- `Batmancpu/InfuseKt-release` is a release-only fork of `AttemptD/AfuseKt-release`; its README states it does not contain app source code. Preserve it unchanged.
- User created `Batmancpu/Player` for the new source project. At inspection it was a public repository on `main`, with only an initial README.
- `Batmancpu/FCZenith` contains the user's preferred Liquid Glass reference, including a custom Backdrop engine integration and performance/accessibility guidelines.
- `Batmancpu/CurrentLens` includes local crash diagnostics/recovery and defensive local-store handling in commit `2475970123a2a2fb0e05be25d1d9a45061186c73`. It also removed recurring GPU luminance readback from the glass contrast path to reduce synchronisation/jank.
- `Batmancpu/brrrBoard` documents Android OEM/device limitations for live blur and the need for fallbacks.
- `the-mskd-dev/Flux` is a promising local-media app reference with SAF scanning, TMDB metadata, Room persistence and Compose. It is GPL-3.0-or-later; no code has been imported.

### Technical research verified
- Android's official Storage Access Framework uses `ACTION_OPEN_DOCUMENT_TREE` to grant access to a selected folder tree and its descendants; it does not grant unrestricted access to the rest of storage. Some locations/providers have Android-version-specific restrictions.
- TMDB's official FAQ says free API access is for non-commercial use with attribution and requires the notice: “This product uses the TMDB API but is not endorsed or certified by TMDB.” Commercial use requires a separate licence.
- Haze 2.1.0 was released 2026-11-02. Glass is stable and supports merging/morphing nearby surfaces via `hazeGlassContainer`; it updates Kotlin to 2.4.21 and Compose Multiplatform to 1.12.2. It remains a candidate pending toolchain compatibility build and handset testing.
- Apple's public Human Interface Guidelines specify that Liquid Glass belongs in the functional layer (controls/navigation), not over the content layer. This informs the decision to keep posters crisp and make controls glass.

### Known device incident captured (not fully root-caused)
The user previously reported CurrentLens 0.2.2-stability crashing on OPPO CPH2531 / Android 15 with native `SIGSEGV` after “BrrrNewsApp composition started”. The current source review did not provide the exact tombstone/root cause. A Kotlin exception handler is not a reliable catcher for native SIGSEGV. Player must avoid native/JNI/NDK features initially and validate all Glass effects on the real device.

### State at end of this entry
- Documentation/requirements captured.
- No Android application code or build workflow exists yet.
- No APK has been built or installed.
- No device-side tests have been run.
- Next: commit architecture/decisions/roadmap/device-test instructions, then bootstrap a minimal Android/Compose app and CI in small commits.

## Logging rules for future entries

For each completed commit, append:
- Date and commit SHA/link.
- Exact paths changed.
- Why the change was necessary.
- Behaviour before and after.
- Tests/build commands and actual outcomes.
- GitHub Actions run URL and artifact where applicable.
- Device tested or explicitly “not yet device-tested”.
- Risks, regressions, and next action.

For every failure, record the first failing run, useful error excerpt, root-cause confidence, correction commit and regression verification. Do not delete failed attempts from this record.


## 2026-11-14 — Architecture, roadmap and device playbook committed

Documentation commits:
- 2b3a44b — docs/ARCHITECTURE.md: native Android layer boundaries, SAF single-folder boundary, metadata/network boundary, stable document identity, scanning rules and Glass architecture.
- 51019ab — docs/DECISIONS.md: accepted product constraints, proposed Haze/Android choices, open API-credential/provider/package decisions and rejected approaches.
- 5a0ec0e — docs/ROADMAP.md: 73 small planned commits across build foundation, design system, Glass proof, SAF, metadata, persistence, screens, hardening and release. These are planned, not completed.
- ef43767 — docs/DEVICE_TESTING.md: CPH2531 test matrix and native crash triage playbook.
- 3990cd4 — ISSUES_AND_FIXES.md: historical CurrentLens SIGSEGV and live-blur OEM risk; root cause explicitly marked unverified.
- 340b9d5 — root project handoff and agent instructions established.

Tests: documentation review only. No application build exists yet; no APK or device test. Next: create a minimal Android/Compose project in small commits, then add GitHub Actions and obtain the first passing debug APK.


## 2026-11-14 — Architecture and device records completed

- 2b3a44b: added docs/ARCHITECTURE.md.
- 51019ab: added docs/DECISIONS.md.
- 5a0ec0e: added docs/ROADMAP.md (73 planned commit-sized tasks; not completion claims).
- ef43767: added docs/DEVICE_TESTING.md.
- 3990cd4: added ISSUES_AND_FIXES.md.
- These are documentation-only commits. No app build, APK, install or device test exists yet.
- Next: create the minimal Android/Compose build on main, then add a CI workflow that verifies clean builds and unit tests.

## 2026-11-14 — Build foundation begins
- Added the root Gradle settings file and app module include.
- No Android application source or CI workflow exists yet.
- No build/APK/device validation has been run at this step.


## 2026-11-14 — Build toolchain pinned
- Added the root build plugin declarations: AGP 9.3.1 and Kotlin 2.4.21 (Android + Compose compiler).
- Added Gradle project settings and AndroidX/Kotlin conventions.
- Gradle distribution target for CI: 9.5.1; CI JDK target: 21.
- Compatibility basis: Kotlin 2.4.21 supports AGP up to 9.3.1 and Gradle up to 9.7.0. Haze 2.1.0 also expects Kotlin 2.4.21 / Compose Multiplatform 1.12.2.
- No app module has been added yet; this commit cannot produce an APK.


## 2026-11-14 — AGP 9 built-in Kotlin correction
- Removed the redundant org.jetbrains.kotlin.android root plugin declaration. AGP 9.x provides built-in Kotlin support; the Compose compiler plugin remains version-matched to Kotlin 2.4.21.
- This is a pre-module compatibility correction, made before any app code was added.
- Verification: documentation/toolchain compatibility check only; no app build exists yet.


## 2026-11-14 — Minimal Android application module scaffold
- Added app/build.gradle.kts with AGP 9.3.1 built-in Kotlin, Kotlin-matched Compose compiler 2.4.21, compileSdk/targetSdk 37, minSdk 29 and Compose BOM 2026.09.00.
- Added a minimal launcher manifest and resource-backed app label/theme; no runtime permissions or network permission are declared.
- No screen implementation, storage access, metadata API or Glass engine is added in this commit.
- Verification: source/configuration review only; the GitHub Actions build workflow is the next gate.


## 2026-11-14 — Minimal Compose launcher surface
- Added app/src/main/java/com/batmancpu/player/MainActivity.kt.
- Added an edge-to-edge launcher surface with a restrained dark cinematic base and system typography. This is a buildable foundation placeholder, not the final screen design.
- System bars are transparent with light glyphs; no folder permissions, network, metadata or Glass dependencies are active.
- Verification: source review only; CI workflow not yet committed.


## 2026-11-14 — First Android CI workflow added
- Added .github/workflows/ci.yml triggered by pushes/PRs to main and manual dispatch.
- CI uses JDK 21, Gradle 9.5.1, Android SDK platform 37/build tools 37.0.0, runs :app:testDebugUnitTest and :app:assembleDebug, then uploads the APK for 14 days.
- Workflow intentionally has read-only contents permission and no secrets, release publishing, telemetry or signing configuration.
- The first run is the initial toolchain proof. Its result must be inspected before proceeding to Glass or storage work.


## 2026-11-14 — CI run 1: SDK package ID correction
- Workflow run: https://github.com/Batmancpu/Player/actions/runs/43560806966
- Outcome: failed before Gradle setup/build.
- Completed: checkout and JDK 21 setup.
- Failure: sdkmanager reported "Failed to find package 'platforms;android-37'"; the package identifier used by the Android 37 SDK channel is `platforms;android-37.0`.
- Correction: change only the CI SDK package identifier to `platforms;android-37.0`; keep build-tools 37.0.0.
- Root-cause confidence: high; the log explicitly identifies the missing package.
- Regression verification: new push will trigger CI run 2. Do not proceed to design/Glass until the baseline debug build passes.


## 2026-11-14 — CI run 2: first successful debug APK
- Workflow run: https://github.com/Batmancpu/Player/actions/runs/43560868703 — final conclusion: success.
- Gradle output: `BUILD SUCCESSFUL in 1m 36s`; tasks included `:app:testDebugUnitTest` and `:app:assembleDebug`.
- Note: there are no project-authored unit-test cases yet; the unit-test task passed with the current empty test source set. This is not evidence of functional parser/storage tests.
- APK artifact: `Player-debug-6c41cbc8eda342de5f78c888bd717bbc14276b71`, 10,371,251 bytes, artifact ID 14100049909, 14-day retention.
- Artifact archive SHA-256: `6211bf197a7edc9b529603e70c8eed4c3ddb669bfb86e9acc77b0150cd05f677`. This digest is for GitHub's uploaded artifact archive, not separately computed from the APK binary.
- Android platform 37.0 installation, JDK 21, Gradle 9.5.1, compile/package and artifact upload all passed.
- Device installation/launch/visual test: not yet performed by the user on CPH2531.
- CI maintenance: next commit upgrades actions that emitted Node 20 deprecation warnings to Node 24-compatible current major versions and uses the open-source Gradle basic cache provider.


## 2026-11-14 — CI run 3: updated workflow verified
- Workflow run: https://github.com/Batmancpu/Player/actions/runs/43561164125 — final conclusion: success.
- Checkout v6, JDK 21, setup-android v4, Android 37.0/build-tools 37.0.0, Gradle setup v6 with basic cache, Gradle compile/test/package, upload-artifact v7 all completed successfully.
- APK artifact: `Player-debug-aef6cd0a2058d816ba3da83a098a1a21ee7f916f`, 10,371,249 bytes, artifact ID 14100800741, URL https://github.com/Batmancpu/Player/actions/runs/43561164125/artifacts/14100800741, 14-day retention.
- Artifact archive SHA-256: `3b8efdcb8fcf9842ecb11510b0028a536754897bf0906440f1b3d748c6ceee5e`. This is GitHub's uploaded artifact ZIP digest, not separately calculated raw APK digest.
- No Node 20 deprecation warning appeared in the final log tail. Basic open-source Gradle cache provider was enabled.
- The only build-system notice is Gradle 9.5.1 being labelled out of date by the current Gradle action. Keep the verified version pinned until a deliberate upgrade is needed.
- CI still has no project-authored unit tests; the unit-test task executes successfully with an empty test source set. A real unit-test harness and cases remain open.
- Device installation/launch/visual validation: not yet performed on CPH2531.

## 2026-11-14 — Icon glyph licensing review
- Reviewed FC Zenith's SF Symbols Compose library dependency and upstream README/LICENSE.
- The library's generator/source is MIT-licensed, but the README explicitly says SF glyph artwork and symbol data remain Apple's property and points to Apple's SF Symbols license restricting usage to Apple platforms.
- Decision D-013: do not ship SF Symbols glyph assets in Player's Android APK without express permission. Preserve Apple-like optical design through original/permissively licensed icons, consistent weight/spacing and animation instead.
- Next: add design tokens/typography and evaluate a compatible icon library; do not add SF Symbol glyph packs.


## 2026-11-14 — Shared cinematic design tokens
- Added `app/src/main/java/com/batmancpu/player/ui/theme/PlayerTheme.kt`.
- Added a single dark palette, semantic text/surface colors, typography scale using the Android system sans-serif family, spacing tokens, corner geometry and Material 3 shape mapping.
- Rewired the launcher surface to use PlayerTheme and shared typography/spacing instead of local hardcoded styling.
- No Apple font, SF Symbols glyphs, glass engine, network, storage or media features were added.
- Verification: pending CI run triggered by this commit; no device screenshots/installation yet.


## 2026-11-14 — Curated navigation icon assets added
- Added four selected Lucide 2.2.1 vectors (house, clapperboard, TV, search) with 1.8 stroke width and a single PlayerGlyph registry.
- Packaged the complete upstream ISC/MIT license notice under app/src/main/assets/licenses/ and added THIRD_PARTY_NOTICES.md.
- No entire icon pack dependency was added; only the four vector assets required for the initial navigation vocabulary are bundled.
- CI verification for this commit is pending.


## 2026-11-14 — Theme contrast regression tests
- Added three JVM tests for primary text contrast, secondary/tertiary text contrast, and distinct base/elevated/pressed surface tokens.
- Tests use the WCAG contrast ratio calculation on the exact PlayerPalette values.
- Verification: pending CI run.
- Next: resolve any failing threshold from measured values before integrating the Glass engine.

## 2026-11-14 — CI run 8: theme regression tests passed
- Workflow run: https://github.com/Batmancpu/Player/actions/runs/43562170409 — final conclusion: success.
- The job completed :app:testDebugUnitTest, :app:assembleDebug, and APK artifact upload successfully.
- Added PlayerThemeTest with three JVM checks: primary text contrast on background/elevated surface, secondary/tertiary text contrast on dark surfaces, and visible separation among background/surface/elevated/pressed tokens.
- All test/build tasks passed. GitHub job output confirmed BUILD SUCCESSFUL in 30s; this workflow does not yet upload JUnit XML, so an extracted per-test report is not available.
- APK artifact: Player-debug-4d544d5886146188e65cb48fd9a99bf7c8786b57, artifact ID 14100846293, size 10,386,150 bytes, URL https://github.com/Batmancpu/Player/actions/runs/43562170409/artifacts/14100846293, expiration 2026-11-28.
- Artifact ZIP SHA-256: d5346bd4060975b0d2bf5133ce04f388ccfc7f77ec9a5c4fe3831cb1aa98ba44 (not raw APK digest).
- Device install and screenshot validation on CPH2531: not yet performed.

## Current state after CI run 8
- Buildable Android/Compose shell and CI are established.
- Shared cinematic dark theme, semantic palette, system sans-serif typography, spacing and corner tokens are implemented.
- Four licensed Lucide navigation vectors are packaged with their ISC/MIT notice and exposed through PlayerGlyph.
- Three theme contrast/palette JVM tests are now active and pass CI.
- Glass engine, media-folder access/scanning, TMDB, Room, image cache and library screens remain unimplemented.
- Next: commit Haze 2.1.0 dependencies only, then build an isolated source-backed Glass laboratory. Do not enable Haze's experimental Android native window-backdrop flag.

## 2026-11-14 — Haze 2.1.0 dependencies added (no UI integration)
- Added core Haze, Glass and optional Material 3 integration artifacts, all pinned to 2.1.0, in app/build.gradle.kts.
- This is a dependency-only commit. No Haze APIs, backdrop source, native renderer flag, screen, permission or runtime behavior is changed.
- Rationale: the official Haze docs require the same version across core and Glass artifacts; Material 3 integration is optional and included because Player uses Material 3 colors.
- Device safety: Haze's native Android window-backdrop path is experimental and intended for Android 17/API 37.2+; Player will not enable it on its Android 15 target. The Glass lab will use HazeInput.Sources + hazeSource.
- Verification: pending CI dependency resolution and debug build.

## 2026-11-14 — Haze 2.1.0 dependency baseline verified
- Workflow run 9 (handoff/status documentation): https://github.com/Batmancpu/Player/actions/runs/43562507535 — success. Artifact ID 14100791906, size 10,386,150 bytes; archive digest 0c1ae1f2904466183fe6883ba6f7dd759f3127f4dcaf5fba5de731ac46e4d1d2.
- Workflow run 10 (Haze dependency-only commit): https://github.com/Batmancpu/Player/actions/runs/43562542076 — success. Gradle resolved Haze core 2.1.0, Glass 2.1.0 and Glass Material3 2.1.0; testDebugUnitTest and assembleDebug passed; artifact upload passed.
- Haze dependency APK artifact: Player-debug-12a6329d48de4edd9f5d1c16f64e1dc6609cb6f9, artifact ID 14101256278, size 10,991,171 bytes, URL https://github.com/Batmancpu/Player/actions/runs/43562542076/artifacts/14101256278, expiration 2026-11-28.
- Artifact ZIP SHA-256: 1ff98f60760263778f45c453b9b065416077e7b2852c2b6ce7c3921a602929cb (not raw APK digest).
- No Haze composables, native renderer, permissions or product screen were added. Dependency compatibility only is verified.
- Haze API decision: source-backed HazeInput.Sources + hazeSource for Player; do not enable experimental HazeInput.Backdrop native Android window-backdrop. The Glass lab will use Default/Balanced performance first and only a small control cluster.
- Device installation / 60-Hz / GPU validation on CPH2531: not yet performed.

## Current next step
Implement one isolated Glass laboratory screen with a fixed local gradient/artwork test source and a small four-control morphing Glass group. Keep the existing library/product scope unchanged. Build and CI-check the lab before asking the user to install it on CPH2531.

## 2026-11-14 — Shared source-backed Glass primitive added
- Added app/src/main/java/com/batmancpu/player/ui/glass/PlayerGlass.kt.
- Added PlayerGlassSurface: explicit HazeInput.Sources input, remembered Clear style, balanced/default performance profile, interaction response, pointer pivot and system reduced-motion policy.
- Added PlayerGlassContainer: a small configurable wrapper around hazeGlassContainer for morphing groups.
- When the caller disables Glass, the modifier returns a consistent tinted/outlined fallback. Haze's own fallback remains available when its full renderer is unsupported.
- Explicitly does not use HazeInput.Backdrop, HazeFeatureFlags.isPlatformBackdropEnabled, Android window blur or JNI/NDK.
- Verification: pending CI. The helper is not wired into any screen yet.


## 2026-11-14 — CI run 12: Glass shape parameter mismatch
- Workflow: https://github.com/Batmancpu/Player/actions/runs/43563048500 — failed during Kotlin compilation; no APK artifact was produced.
- Exact compiler error: PlayerGlass.kt:47:19 — actual type CornerBasedShape, but Haze GlassStyle.shape expected RoundedCornerShape.
- Root cause confidence: high; the Haze 2.1.0 generated API's GlassStyle shape writer is typed to RoundedCornerShape, while the helper accepted the broader CornerBasedShape.
- Correction: narrow the shared helper's shape parameter to RoundedCornerShape; keep the same default silhouette and fallback behavior.
- This is a type-surface correction only; no rendering behavior or dependency changes.
- Regression verification: new CI run will check compilation and package.


## 2026-11-14 — CI run 13: Haze Glass helper type fix verified
- Workflow: https://github.com/Batmancpu/Player/actions/runs/43563224306 — success.
- The helper's shape argument was narrowed from CornerBasedShape to RoundedCornerShape to match Haze 2.1.0's GlassStyle.shape API.
- Gradle output confirmed BUILD SUCCESSFUL in 18s; testDebugUnitTest and assembleDebug passed, followed by artifact upload.
- APK artifact: Player-debug-9e56e60126f71eb5d890463229d322bb5f0e604b, artifact ID 14101425761, size 10,994,499 bytes, URL https://github.com/Batmancpu/Player/actions/runs/43563224306/artifacts/14101425761, expiry 2026-11-28.
- Artifact ZIP SHA-256: c4ac0ef666b25460762b9b771041ccc20d7270a2d8b2e0176ed610b3551ab242 (not raw APK digest).
- The shared Glass helper compiles but is not yet connected to any screen. Real-device visual/GPU validation is still pending.
- Next: add a single local-source Glass laboratory screen and wire it to the launcher in a separate commit; keep the lab clearly marked as a development test surface.


## 2026-11-14 — Glass laboratory screen implementation (not yet wired to launcher)
- Added GlassLabScreen.kt with a locally generated gradient/backdrop, featured content card, three poster-like artwork tiles and a connected four-control navigation group.
- All visual background content is local; no folder access, metadata request, internet permission or media upload.
- Added a Glass on/off switch to compare the Haze material against the disabled frosted fallback.
- Added UI strings to values/strings.xml.
- The existing shared PlayerGlassSurface/Container helpers provide source-backed effects and the reduced-motion system policy.
- This screen is intentionally not connected to MainActivity in this commit. Launcher wiring will be a separate commit after this screen compiles.
- Verification: pending CI.


## 2026-11-14 — CI run 15: isolated Glass laboratory compiled
- Workflow: https://github.com/Batmancpu/Player/actions/runs/43563459080 — success.
- GlassLabScreen.kt compiled with local gradient/artwork source, four Glass navigation members, selected-state animation, Glass enable/disable comparison, and resource-backed labels.
- Gradle output: BUILD SUCCESSFUL in 31s; existing JVM tests, debug APK assembly and artifact upload passed.
- APK artifact: Player-debug-31d72ec9e48baad1ac87a2c72c5cd300a5e4d62f, artifact ID 14101132751, size 11,028,372 bytes, URL https://github.com/Batmancpu/Player/actions/runs/43563459080/artifacts/14101132751, expiration 2026-11-28.
- Artifact ZIP SHA-256: 4ef45bf94360ee34c6503a6ab07e98fce97d6c34058e7c9f48beeec2bc9bff13 (not raw APK digest).
- This lab is compiled but still not visible on app launch until the separate launcher wiring commit.
- Device visual/GPU validation: pending user installation on CPH2531.


## 2026-11-14 — CI run 16: Glass laboratory launcher verified
- Workflow: https://github.com/Batmancpu/Player/actions/runs/43563620311 — final conclusion: success.
- MainActivity now launches GlassLabScreen as a temporary developer test surface. Edge-to-edge system bars remain configured.
- Gradle output: BUILD SUCCESSFUL in 31s; :app:testDebugUnitTest, :app:assembleDebug and artifact upload all passed.
- APK artifact: Player-debug-20e13b928b9c5ce75b64ecb219f795f7dd8bc67f, artifact ID 14101590882, size 11,025,438 bytes, URL https://github.com/Batmancpu/Player/actions/runs/43563620311/artifacts/14101590882, expiration 2026-11-28.
- Artifact ZIP SHA-256: 7e132dddc037598a3579ea051e124e9e7239477fc28a360a68ce295f02f86b70 (not raw APK digest).
- The app now opens directly into the local-only Glass laboratory. It displays generated gradient/backdrop content, three poster-like tiles, a four-item floating glass navigation group and an on/off comparison switch.
- Device validation on OPPO CPH2531 / Android 15: not yet performed. The next gate is user installation and screenshot/performance observations before tuning blur, tint, refraction, light, motion or layer count.
- The final library UI is not yet implemented. Do not treat the lab as the product UI.


## 2026-11-14 — User-approved local playback scope and functional-first reprioritization
- User explicitly expanded the product from catalogue-only to a local media catalogue with built-in local playback.
- Newly approved player requirements: tap a movie/episode to play its local file; broad practical container/codec support; embedded audio/subtitle track selection; local external subtitle import; online subtitle search/download while playback is open; adjustable subtitle delay with reset; minimal, uncluttered player chrome.
- Downloaded subtitles default to app-private storage. The one-folder/read-only boundary remains. No media upload, streaming, server or remote playback is allowed. Subtitle-provider network calls require a separate API/terms/privacy review and may send normalized title/year/season/episode identifiers only.
- The earlier D-010 playback-deferred decision is superseded by D-017. The production implementation order is now functional shell → SAF folder/scanner → filename parser → Room/offline data → TMDB/artwork → catalogue/detail screens → playback engine → subtitle/audio controls → production Glass.
- Media engine remains undecided. Evaluate AndroidX Media3 first; use LibVLC only if measured format gaps justify its native footprint and GPL/LGPL review. “Every format” is a compatibility goal, not a guarantee. No Media3 or LibVLC dependency has been added.
- The existing GlassLab remains a development experiment. It is not the production home screen and is no longer on the critical path for catalogue implementation. Real-device Glass validation remains mandatory before shipping/tuning Glass.
- Documentation updated: AGENTS.md, PROJECT_CONTEXT.md, README.md, docs/ARCHITECTURE.md, docs/DECISIONS.md, docs/ROADMAP.md, docs/DEVICE_TESTING.md and ISSUES_AND_FIXES.md.
- No application source, dependency, manifest permission or runtime behaviour was changed in this documentation update.
- **Next exact implementation:** replace the Glass Lab launcher with a plain setup/library shell and implement one-folder SAF selection with persisted read grant and permission-recovery state. Keep the scanner in the next focused commit.
- Current code evidence: source CI run 16 passed (https://github.com/Batmancpu/Player/actions/runs/43563620311), APK artifact ID 14101590882. Docs-only CI run 17 passed (https://github.com/Batmancpu/Player/actions/runs/43563846274). No handset install or media playback test is recorded.


## 2026-11-14 — Plain folder-setup shell and persisted SAF access
- Replaced the default Glass Lab launcher with a plain cinematic folder-setup screen; the Glass Lab remains available through a developer-preview entry and Android Back returns to setup.
- Added one-folder selection via the Android system OpenDocumentTree picker.
- Current provider policy explicitly accepts only Android's external-storage DocumentsProvider authority. Unknown, cloud and network providers are rejected by default pending device verification.
- Persisted only the read grant and selected tree URI in app-private preferences. Revalidates the persisted read grant at startup, removes stale selections and provides a reselect path if permission was revoked.
- Changing folders releases the previous persisted read grant after the replacement grant is saved. No broad storage permission or filesystem path access was added.
- This milestone stores the folder grant only. Recursive scanning, filename parsing, metadata requests, poster retrieval, database and playback are not implemented yet.
- Validation: CI pending for this commit; real OPPO CPH2531 provider selection/revocation validation remains pending. No media files are read or modified by this screen.
- Next: implement a cancellable read-only recursive scanner bounded to the persisted tree; include video files and identify sidecar subtitle files without reading or transmitting subtitle contents.


## 2026-11-14 — CI run 18: folder-setup Compose import correction
- Initial folder-setup implementation CI run 18 failed at Kotlin compilation: MainActivity.kt could not resolve rememberSaveable because it was imported from androidx.compose.runtime instead of androidx.compose.runtime.saveable.
- Failure run: https://github.com/Batmancpu/Player/actions/runs/43569596301. No APK artifact was produced.
- Fix: import rememberSaveable from androidx.compose.runtime.saveable; no UI state or runtime behaviour changed.
- Regression gate: rerun testDebugUnitTest and assembleDebug; do not mark folder setup complete until CI passes. Device/provider verification remains separate.


## 2026-11-14 — Folder setup CI verified
- Corrected folder-setup commit e20d8aa6bb193acac41414bd9e1f6b6b034ba13f passed workflow 43569710969: https://github.com/Batmancpu/Player/actions/runs/43569710969.
- The subsequent documentation handoff commit 47ce1fbfaa71c6613f5e2d210026bcf2eef8ffad passed workflow 43569752178: https://github.com/Batmancpu/Player/actions/runs/43569752178.
- Folder setup is compile/build verified in CI. OPPO local DocumentsProvider behaviour and actual permission revocation/regrant are still not device-verified.

## 2026-11-14 — Stable release-signing infrastructure prepared
- User requested one permanent signing identity so a newly built APK can update the previous installed version in place.
- Added Gradle release signing configuration sourced exclusively from runtime environment variables; no credentials or private key are stored in source.
- CI keeps debug APKs explicitly labelled CI-only, conditionally assembles a Release APK when all signing secrets exist, validates the keystore alias/password, checks the APK signature with apksigner, prints only public certificate/hash information and uploads a separately named release artifact.
- Version code is derived from GitHub Actions GITHUB_RUN_NUMBER; each new workflow run has a higher version code.
- Required repository secrets are documented in docs/ANDROID_SIGNING.md. User-side generation and configuration remain outstanding: private keystore, secure backup, base64 secret and three password/alias secrets. No secrets or key material were transmitted in this session.
- applicationId=com.batmancpu.player is unchanged. Keep it stable after the first signed install.
- Verification: pending CI for the signing scaffold. Signed APK production remains blocked until the user configures the four repository secrets.


## 2026-11-14 — Stable release-signing scaffold CI verified; device-side key helper added
- Rechecked current main and signing workflow before proceeding. Current branch head at the start of this work: `f11f2a3eb0ce300644baaecffdd760a41e45f298`.
- Signing scaffold commit `37f84dda2bffb106f50dc7ccc768808cdecb99d8`, workflow run 25 (`43570229274`): success. Its signing-preparation step confirmed that no secrets were configured; signed Release assembly, apksigner verification and Release artifact upload were correctly skipped. Do not treat this as a signed build.
- Latest documentation/handoff workflow run 26 (`43570272899`): success.
- Added `scripts/generate-release-keystore.sh`. It is secret-free, runs on the user's own Android device in Termux, creates/reuses the private JKS outside the repository, sets restrictive file permissions, verifies the alias/certificate, and prepares the base64 Actions-secret value in the same private directory.
- Updated `docs/ANDROID_SIGNING.md`, `PROJECT_CONTEXT.md`, `docs/ROADMAP.md`, `README.md` and `AGENTS.md` with the safe device-side key process, user-only GitHub secret step, first-install package-identity gate and current status.
- Added an explicit agent rule: do not generate the user's private release key in an assistant/cloud workspace or CI runner; keep it under the user's control. Never ask for its bytes/password in chat.
- Validation: `bash -n scripts/generate-release-keystore.sh` passed in the authoring environment. The helper has **not** been run on the user's phone; no real keystore or certificate fingerprint exists yet.
- Remaining user action: run the script in Termux, make at least one additional secure backup of the JKS and password, and add the four repository Actions secrets. The GitHub connector does not expose repository secret-write APIs, so this final settings operation must be done by the repository owner.
- `applicationId` remains `com.batmancpu.player`; it is still provisional until the first signed APK is installed. Decide whether to retain it before that installation.
- **Next engineering milestone after the signing setup is in place:** validate the folder picker on CPH2531, then implement the cancellable read-only recursive scanner bounded to the saved SAF tree. Do not jump to TMDB/database/player before scanner privacy and boundary tests.


## 2026-11-14 — Corrected signing-helper shell escaping before device use
- Post-commit review of `df9d62c2ea03fa9fb8da731fc33a9508a7028c94` found that the helper's shell line-continuation and printf escapes had been doubled while creating the GitHub blob.
- This would have split the keytool command and printed literal escape sequences. It was caught before the helper was run; no keystore or password was created or exposed.
- Replaced the helper with correct Bash line continuations and printf formats.
- Added a CI step to run `bash -n scripts/generate-release-keystore.sh` on every build.
- Validation: `bash -n` on the exact corrected source passed locally. GitHub Actions regression run pending.
- The key remains a user-side operation on the OPPO phone through Termux; do not use the earlier script revision.


## 2026-11-14 — Permanent signing key generated directly; Termux approach retired
- The user rejected a Termux-based setup and explicitly asked the agent to create the key directly. A permanent JKS keystore was generated using `keytool` in the current session workspace.
- Verified by reopening the JKS with `keytool -list -v`, confirming alias `player-release`, password, certificate and SHA-256 fingerprint.
- Key parameters: RSA-2048, SHA256withRSA, 10,000-day validity. Public certificate SHA-256 fingerprint: `62:A0:97:B7:BE:7D:22:A9:88:3D:9E:09:01:5C:04:17:72:72:16:D7:3E:25:06:ED:F4:70:B2:4A:61:CD:AD:C0`.
- Delivered private files separately in this conversation: `player-release.jks`, `PLAYER_RELEASE_KEYSTORE_BASE64.txt`, `PLAYER_RELEASE_CREDENTIALS.txt`, and the public `PLAYER_RELEASE_CERTIFICATE_FINGERPRINT.txt`. No keystore bytes, base64 or password were committed to GitHub.
- User should save the JKS in at least two secure locations and store the password in Proton Pass. The four repository Actions secrets remain to be created manually because the GitHub connector has no repository-secret write action.
- Explained that changing the Android applicationId later does not require a new signing key; it creates a distinct installed app. User wants branding/package cleanup deferred while the app's core functionality is built.
- Removed the no-longer-needed Termux script and its CI syntax step from the repository. Earlier helper CI workflow run 28 (`43573474031`) passed; that check was for the now-retired script. The cleanup commit must be CI-verified independently.
- Next: user downloads/backups the key, stores password in Proton Pass and creates the four GitHub repository secrets. Then trigger Android CI to verify Release APK signature. Continue the functional foundation; do not wait on branding or app-ID finalization.



## 2026-11-14 — CI handoff after Termux removal
- The first cleanup commit removed `scripts/generate-release-keystore.sh` before removing the workflow's syntax-check step. Its run (workflow run 29, ID `43574064538`) failed exactly at `bash -n scripts/generate-release-keystore.sh`: file not found. This was a sequencing error, not an Android/Kotlin failure.
- The following focused workflow update removed the obsolete syntax-check step and completed successfully: run 30, ID `43574233803`, https://github.com/Batmancpu/Player/actions/runs/43574233803. Unit tests and CI-only debug APK assembly/artifact upload passed; Release signing was correctly skipped because repository secrets are not configured.
- The later chat-history/handoff commit triggered run 31, ID `43574286284`; its status must be checked before proceeding.
- The helper and Termux flow are fully removed. Do not reintroduce them.
- Added `CHAT_HISTORY.md` as the cumulative chronological session record. Future agents must read and append to it, while keeping all credentials out of the log.


## 2026-11-14 — Signing and handoff documentation CI verified through run 34
- Corrected run-number references in the handoff docs. Actual CI run mapping: run 28 = `43573474031` (helper syntax passed); run 29 = `43574064538` (temporary missing-helper failure); run 30 = `43574233803` (workflow fix passed); run 31 = `43574286284` (chat-history handoff passed); run 32 = `43574384432` (agent/history corrections passed); run 33 = `43574452938` (mandatory chat-log handoff passed); run 34 = `43574546390` (historical signing context clarification passed).
- Runs 30–34 completed successfully with JVM tests, debug APK assembly and artifact upload. Release assembly, signature verification and Release artifact upload were correctly skipped because the four repository secrets had not yet been configured.
- The only failed run in this cleanup sequence was run 29, caused by the deleted Termux helper still being referenced for one intermediate commit. The stale workflow step was removed in run 30 and all subsequent runs passed.
- Current main before this log update: `260adf70469f36f8dbed4a797c0899a5529e4aba`; latest verified workflow run 34: https://github.com/Batmancpu/Player/actions/runs/43574546390.
- Permanent key is generated/verified and delivered. User-side outstanding tasks: save the JKS and backup, store its password in Proton Pass, add the four repository Actions secrets. No signed Release APK exists yet.
- Exact next engineering task after secret setup is complete: validate the selected-folder provider on CPH2531, then implement a cancellable read-only recursive scanner and tests. Avoid branding/applicationId work until core app functionality is ready.

## 2026-11-14 — Start of recursive scanner (pure traversal and JVM tests)
- Starting main commit: 2f37020d8923f9f8e1d76c45270210cd7b25d5a3. Previous GitHub Actions run 35 (43574688992) passed.
- Added a small sequential, cancellable, read-only traversal engine that takes an explicit selected-root containment validator and provider child-query function. It discovers common videos and subtitle sidecars by extension/MIME, skips hidden/unsupported entries and de-duplicates by document ID.
- The engine deliberately propagates permission and provider errors rather than returning a partial scan that could be treated as authoritative by a future index.
- Added JVM tests for nested discovery, duplicates, root containment, provider failure and cancellation.
- This commit does not access Android storage yet; the next focused step is to wire a SAF DocumentsContract adapter and then expose scan results on the setup screen. No TMDB, playback engine or additional permission is introduced.
- Verification: GitHub Actions CI is pending for this commit; target OPPO device testing has not occurred.

## 2026-11-14 — User-approved six phone-verified phases and Obtainium release handoff

- User requested that one-folder access and offline file discovery/filename parsing/Room persistence be merged into Phase 1 rather than separate milestones.
- Adopted six deliverable phases recorded in docs/ROADMAP.md: (1) one-folder offline library; (2) TMDB identification and cached artwork; (3) cinematic real catalogue; (4) local video playback; (5) audio and subtitles; (6) polished Glass, QA and launch.
- At the end of each phase: pass CI and signing checks; publish a distinct Release APK on GitHub Releases with changelog; user tests on OPPO CPH2531; record evidence and gate acceptance before next phase.
- User intends to track released APK updates through Obtainium. Preserve existing permanent signing key and stable package identity and monotonically increase versionCode. Never use a debug APK as install/update channel.
- The canonical instructions for a future ChatGPT Work agent are docs/WORK_HANDOFF.md and AGENTS.md; all product history remains in existing repo Markdown.
- Checked main 95881e4 and CI #36 passed. GitHub Releases was empty; signed release steps were skipped because Actions signing secrets were not configured. No signed installable APK can be claimed now.
- Next: implement Android SAF adapter + scanner list UI and build gate, then parser, Room, incremental reconciler. Add manual signed release publication workflow; user must configure four signing secrets before publishing.

## 2026-11-14 — Connect scanner to actual Android local folder (phase 1 substep)
- Base commit 6c1c616442b335d9d999dcb96608f7842702db2b. Added SafLocalMediaSource reading DocumentsContract immediate-child queries using the one persisted read-only tree URI and Android external-storage provider allowlist. No broad permissions, media reads/writes or network calls.
- DocumentsContract.isChildDocument verifies each returned opaque ID remains inside the chosen root; unsupported/failed checks fail closed. The scanner itself handles deduplication, filtering and cancellation between queries.
- FolderSetupScreen now exposes manual Scan, Cancel, counts and a basic display of up to 100 discovered video filenames; errors do not silently masquerade as successful empty scans. This is a phase 1 prototype, **not** a persisted Room library yet. Device provider support remains unverified.
- Validation: CI pending; no release APK or OPPO handset test claimed. Next add filename parser, Room persistence and a scalable results screen, then signed milestone release.

## 2026-11-14 — Manual GitHub Release publication workflow for Obtainium
- Base commit 6ce3329ba44058d0e8102dca83f760307f5a7cee. CI workflow gains a manual publish_release input. Ordinary main pushes still compile/test and upload artifacts but do not publish every small change.
- A requested publish without permanent signing secrets fails. Signed APK certificate SHA-256 is checked against the project's public fingerprint.
- A successful manual publish will create GitHub Release v0.1.<run number> with a single signed APK asset, SHA-256 and package/signature/update instructions. The run number is APK versionCode.
- Verification via CI pending; no signed APK produced or claimed. User secret setup required.

## 2026-11-14 — Deterministic filename parser for offline Phase 1
- Base commit 6b77a1b6aafad8ded973fe882dab97ab4b48e728. Added JVM-only MediaNameParser (movies with optional year; SxxExx, 1x02, Season 2/05 episodes; Unicode names; release-tag trimming) and dedicated tests.
- Parser is local-only and never calls TMDB. Ambiguous cases remain unrecognized instead of inventing identities.
- This initial corpus is intentionally modest; later phase 1 work must add multi-episode, anime, duplicate remake and alternate naming tests before declaring parsing complete.
- CI pending. Next persist and present parsed library through Room rather than displaying only raw filenames.

## 2026-11-14 — Room persistence dependency gate
- Base commit 79150479be412fb76e1f429dfc3dda6f02eada22. Added KSP Gradle plugin 2.3.12 and AndroidX Room runtime/ktx/compiler 2.8.5 as dependencies only, in an isolated build commit before adding entities/DAOs.
- Version choice follows current Kotlin KSP quickstart (2.3.12) and AndroidX Room stable documentation (2.8.5) on 2026-11-14.
- CI pending; no database generated or shipped yet. Do not add database source before this dependency compile gate passes.

## 2026-11-14 — Phase 1 Room offline index and successful-scan reconciliation
- Base commit 476ac20a2feeea133fafe4df971f2dd5f53d618d. Added initial Room database IndexedMedia with per-tree/document identity, classified media and parsed name fields, plus DAO.
- Only after SafLocalMediaSource.scan completes, OfflineLibraryIndex atomically upserts discovered entries and removes records missing from the completed scan. Failed/cancelled provider enumerations leave previous Room rows untouched.
- UI loads the cached index at startup for the selected tree, saves scan results, shows parsed movie/episode labels; switching folders removes cached rows from the old tree. No original media files are written.
- Initial DB schema version 1; explicit migrations are mandatory before any future schema version change. Exported schema setup and instrumentation migration test still pending.
- CI verification pending and CPH2531 testing unverified. Do not declare phase 1 complete until the release APK and on-device acceptance gate.

## 2026-11-14 — Scalable Phase 1 offline library list
- Base commit 7779b701761a697500f72531519158d59a52446e. Replaced the first scan UI's 100-item truncation and eager text list with a height-bounded Compose LazyColumn. It displays all indexed video entries lazily in separate movie/unmatched and TV-episode groups with normalized labels.
- Updated the folder-grant instruction from future-tense scanning to the now-implemented Scan command. The list can read from offline Room rows after restart.
- Verification: CI pending; local handset scrolling and nested-scroll behavior are not yet verified.

## 2026-11-14 — Six-phase Work handoff and Phase 1 code progress

- User explicitly requests that each phase culminate in an installable, permanently signed APK in GitHub Releases for Obtainium, and that the phase is not marked complete until the OPPO handset installation/test is verified.
- Phase 1 merges one-folder local SAF access, nested video scanning, filename parsing, a Room offline index and incremental rescans. Later phases cover TMDB artwork/metadata, cinematic catalogue, local playback, audio/subtitles and production Liquid Glass/performance.
- New canonical docs/ROADMAP.md replaces ten-phase delivery order; docs/WORK_HANDOFF.md contains session continuation and operational rules for ChatGPT Work.
- Implemented after old main 95881e4: scanner Android SAF adapter, manual scan/cancel UI, local filename parser with tests, Room/KSP dependency setup and offline Room index, lazy grouped video list. Room only deletes stale rows in an atomic transaction following a completed scan; reads/writes are app-private only.
- CI: #37 docs plan passed; #38 Android SAF UI passed; #39 manual publication workflow passed normal CI; #40 parser passed; #41 Room deps passed; #42 offline DB passed; #43 lazy grouped list passed. Latest tested code commit: d3ecc17c0036f4ef2f5db036c970d9c810b2f206. CI evidence https://github.com/Batmancpu/Player/actions/runs/43582079994
- NOT verified: real device, provider compatibility, large-library scrolling, selected folder restricted access, permission-loss handling, manual release publication signing branch, full parser corpus or Room migrations.
- GitHub Releases was empty and no signed Release APK existed at review; user still needs to provide existing key through GitHub Actions secrets. Do not create a new signing identity, do not publish debug APK and do not claim a phase test happened.
- Next action for AI: strengthen Phase 1 acceptance tests and review actual provider behavior when the user has an installed signed APK. Next action for user: add the four existing release secrets as described in docs/ANDROID_SIGNING.md; no key/password material in chat.

## 2026-11-14 — User-authorized signing reset before first release
- At the user's explicit request, replaced the former **unreleased** signing identity with a newly generated JKS/RSA-3072 key. No GitHub Release previously existed (public Releases API empty), and no published signed APK had been produced. Do not claim a previously installed package was checked on-device.
- A new key was generated and re-opened with keytool. Public certificate SHA-256: 4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF. Private key and password are distributed as private ChatGPT conversation files, NOT GitHub commits.
- Updated the release workflow's certificate pin (lowercase hex) and release-note fingerprint; docs/ANDROID_SIGNING.md is the current source of truth. Old key/fingerprint historical records remain for audit but are superseded.
- The user must back up the new JKS, store password in Proton Pass and enter four repository Actions secrets manually. No signed APK has been produced with this new key yet; CI pending for documentation/workflow update.

## 2026-11-14 — Add safe commit-triggered first signed Obtainium test publication
- User reported adding four Actions secrets and requested a real installable GitHub Release APK to test Obtainium in-place updates. The GitHub connector cannot directly trigger Actions manual workflows.
- Added a narrowly scoped signed Release publication trigger for `main` commit subject prefix `release(test):`, in addition to the existing manual workflow_dispatch option. No ordinary push publishes a GitHub Release.
- Signing secret validation, tests, certificate verification, versionCode, signed APK hash and GitHub Release publication remain required; release notes identify Phase 1 as incomplete.
- This workflow edit must pass its own CI before a separate explicit test-publish commit is made.

## 2026-11-14 — Signing gate fixed for identical store/key password
- User reported four secrets configured. Test workflow run 47 (43583692161) failed before Gradle: the Base64 key, store password and alias were present, but GitHub passed an empty PLAYER_RELEASE_KEY_PASSWORD. No private values were printed.
- The current generated permanent JKS is documented with identical store and key passwords. Updated CI to reuse the store password if the optional separate key password secret is empty. The first three secrets remain mandatory; no key regeneration or manual replacement needed.
- This does not bypass key verification: keytool, signed Release build, apksigner certificate verification and SHA-256 pin still gate publication. CI re-verification pending. Do not mark an APK released until a real GitHub Release asset exists.…57236 tokens truncated…ludes brrMusic's Glass renderer/collapsing dock and offline-only release boundary. No brrMusic visuals, FPS, OPPO battery/thermal behavior or device acceptance are claimed. Next: continue local artwork discovery and full player controls/tests; the phone checklist is updated in `docs/PHASE1_PHONE_TEST.md`.

### Local artwork discovery — initial implementation pending CI
After publishing the offline Glass batch, started a local-only artwork improvement. `LocalArtworkMatcher` ranks exact adjacent image/video stem first, supports safe title-specific poster/cover/thumb suffixes, and avoids applying a generic movie poster to a multi-movie directory. Series can use `poster`, `cover`, `folder`, `series` or `season` image names. Only JPG/JPEG/PNG/WebP siblings are considered. `LocalArtworkResolver` checks the persisted tree grant and SAF ancestry, queries a bounded immediate sibling listing through the cancellation-aware cursor helper, caches only small listings for the current screen and returns a content URI; no images are added to the persistent index and no source/video bytes are opened or written. Cards and the featured hero prefer local tree art; existing fallback placeholders remain. Added pure matcher JUnit tests and Python privacy/source contract checks. Verification so far: 19 Python tests pass and `git diff --check` passes. This workspace cannot run Gradle/Android SDK, so Kotlin, Room integration and visual tests await CI. No APK. Next: CI verify and refine local artwork UI before the next single release batch.

### CI #274 — guard synthetic and malformed tree identifiers
CI #274 (`45003978652`, commit `9908617`) compiled the local art implementation but failed 7 synthetic UI cases because preview fixtures use opaque `synthetic-tree` identifiers, while the artwork resolver immediately invoked `DocumentsContract.getTreeDocumentId`. The resolver is now constructed via a guarded factory that returns null unless the URI is a valid external-storage SAF tree; cards and hero use their standard generated placeholder when unavailable. Valid persisted SAF trees retain the resolver. Local 19 Python tests and whitespace checks pass; no Android rerun yet and no APK. Next: commit and run complete CI.

### CI #275 — one companion object and row-count bound
CI #275 (`45004500275`, commit `9c833d1`) failed at Kotlin compile because the guarded factory companion and constants companion conflicted. Combined the factory and constants in one companion object. The same correction counts all cursor rows toward the 2,048 sibling limit, so directories/non-media entries cannot bypass the query bound. Updated Python source-contract test. Local suite: 19/19; diff whitespace passes; Android/Kotlin still awaits CI #276. No APK.

### CI #276 — Android UI passed; matcher expectation and mixed-series safety
CI #276 (`45010374889`, `d6934c5`) passed Kotlin compile and all 59 Android 15 tests, including invalid synthetic-tree fallback. The separate unit test job failed one matcher assertion because it expected `poster` rather than the fixture's document ID `art-poster`; implementation behavior was correct. Corrected the expected ID. Additional edge review found a generic series poster could apply in a directory containing episodes from multiple different shows. It now permits generic series art only if sibling episodes resolve to that one series, and a JVM regression covers mixed shows. Local 19 Python checks and diff check pass; Android/JVM rerun pending, no APK.

### CI #277 — prevent generic movie artwork from matching TV episodes
CI #277 (`45011122372`, commit `76512fc`) passed Android 15 instrumentation and compile. JVM tests then exposed a real false-positive: `videoCount == 1` generic movie cover rule also matched a series with one episode, making a shared-directory poster appear to override the series-specific guard. The movie generic rule now requires `!title.isSeries`; series art uses only exact/title-specific files or generic names when sibling episode parsing proves a single matching series. Multi-movie test now supplies the video sibling records, and the Python contract checks the movie-only gate. 19 Python tests and `git diff --check` pass; CI #278 is needed. No APK.

## 2026-11-22 — Apple TV reference audit and landscape-aware local hero
Researched Apple's current iPhone Apple TV screens, official HIG/WWDC materials and playback/focus guidance, iOS 27 updates, and Reddit user feedback on clipped episode names, unstable controls, large focus movement, low Glass contrast and artwork loading. Saved source links, a comprehensive screen/motion/accessibility checklist and brrPlayer acceptance mapping in `docs/APPLE_TV_REFERENCE_AUDIT.md`; community posts are treated as anecdotal failure signals. Updated the binding design specification and roadmap to use the audit and current offline-only product decision.

Implemented a separate local `BACKDROP` matcher role for explicit landscape filename suffixes (`backdrop`, `background`, `fanart`, `banner`, `wide`, `landscape`). The featured wide hero now requests a matching backdrop instead of cropping a portrait poster. Generic art remains gated on unambiguous siblings. Lookup stays filename-only, bounded, read-only and inside the persisted SAF tree. Added two JVM matcher cases and a Python source contract. Verification: Python suite 20/20, `git diff --check`, and all Android source XML parses. Kotlin/JVM and screenshot CI remain pending; no APK. Next: use the audit to finish the catalogue/player visual batch, then run full CI and publish one signed APK only when the complete batch is green.

### 2026-11-28 — Reference-project selection and implementation sequence
Reviewed maintained GitHub projects and primary Apple design guidance. Added docs/REFERENCE_PROJECTS_AND_IMPLEMENTATION_PLAN.md with a component/license/privacy matrix and five batches from SAF/artwork correctness through integrated player, glass and measured efficiency. Kept AndroidX Media3, Coil, and the already-integrated brrMusic Glass renderer as the selected stack. VLC/LibVLC is only a measured fallback after reproducible format failure; Next Player is a GPL behavior reference; Jellyfin/Findroid's server metadata/poster workflow conflicts with offline single-folder privacy. No provider networking or dependency was added. Docs-only; no Android build or APK. Local Python checks passed earlier in this session; full Kotlin/Android CI remains the immediate gate for pending code.

### CI #278 — Compose scope error and correction
The first integrated CI after removing reachable metadata UI found an extra closing brace in LocalLibraryScreen. The Glass dock was outside BoxScope, so Modifier.align failed compilation and later settings-sheet declarations produced parser errors. Removed the single misplaced brace; this restores the intended Box child scope. CI #278's Android instrumentation job stopped at compile, so no Android tests ran. Next push the precise correction, run full CI, inspect screenshots and JVM matcher results. No APK.

### CI #279 — Emulator rerun exposed a stale Glass-sheet threshold
CI #279 compiled the brace repair. Attempt 1 hit repeated Pixel Launcher ANR dialogs before the test UI launched; rerunning only the failed job isolated one failure out of 57 tests. In attempt 2, the accessibility snapshot showed the Glass switch visible and checked, but the test helper timed out waiting for the settings heading to be above a 100dp threshold; actual heading y was 144px in this emulator layout. Removed that geometry assumption. The helper now waits for the switch's accessible node to be within app bounds at stable bounds over three samples and scrolls only if it is not visible. Preference-off and activity-reopen assertions remain unchanged. Next: CI #280 verifies; no APK.

### CI #280 — wait for the modal's heading before searching switch
CI #280 completed Kotlin compilation and ran 57 Android tests; 56 passed. One run reached the settings modal before its content entered the accessibility tree, whose only node was “Close sheet”; test fallback then attempted a swipe without visible sheet text. Added a bounded, geometry-independent wait for “Library settings” to appear and hold stable bounds for three samples before looking for the switch. Settings and preference assertions stay unchanged. Next: CI #281; no APK.

### 2026-11-28 — Integrate Glass and reveal motion into the Media3 player
CI #281 (`46171461177`, main commit `724383d`) passed Android 15 integration/screenshot collection, JVM/unit/build, Room schema and privacy checks. Reviewed its synthetic `player-controls.png`: playback worked and labels were present, but its panels read as dark opaque chrome. The player now uses the already pinned brrMusic-derived renderer for the bounded top and bottom control surfaces. Capture is enabled only when the user's Glass preference is on, the platform supports the renderer and controls are visible; it shuts down again after auto-hide. Short fade/slide transitions reveal and dismiss the control rows. Track/audio and caption appearance sheets now use the same frosted glass treatment with dark readable fallback; existing subtitle/audio picker instrumentation captures screenshots for visual review.

The same change reconciles conflicting old handoff text: D-039/no network is authoritative; TMDB and other online metadata, remote subtitle service and credentials are excluded. Current context documents now record the user's request for one installable APK after the integrated app and final optimization/privacy checks; normal pushes still build unpublished CI debug artifacts.

Local verification: Python suite 23/23, `git diff --check` clean. Android compile/instrumentation and updated player/track/caption screenshot review await CI #282. No installable APK or Reno10 performance claim. Next: push this focused main commit, inspect complete CI and screenshots, fix any regressions, then proceed to resume/playlist and remaining player/catalogue completeness.

### CI #282 — restore player-sheet palette import
CI #282 (`46173207985`, source commit `bbbd88c`) stopped in Kotlin compilation before Android instrumentation. `PlayerTrackSelectionSheet.kt` still references `PlayerPalette.textPrimary` and `textSecondary`; the cleanup removed its import. Restored `com.mangoloads.player.ui.theme.PlayerPalette`. No production behavior change was needed beyond making the new sheet styles compile. Android instrumentation did not execute and no player screenshot artifact was produced for this attempt. Next: run local 23-test source suite and whitespace checks, push the correction, then inspect CI #283 and new screenshots. No installable APK.

### CI #283 — RenderThread recursion while playback Glass was enabled
CI #283 (`46173715046`, commit `836e057`) verified the restored `PlayerPalette` import at compile time, then `playerOverlayFollowsTransportControllerVisibility` crashed the Android 15 emulator. Logcat shows `SIGSEGV` in `libhwui.so` `computeTransformImpl`, 512 repeated frames, and a RenderThread stack overflow. The run ended at 8/57 instrumentation tests; its isolated subtitle/audio screenshots use the sheet's non-Glass fallback and are not evidence for the live player Glass appearance.

The most likely source is the `LayerBackdrop` graphics layer enclosing the top/bottom Glass surfaces that read from that same layer, making source capture recursive. It also enclosed the Media3 AndroidView. Moved the capture modifier onto the AndroidView/video node alone so sibling Glass controls are outside the recording boundary. Added a source-contract check protecting this composition scope. This fix must be confirmed on CI #284; if the crash persists, stop capturing the SurfaceView and switch to a bounded still frame/local-artwork backdrop. Python/diff validation for this correction is pending. No installable APK or device-performance claim.

## 2026-11-28 — CI #284 green; sample native video for player Glass
- **Verified main state:** CI #284 (`46174644283`, `a434b6e`) passed the Android 15 integration job (57/57), JVM/unit/debug build, Room v1–v4 schemas and privacy checks. The H-036 `libhwui` recursive transform crash did not recur.
- **Visual finding:** the synthetic player-controls screenshot remains black even though its fixture is generated as a blue 320×180 H.264 video and Media3's first-frame callback succeeds. Compose graphics-layer recording cannot see native SurfaceView pixels, so the capture does not prove live-video Glass sampling or broken handset playback.
- **Implementation under test:** added `PlayerGlassSnapshot.kt`, which requests one quarter-resolution `PixelCopy` into app memory after a video frame and relevant player/control interaction while Glass controls are visible. It does not poll decoded frames; the still is released when controls hide and when the player screen disposes. Replaced the player's live LayerBackdrop source with this SnapshotBackdrop still, reassigned `PlayerView.player` in AndroidView updates so changing a target attaches the new player, and removed opaque black underfills from live Glass surfaces while preserving solid fallback surfaces when Glass is disabled. Added an instrumentation assertion that samples the copied still and checks the blue fixture channel; the existing player screenshot now exercises this path.
- **Verification:** Python suite 24/24 and `git diff --check` pass locally. The workspace lacks a Gradle wrapper/executable and Android SDK; Kotlin compile/runtime remain pending CI #285. No installable APK, OPPO check or performance claim.
- **Next exact action:** commit and push this source, test and context correction on `main`; inspect CI #285's compile, PixelCopy assertion, all Android tests, release-checker/build/schema/privacy jobs and new player screenshot. Fix failures before starting resume/playlist behavior.

### CI #285 compile correction — Media3 surface accessor
CI #285 (`46176999548`, commit `54fd6ad`) stopped during `compileDebugKotlin` because Media3 1.11.1 does not export `R.id.exo_surface`. No Android instrumentation ran, and its screenshot step therefore produced no player artifact. Upstream `androidx/media` confirms `PlayerView.videoSurfaceView` is public; both product and instrumentation code now use that accessor and cast to `SurfaceView`. The PixelCopy behavior remains unverified. Local Python suite stays 24/24 and `git diff --check` is rerun before the correction commit. Next: push the compile repair and context update on main, then inspect full CI #286. No APK.

### CI #286 — native player-frame snapshot verified; episode navigation added
CI #286 (`46177555799`, commit `7f92a34`) passed its Android 15 instrumentation job (57/57) and the complete unit/build/Room-schema/privacy job. The new PixelCopy test sampled the blue channel from the synthetic local video frame; this confirms the emulator capture path only and does not establish handset Glass appearance, cost, or frame rate. No signed APK was requested or produced.

Added previous/next episode actions to the player transport only when the opened file is a recognized episode. Neighbor selection uses the already indexed local video names, case-insensitive series identity, season/episode/display-name ordering, and stable document-ID tie breaks; first/last episodes do not wrap, and movies/unrecognized files do not get episode controls. The actions reopen the chosen local document through the existing read-grant validation and resume-position path. Added JVM ordering/boundary coverage and an Android accessibility action regression. Local Python source/privacy suite passes 24/24, all 22 Android resource XML files parse, and `git diff --check` passes; Kotlin/Android verification is pending CI #287. No new APK. Next: inspect complete CI #287 and screenshots, fix any failure, then continue resume shelf and integrated player completeness.
## 2026-11-28 — CI #287 green; offline Continue Watching shelf pending

CI #287 (`46178960135`, commit `e501bf85367e64e527e96f4fd27d22bcc2b53876`) passed both Actions jobs: all 57 Android 15 instrumentation tests and the unit/debug build, Room v1–v4 schema and privacy gates. H-038 adjacent-episode navigation is verified in CI; this is emulator evidence only.

The next integrated catalogue change stores checkpoint duration and last-played time alongside the existing SHA-256-keyed tree/document resume position. The library gathers video IDs off the UI thread, loads only keys for videos indexed under the current tree and derives one most recently checkpointed item per parsed local title; legacy checkpoints without timestamps use parsed season/episode order. The Home shelf is capped at 12 cards, uses only same-tree local artwork, has accessible title/episode/position descriptions and a progress bar when duration is known, and opens through the normal validated local playback path. Completed/zero checkpoints remove position, duration and time keys. The selected-folder forget path clears checkpoint storage; writes and clear-all are serialized to prevent a late checkpoint from restoring data after deletion.

Regression coverage adds ordering/legacy/JVM cases, Android persistence checks and an accessibility-driven Home test that scrolls to the card, captures `continue-watching`, and activates the resumed episode. User-facing local artwork copy now accurately says all artwork comes from the selected folder. Python source/privacy tests pass 24/24; all 22 Android resource XML files parse; `git diff --check` passes. The workspace has no Gradle wrapper/executable or Android SDK, so Kotlin compilation, Android behavior and screenshot inspection await CI #288. No installable APK is produced at this intermediate feature edit. Exact next action: commit this batch with updated context on `main`, inspect CI #288's Android results and screenshots plus build/schema/privacy jobs, fix any failure, then begin the no-network dead-metadata source/schema audit.

### CI #288 — Continue Watching test-import correction
CI #288 (`46181059135`, remote main `723f23d4f0464e50a084cf31d194f6d95f311196`) compiled the production app and KSP outputs, then stopped in `compileDebugAndroidTestKotlin`: `LocalPlaybackAndroidTest.kt` referenced `Context.MODE_PRIVATE` in the new completion-key removal assertion without importing `android.content.Context`. No Android instrumentation, Room migration/runtime checks or screenshots ran, and the dependent unit/build/privacy job was skipped. Added the missing import. Python source/privacy checks and whitespace checks remain green; this compile-only correction awaits a new full CI. No APK. Next: publish the correction on `main`, inspect CI #289 completely, and only then treat the shelf batch as verified.

## 2026-11-28 — CI #289 diagnosed: lazy Home shelf test assumed an offscreen row was composed
CI #289 (`46181858335`, main `9a234e189d287122fcf251f9437478d11d379951`) compiled production and instrumentation sources and completed 56/57 Android 15 tests. The only failure was `PreviewUiAndroidTest.productionNavigationOpensHomeMoviesShowsAndSearch` expecting the Movie card accessibility node immediately after feature Play. The new Continue Watching shelf moves the Movies shelf farther down a `LazyColumn`; an offscreen nested `LazyRow` is not guaranteed to be composed. The app's Home selection and later filtered Movies card checks already cover the intended behavior. Removed only the invalid initial offscreen-node assertion and documented why. This is a test assumption correction, not evidence of a user-visible catalogue defect. Local Python/Android verification and full CI for this correction are pending. No APK.

### CI #290 — second offscreen/modal test assumption
CI #290 (`46182772558`, commit `58d729c91a9edf3fc0edd063f0f9e54ffe2c05db`) verified the initial Home navigation fix but still failed one Android 15 test (56/57 passed). `seriesDetailsGroupSeasonsAndPlaySelectedIndexedEpisode` initially opened a title from the Home shelf and its generic scroll/shell-swipe helper closed the details sheet before the Season 2 episode became visible. The failure dump shows the app back on Home and no sheet; it is an instrumentation navigation/scroll issue, not a media/playback exception. The test now selects Shows first, opens the unique card from the filtered grid, and scrolls only a modal list positioned below the sheet drag handle. It no longer performs an ambiguous fallback drag for this assertion. The production screen is unchanged. Python/Android verification is pending; no APK.


## 2026-11-28 — Offline provider removal and local-state cleanup (verification pending)
- Removed dormant TMDB transport, settings/credential screen, attribution UI, cached artwork layer, provider matching policy and provider tests/assets. The active release remains offline; the source tree has no provider request routes or injected credentials. Removed the last unreferenced “Metadata privacy” string.
- Reduced `PlayerLibraryDatabase` to `indexed_media` at v5. Migration 4→5 drops only the two retired provider tables; prior schemas and migrations remain for upgrades. Updated the instrumentation test to construct real v1 and v4 databases, seed synthetic v4 provider rows, and assert media/parent identity survive while the old tables disappear.
- Added retryable, background, one-time cleanup limited to the former no-backup settings file and AtomicFile sidecars, exact artwork-cache directory and exact AndroidKeyStore alias. It never reads the selected SAF tree. Added Android test fixtures that verify unrelated app-private files survive, symlinks cannot escape the exact artwork root, and a failed cleanup remains retryable.
- Updated CI schema assertions and privacy contracts; corrected the current roadmap/architecture/handoff to state offline-only, not obsolete online plans. Baseline CI #291 passed 57/57 Android tests before this batch. Local Python checks pass 25/25, 21 resource XML files parse and `git diff --check` is clean. This workspace has no Gradle/SDK executable; Kotlin, migration, Android cleanup, and schema v5 are unverified until GitHub Actions. No APK. The cohesive removal is on `main` as `bd6b193d2db11d16ce98abf90d2316d0567beb72`; CI #292 `46185956662` failed at Android-test compilation on the suspend DAO call, before instrumentation. The local coroutine correction is ready for the next commit.
- Next: commit the suspend-test correction, inspect the full next CI run and fix any further migration/runtime defects; extract its exact Room v5 schema only after the Android suite passes. Fix all Android failures before continuing. Preserve CPH2531 acceptance/performance as pending and create no interim APK.


## 2026-11-28 — CI #293 verifies offline provider removal and Room v5

- CI #293 (`46186833211`, commit `7f9f00d031928e8d63350921493dcc791e9e8805`) passed both jobs. Android 15 instrumentation: 36 tests, zero failures. Synthetic v1→v5/v4→v5 database upgrades preserve indexed media; private-data cleanup preserves unrelated files and refuses a symlink escape. JVM tests, debug assembly, static privacy checks and Room v1–v5 schema validation also passed. Release-only signing/publication stages were skipped; no installable APK was created.
- Reviewed CI catalogue, details, Glass on/off, caption settings, player controls and Continue Watching screenshots. They are synthetic emulator previews only, not CPH2531 appearance/performance evidence.
- Retrieved the exact KSP-generated v5 JSON from artifact `brrPlayer-Room-Schema-7f9f00d031928e8d63350921493dcc791e9e8805`; added it without hand-editing. Strengthened `test_app_identity.py` to require exactly schema snapshots v1–v5.
- Next: run Python/XML/diff checks and the follow-up main CI; then resume local subtitle-delay and integrated player quality work. Keep the single signed APK deferred until the integrated app and final privacy/efficiency review are ready.


## 2026-11-28 — CI #294 verifies checked-in Room v5 history

- Main commit `25e50aed2a8128102003a2633d065e68e2eab288` checks in the exact v5 schema emitted by CI #293 and makes the Python source test require exactly snapshots 1–5. The local suite passed 25/25 Python tests, 22 Android XML parses and `git diff --check`.
- CI #294 (`46187829152`) passed 36/36 Android 15 instrumentation tests, JVM tests, debug assembly, checked-in/generated Room schema checks and offline privacy gates. No signing/publication steps ran; v0.1.272 remains the latest installable release.
- Next batch: locally generate bounded private video-frame artwork when a title has no matched sidecar image, preserving offline-only operation and the read-only SAF boundary. Add cache identity/bounds tests and a synthetic SAF decode test before continuing subtitle timing/player polish.

## 2026-11-28 — Local video-frame artwork fallback (CI pending)

Implemented the next substantial offline-artwork improvement. When no safe adjacent poster/backdrop matches, `LocalArtworkResolver` uses `MediaMetadataRetriever` on the already-authorized local video and requests a scaled frame no larger than 480×720. SAF size and modified-time columns are optional; when present they participate in cache identity, and unknown metadata remains safe. `AssetFileDescriptor` ranges are respected, including deriving the remaining length from the backing descriptor size and start offset. Decode and disk work run on IO and are serialized; the source URI is validated as a descendant of the selected tree before opening.

Generated JPEGs are stored only under `cacheDir/brr-local-video-art`, with opaque SHA-256 names scoped to both the tree and document revision. The LRU cap is 48 MiB/512 entries. Temporary files are atomic-rename intermediates and are accepted/removed only when they match the cache's strict filename format. Folder switching and Forget clear only entries for the retired tree; unrelated cache files and other tree entries are preserved. Existing sidecar artwork retains precedence. No network, dependency, manifest permission or backup changes were made.

Added JVM tests for frame timestamp bounds, opaque revision/tree cache keys, LRU eviction, temporary-file ownership, and per-tree cleanup. Added an Android 15 synthetic SAF test that decodes a real bundled H.264 fixture, checks dimensions/aspect/size and cache reuse, verifies original bytes/mtime stay unchanged, then verifies Forget removes that tree's frame/partial while retaining a second tree's entry. Python contracts assert the read-only boundary and folder-switch/Forget wiring. Review found and fixed a validator mismatch that initially caused hashed `.tmp` intermediates to be rejected before rename.

Local verification: 26/26 Python checks pass, all 23 Android XML resources parse, and `git diff --check` passes. Kotlin/JVM, Android instrumentation, screenshot, debug assembly, schema and release privacy checks await full GitHub CI because this workspace has Java but no Gradle wrapper/executable or Android SDK. No APK was built. This feature is not yet CI-verified or phone-tested. Next: commit/push this batch directly to `main`, inspect all CI jobs, fix every failure, then continue subtitle delay/player accessibility and final integrated review. Do not claim Reno10 image quality, performance, battery or acceptance.

### CI #295 — resolver return statement
CI #295 (`46190052292`, commit `859b6d71fd1e023b459b584f72809c2b25b053bb`) stopped at `:app:compileDebugKotlin`: block-bodied `LocalArtworkResolver.find` had no explicit `return` for its final thumbnail lookup. Android instrumentation and the second verification job did not run. Added the return and a Python regression assertion so future edits keep the value flow explicit. This correction is local and unverified; next run must exercise the actual synthetic SAF frame test and all normal CI gates. No APK.

## 2026-11-28 — CI #296 artwork fixture test signature repair

CI #296 (`46190605360`, commit `687ed71be4cec28fbca6e95a6e0eed744e25eb86`) compiled the production app, but JUnit rejected the Android test class before running the artwork check: `localVideoArtworkUsesBoundedPrivateCacheAndLeavesSourceUnchanged` inferred `Boolean` because its final `runBlocking` expression was `File.delete()`. The Android runner then displayed a Pixel Launcher ANR dialog; many later Preview UI cases only reported that system dialog, so they need a clean rerun rather than product-code changes based on that contaminated state.

Changed the entry point to `runBlocking<Unit>` and added a Python contract that preserves the JUnit `void` method signature. This repair does not change production behavior. The local Python/XML/diff verification and full CI are pending; no APK was made and the frame-cache feature is not yet CI-verified. Next: push this test-only repair with the context, inspect the clean instrumentation run and secondary verification job, fix genuine findings, then continue the local subtitle-delay feature.

## 2026-11-28 — Bounded local subtitle delay and artwork-test discovery repair (CI pending)

Added a caption timing slider ranging from −10 to +10 seconds in 100-ms increments, an explicit positive/negative direction label, state/progress accessibility, persistence in the existing app-private visual preferences, and reset alongside caption size/position. No subtitle service, permission, dependency or network request was added. `LocalSubtitleParserFactory` delegates format support/parsing to Media3 1.11.1 and shifts only `CuesWithTiming.startTimeUs`, preserving cue payload and duration. Parser output windows move by the opposite offset; negative delay asks Media3 to return earlier cues as well, so a cue spanning the seek point can still initialize. On adjustment release, the current local item is reparsed at the current playback position and the prior play intent is restored; repeated slider drags do not rebuild the player.

Coverage adds bounded/tie-policy and sentinel/overflow checks, live offset and actual maintained SubRip parser tests, positive and negative seek-window assertions, stored preference boundaries, accessible slider/reset UI, and synthetic SAF SRT playback asserting that a +500-ms delay is reflected in cue delivery. CI #296's production sources compiled, but test discovery rejected the artwork fixture because JUnit inferred Boolean from `runBlocking`; the test now explicitly returns `Unit`, with a Python contract to prevent recurrence. The Pixel Launcher ANR dialog following that class error contaminated several unrelated UI lookups; the full suite must rerun cleanly.

Local verification: Python 30/30, all 21 Android resource XML files parse, `git diff --check` passes. This workspace has no Gradle wrapper/executable or Android SDK, so Kotlin/JVM tests, Android 15 playback/instrumentation, screenshots, Room/privacy/build gates await the next GitHub CI run. No APK, CPH2531 performance evidence or phase acceptance claim. Next: commit this combined subtitle/artwork-test repair with canonical context directly to `main`, inspect every CI job/artifact, fix failures, and continue remaining player/Glass/accessibility and measured optimization work.

## 2026-11-28 — CI #297 Media3 subtitle type import repair

CI #297 (`46192469798`, source `97677a313b4c30e12b104685a010be0cd48ad3ea`) stopped at `:app:compileDebugKotlin`, before Android tests or the second verification job. Kotlin reported `Unresolved reference 'CuesWithTiming'` at `LocalSubtitleTiming.kt:5`, then the parser wrapper's `parse` no longer matched the interface. Inspection of the pinned official Media3 1.11.1 `SubtitleParser.java` source confirms `CuesWithTiming` resides in `androidx.media3.extractor.text`; corrected the wrapper and JVM-test imports and added a Python package-contract assertion. This is a source compile correction only. The `runBlocking<Unit>` JUnit repair included in `97677a3` still has not reached instrumentation. Local checks after the import change and full CI are pending; no APK.

Also reconciled `docs/ROADMAP.md`, `docs/WORK_HANDOFF.md`, `docs/ARCHITECTURE.md`, `docs/REFERENCE_PROJECTS_AND_IMPLEMENTATION_PLAN.md` and `docs/DEVICE_TESTING.md` with D-039, the current main hash, the CI #297 failure and the local subtitle timing batch. Older dated provider content remains historical; active phone instructions no longer ask for network/provider testing. Next: run static checks, commit/push the compile and context repair to `main`, then inspect all clean CI jobs and screenshots. Continue player/Glass/accessibility and benchmark setup; no intermediate APK or device-performance claim.


## 2026-11-28 — CI #298 caption semantics compile repair
CI #298 (`46193019025`, source `7d039e7`) failed during `compileDebugKotlin` at `PlayerCaptionSettingsSheet.kt:143`: the new subtitle-delay slider assigned `stateDescription` without importing the Compose semantics extension. Added `androidx.compose.ui.semantics.stateDescription`, already used by neighboring player and library UI components. The failure occurred before Android instrumentation and the secondary JVM/schema/privacy job, so the local subtitle timing and bounded artwork tests remain unverified in CI. No APK was produced. Next: run the complete local Python/XML/diff checks, push this source fix with current handoff records, inspect the new full CI run and screenshots, and correct genuine failures. CPH2531 acceptance/performance remain unmeasured.


## 2026-11-28 — CI #299 caption test import repair
CI #299 (`46193872012`, main `23fcac8`) compiled production, then stopped at `compileDebugAndroidTestKotlin`: `PreviewUiAndroidTest.kt:426` referenced `mutableIntStateOf` without its Compose runtime import. Added the import and a Python source-contract assertion so the caption-delay accessibility test cannot regress to this compile failure silently. The Android runner did not execute, so the local SRT delay, thumbnail decode/cache/source-immutability and UI tests remain unverified; the secondary JVM/schema/privacy gate was skipped. No APK was produced. Also clarified D-017: remote subtitle search is superseded by the user's offline-only D-039. Local checks and a complete fresh CI run are required next; then review screenshots and continue with real-device-ready Macrobenchmark/Perfetto infrastructure. No Reno10 claims.


## 2026-11-28 — Repair subtitle tests and add release-like performance harness

CI #300 (`46194515168`, main `269b22e`) produced two independent results: Android 15 instrumentation passed 59/59, but the secondary job's 69 JVM cases contained two failures. The timing unit fixture used 750 ms even though persisted delay values intentionally snap to 100 ms steps; switched it to 700 ms and updated its expected cue time. A separate JVM test constructed Media3's real `DefaultSubtitleParserFactory` and threw in platform initialization because the parser uses Android runtime behavior. Removed that unsupported call. Actual SubRip parsing and the +500 ms cue-delivery check are already exercised through `createLocalPlayer` in the Android synthetic SAF fixture, so coverage stays at the correct runtime layer. A first local Python check incorrectly searched for a nonexistent `player` variable; corrected the assertion to the fixture's `reference` variable after reading the actual code.

Added release-like `benchmark` variant configuration with profileability and ProfileInstaller limited to that variant, plus `:macrobenchmark` cold/warm startup and Glass-on/off library-scroll journeys. The scroll test preserves/restores the user's local Glass setting. Added a run guide for the Reno10 with trace/reporting limits, official Android docs, an Android Performance Samples reference, third-party notices, and static configuration/privacy contracts. CI assembles both benchmark APKs but does not run timing tests on its emulator. No release APK, handset test, frame-rate result, battery/thermal measurement, or phase acceptance claim.

Before final verification, code review caught a benchmark install collision risk: a debug-signed benchmark variant must not reuse the permanent release package. Added application ID suffix `.benchmark`, updated package-visibility and instrumentation selectors, and labeled that app separately so it can coexist without replacing the release or its SAF grant. The first local Python run caught only a source-assertion variable-name mismatch; corrected it against the Android fixture. Final local verification now passes: 35/35 Python contracts, all 25 app/benchmark Android XML files parse, and `git diff --check` is clean. No Gradle executable/wrapper or ADB is available; benchmark target/test APK assembly and JVM verification await full CI. No APK/device performance/acceptance claim. Next: inspect the final diff, commit/push to `main`, inspect all Android/JVM/benchmark/schema/privacy jobs and screenshots; fix failures, then continue remaining integrated product work.

## 2026-11-28 — Correct benchmark CI task selector (CI #301)

CI #301 (`46196731822`, source `d900b505c0744f4dc2edddb7699bbf0645f0e132`) passed all 59 Android 15 instrumentation tests. Its JVM/build job failed before launching tests: `Cannot locate tasks that match ':macrobenchmark:assembleBenchmark' ... task 'assembleBenchmark' not found in project ':macrobenchmark'`. Root cause is the task selector, not Kotlin or Android source; `com.android.test` does not expose the target app's build-type-named assemble task. Changed `.github/workflows/ci.yml` to use the module's aggregate `:macrobenchmark:assemble` task, which builds available test-module variants. Updated current handoff, roadmap, project context, benchmark guide, issue record and this log. No APK was built and the Macrobenchmark source is still unverified. Local Android build is unavailable (no Gradle executable/wrapper or SDK); next run must prove the module assemble, JVM tests, Room schema and privacy gates, then inspect outputs before more source changes. No CPH2531, frame-time, thermal, battery or phase-acceptance claim.

## 2026-11-28 — Benchmark manifest label merge repair (CI #302)

CI #302 (`46197802572`, main `bb174c4883794de1dcb66196b1442d27b17cc8a0`) passed all 59 Android 15 integration tests and confirmed that the corrected `:macrobenchmark:assemble` task selector is valid. The JVM/build job then reached `:app:processBenchmarkMainManifest` and failed because `app/src/benchmark/AndroidManifest.xml` changes `android:label` while the main manifest already declares one. Added `xmlns:tools` and `tools:replace="android:label"` to make that intentional benchmark-only override explicit; added a Python source contract. No Kotlin compilation, benchmark APK or JVM/schema/privacy checks completed in #302. The fix is local/unverified; this workspace has no Gradle/SDK. Run 35 Python tests, parse all 25 XML resources and check diff whitespace, then commit/push this correction/context and inspect the next complete CI run. No install APK, CPH2531 result or performance claim.

## 2026-11-28 — CI #303 subtitle fixture identity correction

CI #303 (`46198470915`, source `c0412f80a7ff6cd14f5fd274e6e92f5cae23f178`) passed 59/59 Android 15 tests, verified the benchmark-only manifest label merge, and compiled `app:compileBenchmarkKotlin` plus `macrobenchmark:compileDebugKotlin`. The JVM run completed 68 cases with one failure at `LocalSubtitleTimingTest.kt:71`. Root cause was test-only: `FixedCueParserFactory` constructed a new `Cue` object per parse, but the test compared the two parse outputs with `assertSame`. Production's wrapper passes the parser's cue list through unchanged. Updated the fixture to own one `fixtureCue` and assert both output cues are that supplied object; the +700 ms timing and unchanged payload/duration assertions remain. The initial local Python run caught the source-contract test hard-coded to the old factory constructor; updated it to require the stable cue and both output identity checks. CI #304 passed the corrected test and all unit/build/schema gates; see the next entry. No release APK or handset/performance claim.

## 2026-11-28 — CI #304 green; player Glass and contrast polish started

CI #304 (`46199303702`, commit `c57ba2d`) completed successfully. The synthetic Android 15 suite passed 37/37 tests; JVM/unit tests, CI-only app/benchmark assembly and Room v1–v5 schema verification also passed. No release APK was requested, so release signing and release-manifest shell checks were skipped by design. Synthetic screenshot review of the #300 player capture found caption settings text near-black against a dark sheet, a 78%-opaque navigation tint, a 176dp Glass Lab fade reaching 98% opacity, and default Material3 slider thumbs/tracks rather than the specified interactive Glass thumb.

This focused UI slice is now in the working tree: the caption sheet explicitly supplies high-contrast text; seek, caption size, position and delay use a shared monochrome track and accessible active/focused/dragged Glass thumb with animator-scale reduced-motion fallback; the player propagates system reduced-motion state; the dock tint is 52% dark and Glass Lab keeps its backdrop visible behind the dock. A Python source-contract regression covers these choices. Follow-up source review also found the seek slider was controlled by playback position during a drag, so its thumb/time could stay visually stale. A new pure `playbackSliderPositionMs` helper now feeds slider value, elapsed label and accessible state while scrubbing; three JVM cases cover active/finished/clamped/unknown-duration states. This is source-level correction, not a claimed phone reproduction. Local verification passes: all 37 Python contract cases across 8 scripts, all 25 Android XML files parse, and `git diff --check` is clean. Commit `3bc9022` contains the source; it is local and awaiting push. Kotlin/JVM/Android and screenshot verification await the next CI. Physical OPPO appearance/performance remain unverified. Next: push commit `3bc9022` on `main`, inspect all CI steps and the new screenshots, repair findings, then continue remaining offline/player reliability and final-efficiency review. No APK is built at this intermediate step.

## 2026-11-28 — CI #305 Glass Lab interpolation compile repair

Pushed UI/seek batch `3bc9022` plus handoff `89985d3` to `main`. CI #305 (`46201664062`) reached Kotlin compilation but failed before Android tests: `GlassLabScreen.kt:286-287` called unresolved `Color.lerp`. This is a compile-time API usage error, not a renderer/runtime finding. Updated the source to import and invoke Compose's top-level `androidx.compose.ui.graphics.lerp` for both tab-specific backdrop gradient stops. The first local Python rerun caught a stale static contract that required the unsupported `Color.lerp` spelling; updated the contract to assert the new import and call. Static verification now passes all 37 Python contract cases, 25 Android XML parses and `git diff --check`. No dependency, permission, network, storage, signing, or release changes. No tests or screenshots completed in #305; Kotlin/Android verification remains pending. Updated AGENTS, work handoff, roadmap, project context and H-058. Next: commit/push the correction directly to `main`, inspect the complete next CI and screenshots, and repair failures. No APK, CPH2531 appearance/performance result, or phase acceptance claim.

## 2026-11-28 — CI #306 verifies Glass/seek repair

Commit `578a5a4` corrected `GlassLabScreen` to call Compose's top-level graphics `lerp` and updated the corresponding source-contract test after CI #305 caught the invalid `Color.lerp` usage. CI #306 (`46202401531`, source `578a5a45506ea250a6c3955fd4aaad0f3df827e2`) completed successfully: 37/37 Android 15 instrumentation tests, JVM/unit tests, CI-only app and Macrobenchmark assembly, and exact Room v1–v5 schema verification. Static repository gates pass (37 Python contract cases, 25 XML parses, `git diff --check`). I downloaded and inspected the screenshot artifact: caption controls/copy are legible in the dark sheet, player seek controls show the active thumb and time row, and the floating Glass dock remains above Android navigation. Release signing and release-manifest steps were skipped because the final APK was not requested. No installable APK was created. These synthetic results do not establish CPH2531 visual quality, frame timing, codecs, battery/thermals or acceptance. Updated current handoff, roadmap, reference plan, benchmark/design guides, README's one-final-APK policy, issue statuses and project context. Next: continue remaining local library/player correctness and premium presentation work in tested main-only batches; only build one final signed APK after all implementation and efficiency/privacy review.

## 2026-11-28 — CI #307 series-details scroll test recovery

Documentation handoff commit `03dfe47` triggered full CI #307 (`46203476961`) on the unchanged, previously green app source `578a5a4`. Android instrumentation passed 36/37 tests; only `seriesDetailsGroupSeasonsAndPlaySelectedIndexedEpisode` failed while trying to expose Season 2 Episode 1. The failure snapshot showed the North Star detail sheet remained open and the Season 1 count/rows were present, but no forward-scroll accessibility action was reported. CI #306 passed this exact test, so this is intermittent semantics/action discovery rather than a confirmed production crash. Updated `revealByScrolling` to keep its accessibility scroll-first path and fall back to `swipeUpFromVisibleSheetText`, an existing helper whose gesture starts in visible modal content below the drag handle and ends above Android's navigation/gesture area. The test still requires Season 2 Episode 1 to become visible and select the indexed document. No production source or APK changed. Static checks pass: 37 Python contracts, 25 XML parses and `git diff --check`. Full #308 CI remains pending; H-059 records the issue. Next: commit/push with docs to `main`, inspect #308 and fix any further actual failures, then resume the AndroidX Macrobenchmark player/seek/peak-memory batch. No physical-device evidence or performance claim.

## 2026-11-29 — AndroidX player seek and peak-memory Macrobenchmark batch

Committed H-059's test-only series-details scroll fallback as `ff09a5f` and pushed directly to `main`. CI #308 (`46204365195`) passed the Android 15 integration job; the secondary JVM/build/Room/privacy job was still running at the time of this update. In parallel, the next measurement gap is addressed in the local worktree: add two repeated local-player seek journeys (Glass enabled/disabled), select the featured local Play action, wait boundedly for an enabled accessible seek slider, drag only inside its bounds in both directions, and restore the benchmark app's original Glass preference. Scroll and seek journeys now collect `FrameTimingMetric` and peak process memory via AndroidX `MemoryUsageMetric.Mode.Max`. Added static regression coverage and expanded the benchmark/design guides with setup prerequisites, scope and limitations. Official AndroidX docs specify `Max` returns the largest sample and defaults to ART heap, anonymous/file RSS and GPU counters when available; it is not a whole-device, battery or thermal measure ([API](https://developer.android.com/reference/androidx/benchmark/macro/MemoryUsageMetric), [Macrobenchmark guide](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)). Local verification: 38/38 Python contract tests, 25 XML parses and `git diff --check` pass. No app playback/privacy code or APK changed. Benchmark Kotlin compilation, synthetic CI and phone measurements remain pending; no performance result is claimed. Next: commit/push H-060 and canonical handoff on `main`, inspect #308 and the resulting CI compilation, repair any measured/logged failures, then continue the remaining integrated product and final efficiency/privacy audit.

## 2026-11-29 — H-059 CI verified; H-060 benchmark compiling

CI #308 (`46204365195`, H-059 commit `ff09a5f`) is fully green: Android 15 instrumentation passed 37/37 with no failures/skips; JVM/unit checks, CI-only app and Macrobenchmark APK assembly, exact Room v1–v5 verification and offline privacy gates also passed. The synthetic screenshot artifact was downloaded through GitHub and visually reviewed. The bounded swipe fallback reveals the indexed Season 2 episode; the Glass dock remains above Android navigation. These are emulator screenshots, not OPPO evidence.

H-060 was committed and pushed directly to `main` as `6bcbac7`. CI #309 (`46205088616`) passed its Android 15 instrumentation job; the secondary Gradle job is compiling/applying the updated Macrobenchmark and completing JVM/schema/privacy gates. The added player seek tests use a prepared local playable video, an enabled accessible slider and in-bounds drag gestures for Glass on/off. Scroll/seek metrics include `FrameTimingMetric` and AndroidX peak process memory. Official AndroidX docs state that `MemoryUsageMetric.Mode.Max` selects the maximum sample and defaults to ART heap, RSS and GPU process counters when available; it is not a battery/thermal or device-wide memory measurement. Static checks pass 38 Python contracts, 25 XML parses and `git diff --check`. No APK was created. Next: inspect all of #309, fix any compile/package errors, and continue the outstanding product appearance/reliability and final privacy/security/size/efficiency work. CPH2531 performance, appearance and acceptance remain unverified.

## 2026-11-29 — CI #309 benchmark API correction

CI #309 (`46205088616`, source `6bcbac7`) passed the Android 15 instrumentation job. The secondary Gradle job completed unit tests, then stopped while compiling `:macrobenchmark:compileDebugKotlin` at `LibraryMacrobenchmark.kt:135`: `UiObject2.bounds` does not exist in AndroidX UI Automator. The official [UiObject2 API](https://developer.android.com/reference/androidx/test/uiautomator/UiObject2) exposes `getVisibleBounds()`. Replaced the property access with that method and added a static regression contract to prevent recurrence. Local static verification after the fix: 38/38 Python contracts, all 25 XML parses, and `git diff --check`. Benchmark APK assembly, Room schema, and privacy gates did not run in #309; no release APK was requested. Next: commit/push this repair and context to `main`, inspect full CI #310, and fix any remaining issue before considering H-060 verified. The new benchmark remains a physical-device test plan, not a performance result.


## 2026-11-29 — H-060 benchmark correction verified by CI #310

Commit `975c831` changes the player-seek Macrobenchmark to use AndroidX UI Automator's supported `UiObject2.getVisibleBounds()` API and adds a Python source-contract regression. CI #310 (`46206128266`) is fully green: Android 15 37/37 tests, JVM/unit checks, CI-only app and benchmark assembly, exact Room v1–v5 schema verification and offline/privacy gates. The earlier #309 failure is resolved. CI does not execute frame-timing/memory scenarios and the run did not enter release-signing stages; no installable APK was built. Local static checks pass 38 Python tests, 22 app XML parses and `git diff --check`. The new harness measures startup, scroll and local-video seeking with Glass on/off plus frame timing/peak app-process memory only when run on physical hardware. No OPPO, performance, battery, thermal or acceptance claim. Next: continue the integrated catalogue/player/accessibility and offline SAF audit; preserve one final APK after all feature work and final review.


## 2026-11-29 — R8 release size optimization (assembly verified; launch smoke pending)

The published v0.1.272 APK asset is 31,803,685 bytes. Source review found the release build explicitly disabled R8 and did not shrink resources. Following current Android guidance for AGP 9.3.1, changed `app/build.gradle.kts` to use `optimization { enable = true }` on `release`; that DSL enables code and resource optimization. CI #312 passed R8 benchmark assembly, JVM/unit, Room v1–v5, offline/privacy and 37/37 Android tests. The minified `.benchmark` APK measured 4,724,692 bytes, an indicative proxy and not the exact signed-release size. Log search found no R8 missing-class/keep warnings. The actual R8 variant has not yet been installed/launched. A CI-only smoke was added to build/install the `.benchmark` package on Android 15, launch MainActivity and require the first-run “Choose library folder” screen. Local checks now pass 40 Python contracts, 24 app XML parses, CI YAML parsing, `bash -n` and `git diff --check`. Official sources: [Enable app optimization with R8](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization) and [Android app size reduction](https://developer.android.com/topic/performance/reduce-apk-size). No install APK or app identity/signing/privacy change. Next: verify minified launch and shrink-sensitive database/artwork/playback flows in CI before using R8 in the final signed APK.

## 2026-11-29 — Remove misleading Glass Lab route (verification pending)

Commit `fcf1587` addresses the user report that Glass Lab looked broken. Source review confirmed its Home/Movies/Shows/Search controls only changed a demonstration hint; they did not navigate the real library. The screen was a prototype, while production catalogue/player already use the brrMusic-derived renderer/dock. Removed the prototype route/screen, setup/settings buttons, and lab-only strings; retained the real Liquid Glass preference and production surfaces. Replaced lab-only instrumentation with production navigation/dock bounds, collapse/expand, selection checks and actual catalogue Glass-on/off screenshots. Added a CI-only minified launch smoke. Updated the phone checklist, D-018 sequencing, SAF audit, handoff and context. Local checks pass: focused Glass contracts 8/8, full Python suite 40/40, all 24 Android XML files, workflow YAML, smoke-script syntax and `git diff --check`. Android/Kotlin/screenshots remain pending CI. This does not verify CPH2531 appearance or performance. Next: push to `main`, inspect full Android CI/screenshots and minified startup smoke, repair findings, and continue remaining product work. No APK/release at this intermediate fix.

## 2026-11-29 — CI #313 dock journey test correction and cancellation coverage

CI #313 (`46209848986`, commit `74a2230ec54fc4efac7af094c8af7f2ff236e664`) compiled and ran 35 Android 15 instrumentation tests; 34 passed. The sole failure was `productionNavigationOpensHomeMoviesShowsAndSearch`: after navigating the synthetic Home catalogue to Continue Watching, the test expected the production dock to collapse, but it had only used `AccessibilityNodeInfo.ACTION_SCROLL_FORWARD`. That command can page the list without reproducing the pointer-driven nested-scroll path used by a person. No product crash or accessibility regression was observed; the test assertion is inconclusive for physical swiping. JVM/build/schema/privacy gates and the R8 launch smoke did not run because instrumentation failed first. The synthetic test now drives an in-bounds `input swipe` gesture over the catalogue for collapse and reverse-swipe expansion, while retaining accessibility paging to bring the resume card into view. An adjacent Android regression verifies cancellation text, cached Aurora visibility and its Play action. Local verification currently passes all 40 Python contracts and `git diff --check`; Android/Kotlin behavior remains pending a clean full CI run. No APK or CPH2531 evidence. Next: commit/push the completed test and context changes directly to `main`, inspect fresh complete CI and screenshots; if touch swipes still fail, correct the production nested-scroll connection rather than weakening the assertion.


## 2026-11-29 — Reconcile Phase 1 audit with current implementation

The top of `docs/PHASE1_AUDIT.md` still presented the 2026-11-14 v0.1.53 baseline, old H-009–H-011 findings, and “no androidTest sources” as current, although those findings are now covered by serialized `LibrarySession`, root/grant recovery, bounded/cancellation-aware SAF, transactional Room and current synthetic Android tests. Added a dated current-state summary, explicit CI/device evidence limits, and clearly labeled the original findings as historical. Reconciled Phase 1 roadmap steps 1–6 to source/test coverage; step 7 remains partial because the CPH2531 provider/revocation/restart/source-immutability and performance evidence is pending. Current main is `8c48402`; CI #314 (`46210931685`) is running the actual-touch dock and cancellation UI tests. No behavior, permissions, dependencies, APK or release changed. Static checks are pending after this documentation-only update. Next: rerun Python/XML/workflow/shell/diff checks, inspect #314, then fix CI or continue implementation from the five-batch plan. No phone acceptance/performance claim.


## 2026-11-29 — CI #314 exposed test ordering before dock swipe assertion

CI #314 (`46210931685`, source `8c48402`) compiled and ran 36 Android 15 tests; 35 passed. The sole failure was `productionNavigationOpensHomeMoviesShowsAndSearch`: it tried to click the Continue Watching item after issuing the new upward touch swipe, which had scrolled the item offscreen. The error was `No clickable navigation item for Continue watching North Star, S01 · E01 · 0:10`. The dock-collapse assertion was never reached, so this run neither verifies nor disproves the real touch behavior. The CI-only R8 launch smoke and later JVM/build/schema/privacy job were skipped. Reordered the test to click/assert the indexed episode while visible, then independently perform bounded upward/downward swipes and check dock collapse/expand. Separately reconciled the stale 2026-11-14 Phase 1 audit/checklist with current source/test coverage and explicitly retained actual Reno10 provider/revocation/restart/immutability/performance acceptance as pending. Prior static checks passed 40 Python contracts, 24 XML parses, CI YAML, smoke-script syntax and diff checks; rerun now. No production source or APK changed. Next: commit/push test plus docs to `main`, inspect complete CI #315/screenshots and fix any real failure.


## 2026-11-29 — CI #315 dock and R8 smoke verified; player speed menu polish pending

CI #315 (`46211522069`, source `b436c8a6cc3c637adfbaf6f837f896ade41c935e`) passed Android 15 instrumentation, including Continue Watching activation before the separate real touch swipe collapse/expand assertions, plus cancellation retaining the previous playable cached result. The minified `.benchmark` package assembled, installed and launched to the folder-selection screen. CI's second job is still running unit/build/benchmark assembly, Room v1–v5 and privacy checks; no release signing/publication was requested. The test screenshot artifact uploaded as `brrPlayer-Android15-tests-b436c8a6cc3c637adfbaf6f837f896ade41c935e`; its contents are not visually reviewed in this environment.

A new uncommitted player enhancement applies the existing bounded `liquidGlassOrFallback` surface to the playback-speed menu, marks the current speed selected for accessibility, improves text contrast, and captures a synthetic speed-menu screenshot. The regression checks default selection and changing to 1.5x. Source/Kotlin/Android behavior is unverified until the next Actions run because this workspace has no Gradle/Android SDK. Local pre-edit baseline was 40/40 Python contracts, 24 XML parses, YAML and shell checks, with clean diff hygiene.

No APK was generated; v0.1.272 remains the latest signed release. Next: run static checks, finalize current status across handoff/context/roadmap/Glass/issues, commit/push the speed-menu change directly to `main` after CI #315 finishes, then inspect CI and repair all findings. Continue the integrated catalogue/player/privacy/size/efficiency review; final CPH2531 appearance, frame pacing, thermal/battery behavior and acceptance remain unknown.


### CI #315 complete — 2026-11-29

Both jobs in CI #315 (`46211522069`, main source `b436c8a6cc3c637adfbaf6f837f896ade41c935e`) are green. Android 15 instrumentation passed the cancellation/cache-playability journey and the reordered Continue Watching activation followed by independent touch-driven dock collapse/expand. The R8-optimized `.benchmark` app installed and displayed the first-run folder screen. The other job passed Python release-checker fixtures, JVM tests, app/Macrobenchmark assembly, Room v1–v5 export/verification and the offline/privacy contract. It reported the release-like `.benchmark` APK at 4,699,404 bytes versus 4,724,692 bytes in CI #312; that 25,288-byte difference is a proxy comparison, not an exact signed-release size or a performance measurement. Release signing, release manifest/signature checks and publication were skipped because this was not the final release commit.

The screenshot artifact is uploaded but not visually reviewed here. CI #315 validates the source at `b436c8a`; it does not cover the current uncommitted playback-speed menu change. Next: commit the current player-menu Glass/selection work plus its Android regression and updated records, then inspect the new full CI/screenshot artifact. Do not claim CPH2531 appearance, frame rate, memory, thermal, battery or acceptance from synthetic CI. Latest signed APK remains v0.1.272; no interim APK.


### Player speed menu auto-hide regression found — 2026-11-29

Source review after committing `a55036d` found `LocalPlayerScreen` auto-hid its top/bottom chrome after 2.5 seconds while the playback-speed `DropdownMenu` could remain open. This could leave the user interacting with a detached popup and hide the transport context. The speed selector now reports expanded state to the parent player; `LaunchedEffect` cancels/suspends auto-hide while expanded and restarts the timer after dismissal or selection. The Android playback-overlay integration test opens the menu, waits three seconds, verifies both header and rate option remain visible, then changes rate.

The source/test change is uncommitted and not compiled; CI #316 only covers `a55036d`, which is currently testing the preceding Glass-menu/selected-state feature. No APK or device evidence. Next: inspect #316, run local static checks for the follow-up, commit it with AGENTS/issue/handoff/history updates, then inspect the next full CI and fix any failure.

### CI #316 diagnosis and local correction — 2026-11-29

CI #316 (`46212694251`, source `a55036d`) compiled the Glass-backed speed menu but its Android suite failed one UI assertion. Its failure snapshot contained all five speed options; the test incorrectly required selection state on the child Text node rather than the menu item's merged semantics or ancestor. Updated it to use the existing ancestor-aware selection helper, now using the localized selected string. This does not change the product's selected semantics. Refreshed the current Android architecture, target-device optimization status and Glass engine review so they distinguish verified CI facts from pending hardware evidence.

The separate H-064 auto-hide fix remains local and unverified. Its Android test exercises the speed popup during active playback for three seconds, ensures controls remain visible, then selects a rate. It temporarily enables the Glass preference before composing the screen and restores the prior value in `finally`, so the screenshot verifies the bounded Glass surface without leaking preference state.

Workspace verification: Python source/privacy suite 40/40, Android XML parse 22/22, `git diff --check` clean. No Android SDK/Gradle wrapper is available locally; CI #316's JVM/build/schema/privacy job was skipped because instrumentation failed. No APK/release; signed v0.1.272 remains current. Next: commit/push the test correction, H-064 source/test, and context as a single main-only change, inspect complete CI/synthetic screenshots, fix any findings, and continue final integrated review.

### CI #317 callback compatibility repair — 2026-11-29

Commit `1d7daf32d49eeec84d2f8848c6c30cd2c24b5f17` reached `main`. CI #317 (`46213899077`) compiled production code, including H-064, but stopped at `compileDebugAndroidTestKotlin`: the preview test still used the old trailing-lambda call `PlayerSpeedButton(speed) { ... }`. Adding `onMenuExpandedChange` after `onSpeedSelected` made that lambda bind to the new Boolean callback, yielding “no value passed for onSpeedSelected” and a Boolean/Float mismatch. Reordered the parameters so `onSpeedSelected` remains last and old trailing-lambda calls remain valid; production still uses explicit named arguments. Android instrumentation, R8 smoke and the second JVM/build/schema/privacy job were skipped after this compile failure. H-064 runtime behavior and screenshots remain unverified. Next: run static checks, commit/push this focused compatibility fix plus current documentation on `main`, inspect CI #318 fully, then continue the final privacy/decoder/size/performance review. No APK; v0.1.272 remains latest signed Release.


## 2026-11-29 — Diagnose and patch Xvid MPEG-4 renderer mapping

CI #331 (`46232874243`, source `54d2635`) compiled the Android app/native FFmpeg and ran 39 Android 15 integration tests; 38 passed. The former timeout-thread diagnostic is resolved. The remaining AVI case reached `STATE_ENDED` with no player exception and no first frame/video track. Source trace identified a pinned NextLib mismatch: `ffextractor.cpp` exposes FFmpeg `AV_CODEC_ID_MPEG4` as `video/mp4v-es`; the FFmpeg build already enables decoder `mpeg4`, but `FfmpegLibrary.getCodecName()` has no case for that MIME. Upstream tracks the same gap in https://github.com/anilbeesetti/nextlib/issues/110.

Added a single exact-anchor downstream mapping `video/mp4v-es` → `mpeg4` to the content-addressed generated NextLib copy in `settings.gradle.kts`. The pinned submodule remains untouched; a changed patch signature forces Gradle to regenerate the copy. `verify_nextlib_source.py` and the CI invocation now require this mapping. Added a fixture test that applies the exact anchor to the real pinned source and validates generated output, plus richer Android failure summaries for group type/support and format MIME/codec/dimensions. Updated H-069, D-042, third-party provenance, architecture, roadmap, project context, chat history and handoff.

Local verification: script suite 59/59, Android XML 24/24, Python syntax, CI YAML, shell syntax, `git diff --check`, and host FFprobe confirms the synthetic fixture is MPEG-4/XVID. No Gradle/Android SDK is installed locally; therefore generated-copy configuration, Kotlin compilation, actual Android first-frame/SRT playback, R8 launch, Room/privacy/licenses/size and final signing are unverified. CI #334 (`46234103642`) is testing commit `825f92c` without this patch. Next: verify the newest full run #335 and repair any remaining failures. No APK; latest signed release remains v0.1.272. Actual CPH2531 decode, Glass, frame timing, battery/thermal and acceptance remain unknown.

## 2026-11-29 — Harden GitHub checkout credential lifetime

CI #334 (`46234103642`) completed with the expected Xvid failure because its `825f92c` source predates the renderer-map patch. CI #335 (`46235650745`) passed Android 15 instrumentation for `43037cf`, including the generated `video/mp4v-es` → `mpeg4` correction, Xvid first frame, and selected local SRT cue. Its R8-optimized app launch and synthetic screenshot collection also passed. The dependent verification job passed unit tests and CI-only app/benchmark assembly, generated-source offline-policy, release-like size, native notices and benchmark privacy/identity. Room schema export is active; release-only signing checks are skipped for this normal push.

Security review found both `actions/checkout@v6` steps left credential persistence at its default while project-controlled Gradle and test code ran. No exposure was observed. Set `persist-credentials: false` in both checkout jobs, preserve the explicit main-release `GH_TOKEN` use, and add a static regression to `test_nextlib_build_policy.py`. GitHub's v6 action documents the opt-out: https://github.com/actions/checkout/blob/v6/README.md#persist-credentials. Recorded as H-066 and D-044; this is preventive hardening only. Also reconciled the active roadmap: bounded Glass is already integrated in selected controls, local-art matcher/cache tests exist, and CPH2531 visual/provider quality remains unverified.

Local checks after source/test edits pass: Python 59/59, `py_compile`, `bash -n scripts/*.sh`, workflow YAML parse, 24 Android XML parses and `git diff --check`. The focused checkout-policy test also passes. Android/Gradle verification for the security change is unavailable locally; remote CI #335 has passed instrumentation, R8 launch, screenshot capture, unit/app/benchmark builds, offline policy, size, license notices and release-like manifest privacy; Room export remains active. No APK was signed or published; latest Release remains v0.1.272. Next: inspect #335's full verification gates, then commit/push this credential-hardening slice on `main`, verify its full CI and continue final source-backed Glass, privacy, dependency/license/size and efficiency review. CPH2531 performance/acceptance remain unverified.

## 2026-11-29 — Improve resting Glass selection contrast

Reviewed the CI #335 Android 15 screenshots for catalogue Glass enabled/disabled and zoomed the dock region. The selected Home tab remained semantically selected but its resting pill was substantially less legible in the layered Glass surface than in the opaque fallback. Raised the resting indicator fill from 20% to 28% and added a source regression. This is a visual refinement, not evidence of CPH2531 appearance or performance.

Local verification after the visual change: full Python, XML/YAML, Python/shell syntax and diff hygiene rerun pending. CI #335 has passed unit/app/benchmark, generated offline policy, release-like size, native notices and privacy gates; Room schema export is still running. No signed APK was produced. Next: finish CI #335, rerun local checks, push security/Glass changes on main and inspect full CI including updated Glass screenshots.

## 2026-11-29 — Integrate CI hardening, Glass contrast and ABI size controls

Fetched complete GitHub run #335 (`46235650745`) job/artifact status: both jobs are successful. Android 15 verified Xvid AVI first-frame decoding and the selected local SRT cue; R8 launch and screenshot capture passed. Unit/app/benchmark, offline-policy, license, identity/privacy and Room v1-v5 schema export/validation passed. Signing was skipped because this was a normal push. The benchmark-like APK measured 71,148,087 bytes and included native `.so` files for four ABIs. Screenshot inspection showed the Glass resting Home pill was less distinct than the solid fallback; raised its fill from 20% to 28% with a source-contract regression.

Added a reviewed package-size strategy using Android's current NDK ABI guidance: Release is configured for one `arm64-v8a` APK, while the separate profiling/smoke `benchmark` variant keeps `arm64-v8a` and `x86_64`; debug instrumentation retains emulator support. Added `verify_apk_abis.py` plus synthetic ZIP tests to inspect the exact `.so` ABI directories and compressed/uncompressed payload size. Routine CI checks only the benchmark package; the installable Release build and its ABI/size verification remain behind the final signed-release gate to honor the no-interim-APK request. README and future release notes disclose that x86/32-bit devices are unsupported by that one Release APK. Source pinned licenses and privacy policy are unchanged.

Two initial local test assumptions failed: the Macrobenchmark source test expected the previous task-string adjacency after `assembleRelease` was deliberately excluded from routine CI, and a short synthetic ZIP payload did not compress. Updated the task assertion to check individual tasks and used compressible fixture bytes. Final local checks pass Python 62/62, Python compilation, `bash -n scripts/*.sh`, YAML parsing, all 24 Android XML parses, and `git diff --check`. No Gradle or Android SDK is installed here, so new AGP packaging, R8 screenshots, Room/runtime and precise APK size are unverified. No installable Release APK was built or published. Next: commit and push this main-only batch; inspect the full fresh Android 15/R8/privacy/license/schema CI, actual benchmark ABI/size and refreshed Glass screenshot. After the complete product/efficiency audit, the sole signed Release run must verify arm64 packaging, signing continuity, identity, privacy, notices, hash and exact size. CPH2531 behavior/performance/acceptance remain unknown.


## 2026-11-29 — Synchronize Glass screenshot and media-file type policy

CI #336 (`46240237819`) passed 39/39 synthetic Android 15 instrumentation tests, R8 optimized launch and screenshot collection. Visual review found the first `catalogue-glass-on.png` capture was only the activity's neutral background; the test took the screenshot immediately after `setContent`, before the first Compose layout/frame. Subsequent Glass-off and dock/catalogue captures render correctly. Add an explicit bounded accessibility wait for the visible catalogue title before the initial capture, preserving the capture delay for finite transitions (H-077).

Source audit found a media-type consistency gap: the scanner accepted ASF/DivX and `.sub`, but the filename parser did not strip ASF/DivX extensions and playback had no verified `.sub` MIME/paired VobSub resolver. FFmpeg describes VobSub as an `.idx` plus `.sub` pair; the current SAF resolver supports one subtitle document at a time, so treating either as a verified track is incorrect. Consolidate video extensions, legacy-container MIME routes and playable subtitle MIME mappings in `LocalMediaFileTypes`, consumed by scanner, parser, local-artwork detection, same-parent matcher and SAF sidecar validation. Stop indexing `.sub`/`.idx` until paired-document and text/binary format detection is implemented; keep SRT/VTT/ASS/SSA/TTML behavior unchanged (H-076/D-047).

Local verification: Python source/privacy suite 63/63; Android main resources XML 22/22; `git diff --check` passes. One old static decoder contract initially expected hard-coded AVI MIME handling; updated it to verify the shared mapping instead, after which all 63 Python checks passed. This workspace has no Gradle, Kotlin compiler or Android SDK, so these Kotlin and screenshot-test edits remain unverified. CI #336's Android, optimized app, ABI, offline, manifest and license gates passed; only Room schema export/validation remains. The patch adds no Room changes, so it is pushed while #336 completes; require full CI #337 plus refreshed Glass screenshot inspection. No APK was signed/published; v0.1.272 remains latest. No CPH2531 claim.


## 2026-11-29 — Push media type policy and synchronized Glass screenshot capture

Committed and pushed `648f0c8bf8d87fa568185b82ae44e19054cdba25` on `main`. The patch shares video, subtitle and legacy-container MIME rules across scan, parsing, artwork, matching and SAF playback validation; fixes ASF/DivX suffix parsing; excludes unsupported unpaired `.sub`/`.idx`; and waits for the accessible catalogue title before the first Glass-on screenshot. CI #336 (`46240237819`) completed successfully, including all 39 Android 15 instrumentation tests, R8 launch/screenshots, JVM/unit and app/benchmark builds, offline/privacy/license/ABI checks and Room schemas v1–v5. Full CI #337 (`46244244263`) is running on the pushed code. Local Python 63/63, Android XML 22/22, Python compilation and `git diff --check` pass; this environment lacks Gradle/Android SDK, so #337 is the authoritative Kotlin/Android check. No Release APK was generated; signed v0.1.272 remains the latest published build.

Next: inspect #337 Android results and its refreshed Glass-on screenshot; fix any finding. Continue with Room-backed reversible hide/restore for movie/show titles, explicitly retaining original SAF media and resumepoints, with migration, persistence, stale-scan, tree-isolation, UI accessibility and user-visible tests. Then finish the integrated playback/subtitle/accessibility/privacy/license/size review and publish exactly one signed APK at the end.


## 2026-11-29 — Reversible title hiding and restore (commit 534eedf, CI pending)

Added Room v6 `hidden_media`, storing only `(treeUri, documentId)` for hidden video identities. `MIGRATION_5_6` preserves the prior index. Catalogue load excludes hidden video rows; Manage lists hidden movies/series and restores all documents in a grouped title. Details offers explicit “Hide from brrPlayer” confirmation that explains originals and resume positions remain unchanged. A last-visible-title state directs the user to restore. Hidden IDs are validated against the active tree and video rows, inserted/deleted in bounded 400-ID chunks and transactions, retained through a successful rescan while the video exists, pruned atomically when a file disappears or changes to non-video, and removed on tree switch/forget. `LibrarySession` serializes a hide/restore mutation against scan/load and publishes only after the Room transaction; failures retain the visible cache and surface an app-owned error. No SAF document write/delete/rename/create API was introduced.

Tests added: JVM serialization/failure coverage; Android Room persistence, rescan, restore, mixed video/subtitle rejection, stale prune, tree isolation, forget and v1/v4/v5→v6 migration; UI confirmation, untouched-source explanation, hidden management, restore and all-hidden recovery route. CI schema validation now requires exact v1–v6 export and asserts that v6 adds only the composite-key visibility table. Local verification: Python 64/64, `compileall`, 22 XML resources, workflow YAML, `git diff --check`, and a Python SQLite simulation of the visibility/list/stale-prune SQL all pass. No Gradle or Android SDK is available locally, so Kotlin/KSP/UI/database integration is unverified until the new Actions run. No Release APK; signed v0.1.272 remains unchanged.

Next: push this feature plus its canonical records on `main`; inspect full Android 15 UI/migration tests, Room v6 schema export, optimized launch/screenshot, and offline/privacy/license/size gates. Commit the generated schema snapshot after reviewing the CI artifact. Continue the remaining product and final quality work before one signed APK.


## 2026-11-29 — Keep hidden catalogue grouping off the UI thread (40625a1)

Moved `LocalCatalogue.build` for hidden rows to `Dispatchers.Default`; the view state now stores grouped `LocalTitle` results rather than forcing filename parsing/sorting in the Compose caller. Extended the Room integration journey to hide and restore 1,000 video identities, covering validation, insert/delete batching beyond SQLite's common 999-bind limit and correct visible/hidden results. The incomplete-provider-scan test also verifies hidden rows survive a failed scan. No SAF/source-media or resume-position behavior changes.

Local verification remains Python 64/64, Python compile, 22 main XML files, workflow YAML, SQLite query simulation and `git diff --check`; no local Gradle/Kotlin/SDK. CI #337 Android 15 instrumentation and R8 launch/screenshots passed; I reviewed `catalogue-glass-on.png` and it renders the actual title catalogue (4,522 colors) instead of the old 115-color blank frame. CI #337's verification job is still executing. CI #339 is queued for the Room v6 feature, followed by #340 for this off-main and stress-test follow-up. No Release APK has been generated.

Next: finish #337; inspect #339/#340 compiler, Android UI/migration, generated Room v6, privacy/license and size results; commit the generated schema snapshot after review; repair findings and continue the integrated final review before the single signed APK.


## 2026-11-29 — Cancel obsolete playback-selection jobs (included in this main update; verification pending)

Review of the committed background playback-selection path found that the generation token prevented stale results from replacing current state but left the obsolete coroutine running until its cancellable row loop finished. Tapping another movie or leaving playback could therefore spend unnecessary worker time on a large catalogue. Added a retained `Job`; `playDocument` cancels the previous job before starting the new request, while `closePlayback` invalidates, cancels and clears it. Folder changes already call `closePlayback`, so they share the same cancellation path. The job clears itself only when its own generation is still current, avoiding an old coroutine clearing the newer job reference.

A static source contract now asserts cancellation on both a new request and playback close. This edit has not been rerun locally: the managed executor currently exposes no usable shell, so this entry does not claim the prior 65 Python checks include the new assertions. The Kotlin contract and coroutine behavior await Actions. CI #337 fully passed. CI #340 (`46246469920`) is still running Room v6 Android tests; a fresh full run for this main update is pending. No APK generated; latest signed release stays v0.1.272. Next: push this focused main-only correction with all canonical records, inspect the complete fresh CI and Room v6 schema export, repair any failures, and continue final integrated review before the one requested signed APK. CPH2531 acceptance/performance remain pending real device evidence.


## 2026-11-29 — Synchronize hide-title details test with modal content

CI #340 (`46246469920`, feature head `358c450`) compiled and ran the Android 15 suite: 46/47 passed. The hide-title test opened the movie details sheet and immediately attempted to scroll, but its failure snapshot showed only the modal's “Close sheet” semantics; the content had not yet entered the accessibility tree. Comparable detail tests first wait for their visible title/episode content. Added the same finite wait for `Aurora` before each scroll to the hide action, including the second details opening. This changes only instrumentation timing, not production UI.

Because the Android job failed, the secondary verification job was skipped: Room v6's generated schema, offline/privacy/license, ABI/size checks have not passed for this feature yet. CI #341 (`46248117685`) is running the prior background playback-selection commit, not commit `4ccdea8`'s explicit job cancellation. The correction and this log entry need a new full CI run. No Release APK; v0.1.272 remains latest. Next: push the test wait and current context records on main, inspect all jobs and the exact exported Room v6 schema, fix findings, and continue the integrated app/final-quality work. Do not claim physical-device acceptance/performance.


## 2026-11-29 — Correct hide-title instrumentation navigation

CI #341 (`46248117685`, source `c757a9d`) reproduced the single hide-title failure. Its accessibility snapshot showed the activity remained on Home, with the title card partly overlapped by the collapsed dock. The first correction's `text("Aurora")` could match the underlying Home shelf and did not prove that Details opened. The test now selects Movies and waits for the selected-navigation semantics, taps the visible grid result and waits for the unique `Play video` control in the detail sheet before scrolling to Hide. After canceling the first confirmation, it reuses the still-open sheet for the confirm path, avoiding a click behind the modal. Production UI is unchanged.

Both #340 and #341 ran 46/47 Android tests, with only this test failing. Their dependent verification jobs were skipped, so Room v6 schema, unit/privacy/license/ABI/package-size gates remain unverified. The API-pushed #342 run for playback cancellation was canceled by Actions' main-branch concurrency policy when the newer #343 test-fix request arrived; #343 still uses the insufficient title wait and is queued behind #341. The navigation correction in this update should be the next full run's test source, and includes the cancellation code in its ancestry. No APK. Next: inspect the run covering the corrected flow and cancellation, review/export the exact v6 schema, then continue any failing gates and remaining integrated final review.


## 2026-11-29 — Make generated Room v6 schema reviewable in Actions logs

The Room v6 workflow already exports KSP schemas, validates v1–v6 structure and uploads a ZIP artifact. The review workspace has no usable shell, and the artifact connector exposes a File Service ZIP that cannot be extracted here; the canonical schema therefore cannot responsibly be hand-authored or copied from inaccessible bytes. Added clear `ROOM_SCHEMA_6_JSON_BEGIN/END` delimiters and prints the exact parsed `schemas["6"]` object after every structural assertion passes. This is schema-only build output, not user or media data. Added a static Python assertion to guard the log contract. No Android app behavior, permissions or dependencies changed.

CI #343 completed with the expected hide-title UI-test failure: it matched the Home shelf title and did not reach the details sheet. CI #344 (`46250836504`) is currently testing the corrected Movies-grid path and playback cancellation. This commit's logging/static-guard change needs a follow-up complete run after #344. Room v6 migration/schema, privacy/license/size/ABI and playback cancellation remain unverified until all gates pass. No APK; v0.1.272 remains latest. Next: capture the exact KSP v6 JSON only from a complete passing verifier, check it in and update schema history to v1–v6, then continue remaining release-quality review.

## 2026-12-04 · Keyless series credits
Verified the live TVmaze Reacher IMDb lookup and confirmed the cast and crew response shape. StoreListing now reads legacy cached cast and upgrades by confirmed ID, caches TVmaze credits separately from the initial match, retains Cinemeta names/crew when richer credits are absent, and restricts portraits to the source host. A synthetic Android contract checks actor/character pairing and legacy cache compatibility. Next verify in the integrated Android run.

## 2026-12-04 · Phone catalogue and one-step setup
Cinema now uses an artwork-led pager on a charcoal canvas, a source-backed navigation dock, recent Search and local genre browsing, and a customizable profile entry. The keyboard hides the dock and results retain scroll clearance. A fresh folder grant automatically starts the scan after cache restoration. Home can rescan using pull-to-refresh and retains its last index if a scan fails. Detail sections now include season selection, trailers, local Related titles, structured credits, About and read-only local track facts. MediaExtractor coverage depends on the platform parser and provider data controls descriptive coverage. Synthetic Android tests cover catalogue navigation, credit identity and old cached metadata. Next: compile and verify the integrated playback/UI candidate.

## 2026-12-04 · Compact playback and session rotation
Player uses a narrow timeline and separately bounded transport controls, with audio, captions, speed, fit and episode actions in More. The production Activity handles orientation/size changes so the same Media3 instance, video view and current tracks remain attached as the phone turns. Playback follows the system rotation setting and provides a manual Rotate action. Library selection is saved during playback. The release workflow now accurately identifies keyless enrichment. Next: compile, exercise the Android UI and verify the signed artifact. Physical Reno10 rotation and frame pacing remain unverified.

### Player regression test alignment
Updated the existing synthetic playback overlay test to reach adjacent episodes, speed and fullscreen through the new More menu. It still checks video-surface accessibility and auto-hide suspension. Next run Android instrumentation.

### Compile corrections and rotation fixture
The local compile surfaced incorrect assumptions about the series-name property and the indexed subtitle MIME property. Use the parsed series property and the sidecar resolver's computed MIME type. Track facts now cache successful reads against a validated file revision and distinguish forced/SDH flags from subtitle languages. Restore artwork fallback on image errors and show Continue Watching progress. The Android fixture exercises active playback through a landscape and portrait change. Superseded run 47266990875 was stopped before installation tests after the source errors were identified. All 71 Python checks pass. Next compile the revised head and complete signing and artifact verification.

## 2026-12-04 · Signed redesign release v0.1.392
- Candidate: cda3ab09407548568c61ecf9ef23175c71518bdf. CI 47267589024 was successful from Android 15 instrumentation through verification, signing and publication.
- 54 Android 15 tests, 86 JVM tests and 71 Python checks passed. The synthetic rotated local video continued to advance after a landscape change and return. Release-like R8 first-run launch and Room v1–v6, native ABI/16 KiB alignment, license and manifest gates passed.
- Downloaded and verified brrPlayer-release-392.apk. Package com.mangoloads.player, versionCode 392, ARM64, 20,976,452 bytes. SHA-256 58002923001519f6250c27362523b25076188e910b31276c24528fbacac17291. The same permanent V3 signing certificate was confirmed on both downloaded v390 and v392 APKs.
- Live TVmaze returned keyless, confirmed Reacher credits. The first three person headshots returned valid JPEG content types. The Android test validates person-to-character pairing with owned fixtures.
- Reviewed baseline and candidate emulator screenshots for Home, Search and the player. Physical Reno10 frame timing, keyboard appearance and v390 → v392 install over existing user data remain pending. The emulator reached the first-run picker entry and synthetic session tests verify automatic scan after grant. No real user media was used.

## 2026-12-04 · Glass, credits, Browse and playback polish
The rendered dock collapses to Home and Search at the screen edges from either the catalogue or details, retaining the existing scroll connection and reverse expansion. Its resting selection uses the recorded dock/page as a raised lens with vertical highlights. Detail Back and More now sample the page. The hero art transitions through a masked blur and a neutral finish. Ported the Backdrop 2.0.2 centered-coordinate shader update after its binary failed AAR metadata requirements on SDK 37.0. Preserve bounded, half-resolution capture, reduced-motion behavior and non-Glass fallbacks.

Browse retains each genre filter. A single film title/year is used for a single genre cover, with typographic tiles filling gaps. Playback prefers a tagged English track and keeps manual overrides and normal fallback. Confirmed films now receive optional licensed Commons portraits keyed by Wikidata person IDs, with attribution and cached compatible fallback. Live lookups returned photo records for Bugonia and Aashiqui 2. Test additions cover a real scroll gesture, duplicate cover selection and the player's English preference. Verify the integrated signed candidate and record device-specific gaps.

### Android renderer correction
CI 47293585268 exposed a RenderThread stack overflow when the newly glass-backed detail toolbar sampled the root layer that included itself. The list is now the captured detail sibling, and the toolbar and dock sample that layer from outside it. Also moved the Browse scroll observer above the pull-to-refresh container with thresholds suited to shorter shelves, and placed the two edge action labels on the accessible button nodes. Verify the revised run through installation tests and signing.

### Compact-screen gesture fixture
The second run completed the series detail test without a rendering crash. Its separate Home gesture fixture started at y=548 on a 320×640 viewport, inside the floating dock, and therefore did not scroll. Use a real touch from 75% to 25% of the usable screen height so both ends stay in the catalogue. Run the signed gates again on this correction.

### Signed v0.1.395
CI 47298559579 passed 54 Android tests, including a real drag into the edge dock and reverse gesture, the movie and series detail routes, and English audio preference. The source passed 87 JVM and 71 Python checks. Native packaging, Room v1–v6, privacy checks, optimized startup and signing/publication passed. Downloaded APK is 20,992,836 bytes (SHA-256 2f3cbb491a1a0f100d28893c6dd64257972163be87c58a0446729608af3afbe4), com.mangoloads.player arm64-v8a. Version 395 retains the permanent certificate verified on v392. Live lead-cast thumbnails for Bugonia and Aashiqui 2 returned valid JPEGs. Reviewed the 320×640 emulator screenshots. Reno10 visual finish and frame pacing await physical measurements.

## 2026-12-04 · Clear liquid chrome
Replacing the vendored optical renderer with pinned Backdrop 2.0.2 required compile SDK 37.2. Android 15 remains the test target, and the supported install floor is unchanged. The catalogue, dock, player, menu and sheet material share the upstream renderer with a clearer center and stronger optical edge. Keep the controls distinct to brrPlayer, with spring press, dock lift/settle, and reduce-motion support. The player aligns a bounded PixelCopy frame to the actual video surface, including portrait letterboxing, and holds it between interaction-triggered refreshes. Inset search/season controls use the same rim treatment inside the captured list. Added synthetic evidence of the real optical engine and click behavior with effects on/off. Verify Kotlin, Android and signing gates.

### Release and menu readability
Run 47309991901 passed 55 Android 15 tests including the new optical fixture, 87 JVM tests, 71 source checks and all signing gates. Downloaded v0.1.396 from 2d3c383 and verified permanent certificate continuity and 16 KiB alignment. APK SHA-256 5c03d3bc6860dbb2b6ff66910f467ce32b71cb7754a37697b077ceef97cbfb59, 21,042,084 bytes. The emulator capture showed unrelated transport text shining under the clear playback menu. Hide center transport controls and timeline while that menu is open and restore them on dismissal. Updated Android coverage. Verify and publish the corrected candidate.

### Signed v0.1.397
Published from 56441afe951f1bbc6c79b4e6d202d83e37974b45, workflow 47348701081. Passed 55 Android 15 instrumentation tests, 87 JVM tests, 71 source checks, optimized startup, Room schema, packaging, manifest and signing gates. Inspected the optical fixture and playback menu captures. The menu remains legible while the center transport and timeline are hidden. Downloaded and verified the ARM64 APK, versionCode 397 and minimum SDK 29. The certificate matches v0.1.395. Size 21,042,084 bytes. SHA-256 8f26331f4d3847fac9c6f74c09dc6ff22a7b1f204dd1a93b7321505a4e5da77c. Physical Reno10 optical appearance and frame pacing remain pending.

## 2026-12-07 — Correct resume action in Home-to-search UI journey

Android workflow 47679238187 passed optimized native/APK preparation, Room v1–v6, offline dependency policy and JVM gates, then ran 60/61 Android 15 tests. The previous retained-scroll header failure and new inline More → Subtitles → Back journey passed. The sole failure reached Amélie details; the synthetic item had a seeded `PlaybackResumePoint`, so the UI correctly exposed “Resume” while the test expected “Play.” Changed the test to activate Resume and added a Python contract tying it to the fixture. No production behavior changed. Updated the issue record, work handoff and current project status. Local Python checks passed 77/77; Gradle Android-test compilation and JVM task completed successfully in 20 seconds; `git diff --check` is clean. Test correction is `db3245c` on main. Next push and run the complete signed workflow. v0.1.409 remains latest; handset playback, appearance and frame pacing remain unverified.

## 2026-12-07 — Improve inline subtitle-menu contrast

After signing v0.1.421, the integrated test screenshot exposed low contrast in the nested player Subtitles route: its title and track labels inherited black `LocalContentColor` from the custom player container. The surrounding Glass menu items were white, which hid the fact that inline `PlayerTrackSelectionSheet` had no content-color provider. Set inline picker content to `PlayerPalette.textPrimary`, preserve the existing standalone ModalBottomSheet color behavior, and add a source regression. Python 77/77 and Gradle Android-test compilation/JVM pass locally; an incorrect import was corrected after the first compile failed. CI 47752871626 then published v0.1.423, passed 61/61 Android 15 tests and all release gates, and screenshot review confirmed readable production inline labels.

## 2026-12-07 — Verify offline playback and signed-release upgrade

v0.1.423's local playback and update evidence was weaker than requested: synthetic playback used a local `content://` source but stayed online, while the R8 launch test installed only the `.benchmark` package. The signed APK is arm64-v8a only, but the integration emulator is x86_64, so Room migrations and the R8 smoke did not test an actual package upgrade. Added airplane-mode enable/assert/restore around the existing synthetic H.264 playback test. Added a prepublication ARM64 Android 15 job that downloads the actual latest public signed APK, checks clean first-run folder selection, installs the current signed artifact using `adb install -r`, then checks higher version code and successful launch; publication now depends on this job. This does not seed a SAF tree grant or populated library in the baseline install. Added static contract coverage and H-086. Python 79/79, Gradle Android-test compilation/JVM, `bash -n`, and diff hygiene pass locally. Runtime airplane-mode playback, ARM64 emulator boot and signed upgrade are pending CI. Next commit/push on main and run the full signed workflow; do not infer any Reno10 behavior.

### Isolate offline playback from the long Android UI suite

CI 47755661168 and 47756953898 both passed native/release preparation and ran the new airplane-mode local playback test successfully. Each then lost its Android 15 x86_64 emulator while running `PreviewUiAndroidTest.rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails`, after 37 of 61 tests. ADB reported the emulator offline; no application exception, crash or OOM was captured, while QEMU repeatedly logged invalid SwiftShader color-buffer diagnostics. The repetition suggests emulator instability, but does not establish that airplane mode caused the loss or prove its root cause.

Moved offline playback into `OfflinePlaybackAndroidTest`, excluded that class from the longer instrumentation suite, and added a dedicated fresh Android 15 x86_64 job that runs only the local synthetic H.264 test. The regular test device now stays online throughout Glass and library journeys; release signing waits for both instrumentation jobs. The signed prior-release update remains a separate ARM64 job that runs after signing and gates publication. Local `:app:compileDebugAndroidTestKotlin :app:testDebugUnitTest` succeeds, all 79 Python contracts pass, and workflow YAML and shell syntax checks pass. Commit `897ea78` is pushed on main; the isolation edit has not yet run in CI. GitHub's Actions page is signed out, the CLI has no usable Actions session, and the available GitHub connector lacks workflow dispatch, so CI has not started. The next action is user-controlled browser sign-in, then manually dispatch the signed workflow and monitor both emulator jobs through publication. No credentials were entered or requested in chat. v0.1.423 remains the latest signed release; physical Reno10 behavior is unverified.
## 2026-12-07 — Glass, credit recovery and detail sheets

Started the approved visual refinement plan. The center playback control now uses a soft white source-backed tint to make its live-video glass read more clearly. Cast portrait tiles reserve a stable 148 dp height and explicitly reveal initials when image loading fails. Cast & Crew and full subtitle track lists now open in a rounded, draggable Material sheet with player-appropriate content colors and attribution actions. Film portrait lookup only marks its cache complete when a portrait URL exists; series and film gaps are throttled to one refresh per ten minutes so sparse provider results can recover without hammering providers. Local `:app:compileDebugKotlin :app:testDebugUnitTest` passes. Poster-to-hero and Play-to-video transitions, portrait fixtures, emulator screenshot review and the signed workflow remain pending.
## 2026-12-07 — Make the continuation handoff survive fresh workspaces

The next agent reported that `/workspace/Player` and two `/workspace/shared` handoff files were missing. Verified that this task had a newly allocated workspace with no checkout or handoff, then restored `Batmancpu/Player` from GitHub `main` at `2482a6f`. Added `docs/CONTINUATION_HANDOFF.md` as the tracked, durable status and restart guide, including what is implemented, pending work, verification limits, workflow constraints, and exact clone/resume commands. This corrects the handoff source so a fresh workspace can recover from the public repository without ephemeral shared files. Documentation only; no app code, tests, or APK changed. Verified `git diff --check`, committed as `f613312`, and pushed to `main`; the remote ref matches. Next implementation agent must re-read the binding repository context and verify remote `main` before editing.
## 2026-12-07 — Record unavailable Cloud environment in GitHub handoff

A subsequent task could not access its selected Cloud environment after startup and could not reach its configured proxy. Verified through GitHub’s repository API that the repo and `docs/CONTINUATION_HANDOFF.md` remain available from the default branch. Added the environment failure, GitHub-only recovery path and explicit shell limitation to the tracked handoff; updated the project records as required. This keeps project progress in GitHub without relying on workflow artifacts, `/workspace/shared`, or a particular executor. No application behavior or APK changed. Next: when an agent has a functioning checkout/shell, verify remote main and continue the documented remaining tasks.
## 2026-12-07 — Make GitHub the only durable continuation source

The user clarified that project progress must be available directly from GitHub and reconfirmed `Batmancpu/Player`. Verified public repository visibility and `main` default branch via GitHub API. Updated the tracked continuation handoff to tell agents to use GitHub for repository access and safe file edits without requiring Cloud workspace, workflow artifacts or `/workspace/shared`; build, signing and physical device checks remain explicitly unverified when their required tooling is unavailable. No application code changed.

## 2026-12-07 — Give the center control stronger live glass

The center Play/Pause/Replay control now uses a stronger blur and lens in its existing scissored region, plus a slightly brighter fill. Other regions retain their current settings. The renderer still uses one decoded texture and the same number of samples. The user's blur and lens values still control the effect. All 79 Python checks and diff hygiene passed. Android visual and Reno10 verification are pending. Baseline Android CI was dispatched with publication disabled as run 47775609968.

## 2026-12-07 — Diagnose baseline Android CI failures

Run 47775609968 passed native preparation and the JVM and release candidate job. The isolated offline test rendered a frame before its immediate isPlaying assertion failed. The amended test waits for actual media position advancement. The integration emulator went offline after 37 of 61 tests. Signing and publication were disabled for this baseline. Run Android instrumentation again to verify both gates.

Local Gradle 9.6.0 with JDK 21 passed app Kotlin compilation, Android test Kotlin compilation and JVM unit tests for the glass and offline assertion changes. Python contracts passed 79/79 and git diff hygiene passed. Native FFmpeg setup was excluded from this local check. Android runtime, visuals and Reno10 remain unverified.

## 2026-12-07 — Open person details from Cast & Crew

Cast tiles and list rows open a nested person view in the existing draggable sheet. It displays the credit's full name and role, existing portrait or initials, and provider or photo attribution. Cast and person lists retain independent scroll positions. The rail uses equal heights that grow with font scale. No external filmography is inferred. Android interaction and visuals remain unverified.

App Kotlin, Android test Kotlin and JVM unit tests passed locally, along with 79 Python checks and git diff hygiene. Runtime verification follows in Android CI.

## 2026-12-07 — Retry missing TVmaze credits when opening a series

The title detail visit now uses the existing TVmaze enrichment path for confirmed series IDs, including its retry interval and check that the cached match did not change during the request. This gives a cached series another chance to recover after a provider failure without a rescan. A malformed cached row is ignored. Python checks pass 79/79 and diff hygiene passes. Provider and Android runtime verification are pending.

App and Android test Kotlin compilation and JVM tests passed locally.

## 2026-12-07 — Carry the local preview into the player

Play, Resume and the title preview hand the existing local frame to the player. It fades on the first frame or after a two second timeout and is skipped with Reduce Motion. Startup uses the existing engine and local playback selection. Hide and Forget confirmations now use the same draggable surface as the cast panel. Local app and Android test Kotlin compilation, JVM tests and 79 Python checks passed. Android visuals and device checks remain pending. The earlier CI run 47777785693 passed Android integration and isolated offline playback on commit 9a36d10.

## 2026-12-07 — Share catalogue artwork bounds with the title hero

Compose shares artwork bounds between the tapped Home feature or shelf, Movies, Shows, Search, Recently Searched, Related or Files source and the title hero. Related navigation remembers its source and Files preserves saved route state. Search results remain available during Back. Reduced motion switches immediately. App and Android test Kotlin compilation, JVM tests and 79 Python checks passed. Visual verification is pending.

## 2026-12-07 — Preserve verified credits during portrait recovery

Concurrent requests for the same provider, title and IMDb match share one in-flight attempt. Empty and temporary failures retain the cache and use the existing ten minute cooldown. Responses cannot overwrite a rematched title. Coverage is tracked per provider person ID and role, including explicit no-photo records. A partial refresh keeps previously verified data. TVmaze records use the person's photo, and the credited character remains the role. Public TVmaze data confirmed Alan Ritchson as Jack Reacher and supplied an HTTPS portrait on its approved host. App and Android test Kotlin compilation, JVM tests, 79 Python checks and diff hygiene passed. The new Android tests for duplicate names, character images and partial responses await emulator execution.

## 2026-12-07 — Recover correctly attributed Wikimedia thumbnails

Confirmed Blade Runner IMDb tt0083658 against Wikidata Q184843. The director claim resolved to Ridley Scott and Commons returned a CC BY 4.0 portrait with a valid attribution page. Commons currently serves the 250 by 286 JPEG from thumb.wikimedia.org. The old upload-host restriction discarded it. Accept either exact Wikimedia thumbnail host over HTTPS and strip referral parameters. Direct JPEG download and local compilation, JVM, Python and diff checks passed. App rendering remains to be checked on Android.

## 2026-12-07 — Use one surface for confirmation and startup panels

Appearance save, rename, remove and import confirmation, slow playback startup and playback access errors now use a scrollable bottom sheet. The startup sheet waits briefly so a quick Play action goes directly to the player. Existing Android document pickers and preset names are preserved. Local app and Android test Kotlin compilation, JVM tests, all 79 Python checks and diff hygiene passed. Runtime and appearance verification remain pending.

## 2026-12-07 — Isolate Android integration test groups on fresh emulators

CI 429 passed native, JVM, schema, unsigned APK and offline playback checks. The Android 15 integration emulator went offline during the accented-title search test after 39 passing cases. Run the Android runner's three shards on independent devices and retain all three as signing prerequisites. Run optimized APK checks once on shard 0. Include the shard index in artifact names. All 79 Python checks and diff hygiene passed. No package was signed or published by run 47792140647.

## 2026-12-07 — Repair the signed upgrade environment

CI 430 passed 63/63 Android integration tests across three fresh emulator shards, isolated offline H.264 playback, the optimized launch and package checks, and permanent signing. The upgrade stopped during SDK setup because the action passed the literal name platform-tools, to sdkmanager. Use separate SDK arguments and the x86_64 Android 15 Google APIs image on the hosted x86_64 runner. Require ARM64 translation support, then verify Android selected arm64-v8a after both the clean install of the public APK and the in-place signed update. Clear the old UI hierarchy before each launch check. This tests the actual ARM64 release artifacts with translation and does not substitute for a physical ARM64 phone. Python 79/79, shell syntax and diff checks passed. Upgrade and publication remain pending.

## 2026-12-07 — Keep the system launcher from covering the upgrade smoke test

CI 431 passed all three integration shards, the offline playback test, package checks and permanent signing. The Android 15 emulator advertised x86_64 and arm64-v8a and installed the actual v0.1.423 APK with ARM64 selected. Its activity was resumed, but the Google launcher ANR held focus. The upgrade smoke test now stops only the emulator launcher before explicitly starting MainActivity and still requires a fresh folder-selection screen after each install. The step has a seven minute timeout. All 79 Python tests, shell syntax and git diff hygiene passed. The update and publication remain pending.

## 2026-12-07 — Publish and verify brrPlayer v0.1.432

CI [432](https://github.com/Batmancpu/Player/actions/runs/47797952212) published [v0.1.432](https://github.com/Batmancpu/Player/releases/tag/v0.1.432) from `18b43d3`. All 63 integration tests passed across three shards after the retry of a disconnected emulator. Isolated offline H.264 playback, JVM, Room, optimized launch, package checks and permanent signing passed. The Android 15 x86_64 emulator used ARM64 translation and selected `arm64-v8a` for both real signed APKs. It clean-installed v0.1.423, installed v0.1.432 over it and opened the folder chooser on both versions. The public download was verified as `com.mangoloads.player`, versionCode 432, ARM64 only. APK SHA-256 `af6be3944b3e65e72313453edcd0b9ba633d496331d7bf3787400cb8738efa5e`. The permanent signing certificate SHA-256 is `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.

Physical Reno10 CPH2531 install, optics, frame pacing, codecs, thermal and battery checks remain pending. Static screenshots covered representative routes and controls. A full accessibility and motion sweep, recordings at a measured refresh rate, and a spatial Play/Resume expansion remain open.

## 2026-12-07 — Batch 1: two-axis dock input and finger-linked surface light

- **Baseline:** `main` at `169bee46e8e4eaffbfbc9ae3203a2626c47f8efd`, clean at start. `vendor/nextlib` initialized at pinned SHA `539411ccb4740251252a2cc8896c6579d0c43c3d`. Source review confirmed the upper selection backdrop already draws page + exported lower-dock glass + dock rim + tab row, but the row drag recognizer was horizontal-only and there was no pointer-positioned soft surface light. Four original source videos became available and were inspected directly; the Apple 13:39 reference and historical brrPlayer 9181608851565208147 remain unavailable.
- **Changes:** `GlassPillMotion` tracks a bounded, resisted vertical offset and contact point; the selected lens applies vertical deformation and springs back. The row recognizer observes X/Y while navigation selection still depends on X. A separate radial white haze is drawn below crisp tab glyphs and fades/resets on release/cancel; Reduce Motion skips added displacement/light. Added an Android pointer/screenshot regression for hold, vertical pull, release and selected semantics. Main-push CI was enabled; Release signing/publication remains manual-dispatch only. Added direct video observations and G28 in the acceptance checklist.
- **Verification:** `python -m unittest discover -s scripts -q` — 79 passed; `python -m py_compile scripts/*.py` and `git diff --check` passed. No local Gradle/SDK/emulator/handset exists. CI run 433 (`47865542780`) completed green: verification and isolated offline playback passed, and Android 15 instrumentation passed 26 + 22 + 16 = 64/64 cases across shards 0/1/2. The new G27 pointer/screenshot test passed in shard 2. Attempt 1 shard 1 lost its emulator after 12 of 22 tests; rerunning only that shard succeeded. CI screenshots were downloaded, but their sparse local artwork is not a fair artwork-matched visual comparison. No device/frame-time outcome.
- Four recordings have been directly inspected. Timestamp notes and G28 are in `docs/ui-fidelity/UI_REFERENCE_OBSERVATIONS_2026-12-07.md`; the other two originals remain unavailable.
- **Follow-up found by source review:** A canceled Compose pointer coroutine could skip the normal cleanup tail. Added a `finally` path to end contact illumination and release a still-held pill; expanded the synthetic test to send `ACTION_CANCEL`, verify the Home destination remains committed, and compare return pixels. This follow-up is committed in `531627fd222da5b6971194046fb9205923ebec4d`; the initial API blob upload was truncated, and CI 47871142545 caught four static-source contract failures. Correct complete file blobs are being restored before another full run.
- **Next exact action:** Restore all eleven exact local files to GitHub using correctly joined base64 blocks, fast-forward from commit `531627fd222da5b6971194046fb9205923ebec4d`, and inspect the complete CI run. Fix any source/test regression before comparing optics/scroll behavior and continuing Batch 1.


## 2026-12-07 — G18: enable the existing progressive top-edge treatment by default

- **Reference:** Apple `ScreenRecording_12-07-2026 12-36-09_1.mp4`, 00:00–00:03.25; the application content moves beneath a fixed, readable top header with a progressive content-reactive darkening/softening. Exclude the iPad window interface.
- **Source finding:** `CinemaScrollEdge.kt` already samples the page backdrop with a masked blur falloff and system status glyphs drawn above it. `Cinema.kt` gates it on `PlayerAppearance.progressiveBlur`; `PlayerAppearance` and decoding of older appearance documents both defaulted false. This made the reference layer absent for fresh installs and legacy documents without the setting.
- **Change:** Default `progressiveBlur` to true in `PlayerAppearance` and the legacy missing-key fallback. Explicit saved false remains a user opt-out. `CinemaMetadataAndroidTest.appearancePresetAcceptsOnlyTypedDisplayFields` asserts the default, legacy migration behavior and explicit opt-out. Checklist G18 now records the default and the still-pending visual/profile verification.
- **Local verification:** `python -m unittest discover -s scripts -q` — 79 passed; `python -m py_compile scripts/*.py` and `git diff --check` passed. Android CI 436 (`47875930901`) completed successfully: source/JVM, offline playback, all three Android 15 shards, optimized R8 launch, Room v1–v6 schemas, ABI/16 KiB, native license/privacy and screenshot collection passed. Push-only CI skipped signing/publication. Reno10 P95/P99 and an artwork-matched scroll capture are not measured and remain pending.
- **Base:** `c19c3283b75282550cba3f34014883340fd816ce`, whose CI run 435 (`47872052893`) passed source/JVM checks, offline playback, all three Android 15 shards, Room schemas, optimized R8 launch, ABI/16 KiB, native license/privacy and screenshot jobs. This is a push-only CI result; signing/publication were skipped.
- **Next:** Inspect the CI 436 top-edge capture and compare G18/G20 falloff against the available Apple clip; the default/migration source and Android assertions passed CI. Continue remaining Batch 1 items and device performance checks.


## 2026-12-07 — G08: move dock tint with the optical selection preview

- **Reference:** Apple `ScreenRecording_12-07-2026 12-26-03_1.mov`, 00:02.00–00:03.50 and 00:08.50–00:11.50. Direct evidence shows the cyan visual tint travels through the lens, partial glyphs/labels turn cyan, and the previous Home glyph becomes neutral while Home remains the committed destination. A resting Home sample is approximately RGB (51, 187, 247) in the extracted reference frame.
- **Source finding:** `ExpandedTabs` already computed tab coverage from the moving lens center and exposed it through `LocalTabPillCoverage`, but the production `PlayerGlassDock` icons and labels ignored it. They therefore held the committed accent color while the lens crossed another tab. Default appearance accent was red, unlike the reference cyan.
- **Change:** Use the existing continuous coverage to blend foreground icon and label tint between neutral and the active glass accent. Add cyan `#33BBF7` as the new-install/missing-key default while preserving existing explicit accent choices. Added a synthetic drag screenshot test asserting that Home loses tint, Movies gains it, and Home semantics remain selected during the preview.
- **Local verification:** `python -m unittest discover -s scripts -q` — 79 passed; `python -m py_compile scripts/*.py` and `git diff --check` passed with the G08 source follow-up in the same working tree. No local Gradle/SDK/emulator or Reno10; Android CI is required. Android CI 437 (`47879232696`, attempt 2) passed all gates: 65 Android 15 integration tests across 26 + 23 + 16 cases, source/JVM, isolated offline playback, R8 optimized launch, Room v1–v6, ABI/16 KiB, native privacy/license and screenshots. Shard 1 lost its emulator in attempt 1 and passed when rerun alone. The G08 drag assertion ran and passed; inspected `dock-transient-selection-tint.png` shows Movies tinted under the lens and Home neutral, with Home semantics still committed. ARM64 development APK run 25 (`47879233058`) succeeded. Push-only signing/publication were skipped. Exact spatial partial-glyph feathering, artwork-matched optical comparison and Reno10 profiling remain pending.
- **Next:** Compare the synthetic tint frame with the Apple movement sequence and improve spatial partial-glyph coverage if needed. Continue G01–G28, including the Search material morph, and profile on Reno10 before acceptance.
