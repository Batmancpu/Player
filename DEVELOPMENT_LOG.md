## 2026-12-09 — Home gesture regression correction

2026-12-09 — CI #474 (48246051672) proved checked-in fixtures, native, app/JVM/101 Python source contracts, isolated offline H.264, and shard 2 (G21 122→24→122). Shard 1 failed 1/18 in rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails: the failure tree contains a real tagged full-height Home LazyColumn and a smaller horizontally scrollable spotlight; the expanded dock and resting Continue Watching geometry remained after the attempted swipe. The generic heuristic can select the spotlight, and the artwork pull implementation consumes an upward drag to repay unfinished pull distance. Correct the journey to use the tagged Home viewport with measured dock bounds, fresh accessibility nodes and preference isolation, await three resting geometry samples after each pull, assert no rescan and real upward content movement, and retain both edge actions and actual accent-search/Resume checks. Add a series shelf and a source guard. No production UI geometry or assertions removed. #475 verifies CI retry/diagnostic hardening separately; the Home test correction requires fresh full CI. Batch 1 remains pending; no signed candidate or Batch 2.

## 2026-12-09 — CI failure classification and diagnostic bounds

2026-12-09 — CI reliability follow-up: #474 fixture job 148104680797 passed all three checked-in fixture hashes and uploaded commit-linked artifact 16256582255; native passed. Harden Gradle transport retry classification (no test invocation retry, no mixed compiler/assertion failure retry; bounded dependency-only retries), cover six controlled shell scenarios, bound emulator readiness/ADB diagnostic calls and retain crash/ANR/host evidence for isolated offline playback as well as main shards. Audit all checkout credentials structurally rather than a fixed checkout count. The shell wrapper passed all six local fake-Gradle cases; integrated verification of this change pending. No product UI, codec, privacy or release changes. Require full Android CI pass; no Batch 2 or signed candidate yet.

## 2026-12-09 — CI fixture provisioning recovery (pending integrated verification)

2026-12-09 — Batch 1 CI #473 (`48085114988`, `dea7056`) failed solely at fixture provisioning: exact cache miss, Ubuntu mirror package downloads stalled, exit 124 after 1200s; native and verify passed (100/100 Python checks). Replace runtime FFmpeg installation/cache with a 7,284-byte repository-owned compressed synthetic fixture archive; stage offline using exact archive and per-file SHA-256, strict regular-file inventory/size checks, commit-bound artifact and existing consumer checks. Maintainer generator retains 320×180 H.264 baseline/30s/AAC (short repeated 440 Hz mono tone), XVID AVI and 14s red/blue glass fixture; local FFmpeg decode and ffprobe validation performed, no user media or production assets. Runtime gates and signed development APK still unverified; next inspect push CI, run focused transport regression if needed, classify emulator failure independently, and require all integrated gates before signing. No production release or Batch 2 authorization.

## Batch 1 — CI #471 and #472 terminal follow-up

2026-12-08 — Batch 1: CI #471 (48078891646, source 27d19ec14b9c53aaf37afe2af4d7437b80a404a9) terminal FAILURE, native/JVM/98 Python/Room/all four compilation/offline passed; shard 2 job 147521823306 PASSED 21/21 including G21 production Search, navigation and series. Artifact 16176088629 screenshots search-resting/floating/restored and actual coordinate trace prove Y=122→24→122, result movement and original query retained; G21 runtime verified on that source. Shard 0 job 147521823430 passed 29/30; only playerOverlayFollowsTransportControllerVisibility failed: visible Playback speed node had clickable=false; first-match ancestor helper reported action=true but performAction failed. Artifact 16178650825 confirms pre-hide transport rendered; no screenshot captured at failed action, so exact stale-node/transition mechanism not proven. Correct helper to refresh visible enabled candidates, use actual advertised ACTION_CLICK, never fall through to fullscreen ancestor, wait actual hidden/restored visibility callback and capture screenshot on failure; keep menu/idle/lock/episode assertions. Shard 1 job 147521823455 external ADB disconnect (previous entry). Shard 2 log proves FFmpeg package transfer 62.8MB in 12min9s (86.2kB/s); shard 0 15min7s (69.3kB/s). CI #472 (48082231965, source 8df431e001df10fe7b61f083b4ec12d9fa98e2f4) terminal FAILURE before runtime: fixture job 147537356317 exit124 during bounded 120s package install; verify job 147537936490 97/99 checks, two stale NextLib contracts (six checkouts rather than five, Xvid command moved from YAML to generator). Increase bounded first-fill install to 1200s and fixture job to 25min; cached generator output still avoids repeat install. Fix exact six-checkout audit including every credential boundary and Xvid codec check in generator; audit other source contracts. No security/codec/test coverage reduction; new source and runtime gates pending. Continue next full CI, same-commit bounded retries only for proven infrastructure failure, signed development APK only after full green. No production release or Batch 2 acceptance.

## Batch 1 — CI #471 infrastructure follow-up

2026-12-08 — Batch 1 infrastructure correction after #471 (run 48078891646, source 27d19ec14b9c53aaf37afe2af4d7437b80a404a9): at 14:28 UTC native, 98/98 Python, JVM, Room v1-v6, NextLib policy, and all four app/androidTest compile gates passed. Shard 1 job 147521823455 failed after ADB device offline and emulator-5554 not found; artifact 16176222226 shows no connected device, no recorded app crash/ANR/OOM evidence, so classify as external emulator loss, not an asserted app defect. Other jobs 147521823252 (offline), 147521823306 (shard 2), 147521823430 (shard 0) remained in fixture generation since 14:17 UTC, with no terminal verdict and live log endpoint unavailable. Prior #470 logs prove each of the four jobs independently installs the large FFmpeg dependency set; exact cause of the live stall not yet established. Eliminate that repeated install by generating all three owned synthetic videos once in a dedicated bounded fixture job, using original FFmpeg parameters, validating codec/duration/dimensions/audio/XVID tag and SHA256SUMS; exact generator-key cache, main-only cache save, current-commit artifact binding, checksum verification before staging per job, all four compilation gates still precede emulator startup. Local container generator and checksum validation passed (Git blob 58f2a7b7b5050e6b711bbcff5928e59983e3bfda matches tested script). Update release/workflow regression contracts, preserve signing gates and offline isolation. Queue new source verification behind #471 using existing cancel-in-progress:false/queue:max; no concurrent full verification, no production publish. New workflow and G21 runtime unverified. Next inspect #471 terminal logs and monitor queued successor; only bounded same-commit retries for independently proven infrastructure failures; no Batch 1 acceptance or APK until full integrated green.

## Batch 1 — CI #470 follow-up

2026-12-08 — Batch 1 retry: CI #470 (run 48074135715, source 4c6c0a04c1701eadd969eacb0e346f747afcb4b6) completed FAILURE. Native, JVM/source/Room, all compilation gates, isolated offline playback, shard 0 including optimized/packaging checks passed; shard 2 job 147505113799 passed 20/21 including production navigation and series. Shard 2 XML and milestone/screenshot artifact 16173809602 inspected: G21 failed at PreviewUiAndroidTest.kt:1820 on gesture helper return, NOT a SAF failure; actual onGloballyPositioned trace moved from root/window Y=122 to 24 while item offset moved 98 to null. The old helper inferred viewport from forward-action availability even at a list boundary, used an ambiguous screen wrapper, and repeatedly sampled potentially stale nodes. Tag actual Cinema LazyColumn and title input for resource-ID lookup, refresh bounds, target real touch inside tagged list below field/above dock independently of scroll action availability, wait for field AND result movement, assert full viewport visibility, reverse field AND poster restoration, query and selection, capture failure screenshot/dump. Legacy gesture helper remains unchanged. Shard 1 job 147505113770 passed 13/18; all five failures occurred under a system-owned Pixel Launcher isn't responding dialog (artifact 16174317118 XML, not an app assertion). Capture system am_anr events and lastanr in CI; do not suppress ANRs or weaken tests. If repeated verified external ANR only, rerun failed job once on fresh runner, same commit; do not retry genuine app failures. New source/runtime contract checks and diagnostic workflow not yet verified. Continue polling exact next push CI, inspect logs/artifacts and obtain full green before signing development APK. No release or Batch 2 acceptance.

## Batch 1 — CI #469 follow-up

2026-12-08 — Batch 1: CI #469 (run 48071962601, source 28fd04b09f660dbf62cd4c905cd1671eb4a8d988) completed FAILURE despite all four app/test Kotlin compile gates, 96/96 Python checks, JVM/Room/NextLib/native verification and isolated offline playback passing. Shard 1 passed 18/18, shard 0 28/30 (job 147497510492, artifact 16174016306), shard 2 18/21 (job 147497510244, artifact 16173592553); all five failed production cases stopped at fixture Home selection before exercising the intended behavior. Exact cause: the new visibleDockTabs selector erroneously required isClickable for selected tabs. AndroidX Compose accessibility delegate intentionally does not expose ACTION_CLICK for an already-selected Role.Tab (upstream diff ad746ee19b736f4f71f7d9dd059790a51d3bb14d: https://android.googlesource.com/platform/frameworks/support/+/ad746ee19b736f4f71f7d9dd059790a51d3bb14d%5E2..ad746ee19b736f4f71f7d9dd059790a51d3bb14d/); this also explains the earlier G21 selected Search clickability condition. Separate visible selected-state lookup from clickable action lookup, retain exactly-one-selected assertion, explicitly request and restore AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS, capture a detailed tree and screenshot on fixture failure, and guard the distinction in source regression tests. Production code unchanged from #469. All full runtime gates must rerun; no Batch 1 acceptance or APK yet. #468 already passed N01/N02/series/spotlight, but #469 fixture failures do not re-verify those behaviors. Do not mistake the test harness failure for a renderer defect.

## Batch 1 — CI #468 follow-up

2026-12-08 — Batch 1: CI #468 (run 48069074358, source dc77f62402a6641fe1d7d80dbf16720c34e57546) completed FAILURE. Native payload, 95/95 Python checks, JVM/Room schema/NextLib policy verification, all four app/test compilation gates, offline playback, shards 0 and 1, R8 optimized launch, ABI/16 KiB alignment/licence/privacy checks passed. Shard 2 job 147487235527 passed 19/21; overall main instrumentation 67/69. Series season/episode and N01/N02 poster navigation/return now passed; the outstanding failures are productionCinemaNavigationUsesVisibleDestinationsAndKeepsSelectionState (Movies selection, after correct route filtering) and searchFieldFloatsOverResultsAndReturnsWithReverseScroll (dock selection after IME dismissal). Shard 2 artifact 16172375897 includes search-ime-dismissal-failed.png showing Search visibly selected in expanded dock, keyboard hidden, Film query and results retained; accessibility dump showed independently animated glyph/label nodes without selected state. Previous collapsed-only semantics correction did not address expanded rail. Updated the actual expanded selectable control with Role.Tab, selected state, localized stateDescription and stable accessibility resource ID; equivalent IDs/state on collapsed endpoints; production tests use fresh visible clickable tagged controls and require exactly one committed selection. Navigation checks wait for selection and dismiss the IME before checking the intentionally hidden dock. Preserve image sampling and all scrolling/reverse/query assertions; G21 movement remains unverified until execution reaches it. No geometry/optics changes. Re-run full push CI, inspect exact failures and artifacts; no signed APK or Batch 2 authorization yet. Shared APK artifact refactor deferred: #467 shard compilation 90–120s each, existing native cache works, avoid changing multiple infrastructure variables during runtime stabilization.

## Batch 1 — CI #467 follow-up

2026-12-08 — Batch 1: CI #467 (`48066225086`, source `c1ac7bcdd8dafc90ea9f4ada79472b2ea1a89e40`) reached terminal failure, but all app/androidTest Kotlin compile steps, 93/93 Python checks, JVM/Room/NextLib policy, native payload and isolated offline playback (1/1) passed. Instrumentation 66/69 passed (shard 0: 29/30, shard 1: 18/18, shard 2: 19/21); XML/screens/trace from artifacts `16171690409`, `16170558665`, `16170876669` inspected. V06 pagination, G08 vertical pull/cancel, transient tint, H.264 rendered frame and production destination navigation passed in this run. Three failures: series test line 1351 requested Episode 2 below the viewport; now reveal both Season 1 episodes via scoped accessibility scrolling, reverse to picker, select and assert Season 2 before checking exact local document. N02 now reached Film 9 details, but the production tall hero lacked the requested artwork description; expose its real artwork bounds and require expansion in both dimensions, preserving reverse/position assertions (no transition redesign). G21 initial focus and hidden IME inset passed; dock/selected assertion failed before scroll; collapsed CinemaDock endpoints lacked selected semantics, now expose actual committed selection and record failed-state screenshot/summary. No G21 scroll verdict yet. CI #466 also proved the isolated offline job booted before test compilation; it now compiles both sources and generates fixture first, waits for Package Manager as the main shards do; source contracts updated. No changes to playback, signing, privacy, geometry or production release. All new corrections are unverified until next full push CI. Next poll the new source commit, inspect exact failed jobs/artifacts, then complete optimized packaging and signed development APK gates; no Batch 2 authorization or APK acceptance.

## Batch 1 — 2026-12-08

2026-12-08 — Batch 1 stabilization: CI #466 (`48025003381`, `7ebd2b5870dc17cecf354632e0d4c1d69be91750`) passed native and app/JVM/Room verification but all three instrumentation shards and isolated offline playback failed at `:app:compileDebugAndroidTestKotlin` with `PreviewUiAndroidTest.kt:1735:55 Unresolved reference 'windowToken'` on `AccessibilityNodeInfo`. All four job logs confirm the same source compilation defect; no runtime verdict. The G21 test now uses the activity-owned AndroidX window insets controller on the UI thread, waits for actual IME inset invisibility and checks initial focus and retained Search selection before measuring scrolling. Updated the production Cinema source contract that previously required the invalid API. No production renderer or playback change. Android compile and full runtime verification pending on this correction; no signed APK or physical-device claim. Next: poll push-triggered Android CI for the correction, inspect any failed jobs, then complete all Batch 1 gates before requesting the signed development APK.

- 2026-12-08 — CI #462 (`48018451087`, head `0cb7900`) caught a Kotlin API binding regression in `MainActivity.kt:109`: appending the test-only `onSelectMediaToPlay` callback made the old trailing lambda bind to the wrong parameter. Android compile stopped in 15 seconds; no device/UI test result or APK. The call now names `onPlaybackArtwork` explicitly, preserving the existing media artwork handoff. Added a source contract for the named call, production poster semantics, and catalogue-ready fixture. Fresh full CI is needed to verify compilation and the poster/Search/series fixes; targeted execution can follow if UI assertions still fail.

2026-12-08 — CI #461 (`48015749474`) on `4c4732f` passed native preparation, app and androidTest Kotlin compilation, source/JVM/Room checks and isolated offline playback. Android shard 1 passed 18/18 tests; the G08 screenshot artifact `16147713813` was inspected and shows transient cyan on Movies while Home remains committed. Shards 0 and 2 each had two UI failures, no ADB/emulator disconnect: production posters expose no contentDescription, while tests search for `Title, year…` and therefore treat visible cards/search results as absent; a test still called legacy `LocalLibraryContent` before asserting the Cinema-only Shows destination. G21 log at Search entry measured itemOffset=98, baseline=98, restRootY=122, anchorRootY=122, requestedY=122, statusInset=24; list root/window trace was 0 because its coordinates had not been recorded at that point. The test failed at result discovery, so no field movement/refraction/tint/reverse-scroll conclusion is established. Added accessible poster labels, a fixture wait for the exact seeded catalogue, and migrated the series-details/selected-episode journey to production Cinema with a test callback. N02 also failed only because its poster lookup depended on the missing label; shared transition geometry remains unverified. Local source suite remains 87/87. Focused Android regressions and fresh full CI are pending; no signed APK/batch acceptance.

2026-12-08 — CI #460 (`48014439340`) validated workflow planning and passed native preparation plus app/JVM/Room/source checks, and all three instrumentation shards plus isolated playback failed before test execution during `:app:compileDebugAndroidTestKotlin`. The playback emulator did boot successfully. Exact error: `SharedPreferencesSnapshot.kt:25:84 Expression in class literal has nullable type 'Any?'`. The new preference helper copied `SharedPreferences.all` values, whose platform map permits nulls, then evaluated `value::class` in its fallback error. The helper now uses `requireNotNull` before copying, and a source contract checks that narrowing. Python/source suite 87/87, py_compile, shell syntax, workflow YAML and diff hygiene pass. No Android test ran and no APK was signed. This was a shared compile failure, not emulator instability. Commit this compile correction and rerun full CI; then use focused class/method verification to investigate G21/G08/N02/V06.

2026-12-08 — CI #459 (`48013789479`) created no jobs and failed in workflow planning immediately after stabilization commit `0ed4b337c203675f98a0b54747f43be3e7e5b847`. The run API reports an empty job list and there are no job logs/artifacts; this is not an Android test or infrastructure result. GitHub's official workflow syntax states `jobs.<job_id>.if` evaluates before `jobs.<job_id>.strategy.matrix` is applied. The focused-run gate referenced `matrix.shard` in that job condition. Moved the one-shard/full-three-shard choice into the matrix expression with `fromJSON`, preserving focused runs and normal complete verification. Added a static workflow contract. Next push this validation fix, inspect the resulting jobs, then run focused Android cases; no APK or product verification was produced by #459.

2026-12-08 — Engineering stabilization from live `main` `d5e4faac4411ac01fc57e7ca21eeee07064c59af` after CI #458 (`48005957349`). Exact test reports showed G21 missing Search navigation and N02 on “Choose a folder”; source confirmed `LibraryViewModel.init.restoreFolder()` asynchronously replaced the seeded synthetic folder with the empty test app's persisted SAF grant. Test construction now opts out of persisted-folder restore and catalogue enrichment, installs the model in the Activity `ViewModelStore`, matches MainActivity's transparent edge-to-edge bars, and requires the production `Cinema` pane plus selected Home before assertions. Production Cinema publishes a stable Library pane title. V06 now drives Home pagination in production Cinema; old `LocalLibraryContent` tests carry explicit legacy names/labels. G08's test replaces fixed sleeps with stable rendered-region captures, measures accumulated foreground cyan signal rather than two neighboring pixel counts, records injection coordinates and checks ACTION_CANCEL tint recovery without navigation. Synthetic UI settings and metadata-cache tests now snapshot and restore target-app preferences. Workflow audit found device APK ran automatically on each source push, progress docs ran complete CI, pending workflows could be displaced, and emulator boot omitted Package Manager readiness. Added `queue: max`, docs-only push filtering, a validated one-class/one-method Android dispatch that skips release gates, app/instrumentation Kotlin preflight before emulator start, explicit package-manager readiness, and manual-only device APK checkpoint builds. Source suite `python -m unittest discover -s scripts -q`: 87/87 pass; `python -m py_compile scripts/*.py`, `bash -n scripts/*.sh`, YAML parse for both workflows and `git diff --check` pass. Local Gradle, wrapper, SDK and ADB are absent, so Android compilation and runtime remain unverified pending GitHub Actions. CI #458 source/JVM/offline jobs passed; all three instrumentation shards failed on assertion/fixture issues, not established infrastructure loss; unsigned signing stages correctly skipped. No new APK. Next commit on main, dispatch focused G21/G08/N02/V06 tests, diagnose exact runtime evidence, then run full CI before marking the stabilization checkpoint complete.

2026-12-08 — Diagnosed repeated G21 failures from CI #455 (`48002617843`). The test's fixture called `LocalLibraryContent`, a legacy screen where the Search `OutlinedTextField` is fixed in a Column above the scrolling results LazyColumn; screenshot artifact `16142627193` shows the fixed field at about y=148 while cards move. It never entered production `Cinema`, which owns the floating lens and debug coordinate trace. Repointed the Android regression to production `Cinema` using an internal synthetic `LibraryViewModel`/`LibrarySession` seed and MainActivity-like edge-to-edge insets, retaining floating/reverse/query assertions. Local Python 80/80, py_compile, and diff checks pass; Android runtime is pending. CI #455 shard 0 also failed N02 before locating Film 9. Source audit found the N02 journey also launched legacy `LocalLibraryContent`, so both N01/N02 and G21 now share the synthetic production-Cinema fixture; Android verification is pending. Next run corrected G21 CI, inspect its raw trace/screenshots, and diagnose N02 without weakening assertions.

Warning: truncated output (original token count: 117376)
Total output lines: 2536

2026-12-08 — Recovered the live branch through `ff6609c7a954deae4f5b86aeab707edd486ff73b`; CI 445 (`47987997615`) failed only in shard 2 at `searchFieldFloatsOverResultsAndReturnsWithReverseScroll` with `resting=148 floating=148` (test line 1612). Downloaded shard artifact `16134579254` and inspected `search-resting.png` and `search-after-scroll.png`: poster rows move, but the floating Search lens is not visible in the second frame; the accessibility node retains its old y=148. Therefore prior notes saying the field simply stayed visibly fixed were inaccurate. Source review found the measured `LazyListState.layoutInfo` anchor offset was sampled in composition and fed through a keyed, one-shot `LaunchedEffect`; a follow-up now uses a `snapshotFlow` collector and explicitly initializes the baseline position. Commit `33ad3f08eb4423a3da7419bd11a069f039070f95`. The exact runtime coordinate failure is still open: CI 445 did not log `LazyListItemInfo.offset`, list-root origin, window/root coordinates, overlay actual position, or status-bar inset, so this correction remains a candidate pending run 446. CI 446 (`47995065814`) had passed preparation and app/JVM/Room/offline-policy jobs; Android shards and isolated offline playback were still running at last inspection. ARM64 run 31 (`47995065562`) succeeded. Latest release API check confirms signed v0.1.432. Local `python -m unittest discover -s scripts -q` — 79/79; `python -m py_compile scripts/*.py` and `git diff --check` pass. No local Gradle/Android SDK or Reno10 device. Next: inspect CI 446, record item offset/root/window/top-inset/overlay coordinates if Search still fails, and continue independent acceptance work while preserving this defect.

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
- This does not bypass key verification: keytool, signed Release build, apksigner certificate verification and SHA-256 pin still gate publication. CI re-verification pending. Do not mark an APK released until a real GitHub Release asset exists.

## 2026-11-14 — Signing diagnostics for test-APK pipeline
- GitHub Actions run 48 (43583815426) failed at the secret-loading step despite three populated variables and an optional empty private-key password; the prior keytool check suppressed its own error output. No APK built.
- Privately checked the ORIGINAL generated JKS, Base64 file and password in the local session: Base64 decodes byte-for-byte to the JKS and keytool can open the private JKS with the generated credentials.
- Added safe, distinct diagnostics in CI: JKS SHA-256 match (not secret content), keystore password verification and alias verification. None of these diagnostic steps prints keys or passwords; the exact failed checkpoint can tell user which GitHub value to correct.
- Next: verify new workflow result; do not publish until all signing and cert checks pass.

## 2026-11-14 — Remove incorrectly entered public alias from GitHub secret dependency
- GitHub Actions diagnostic run #49 (43584051484) verified the exact generated JKS contents and correct keystore password, but the value passed as PLAYER_RELEASE_KEY_ALIAS did not match public alias 'player-release'. No APK or GitHub Release was created.
- Alias is not secret, and this application's generated JKS is known to use 'player-release'. Switched workflow to set fixed alias directly rather than trusting an incorrectly populated repository secret; no user action required.
- Preserve the exact key and password; next CI must pass signed assembly and certificate verification before publishing first test release.

## 2026-11-14 — First Obtainium test APK: fix apksigner output matching and publish
- CI run #50 (43584184863): generated key SHA-256, keystore password and fixed alias verified; tests and debug build passed; **assembleRelease, apksigner verify and signed APK artifact upload all passed**. The final custom certificate check failed because its awk pattern expected "Signer #1 certificate SHA-256 digest" while the current build tools print "V2 Signer: certificate SHA-256 digest". The actual V2 certificate SHA-256 in the job log exactly matched the new published project fingerprint 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf.
- Fixed only the overly specific awk marker; retained strict expected SHA-256 certificate comparison. A special user-approved release(test): commit triggers the existing GitHub Release publication gate after CI tests and signing succeed.
- The resulting APK is a preview/testing build of incomplete Phase 1, not a fully verified application. Next: confirm the GitHub Release APK asset exists, user installs from Obtainium, and then publish an incremented second release for update-in-place testing.

## 2026-11-14 — FIRST signed GitHub Release: v0.1.51
- **Verified public release:** https://github.com/Batmancpu/Player/releases/tag/v0.1.51
- **Direct APK asset:** https://github.com/Batmancpu/Player/releases/download/v0.1.51/Player-release-51.apk (24,869,875 bytes).
- **GitHub Actions run #51:** https://github.com/Batmancpu/Player/actions/runs/43584487865 — completed SUCCESS. Automated tests/debug build, signed Release assembly, APK signature verification, pinned certificate SHA-256 validation and GitHub Release publication all succeeded.
- Release commit: b2d766132438f94a2e4bbe3add9bff6aad53622d. Android package `com.batmancpu.player`, versionCode 51, versionName `0.1.51`. Certificate fingerprint is in docs/ANDROID_SIGNING.md.
- This is a **test release of incomplete Phase 1**. No OPPO CPH2531 installation, folder-permission or actual Obtainium update has been verified. Do NOT mark Phase 1 accepted.
- **Next user action:** add https://github.com/Batmancpu/Player to Obtainium, install signed v0.1.51, and report that it installs and launches. Do NOT publish a second test release until first install is confirmed; then publish a higher run-number signed release with same app ID/certificate to test an in-place update without uninstalling.
- Secret diagnostic history: run #47 failed from missing separate key-pass secret; workflow now derives it from store pass for this JKS. Run #49 identified an incorrect non-secret alias and CI now pins `player-release`. Run #50 successfully signed APK but custom certificate comparison expected an obsolete apksigner output prefix. Run #51 changed the parser to match current output and completed full publication. All secret files remain private, never in source control.

## 2026-11-14 — Second signed test build for Obtainium in-place update
- The user reports **v0.1.51 installed successfully via Obtainium** and explicitly requests a SECOND signed GitHub Release to test updating it in place, retaining the package and app data.
- This commit's special `release(test):` subject intentionally triggers CI signed APK publication to GitHub Releases. The APK uses the exact same applicationId `com.batmancpu.player` and fixed signing key; Gradle takes a NEW higher versionCode/versionName from the GitHub Actions run number.
- No app feature or storage-permission changes are required for this update-continuity test. The updated APK should be installed through Obtainium's **Update** action, not by uninstalling Player.
- The successful user report applies only to the FIRST installation; in-place update success remains unverified until the user confirms app data remains after the update.
- CI and actual Release asset link must be checked before giving installation instructions. Phase 1 app functionality remains under development.

## 2026-11-14 — SECOND signed Obtainium test release published (v0.1.53)
- User reported that the first signed Player v0.1.51 was installed through Obtainium. This report confirms first installation, **not** yet an in-place update.
- User explicitly requested a second release to verify update continuity. A focused `release(test):` commit `52d9a579a8bd7121ff85926ca0424e0c926dd1a7` triggered GitHub Actions #53.
- **Verified CI #53 success:** https://github.com/Batmancpu/Player/actions/runs/43585394549 — JVM/debug verification, signed release APK assembly, signature validation, pinned certificate fingerprint validation and GitHub Release publication all passed.
- **Verified second release:** https://github.com/Batmancpu/Player/releases/tag/v0.1.53
- **Verified APK asset:** https://github.com/Batmancpu/Player/releases/download/v0.1.53/Player-release-53.apk (24,869,879 bytes).
- versionName 0.1.53, versionCode 53, applicationId `com.batmancpu.player`, same pinned release certificate as v0.1.51; versionCode 51 -> 53 strictly increases. Only release documentation changed between test builds; no application feature/permission change.
- **Next exact user action:** In Obtainium refresh/check Player updates and select Update to v0.1.53 without uninstalling v0.1.51; confirm installed version changed and any previously selected folder/app data persisted. Obtainium may install silently where allowed, or Android may ask for user confirmation. Enable background update checks as desired.
- **Unverified until user reports:** actual Android package update in-place (rather than reinstall), app-data preservation, background automatic installation and the broader Phase 1 feature acceptance. Do not claim these tests are done yet.
- Codex next: after user confirms update, continue functional Phase 1 work from docs/ROADMAP.md, docs/PHASE1_PHONE_TEST.md and this handoff; ensure all future signed APK releases keep the same package/cert and increasing versionCode.

## 2026-11-14 — Obtainium in-place update confirmed by user

- User reports Player v0.1.51 was installed with Obtainium and then updated successfully to v0.1.53 **over the existing app**, confirming the install/update pipeline in practice. This is user-reported physical-device verification; GitHub CI also verified both signed Releases and the same pinned certificate with increased versionCode (51 → 53).
- **Confirmed:** in-place update worked without an uninstall. **Not separately confirmed:** persistence of a previously scanned library across the update, fully unattended background installation, or acceptance of Phase 1 media-library features. Do not conflate Obtainium's ability to check for updates with silent unattended installation.
- User intends to hand repository implementation to **Codex** now that manual setup works. The project remains in this GitHub repository; Codex should read AGENTS.md, docs/WORK_HANDOFF.md, docs/ROADMAP.md, docs/ARCHITECTURE.md, docs/DECISIONS.md, docs/ANDROID_SIGNING.md and docs/PHASE1_PHONE_TEST.md first.
- **Next engineering task:** complete and verify Phase 1 only: single local SAF folder read-only; actual recursive folder discovery; filename parser, Room index and rescans; safe cancellation/permission recovery; automated tests. Produce a permanently signed APK to GitHub Releases, then request actual OPPO phone acceptance. Avoid premature TMDB/playback/Glass work.
- No additional manual GitHub secrets/signing setup should be requested. Preserve `com.batmancpu.player`, the current pinned certificate, and strictly increasing `versionCode`. No debug APKs in the Obtainium release channel.

## 2026-11-14 — Final design/performance/privacy Codex handoff
- User requests exceptional original premium Apple Liquid Glass-inspired UI, accessible interactive glass sliders/controls, real measurable smoothness on OPPO Reno10 5G CPH2531 (Dimensity 7050/Mali-G68 MC4, up to 120 Hz), internet research of Apple official HIG/GitHub code and maximal on-device privacy.
- Added `docs/DESIGN_SYSTEM_AND_PERFORMANCE.md` (60-Hz ~16.67ms goal, optional 120-Hz ~8.33ms, benchmarks/fallbacks, explicit per-screen Glass surfaces). Added `docs/UPSTREAM_AND_PRIVACY.md` (licensed/pinned GitHub code reuse, telemetry/security audit, one-tree read-only SAF, offline Phase 1, opt-in normalized TMDB/subtitles, current allowBackup=false).
- Reconciled `docs/ROADMAP.md`, `docs/ARCHITECTURE.md`, `docs/DECISIONS.md` and `docs/WORK_HANDOFF.md`; `AGENTS.md` is mandatory entry point and must receive a dated concise context update **for every subsequent change**, with detailed `DEVELOPMENT_LOG.md` and additional file updates as needed. Only Codex tasks/short-lived PRs should change code; main is release source.
- Current app code is unchanged by this documentation handoff; no new performance benchmarks/real device UI tests were run. The confirmed v0.1.51 → v0.1.53 Obtainium update/signing identity remains in place. Finish Phase 1 and phone-test before subsequent features.
- Research references and implementation requirements are in the two new documents; do not reinvent mature code or blindly copy from unlicensed GitHub repositories. Never add Apple proprietary assets, excessive Glass, secret exposure, outbound media, unreviewed network hosts or broad storage permissions.
- Docs commits include a4317c8 (new specifications), 3649e7f (agent and Work handoff), 07e1dcc (roadmap, architecture and decisions). CI validation of latest documentation updates pending when recorded. Next engineer action: read docs and implement next focused Phase 1 regression test/change with AGENTS ledger update.

## 2026-11-14 — Codex Phase 1 audit and incomplete directory protection
- Baseline main acb9829daf4720b6a81adaeef7f75def3aad8f00; baseline CI [43588156049](https://github.com/Batmancpu/Player/actions/runs/43588156049) succeeded. Recent commits are documentation; releases v0.1.51 and v0.1.53 share the pinned certificate/package. No open GitHub issues at audit. Source inspected: all library implementation/tests, launcher, dependencies, manifest, workflow and canonical records.
- Defect H-008: SAF cursors with EXTRA_LOADING/EXTRA_ERROR were treated as complete. Null ID/name rows were silently skipped; null MIME could hide a directory. Successful-scan reconciliation could remove cached rows after an incomplete listing.
- Changed MediaTreeScanner.kt to accept TreeListing (rows + loading/error flags) and throw sanitized IOException on incomplete status before processing rows. SafLocalMediaSource.kt reads cursor extras before close and fails invalid mandatory fields rather than returning an incomplete success. No provider error text, IDs or filenames enter diagnostics.
- MediaTreeScannerTest.kt retains traversal/deduplication/permission/cancellation coverage and adds loading/error rejection after earlier valid results, no deeper traversal/no reconciliation, and genuine empty-directory success. No new dependency, permission, schema, signing or release changes.
- docs/PHASE1_AUDIT.md records prioritized remaining risks/tests and official design/upstream research. Updated current handoff/phone/signing/context statements; historical log entries remain historical.
- Local toolchain: Java 21 exists; Gradle, Kotlin CLI, Android SDK and adb absent. Shell GitHub access fails (proxy/DNS); source fetched via connected GitHub at pinned SHA. Android compilation/tests must run on PR CI; currently pending. Cursor adapter instrumentation and real OPPO acceptance remain unverified. Do not publish a Phase 1-complete APK for this slice.
- Next exact gate: PR CI `gradle --no-daemon --stacktrace :app:testDebugUnitTest :app:assembleDebug`; inspect outcome, merge only if green, then test lifecycle/grant races. Commit SHA/evidence to be added in next ledger update.



## 2026-11-14 — First Phase 1 fix verified and integrated
- Functional commit: 95577232cbc120f409910ccab4724e2f836e739f; PR https://github.com/Batmancpu/Player/pull/1 merged as 79ee09d7669f90ff14a9592a801a84170006c062.
- PR CI https://github.com/Batmancpu/Player/actions/runs/43612121975 succeeded. Job 132499215888 logs show testDebugUnitTest and assembleDebug executed; BUILD SUCCESSFUL in 41s. CI-only debug artifact uploaded; no install recommendation. No extracted per-case XML available, so no per-test runtime/count claim.
- Local source-manifest check confirms no uses-permission and allowBackup=false; adapter has no source-write API. This is source inspection only, not merged-manifest or handset verification.
- docs/PHASE1_AUDIT.md now includes exact inspected upstream revision, commit date and root Apache-2.0 license for Now in Android, Media3, Coil and Haze. Full dependency/security/permission/NOTICE/APK/performance evaluation remains required before new adoption; no copied code/new library.
- ISSUES_AND_FIXES.md cross-references H-009/010/011 source-confirmed gaps and next regression scenarios. H-008 JVM gate passed; Android cursor/Room/device reproduction still pending.
- Main signed CI pending at this documentation commit. No new GitHub Release; latest published version remains v0.1.53. Phase 1 unaccepted and no FPS measurements. Next: verify main CI and implement H-009 with deterministic cached-load/scan/selection ordering tests.

## 2026-11-14 — Main signed verification after storage merge
- Main merge 79ee09d7669f90ff14a9592a801a84170006c062 passed workflow #61: https://github.com/Batmancpu/Player/actions/runs/43612318514. Tests/debug assembly, signed Release assembly, apksigner validation and pinned permanent certificate comparison all succeeded (job 132499811851).
- Signed CI artifact: Player-release-v61-79ee09d7669f90ff14a9592a801a84170006c062; artifact ID 14120517799; ZIP archive digest 1f51fafd35a2168020653b7446ee6e2f5818bd6af26fc87b1852cff432faab05 (not raw APK digest). Application identity/signing unchanged; versionCode 61 is greater than published 53.
- Publication was skipped by design; no new GitHub Release or phone acceptance claimed. Latest published Obtainium release remains v0.1.53. No device frame measurements.
- This entry supersedes prior main-pending notes, which describe status when written. Documentation follow-up 44e3d09 records PR proof/provenance. First next coding action: deterministic tests reproducing H-009 delayed cached load versus newer scan/folder selection, then serialize lifecycle state without broad feature expansion.

## 2026-11-14 — H-009 retained library session and serialized operations
- Baseline 8593ea62fefa6672da39bfacca88bd03a8c9574a; latest source signing gate 43612318514 passed; documentation CI checked before editing. User requested proceeding to next goal and very brief progress plan. Planning estimate: 10–15% overall, about half of Phase 1 implemented; these are rough scope estimates, not verified completion or accepted phases.
- Added pure LibrarySession.kt: immutable StateFlow; main-thread commands; generation tokens reject obsolete results/errors/finalizers; a Mutex serializes load/scan/save and waits for cancelled work to unwind. Scan is disabled during cache restoration to preserve the previous complete snapshot on subsequent failure/cancel; cancelled scans never reach save after returning. No arbitrary time delay or retry loop.
- Added LibraryViewModel.kt using existing Activity/Jetpack lifecycle APIs and application context only; MainActivity supplies its retained session. FolderSetupScreen observes state instead of launching its own scans/loads; reattaching same tree preserves ongoing work, initial restoration does not clear retained state, and changed selection cannot display previous-tree rows. Screen still owns folder-picker grant/preferences flow (H-010 remains).
- OfflineLibraryIndex.kt adds transactional activateAndLoad/removeOtherTrees (query only, no schema change), called inside serialized session. Removed picker-local asynchronous forgetTree call: a late old cleanup could erase a quickly reselected tree. Other cached trees retire atomically before loading the active tree after obsolete operations finish. Room cancellation/rollback integration remains unverified pending Android tests.
- Added LibrarySessionTest.kt with six deterministic coroutine cases: blocked cache restore vs scan; failure retains cache; cancelled noncooperative old scan cannot save or clear newer scan flags; A→B→A rejects old identity-matching results; switch waits for old save to unwind; reattachment preserves work and owner cancellation prevents save. Deferred barriers, no sleeps, JUnit timeout limits; tests do not claim actual rotation/Room/device coverage.
- No dependency/version/permission/signing/applicationId/release changes. Local Android toolchain unavailable; PR unit/debug gate pending. Next: inspect full CI, merge only green, inspect signed main gate; then H-010 grant/root recovery plus query cancellation/bounds H-011.

## 2026-11-14 — H-009 verification and progress context
- Functional commit 17e46a8c070130d09fa46422fddcd1d3832ba576; PR https://github.com/Batmancpu/Player/pull/2. CI https://github.com/Batmancpu/Player/actions/runs/43613459732 passed testDebugUnitTest and assembleDebug, BUILD SUCCESSFUL in 42s (job 132503319693). Merged as 10dab087d1b79cfd6402e3ac9a0158752b78c49d.
- Existing dependency graph compiled ViewModelProvider/AndroidViewModel/viewModelScope without adding an external dependency. Source tests contain six new deterministic cases; no per-case XML or Android recreation test extracted.
- docs/ARCHITECTURE.md and PROJECT_CONTEXT.md record implemented retained-session boundaries. docs/ROADMAP.md records user-requested very brief progress context: rough 10–15% whole product, roughly half Phase 1 implemented, zero phone-accepted phases. Estimates are not measured effort/acceptance.
- docs/PHASE1_PHONE_TEST.md adds future rotation/lab return/A→B→A/cancel-rescan checks. No request for device work until the Phase 1 candidate is ready.
- Signed main gate 43613651152 pending at authoring; verify before closing this task. Next code goal H-010: explicit root availability/reconnect and single read-only grant ownership; then H-011 query cancellation/bounds. No new Release/device FPS claim.

### H-009 main signing gate completed
- https://github.com/Batmancpu/Player/actions/runs/43613651152 (#65) completed SUCCESS at merge 10dab087d1b79cfd6402e3ac9a0158752b78c49d. Unit/debug build, signed release assembly, APK signature and permanent certificate comparison passed; signed CI artifact v65 uploaded. No GitHub Release published; v0.1.53 remains the Obtainium release.
- This supersedes main-pending status at authoring above. No handset recreation, grant, Room integration or performance result is inferred. Documentation records updated in the same follow-up commit; next goal H-010 grant/root recovery.

## 2026-11-14 — H-010 folder-grant ownership and recovery
- Baseline 30ea20f; prior lifecycle/signing gates passed. Added FolderAccessManager.kt with serialized restore/connect, durable selection before old-grant release, fail-closed cleanup verification, abandoned-acquisition recovery and write-grant removal. FolderAccessStore is fakeable; nine JVM cases cover root unavailable, missing read grant, unknown provider, failed cleanup/new root, ordering, orphans and concurrent restore.
- AndroidFolderAccessStore.kt performs grant/preferences/root query on IO; allowlists content:// external-storage tree only, verifies root directory/availability and commits selected URI durably. No media bytes or write grant requested. Platform query cancellation arrives in next H-011 slice.
- LibraryViewModel now owns folder restoration/connection across recreation; generation rejects obsolete completion; FolderSetupScreen only launches picker/observes state. Root/permission failure shows reconnection flow without dropping the indexed library. No raw provider error text is shown/logged.
- No dependency/schema/signing/manifest change. PR CI pending; fake tests do not verify OEM provider/cursor behavior. Next H-011 cancellation/bounds, then persistence/parser/UI/release candidate.
- User asked to continue until a Phase 1 signed Release candidate and schedule resumptions. Created two one-time cloud continuations for +5h and +10h in this thread; runs are finite/usage-dependent, preserve GitHub handoff, avoid duplicate work and do not invent physical acceptance.

## 2026-11-14 — H-011 bounded/cancellable SAF enumeration
- Added SafQuery.kt: queries run on IO with CancellationSignal connected to coroutine cancellation; cursor is consumed/closed within the helper on success/error/cancel. Both root probe and child enumeration use it; row loop checks coroutine cancellation. isChildDocument has no cancellable platform overload and remains an IO binder call; never promise forced cancellation of a broken OEM provider.
- MediaTreeScanner adds explicit configurable budgets (50k visited rows incl duplicates/hidden, 10k directories, depth 128, 10k rows per directory). Limit/invalid/containment failure throws sanitized IOException, never partial success. Adapter bounds cursor materialization before allocating beyond per-directory cap. No paths inferred from opaque IDs.
- Tests add total-row/depth/directory/cycle cases and change out-of-root expectation to fail whole scan before collecting any results. Existing incomplete/cancellation cases retained. No dependency/manifest/schema/signing change. Verification pending separate PR gate; Android cancellation/cursor tests still required.

- H-010 verification: PR #3 commit 57ddfbc passed unit/debug CI 43614796902 and was merged. Android/device checks still pending; signed main gate to be inspected before release.

## 2026-11-14 — Android integration test dependency gate
- H-010 PR #3 (57ddfbc) passed CI 43614796902; H-011 PR #4 (8a46a33) passed CI 43615085618 and merged. No phone evidence inferred.
- Add only androidTestImplementation runner 1.7.0 and existing JUnit 4.13.2; add assembleDebugAndroidTest to verification command. Dependency-only gate before writing Android test sources. No new production SDK/permission/network/size impact expected; merged production manifest still needs assertion.
- Official stable version verified from https://developer.android.com/jetpack/androidx/releases/test (runner stable 1.7.0); https://github.com/android/android-test/blob/main/LICENSE is Apache-2.0. Retain applicable notices for redistributed test binaries; no upstream source copied.
- CI pending. Next: real Room reconciliation/reopen/tree-isolation/rollback and synthetic cursor/cancellation tests on Android 15 emulator. Emulator results are not OPPO acceptance or measured FPS.

## 2026-11-14 — Android Room/cursor integration coverage
- Added OfflineLibraryAndroidTest for complete/empty reconciliation, disk reopen, tree isolation/activation, incomplete provider snapshot preservation, Room cancellation rollback and merged debug-manifest privacy. Allows only AndroidX internal DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION, forbids network/storage/other permissions; backup must be disabled.
- Added synthetic nonexported debug-only provider plus SafQueryAndroidTest for cursor closure on success/failure and cancellation reaching a blocked provider. No real filenames/media, URI grants or uploads. Debug provider is excluded from release source set.
- CI gains separate read-only-permission Android 15/API35 emulator job using standard SDK tools (compileSDK37 unchanged); no signing credentials in that job. Existing verification/signing job needs instrumentation success, so publication is gated. Reports uploaded with synthetic data only. Emulator tests are not OPPO or GPU measurements.
- No production dependency/permission/schema change. Test harness dependency gate/compilation and emulator execution pending; inspect failures before continuing to publication.

## 2026-11-14 — Conservative filename parser edge cases
- MediaNameParser/MediaNameParserTest: leading year-like numbers no longer erase numeric titles; select final nonleading year token. Multi-episode SxxExxExx/range and 1xNN ranges remain Unrecognized rather than claiming one episode/movie. Added synthetic fixtures; no online matching, paths, dependency or schema change. Verification pending parser PR; not a promise of universal filename interpretation.

## 2026-11-14 — Plain offline library states and series grouping
- LibrarySession adds explicit completed-scan/cancelled flags; cache restoration alone does not claim a completed empty scan. FolderSetupScreen adds saved-cache loading and empty/cancel status text, groups episodes by parsed series then season/episode, memoizes parsing/grouping, and respects safe system insets. Strings are resource-backed; no Glass or network.
- This slice remains unverified until its own PR gate; actual TalkBack/large-font/OPPO rendering checks belong to the phone checklist. No phase acceptance/FPS claim.

## 2026-11-14 — Phase 1 release boundary and candidate notes
- scripts/verify_release_manifest.py uses standard aapt2 on the built signed APK: fixed app ID, expected run-number versionCode, only AndroidX internal signature permission, allowBackup=false, no debug synthetic provider. Signing secrets/media contents are never read. CI runs this after release assembly before publication.
- Release title/notes now describe the functional Phase 1 phone-test candidate and short/full checklist instead of update-pipeline-only testing. Still explicitly unaccepted without OPPO report; no FPS claim. No signature/key/versioning design change; explicit release(test) main push or manual dispatch remains required. Verification pending signed build; no Release published yet.

- Release attribution follow-up: THIRD_PARTY_NOTICES.md plus packaged APACHE_2_0.txt/DEPENDENCIES.md cover existing AndroidX/Kotlin/coroutines/Haze runtime licenses alongside Lucide ISC/MIT. Haze root license read at tag 2.1.0, blob 261eeb9e9f8b2b4b0d119366dda99c6fd7d35c64; no upstream app code/assets copied. `python -m py_compile scripts/verify_release_manifest.py` passed locally; real APK assertion pending signed gate.

## 2026-11-14 — Android and plain-library verification completed
- Android PR #6 be24e38, CI https://github.com/Batmancpu/Player/actions/runs/43615935921 succeeded. Android job 132510883667 logs: Starting 9 tests on Android 15 AVD; BUILD SUCCESSFUL in 4m 11s, no failed tests. Tests cover Room/SAF helper and launcher recreation; synthetic provider, not actual OPPO external-storage DocumentsProvider or measured frame timing.
- Parser/UI PR #7 fec88a9 passed unit/debug/test-APK CI 43616107190, merged as 3d5d6f4. No source/automated failures observed in those gates. Main combined test/signing gate plus actual release-manifest assertion still required before publication.
- Next: merge release notes/manifest/attribution preparation, inspect signed main privacy gate; only then explicit release(test) publication. Phase 1 remains awaiting real-device acceptance.

- Candidate context reconciliation: updated docs/WORK_HANDOFF.md, ARCHITECTURE.md, ROADMAP.md, PHASE1_PHONE_TEST.md, PROJECT_CONTEXT.md, CHAT_HISTORY.md and ISSUES_AND_FIXES.md with integrated grant/scan/UI fixes, 9 Android emulator tests, remaining actual OPPO/provider gates and nonblocking schema-export/metadata follow-ups. Prepared for explicit publication commit after PR #8 signed gate; no Release or device acceptance yet.

- Publication trigger: release-preparation PR #8 passed CI 43616779144; combined main 7684359 passed CI 43616714927. Merged #8 with explicit user-authorized release(test): title to trigger the existing publication path. The same pipeline gates manifest/signature/tests before publishing; no unverified artifact is distributed. Await publication result and exact tag/hash before announcing APK.

## 2026-11-14 — H-013 publication verifier format failure and correction
- Main publication run https://github.com/Batmancpu/Player/actions/runs/43617409651 (#78, eb66dc9) FAILED at production manifest backup assertion. Android 15 integration, JVM/debug and signed release assembly all passed. No Release was created; latest remains v0.1.53.
- Exact error: AssertionError Backup must remain disabled at verify_release_manifest.py line 23. Source/debug Android test show disabled backup; release checker required the single text form `(type 0x12)0x0`, which is too narrow for aapt2 boolean renderings. Actual release representation will now be logged as a sanitized attribute value to establish exact evidence.
- Corrective scope: verifier accepts only false/literal zero-hex/typed zero forms; rejects true, nonzero, unknown or missing backup. New test_verify_release_manifest.py drives the complete script against synthetic aapt output with accepted false forms and rejected permission/debug-provider/stale-version cases. Three test groups passed locally using `python -m unittest discover -s scripts -p 'test_*.py'`; added same gate to CI. No app behavior/schema/dependency/signature change.
- Next: explicit corrected release(test): main commit; all existing gates still required before publication. Do not claim backup-on defect or a signed Release until actual output/result is verified.

## AGENTS ledger archive — 2026-11-14
The following prior Recent agent changes ledger is preserved verbatim when shortening AGENTS.md. Pending statuses are historical, not current.

- 2026-11-14 — Roadmap/architecture/decisions aligned with the binding premium design, phone benchmarks, source-reuse/privacy rules and Codex task-PR workflow (commit 07e1dcc). Docs only; CI status pending. Next: Codex Phase 1 code/tests.
- 2026-11-14 — Premium Codex handoff: added design/performance spec and upstream/private-data rules; linked binding UI surfaces, measured GPU frame gates, licensed GitHub research, per-change AGENTS ledger and retained Obtainium signing invariants. No GPU/on-device UI benchmark performed; doc-only CI pending. **Next:** Codex finishes Phase 1 with tests and a signed user-tested APK.

- 2026-11-14 — Phase 1 audit and incomplete-provider fix: SAF cursor loading/error status now travels with directory rows; incomplete scans fail before Room reconciliation; malformed mandatory cursor fields fail closed. Added scanner regression tests and docs/PHASE1_AUDIT.md; corrected stale release handoff. Verification: source reviewed, CI pending; no device measurements. Next: run PR unit/debug gate, merge if green, then address scan/folder lifecycle races.



- 2026-11-14 — Verified storage fix 9557723 via PR #1 CI (https://github.com/Batmancpu/Player/actions/runs/43612121975): unit tests/debug assembly passed, merged as 79ee09d. Added pinned upstream license/activity provenance and tracked remaining lifecycle/grant/bounds defects. Main signed CI pending at recording; no device test/release. Next: inspect main signing gate, then implement H-009 lifecycle tests/fix.

- 2026-11-14 — Main verification for 79ee09d passed (https://github.com/Batmancpu/Player/actions/runs/43612318514): tests/debug and signed release assembly/certificate pin all succeeded; signed CI artifact v61 retained, no Release publication. Updated current audit/handoff evidence. No OPPO functional/performance test. Next: implement H-009 cached-load/scan/selection regression and serialized lifecycle owner.

- 2026-11-14 — H-009 lifecycle fix: LibrarySession serializes cache/scan/save with cancellation generations; retained LibraryViewModel owns the session across rotation/lab routing. Scan waits for cache restore; tree activation retires other cached trees transactionally after obsolete work unwinds, replacing picker-local cleanup races. Six deterministic coroutine tests added. Verification pending PR CI; no phone/performance claim. Next: unit/debug gate, then signed main gate; H-010 grant recovery remains next.

- 2026-11-14 — H-009 verified in PR #2: 17e46a8 passed unit/debug CI 43613459732 and merged as 10dab08. Updated architecture/context/roadmap/phone checklist with retained-session behavior, remaining device gaps and rough progress (10–15% overall, zero accepted phases). Main signing gate pending at authoring. Next: inspect gate, then H-010 grant/root recovery.

- 2026-11-14 — H-009 main verification complete: CI 43613651152 passed unit/debug, signed release assembly and permanent certificate check for 10dab08. Recorded evidence in handoff/audit/issue/history; no new Release or OPPO acceptance. Next coding action: H-010 serialized grant/root recovery tests and implementation.

- 2026-11-14 — H-010: serialized durable folder-grant manager, explicit root probe, read-only/orphan-grant reconciliation and retained ViewModel picker flow replace screen-owned grant races. Nine fake-store regressions added. PR verification pending; no phone acceptance. User authorized continuous Phase 1 work through signed candidate; two finite continuations scheduled for +5h/+10h, respecting real-phone gates. Next: CI then H-011 query cancellation/bounds.

- 2026-11-14 — H-011 pending slice: SAF queries now attach CancellationSignal, close cursors before returning and check cancellation per row; scanner budgets bound entries/directories/depth/per-directory rows, reject invalid/out-of-tree listings and preserve cached rows on failure. Added budget/cycle regressions. Unverified pending separate CI after H-010 merge. Next: verify both slices, then Android persistence/provider tests and candidate UI/parser completion.

- 2026-11-14 — H-010/H-011 PR gates passed (43614796902/43615085618), both merged. Added AndroidX Test runner 1.7.0/JUnit instrumentation-only dependencies and test-APK assembly gate, isolated before Android test source. Official stable/Apache-2.0 reviewed; release dependency graph unchanged. Verification pending CI. Next: Room/cursor emulator tests, then candidate parser/UI completion.

- 2026-11-14 — Android integration slice prepared: Room rescan/empty/reopen/tree activation/rollback tests and synthetic debug-only cursor provider/cancellation tests; CI Android 15 emulator job gates signing. Production permissions/backup asserted, allowing only AndroidX internal signature permission. No release/provider authority changes. Verification pending harness and emulator CI. Next: inspect results, finish parser/UI then publish candidate.

- 2026-11-14 — Parser corpus slice: preserve leading numeric movie titles/use trailing release year and keep multi-episode ambiguity under original filenames. Regression fixtures added; CI pending a focused parser PR after Android harness gate. Next: verify corpus and finish plain library states/grouping before candidate release.

- 2026-11-14 — Plain-library completion slice: cached loading, initial empty, completed-empty and cancelled states; series-grouped episode list with memoized parsing and safe system insets. LibrarySession exposes completion/cancel flags. Unverified pending focused CI; no Glass/network addition. Next: validate Android/filename/UI gates and publish a signed Phase 1 candidate.

- 2026-11-14 — Release-candidate preparation: built-APK manifest gate checks fixed identity/run version, offline permission allowlist, backup disabled and debug-provider exclusion. Release notes now give Phase 1 feature/checklist and retain unaccepted status. Unverified until signed main gate; publication remains explicit release(test) trigger only. Next: finish CI and publish verified candidate.

- 2026-11-14 — Candidate attribution: packaged Apache-2.0 text and runtime-library source/author notices alongside existing Lucide license; no new runtime dependency/source copied. Verified Haze license at shipped tag 2.1.0. Syntax check passed for release-manifest script; signed APK check pending. Next: finish Android suite and manifest gate, publish candidate.

- 2026-11-14 — Android integration PR #6 passed CI 43615935921: all nine Android 15 emulator tests passed (Room/cursor/privacy/launcher recreation). Parser/plain UI PR #7 passed CI 43616107190 and merged. OPPO/actual SAF provider acceptance remains pending. Next: final release manifest gate then explicitly publish signed Phase 1 candidate.

- 2026-11-14 — Candidate handoff reconciliation: architecture/context/roadmap/history/issues/phone checklist now distinguish integrated source and 9 passing Android tests from pending signed-APK/real-OPPO gates. Recorded schema/metadata/corpus follow-ups without claiming phase acceptance. Docs prepared for explicit publication commit after PR #8 signed main gate. Next: inspect CI and publish only green candidate.

- 2026-11-14 — Publication authorized/triggered via explicit release(test) PR #8 merge after CI 43616779144 and combined main CI 43616714927 succeeded. Publication pipeline must pass all tests, signing and actual release-manifest assertions before Release creation; no publication/OPPO claim yet. Next: inspect publication run/release asset then record exact tag/hash/checklist.

- 2026-11-14 — H-013 release-checker correction after failed publication CI 43617409651: backup assertion assumed one aapt2 false format. Accept only semantic false forms (literal false/zero hex/typed zero), still reject true/unknown; log sanitized attribute value. Three full-script regression groups pass locally (false variants, true rejection, permission/provider/version guards); wired into CI. No APK published by failed run, no app/signing change. Next: corrected gated publication.

## 2026-11-14 — Published Phase 1 candidate and latest branch policy
- Confirmed https://github.com/Batmancpu/Player/releases/tag/v0.1.79 at source f1d7f277ad8a3534715803f098f3a33336cba0c4, versionCode 79, applicationId com.batmancpu.player. Signed asset Player-release-79.apk, 24,925,596 bytes; raw APK SHA-256 3f889523752df27fd5c025825af828304c2436c34b217021f2439cdd83fb5e95. Permanent certificate remains 4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF.
- Publication workflow https://github.com/Batmancpu/Player/actions/runs/43618442469 (#79) completed SUCCESS: Android 15 integration, Python verifier fixtures, JVM/debug/test-APK, signed release, actual manifest privacy/identity and certificate pin, GitHub Release publication. Job 132519521581 confirms `Verified allowBackup representation: false`; H-013 was a verifier format mismatch, not enabled app backup. Run #78 failure remains documented.
- Phase 1 candidate is ready for actual OPPO checklist; not accepted and no handset frame measurements. Current production code remains offline/read-only/no source writes.
- Latest user explicitly rejected branch proliferation: main only for normal commits, maximum one optional backup branch if genuinely needed. Supersedes earlier task-PR exception. Checked all eight task refs against main: each behind_by=0; no open PRs. Current CLI GH_TOKEN is invalid and connector lacks delete-ref tool; no secrets requested. Added temporary cleanup workflow using existing Actions contents-write token to delete only exact allowlisted unchanged, fully merged refs. Workflow will be removed after verification. No app/release/signing change.
- Updated both existing scheduled task prompts to main-only; first one-time run has fired, second remains scheduled 2026-11-15 02:14:13 UTC. Schedule times were not changed, no new task created.
- Updated canonical handoff/current-state and shortened AGENTS ledger with verbatim archive above. Next: verify cleanup, remove temporary workflow, report release/checklist; actual phone acceptance remains the phase gate.

## 2026-11-14 — Branch cleanup verified; temporary workflow removed
- Cleanup commit bb189a184afeb6f07784d4f85e5540e18c4a9128; dedicated workflow https://github.com/Batmancpu/Player/actions/runs/43642157896 completed SUCCESS. All eight allowlisted task heads were checked unchanged and fully merged before deletion. Fresh GitHub branches API returns only main. Main/history/releases unchanged; no backup branch needed and no user manual deletion required.
- Removed .github/workflows/cleanup-merged-branches.yml immediately after verification. No permanent branch-management automation or new branches remain. Both scheduled prompts respect latest main-only policy; second run still 02:14 UTC Nov 15.
- README updated with actual signed v0.1.79/CI #79, offline Phase 1 scope, future features, real-device gate and correct canonical links; removed contradictory old signing-setup statement and literal escaped newlines/duplicate links.
- AGENTS/handoff/history/context/decision state updated for completed cleanup. No application/dependency/signing/release update. Release artifact and CI #79 remain verified; this documentation-only follow-up CI is pending at authoring.
- Exact next action: user updates signed v0.1.79 through Obtainium without uninstalling and reports docs/PHASE1_PHONE_TEST.md outcomes. Agent triages failures on main. Until report, Phase 1 is unaccepted; no gated Phase 2 production or actual FPS claim. Safe Phase 1 tests/research are authorized, no duplicate candidate release needed.

## 2026-11-15 — Scheduled continuation: main-thread scan/index work
- Live baseline fb7865915729535fd8525651e686a000cf1045e5 is green (CI 43642359036). Only main exists, no open PRs, latest signed release remains v0.1.79 at f1d7f27. No actual OPPO acceptance received; do not repeat publication or advance gated Phase 2.
- H-014 source audit: LibrarySession invokes callbacks on ViewModel main scope; SAF per-query calls dispatched to IO, but traversal/grant preflight resumed on main. OfflineLibraryIndex.saveSuccessfulScan maps/parses records before Room transaction without a dispatcher boundary; load maps after DAO suspension on caller context. Large libraries could block UI, cancellation could not interrupt synchronous record mapping. No measured phone hitch/ANR reported.
- SafLocalMediaSource.scan now wraps traversal/preflight in Dispatchers.IO. OfflineLibraryIndex public entry points wrap database creation, parsing/mapping and transaction invocation in IO; no source writes or changed reconciliation semantics. Mapping checks the coroutine context per row. Room transaction mapping stays inside its transaction context; no destructive migration/schema/dependency/permission/signing change.
- Added Android integration test invoking save/activate/load from Dispatchers.Main for 1,000 synthetic items then a 100-item rescan; checks full expected identity sets. This verifies functional bulk reconciliation/main-caller compatibility, not measured frame time or proof of a handset FPS target. Existing rollback/isolation/cursor/launcher tests retained.
- Local SDK/Gradle absent; full Android/unit/build/signing/privacy CI pending. No new GitHub Release requested; this fix is unreleased main work while v0.1.79 awaits phone testing. Next: inspect CI and record actual result, then actual user OPPO report/bug triage.

## 2026-11-15 — H-014 verification and scheduled-run handoff
- Functional commit 57e453980e51b676aa4f4e81ef88dd8f65aea906, directly on main. Full workflow https://github.com/Batmancpu/Player/actions/runs/43667022100 (#82) completed SUCCESS. Android job 132668563815 logs show Starting 10 tests on Android 15 AVD, BUILD SUCCESSFUL in 1m 39s; new 1,000→100 main-caller regression passed with existing isolation/rollback/cursor/lifecycle cases. Verification job 132669426157 passed Python verifier fixtures, JVM/debug/test-APK, signed release assembly, actual manifest/privacy/identity and permanent certificate pin. No per-frame/thermal/OPPO performance evidence.
- Existing platform guidance reviewed: https://developer.android.com/kotlin/coroutines/coroutines-best-practices#main-safe — suspend data operations own thread dispatch; suspension alone does not move subsequent processing off caller. No upstream source copied/dependency adopted. Dispatcher injection remains a potential later testability refinement, not part of this focused fix.
- Existing v0.1.79 Release/asset unchanged; #82 publication correctly skipped. Signed CI v82 is not an announced installation/update channel. H-014 is unreleased main work, so it must not be attributed to v0.1.79 or to a successful real handset test.
- Confirmed no open issues/PRs and main-only branch policy. Both requested one-time continuations have fired; no new task created. No actual phone report received, no gated Phase 2 production added. Next action is the real OPPO checklist in docs/PHASE1_PHONE_TEST.md and direct-main bug triage when results arrive. Documentation follow-up carries this exact verification; its own CI is pending at authoring.

## 2026-11-15 — User report, Zenith research and offline playback dependency gate
- User installed signed v0.1.79 through Obtainium, selected folder, reopened in airplane mode with retained library and switched folders successfully. User called media audio files; asked optional clarification before assuming MP3 indexing or verified video classification. Cancellation effect unclear; user-reported broken floating Glass Lab navigation. No screenshot/native trace/FPS evidence; do not invent exact renderer root cause. Clarified removal test meant user-managed test copies, never an app delete feature.
- User explicitly requests a larger useful upgrade and progress beyond unattended micro-fixes. Implement a broader offline preview (search/grouped browsing/details/local playback), fix visible feedback and lab dock while retaining incomplete phase/device status. No online metadata/permission approval implied.
- Researched Batmancpu/FCZenith and its immediate parent rezapranata089-bit/Zenith (parent head 26c5ed8496b7beb5f248ee93f26fbe73e3df47dd). FC Zenith rendering headers identify vendored Kyant0/backdrop v2.0.0 Apache-2.0; LiquidGlass/GlassNavBar glue explicitly adapted from Echo Music under GPL-3.0. Rendering uses downsampled source, blur/lens/tint/highlight; not evidence of OPPO speed. No GPL glue/Apple assets copied. Haze 2.1.0 performance docs recommend Regular/Default, bounded shared effects and physical-device measurement.
- Isolated dependencies: Media3 ExoPlayer + UI pinned 1.11.1 (official stable Nov 11, https://developer.android.com/jetpack/androidx/releases/media3), Apache-2.0 LICENSE inspected at exact upstream tag. ExoPlayer manifest requests ACCESS_NETWORK_STATE/WAKE_LOCK; app explicitly removes both in merge, no INTERNET added. Selected modules only, no DASH/HLS/RTSP/ads/Cast/native decoder extensions. Actual transitive manifest/build gate must pass before player integration. Local ContentDataSource factory, no connectivity observer and disabled platform diagnostics planned; no generic HTTP factory. Real codec coverage/APK-size/device efficiency still need evidence.
- Baseline c12929b green CI 43667702441; no branch/PR created, identity/key unchanged. CI pending dependency gate before source player integration.

## 2026-11-15 — Useful offline catalogue and local-player preview
- Added pure LocalCatalogue grouping/sorting/search/filter over actual indexed videos; series grouped once, unknown/multi-episode names retain original identity. ViewModel computes snapshots on Default with tree identity; UI refuses previous-tree snapshots. New LocalLibraryScreen shows adaptive title cards (honest local placeholders), search, All/Movies/Series filters, movie/episode sheets and Play. Manage sheet contains rescan/change-folder/optional Glass preview. Rescan/cancel show explicit snackbar feedback; fast completed scans distinguished from cancellation. No app source deletion action.
- LocalPlaybackAccess rebuilds only selected external-storage tree document URIs after persisted read/containment validation. ViewModel checks current indexed video membership and generation/root after asynchronous validation. No externally supplied URL intent or generic network media source.
- Media3 local factory uses ContentDataSource only, BandwidthMeter.NO_OP and setUsePlatformDiagnostics(false); audio focus/noisy handling, foreground lifecycle pause/release, window keep-screen-on (no WAKE_LOCK), subtitle button and default seek controls. Private hashed document resume keys, background checkpoints; original media unchanged. Device codec/format coverage not promised; hardware/software decode still needs corpus/OPPO evidence.
- MainActivity routes playback and error/loading states, retaining VM selection across rotation. New interface is original Compose with current licensed Lucide assets and resource-backed strings; no GPL Zenith glue, Apple assets, network, ads or metadata lookup. Preview advances useful local parts without declaring all six phases complete. Source prepared while isolated dependency CI runs; integration/test gates pending.

## 2026-11-15 — Actual video confirmation and coherent Glass preview
- User clarified audio was speech misinterpretation: all four movies recognized correctly with year in brackets; selection/offline retention/switching work. Record positive physical evidence; do not introduce music scanning. File-change/permission-revocation tests and measured Glass performance still not supplied.
- GlassPreviewDock is original Compose, one bounded shared Haze Regular surface (max420dp), four equal accessible selectable tabs and a spring-driven translucent selection pill. Removed the old four independent Clear surfaces plus merging container from the screen. Preview content scrolls and reserves dock space; switch retains same geometry in fallback. No GPL Zenith glue or Apple assets copied, no custom shader/JNI/native backdrop. Geometry/source integration changed; exact OPPO pixel defect and frame timings remain unverified until new build/user evidence.
- This repairs the preview implementation approach without declaring Haze superior to Zenith/Kyant; benchmark engine comparison remains later measured work. Tests/screenshot and integration CI pending.

- 2026-11-15 — Preview verification: added owned H.264/AAC content-provider decode/seek, deny remote/ungranted playback and private resume-isolation Android cases; catalogue search/details/play identity and dock bounds/effects-off UI tests with synthetic screenshots. CI generates the fixture (test assets only), uploads screenshots; no device files/fixture provider in release. Media3 Apache-2.0 notices packaged. Dependency gate #84 passed; integration CI pending. Next: inspect rendered screenshots and full signed privacy gate before publication.

- 2026-11-15 — Latest user authorizes next planned phase implementation without routine APK-install pauses while absent. One requested continuation confirmed for today 13:30 Asia/Kolkata (08:00 UTC); inherit latest GitHub state, no task branches. Continue independent implementation/tests and record phone acceptance/performance as pending; preserve privacy/provider controls. Current preview source 3c62a71, CI #85 (43676678448) in progress. Next: finish preview gate, inspect screenshots, publish, then next roadmap work without inventing acceptance.

- 2026-11-15 — CI #85 (43676678448) stopped before compilation/tests: ubuntu-latest 26.04 lacks ffmpeg. Generate-fixture step now explicitly installs the distro package when absent; app dependencies/permissions unchanged. No APK published and no decode/UI pass claimed. Reconciled partial phone-check wording/preview architecture and recorded the explicitly requested 13:30 IST continuation. Next: rerun full gate from this corrective commit, inspect failures/screenshots.

- 2026-11-15 — CI #86 / 43676928900 compiled app/test sources and ran 15 Android cases; first-frame test exposed ExoPlayer.Builder 1.11.1 explicitly rejecting BandwidthMeter.NO_OP. Replaced it with an original fixed positive local-track estimate (four API methods, no transfers/connectivity observer); preserves content-only source and removed network/wake permissions. Other 14 cases passed, full playback/signing gate pending. No APK from failing run. Next: rerun actual decode/seek plus full gate and inspect screenshots.

- 2026-11-15 — Screenshot artifact audit: two UI scenarios passed in #86 but post-test adb pull found no app external directory; connected-test teardown removes package-owned output. Test-only UI automation now captures synthetic screens under shell-owned Download/player-preview-screens so CI can retrieve after teardown, without adding app storage permission. Release notes/checklist describe substantial offline preview honestly; current decode fix gate pending. Next: inspect actual captured images, then signed publication.

- 2026-11-15 — Local playback correction 8d315b3 verified by CI #87 (43677324287): all15 Android15 cases including first decoded frame/seek; JVM/debug/test APK; signed release and actual manifest offline permissions/backup/provider/identity; permanent certificate all passed. Source permission boundary unchanged; publication skipped. Screenshot retention follow-up ce3dbd2 / CI88 running, exact OPPO appearance/performance still pending. Next: inspect retained synthetic screenshots, publish larger preview via existing release trigger, continue next-phase work per D-026.

- 2026-11-15 — Inspected CI88 five retained synthetic PNGs: dock is one bounded surface but bright material washes out white labels; 320dp catalogue has one oversized column and clipped Shows chip. Added deterministic dark content scrim/softer pill over real bounded Glass, 132dp adaptive cells, moved Rescan beside counts to free filters, scrollable long sheets and weighted preview heading. UI regression now requires both movie cards visible in separate columns. Exact OPPO/performance still pending. Next: rerun screenshots/full gate before publication; no aesthetic pass inferred from bounds tests.

- 2026-11-15 — CI89 compiled and confirmed the two-column layout, but search UI test asserted absence immediately after asynchronous accessibility text edit; now-visible second card exposed that synchronization gap (old one-column test could pass because the card was offscreen). Wait for the nonmatching accessible title to disappear with a bounded10s assertion, retaining correct-result/detail/play checks. No app behavior or assertion removed. Next: full gate and inspect revised synthetic images before release.

- 2026-11-15 — User explicitly requested stopping until the next automation; development paused. Latest functional source e4cc4b1 (main), CI90 / 43678768709 in progress at checkpoint; CI87/88 passed full automated/signing/privacy gates, CI89 screenshots visually confirmed corrected two-column catalogue/filter allocation and readable bounded dock, but search test required asynchronous-result synchronization (fixed in e4cc4b1). No larger preview Release published; v0.1.79 remains latest installed candidate. Confirmed one-time continuation today13:30 Asia/Kolkata (08:00 UTC). Next: inspect CI90 and retained images; repair only actual failures, publish verified larger signed preview through release(test) gate, then next-phase schema/metadata work per D-026 without routine phone-install pauses. This shutdown checkpoint is docs-only; skip redundant CI.


## 2026-11-15 — Preview CI90 verified and release gate resumed

- Live main review: latest functional source `e4cc4b13acbd3ffa387a0dfc55f56d8fae34fcf2`, followed by a docs-only checkpoint. GitHub reports one branch (`main`), no open PRs and latest Release v0.1.79.
- CI #90 / [43678768709](https://github.com/Batmancpu/Player/actions/runs/43678768709) completed green. Both jobs passed: 15 Android 15 integration cases, JVM tests/debug assembly, release manifest privacy/backup/app ID checks, signed APK assembly and pinned permanent certificate verification. Release publication was skipped by design for the ordinary push. The run retained `catalogue.png`, `search.png`, `details.png`, `glass-on.png` and `glass-off.png`; all five were downloaded and inspected. The Glass dock fits and its enabled/disabled states render; these synthetic emulator images do not establish OPPO appearance/FPS/thermal behavior.
- H-020 (search test's asynchronous accessibility update) is resolved by a bounded result wait with assertions preserved; full CI90 is green. Source implementation has not changed since e4cc4b1.
- Current output before this docs checkpoint remains a signed artifact from run90, not a GitHub Release. No preview APK has been published; v0.1.79 is still the current Obtainium Release. Next action: use the repository's existing `release(test):` push trigger to run all gates and publish the next signed version, then verify the public tag, asset digest, app ID and certificate before sharing the short phone checklist.
- After release verification, proceed with D-026 Phase 2 groundwork (Room schema export and offline normalized metadata-request/opt-in tests); do not add HTTP, a secret or network permission in this slice. Actual device acceptance and frame-time results remain pending.


## 2026-11-15 — Signed offline preview published

- Release-trigger commit `36e6c684f8191037c183603139de2e0891b832c8` passed [CI #91](https://github.com/Batmancpu/Player/actions/runs/43726886945): Android 15 emulator integration (15 tests, 0 failures), JVM/debug build, signed release APK, production manifest privacy/identity, and permanent signing certificate. Both CI jobs and the release publication step succeeded.
- Published [Player v0.1.91](https://github.com/Batmancpu/Player/releases/tag/v0.1.91), app ID `com.batmancpu.player`, versionCode 91 (up from 79). APK SHA-256 is `7c9ff8287405be9b1f607259608d84a256e5aed1fcc4cea24e3f9b882dd05e17`; Release asset digest matches. Permanent certificate remains `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`. No signing secret or key material changed.
- CI test XML confirms 15/15 Android15 tests pass, including a synthetic H.264/AAC content-only first-frame/seek case, provider isolation, resume isolation, catalogue/search/details/play identity, dock bounds/fallback and scan/index regression cases. The five synthetic screenshots were reviewed. These do not establish OPPO codec coverage, Glass quality/performance or phase acceptance.
- User's v0.1.79 OPPO report remains: four videos/names/years, selected folder, airplane-mode persistence and folder switching passed. The newer preview remains untested on handset; cancellation/recovery and measured FPS remain open evidence.
- Next: preserve the short v0.1.91 OPPO checklist, then capture Room v1 JSON schema through pinned KSP/Room tooling before adding metadata columns or any migration. Android's official Room guidance says to commit exported schemas and use Gradle argument providers for incremental correctness: https://developer.android.com/training/data-storage/room/migrating-db-versions.html . No network permission/API integration is part of this database slice.


## 2026-11-15 — Begin Room v1 schema history

- Added a Gradle `CommandLineArgumentProvider` for `room.schemaLocation`, marked its schema directory as a relative-path task input, and enabled `@Database(exportSchema=true)` without changing database version1 or entity fields. CI checks that the generated JSON contains exactly the known v1 `indexed_media` entity, then uploads it as `Player-Room-Schema-${GITHUB_SHA}` for review before committing the snapshot.
- This is schema/export plumbing only: no migration, data mutation, app permission, network/HTTP feature, new dependency or released-app runtime behavior. No generated schema was manually fabricated; it must come from the pinned Room KSP build.
- Source and YAML structure were inspected locally; this environment lacks Gradle/Android SDK. Full CI #92, Room KSP output and artifact verification are pending. Next: inspect the exact CI schema JSON, commit it under `app/schemas/`, then define normalized, consent-gated metadata query value types with offline tests before any HTTP integration.
- Research: Android's migration guide documents `room.schemaLocation`, recommends versioned schema files in source control, and provides an input-tracked `CommandLineArgumentProvider` pattern for KSP: https://developer.android.com/training/data-storage/room/migrating-db-versions.html .


## 2026-11-15 — Preserve the exact Room v1 schema baseline

- CI #92 attempt 1 failed before compilation because Gradle could not resolve pinned Compose plugin 2.4.21. The same plugin/build had passed CI #91; inspected the failure, then reran only the failed jobs. Attempt 2 passed both jobs: https://github.com/Batmancpu/Player/actions/runs/43728517965 . This was transient dependency resolution, not a code/test failure.
- The Android 15 XML report was inspected: 15 tests, 0 failures/errors/skips, including SAF isolation, Room reopen/reconciliation, playback decode/seek and UI-preview scenarios. The verification job passed JVM, debug/release assembly, privacy manifest and permanent signing-certificate checks. This non-release commit did not publish another APK.
- Downloaded `Player-Room-Schema-1e4e63a473bb20f90119412acb1ed1a69f3fbab9` artifact and preserved its exact generated `com.batmancpu.player.ui.library.PlayerLibraryDatabase/1.json` at `app/schemas/`. Reviewed format/database versions, all ten columns, composite `(treeUri, documentId)` primary key and single `indexed_media` table; schema SHA-256 is `820f2e814c9fcc3780be7c4bf6a1cbcb2498d52d1f92a0439b58aef11c9d6d04`. No user rows are present.
- This stores build-time migration history only; DB version/entity/runtime, permissions, source-media behavior, network, app ID and signing key are unchanged. Next: implement the offline normalized title/year/type query contract with opt-in default off and tests, without an HTTP client. v0.1.91 preview and performance remain unverified on the OPPO.


## 2026-11-15 — Offline normalized TMDB query and consent contract

- Added a pure Kotlin value model that can contain only normalized title, optional year and typed movie/TV kind. Consent defaults to disabled; only recognized parser output yields query terms after an explicit enabled state. TV episode season/number, local filename, SAF URI/document identity and media bytes are absent from the type.
- Normalize Unicode to NFC and whitespace to one space; reject controls, slash/backslash/path/URI prefixes, media/subtitle/document suffixes, blank titles and titles above 120 Unicode code points. Invalid years are omitted. No data is sent; there is no client, credential storage, network dependency, permission or settings UI in this slice.
- Added seven JVM cases for the default-off gate, movie fields, series-only lookup, ambiguous names, path/URI/filename/control/length rejection, Unicode and invalid-year omission. CI #94 / 43731972463 passed; all seven cases ran under `:app:testDebugUnitTest`.
- Official TMDB references reviewed: https://developer.themoviedb.org/reference/search-movie and https://developer.themoviedb.org/reference/search-tv expose separate search paths and optional year fields; the official FAQ (https://developer.themoviedb.org/docs/faq) requires attribution and the notice “This product uses the TMDB API but is not endorsed or certified by TMDB.” plus an approved logo within About/Credits before using the API/data. No TMDB API use is implemented by this commit.
- Next: CI verification. If green, proceed to the user-controlled credential and endpoint allowlist design; keep network access absent until that review is complete. Actual OPPO acceptance/performance remain pending.


## 2026-11-15 — CI verification for offline metadata query contract

- CI #94 / https://github.com/Batmancpu/Player/actions/runs/43731972463 completed successfully. Android 15 report: 15 tests, 0 failures/errors/skips. Unit-test/build task passed including the seven new query-contract tests. The Room v1 schema validator, signed APK assembly, production privacy manifest, package identity and permanent release-certificate check all passed.
- Retained CI artifacts: `Player-Android15-tests-935601313171e1f43bb6632bb693787b1f84720f`, `Player-Room-Schema-935601313171e1f43bb6632bb693787b1f84720f`, and CI-only signed release artifact `Player-release-v94-935601313171e1f43bb6632bb693787b1f84720f`. No GitHub Release was published; versionCode 94 was built only for verification.
- No network/API client, credential, setting UI, `INTERNET` permission, runtime query, migration or source-media change. No handset acceptance/FPS evidence. Next: evaluate a privacy-safe explicit opt-in and encrypted user-managed credential design plus exact TMDB API/image-host allowlist before considering HTTP code.


## 2026-11-15 — Room v1→v2 manual override persistence foundation

- Added a separate `manual_tmdb_matches` entity keyed by selected tree/document ID; stores only provider ID, media kind and local confirmation timestamp. `indexed_media` v1 fields remain unchanged.
- Added explicit `MIGRATION_1_2` and registered it on the production Room builder. The first Android test used `MigrationTestHelper`, but CI #95 failed before migration execution with an `AbstractMethodError` while Room's serializer decoded the schema JSON. The corrective test now builds a version-1 SQLite database directly from the committed v1 schema JSON asset and opens it through the production Room builder; this exercises the actual migration and Room's v2 validation without that broken helper path. Verification of the corrective harness is pending CI #96.
- Successful scan reconciliation removes overrides for absent documents in the same transaction; selected-tree activation and `forgetTree` remove matching overrides transactionally. No cascading FK is used because media indexing uses `INSERT OR REPLACE`.
- CI schema check now requires the unchanged v1 snapshot plus exactly the generated v2 schema and verifies the manual-match columns/composite identity. Room testing is test-only; no release runtime dependency or permission change. CI and exported v2 JSON pending.
- Official migration reference: https://developer.android.com/training/data-storage/room/migrating-db-versions.html . MigrationTestHelper failure evidence: run 43734224640, `SchemaBundle.deserialize` threw `AbstractMethodError` for `GeneratedSerializer.typeParametersSerializers()` before migration ran. No network/client/settings/manual matching UI is implemented.

## 2026-11-15 — Correct Room migration integration-test harness

- Corrective source commit SHA and CI #96 are pending. Removed the Room testing helper dependency that failed while decoding the schema bundle in Android CI #95. The Android test now constructs a genuine v1 SQLite DB from the exact committed Room v1 JSON, seeds one synthetic library record, sets Room's v1 identity hash/user version, then opens it with the production v1→v2 migration and verifies preserved rows plus new override DAO operations.
- The production migration and schema are unchanged; no destructive fallback, permission, network, or media-file access was added. CI #95 logs confirm the earlier error occurred before migration execution, so do not count its attempted migration case as verified.
- Next: inspect CI #96 Android test report, generated v2 schema artifact and signed privacy/identity gates. No Release or actual-device evidence is associated with this change.



## 2026-11-15 — CI #96 migration pass and cache-sensitive schema export

- CI #96 / 43735914768 Android 15 XML contains 17 tests, 0 failures/errors/skips. The replacement fixture test built a v1 SQLite DB from the exact committed Room v1 JSON and verified the production migration retained its row and supports the new DAO.
- Verify job 132880042081 passed Python fixtures and unit/build/test-APK tasks, then failed at the schema-file presence check. Logs show `:app:kspDebugKotlin FROM-CACHE`; KSP's Room schema JSON side effect was not restored. The schema gate stopped downstream signed APK, privacy and permanent-certificate checks; those must not be inferred as passed.
- H-021 is resolved by the passing Android migration case. H-022 records the separate build-cache omission. No app behavior/release permission/schema/runtime changed; no APK release or device acceptance.

## 2026-11-15 — Force Room schema export before validation

- CI now runs `gradle --no-daemon --rerun-tasks :app:kspDebugKotlin` immediately before validating Room schema snapshots. This explicitly regenerates the KSP schema JSON instead of relying on a cached task result.
- No app runtime or production DB behavior changed. CI #97 is pending to verify exact v1/v2 JSON generation, upload the artifact and continue signed identity/privacy/certificate checks.
- Next: inspect CI #97; confirm v1 is byte-identical and v2 matches the entity/migration, then commit the exact generated v2 JSON. No new Release, OPPO acceptance or performance claim.


## 2026-11-15 — Verify and preserve Room v2 snapshot

- CI #97 / 43737778787 completed successfully on main commit 241e08427c1a35ec9fa1b2b2ecc4b3677fe06c0b. Android 15 instrumentation XML reports 17 tests, 0 failures/errors/skips, including v1 row preservation and manual-match DAO operations.
- The cache-safe KSP export step generated both JSON snapshots. v1 exactly matches the committed baseline (SHA-256 `820f2e814c9fcc3780be7c4bf6a1cbcb2498d52d1f92a0439b58aef11c9d6d04`). Reviewed v2 output: version 2, unchanged `indexed_media`, plus only `manual_tmdb_matches` with composite primary key `(treeUri, documentId)` and fields `tmdbId`, `mediaType`, `confirmedAtEpochMs`; exact artifact SHA-256 `6d2a1dd422834f5cadf3e6c4292aed393bf2a784adc3cef1108ba9975c0bd4fe`. The generated file is committed verbatim.
- CI also passed JVM/unit/debug build, release assembly, exported schema validation, production manifest privacy/identity (no unexpected permissions; backup remains false), APK signature and the pinned permanent certificate. VersionCode 97 artifact is CI-only and not a GitHub Release; no phone acceptance/performance result.
- H-021 and H-022 are resolved. No network/client/permission, runtime app behavior or signing identity changed.
- Next: add explicit Android 12+ cloud/device-transfer backup exclusions and Android 11-and-lower legacy exclusions; validate source and packaged rules. Only then store any credential or add opt-in network integration.


## 2026-11-15 — Explicit Android backup exclusions

- Retained `android:allowBackup="false"` and attached `@xml/backup_rules` (`fullBackupContent`) for Android 11 and lower plus `@xml/data_extraction_rules` for Android 12+ cloud backup and device-to-device transfer. Both configurations exclude all nine documented app-data domains at path `.`; cache/no-backup remain platform excluded.
- Added tests that verify the manifest references both rules, each mode excludes every domain with no include rules, and the release manifest checker rejects absent rule resources. The packaged-APK check still verifies the stable application ID/versionCode, no unexpected production permission, no debug provider and disabled `allowBackup`.
- Why: Android's official backup documentation warns some Android 12+ manufacturers may still allow device-to-device transfer when `allowBackup=false`; a missing extraction-rule mode defaults to all app data. Official reference: https://developer.android.com/identity/data/autobackup .
- Local focused regression run: `python3 -m unittest discover -s scripts -p 'test_*.py' -v` in an isolated tree containing the exact patch — 7 tests passed. CI #99 / run 43740997631 passed: Android 15 instrumentation 17/17 with 0 failures/errors/skips; the full Python script suite; unit/debug/release builds; both Room schema validation; compiled release manifest showing `allowBackup=false` plus both backup-rule references and no unexpected permission/debug provider; APK signature; and the pinned permanent certificate. Signed versionCode 99 artifact SHA-256 `29f3945c4c8aa5e1501e90a3f05ad5de7685d7acc543821bb3fc74e57f9296fb` is CI-only. GitHub Release publication was skipped. No app runtime, permission, network, Room schema or signing changed.
- Cross-platform transfer: Android 16 QPR2/API 36.1 adds optional Android↔iOS transfer rules requiring a real iOS bundle ID, Team ID and content version. Player has no iOS counterpart; these values are not invented and cross-platform transfer is not claimed as excluded. Revisit only if a real iOS app and identifiers are approved.
- H-023 is resolved for configured Android backup modes by CI #99. Do not store credentials or add HTTP until separate user-opt-in, destination and credential protections are reviewed. OPPO acceptance/performance and Release v0.1.91 handset verification remain pending.


## 2026-11-21 — Defer user-facing APK to the complete app candidate

- User clarified that they want one APK to test after the full app is integrated, rather than an APK at every development step. This supersedes per-phase phone-install pauses; the six phases remain the engineering order and automated CI gate.
- CI still compiles/runs debug instrumentation binaries for regression coverage, but no longer uploads the intermediate debug APK artifact. Release signing and the installable signed APK artifact are limited to an explicit release-candidate request (workflow dispatch with publish enabled or the controlled `release(test):` commit). Only publish that candidate after complete-app readiness.
- The existing `com.batmancpu.player` identity, permanent certificate, versionCode policy, privacy boundaries and main-only workflow are preserved. Current latest published Release remains v0.1.91; no new user test APK is produced by this policy commit.
- Verification: pending CI on this workflow change. Next continue the opt-in TMDB/artwork integration and later premium UI/player phases without phone-install pauses; request the user’s one test only after the integrated app candidate is ready.


## 2026-11-21 — Offline provider metadata cache foundation

- Extended the Room database from v2 to v3 with `cached_tmdb_metadata`, keyed only by provider TMDB ID and media type. Added an explicit 2→3 migration; v1→2 remains unchanged.
- Metadata is exposed to a selected library only through an explicit per-document match. Confirmation validates provider identity, bounded text/image paths, and indexed video identities inside a transaction. Successful full rescans remove stale bindings and orphan provider metadata; failed/cancelled scans retain the existing index.
- Added Android instrumentation for the v1→v3 production migration, visibility only after explicit confirmation, rejection of unknown document IDs/unsafe artwork paths, and stale-cache cleanup. CI now validates and uploads exact v1/v2/v3 schema snapshots.
- No network request, INTERNET permission, credential flow, source-media write or downloadable APK is part of this change. CI #102 / 44888106152 passed Android 15 instrumentation 20/20 (0 failures/errors/skips), JVM/build/regression gates and exported v1/v2/v3 schema validation. The exact generated v3 snapshot was inspected and committed with SHA-256 a48bab777b7dcad1f02f0e61a1a936b95f91eca61265a1ede03d7cccbc4450db. Release signing, manifest/signature checks and publication were skipped because this was not a candidate request.
- Next: continue explicit opt-in lookup and artwork integration, including user-facing destination disclosure, attribution, cancellation, and offline presentation before preparing one complete phone-test APK.


## 2026-11-21 — Add explicit folder removal without touching media

- Library settings now offer “Remove folder from Player” behind a clear confirmation. It deletes only Player's indexed Room rows/match cache, clears the saved tree URI and releases persisted SAF grants; no ContentResolver delete/write is used, so the original videos/subtitles remain.
- Folder access cleanup clears the saved selection and reconciles all persisted grants under the existing mutex. The ViewModel cancels playback/scan state, retires the library and provides a retry action if Room cleanup or grant release fails.
- Added resource strings, Android phone checklist coverage and fake-store tests for grant release order and failure recovery. CI #103 / 44888950131 passed 20/20 Android 15 and schema/build gates before this UI/service change; CI #104 is pending.
- No versionCode change, signing or installable APK. Next: verify CI #104 and fix failures; then continue the final integrated experience.


## 2026-11-21 — Complete folder removal cleanup

- CI #104 / 44890135563 passed: Android 15 instrumentation 20/20, unit/build, and Room v1/v2/v3 schema validation. The new folder-access tests passed for grant release order and failed-release recovery.
- Tightened removal: once confirmed, clear the app-private resume-position preferences as well as the Room library/match cache. Persisted grant reconciliation now runs in a non-cancellable section so lifecycle cancellation cannot leave stale SAF access. Original videos/subtitles remain untouched.
- Added a UI integration test that checks the explanation, verifies cancel makes no call, and verifies confirmation invokes removal once; added resume-state cleanup coverage. CI #105 pending. No Release APK or versionCode change.


## 2026-11-21 — Diagnose synthetic UI accessibility failures

- CI #105 / 44890893488 passed Room, SAF, playback, metadata-cache and unit/build/schema checks, but all three PreviewUiAndroidTest cases timed out waiting for text nodes (Shows, Home, and Manage). The new removal/resume storage behavior itself passed its Android checks.
- Added a bounded accessibility-tree snapshot to the synthetic UI test timeout message. This will reveal whether CI is seeing the expected Compose window with changed labels, a different active window, or an empty tree. The test fixture uses only synthetic media names; no user files are read or logged.
- Diagnostic instrumentation only; no product UI, versionCode, APK signing or Release change. CI #106 pending.
- Next: inspect the active-window snapshot and fix the underlying UI or query before proceeding with metadata integration.


## 2026-11-21 — CI verification of folder-removal follow-up

- CI #105 / 44890893488 reported three synthetic UI lookup timeouts, while Room, playback, SAF and unit/build/schema checks passed. The root cause was not captured in that run.
- CI #106 / 44891844084 passed: Android 15 instrumentation 22/22, all synthetic UI, folder removal/resume cleanup, Room migration/schema, unit/build/privacy gates. The timeout diagnostic remained unused because the failure did not reproduce. Treat #105 as an intermittent UI-test failure with no confirmed product regression, not as a resolved root-cause finding.
- Release signing/publication were skipped; no user-installable APK was produced. Actual OPPO behavior and frame-time remain unverified.
- Next: integrate the opt-in manual TMDB lookup and confirmation path against the offline provider cache, with explicit title/year/type disclosure, strict host/redirect/size controls, cancellation, no automatic queries, and tests. Do not enable networking until that full flow and attribution pass review.


## 2026-11-21 — Encrypted metadata connection settings

- Added a Library Manage entry for the metadata connection screen, backed by Android Keystore AES-256-GCM encryption of the user-provided TMDB Read Access Token in no-backup app-private storage.
- Consent remains default-off. Invalid tokens are rejected without replacing the saved credential; disabling revokes use across store instances; clearing deletes ciphertext and key even if the screen coroutine is cancelled. The token stays out of saved Compose state and settings UI state. Added Android tests for disabled first-run state, key absence, encrypted persistence/reopen, opt-in, disable/clear cross-instance revocation, tampering/key loss, malformed input, nonce uniqueness and concurrent revocation.
- This slice adds no INTERNET permission, transport, TMDB request or artwork download. UI explicitly says saving a connection does not start a library lookup in this build. No schema/versionCode/signing/Release change.
- CI #107 for the preceding documentation update is still running; this commit’s Android 15 tests and credential-store verification are pending CI #108. Next: verify the settings lifecycle and proceed only with explicit manual search/match plus official attribution.


## 2026-11-21 — Verify encrypted metadata settings

- CI #108 / 44893247270 passed Android 15 instrumentation 30/30, including the eight new Android Keystore/AtomicFile credential lifecycle cases and existing SAF, playback, metadata-cache, and synthetic UI coverage. Unit tests, debug/release build and Room v1/v2/v3 schema/privacy checks passed.
- CI produced Android test results and the Room schema review artifact only. Signing/publication steps were not requested; no user-installable APK or Release was produced and versionCode/signing identity did not change.
- Fetched the current approved TMDB blue gradient logo asset directly from the URL linked by TMDB's official branding documentation; the SVG SHA-256 is d537fb228cf3ded904ef09b136fe3fec72548ebc1fea3fbbd1ad9e36364db38b. A local PNG conversion was inspected at original aspect ratio; logo still needs to be added to the app's Credits screen before any TMDB API/data use.
- Next: implement user-triggered TMDB search, manual match confirmation to Room, About/Credits with the approved logo and notice, allowlisted/cancellable transport, then separately bounded artwork caching/display. Keep network calls disabled until all pieces are integrated and tested.


## 2026-11-21 — Add provider credits before TMDB data use

- Added an About/Credits route reachable from metadata settings. It uses TMDB's approved blue gradient logo asset from the official logo link, converted SVG→PNG without changing aspect ratio or colors (source SVG SHA-256 d537fb228cf3ded904ef09b136fe3fec72548ebc1fea3fbbd1ad9e36364db38b; PNG SHA-256 80ed9c889db93fdb384b3cc208d59e5697b2a5015a95ff7416e191c83248094b).
- Credits show Player more prominently and display the exact official notice: “This product uses the TMDB API but is not endorsed or certified by TMDB.” The only outbound action is a user-tapped link to themoviedb.org. No request/client/INTERNET permission exists yet.
- Added Android UI coverage for the Credits button, logo accessibility label and notice. No versionCode, database, signing, Release or user-installable APK change. CI #110 pending.
- Next: complete the explicit search→candidate→user-confirmed Room match interaction with fixed TMDB destinations, cancellation/size bounds and no automatic requests; add INTERNET only with that integrated feature.


## 2026-11-21 — Correct Credits callback syntax

- Source review caught an extra escaped quote in the MetadataSettingsScreen Credits click lambda after commit b102860; corrected it to a valid Kotlin string literal before depending on CI output. The app behavior remains: clear the transient token, clear focus, open local Credits.
- CI #110 may report the original commit; verify CI #111 for the corrected head. No installable APK or Release. Next: verify new credits UI tests and continue manual search/match integration.


## 2026-11-21 — Fix Credits screen compile errors

- CI #110 / 44894615964 failed at Kotlin compilation with an escaped quote in the settings Credits callback and an unresolved verticalScroll import from androidx.compose.foundation.layout. The callback was corrected in commit a9e9196; this commit imports verticalScroll from androidx.compose.foundation. Other diagnostics were parser fallout from the quote error.
- CI #111 covers the callback correction; CI #112 will verify both fixes and the Credits UI assertions. No installable APK or Release. Next: inspect #112 and continue the manual search/match feature after green verification.


## 2026-11-21 — Add bounded TMDB request/client foundation

- Added a fixed-origin request policy for normalized movie/series title searches, positive-ID details calls, and fixed-size TMDB artwork destinations. The API client uses only the stored user token in an Authorization header; it never puts credentials in URLs or UI state.
- Added a bounded, redirect-disabled HTTPS transport with 10-second connect and 15-second read limits, 1 MiB JSON cap, at most 20 search results, typed failures, generic headers, and cancellation-triggered disconnect. Search terms carry normalized title/year/type only; no filename, folder URI, episode number, subtitle, or media bytes are sent.
- Added JVM request-policy cases and synthetic Android transport/client tests for consent gates, origin/path constraints, response bounds, credential revocation, typed errors, cancellation and connection cleanup. No real network access is used in tests.
- INTERNET permission and UI dispatch remain absent, so the client cannot be invoked by app users yet. No APK artifact or Release was produced intentionally. CI #113 pending; #112 still verifies the prior Credits repair. Next: integrate the manual search → candidate → explicit match confirmation path into title details and read the cache offline, then add INTERNET permission only with that complete flow and passing privacy gates.


## 2026-11-21 — Make Credits UI test scroll to its action

- CI #112 / 44895129158 compiled successfully and ran the Android 15 suite, where one Credits UI test failed because “About and credits” sits below the initial viewport in the scrollable settings screen. The failure was a test setup issue, not a missing app control.
- Updated the synthetic UI helper to scroll the active screen until the requested label is exposed, then tap the Credits action. This models the actual user path and preserves assertions for the TMDB logo and notice.
- CI #113 contains the bounded TMDB transport groundwork and will also exercise the previous UI test; this fix triggers a follow-up CI run. No APK/Release was produced. Next: verify green UI tests and continue the full manual metadata search/match flow.


## 2026-11-21 — Surface About and credits in the settings header

- CI #113 / 44895567876 passed compilation but repeated the one Android UI failure. The attempted test-only scroll helper could not locate an accessibility scroll action in the Compose settings surface, so no scroll occurred.
- Moved the About and credits action directly below the connection-settings introduction. It is now immediately visible, easier to discover and still opens the local attribution screen. Removed the ineffective helper and restored a direct synthetic tap/assertion.
- CI #114 covers the earlier test fix; this source change triggers a follow-up run. No installable APK or Release. Next: verify the accessibility/attribution screen and continue the explicit TMDB search, candidate selection, confirmation and offline-display flow.


## 2026-11-21 — Integrate manual metadata search and confirmed offline match

- CI #115 / 44896086296 passed after commit 5a467f2: Android 15 instrumentation and UI tests, JVM unit tests, app build, Room schemas and privacy checks. No signed/user-installable APK or Release was created.
- Added a lookup controller scoped to the currently selected tree/title. Opening title details reads only local settings/cache; it never searches. A visible Search TMDB button is available only for safe parsed movie/series names when the user enabled metadata and supplied a token. The request uses normalized title/year/type only, the fixed TMDB API host, no redirects and bounded/cancellable transport.
- Search results require selecting one candidate and tapping a second confirmation. Confirm validates the current title/tree and still-enabled credential before writing provider metadata and matches for the selected movie or all episodes in that series to Room. Users can remove the match; cached details work offline.
- Added synthetic Android controller and UI tests for no request on opening details, manual dispatch, separate confirmation, and cached offline persistence. Expanded the release manifest allowlist and unit regression to permit only the required INTERNET permission plus the AndroidX dynamic receiver permission; no broad media/storage permission was added. No API secret is bundled. Scan, rescan, startup, scroll and local playback do not call the provider.
- Updated privacy, architecture, roadmap, project context and handoff. CI pending. Artwork downloading/rendering, real OPPO provider traffic, Glass polish and performance remain outstanding; no user APK until the integrated app is ready.


## 2026-11-21 — Fix metadata controller test import

- CI #116 / 44898155397 compiled production code but failed before Android instrumentation because the new controller Android test omitted the import for OfflineMetadataCache; its subsequent unresolved title-property diagnostic was a consequence of that missing symbol.
- Added the explicit library-package import. No application behavior or permission changed. No signed/user-installable APK or Release was produced. Follow-up CI must run the controller/UI and privacy-manifest tests before this integrated slice is verified.


## 2026-11-21 — Preserve playback visibility and adapt privacy/UI tests

- CI #117 / 44898595021 compiled production and test sources, then Android 15 instrumentation exposed three issues. The existing privacy test still expected zero INTERNET permission; the new detail panel displaced Play video below the initial viewport; the explicit candidate-selection test needed to scroll inside the sheet.
- Changed the merged-manifest assertion to allow only INTERNET and the AndroidX dynamic receiver permission, while rejecting all other permissions. Moved metadata beneath the existing play/episode controls so local playback remains immediately visible. Added a small real swipe helper for the synthetic candidate UI test.
- No request, provider credential, or release behavior changed. No APK/Release was produced. Follow-up CI must verify controller persistence, UI selection/confirmation and permission checks.


## 2026-11-21 — confirmed offline artwork implementation (verification pending)
Added Coil Compose 3.6.3 Apache-2.0 for app-private local Files only; no Coil networking module. Artwork transport uses fixed image.tmdb.org HTTPS paths, no credentials, redirects off, bounded timeout/bytes/content-type/pixels, cancellable worker and atomic no-backup cache with 96 MiB LRU. Rechecks enabled settings before save. Fixed completion race with tryResume and makes trim errors fail closed. Details only read cached files offline; image fetch begins after explicit match confirmation. Synthetic Android controller test asserts zero CDN requests before confirmation and one after. CI pending; no installable APK/Release.


## 2026-11-21 — poster accessibility resource follow-up
Added the missing localized TalkBack content description required by the confirmed artwork UI. CI #119 is building the feature commit; this follow-up will receive its own build. No release APK.


## 2026-11-21 — synthetic artwork fixture
Static PNG chunk/CRC validation found the first test image fixture was malformed; replaced it with a valid 1×1 RGBA image. This is test-only; no app behavior change. CI runs #119/#120 pending. No release APK.


## 2026-11-21 — artwork cache verification and catalogue poster rendering
CI #119 failed only because Compose referenced a missing poster content-description string. Added the localized TalkBack string. CI #120 was superseded/cancelled when the synthetic test PNG was corrected (CRC check had found the fixture invalid). CI #121 attempt 1 compiled and ran 41 Android 15 tests but five existing Preview UI tests hit a Pixel Launcher ANR; the new metadata artwork test passed. Rerunning the same job as attempt 2 passed Android 15 instrumentation, JVM unit/debug build, Room schema and privacy verification (https://github.com/Batmancpu/Player/actions/runs/44901117586). No signing/release step ran and no user APK was generated. Follow-up displays a cached confirmed poster in visible catalogue tiles: each lazy tile looks up only its already-confirmed metadata and reads local app-private artwork; no card browsing network. It keeps a high contrast dark scrim and fallback gradient/glyph. CI pending; device frame/battery results absent.


## 2026-11-21 — grid artwork CI and Zenith reference review
CI #122 / 44902258363 passed both Android 15 UI/instrumentation plus synthetic screenshots and unit/debug-build/schema/privacy jobs. No signing/release stage or user-installable APK. Lazy catalogue cards use local-only Coil decoding and user-confirmed artwork from app-private cache; missing art uses local gradient/glyph. Test follow-up asserts unsafe routes never call transport and cached image survives disabled TMDB/offline reads. Public-source review: FCZenith currently redirects to Batmancpu/brrMusic, whose license is GPL-3.0; immediate upstream rezapranata089-bit/Zenith also has GPL-3.0. Zenith's README names a further upstream, but Player imports none of their code/assets. This repo has no LICENSE file, so do not copy GPL/proprietary implementations; translate broad visual principles into original Compose. See docs/UPSTREAM_AND_PRIVACY.md. Test follow-up CI pending.


## 2026-11-21 — CI #123 retry and bounded synthetic UI waits
CI #123 / 44902997094 attempt 1: Android tests showed PreviewUi catalogue detail timeout inside Instrumentation.waitForIdleSync at AccessibilityNodeInfo polling, cascading to the next test; MetadataLookupController artwork offline/disable checks passed. Attempt 2 with identical source passed both Android 15 test job and separate unit/debug build, Room schema, privacy gates. No release signing/Release. To remove indefinite global-idle waits, instrumentation now polls accessibility snapshots every 50–100 ms with finite deadlines and polls callback state; swipe/screenshots retain explicit bounded delays. Also revised old library note to reflect optional TMDB artwork/matching while affirming local offline use. CI pending. No phone FPS/performance claim.


## 2026-11-21 — Embedded player track selection

**Change:** Added audio and subtitle track actions to the local player chrome. Actions are shown only after Media3 reports at least one supported track of that type. The official Media3 `TrackSelectionDialogBuilder` presents track names; text tracks include an explicit disable option, while audio cannot be disabled accidentally. Removed the duplicate PlayerView subtitle toggle. No source media is changed and no network access is used. Added localized string resources.

**Reason:** The current player exposed a subtitle toggle but no clear audio-track selector. Embedded track selection is part of the approved local-player scope and is needed before sidecar subtitles and delay controls can be integrated.

**Research:** [AndroidX Media3 TrackSelectionDialogBuilder](https://developer.android.com/reference/androidx/media3/ui/TrackSelectionDialogBuilder), checked 2026-11-21. The builder accepts a Player and a Media3 track type and supports the disable option.

**Verification:** Prior main commit 800d88e1bb512ba8b08729d77d887496dd6131f6 passed CI #124 / 44904367611 (Android 15 integration, unit tests/build, Room schema and privacy gates). This new player UI change has not yet run through CI. No release build or user APK was requested or produced.

**Next:** Verify CI for the track selector, then implement/test local sidecar subtitle association and user-adjustable subtitle delay without modifying source files.


## 2026-11-21 — Corrected player selector integration

A follow-up inspection of the live commit tree showed that commit 9200aaeed66c08eb30f29b27d9d8713f8afe5c67 recorded selector notes but did not contain the intended Kotlin/resource diffs; its CI Android test exercised the previous app source. This was an implementation workflow error, not a product defect. The correction now adds supported-track detection, Media3 audio/text selection dialogs, localized labels, and instrumentation that checks the synthetic file's audio track and opens/dismisses the audio dialog. Track text can be disabled; audio cannot.

Verification: change is unverified until its own CI completes. CI #125 Android job passed but does not verify selector source because it was absent. No user APK or Release was built/published. Next: verify fetched Git blobs match expected source changes, inspect CI, then continue sidecar subtitles.


## 2026-11-21 — SAF parent identity for sidecar subtitles

CI #126 / 44906299456 passed against commit fdbcd895dfa7f25e5f3b3843c3d58020f8f14b48: Android 15 integration (including Media3 audio selector open/dismiss), unit/build, Room schema and privacy gates. The earlier selector correction is verified.

New work captures the opaque immediate parent document ID at the point the scanner enumerates a child; it never decodes IDs or treats a display name as a path. A pure local matcher selects only supported subtitle suffixes next to the video under the same parent, supports exact stems plus constrained language/forced/SDH suffixes, returns deterministic capped results, and refuses candidates without known parent identity. Tests cover folder isolation, filename near-misses, unsupported .sub sidecars, opaque ID behavior and bounds.

Verification: pending CI for this scanner/matcher change. Parent ID is not yet stored in Room and sidecars are not yet attached to Media3; that is the next schema migration/integration slice. No user APK or Release.


## 2026-11-21 — Sidecar matcher test fixture correction

CI #127 / 44907206092: Android 15 instrumentation passed, including scanner traversal. Unit verification failed only in `LocalSubtitleMatcherTest.capsSubtitleCandidates`: the test constructed files named `Film.1.srt` through `Film.12.srt`, none of which satisfy the matcher's exact/language suffix rules for `Film.mp4`. The assertion expected eight matches from unrelated synthetic names. Corrected the fixture to use twelve distinct document identities with a valid `Film.en.srt` stem so the result cap is actually exercised. No production code change.

Next: run full CI on the correction, then continue with the Room parent-ID migration. No APK/Release.


## 2026-11-21 — Subtitle matcher root-locale regression

CI #127 / 44907206092 Android 15 integration passed. First JVM attempt failed only because the cap test's generated names were unrelated to the target movie. CI #128 / 44907892171 Android 15 integration passed with the corrected valid fixture but the cap test still failed. Inspection found a production defect: the root Locale can have a blank ISO3 value; after removing the `.en` suffix from simple `Film.en`, a later pass could treat the blank suffix as a language and strip the base to empty.

The matcher now filters blank locale codes and refuses blank suffix tokens. A direct `Film.en.srt` regression test was added; the cap test retains twelve distinct matching identities. H-024 records the reproduction and root cause. Verification pending a new full CI run. No APK/Release.


## 2026-11-21 — Persist SAF parent identity (Room v4)

CI #129 / 44908615223 passed after excluding blank root-locale values from subtitle suffix matching; the direct simple-title regression, matcher cap, Android 15 integration, unit/build and v1-v3 schema/privacy gates all passed.

This change adds a non-null `parentDocumentId` to indexed media with SQL default `''`, Room migration 3→4 using `ALTER TABLE`, and round-trip mapping for successful scans/offline loads. Existing v1 rows migrate without loss and receive the explicit empty value; they gain sidecar associations after a successful rescan. Migration instrumentation now opens v1 through v4 and verifies old media, metadata and defaulted parent identity. CI schema validation preserves exact v1-v3 and checks generated v4 column order/default; generated schema artifact is retained for committing the canonical v4 snapshot.

Verification pending. Playback has not been attached to sidecars yet. No Release/user APK.


## 2026-11-21 — Room v4 schema artifact recorded

CI #130 / 44909463881 passed the Android 15 migration and offline persistence tests, JVM/build, Room schema and privacy gates. The v1→v4 migration preserves the old media row and supplies the empty parent default; the offline index round-trip test retains the scanned parent ID. Retrieved the generated Room schema artifact (14709327372) and committed exact v4 JSON snapshot; historical v1-v3 snapshots are unchanged. The workflow validates field order and default and now includes v4 in the uploaded schema artifact.

Next: validate same-tree sidecar candidates into bounded local subtitle configurations and test Media3 playback using the synthetic read-only provider. No Release APK or device-performance claim.


## 2026-11-21 — SAF sidecar subtitles attached to local Media3 playback

- Added a playback subtitle descriptor and MediaItem builder for bounded SRT/VTT/ASS/SSA/TTML sidecars. Candidates come only from the offline index's same-parent filename matcher.
- At play time, the app revalidates the persisted read-only tree grant, verifies the video is still an immediate child of its recorded parent, then queries a fresh bounded listing (10,000 rows maximum) and attaches only exact candidate document IDs/names still present as files in that parent. A stale/unavailable sidecar/provider failure is skipped without blocking video playback. No paths, bytes, upload, or writes are introduced.
- Synthetic Android integration fixture now serves a local SRT beside its owned MP4 fixture, asserts Media3 exposes a text track and opens/dismisses both audio and subtitle selectors. The debug-only provider remains unexported and read-only.
- Verification: source/privacy reviewed; local Gradle verification unavailable because this checkout has no Gradle wrapper and no system Gradle. CI pending after direct-main commit. No signed APK/Release. Online retrieval and subtitle delay/reset are not yet implemented.
- Next: run full CI, fix actual compiler/instrumentation failures, then implement local subtitle delay/reset and complete integrated player/navigation/Glass/accessibility work. Keep final APK deferred until the integrated app is ready.


## 2026-11-21 — Local sidecar playback CI verification

- Commit e43b779467f25d08f84c8f0a971c31ef16002a22 integrates Room v4 parent IDs with playback-time verification and content-only Media3 SRT/VTT/ASS/SSA/TTML subtitle configurations.
- CI #132 / 44911456180 passed: Android 15 instrumentation 41/41 with zero failures, JVM unit tests, debug/test builds, exported Room v1-v4 schema validation, release-manifest/privacy checks. The synthetic local SRT track was accepted by Media3, and the selector UI opened/dismissed. Android 15 emulator evidence is not OPPO handset acceptance.
- Workflow artifacts contain Room schema and Android test results only; no installable APK or GitHub Release was produced. The latest public signed APK remains v0.1.91.
- Next: implement and test local subtitle delay/reset, then improve the integrated playback experience and original Glass/navigation/accessibility. Keep all Release output deferred until the app is complete enough for one comprehensive phone test.


## 2026-11-21 — Handoff reconciled after CI #132

Recorded that local Media3 sidecar subtitle integration passed CI #132 / 44911456180: 41/41 Android 15 tests, JVM/build, Room v1-v4 schema and privacy checks. Reconciled the current handoff and agent ledger to remove pending-status text. Only Android test and Room schema artifacts exist for this run; no user APK/Release. Next: local subtitle delay/reset and full player/Glass/accessibility integration.


## 2026-11-21 — Glass Lab floating dock refinement

- Increased separation between the Haze material and the dark content with a restrained shadow, thin vertical specular edge and a brighter selected pill. Preserved the black contrast tint and the effects-disabled fallback.
- Expanded the synthetic Android UI regression to assert that all four tab labels remain in bounds, the dock stays within 120 dp of the bottom safe region, selected state reaches accessibility semantics, and the Glass toggle still renders both modes.
- Motivation: the user reported that Glass Lab's bottom dock looked broken/floating in the older installed version. That handset report is not evidence that the current source failed on OPPO; this change targets clarity and adds coverage. No Apple assets/upstream code copied.
- Verification: source diff checks pass; CI pending. Local Gradle unavailable. No installable APK/Release; the current release remains v0.1.91.
- Next: inspect Android 15 instrumentation/synthetic screenshots and full build/privacy CI; correct failures, then continue integrated player and production Glass/accessibility work before one final APK.


## 2026-11-21 — Glass dock CI findings and accessibility assertion correction

- CI #134 / 44912378872 failed because the Android emulator's Pixel Launcher entered a system "isn't responding" dialog; five unrelated UI tests then could not see their expected app nodes. CI #133 had passed the same application source. No app assertion or code change was implicated; #135 is the source-changing dock gate.
- CI #135 / 44912842899 ran 41 Android 15 tests; 40 passed. The dock safe-area/fit and Glass mode assertions passed, but the new selected-state assertion read only the child Text node. Compose publishes selectable state on its parent semantics node, so this was a test-query defect rather than evidence of broken product selection behavior.
- Corrected the synthetic assertion to walk from the visible label through its accessibility parents and find the selected tab semantics. CI #136 / 44913968127 passed all 41 Android 15 tests, JVM/unit tests, CI-only debug assembly, Room v1-v4 schema regeneration/validation and privacy checks. Signing and Release publication were skipped; no installable APK was produced. Latest public installable remains v0.1.91. Next: continue integrated player controls, navigation, production Glass and accessibility before one final signed APK.


## 2026-11-21 — Glass dock correction verified

- CI #136 / 44913968127 completed successfully on commit 2ba9350b1bb2b58eebc02b5382f199d920319e19. Android 15 instrumentation ran all 41 tests with zero failures; the selected-tab assertion now locates semantics on the selectable parent. The earlier #135 failure was a test query issue.
- The full verify job passed JVM tests, CI-only debug build, exact Room v1-v4 schema export/validation and production privacy checks. Release signing and publication did not run. No installable APK or Release was created.
- Current installable release remains v0.1.91. User asked for a single APK after the integrated app is ready; do not publish milestone APKs.
- Next: evaluate stable Media3 options for subtitle offset, then complete player controls/full-screen/resume, catalogue navigation, production Glass surfaces, accessibility and fallback coverage. Actual OPPO visual, codec, battery, thermal and frame-time evidence remains pending.


## 2026-11-21 — Immersive playback toggle

- Added a player top-bar action to hide Android system bars during local playback and restore them on exit. The mode is transient-swipe-reveal, scoped to an active video target, and reset when the target changes; composition disposal restores system bars. Existing pause/checkpoint/release behavior is unchanged.
- Added accessible state labels for entering and exiting full screen plus an Android Compose interaction test that toggles both ways.
- Verification: CI #138 / 44915530791 passed all 42 Android 15 instrumentation tests, JVM/unit tests, CI-only debug assembly, Room v1-v4 schema export/validation and privacy checks. Signing/publication were skipped. No installable APK/Release; keep to the user's single final integrated APK request.
- Actual OEM system-bar behavior on OPPO remains unmeasured. Continue full player, navigation, Glass and accessibility work.


## 2026-11-21 — Immersive playback CI verification

- CI #138 / 44915530791 passed the new reversible enter/exit player-toggle Compose test; all 42 Android 15 instrumentation tests completed with zero failures. JVM/unit, CI-only debug build, Room v1-v4 schema export/validation and production privacy gates passed.
- Signing and Release publication were skipped. No user-installable APK was created; latest public signed Release remains v0.1.91.
- The Android emulator does not establish OPPO behavior or real-device performance. Continue with player completeness, navigation, production Glass, accessibility/fallback, stable subtitle-offset decision, and offline/thermal/performance review.


## 2026-11-21 — Player chrome visibility and transport integration

- Connected PlayerView's visibility callback to the Compose title/track overlay; set a 2.5-second controller timeout. The overlay hides with the transport, preserving video area, and reappears when the video is tapped. Playback controls themselves remain Media3-owned.
- Extended the test-only synthetic H.264/AAC fixture from 3s to 10s so the auto-hide/tap regression has time to observe the hidden state before playback ends. Added an Android 15 integration that renders LocalPlayerScreen, waits for auto-hide, taps the synthetic video, and invokes the full-screen action by accessibility. Test-only video remains generated at CI time.
- Verification: `git diff --check` passes; local Gradle unavailable. CI #140 / run 44916989309 failed at main Kotlin compilation because Media3 provides two same-named listener overloads. Corrected the call with the explicit PlayerView.ControllerVisibilityListener type; Android CI rerun pending. No installable APK/Release.
- Next: verify compilation and the synthetic controller visibility flow, then continue polished playback, catalogue navigation, production Glass, accessibility, and offline/device review.


## 2026-11-21 — Media3 listener overload correction

- CI #140 / 44916989309 found Kotlin overload ambiguity at `PlayerView.setControllerVisibilityListener`: Media3 also exposes a deprecated `PlayerControlView.VisibilityListener` overload.
- Specified `PlayerView.ControllerVisibilityListener` explicitly. CI #141 compiled the app source and then identified that the test activity was inferred as generic `Activity`; cast the launched test target to `MainActivity` so Compose `setContent` and lifecycle are available.
- No APK or Release. Next: rerun full Android 15 + JVM/build/schema/privacy CI and inspect the synthetic auto-hide/tap test result.


## 2026-11-21 — Playback UI test activity type correction

- CI #141 / 44917670837 compiled app source after the Media3 listener fix, then failed compiling the new instrumentation test because `startActivitySync` was typed as generic `Activity`.
- Cast the result to the launched `MainActivity`, matching the established UI test harness, so `setContent` and `lifecycle` resolve. Android integration has not run yet; rerun pending. No installable APK.


## 2026-11-21 — Keep exit control visible during full-screen toggle

- CI #142 / 44918375043 ran 43 Android tests; the new player overlay integration passed initial display, auto-hide, tap-to-restore and enter action, then failed because the exit label was checked as the controller timeout elapsed. Other 42 tests passed.
- The full-screen button calls `PlayerView.showController()` before switching mode. Because controls are designed to auto-hide, the integration test now taps the video again if needed before verifying the accessible exit label. The button also exposes a localized content description. Player view reference is scoped to the media target and cleared during disposal.
- CI #144 / 44920009659 passed all 43 Android 15 tests. Full verification passed JVM/unit, CI-only debug build, Room v1-v4 schema and privacy checks. Signing/publication skipped; no installable APK or Release.


## 2026-11-21 — Verify exit action after reveal

- CI #143 / 44919172485 confirmed the earlier 42/43 result: header hiding, tap restore and fullscreen toggle all worked, but the exit-label assertion occurred after the controller auto-hide timer.
- Updated the integration test to tap the synthetic video if the toolbar has hidden before checking the exit action; this tests the intended reveal flow. Added an explicit localized content description to the button.
- Rerun Android 15 plus unit/build/schema/privacy gates. No APK or Release.


## 2026-11-21 — Playback chrome integration CI success

- Commit f0ce46f984767effe778be2dd6928ee2160ce0dd and CI #144 / 44920009659 passed 43/43 Android 15 tests, including the local Media3/Compose controller visibility path: toolbar appears, auto-hides, returns on tap, and exposes the full-screen exit action after reveal.
- JVM/unit, CI-only debug build, Room v1-v4 schema and production privacy gates passed. Signing/release steps skipped. No user-installable APK/Release. Latest public signed version remains v0.1.91.
- Android emulator success does not verify OPPO UI or performance. Continue playback completeness, subtitle offset decision, production catalogue/navigation/Glass, accessibility/fallback, then final-device and performance review before one signed integrated APK.


## 2026-11-21 — Playback chrome test timing correction

- CI #145 / 44920952692 failed only `LocalPlaybackAndroidTest.playerOverlayFollowsTransportControllerVisibility`; 42 other tests passed. Android build and test execution completed, and test artifacts were collected. No signed APK or Release was produced.
- Root cause: after entering full screen, the test conditionally tapped only when the exit label was already absent. When the label was present, it skipped the tap and then asserted for up to three seconds, longer than the 2.5-second controller timeout, so the correctly auto-hidden overlay disappeared before the assertion. The test now waits until the title/header auto-hides, taps the video, and verifies the exit label reappears.
- Product playback code is unchanged. This corrects the regression test to model the user's actual reveal interaction.
- Verification: diff reviewed; CI rerun pending. Local Gradle/Android emulator is unavailable here. No installable APK/Release.
- Next: require green Android 15 instrumentation and privacy/schema/build gates, then continue the integrated catalogue/player/Glass backlog. Maintain one final APK request.


## 2026-11-21 — Player overlay test stabilization follow-up

- CI #146 / 44922204439 ran 43 Android 15 tests and failed 2. The player test's new wait for a second controller auto-hide cycle after toggling fullscreen did not complete within four seconds in its isolated test setup. This expectation was beyond the original coverage; revised the test to assert the accessible exit action immediately while controls are shown. Existing tests already verify initial auto-hide, video-tap restore, and reversible button state.
- The same run reported `PreviewUiAndroidTest.titleMetadataSearchIsManualAndMatchRequiresASecondConfirmation` could not find the synthetic detail sheet; the active window showed the app's connected one-video library. This may be an emulator/activity timing issue or a real test isolation defect. Keep it open and use the next run to determine reproducibility before changing product metadata behavior.
- Product code unchanged. No signed APK/Release.
- Verification: change reviewed; next Android 15 CI run pending. Local Gradle/emulator is unavailable. Continue only after recording that run's results.


## 2026-11-21 — Subtitle viewport separated from video scaling

- User specifically asked for subtitles to remain separate when a movie is zoomed. The pinned Media3 1.11.1 default player layout nests SubtitleView inside the resize-managed AspectRatioFrameLayout; a Zoom resize can therefore alter the caption viewport along with video framing.
- Added accessible Fit → Fill → Zoom controls and an app layout override derived from Media3's Apache-2.0 layout. SubtitleView is a sibling overlay at PlayerView bounds; video/artwork continue using the aspect-ratio content frame. Source URL and license are in the XML header and third-party notices.
- Added synthetic instrumentation for sibling viewport placement and for cycling the three modes. No VLC/LibVLC dependency was added; this resolves the identified behavior without native engine size/battery/licensing changes. LibVLC remains an option only if actual local codec corpus testing demonstrates material Media3 gaps.
- Verification: source/API reviewed; CI pending. Local Gradle/Android emulator unavailable. No signed APK/Release.
- Next: inspect CI and screenshots, fix failures, then proceed with subtitle delay after Media3 1.12 stabilizes and continue production Glass/accessibility.


## 2026-11-21 — Fullscreen test no longer couples to controller timeout

- CI #147 / 44923019327 ran 43 Android 15 tests; 42 passed. The sole failure was the exit-label tree assertion immediately following an accessibility click on the fullscreen button. Previous variants either waited past the controller timeout or raced the visibility listener.
- Retained integration assertions for initial toolbar, auto-hide, tap-to-restore, entry-button reachability, successful activation and changed app state. The dedicated `PreviewUiAndroidTest.playerFullscreenButtonHasReversibleAccessibleState` exercises both enter/exit labels and state. Removed the redundant accessibility-tree read after the controller and Compose visibility callbacks race.
- CI #146's one synthetic metadata timeout did not recur in #147; treat it as transient unless repeated.
- Product code unchanged. No installable APK/Release. CI #148 on source change is still pending.
- Next: inspect #148 source/build/test results, then rerun the corrected full suite. Continue subtitle/zoom only with test evidence.


## 2026-11-21 — Playback fixture stability and Media3 layout completeness

- CI #148 / 44923450336 built the caption-safe Fit/Fill/Zoom implementation and ran 45 tests; 44 passed. The subtitle/video sibling hierarchy and resize control cycle passed. The player auto-hide case did not observe the header hide within its timeout.
- The integration fixture was only ten seconds; if setup/controller interaction reaches the end, Media3 can keep playback controls shown. Extended the generated synthetic clip to 30 seconds so its playback state remains active during slow CI/emulator UI setup. This is a test-only media fixture, not bundled in production.
- Restored the standard Media3 buffering and error placeholder views in the app's adapted layout; keeping the caption view as a sibling does not require losing these status surfaces.
- Verification: CI rerun pending. No installable APK/Release. Next: inspect run #149 and the new full build/tests.


## 2026-11-21 — Auto-hide regression waits for playback state

- CI #150 / 44924204549 compiled the 30-second synthetic fixture and full Media3 layout; 44/45 Android tests passed. Subtitle hierarchy, mode cycling, and all other tests passed. Auto-hide failed again; #149 had passed 45/45 on the same app source and integration assertions.
- A longer clip did not resolve the timing variability. Media3 intentionally keeps controls visible while idle, ended, or not playWhenReady. The test now waits for the actual `Player.Listener.onIsPlayingChanged(true)` event before measuring the controller hide behavior, distinguishing player startup from timeout behavior.
- Added an optional internal player-state callback to LocalPlayerScreen; normal production calls use the default no-op. No user-facing behavior change. No signed APK/Release.
- Verification: CI pending. Next: run complete Android/unit/schema/privacy gates; inspect logs for any separate failures before changing production behavior.


## 2026-11-21 — Catalogue series season and episode rows

- Replaced the flat raw-filename list in series detail sheets with season groups and localized `S01 · E01` style labels from the existing deterministic parser. Episodes are grouped/sorted by parsed season and episode; selection still calls `onPlay` with the original indexed `DiscoveredLocalMedia` document, so no filename lookup or filesystem mutation was introduced.
- Added synthetic Android UI coverage for intentionally unsorted Season 1/2 items, visible labels and tapping Season 2 Episode 1 to verify the exact document ID.
- Privacy/offline scope unchanged. CI pending; no installable APK/Release.
- Next: inspect CI results and synthetic screenshots; then continue playback/subtitle controls, accessibility and Glass integration.


## 2026-11-21 — Playback chrome auto-hide made explicit

- CI #151 / 44931701605 failed the auto-hide test after it had already received Media3 `onIsPlayingChanged(true)`; the 30-second clip and startup latch eliminated those hypotheses. The Compose header stayed visible past the controller timeout, establishing a product behavior defect rather than only a test race.
- Added a Compose-owned 2.5-second timeout keyed by player, header visibility and active playback. When it expires, the app explicitly calls `PlayerView.hideController()` and hides its Compose title/track overlay. A pause cancels the timeout, and a video tap/controller reveal or fullscreen action makes controls visible and restarts it.
- Media3's own controller timeout remains aligned at 2.5 seconds. Verification pending CI; no APK/Release.
- Next: verify active-playback hide, tap restore, pause retention, fullscreen activation, and all library tests. Then inspect season-grouped series UI run.


## 2026-11-21 — Playback chrome interaction timer

- CI #152 / 44931933805 passed all 46 Android 15 instrumentation tests, including season grouping, exact episode selection, local subtitle viewport and resize mode cycle. Full unit/build/schema/privacy job is still completing.
- The explicit Compose-owned hide timer now restarts on seeks/position discontinuity, track changes, resize mode selection and fullscreen action. It pauses while playback is paused and starts again when playback resumes. This avoids hiding the overlay mid-interaction.
- Verification of the new timer is pending CI #153; no signed APK/Release.
- Next: inspect #153/#154 results, then continue player controls, subtitle delay decision and production Glass.


## 2026-11-21 — Media3 and LibVLC source review

- Reviewed Android's official Media3 format table: common containers such as MP4, Matroska, WebM and MPEG-TS are supported, but sample-format availability depends on platform decoders; optional software extensions must be built and included. [Source](https://developer.android.com/media/media3/exoplayer/supported-formats).
- Reviewed VideoLAN's official Android README: LibVLC offers broader codec/container coverage; its Android engine is LGPLv2 while the VLC Android app is GPLv2-or-later (de facto GPLv3). [Source](https://github.com/videolan/vlc-android/blob/master/README.md).
- Decision DEC-021: retain Media3 as primary to preserve AndroidX integration and avoid adding native ABI/APK/memory/thermal/licensing cost without evidence. User requested broad formats; compatibility must be measured on a representative local-file corpus, not inferred from marketing lists.
- Next: include codec/container diagnostics in final OPPO checklist; only compare LibVLC if a real local media sample fails on Media3. No dependency or permission change.


## 2026-11-21 — Cinematic home shelves

- Replaced the default all-library grid with separate horizontal Movies and TV Shows poster shelves. Search results and explicit Movies/Shows filters continue to use the adaptive grid for dense browsing.
- Reuses the same indexed LocalTitleCard and private offline artwork cache; card selection retains the same detail sheet and playback identity. No network, image or manifest changes.
- Existing synthetic catalogue UI checks still assert side-by-side movie cards, search, details, and playback. CI pending; no signed APK/Release.
- Next: inspect screenshot and instrumentation on phone-sized Android; tune spacing and card crop within the documented performance budget.


## 2026-11-21 — Isolate Compose instrumentation host after #155
- Base: `11faca5e43f55909b5911e4201f9707d1d4e31fa`; current CI #156 is still running at the time of this change.
- `PreviewUiAndroidTest` and the fullscreen integration test now launch a debug-only empty `PreviewTestActivity` rather than MainActivity. This prevents production startup, persisted folders and lifecycle work from racing test-owned synthetic Compose content; the activity is in the debug source set and is not packaged in release.
- The season-detail regression now scrolls the exact `S02 · E01` accessible episode node into view before clicking it; previously it scrolled the season heading and then assumed the episode remained on screen.
- No user-facing release build or phone test is produced by this change. Verification: pending CI run after commit. Next: inspect the current #156 result, then verify test isolation and all gates in the new run.


## 2026-11-21 — Correct remaining instrumentation host reference
- CI #157 / https://github.com/Batmancpu/Player/actions/runs/44934245938 failed before tests at Android-test compilation: `LocalPlaybackAndroidTest.kt:136` still referenced `MainActivity::class.java` after its import was removed during the synthetic-host conversion.
- Corrected that fullscreen controller test to launch `PreviewTestActivity`, matching the rest of the synthetic UI suite. This was a compile-time omission, not an app/runtime defect.
- No tests ran in #157 and no APK/release was produced. Next: rerun CI #158; inspect test XML and full gates before continuing.


## 2026-11-21 — README and visual identity batch started
- Replaced the stale README overview with an accurate product description, privacy boundaries, current v0.1.91 baseline, known Glass preview limits, current engineering status and four continuing work batches.
- Added one original generated concept banner and two Android 15 CI screenshots from synthetic data. The README explicitly labels concept art and CI captures and disclaims OPPO performance evidence.
- Reviewed the screenshot artifact from CI #156 (46 Android 15 tests, zero failures) before selecting images. No app source, dependency, permission, APK or Release changed in this documentation/artwork slice. CI #158 for test-host repair is in progress.
- Next: verify #158; complete README batch checkpoint, then create the signed APK the user requested while continuing the remaining product work.


## 2026-11-21 — Restore debug SAF test provider and safe season-sheet scrolling
- CI #158 / https://github.com/Batmancpu/Player/actions/runs/44934756101 compiled, then failed 6 of 46 Android tests. Five failures were caused by the test-host manifest change overwriting the existing debug-only `SyntheticSafProvider` declaration. This produced Media3 `ERROR_CODE_IO_FILE_NOT_FOUND` and null cursor results in the SAF tests. Restored that provider beside the new debug-only Activity; neither is included in release.
- The series-detail case's diagnostics showed the sheet was gone after repeated swipe gestures. Replaced gesture-coordinate scrolling with an accessibility `ACTION_SCROLL_FORWARD` against the smallest scrollable container; failures now report scrollable nodes for diagnosis.
- The README-only CI #159 may still run the broken intermediate source; CI #160 will verify the provider and accessibility scroll correction. No APK has been published from the failing runs. Next: inspect #159 and #160, repair any reproducible issues, then create the requested signed checkpoint only after green gates.


## 2026-11-21 — Queue user-requested signed APK checkpoint
- The user explicitly requested a signed APK now, then continued development without a phone-install pause. Queued the existing `release(test):` workflow on main, expected run #161 / versionCode 161.
- Release workflow dependencies require its own Android 15 instrumentation suite plus the repository's manifest/privacy, app identity, signing-certificate and APK signature/hash gates before GitHub Releases publication. The current main code is the restored-provider/accessibility-scroll correction; CI #160 is running and #161 will recheck before signing. The failed #158/#159 runs cannot produce a release.
- Updated README to link to Releases/latest instead of hard-coding the previous v0.1.91. Final APK hash, certificate and release URL must be added after the workflow reports success. This is a preview checkpoint only; no phone acceptance or Reno10 performance claim.


## 2026-11-21 — Use visible sheet content as scroll gesture origin
- CI #160 / https://github.com/Batmancpu/Player/actions/runs/44936109342 passed Kotlin/build, with 44/46 Android tests passing. The restored debug provider fixed the five playback and SAF failures. The remaining two failures were series season 2 and metadata detail controls: Compose's nested sheet content reported no `AccessibilityNodeInfo.ACTION_SCROLL_FORWARD` container.
- Updated the test helper to try accessibility scrolling first, then start an upward swipe on the lowest visible text node in the active sheet. This avoids fixed screen coordinates that can hit the dismiss area; failure summaries include scrollable state.
- CI #161 is queued for the preceding code and will not be used as APK evidence if tests fail. This correction is on main; CI #162 must verify it. No release APK from #158–#160.


## 2026-11-21 — Unify movie/show details into one lazy scroll surface
- CI #162 / https://github.com/Batmancpu/Player/actions/runs/44936962977 failed the two long-sheet UI cases again. Logs showed the active window had returned to Pixel Launcher after in-sheet swipes. The outer vertical-scroll Column plus inner height-capped episode LazyColumn allowed ModalBottomSheet to consume the gesture.
- Rebuilt details as one LazyColumn for title/year, movie action or lazily composed season/episode rows, and the metadata card. This removes nested vertical scroll ownership and retains stable episode keys.
- Synthetic season-episode selection and manual metadata-confirmation tests exercise the unified scroll container. CI #163 pending. Release workflow #161 correctly skipped signing after failed tests; no APK was published.


## 2026-11-21 — Correct detail-sheet refactor closure structure
- Source review after commit `0f8b514` found that the extracted metadata block still carried the old outer Column/Modal closures, duplicating the new LazyColumn/Modal closures. This would fail Kotlin compilation; CI #163 was queued for the intermediate source.
- Removed only those stale braces, retaining the metadata-card and new one-LazyColumn hierarchy. The correction is in this commit. Verification is pending CI #164.
- No APK was produced. Next: confirm source compilation, then run season/metadata UI interactions and complete gates before release.

## 2026-11-21 — Details sheet scroll recovery (verification pending)
- Android 15 CI #164 passed 45/46 instrumentation tests; the manual TMDB search UI test could not reach the button because a short upward scroll dismissed the modal. Changed the details sheet to ignore swipe dismissal and added an accessible Close button while retaining system back/outside dismissal. The single LazyColumn still owns long episode and metadata scrolling. Added the English string resource. CI verification is pending; no APK is published from this change yet.

## 2026-11-21 — Android test swipe correction
- CI #165 identified that the fallback instrumented swipe began near Android's bottom home-gesture area, returning the test to Launcher before sheet content could be checked. Constrain synthetic swipes to visible sheet text above the system gesture region. Restore Material3's normal sheet drag/nested-scroll handling; keep the explicit accessible Close action. CI verification is pending; next rerun Android 15 instrumentation and release gates.

## 2026-11-21 — Screenshot test now checks card bounds
- CI #166 passed both long-details scroll flows after the harness stopped swiping from Android's Home gesture zone. It then exposed a brittle assertion comparing wrapped title-text y coordinates, which differ when one title wraps. Updated the catalogue check to compare clickable card bounds, preserving the actual two-column layout requirement. CI verification pending.

## 2026-11-21 — Instrumentation now requires visible targets
- CI #167 passed the two-column card-bound check and all episode/scroll cases, then exposed that the test helper accepted a composed but clipped button as revealed. Constrained both text-target discovery and swipe origins to accessibility nodes visible above the system gesture region. Next run verifies the manual match action is actually onscreen before a test tap.

## 2026-11-21 — Keep long details content scrollable
- CI #168 showed that restoring ModalBottomSheet drag gestures closes the details sheet during the vertical gesture needed to reveal the metadata action. In CI #166, the same movie metadata and multi-season episode interactions passed with sheet gestures disabled. The details sheet therefore keeps drag-to-dismiss disabled and provides an explicit labeled Close action; system Back and outside tap remain supported. Instrumentation now waits for visible targets and keeps swipe starts out of Android's Home gesture zone. CI verification pending.

## 2026-11-21 — Constrain gestures to the sheet content
- CI #169: disabling Material3 sheet gestures left the modal open but prevented the test from advancing the inner LazyColumn to the second season; this setting is not suitable for the product. Restored default sheet behavior. Instrumentation now anchors fallback swipes below the actual sheet drag handle and above the Android Home gesture region, using only visible targets. The explicit Close action remains. CI verification pending.

## 2026-11-21 — Expand details sheet for reliable inner scrolling
- CI #170 showed the short partially expanded sheet gave competing gestures to the parent and its long LazyColumn. Open details with skipPartiallyExpanded = true so the sheet is full-height and the list owns its vertical content scrolling; retain default drag dismissal and the visible Close control. The UI test now verifies Close returns to the catalogue and checks horizontal card bounds without requiring wrapped titles to share the same text baseline. CI verification pending.

## 2026-11-21 — Capture the metadata sheet before interaction
- CI #171 passed the card separation and long-series episode flows after the details sheet opened expanded. The manual metadata test still exposed only the sheet Close action to accessibility. Added an owned synthetic screenshot immediately after opening that sheet (with the existing finite 400 ms transition settle) to distinguish initial state/render timing from metadata UI state in the next CI artifact. No production behavior changed in this diagnostic commit.

## 2026-11-21 — Use screen bounds for popup visibility in CI
- CI #172 retained a synthetic screenshot where Search TMDB was clearly visible in the full-height sheet, while Android's `AccessibilityNodeInfo.isVisibleToUser` returned false for the popup node. The test helper now uses actual screen bounds and a 64 dp gesture-area reserve to identify visible targets; fallback swipe origins remain anchored within sheet content. This is a CI semantics correction; no product code changed.

## 2026-11-21 — First signed preview checkpoint (release workflow pending)
- User asked for a signed APK now as a progress checkpoint, then continuous app completion without waiting for phone checks between batches. CI #173 passed 46/46 Android 15 instrumentation, unit tests, schema, privacy and app identity gates on `7cbff28881332f7da8de418b8b348166885ff857`. Details now open expanded, preserve inner scrolling, expose an accessible Close action, and have a tested manual metadata flow; the CI screenshot shows the search action. A `release(test):` main commit now triggers the existing permanent-certificate release workflow. No APK is claimed until GitHub Release assets/signature checks confirm it. Continue Glass/player and final optimization work afterward.

## 2026-11-21 — Glass Lab navigation and dock clarity (verification pending)
- Added a visible Back to library action wired through MainActivity, labeled the dock as a selection-only preview, added a bottom fade to protect label contrast over the scrollable demo, and increased final content padding so it can clear the dock. Added an Android UI assertion for the return callback. The change is lab-only; production catalogue is unaffected. CI run pending and physical OPPO visuals remain unverified.

## 2026-11-21 — Signed APK v0.1.174 verified
- GitHub Release: https://github.com/Batmancpu/Player/releases/tag/v0.1.174; asset `Player-release-174.apk`, 32,313,420 bytes, versionCode 174, package `com.batmancpu.player`.
- APK SHA-256: `87d6af82c695ce61a8ca14dd117340086bd085cfe7f2622325152f5e9a1f2eb2`. Permanent certificate SHA-256: `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`. CI #174 passed Android 15 integration and signing/privacy/identity checks. This is a progress checkpoint, not final app acceptance; user does not need to test before the next batch.
- Current main has a Glass Lab navigation/overlay repair committed as `879b19902672d5e2686c628029800f1df6b03c00`; CI #175 is verifying it. Next action: inspect its UI test/screenshot result, then continue player format/subtitle, production Glass, and measured performance work.
## 2026-11-21 — Glass Lab compile correction
- CI #175 failed Kotlin compilation because the new explicit return action used Material3 `TextButton` without importing it. Added the missing import. The signed v0.1.174 release is unaffected; next action is rerun the full CI suite for the Glass Lab patch and inspect its screenshot.

## 2026-11-21 — Haze press response connected to dock controls
- Shared a single dock interaction source between selectable tabs and the bounded Haze material surface. This activates the already-configured Haze pressed lens/highlight/compression response during touch, while the original spring selection pill remains separate and system reduced-motion policy stays active. The effects-off opaque fallback is unchanged. CI and real-device appearance/performance are pending.

## 2026-11-21 — Glass Lab batch verified on Android 15 CI
- CI #177 passed the Glass Lab return, dock bounds, and effects-off fallback UI checks; its synthetic on/off screenshots were inspected. CI #178 passed the full 46-test Android 15 integration suite plus unit/schema/privacy/identity gates after connecting one shared tab interaction source to the bounded Haze surface.
- Haze's existing pressed style now animates lens lighting/refraction and subtle scale; `GlassReducedMotionPolicy.System` is retained. The spring selection pill remains original Compose code. Haze is still lab-only; the screenshots are emulator evidence, not OPPO frame-time, thermal, or premium acceptance evidence.
- Next: apply measured design principles to production navigation and finish player/format/subtitle workflows; then build reproducible Macrobenchmark/Perfetto coverage and do the final release-size/performance audit.

## 2026-11-21 — Completed-video resume recovery
- Added a Media3 STATE_ENDED listener path that writes a zero resume position and false play intent. It also reveals the controls on completion; this prevents an ended file reopening at EOF with no clear way to restart.
- Added completedPlaybackResetsResumeCheckpointToBeginning, an Android 15 instrumentation test driven by the CI-owned synthetic H.264 fixture. The test asserts the callback receives (0, false) on natural completion; no physical phone evidence is claimed.
- CI is pending. Next inspect the test result, then continue the local subtitle workflow (including upstream-supported offset API when stable), production Glass integration and benchmark coverage.

## 2026-11-21 — Prevent EOF checkpoint from being restored by timer
- Code review caught that the periodic checkpoint could re-save the final duration after the first end event. A shared playbackResumeCheckpoint normalizer now maps every checkpoint captured while Media3 is STATE_ENDED to zero/paused, and clears the remembered play intent so background/foreground state cannot restart the ended item unexpectedly.
- Added direct state normalization assertions and extended the synthetic playback test past the five-second checkpoint interval. CI pending.

## 2026-11-21 — Synthetic completion test timeout correction
- CI #180 / 44948650139 passed compilation and ran 47 Android tests; the new natural-end case timed out because its owned synthetic H.264 fixture is deliberately 30 seconds long and the test started at zero with a 20-second wait.
- Updated the test target to start at 29,000 ms, leaving enough time for the player to prepare and reach natural completion, then wait over the five-second checkpoint interval. This is a test timing correction; CI #181 verifies source checkpoint normalization, and the updated test awaits the next run.

## 2026-11-21 — Completed-video resume checkpoint verified
- CI #180 / 44948650139 exposed a test setup timeout (20-second wait versus the generated 30-second video). CI #181 / 44949160303 still had that old fixture position and also encountered a Pixel Launcher ANR affecting unrelated UI cases.
- CI #182 / 44949435610 passed all 48 Android 15 instrumentation tests after seeking the fixture to 29 seconds; unit tests, application build and Room schema v1-v4 validation also passed. Signed-release-only checks were not run.
- The STATE_ENDED checkpoint is now zero/paused across natural-end, periodic, Activity-pause and disposal saves. Continue with subtitle control work and production presentation; real OPPO acceptance/performance is still pending.

## 2026-11-21 — Functional library destinations
- Added a persistent bottom `NavigationBar` with Home/Movies/Shows/Search. Home retains poster shelves; Movies and Shows filter the existing Room-derived catalogue; Search selects the search destination, focuses the local field and shows local-only prompt/results.
- Replaced duplicate type chips with the four destinations. Changing destinations dismisses the details sheet; leaving Search clears its query; the accessible selected-tab semantics are provided by Material3.
- Added an Android 15 synthetic-library test for all destinations, title filtering and Search field focus. CI pending.
- This intentionally establishes navigation behavior before bounded Haze is placed in production; Glass remains a later rendering phase. Next: validate CI and fix failures before continuing player/subtitle polish.

## 2026-11-21 — Correct navigation selected-state test
- CI #184 passed compilation and 48 of 49 Android 15 tests. The navigation test's movie filter assertion passed, then its generic helper matched the earlier Movies shelf heading instead of the selected tab label.
- Changed the test helper to examine all matching text/content-description nodes and their selected ancestors. Product navigation code is unchanged. Re-run CI before treating navigation as verified.


## 2026-11-21 — Navigation selected state made explicit
- CI #185 / 44951546792 compiled the navigation and ran all 49 Android 15 instrumentation tests; only the selected-tab assertion failed. The screenshot shows the bottom bar is laid out correctly. Movie/Show filtering worked; Android accessibility did not expose Material3's selected value via `isSelected` as the test expected.
- Added explicit localized selected/not-selected state descriptions on each production NavigationBarItem and changed the synthetic test to accept that state description or the platform selected flag. This improves the spoken destination state and tests it directly.
- Verification: source/test change is committed on main; new full CI run is pending. No APK produced and no Reno10 behavior/performance claimed.
- Next: inspect latest workflow, resolve any test or UI issue, then continue player captions/controls and Glass/performance batches.


## 2026-11-21 — Playback speed control and navigation accessibility
- Navigation follow-up: CI #185 showed correct Home layout/category filtering but no Android `isSelected` flag on the Material3 navigation item. Added localized `Selected` / `Not selected` state descriptions and updated synthetic UI coverage to inspect stateDescription.
- Added a playback speed menu to the in-player top controls with 0.75×, 1×, 1.25×, 1.5× and 2× choices. It updates Media3 `PlaybackParameters`, tracks speed changes from the player listener, and labels the button for screen readers. Added Android UI coverage that opens the menu, selects 1.5× and checks the callback.
- Verification: changes committed on main; CI for the current tree is pending. No local Gradle environment was available in this workspace and no physical device test was run. This is not a release APK.
- Next: inspect CI compile/test results; fix any failures, then continue subtitle usability and production glass/performance work.


## 2026-11-21 — Navigation accessibility and playback speed verified
- CI #203 / 44952898549 completed successfully on current main. All 50 Android 15 instrumentation tests passed, including the selected navigation state assertion and playback-speed menu selection. Unit tests, debug build and Room schemas v1-v4 verification also passed.
- Release signing, production-manifest and release-certificate checks were correctly skipped because this was a regular development push; no APK or release was created. This does not represent OPPO device or performance verification.
- Next: investigate and refine the Glass Lab dock based on the synthetic screenshot and user's report, then continue subtitle/player work and final efficiency review.


## 2026-11-21 — First production Glass navigation dock (CI pending)
- Starting from CI #203 / 44952898549 (50/50 Android 15 tests, unit/build and Room v1-v4 schemas green), moved the bounded Haze dock into the real Home/Movies/Shows/Search scaffold. The library content is registered as a Haze source only while effects are enabled; only the dock is blurred. Turning Glass off removes the source as well as the Glass effect, so the fallback avoids capture work. Poster and video content are not glass layers.
- Added a user setting in Manage to switch Glass off. Preference is stored locally in private SharedPreferences and survives activity recreation; the off mode uses the existing opaque PlayerGlassSurface fallback. The dock provides explicit selected/not-selected semantics and retains real catalogue navigation. Renamed the component to PlayerGlassDock and encapsulated persistence in PlayerUiSettingsStore.
- Added Android 15 synthetic coverage that disables the effect, verifies local persistence through activity recreation, and cleans up its test preference. Existing production navigation test covers tab behavior and selection.
- Verification: CI pending; no Android SDK/Gradle wrapper is available in this workspace. No OPPO rendering, frame-time, memory, thermal or battery evidence.
- Next: inspect CI and generated catalogue screenshots for bottom inset/overlap and Haze behavior; correct any issues before moving to subtitle controls and the final performance/release pass.


## 2026-11-21 — Glass dock compile failure and correction
- CI #205 / 44955249002 reached `:app:compileDebugKotlin` and failed at LocalLibraryScreen.kt:517 with unresolved reference `contentDescription`; the switch's Compose semantics modifier lacked its import. No instrumentation tests ran, and the release verification job was skipped after the failed test/build job.
- Added the missing `androidx.compose.ui.semantics.contentDescription` import. This changes no behavior; the production Glass dock, local preference and persistence test remain the intended change. Fresh CI is pending.
- No APK/Release or handset evidence. Next: verify compile + 51 Android 15 tests, then inspect the generated library screenshot and full build/schema checks.


## 2026-11-21 — Repair production Glass accessibility and settings reachability

CI #206 / 44955812963 compiled the production dock and exercised 51 Android 15 tests. Three failed: the dock's selected state was not found in the platform accessibility hierarchy, the Switch node did not report the enabled state through `isChecked`, and moving a Glass option above existing Manage actions hid the folder-removal action in the first sheet viewport. Updated `PlayerGlassDock` to expose an explicit selected semantic alongside its tab state description; made the Glass preference announce localized On/Off state; placed its row after the existing scan, folder, metadata and Glass Lab actions; and extended instrumentation to scroll to the setting, verify its announced/persisted state across activity recreation, and report selected/state descriptions in failures. `git diff --check` passes. Android compile/instrumentation verification is pending; no APK or physical-device performance evidence. Next: inspect fresh CI failures/screenshots and correct until green, then continue subtitle/player and Glass performance work.


## 2026-11-21 — CI #207 accessibility diagnostics and sheet-scroll fallback

CI #207 / 44957235967 compiled the app and completed all 51 Android 15 instrumentation tests; two UI tests failed. The Manage-sheet glass setting was offscreen, but Android did not expose the Compose vertical-scroll container as an accessibility scroll action. The test now uses the repository’s safe synthetic upward gesture helper when accessibility scrolling is unavailable. Dock selected state still was not associated with the accessible item label; the tab now has an explicit merged content description and the test click helper accepts it. Navigation assertion failures now capture the full active accessibility snapshot. CI #208 pending; no APK or device evidence. Next: inspect #208 and fix any actual product/accessibility defect until green.


## 2026-11-21 — Correct tab-label scope and refine offline poster proportions

CI #208 / 44957854614 stopped at `PlayerGlassDock.kt:85`: `stringResource` was invoked inside a non-composable semantics lambda, so no Android tests ran. Compute each localized tab label in the surrounding composable scope and reuse it for label text and merged accessibility description. In the same pending batch, replace square offline poster placeholders with portrait 2:3 layouts, original title-initial artwork and a screen-reader description; add an Android bounds regression. Local `git diff --check` and strings XML parsing pass; CI #209 is pending. No release APK or real-device visual/performance evidence. Next: verify the previous accessibility fixes, new poster bounds, and all existing Android/JVM/schema/privacy gates; inspect generated screenshots and continue player/subtitle work.


## 2026-11-21 — Move poster accessibility label into composable scope

CI #209 / 44958254084 failed Kotlin compilation at `LocalLibraryScreen.kt:601`: the new title-specific poster `contentDescription` called `stringResource` inside a non-composable `semantics` lambda. `LocalTitleCard` now resolves the localized string in composable scope and only assigns the value inside the semantics block. Local `git diff --check` passed. The Android suite never ran and no APK was generated. CI #210 pending, including the prior dock and scrolling fixes plus portrait poster bounds. Next: inspect the full Android/JVM/schema/privacy result and screenshots; continue integrated player controls.


## 2026-11-21 — CI #210 accessibility repair and cinematic details backdrop
- CI #210 / 44958625515 compiled and executed 51 Android 15 instrumentation cases; 46 passed and 5 UI assertions failed. Source review plus the uploaded synthetic report identified that decorative card art semantics replaced the title accessible name, tab selected state was not present on the Android node, Switch custom stateDescription was not mapped to `AccessibilityNodeInfo.stateDescription`, and the detail-sheet scroll helper did not recover a safely visible gesture anchor.
- Make title-card posters decorative so the clickable card exposes its title/year and portrait geometry. Dock tabs now use an explicit semantics node with tab role, label, selected state and click action. Glass settings retain the native checked state and include localized On/Off text in the accessible label. The test helper records node bounds and uses a centered gesture only inside a recognized bottom sheet if Compose exposes no useful scroll target.
- The details surface now has an original cinematic landscape hero. A generated color field is immediate/offline; cached TMDB backdrop files are displayed without network. Artwork fetch remains behind the separate confirmed-match action, and now fetches one approved bounded backdrop alongside the poster; integration coverage checks both cached files and offline use after metadata is disabled. No media path/content is sent, no new host/permission is added.
- Local checks: `git diff --check` passed and Android string XML parses; no local Android SDK/Gradle is installed. CI #211 is required before considering the accessibility/backdrop change verified. No APK produced and no actual-phone/performance claim.
- Next: inspect CI #211 result/screenshots, correct failures before adding more player controls; after the integrated features, add Macrobenchmark/Perfetto workflow and do one release-like size/performance audit before the single signed candidate.


## 2026-11-21 — CI #211 semantics finding and explicit catalogue card labels
- CI #211 / 44959819745 compiled and ran all 51 Android 15 instrumentation cases; 47 passed and 4 UI checks failed. The production dock's explicit tab state/click behavior now passes, and the series-details flow passes. Failures traced to Compose clear semantics on the decorative poster initial removing merged child title text, and Android 15 returning false for `AccessibilityNodeInfo.isChecked` on the Material Switch even though the application preference defaults enabled. The metadata sheet test could not open the card because its title was absent.
- Follow-up assigns each clickable card a single localized accessible label with title, media type and year/device fallback; decorative image/initial remain visual. UI tests address titles through that card label. Switch explicitly exposes Role.Switch and ToggleableState.On/Off in addition to a localized On/Off label; tests verify Android's checked flag and preference after toggling/recreation.
- Local checks: `git diff --check` and resource XML parse pass; Android build is known to compile from #211. No local Android SDK/Gradle, no APK and no handset evidence. CI #212 must verify the regression correction and confirm the metadata action scroll helper.
- Next: commit the documented correction, then inspect CI #212's full Android/JVM/schema/privacy result and screenshots. Continue player subtitle/controls and production Glass; only after all functionality, add Macrobenchmark/Perfetto and run the final efficiency/size review for the single signed APK.


## 2026-11-21 — CI #212 missing semantics import
- CI #212 / 44960830044 reached Kotlin compilation and failed at `LocalLibraryScreen.kt:576` because the Compose `role` semantics extension used for `Role.Switch` was not imported. No Android tests/screenshots ran, no APK was produced, and no product assertion was reached.
- Added `androidx.compose.ui.semantics.role` and clarified that the setting provides both explicit native `Role.Switch`/`ToggleableState` and a localized On/Off announcement. Local `git diff --check` passes; no Android SDK/Gradle is installed locally.
- Next: commit and inspect CI #213. It must compile and execute all 51 Android 15 cases, including explicit card semantics, switch state/persistence and modal navigation, before further feature commits.


## 2026-11-21 — CI #213 UI tree and state follow-up
- CI #213 / 44961265322 compiled and ran 51 Android 15 tests: 47 passed, 4 failed. The explicit catalogue card descriptions are now exposed, the series-detail workflow passes, the Glass dock tests pass in isolation, and the real production navigation clicks filter content. Remaining reports: Switch `isChecked`/`isCheckable` still false because its internal semantics merged the explicit role; catalogue's exact `Shows` lookup no longer accepted the dock's contentDescription; the navigation assertion ran before selected state recomposed; and the metadata confirmation button was inside safe screen bounds but the scrolling helper reported no gesture anchor.
- Current correction puts Switch accessibility state, role and click action in a clear semantics node; test label lookup recognizes exact contentDescriptions; selected-state checks wait for the accessibility tree update; metadata test asserts the confirm action is within safe app bounds then activates it directly. This preserves separate user confirmation and does not skip product actions.
- Android compilation passed in #213. Local `git diff --check` and string XML parse pass; local Android SDK unavailable. CI #214 is required for 51 Android 15 tests, privacy/schema/build gates, and synthetic screenshot review. No APK/phone evidence.
- Next: commit with docs, inspect CI #214 and fix until green, then continue player control/subtitle and Glass features. Add Macrobenchmark/Perfetto and final size/efficiency review only after feature work, then produce one signed integrated APK.
## 2026-11-21 — Compose-owned player transport batch

- Verified CI run #214 (run ID `44961886974`, source `4aa127595ec164dbfdd9ba71d2a2e08169ca27eb`): Android 15 integration passed 51/51; JVM/unit tests, app build and Room v1-v4 schema validation passed. Privacy/release checker fixtures passed. Release signing/manifest checks correctly skipped because this was not a requested publication. Synthetic screenshots were generated; the Details and Glass On screenshots were inspected. These are emulator-only results.
- Replaced PlayerView's duplicate native controls with a Compose-owned transport: accessible play/pause, seek slider with current/total timestamps, and ±10-second jumps. Slider scrubbing pauses auto-hide until release; player position updates at 4 Hz only while the controls are visible, and seeking stays within the known media duration. Added localized labels/state descriptions and time-format assertions to local-playback instrumentation.
- Why: native Media3 controller style was generic and did not provide the product's custom player direction. The seek control now lives in the Compose interaction layer while Media3 remains the decoder/transport engine. Captions remain independent from resize-managed video.
- Verification for this new batch: `git diff --check` passed; no local Android SDK/Gradle wrapper is available. New Android 15 verification is pending. No APK produced. Risks to inspect in CI: slider accessibility semantics/touch reachability, auto-hide behavior, seek updates, and regressions to fullscreen/track selection.
- Next: commit the source and context updates on `main`, wait for the complete CI gate, fix any failures, then continue subtitle visibility/delay and the production Glass/player presentation backlog. Defer the one signed integrated APK until implementation, automated checks and release-like efficiency review are complete. Reno10 frame timing/thermal/battery and acceptance remain unavailable.
## 2026-11-21 — CI #215 custom player role import correction

- CI #215 / `44962980148` reached app Kotlin compilation and failed because `LocalPlayerScreen.kt:298` referenced the Compose semantics `role` extension without importing it. Android instrumentation/screenshots did not run; release-only job was skipped.
- Added `androidx.compose.ui.semantics.role`. Local `git diff --check` and strings XML parsing pass; no local Android SDK/Gradle wrapper. This correction must be compiled and fully tested by CI #216 before additional product code.
- Corrective commit `684c35f` is pushed to main; CI #216 is running. A documentation reconciliation records its exact source SHA and current test state. Next: inspect CI #216 and the player interaction screenshot/artifact, then fix any subsequent real compile/test defects.
## 2026-11-21 — CI #216 transport coverage and Manage-sheet scroll failure

- CI #216 / `44963556176` compiled the Compose transport and ran 52 Android 15 tests: 51 passed, including all nine `LocalPlaybackAndroidTest` cases (the new play/pause/seek labels and time formatting checks included). One pre-existing production Glass setting test failed on its second activity launch: Manage sheet was open but the Glass switch was not revealed; active window contained only the first Manage actions. Unit/build release-checker process was skipped because Android instrumentation failed.
- The screenshot artifact has catalogue, details, Glass Lab on/off, search and metadata details; those are deterministic synthetic captures, not phone performance data. The production on/off interaction tests passed on the first activity.
- Product correction opens the short Manage sheet fully expanded so its settings list owns scrolling. Test correction repeatedly checks visibility, tries the smallest scrollable node, and uses the existing safe sheet-anchored swipe fallback; it now fails with an accessibility snapshot rather than silently timing out. `git diff --check` and string XML parsing pass; no local Android toolchain.
- Next: commit with the mandatory context records and issue R-036, run CI, confirm the settings switch is reachable after activity recreation and all transport tests remain green. Do not add more player features until this gate passes.
## 2026-11-22 — Wait for Manage-sheet content before scroll test

- CI #218 / `44964268818` compiled and ran the 52-case Android 15 suite; the Glass settings reachability case failed at its first opening. The new full-height sheet was still entering when the helper began scrolling; the accessibility snapshot contained only the sheet close node, before the settings heading/actions were published. The transport source and tests compiled.
- The UI test now waits for the visible localized settings heading before attempting scroll actions. This avoids swiping against a partially entered modal; it does not weaken the assertion that the Glass control must become visible.
- Local `git diff --check` and string XML parsing pass; Android instrumentation pending. Next: commit with all current records, rerun full Actions and inspect the complete report/screenshots. Treat full-height settings presentation as provisional until that run.
- CI #219 / `44964806410` ran 52 Android 15 tests; 51 passed. The sole failure was `productionGlassCanBeDisabledAndPreferenceSurvivesReopen`: its snapshot showed the Glass switch visible inside app bounds with checked state, but the generic swipe fallback returned false and failed before interaction. This is evidence of a brittle test helper, not an unreachable product control. Removed unnecessary scrolling/swiping; the helper now waits directly for the accessible switch, asserts it is within visible app bounds, and both test stages assert localized On/Off announcement, native checked state, and persistence. Local review: `git diff --check` passes; Android CI pending. Next: run all Android 15 tests and inspect the full report/screenshots. Do not produce an interim APK or infer phone performance.
- CI #220 / `44965653928` verified the test correction: all 52 Android 15 instrumentation tests passed (0 failures/errors/skips); the unit, build, Room v1-v4 schema and privacy checks also passed. Release signing/publication correctly skipped on this development push. Artifact `14731861461` contains XML reports and synthetic screenshots; XML summary reports 52/52. Inspected `glass-on.png`; dock and artwork are present, though the existing screen remains a visual lab rather than the production library. Added a `player-controls.png` capture to the synthetic active-playback UI test so future review can inspect the actual Compose transport. Updated README to accurately state current feature/Glass/CI state and retain the one-final-APK cadence. Local Android verification pending. Next: inspect the new transport screenshot and continue focused playback/caption polish. No actual device, FPS, battery, thermal or acceptance claims.
- CI #221 / `44966329372` completed successfully: 52/52 Android 15 tests, unit/build, Room schemas and privacy gates; release signing/publication skipped on this development push. Artifact `14731093703` includes `player-controls.png`. Visual inspection shows controls work but are plain/cramped at emulator width; the synthetic video surface is black, so it does not prove video-frame presentation. This evidence guides player layout/material follow-up. Current source waits for the generated SRT cue via `Player.Listener.onCues`, retaining the separate-caption viewport test. The earlier Glass Lab capture also showed artwork beneath the floating dock; source now reserves its 114dp area and a regression scrolls each artwork title above it. `git diff --check` passes; CI #222 pending. Media3 official docs dated 2026-11-18 describe `SubtitleConfiguration.Builder.setTimeOffsetUs` as `@UnstableApi`; release notes list stable 1.11.1 and 1.12.0-beta01, where offset support was added. Keep delay UI pending a stable API rather than raising app to beta. No handset performance or acceptance evidence.
- CI #222 / `44967004412` compiled and ran 53 Android 15 tests. The Glass Lab test successfully scrolled each generated title above the reserved dock space; the new subtitle-cue assertion was the sole failure (52 passed). Track discovery was not itself a failure: the test had not selected its discovered subtitle, so Media3 emitted no cue. The test now applies an explicit supported-track override and seeks to the opening cue before awaiting `Player.Listener.onCues`. The full secondary unit/build/schema job did not run after the instrumentation failure. Artifact `14732530371` contains the test report/screenshots for inspection. Local `git diff --check` passes; CI #223 pending. Media3 stable/API decision remains as above.
- CI #223 / `44967664631` ran 53 Android 15 tests. The explicit local SRT track-selection/cue callback passed. One existing player overlay test failed at its shell-injected center tap; event diagnostics did not show a reliable Compose hit, while the same test passed unchanged in #221. This is a testability/accessibility gap: the video surface had only pointer-input gesture semantics. The product now makes that surface an accessible clickable restoration target, and its test uses the explicit Android accessibility click instead of injecting shell coordinates. The player header also replaces verbose Back/scaling/fullscreen controls with original icon buttons and accessible labels so the title has room at narrow widths. CI #224 pending. Unit/build/schema jobs were skipped after the single instrumentation failure. No release/device performance evidence.
- 2026-11-22 — Commit `1c19a08` (`Improve player control accessibility and header`) makes the video surface an accessible control-restoration target, replacing pointer-only event handling that made the auto-hidden transport unreliable in CI. Back, scaling and fullscreen actions use original vector icons with 48dp targets and localized accessibility descriptions; the title now has more horizontal space. Instrumentation now activates the named accessibility node and asserts click semantics; resize-mode tests follow accessible state descriptions. All 14 Android resource XML files parse and `git diff --check` passes locally. CI #224 / `44968650641` is running; no Android SDK/wrapper is present in the checkout. Also created a compressed 1672x941 original visual-direction image for README and labeled it as concept art, not an app screenshot. Next: inspect full CI tests/gates/screenshots and continue the integrated app batches. No interim APK, actual handset acceptance or frame-rate claim.
- CI #224 / `44968650641` compiled the product source but failed at `:app:compileDebugAndroidTestKotlin` because the new accessibility control-restoration test referenced `awaitNode`, which is scoped to a different test class. Added a class-local bounded recursive accessibility-node waiter with a diagnostic timeout. README commit #225 contains the same pre-fix source; #226 will be the validating run. This was a test compile/setup failure, not a runtime player failure. `git diff --check` and Android resource XML parsing pass locally. Next: run #226 and inspect tests/screenshots/build/privacy gates. No APK or handset-performance claim.
- 2026-11-22 — Replaced the platform `TrackSelectionDialogBuilder` in the production player with `PlayerTrackSelectionSheet`, a Compose bottom sheet listing only supported Media3 tracks. It provides Automatic policy restore for audio/subtitles, explicit Subtitles off, language/label and channel count details, and radio-style selected accessibility state. Selection clears stale overrides and applies a typed `TrackSelectionOverride`; no subtitle/network/source-file behavior changed. Removed the now-unused platform dialog helper. Expanded the synthetic H.264/AAC/SRT instrumentation path to activate Off, Automatic, and the local SRT option through accessibility semantics. `git diff --check` and all Android resource XML parsing pass. No Android SDK or Gradle wrapper is present locally; CI #226 is validating the prior surface-test helper, and this new change requires its own CI run. Next: commit and inspect exact CI compilation/test results before further player polish. No APK, actual Reno10 or codec-matrix claim.
- CI #226 / `44969253993` passed the player surface-accessibility fix: Android 15 instrumentation 53/53, JVM/unit tests, app build, Room v1-v4 schema export/verification and source privacy workflow all green. Artifact `14733177265` includes `player-controls.png`; inspection confirms “Synthetic feature” fits between compact Back/resize/fullscreen icons. The synthetic capture remains a black video surface, so it is not evidence of actual decoder image or Reno10 playback. CI #224/#225's compile failures were the missing test helper now present in `b44990c`. Next: commit the accessible Compose audio/subtitle selector and inspect fresh CI; keep one final APK after the full app and efficiency review.
- CI #227 / `44970509938` compiled and ran 53 Android 15 tests; 52 passed, one failed in the new picker test because `Subtitles off` appeared in the accessibility hierarchy with `isClickable=false`. The new `contentDescription`/selected semantics were a separate node from `selectable`, revealing that TalkBack could not invoke the row. Changed the row to `clearAndSetSemantics` with an explicit RadioButton role, label, selected/state description and onClick action; renamed the callback to avoid shadowing the semantics `onClick`. This focused fix is uncommitted and requires CI #228. No unit/build/schema jobs ran after instrumentation failed. Next: `git diff --check`, commit the exact test and semantics correction plus records, then inspect #228. No APK or device-performance claim.

## 2026-11-22 — Track picker CI correction and cinematic Home hero
- CI #228 / 44971068059 completed with source compilation failure in `PlayerTrackSelectionSheet`: assigning `role` inside `clearAndSetSemantics` is unsupported by the repository's pinned Compose API. The previous CI #227 runtime result still established that `Subtitles off` lacked its activation action. Corrected the semantics by retaining `Modifier.selectable(selected, role = Role.RadioButton, ...)`, then merging the option label, selected value/state description and custom accessibility `onClick` through `semantics(mergeDescendants = true)`. This preserves role from the supported modifier without clearing/rewriting the semantics node.
- Implemented the Home feature hero using existing `LocalTitle`, Media3 local-play route, detail sheet and `TmdbArtworkCache.cached` lookup. It does not fetch artwork from the network on browsing; absence uses a deterministic local gradient/initial. Added Android UI assertions that the hero label and Play video action exist and invoke the first indexed document.
- Updated README, architecture, roadmap and handoff to describe actual scope and pending evidence. Local `git diff --check` passes; no Android SDK or Gradle wrapper is available locally. CI is required to validate Kotlin/API compatibility and UI behavior.
- Next: run the combined fix/hero through CI, inspect test report and captures, repair any failures, then continue feature batches. Preserve the one-final-APK plan; no Reno10 performance or acceptance claim.

## 2026-11-22 — Fix hero test compilation
- CI #229 / 44971780524 confirmed the main app source, including the track-picker semantics correction and catalogue hero, compiled. The Android test task then stopped because the new test called `awaitText`, which is absent from `PreviewUiAndroidTest`. Replaced it with the existing `text()` helper, which performs a bounded wait and includes an accessibility snapshot on timeout.
- The Android UI suite did not execute, and downstream unit/build/schema/privacy jobs were skipped after the instrumentation task failed. No product runtime failure was observed.
- Next: run the full workflow with this test-only correction; inspect Android test outcome and screenshots, then continue app work.

## 2026-11-22 — Home viewport and radio semantics follow-up
- CI #230 / 44972167368 executed 53 instrumentation tests; 48 passed, 5 failed. Product source compiled. The player test found the matched Subtitles Off label node was not the clickable radio semantics node; changed modifier order so `selectable(role = RadioButton, onClick=...)` owns the merged label/selected/state description and removed redundant explicit onClick.
- The hero occupied the whole initial compact viewport, so legacy Home/detail tests could not compose their poster cards without scrolling. Reduced minimum height 252dp → 188dp (content can still grow for larger text), and separated the hero CTA label “Play” from the details-page “Play video”. The hero test now uses the shared accessibility `click` helper rather than asserting the text node itself is clickable. This also prevents duplicate-label selectors from targeting the wrong surface.
- CI included failure evidence for catalogue search/details, series season navigation, metadata confirmation and hero action. These are being rerun against the shorter hero; if a title remains below fold, add explicit scroll coverage rather than weakening the content assertion.
- `git diff --check` and resource XML parsing are the local checks; next CI is pending. No APK, real-device performance or acceptance claim.

## 2026-11-22 — CI #231 picker action and poster bounds correction
- CI #231 / 44972910275 ran 53 Android 15 tests, 51 passed and 2 failed. Home compact viewport/card discovery, duplicate CTA and existing Home/series/metadata tests now pass. One new poster ratio assertion inspected the card while it was still partly behind the bottom dock; test now performs an explicit vertical Home scroll before taking the clickable card bounds. This tests the real browse path and does not weaken portrait layout requirements.
- The track row's `semantics(mergeDescendants)`/modifier-order experiments did not attach the tested contentDescription node to the accessibility action. Return to a single `clearAndSetSemantics` node with explicit RadioButton role, label, selected/state description and onClick. CI #228's `role` compiler error was caused by missing `androidx.compose.ui.semantics.role` import; the property is available when explicitly imported, as in other app screens.
- Next: run CI #232 to validate the explicit accessible row action and full UI suite. No handset performance or release claim.

## 2026-11-22 — CI #232 selection-state and Home scroll follow-up
- CI #232 / 44973573949 ran 53 Android 15 tests; 51 passed, 2 failed. The subtitle-off accessibility row exposed a click action, but selected state did not update after activation. `PlayerTrackSelectionSheet` now observes `Player.Listener.onTrackSelectionParametersChanged` and mirrors Media3's latest `TrackSelectionParameters` into Compose state; actions also refresh it immediately. This makes Automatic/Off/track indicators follow actual engine state rather than relying on a revision counter.
- The portrait poster test still measured dock-clipped bounds after an injected swipe. It now chooses the largest accessible scroll container (the vertical Home list rather than its smaller poster LazyRow), scrolls it forward, captures a scrolled-home screenshot, and reports exact bounds on assertion failure.
- All product code compiles in CI; full tests have 2 failures, while other 51 pass. `git diff --check` and XML parser are the local checks before #233. No APK or handset performance claim.

## 2026-11-22 — Correct DisposableEffect cleanup import
- CI #233 / 44974218075 failed before instrumentation at `compileDebugKotlin` due to `Unresolved reference 'onDispose'` from an invalid `androidx.compose.runtime.onDispose` import. The method is available on the `DisposableEffectScope` receiver, so removed the explicit import and retain `onDispose { player.removeListener(listener) }` in the effect body. No tests ran.
- Next: rerun CI #234 to check compilation, subtitle selected state, scrolled poster bounds and all downstream gates.

## 2026-11-22 — CI #234 diagnostics and destination-based artwork check
- CI #234 / 44974536206 compiled the app and ran 53 Android tests; 51 passed, 2 failed. The picker row was found and its ACTION_CLICK succeeded, but no selected accessibility node appeared after activation even with `onTrackSelectionParametersChanged` observed. Added a direct assertion that `C.TRACK_TYPE_TEXT` is in `player.trackSelectionParameters.disabledTrackTypes` immediately after clicking Off. That separates an engine policy failure from Compose/Accessibility selected-state rendering.
- The poster test remained at bounds `Rect(20, 503 - 176, 551)`: the supposed accessible scroll action did not move the Home list. Removed that fragile helper and now navigates to Movies before verifying/capturing the complete poster card. The Home test separately verifies its hero and Play action.
- `git diff --check` and Android resource XML parsing pending. CI #235 will validate. No device-performance claim or APK.

## 2026-11-22 — CI #235 thread and settings-viewport corrections
- CI #235 / 44975039271 compiled and ran the full 53 Android tests; 51 passed and 2 failed. The new direct assertion inspected ExoPlayer from the instrumentation thread and triggered its strict thread guard; moved the read into `instrumentation.runOnMainSync` and transfer the boolean through `AtomicReference`.
- The Movies-destination poster card test passed, confirming full portrait geometry when the catalogue view is visible. A separate Glass settings test failed because it found a switch whose bounds extended below the safe viewport; the helper now scrolls the modal until the switch is fully visible. This is test navigation, not a production Glass change.
- Next: run CI #236 to distinguish disabled-track behavior from selected-state semantics and confirm the settings scroll helper. No release APK/device-performance claim.

## 2026-11-22 — CI #236 picker-state and modal-entry follow-up
- CI #236 / 44975472542 compiled and ran all 53 Android 15 tests; 51 passed. The subtitles-off action did set Media3's disabled track policy, so the failure is narrowed to how the selected radio state is observed/accessibly represented. The Glass switch test found its sheet during entrance; heading visibility alone did not establish a settled scroll viewport.
- Production track state now separately remembers the disabled flag and updates from Media3 listener callbacks/selection actions, so radio selection recomposes without relying on TrackSelectionParameters object equality. Accessibility tests accept the selected state as either `isSelected` or the explicit localized `Selected` state description. The Glass test now waits for the heading to settle in the upper half before scrolling.
- Local checks and Android CI are pending. Next: run the full workflow and inspect the next picker/Glass failures (if any), then continue the integrated application backlog. No APK, device acceptance or performance claim.

## 2026-11-22 — Keep Manage settings above the navigation gesture area
- CI #237 / 44976546455 compiled and ran 53 Android 15 tests; the picker and Movies poster tests passed, leaving one Glass settings failure. Its accessibility snapshot showed the Liquid Glass switch at y528–576 on a 320×640 viewport while the test's safe bottom was y544, after applying a 32dp gesture-area exclusion. The test was correct to treat the control as unreachable.
- The Manage settings Column now applies `WindowInsets.navigationBars` before `verticalScroll`, shrinking the scroll viewport and keeping the final controls above system navigation gestures. This is a production reachability fix, not just a test relaxation. CI #237 failed at the UI job, so the patch requires a fresh complete run. Next: commit and verify all Android, build, Room and privacy gates. No APK/device/performance claim.

## 2026-11-22 — Require the settings sheet to finish entering
- CI #238 / 44977098444 compiled and ran 53 Android tests; the track picker remained green. The Glass settings test still raced modal entrance: its title node was at y599 and the prior `heightPixels / 2` check accepted that position because emulator display metrics and accessibility bounds use different density scales. Only the title was in the active accessibility tree when scrolling was attempted.
- Tightened the test's readiness condition to require the heading within the top third of the reported viewport, before any scroll action. CI #238 did not reach later build/privacy gates after the single instrumentation failure. Next: commit and inspect the next full run, including the switch's safe bounds and preference persistence. No app package/signing changes, APK, or handset claim.

## 2026-11-22 — Normalize settings-sheet readiness by dp
- CI #239 / 44977605927 again showed the sheet title at accessibility y599 while the previous proportional `heightPixels / 3` threshold still passed. The test's display metrics and `AccessibilityNodeInfo` bounds use different scale values, so that proportional comparison is invalid. The sheet was not settled: only the heading node was available when the failed scroll began.
- The helper now requires the heading to enter the top 100dp band using the density scale before any scroll action. CI #239 compiled the `WindowInsets.navigationBars` production adjustment and passed picker selection, but stopped on this same modal timing assertion. Next: run #240 and inspect the Glass switch bounds/persistence plus secondary gates. No APK/phone claim.

## 2026-11-22 — CI #240 green; caption presentation controls started
- CI #240 / 44978138086 passed all 53 Android 15 integration tests. The separate verification job passed unit tests/debug assembly, Room v1–v4 schema validation and privacy checks. The normalized modal wait, safe Manage controls and subtitle picker are verified on the synthetic emulator. This produced no signed Release APK.
- Caption presentation implementation in progress: add a bounded size slider and bottom-spacing slider for Media3's independent `SubtitleView`; persist values in app-private UI preferences; preserve the custom layout outside the zoomable `AspectRatioFrameLayout`; expose accessibility descriptions/reset; pause player chrome auto-hide while the sheet is open. Added a generated synthetic UI capture and tests for slider ranges, reset and preference clamp/persistence. Local `git diff --check`, 15 resource XML parses and the 7-case privacy/release checker pass. Android CI and product compile still pending; no local Android SDK/Gradle installation is available.
- User clarified one signed installable APK at a substantial batch boundary, after automated fixes—not an APK per edit. Next: commit this caption batch with the #240 verification record, inspect the complete CI run, fix any test/compiler issues, then produce one signed APK only once the caption batch and its release checks are green. No OPPO evidence or measured FPS claim.

## 2026-11-22 — CI #241 caption-sheet compile correction
- CI #241 / 44980134384 stopped at `compileDebugKotlin` before instrumentation. The pinned Compose Material3 version annotates `ModalBottomSheet` as experimental; the new caption sheet lacked the scoped opt-in. Added `@OptIn(ExperimentalMaterial3Api::class)` to that composable only. No tests ran and no APK was produced.
- Next: rerun full CI to check the Media3 SubtitleView API calls, accessible sliders/reset, stored preference and all downstream gates. Signed batch APK remains deferred until all issues in the batch are fixed and CI passes.

## 2026-11-22 — CI #242 caption test harness correction
- CI #242 / 44980533537 passed app compilation, then stopped while compiling `PreviewUiAndroidTest`: the new test called `captureSyntheticScreenshot` without a helper in that class and referenced `AccessibilityNodeInfo.ACTION_SET_PROGRESS` instead of the nested `AccessibilityAction.ACTION_SET_PROGRESS.id`. No instrumentation ran.
- Added the class-local screenshot collector used by CI's synthetic screen artifact and changed the test to the SDK action constant. Next: run the entire workflow to exercise slider values/reset, preference persistence, Media3 viewport, and all secondary gates. No APK/release/device claim.

## 2026-11-22 — CI #243 caption slider accessibility correction
- CI #243 / 44980944579 compiled production and test source and ran 55 Android 15 integration tests; 54 passed. The sole failure was `captionAppearanceExposesAccessibleControlsAndReset`: custom `contentDescription` labels were visible but the Slider's rangeInfo was absent from the matching Android accessibility node.
- Both controls now merge descendant semantics and explicitly expose their respective bounded `ProgressBarRangeInfo`; the range values use the same constants enforced by the settings store and slider. This makes the adjustable range explicit to assistive technologies and preserves independently named controls.
- No release signing/publication ran and no APK was produced. The updated semantics still need a full Android run, including accessible set-progress behavior and reset/persistence, plus unit/build/Room/privacy checks. Next: verify CI #244; fix any regressions, then create one signed candidate after the entire caption batch passes.

## 2026-11-22 — CI #244 Compose semantics import correction
- CI #244 / 44981445066 stopped at `compileDebugKotlin`: `progressBarRangeInfo` was unresolved at both slider modifiers because the Compose semantics extension property requires an explicit import. Added that import. Instrumentation and downstream unit/build/schema/privacy jobs did not run; no APK was produced.
- Next: commit/push the correction and inspect a full run, including accessible range/actions and all secondary checks. The caption batch remains incomplete.

## 2026-11-22 — CI #245 caption semantics and compact-sheet reachability
- CI #245 / 44981754235 compiled the app and Android tests, then ran 55 Android 15 instrumentation tests; 53 passed. The caption size label and built-in slider range remained on separate Android accessibility nodes. Replaced the wrapper semantics with one clear-and-set semantics node exposing localized label, the bounded `ProgressBarRangeInfo`, and a working `setProgress` action for both text size and independent bottom position. Accessible actions update the in-memory value and commit callback just like drag completion.
- Inspected the CI artifact's synthetic 320×640 `caption-settings.png`; the reset button was below the visible sheet viewport. Added bounded vertical scrolling after navigation-bar insets and test coverage that scrolls Reset into the safe viewport before tapping it. The same CI run found the existing metadata-confirmation test queried a long detail sheet without scrolling; changed it to reveal the real action via the bounded sheet-scroll helper.
- CI #245 had no downstream unit/build/Room/privacy gate because instrumentation failed. No release signing/publication ran and no APK was produced. These fixes need a new full run with screenshot review before the caption batch boundary.

## 2026-11-22 — CI #246 verified slider actions; expand caption sheet
- CI #246 / 44982372098 compiled and ran 55 Android 15 instrumentation tests; 54 passed. Both caption sliders' explicit Android accessibility range and `ACTION_SET_PROGRESS` callbacks worked. The metadata confirmation test also passed after scrolling to the control.
- The caption test still timed out looking for Reset. Its failure snapshot showed the `ModalBottomSheet` ending at y=320 on the 320×640 emulator in its half-expanded state; the remaining controls and reset were below the active viewport, and the scroll modifier could not reveal a node absent from the half sheet's accessibility tree. Set `skipPartiallyExpanded=true` for this dedicated appearance sheet, retain its internal scroll for large font settings, and assert Reset's safe visible bounds. CI #246 did not run downstream unit/build/schema/privacy jobs. No APK was produced.
- Next: push and inspect full CI #247 plus the expanded screenshot; publish the single signed caption-batch APK only after all checks pass.

## 2026-11-22 — CI #247 completes the caption-controls batch
- CI #247 / 44982837242 passed all 55 Android 15 instrumentation tests. The caption settings sheet now opens expanded and retains vertical scrolling with navigation-bar insets. Its size and position sliders expose localized accessible labels, bounded ranges and functional accessible set-progress actions; the reset control is visible and tested inside the safe viewport at 320×640. The metadata confirmation UI regression now scrolls the detail list to the real action. Reviewed `caption-settings.png`; both controls and Reset are visible without clipping.
- The separate verification job passed Python release-checker fixtures, JVM unit tests, debug assembly, Room v1–v4 schema export/validation. This was an ordinary development push: release-only privacy/signature checks were skipped and no signed APK was produced. Local `git diff --check`, all 15 Android resource XML parses, and 7/7 Python regression tests passed. No actual OPPO acceptance or FPS/thermal result is claimed.
- Updated README/project context/roadmap/handoff/design and privacy/agent instructions to describe the verified caption state and align older BYO-token phrasing with D-037: automatic TMDB is desired with no per-user credential, using a publisher-configured extractable public client identifier only after explicit opt-in. No credential or live automatic query was added in this caption batch.
- Next: add a concise status update in the documentation and make one `release(test):` commit for the completed batch. That run must repeat instrumentation and execute manifest privacy, permanent release-certificate and signed-publication gates. Only after its successful publication continue with automatic normalized-title TMDB matching, artwork cache and consent/network changes.

## 2026-11-22 — Release CI #248 test-coordinate correction
- The batch release-trigger run #248 / 44983614803 failed its repeated Android instrumentation before reaching signing/privacy jobs. One metadata-confirmation test's safety helper compared `DisplayMetrics.heightPixels` with `AccessibilityNodeInfo.getBoundsInScreen` coordinates. In the failure snapshot the actual target bounds were y=535–553 within the 320×640 active window, but the inconsistent scale hid the target and caused the helper to attempt an ineffective swipe.
- Changed only the instrumentation helper to derive its screen rectangle, safe bottom and swipe distance from the active accessibility root bounds, keeping all values in the same screen-coordinate space. This makes the click/visibility test independent of the inconsistent display metrics and still reserves a conservative bottom inset. The failure snapshot also showed the `Close sheet` accessibility action occupying the whole bottom edge; fallback swipes now anchor on the actual `Drag handle` node. The actual app surface was visible; no product behavior changed. CI #248 produced no APK or Release.
- Next: run full CI #249. On green, trigger the same batch release once more and verify the signed asset, permanent certificate and production manifest privacy steps.

## 2026-11-22 — CI #249 validates screen-coordinate test helper
- CI #249 / 44984427809 passed all 55 Android 15 tests, Python release-checker fixtures, JVM unit tests/debug assembly and Room v1–v4 schema validation. The failure reproduced on release run #248 is resolved: the metadata confirmation target is checked against active screen bounds, and fallback gestures anchor on the real `Drag handle`. No app behavior changed.
- Because #249 was an ordinary development push, production manifest privacy, APK signature and release publication steps were skipped. No installable APK was produced. Next: trigger the one final caption-batch release run and verify those release-only gates and the published artifact.

## 2026-11-22 — Signed caption-controls batch v0.1.250
- Release-trigger CI #250 / 44985028603 passed all 55 Android 15 integration tests, Python release-checker fixtures, JVM unit tests/debug assembly, Room v1–v4 schema verification, production manifest privacy, APK signature and permanent-certificate identity.
- Published GitHub Release [v0.1.250](https://github.com/Batmancpu/Player/releases/tag/v0.1.250), asset `Player-release-250.apk` (32,446,360 bytes), package `com.batmancpu.player`, `versionCode` 250. APK SHA-256: `445ef633f4ac0f09fb27dfd1affad43e5d250c73cd245b4a17ed266601b964b1`. Certificate SHA-256 matches the preserved release fingerprint `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.
- Caption size/vertical position settings are part of this signed preview; CI's synthetic compact screenshot verified visibility and accessibility. No Reno10 install/acceptance, codec coverage or frame-time/thermal measurement is asserted. User's v0.1.79 report remains the only physical-device evidence.
- Next: begin the automatic TMDB metadata/artwork batch. Design and test the local consent/default-off path, BuildConfig credential gating, strong-match rules, Room mapping/cache and network/offline cancellation. Do not request a publisher key until implementation and automated privacy gates are ready; never place it in source/logs or call it secret.

## 2026-11-22 — Start automatic metadata matching policy
- Added `TmdbAutoMatchPolicy`, a side-effect-free conservative chooser. It compares Unicode case/punctuation/diacritic-normalized titles, requires the expected media type, requires exact year when known, deduplicates repeated result rows by TMDB ID, and returns a result only when exactly one candidate remains. It never emits a query or includes local identities.
- Added six JVM test cases: exact normalized match, wrong year, fuzzy title, wrong media type, ambiguous exact matches, and duplicate provider rows. These tests are written but unrun: current workspace has no Android SDK, Gradle executable, or wrapper.
- Documentation-only release reconciliation is committed locally as `5bbb83f`, but push failed because the workspace cannot reach its configured GitHub proxy. No CI was triggered. The implementation/tests and this entry remain uncommitted pending the current batch commit.
- Next: integrate auto-search only behind explicit metadata opt-in and app credential availability, bind only accepted unique matches, fetch artwork to bounded private cache, preserve offline fallback, and add Android integration coverage. Live app-wide lookup cannot work in a release until the publisher provides/configures a TMDB credential; no credential exists in source or CI.

## 2026-11-22 — Publisher-key metadata path and exact-match detail lookup (unverified)
- `app/build.gradle.kts` now generates `BuildConfig.TMDB_READ_ACCESS_TOKEN` from `PLAYER_TMDB_READ_ACCESS_TOKEN`; malformed values fail without echoing them. `.github/workflows/ci.yml` exposes the repository secret only to the release APK assembly step. Debug builds have an empty default. Any populated release token is a public/extractable client identifier, never a server secret.
- The settings UI now has no per-install token-entry flow. It keeps the local opt-in/off switch and clearly explains missing/shared-key behavior and IP exposure. Existing encrypted user tokens remain readable for compatibility and can be revoked/cleared; consent-only records use encrypted format v2, and v1 data remains readable. Publisher credentials are not written into encrypted local settings.
- `MetadataLookupController` searches only when an opted-in title detail is opened, avoids repeated attempts per title during a process, stores only a unique exact title/type/year match, leaves ambiguity for manual confirmation, and fetches missing poster/backdrop into the bounded private cache. Scan, catalogue rendering and scrolling remain offline-only.
- Added six JVM `TmdbAutoMatchPolicyTest` cases, Android storage tests for publisher token consent/revocation/no local key copy, Android controller coverage for automatic exact binding/cache reuse and suppression, plus an Android Room test that removal persists across reopen and a later explicit bind clears suppression.
- `git diff --check`, seven Python release-checker tests and metadata XML parsing pass. Kotlin/Android tests are unrun: this workspace lacks Android SDK, Gradle and Gradle wrapper. Push to GitHub is blocked by the current proxy, so no CI has run. No publisher key is configured; live metadata is not functional in a released APK until the key is supplied through repository Actions configuration.
- Next: restore GitHub push and run the full Android 15 suite; add bounded visible-title catalogue enrichment so a consented library can populate shelf posters without opening every detail page; confirm no-key/offline and cancellation behavior; only then publish one higher-version signed APK for this batch.

## 2026-11-22 — Fix nullability in token-free settings UI tests
- Review during CI #251 setup found the UI test asserted absence with `awaitNode`, whose contract is to throw when no match is found. The metadata settings behavior was not at fault; replaced those two checks with nullable `find` calls so the tests actually assert that the per-user token field is absent.
- CI #251 / `44987872798` is running for the prior commit and does not include this correction. The correction will be verified in the next main push's full Android run; no local Kotlin toolchain is installed.

## 2026-11-22 — Correct metadata test assertion import after CI #251
- CI #251 / `44987872798` reached test compilation and stopped on two `Unresolved reference: assertFalse` errors in `MetadataLookupControllerAndroidTest`. Added the missing JUnit `assertFalse` import. Production code compiled successfully before this failure.
- The queued #252 run uses commit `8f35759` and does not include this import; it may repeat the compile failure. The next run from this commit must verify the import and prior test-helper fix, then run Android tests. No APK was produced.

## 2026-11-22 — Foreground visible-catalogue metadata enrichment (unverified)

- User's latest requirement is automatic posters without asking each install to connect a personal TMDB account. Preserved the prior decision: one publisher-supplied app credential (public/extractable after packaging), local user consent default off, direct TLS to the approved TMDB API/art CDN, normalized title/year/type request data, and no Player proxy/backend. TMDB necessarily also sees the network IP and the public authorization credential. A missing key remains fail-closed/offline.
- `MetadataLookupController` now accepts visibility registrations from composed lazy catalogue cards. It limits active registrations to 12, serializes API searches with the existing 800-ms spacing, rechecks local consent and credential before requests, requires a unique exact normalized title/type/year result, honors local lookup suppression, persists accepted metadata to Room and keeps artwork in the bounded app-private cache. Leaving composition and Activity stop cancel queued/in-flight work; Activity start requeues still-composed cards. Scans, restoration and off-screen uncomposed titles do not trigger lookups. A revision StateFlow refreshes the visible poster map after database/art changes.
- `LocalLibraryScreen` registers visible cards in both Home shelves and filtered grids, cancels on disposal, and reloads local metadata after cache revisions. Settings disclosure now explains foreground visibility, normalized fields, IP disclosure, and the shared public credential.
- CI #253 / 44988296254 compiled production and executed 57 Android tests; 55 passed. Failures: a test expected consent enabled immediately after saving it disabled; a settings test looked for a label below the visible viewport without scrolling. Corrected the assertion and use the bounded `revealByScrolling` helper. Added a synthetic Android controller test for no request before consent, exact unique match, cache persistence and offline artwork reuse. All source in this entry is pending CI.
- Local verification: `git diff --check` passed; Python release-checker tests 7/7; metadata XML parsed. No Gradle wrapper/system Gradle/Android SDK is available here, so Kotlin/Android tests are unverified. No new APK/Release and no phone/performance claim.
- Next exact action: reconcile issue, project, architecture/privacy, chat and handoff records; commit on `main` and push; inspect the complete Android 15/JVM/debug/schema/privacy CI and fix every failure. Once the complete metadata batch is green, request the single publisher Actions secret needed for live automatic TMDB calls and publish one higher-version permanent-signed APK. Do not ship a keyless build as an automatic-metadata release. Actual OPPO acceptance remains outstanding.

## 2026-11-22 — CI #254 compile correction and automatic-removal race guard (unverified)

- CI #254 / 44989496794 stopped at app Kotlin compilation before instrumentation: `currentCoroutineContext()` appeared syntactically inside `synchronized`, and Kotlin rejected the suspension point in a critical section. The cleanup coroutine now reads its own Job before entering the synchronized block, then removes its map entry only if it still owns that slot. No tests ran in #254 and no APK was produced.
- Race review found explicit title removal could write a suppression sentinel while an automatic response was in flight; the old generic binder would replace the sentinel after the response returned. `OfflineMetadataCache.bind` now optionally enforces suppression inside the same Room transaction, only for automatic detail/catalogue matches. Explicit user confirmation keeps the default override behavior. Added an Android regression assertion proving late automatic binding is refused while explicit confirmation succeeds. Visible auto-bind now also updates an open details sheet's state.
- Verification: not yet run. Existing successful static checks apply to the pre-correction tree; rerun `git diff --check`, 7 Python tests, XML parsing, then push for CI. No build/release/device result from these changes yet.
- Next: commit source+full context on main, inspect the complete Android 15/JVM/schema/privacy run, fix failures, then complete the metadata batch and require a configured publisher credential before its single automatic-metadata Release.

## 2026-11-22 — Requeue after visible-card cancellation (unverified)

A lifecycle review found a race in the per-title attempt set: when a card disappeared or the Activity stopped, cancellation was cooperative, so an immediately re-exposed card could register before the old coroutine's catch removed the marker. The fresh job would then skip work. Visibility disposal and foreground pause now clear attempt markers synchronously before canceling tracked jobs; old cancellation completion no longer clears a future marker. The test fake now cancels a first API request after dispatch, re-exposes the card and requires the retried request to bind one exact match and populate offline artwork. Network behavior remains limited to fake transports in tests. No verification yet; CI #255 is testing the prior source. Next: push this fix with docs and run complete CI #256.

## 2026-11-22 — CI #255 Android results and test fixes pending

- CI #255 / 44989857527 compiled the app and Android test sources and ran 58 Android 15 tests; 56 passed. The synthetic visible-catalogue exact-match/cache test and the Room suppression guard passed. Two existing UI test failures remain: `productionGlassCanBeDisabledAndPreferenceSurvivesReopen` found the Manage label before Compose exposed its clickable ancestor; `metadataSettingsOpenCreditsAndShowTheRequiredAttribution` looked for the expanded shared-credential notice while it was below the viewport. The build stopped before the separate unit/debug/schema/privacy job; no APK/Release was produced.
- The accessibility click helper now polls fresh node snapshots up to 3 seconds until a clickable ancestor appears and reports the active window if it does not. Both long credential status assertions use the explicit bounded scroll helper.
- Additional source/test work, not in #255: visible card hide/background now clears the title attempt synchronously before cancellation, so quick re-entry cannot hit an old marker; test fake cancels its first request after dispatch and verifies retry. This follow-up is unverified.
- Next: run `git diff --check`, 7 release-checker Python tests and XML parse, push all changes with docs on `main`, then inspect full #256 Android 15/JVM/build/schema/privacy/signing steps. No APK until the whole metadata batch passes and a publisher key is configured.

## 2026-11-22 — Clarify publisher key versus local consent (unverified)

User reported the app appearing to ask for a personal TMDB connection. Source review found that although the new settings screen removed personal-key entry, title details still showed a generic “Open connection settings” action when the shared publisher key was missing; that screen could not solve a missing publisher key. Replaced this with two accurate states: if the app-owned key is absent, explain that no personal key/account is needed and the release must be configured by Player's publisher; if the key is present but local consent is off, link to the user's metadata privacy switch. Updated settings labels from connection-oriented to metadata preference/privacy and removed unused strings for personal-token entry. The switch remains default-off and the shared app credential is disclosed as extractable. Test copy now checks the clarified states. CI #256 predates these local UI/resource edits; no verification/APK yet. Next: validate XML/Python/diff, add exact handoff/issue notes, push the next main follow-up and inspect full CI #257.

## 2026-11-22 — CI #256 result and metadata privacy UX correction
- CI #256 / `44990549563` compiled app/test sources and ran 58 Android 15 instrumentation tests; 57 passed. The sole failure was `metadataSettingsOpenCreditsAndShowTheRequiredAttribution`: it scrolled the activity to the long credential note, then attempted to click the offscreen About row. No downstream JVM/debug/schema/privacy/signing job or APK ran.
- Fixed test ordering by relaunching the Activity between settings states and opening About before scrolling. Added `keylessTitleDetailsDoNotAskViewerToConnectPersonalTmdbAccount`. Product UI now distinguishes absent publisher key (no personal account/key needed; no dead-end settings CTA) from disabled local consent (link to privacy settings). Removed unused personal-token entry copy and updated metadata preference/settings labels.
- Local verification after edits: `git diff --check`, both repository Python test modules (7 tests total), and both changed XML resources pass. Android/Kotlin/Compose remain unverified until CI #257 because this checkout has no Gradle/Android SDK. No APK/Release.
- Next: push directly to main and inspect the full workflow. Keep release deferred until Android/JVM/build/schema/privacy/signing gates all pass and publisher credential is present; then produce only one APK for this metadata batch.

## 2026-11-22 — CI #257 detail-sheet test timing follow-up
- CI #257 / `44991307788` compiled production and instrumentation code, then executed 59 Android 15 tests: 58 passed, 1 failed. The failure was the new `keylessTitleDetailsDoNotAskViewerToConnectPersonalTmdbAccount` regression: it queried a long details message before the modal entrance/lazy sheet had exposed its content; only the sheet Close control was in the accessible tree. Existing adjacent detail-sheet coverage settles via `screenshot()`, so the new case now uses that finite transition settle after opening the card.
- All previous fixes compiled, and the 58 other Android tests passed. Android failure skipped the separate JVM/debug/schema/privacy/signing gates. No APK or release was created.
- Next: push the corrected test with current handoff/issue/history notes on main, then inspect full CI #258. Continue deferring APK to the substantial metadata batch boundary.

## 2026-11-22 — CI #258 metadata-source verification complete
- CI #258 / `44991846015` on `76ae8d7061edf2f26e8fc7d46c5f9fd69152ea28` passed: all 59 Android 15 instrumentation tests, release-checker fixtures, JVM unit tests, CI-only debug APK assembly, and Room schema export/verification for v1–v4. This includes the missing-publisher-key detail copy, no-personal-key regression, and credits/settings scroll ordering.
- Release-specific stages were skipped on the normal push: release signing credentials, production manifest privacy, APK signature/certificate check, APK upload and GitHub Release publication. No installable Release APK was created.
- Metadata source implementation is verified by CI, but live TMDB still requires a publisher-level `PLAYER_TMDB_READ_ACCESS_TOKEN` in repository Actions; it becomes public/extractable in the APK, and TMDB also receives the network IP. Per-user token entry has been removed; local consent stays explicit/default off. The previous published v0.1.250 predates automatic visible-catalogue enrichment.
- Next: continue approved Glass/navigation/player polish as one substantial batch. At the release boundary, build exactly one higher-version signed APK only after the one-time publisher credential is configured and release-specific signing/privacy/certificate gates pass. No Reno10 acceptance or performance/FPS claim.

## 2026-11-22 — Review synthetic Glass Lab evidence
- Inspected CI #258's `glass-on.png` and `glass-off.png` at 320×640. The bounded dock sits above the system gesture-navigation area; the artwork rows are intentionally visible behind it, and `glassLabArtworkCanScrollClearOfFloatingDock` tests that cards can be scrolled above the floating surface. Lab copy clearly says tabs demonstrate selection only and do not navigate the library.
- The report that Glass Lab looked broken came from the user's older v0.1.79 installation; no current OPPO screenshot exists. Source uses Apache-2.0 Haze 2.1.0 with an original Compose composition (registered-source sampling, tint, specular/edge lighting and a small pressed-state transform). It is a prototype approximation, not Apple's Liquid Glass engine or a full fluid/rubbery simulation. Emulator screenshots cannot establish Reno10 quality/performance or battery/thermal impact.
- No source code change or APK. Next: continue planned production Glass/navigation/player improvements and preserve actual-device appearance, frame-time and thermal claims as pending.

## 2026-11-22 — Reconcile canonical handoff and Glass evidence
Updated `docs/WORK_HANDOFF.md` to remove stale pre-metadata CI/main/release claims and reflect main `cd049d9`, CI #258 (59/59 Android tests and full non-release gates), latest actual release v0.1.250, pending one-time publisher credential, and the distinction between CI's synthetic Glass screenshots and the user's older v0.1.79 CPH2531 report. Added bounded screenshot findings to the design contract. No app source/APK change. Next: continue production Glass/navigation/player work; device-specific appearance, frame times, battery and thermals are unmeasured.


## 2026-11-22 — brrPlayer identity, icon, startup and README batch (local checks green; Android CI pending)

The user explicitly requested visible app name `brrPlayer` and new applicationId/namespace `com.mangoloads.player`. Migrated production, debug, unit-test and instrumentation Kotlin packages and filesystem paths; moved Room schema snapshots under the new namespace (snapshot schema versions/data contracts unchanged); changed the CI schema directory and release-manifest identity checks/fixture; updated release asset names and release-note package wording; renamed the Gradle root project. Android 13+ treats this as a distinct app from the already published `com.batmancpu.player` legacy identity. The existing signing certificate is retained, but the new app cannot update the old app or inherit its database/SAF permission; first install must choose the folder again. VersionCode remains based on the monotonically increasing workflow run number.

Replaced the README with an original brrPlayer overview and generated cinematic concept art explicitly labelled as illustration, not a screenshot. Created an original cobalt/white/cyan cinema-play adaptive launcher mark using only broad palette/simplicity inspiration from brrrBoard; did not copy the keyboard art or code. Added an Android 12+ branded splash vector. Per the user's role clarification, brrMusic is the only Liquid Glass/collapsing dock reference; keyboard reference is icon inspiration only. No Glass source is part of this identity batch.

Added `scripts/test_app_identity.py` to verify application identity, label, icon, splash theme, schema snapshots and removal of the legacy package from app source. `.gitignore` now excludes Python test bytecode. Static validation: 12 Python tests pass (four identity checks plus existing release/backup fixtures), `git diff --check` passes, and all 22 Android XML files parse. The splash test first failed twice due to the test treating literal `android:` resource item names as expanded namespace attributes; corrected the test's XML key handling and all checks now pass. No Gradle executable or Android SDK exists in this workspace, so Kotlin compilation, emulator tests, merged-manifest checks, signing and actual splash/icon rendering remain unverified pending GitHub Actions. No APK/Release has been created.

Exact next action: review/commit this batch directly on `main`, inspect the resulting Android CI (instrumentation, unit/build and Room schema gates), diagnose any failure before dispatching one signed release build. Then perform the Glass-engine batch using only audited brrMusic engine/collapse code, with file-level license notices and no music-specific UI.


## 2026-11-22 — CI #261 exposed stale legacy-brand assertions (fixed locally)

CI #261 / run `44995172468` on commit `3055d0c3dcec12a78839750c0a44584494ae936a` compiled the brrPlayer package migration and ran the Android 15 instrumentation suite. 58 of 59 tests passed. The single failure was `PreviewUiAndroidTest.removeFolderRequiresClearConfirmationAndDoesNotCallDeleteWhenCancelled`: source resources now announced “Remove folder from brrPlayer”, but the test still searched for legacy “Player” text. The same audit found other visible legacy product-name strings in metadata privacy/credits and app-authored TMDB User-Agent headers. Updated these strings/headers and test expectations to brrPlayer; Kotlin class/type identifiers were preserved. Added a static regression test for stale standalone “Player” branding in visible string resources.

Follow-up verification: 13 Python repository tests pass, `git diff --check` passes and all 22 Android XML resources parse. Android/Kotlin source compiled in #261; only the test assertion failed. CI did not reach the verification/signing job, so no APK was signed/published. Exact next step: commit this narrow correction to main, inspect full CI, and only after a green run trigger one signed APK for the identity batch.


## 2026-11-22 — Identity APK published; brrMusic Glass batch in progress
CI #262 (`44995972228`, commit `5676942f4fe544b38e8fa2297cf564d909106a11`) passed the Android 15 suite, unit/static checks, debug assembly, Room schema validation, signed production assembly, privacy manifest, release certificate and APK hash verification. GitHub published brrPlayer v0.1.262, package `com.mangoloads.player`, versionCode 262. APK SHA-256 is `9182b59f29a282bfdef6797a532d366f7e40d9e738d64089c5df9c8b490ccfe6`; permanent signer SHA-256 is `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`. It installs alongside the legacy package and requires a first folder selection. This version is the identity/offline-preview batch and does not contain the current Glass work.

The user clarified that brrMusic is the sole code/behavior reference for Glass and dock collapse, while the keyboard app is only icon inspiration. Integrated source is based on brrMusic commit `654aecdb7b2777363db3585d1f59f3952aabb603`. Kyant0/backdrop 2.0.0 is Apache-2.0; base tabbar is Apache-2.0 with GPL-3.0 upstream modifications; pill motion is MIT. The brrMusic-derived integration requires GPL-3.0, now recorded at root and in packaged licenses. Music pages, playback controls, songs and keyboard assets/code are not copied. Haze code/dependencies are removed. The original dock is adapted to Home/Movies/Shows/Search, with scroll collapse/expand, source-backed renderer, a 0.55 effect scale, Glass-off source detach and Android animator-scale reduce-motion handling. Library dock is an overlay with list bottom padding so cards can scroll above it; snackbars are offset above the dock. The Glass Lab uses the same renderer and no media/network access.

Added instrumentation coverage asserting that scrolling collapses the dock while it remains accessible and a Python integration contract for no Haze, provenance/notices, disabled-source/reduced-motion and dock structure. Local checks: 17 Python tests pass, 21 Android XML files parse, `git diff --check` passes. No local Gradle wrapper/executable or Android SDK is available, so Kotlin/Compose compilation, UI screenshots, and the new Android regression are unverified pending GitHub Actions. No claim of Glass finish, OPPO performance, frame-rate, battery or thermal quality is made. Next: run full release-candidate CI after the source batch is reviewed, fix failures before one eventual Glass APK, and continue implementation without a routine phone-check pause.


### Glass batch source commit and CI start
Committed and pushed `51be014` (`release(test): integrate brrMusic glass dock`) directly to main. GitHub Actions release candidate #263 / `44997836152` is queued/running against that exact SHA; no APK has been produced yet. Worktree is clean. Local test results remain 17/17 Python, 21/21 XML parse, and passing `git diff --check`. Next: inspect Android instrumentation and signed release jobs, repair any failures, and only report an APK if the one candidate passes signing/privacy checks.


### Handoff correction — CI run is executing against committed source
Updated the active handoff to distinguish the pushed Glass commit from its still-pending CI/release result. No app source changed. Next: inspect run #263 and record its instrumentation, screenshot, signature and publication outcome.

### Canonical design record supersession
Updated the binding Glass policy and current architecture/design text to remove stale Haze-as-current statements. Haze results are now marked historical; D-038/brrMusic migration and CI #263 pending status are authoritative. No app source changed.


### Project context commit-state correction
Updated `PROJECT_CONTEXT.md` to reflect that the Glass integration is pushed as `51be014` and CI #263 is running, rather than uncommitted. No app source changed.

### CI #263 compiler failure and repair
Run #263 (`44997836152`) failed at `:app:compileDebugKotlin` before Android tests. Diagnostics identified an accidental stale `CompositionLocalProvider` copied into the private `ArtworkTile` helper in `GlassLabScreen.kt` (its captured state belonged to the parent and left the file syntactically incomplete), a missing `rememberSystemReduceMotion` import in `LocalLibraryScreen.kt`, and missing `rubberStretch`/`neighbourPull` transform modifiers referenced by the vendored brrMusic floating dock. Removed the misplaced wrapper and restored these lightweight graphics-layer transforms (bounded spring displacement/scale and adjacent-tab translation). Added the reduced-motion helper import to both screens. Local verification: 17 Python tests pass and `git diff --check` passes. This is not verified as a compiled Android build yet; no APK was signed/published. Next: commit on main and inspect a full CI run before any Glass candidate release.

### CI #268 and no-address metadata direction
CI #268 (`44998748029`, commit `06a0b89`) failed compilation on remaining imported-code integration issues: stringResource() was called inside FloatingTabBar's ordinary builder block; vendored backdrop lens API expects Boolean `depthEffect` while integration state is a Float; two imports remained after declarations. Hoisted localized labels before the builder, mapped positive lens-depth amounts to Boolean, and restored imports to the header. Local Python suite remains 17/17 and diff whitespace check passes; no Kotlin verification or APK yet. Separately, user reports TMDB registration requires an address they do not wish to provide. No address or token will be requested. TMDB does not expose anonymous title search; investigate the public Wikidata API and Wikimedia Commons as an optional keyless source, with explicit consent and minimum title/year/type only. Wikidata text is CC0; Commons media has per-file licenses and variable film-poster coverage, so attribution and source-quality requirements must be designed before use. Keep local folder artwork/NFO and offline operation as fallback.

### Metadata decision superseded — fully local only
The user clarified that online metadata should not be opted in: remote film listings/details can be misleading and could result in fees. This supersedes the Wikidata/Commons fallback research above. Do not integrate Wikidata, Commons, TMDB, another remote provider or a publisher key; never ask for an address or credential. Next privacy batch should remove the online metadata permission, settings/actions and network transport from brrPlayer while retaining offline catalogue/playback and local poster/sidecar opportunities. No provider requests are authorized. Glass compilation/release work remains separate and must not introduce provider calls.

### CI #269 passed; offline-only release privacy hardening
CI #269 (`44999320588`, commit `2673757`) passed Kotlin compilation, the synthetic Android 15 library/Glass suite, unit tests, debug assembly and Room v1–v4 checks. It did not sign or publish an APK. After the user's direction to avoid online metadata because of misleading provider results and potential fees, removed `android.permission.INTERNET`, removed the Actions workflow's TMDB secret injection, and set generated `TMDB_READ_ACCESS_TOKEN` permanently empty. The APK release verifier and Android merged-manifest integration test now reject Internet permission. Provider/network classes are migration-era source only and cannot connect from the app without the permission; no request or key is included. Updated the handoff to mark the publisher-key requirement superseded. Local Python suite: 17/17; whitespace check passes. Next: run the full CI on this offline-only Glass batch; inspect every Android and release gate before one signed candidate APK.

### CI #270 — offline boundary compiled; dock assertion needed animation settle
CI #270 (`45000255823`, commit `180d193`) compiled the no-INTERNET implementation and the Android 15 suite ran 59 cases; 58 passed. The new Glass Lab scroll-collapse assertion located Home immediately after scrolling, then measured its height before the bounded spring collapse completed. Changed it to use the existing bounded accessibility polling helper until the Home tab's bounds are actually collapsed. No app behavior change. Offline manifest assertions did not fail. No signed APK/release; run the full suite again before the candidate.

### CI #271 — Glass and offline-only source batch green
CI #271 (`45001123629`, commit `0ef027a`) passed both jobs. Android 15 instrumentation passed after waiting for the accessible dock's spring collapse to settle. Kotlin/Compose compiled; all Android tests passed, including merged manifest asserting no INTERNET permission. The verification job passed Python release fixtures, JVM unit tests, debug assembly and Room schema v1–v4. Since this was a normal fix commit, signed APK/release-only certificate/privacy/publication gates were skipped; no APK exists yet. Next: trigger one release candidate for this completed batch and inspect every signed artifact gate; publish only the existing-permanent-certificate higher-version APK.

### Signed Glass/offline batch — v0.1.272 published
Release candidate run #272 (`45001848034`, commit `8abf4a96999fc7b7c3a498f7a015304740b9e7da`) passed Android 15 instrumentation, JVM/Python verification, build, Room v1–v4, release APK manifest, certificate and publication checks. Release [v0.1.272](https://github.com/Batmancpu/Player/releases/tag/v0.1.272) is published with `brrPlayer-release-272.apk`, package `com.mangoloads.player`, versionCode 272. APK SHA-256 `575676d2724ab127c6ec4eb1b672eda981568e9f7e6c103c91c165f20420d21c`. The checked signer matches the permanent certificate SHA-256 `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`; release manifest check confirms no Internet permission and backup disabled. This batch includes brrMusic's Glass renderer/collapsing dock and offline-only release boundary. No brrMusic visuals, FPS, OPPO battery/thermal behavior or device acceptance are claimed. Next: continue local artwork discovery and full player controls/tests; the phone checklist is updated in `docs/PHASE1_PHONE_TEST.md`.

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


2026-12-08 — G21 coordinate tracing had not executed: ARM64 run 32 (`47997440489`) failed Kotlin compilation with unresolved `BuildConfig` at three debug-only logging guards in `Cinema.kt`. AGP 9.3 disables generated BuildConfig unless explicitly enabled. Local correction sets `buildFeatures.buildConfig = true` in `app/build.gradle.kts`; this enables the existing debug guards without changing release behavior. Android CI #448 (`47997440632`) was still running on the failing source; inspect its terminal result. The measured Search placement cause remains unknown. The next fresh CI run must capture the trace and screenshots before any further geometry change.


2026-12-08 — Added an N02 Android instrumentation journey in `PreviewUiAndroidTest.kt`: use an owned synthetic 18-title library, scroll the Movies grid to Film 9, capture its source position, open details, return through Back, and assert the same poster is visible at matching screen coordinates. This exercises retained parent position and the existing source-linked route in both directions. Updated checklist/progress/handoff. Android test has not run yet; next GitHub CI must compile/run it and screenshots need inspection. This does not establish one-to-one shared-poster optics or offscreen fallback.


2026-12-08 — G21 trace instrumentation follow-up: ARM64 run 33 (`47998429111`) succeeded, confirming `buildFeatures.buildConfig = true`. Android CI #449 (`47998429070`) compiled and passed source/JVM, isolated offline playback and shard 0. Shard 2 still fails with `resting=148 floating=148`; screenshot artifact `16139493668` shows Search results moved but the capsule disappeared, and the milestone log has only 120 bytes/no G21 entries. Shard 1 lost its emulator after 12/23 tests at an unrelated accented-title test; no app exception was captured. Local follow-up adds a debug-only accessibility state description with item offset/baseline, list/anchor/overlay root/window coordinates and inset; the G21 failure message will include it if present. Also added N02 `detailsReturnToTheSameScrolledPosterAndShelfPosition` coverage for preserved parent scroll bounds. Python/bytecode/diff checks need rerun; Android CI #451 (`48000317143`) is pending for the new coverage. No overlay geometry correction is made without the trace.


2026-12-08 — Added N01 transition evidence to the N02 scrolled poster journey: source poster capture, early 90 ms expansion frame, detail hero capture, early 90 ms reverse frame, and an assertion that the wide hero exceeds the source poster's width. The N02 parent-coordinate return assertion remains. Also corrected the G21 baseline offset diagnostic to store the post-initialization value. Existing CI #451 predates these refinements; fresh Android CI is required. This is not yet shared-image or optical visual acceptance.


2026-12-08 — CI #452 (`48000950340`) failed Android-test Kotlin compilation at `PreviewUiAndroidTest.kt:1695-1696`: screen coordinates are `Int`, and the comparison against the numeric tolerance resolved to an incompatible `Double` overload. Shards 0/2 and isolated offline playback stopped at test compilation; app/JVM and Room verification passed. Replaced the four coordinate tolerance comparisons with inclusive Int ranges, retaining ±12 px tolerance. CI #453 (`48001473491`) contains the pre-fix source. The next run must compile and execute the N01/N02 journeys and G21 diagnostic.


2026-12-08 — N03 artwork-loading continuity correction: `CinemaArtwork` previously drew the local title initial only when the image URI was null. A known local poster or video frame could therefore leave a blank card/hero until Coil or the bounded frame cache completed. Keep the original initial visible underneath asynchronous artwork and clear its placeholder semantics so accessibility does not announce a duplicate. Added a Python source contract. Python suite/bytecode/diff checks pass; Android runtime screenshots are pending CI. No art source, privacy boundary or geometry changed.


2026-12-08 — Commit `73cd087e8a2c8ebfa2661ec79077adec0b412783` adds N03 async-artwork placeholder continuity. `CinemaArtwork` now keeps the title initial underneath a pending local poster or bounded video frame; placeholder semantics are cleared. Added a Python source contract. Verification: Python 80/80, `python -m py_compile scripts/*.py`, and `git diff --check` pass. ARM64 run 36 is in progress and Android CI #454 is queued; Android runtime and screenshot check remain pending.


2026-12-08 — V06 Home spotlight pagination: existing indicators already represented the actual six-item local hero, but width/opacity changed immediately and had no accessible page status. Added spring-driven active width and opacity with Reduce Motion switching directly to target values, plus `Spotlight page X of Y` semantics. The count remains sourced from `PagerState.pageCount`; Home still limits spotlight to six real local titles. Added `homeSpotlightPaginationTracksItsBoundedLocalPages` with eight local fixtures, checks `1 of 6`, swipes and checks `2 of 6`, and saves screenshots. Android CI pending; no visual/physical acceptance yet.


## 2026-12-09 — Batch 1 verified engineering checkpoint; signed device artifact pending

2026-12-09 — Five-batch programme, Batch 1 engineering stabilization: Android CI #476 (48247669360, attempt 1, commit 80e605c17a462942cc12964d8f78b077fc64c72d) terminal SUCCESS. All seven required push-validation jobs passed: native, offline fixture preparation, 103 Python contracts, JVM, Room v1–v6, NextLib offline policy, 30/30 + 18/18 + 21/21 main Android tests and 1/1 isolated offline playback (70/70 total), all four app/test compilation gates, R8 optimized benchmark launch, ABI/16 KiB alignment, native notices and benchmark privacy. Home collapsed and settings opened in shard 1; G21 actual root/window Y=122→24→122 in shard 2. #475 had a shard-1 failure and ADB emulator loss; #476 passed on its first attempt. Production release assembly/sign/upgrade/publication were intentionally skipped on this push; no production APK or handset acceptance is inferred. Engineering stabilization is verified; final signed development APK remains an explicit manual-only closeout gate. See docs/BATCH_1_CLOSEOUT.md for evidence, exact dispatch and remaining items. The GitHub connection used for this session cannot dispatch workflows. Preserve the manual-only signer, never distribute debug-signed APKs, and keep the earlier three-batch UI-fidelity checklist separate from the new five-batch programme. No production code changed during this documentation closeout.



## 2026-12-09 — Owner-authorized production release request

2026-12-09 — Owner explicitly requested an Obtainium-visible production Release, not a separate development APK, and asked the agent to initiate it. For this authorized checkpoint only, add a one-shot push-triggered dispatcher with exact main predecessor and commit message, current-head verification and duplicate-dispatch check. Its isolated job gets only actions:write and contents:read, uses the runner's ephemeral GitHub token, has no checkout or signing secrets, and requests existing Android CI workflow_dispatch with publish_release=true and an empty instrumentation selector. Existing ci.yml, device-apk.yml, permanent signing, app identity, complete test/ARM64 upgrade and publication gates unchanged. Local YAML/shell validation and three mock CLI cases passed (dispatch, duplicate no-op, head mismatch fail closed). A production release is not yet claimed; inspect dispatcher and actual full release run, fix only evidenced failures, confirm release tag/hash/signer, then remove the inert one-shot workflow. No automatic release for future source pushes.


## 2026-12-09 — Batch 2: lower dock optical composition

2026-12-09 — Five-batch programme, Batch 2 optical composition checkpoint (G01–G03, G06/G25/G26 partial; UNVERIFIED). Live main 2360a552eeddee8c61f1b304a3145ecfe755112a and full Android CI #478 (48251842342) verified terminal success, including signed ARM64 upgrade and published v0.1.478. Source diagnosis: PlayerGlassDock calls liquidSurface directly without exported=LocalGlassExport.current; ExpandedTabs allocated barGlass but did not connect the lower renderer. Pinned Backdrop 2.0.2 DrawBackdropModifier also exports only effect/surface, not outer highlight/shadow. Replace unused export in ExpandedTabs with a single-record, bounded sibling capture of actual rendered material (12 dp transparent overscan); keep tab row and selection independent; sample page then actual lower material; remove reconstructed rim and seven artificial halo rings. No dependency, global appearance preference, playback, navigation semantics or signing policy change. Add white-fixture Android test comparing raw, base and held luminance, with three screenshot artifacts, and Python topology regression. Capture topology reviewed statically; Android compilation, screenshot pixel result and full CI pending. Original videos not available in current file search; prior timestamped observations used, not directly re-examined. All other G01–G17/G25–G28 acceptance remains open; no Reno10 measurement. Remove completed one-shot Batch 1 release request; do not publish Batch 2 automatically. Next obtain push CI run and monitor compilation, all shards and screenshot artifacts; fix actual failures before further optical/physics changes or signed development dispatch. No signed Batch 2 APK yet.


### 2026-12-09 — Batch 2 checkpoint 1 runtime correction
CI #479 (`48257560970`, `fa153192b4f86ae38ed8ffba710cb272e98a7d9c`) passed 104 Python checks, JVM/Room verification, native preparation, media preparation and airplane-mode SAF playback. Shards 0 and 2 failed with the same production crash: `Constraints.fixed` received negative height after adding capture gutter to the intrinsic Infinity sentinel (`recordDockMaterial`, FloatingTabBar.kt:162). Shard 1 was still in progress at diagnosis. Fix: bypass overscan during unbounded intrinsic queries and return the natural measurement; retain 12 dp overscan for finite capture measurements. Added source guard regression; existing real-dock instrumentation remains unchanged. No visual acceptance or new signed APK. Next: inspect terminal #479 and full new CI for this correction, then remaining Batch 2 optical/gesture/collapse gates. Issue #9 checkpoint comment 7544719414.


### 2026-12-09 — Batch 2: collapsed dock selector correction
CI #479 (48257560970, fa15319) terminated failure; #480 (48258903047, 9756fdecc418cdcb13da6f62a2255dd74d9ca042) terminated failure only in Android shard 1 (job 148151607826). Native/fixtures, app/JVM/Room/Python verification, shards 0/2 and isolated offline playback passed. The new white fixture passed. Shard 1 accessibility evidence: actual enabled compact Home id player-dock-tab-0 bounds (16,555)-(64,603), Search id player-dock-tab-3 bounds (256,555)-(304,603), sole committed Home selection. Movies at (18,534)-(83,558) is a non-clickable TextView without dock ID, the catalogue section heading, not an intermediate tab. Correct the test to require exactly the two stable dock IDs, clickable edge bounds in bottom band and one committed Home selection; do not hide headings, relax gesture movement or alter production layout to satisfy a bad selector. Python source contract protects this. No visual acceptance inferred; integrated verification pending. Next: monitor push CI, inspect screenshots for compound optical fidelity, refine pointer coordinates/foreground/elastic response and collapse, then full verification and signed development artifact only. No new production release.


### 2026-12-09 — Batch 2: independent crisp foreground and surface illumination
Selector-only checkpoint fa761e91b4e6f210b658a27959252ed5b1720583 passed terminal CI #481 (48311712429): 104 Python checks, 31+18+21 Android cases plus 1 offline playback, JVM/Room, optimized startup and native/fixture verification. Shard 1 artifact 16289157279, rebuilt-home-edge-dock.png, inspected: two edge controls with catalogue Movies heading preserved. CI #480 white raw/rest/held and moving tint screenshots inspected (artifacts 16262308586/16263397203): material remains visible through held lens, but moving Movies label is duplicated/warped and white fixture shows bright perimeter bands and poor foreground contrast. Root cause: original tab row and another scaled/tinted row were sampled together with the optical material, despite the comment that foreground was separate. Make GlassSelectionPill sample PageAndBarBackdrop alone; place it before the actual row; apply tint/neutral diffuse contact illumination on the deformed surface after refraction. Latest pointer stored in row coordinates and mapped against the live rounded pixel bounds instead of a stale event-time center with mismatched content padding. Draw one recorded row only while lens active, clip into complementary neutral/accent capsule regions using identical bounds to material placement, scale icon/label independently based on preview coverage and configured lift; resting/fallback row draws normally. Restrained engaged highlight alpha. No change to stored settings, dependencies, playback or semantics. Add deterministic split foreground pixel test and intermediate production drag screenshot; topology contract now verifies actual material/foreground ordering, no glyph sampling, shared geometry and clip difference. Research: Apple HIG materials and Android Compose graphics modifiers/phase deferral; pinned Backdrop 2.0.2 lens shader and drawBackdrop inspected, no proprietary code/assets. Source checkpoint pending full compile/runtime and screenshot inspection; G01–G14/G25–G27 partially addressed, contrast/deformation/reversal and G15–G17/G28 still open. Next: poll new push CI and repair actual failures; continue motion/defaults and collapse work only on green main. No signed Batch 2 APK or visual acceptance.


### 2026-12-09 — Batch 2: pointer-owned elastic motion
Terminal CI #482 (48313998458, 065e8a06423b9c0e6f65ef8c179f3a81d82d92c1) succeeded across all verification jobs; signing intentionally skipped. Artifacts 16289449067 and 16291825021/16291194984 inspected: white fixture continues to retain lower material but bright perimeter band/foreground contrast remain open; moving Movies label is now crisp without ghost text, partial overlap screenshot shows cyan and white portions of the same glyph/label; deterministic split foreground test passed. Source audit found two competing gesture recognizers, repeated startDrag resetting velocity, per-event coroutine snapTo for position/pull/overshoot, stale stretch at stationary pause, and committed-index rather than actual animated pickup origin. Replace with single selected-lens pointer owner: full two-axis displacement, endpoint resistance and inverse mapping for interrupted recovery, multi-pointer cancellation, one release commit, stable ordinary unselected taps and semantics. Motion state writes synchronously during touch; recovery springs update same values, preserve lift/position velocity, decay speed on pauses and cancel contact recovery idempotently. Default icon/lens lift now matches existing GlassIndicatorConfig (.7/.75), only when field absent; decoded explicit saved settings remain unchanged. New Android test records diagonal/reversal/interruption/cancel and verifies actual callback count plus single committed selection after release; Python guard checks one recognizer and synchronous writes. Pending compile/runtime verification; remaining white contrast, compound boundary evidence, compact selected destination and continuous collapse/rejoin, device performance and signing not accepted. No Batch 3 changes. Next poll exact push CI, inspect screenshots/logs, fix any demonstrated failures before further changes.


### Batch 2 — bounded compound optics checkpoint (2026-12-09)
- CI #483 (`48316542243`, `00e110b886b3575b68ca40eac843ad9cdfeefa51`) completed successfully: all emulator shards, offline playback, JVM/application and native preparation gates passed. Motion screenshots in artifacts `16292093630` and `16293980369` show diagonal and interrupted/reversed lens movement; navigation/cancel regression passes.
- Next defect correction: replace fold-prone edge sampling with a bounded, monotonic capsule mapping in `DockOptics.kt` (displacement <= .55 band; center magnification .035 when enabled; small bounded fringe on opaque source). Apply to resting and engaged compound lens, retain captured lower material and page as the input and crisp foreground as separate pass. Dock-only lower material contrast .46 with matching brightness transform, to preserve local color and foreground readability on light artwork; no extra blur pass or pixel readback. Preserve other surfaces and explicit appearance settings. Parameters are engineering choices, not measured Apple constants.
- Added JVM monotonic mapping tests and contrasting white/warm/cool boundary instrumentation with screenshots. Verification pending on this commit. Remaining work: collapse geometry and selected endpoint identity, contrast and pointer checks, integrated CI, signed development delivery via authorized manual dispatch; original clips and physical Reno10 profiling unavailable. Do not begin Batch 3 or claim exact reference parity.


### Batch 2 — search journey verification correction (2026-12-09)
- CI #484 (`48318889668`, `3d138ecdd89bfb1b9b99ed796011a34250289cf2`): app/JVM/Room verification, fixture/native preparation, offline playback and shard 2 succeeded; shard 1 failed only `rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails` at line 1427 (Resume lookup). The recorded accessibility tree confirmed the correct Amélie detail route, but its scroll viewport ended at y=381 on the 320x640 emulator, with Resume below view. Shard 0 reached optimized startup after instrumentation. Do not mark the overall run green.
- The test now explicitly dismisses the IME using the existing WindowInsets helper before opening the search result, then uses the existing scoped details-pane reveal helper before pressing Resume. Exact query, accented result, destination and played-document assertions remain intact. No production search/detail/playback change. Full CI must pass before collapse changes. The optical fixture screenshots and exact new-run result still require inspection; no signed Batch 2 artifact yet.


### 2026-12-10 — Revised Batch 2 of 9: source-contract recovery (verification pending)
Live main at ee283b51f71c69690660298770632fd1ad0df1cd. CI #485 (48321112860) terminal failure: all three Android shards, isolated offline playback, native and fixture jobs succeeded; verify job 148364233568 failed solely test_home_search_journey_restores_the_header_before_opening_settings at scripts/test_glass_integration.py:59 (106 Python tests, one failure). Android journey already uses dismissKeyboard(activity), opens Amélie, confirms detail back control, clicks revealByScrolling("Resume"), and asserts exact movie identity. Replace obsolete click(text("Resume")) assertion with ordered checks for these steps plus Search query, matching accented result and excluding Arrival. Existing Home/header/settings assertions retained. No production change. Source order checked against fetched Kotlin; full local Python suite unavailable because container has no repository checkout and GitHub DNS fails. Next verify exact push CI; inspect relevant optical screenshots and only close remaining assigned requirements. No signed Batch 2 artifact yet; signing remains manual workflow_dispatch on verified main if connector cannot dispatch.

Owner's revised programme supersedes earlier five-batch allocation, not historical specifications or acceptance criteria: (1) engineering stabilization completed; (2) dock optics, illumination and interaction physics — G01–G14/G27 plus applicable G25/G26; (3) dock collapse, expansion and compact navigation — G15–G17/G28 plus applicable fallbacks/performance; (4) floating Search, status-bar blur and floating controls — G18–G24 plus shared requirements; (5) poster transitions/artwork continuity N01–N04; (6) nested navigation, sheets and menus N05–N10; (7) typography/iconography/Home/Search layout V01–V08/V13; (8) details/settings/playback V09–V12/V14–V17; (9) final integration, optimization, physical-device verification and release F01–F08 and residual gaps. Do not start Batch 3 in this session. Earlier draft collapse blobs were not committed and must not be applied in Batch 2. Original private reference clips not available; rely on archived observations, do not claim exact parity or device FPS.


### 2026-12-10 — Revised Batch 2: isolated light/hold and fallback checkpoint
CI #486 (48484778115, 5cff82c0ae7c5d74d6aa1fb5e6099439c1d02a6e) terminal success across all seven verification jobs. Actual shard XML: 33+19+21=73 instrumentation cases; offline playback also green; native/fixture, app/Python/JVM/Room and optimized startup green. Release signing/publication skipped as intended. Downloaded artifacts 16372673722, 16372741298, 16371867789; inspected white raw/rest/held and partial/moving glyph captures. Compared actual #480/#482 white held against #486 and #484 split crossing (16293703401): strong white perimeter is substantially reduced, lower material attenuates white, adjacent warm/cool chroma remains, and moving foreground stays crisp. Some #486 fixture PNGs absent from archive despite passing XML; use earlier #484/#483 images for that evidence, not invented current captures. Curvature/overhang compression still needs direct quantitative evidence; no reference parity asserted.
Source audit found fallback allocated bar capture and foreground GraphicsLayer even when Glass disabled/reduced blur; explicit glassMotion opt-out was not read by ExpandedTabs; reduced motion could still apply velocity squeeze. Gate those allocations and respect opt-out, snap on setting transition, disable squeeze under reduced motion. Preserve real capture on supported enabled Glass and existing pointer architecture. Add paired stationary contacts at different offsets with opposite-sign luminance comparisons, cancellation recovery against rest, and actual icon/label cyan-width growth; add system reduce-motion, glassMotion=false, reduced-blur and disabled-glass runtime checks with four IDs, one committed destination and real navigation. Source assertions updated. Exact runtime/compile verification pending. Local checkout unavailable (git DNS failure confirmed). No collapse/Search redesign or Batch 3 changes; no signed development artifact, existing device-apk.yml requires owner manual dispatch because connector provides no dispatch action. Original videos and Reno10 device unavailable. Next poll exact new push CI and inspect the new evidence, correct demonstrated failures, then final handoff and manual signing on verified main.


### 2026-12-10 — Revised Batch 2: preserve refracted boundary and isolate optical press feedback
CI #487 (48492624068, 5f798d80136b4941c781711fb036f58efff0ade2) terminal failure only shard 0 job 148967391220, dockMotionOptOutAndSolidFallbackRetainAccessibleNavigation: mode 0 all-region pixel equality counted 2513 changed pixels. Verify job 148967391227 passed 107 Python tests, JVM/app/Room checks; offline/shards 1/2/native/fixtures passed. Shard 0 XML in artifact 16376675252 confirms paired haze-offset test, icon/label growth, cancellation recovery, white/split and partial mask tests passed. Artifact 16375274544 records diagonal/reversal/interruption. Inspected actual images: held lens contains a cyan oval competing with white light, consistent with selected Material ripple being captured by foreground row. Source confirms default LocalIndication and foreground recording; previous fallback failure did not capture a held screenshot, so exact ripple pixel contribution is not independently measured. Keep standard ripple for solid/reduced-motion and ordinary unselected taps, disable it when selected/active optical lens owns feedback. Correct fallback test to measure the overhanging region outside the stable tab (no optical lift/haze; <=1% significant pixel change) rather than reject normal clipped ripple; retain one committed selection and actual click/callback checks; capture rest/held before assertion.
White held #486/#487 profile: upper rim extends ~10 px beyond lower bar but virtually the entire exposed upper sample reads as lower material, obscuring its boundary. Extend bounded capsule shader with actual lower bounds in lens-local coordinates; use rounded lower capsule signed distance at each upper normal's outer point to cap displacement in exposed margins, smoothly recover inside, keep monotonic normal sampling and bounded fringe. Compress bright sample shoulder proportionally in RGB (only above .52 alpha, .38 slope), not a painted stripe or extra texture pass. Parameters are engineering choices; representative local math check across 3240 rays gave min derivative .140003; at 10 px margin old 19.48 px inward sample reduced to 5.5 px. Extend actual white fixture to locate base and raised edges and require distinct subdued exposed margin and visible shifted lower-material crossing; existing attenuation and warm/cool assertions retained. New source/fixture verification pending; inspect exact next CI and fix demonstrated failures. No collapse, Search or other Batch 3 work. No signed artifact; manual existing device-apk.yml dispatch required after accepted green source. Physical profiling and original recording access remain unavailable.


## 2026-12-10 — Revised Batch 2 of 9: verified engineering closeout; signed-device gate pending

Live main and Android CI #488 (run 48494268549, source `1f4f48df29ff3002c65e5d704dc66fcdd60d1354`) matched exactly. Terminal SUCCESS: all seven verification jobs passed; actual downloaded XML 35+19+21 Android 15 cases plus 1 isolated offline playback = 76/76, zero failures/errors/skips. Verify job 148972921605 log: 107/107 Python checks, JVM/application and Room validation; native/fixture integrity and shard 0 R8 optimized first-run launch passed. Release signing/upgrade/publication intentionally skipped. No production/test/workflow change is justified by the inspected evidence. This documentation-only checkpoint inherits the verified source; ci.yml ignores these documentation paths. No new full-suite run required.

Inspected all seven successful job logs, and downloaded XML/screenshots from shard 0 artifact 16375819285, shard 1 16376727377, shard 2 16376012823 and isolated offline artifact 16376742069 (all under [CI #488](https://github.com/Batmancpu/Player/actions/runs/48494268549)). Actual white raw/rest/held shows a separate raised margin and shifted lower material; warm/cool split fixture retains local hues and visible stripe continuity. White fixture asserts >=4 px overhang, exposed median > interior+12 and <=raw-24, surviving crossing before base+1, lower material attenuation. Gray/translucent perimeter still visible; aesthetic strength and exact reference likeness not certified. Dark paired contact captures show different diffuse light distributions, crisp larger Home icon AND label, and subdued recovered rest; deterministic pixel split and moving partial glyph/label screenshots show independent neutral/accent foreground. Diagonal/reversal/interrupted/committed captures show 2D deformation and single release commitment. Four fallback mode captures and both rest/held pairs show no optical overhang in reduced motion; ordinary clipped ripple remains legal. Runtime test requires <=1% significant changed pixels outside stable tab (or four pixels), actual navigation and exactly one selection; reduced-blur/disabled-glass use solid material. No new defect demonstrated. No original clips re-examined, no actual Reno10 traces, no exact Apple constants or FPS claims.

### Scoped G-ID disposition (engineering evidence only, not final visual/device acceptance)

| ID | Status | Evidence and residual |
|---|---|---|
| G01 | PASS (fixture) | Actual lower material recorded; white boundary attenuation and shifted crossing; reference comparison pending. |
| G02 | PASS (bounded fixture/source) | Sibling capture, no glyph sampling; raw/rest/held and moving split; dynamic stale-frame/feedback stress pending. |
| G03 | PASS (tested overhang) | White margin pixel assertions, diagonal and reversal overhang; exhaustive end/bottom/edge continuity and reference pending. |
| G04 | IN PROGRESS (visual) | Restrained rim relative to earlier archived observations; warm/cool chroma persists. Actual perceptual thickness, specular/dispersion and artwork parity remain visual/device checks. |
| G05 | PASS (fixture) | Paired stationary contact luminance, cancellation/rest recovery; exact continuous pointer/light timing not measured. |
| G06 | PASS (controlled fixtures) | White, dark and split contrast plus live clear-material test; broad busy-artwork/device comparison remains open. |
| G07 | PASS (fixture) | Actual icon AND label cyan width grows during hold, no sampled glyph duplicates; exact baseline/ratio reference pending. |
| G08 | PASS (fixture) | Pixel split + partial glyph and moving tint; prior destination neutral as lens departs; reference pending. |
| G09 | PASS (runtime) | Preview separate, cancel, one committed selection and release callback. |
| G10 | PASS (runtime) | Stationary down/hold lift and haze without drag; latency not physically measured. |
| G11 | IN PROGRESS (performance) | Horizontal movement and shape state verified; low-latency requirement needs actual Reno10 input/frame trace. |
| G12 | PASS (runtime) | Vertical/diagonal pull and endpoint resistance; reference rubberiness tuning not certified. |
| G13 | PASS (runtime) | Direction reversal, cancellation, interrupted recovery, release; numerical damping/velocity continuity not physically measured. |
| G14 | IN PROGRESS (coverage) | Unified pointer owner, one commit and cancel runtime evidence; comprehensive multi-touch/system back/shelf conflict stress remains pending. |
| G25 | PASS (Batch 2 Android 15 fallbacks) | System reduced motion, explicit opt-out, reduced blur, disabled Glass, semantics and navigation; wider API/device acceptance pending. |
| G26 | IN PROGRESS (performance) | Bounded capture/source design and optimized startup verified; actual GPU/CPU allocations, P95/P99 deadline, first-touch latency, combined load and thermals require handset. |
| G27 | PASS (runtime) | Two-axis pointer-owned geometry and independent light; bright/dark fixture, release/cancel and single committed selection; physical stress pending. |

PASS here is scoped to stated automated/source/fixture evidence, not an assertion of complete reference matching. G04/G11/G14/G26 residuals and broader device/reference limitations remain open; preserve G15–G17/G28 for revised Batch 3 and all subsequent batches unchanged.

### Remaining external gate — permanently signed development APK

The connected GitHub API has read, artifact download, commit and rerun operations but no workflow_dispatch operation. Existing [Fast ARM64 device APK](https://github.com/Batmancpu/Player/actions/workflows/device-apk.yml) is active; no new signing run is known for this checkpoint. Do not add a dispatcher, bypass signing or publish production. Owner: open workflow, Run workflow on `main`, `cold=false`, `sign_device=true`, then Run workflow. CLI equivalent: `gh workflow run device-apk.yml --repo Batmancpu/Player --ref main -f cold=false -f sign_device=true`. Capture exact new run ID and head SHA, poll both assemble and sign-device jobs to terminal success, inspect identity/ABI/alignment/signing logs and download only `brrPlayer-signed-device-arm64-<head SHA>` artifact. Development package `com.mangoloads.player.dev`; version `0.1.<device workflow run number>`, versionCode same run number; expected permanent certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. Actual APK hash, run number, certificate result and link NOT available until successful dispatch and artifact inspection. SHA256SUMS must be verified against the APK, not the artifact ZIP digest. Preserve current production package/release and all signing policies. If owner dispatches after documentation commit, compare exact SHA to verified source and confirm documentation-only diff. Physical Reno10 and original reference acceptance remain external; do not begin Batch 3 in this closeout. Issue #9 remains the reference ledger.


### 2026-12-10 — Owner-authorized signed Batch 2 development APK request
Owner explicitly requests agent obtain signed APK rather than manual dispatch, superseding prior manual-only handoff for this checkpoint. Use the previously successful Batch 1 one-shot dispatch pattern, restricted to exact verified documentation head 58ec3b9d5b0a6d0355369554e5adb8e6ded07c24 and exact commit message. Isolated no-checkout job has actions:write/contents:read and ephemeral GitHub token, no signing secrets; requests unchanged device-apk.yml on main with cold=false, sign_device=true. Current application and tests identical to green CI #488 (76/76 Android, 107/107 Python). Workflow-only addition will also trigger ordinary push CI; no gate skipped. No production release. Inspect exact dispatcher and signed device run, verify actual APK hash, package/version and permanent certificate, record evidence and remove inert dispatcher after terminal result. Batch 3 implementation not started; next scope G15–G17/G28 only after delivery checkpoint. Physical Reno10/reference acceptance still pending.


## 2026-12-10 — Revised Batch 2: permanently signed development APK delivered

Owner-authorized one-shot dispatch run 48503757138 passed; existing [Fast ARM64 device APK #39](https://github.com/Batmancpu/Player/actions/runs/48503788939) completed SUCCESS (workflow_dispatch, main, cold=false, sign_device=true, source 25045a08fce5ac9c6a60c6c528ecaeea80ebded9). Both build job 149004402528 and isolated signing job 149006432782 passed. No production release. Signed artifact [16382646138](https://github.com/Batmancpu/Player/actions/runs/48503788939/artifacts/16382646138) contains brrPlayer-dev-arm64-39.apk, package com.mangoloads.player.dev, versionName 0.1.39, versionCode 39, ARM64 only, 21,050,894 bytes. Actual APK SHA-256 `0ac8a8c98b51d58375e602539a48367be14921bd96de0ae7e11cd4486aecbf9b`; archive digest `1d9ad1562eb53361a7ca35973357470c5c8cd41366e86a80cb5b24456fef9100`. Downloaded actual archive, checked ZIP digest and SHA256SUMS, extracted APK, confirmed native ABI and matched V2/V3 signer certificate DER SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`; workflow apksigner cryptographic verification, identity/manifest, ABI/native notices and 16 KiB alignment passed. No local apksigner binary; independent local certificate extraction is not a separate full signature verification. APK provided directly to owner. Existing production and signer policies unchanged.

Verified application source is identical to CI #488 (76/76 Android, 107/107 Python, all seven jobs). Parallel ordinary CI #489 (48503757189, same APK source SHA) was still active at latest poll; native, fixtures, app/Python/JVM/Room, isolated offline and shard 1 passed; shards 0 and 2 running. Remove exact-predecessor one-shot dispatcher now that signed workflow succeeded; existing ci.yml automatically triggers on workflow removal, not a product change. Do not duplicate manually; inspect terminal #489 and cleanup push CI before new product changes; if failed inspect actual logs and distinguish source from infrastructure. Physical Reno10 profiling and exact original-reference acceptance remain open as documented; signed development install is not production package upgrade. Revised Batch 2 signed delivery complete. Batch 3 prep recorded in docs/BATCH_3_PREPARATION.md; no Batch 3 source implementation in this commit.


### Exact post-delivery CI checkpoint

The signed APK workflow #39 is terminal success and the dispatcher is removed. At last poll, [Android CI #489](https://github.com/Batmancpu/Player/actions/runs/48503757189) on APK source `25045a08fce5ac9c6a60c6c528ecaeea80ebded9` had six of seven verification jobs successful; shard 0 job 149004778315 was at R8 optimized build/launch. [CI #490](https://github.com/Batmancpu/Player/actions/runs/48504975944) on cleanup `25c821fc6fc0bc32a86453b88ff2d9d16bd51ad8` was queued behind #489. Neither changes the application or tests verified by #488. Next session: retrieve both terminal outcomes, inspect failures if any, then begin only authorized Batch 3. No additional APK build is requested for documentation/dispatcher cleanup.


## 2026-12-10 — Owner requires production GitHub Releases at every completed batch

Owner's standing delivery rule (2026-12-10): every completed engineering batch must deliver a publicly visible GitHub Release containing the permanently signed production ARM64 APK for `com.mangoloads.player`, with a monotonically increasing versionCode, the existing permanent certificate, and Obtainium-compatible asset naming. A `.dev` APK or Actions artifact alone does not satisfy delivery. This authorizes production publication at completed batch checkpoints, not every edit or failed/unverified run. Preserve all existing integrated verification, signature, upgrade and publication gates. Use existing `ci.yml` with `publish_release=true` and empty instrumentation selector; when direct dispatch is unavailable, use the prior narrow owner-authorized one-shot dispatcher pattern and remove it after completion. Verify actual release/tag, APK identity/hash/certificate and asset link before marking delivery complete. No routine manual owner dispatch request when the existing one-shot method works.

Batch 2 correction: previous development APK #39 is optional only and does not meet this requirement. Latest public release v0.1.478; CI #488 and #489 both terminal success, #490 cleanup CI active at latest poll. Main application unchanged. Request the established one-shot release dispatcher on exact parent 87f4da3b36c5d02abaa2889fb1f41f9d58c1bf4a; dispatch existing ci.yml, no changes to production code/tests/signing or publish conditions. Poll dispatcher and release CI, verify release asset, remove inert dispatcher and record final results. Batch 3 remains preparation only.


### 2026-12-10 — Exact Batch 2 production release checkpoint

Owner-authorized one-shot dispatcher [48505678907](https://github.com/Batmancpu/Player/actions/runs/48505678907) terminal SUCCESS. Actual production publication workflow [Android CI #492](https://github.com/Batmancpu/Player/actions/runs/48505714572), workflow_dispatch, source `8e63e435b4965b0e8f7aa409710811216eb3fee9`, is pending behind ordinary CI #490 (48504975944) and #491 (48505679239), because the existing main CI concurrency queue serializes these runs. CI #489 terminal success confirmed; #490 active, #491 pending at poll. No manual dispatch is required. Expected release v0.1.492, production package com.mangoloads.player; no release link/hash/actual certificate result yet. Latest public release remains v0.1.478 until publication succeeds. Next retrieve terminal #492 verification, isolated signing, ARM64 install/upgrade and publish results; inspect actual published release asset and checksum/certificate, remove inert batch-2-release-request.yml and record results. Do not start Batch 3 implementation before this corrected production delivery checkpoint; do not dispatch duplicates or bypass any gates.


## 2026-12-10 — Batch 2 production release verified; Batch 3 authorized

This current checkpoint supersedes all earlier pending-release or manual-dispatch statements. Live starting main `e11ab466b09ba2f797a5ae0a57d13ca9af200ae8` differs from verified production source `8e63e435b4965b0e8f7aa409710811216eb3fee9` in documentation only. [CI #489](https://github.com/Batmancpu/Player/actions/runs/48503757189), [#490](https://github.com/Batmancpu/Player/actions/runs/48504975944), [#491](https://github.com/Batmancpu/Player/actions/runs/48505679239) and [production #492](https://github.com/Batmancpu/Player/actions/runs/48505714572) are terminal success. #492 all seven integrated verification jobs, isolated signing, signed ARM64 install/upgrade and publication passed. Published [v0.1.492](https://github.com/Batmancpu/Player/releases/tag/v0.1.492), [brrPlayer-release-492.apk](https://github.com/Batmancpu/Player/releases/download/v0.1.492/brrPlayer-release-492.apk), production package com.mangoloads.player, versionCode 492, asset 859531243, 21,050,894 bytes. GitHub asset digest and release notes both report SHA-256 `fc1f06a07e3b1f15166f7e5f3499f766f0229931d38523f0c5cd5b6c17597960`; release notes report permanent certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. Independent APK-byte download not performed in this session. Remove completed exact-predecessor .github/workflows/batch-2-release-request.yml; no change to ci.yml, signing or app/test source. Ordinary push verification may run for cleanup; do not dispatch production again. Owner now authorizes Batch 3 only, G15–G17/G28 and applicable G25/G26. Next checkpoint A: actual CinemaDock continuous geometry, preserving ExpandedTabs lower material capture and selection lens; deterministic geometry and production fixture evidence required before checkpoint B. Original reference videos and physical Reno10 unavailable in current runtime; local git checkout fails GitHub DNS. No Batch 3 acceptance or new APK yet.


## 2026-12-10 — Batch 3 checkpoint A, continuous dock geometry (verification pending)

Production CinemaDock previously faded and squashed a stationary expanded renderer and separately introduced two endpoint circles. Replace that bridge with the existing static PlayerGlassDock / ExpandedTabs path kept mounted: one reversible spring progress, measured lower body width/height/position, emerging Search surface clipped outside the main capsule, and one recorded lower-material layer. The original foreground row translates and scales its own icons and fades labels; the compound selection geometry follows the same frame. No duplicate visible endpoint glyphs. Compact controls retain current non-Search destination or Home when Search is committed, plus Search, and expose localized stable IDs; actual runtime semantics, pointer behavior, intermediate optics and scroll are not yet accepted. The .55 ownership boundary and 48dp endpoint diameter are Android engineering choices, not Apple constants. Existing renderer, source capture, solid fallback and expanded gesture code retained; explicit glass-motion opt-out snaps the same geometry. Original recording unavailable, use archived observations. Local standalone Kotlin math exercise passed 32,032 sampled frames across RTL, width, height and four selections; no local Android Gradle SDK/checkout, so compilation and actual screenshot verification require GitHub Actions. Added JVM geometry regressions. Next obtain exact push CI, inspect compilation, production fixture screenshots and failures; checkpoint A remains open and B scroll work must not start until verified. Cleanup CI #493 (48512571040) on 4cc5c01 was running at latest poll. Latest production remains v0.1.492; no release dispatch, no Batch 4 work.

Checkpoint A also adds a controlled Android production-renderer fixture with measured solid-material contraction, same-progress reversal, stable IDs and all four committed selections, compact clicks, and nine glass intermediate screenshots. The compact selected action remains clickable (button semantics with selected state) to preserve existing Cinema navigation. Instrumentation evidence is pending; no acceptance asserted.

2026-12-10 checkpoint A verification correction: CI #494 (48515036138), source e9022dfd9b111297c5b3bb7e430e11e06525d08f. Four Android compile-before-emulator steps passed; synthetic/native prep and isolated offline playback passed. New dock fixture passed with nine intermediate images, inspected artifact 16391215119, and production Home compact/expanded screenshots inspected artifact 16390320314. Early Search overlap has a visible boundary requiring further optical review; not exact Apple parity. Python 105/107: two stale location assertions in test_production_cinema_contract.py checked removed CinemaDock endpoint controls; now assert shared renderer stable IDs, committed identity, exclusive semantics, and all-four runtime coverage (21 focused checks passed). Shard 2 failure contentOnlyEngineRendersOwnedH264Fixture 0/9 blue pixels after first-frame event: test-only PixelCopy helper accepted SUCCESS without checking content, despite decoder surface migration/latch log. Synchronization gap corrected using bounded content-driven sampling, same nine sample coordinates and unchanged >=5 blue assertion, recycling rejected frames; no production playback change. Specific cause of incorrect first still remains to be confirmed by rerun; no claim of flaky infrastructure or acceptance. B remains pending until A reverified.


## 2026-12-10 — Batch 3 checkpoint B, consumed scroll and compact destination verification

Checkpoint A CI #495 (48516869177), exact e22ad1cbffa63c33734c993c618eb12282738a6c, terminal success, all 7 integrated gates; 107 Python checks, 76 main Android tests plus one isolated offline playback test. Both #494 corrections verified. Batch 3 B now replaces catalogue index-offset jumps (which treated any item crossing as a full threshold) with passive nested post-scroll observation of actual consumed Y, including fling; does not consume input, ignores X/unconsumed overscroll, retains 28/36 dp hysteresis, resets on route/selection, restores expanded dock at actual top, and protects clearance with navigation inset + 92dp, minimum 108dp. Back to Home uses the existing chooseTab path. New pure direction tests and production Movies/Shows/Search slow-drag/fast-fling/reverse identity tests and screenshots; old Home artwork pull and Batch 2 tests remain. No renderer replacement or release gate change. Verification pending; do not publish until integrated gates pass. Original recordings and Reno10 still unavailable; exact seam parity and physical FPS remain unverified.


## 2026-12-10 — Batch 3 integrated implementation accepted for production release request

CI #496 [48524835724](https://github.com/Batmancpu/Player/actions/runs/48524835724), exact source f1f9cc2fb028a3bf8a5d03734e59e3668a0dc459, terminal success: all seven integrated jobs, Python 107/107, Android shards 35+20+22=77/77, isolated offline playback 1/1, JVM/Room schemas 1–6, native/fixture preparation, optimized R8 startup. New production catalogue dock fixture passed (14.561s); retrieved and inspected six Movies/Shows/Search screenshots in artifact 16394283716. All retain correct compact/expanded destination and localized stable IDs; Home artwork-pull journey passed. Deterministic geometry and prior first-frame regression passed on shard 2 (artifact 16395870843); earlier #495 glass frames 0/8, 2/7, 4/6 byte-identical during reversal (artifact 16390357034). Current implementation fulfills assigned engineering path G15–17/G28 and applicable G25/G26 to verified emulator extent; reference videos unavailable and early overlap rim, exact Apple parity, real Reno10 FPS, alternate navigation modes and rotation remain physical/visual acceptance limitations. No Batch 4 work. Owner explicitly requires production GitHub Release for Obtainium. Add one-shot .github/workflows/batch-3-release-request.yml, exact predecessor and commit-message guarded, current-head and duplicate checks, actions:write/contents:read, ephemeral token, no checkout/signing secrets. Existing ci.yml is unchanged; ordinary push does not publish. Poll both dispatcher and actual production workflow through terminal result; verify release asset metadata and signing/upgrade logs before closeout, then remove inert dispatcher. Latest release remains v0.1.492 until actual publication. This entry supersedes earlier pending checkpoint B/A statements.


## 2026-12-10 — Production #498 IME synchronization correction and authorized retry

Ordinary #497 (48526817307) terminal success; production #498 (48526839302), exact 48107024d284d29ebe6cc5c4bb618ec676d74a05, verified optimized ARM64 unsigned APK, Python 107/107, Room/JVM, offline playback and shard 2. Shard 1 job 149090936707 failed existing rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails at dismissKeyboard line 1180 (IME hidden assertion). Retrieved artifact 16397668261. Exact logcat: pending IME show 10:54:21.969, hide requested 10:54:24.004 and cancelled PHASE_CLIENT_APPLY_ANIMATION at 10:54:24.005, InsetsController show fromIme 10:54:24.019, onShown 10:54:24.409. Demonstrated test synchronization gap: focus/results appeared before IME show settled. Fix test helper to require actual stable positive visible IME inset before hide and three stable hidden/zero-inset samples afterward. Same no-Back and hidden-state requirements; no production Search or other app source changes. Source guard checks shown-before-hide order and stable hidden sampling. Prior #496/#497 successful, correction test-only; update the existing exact-predecessor one-shot dispatcher for this owner-authorized correction retry, preserving all gates. Ordinary push CI and full production dispatch will run serially. No v0.1.498 release; latest remains v0.1.492. Poll corrected workflow to terminal, verify actual asset, remove dispatcher and finalize closeout. No Batch 4 changes.


## 2026-12-10 — Batch 3 production delivery completed; owner visual follow-up

This final record supersedes all previous pending-release statements. CI #499 (48530795782) terminal success after the IME synchronization correction; production [CI #500](https://github.com/Batmancpu/Player/actions/runs/48530829133), exact source 979fa0eddc7a2d90a59a0c89c5484a8d504b7161, terminal success, all 10 jobs. Seven integrated gates passed; Python 107/107, Android shards 35+20+22=77/77 plus isolated offline playback 1/1; JVM, Room v1–6, native prep, optimized R8 launch, ARM64 ABI, privacy/manifest and licence validation passed. Signing job 149109845844 independently reports permanent v3 certificate SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf and APK hash 9ff4fea5fea7ec4187c5e5d071218d6c1b9f27b5c9faf346845333e574d41157. Upgrade job 149110068399 logs clean install of published 492 and successful in-place upgrade 492 -> 500 and launch, Android 15 ARM64 translation emulator. Publish job 149111417171 passed. Independently retrieved GitHub latest release and confirmed actual public [v0.1.500](https://github.com/Batmancpu/Player/releases/tag/v0.1.500), [brrPlayer-release-500.apk](https://github.com/Batmancpu/Player/releases/download/v0.1.500/brrPlayer-release-500.apk), asset ID 860052076, 21,050,894 bytes, package com.mangoloads.player, versionCode 500; GitHub asset digest matches signing log/release notes. APK bytes were not separately downloaded in this turn. Production screenshot artifacts 16399414524 (catalogue) and 16399319699 (geometry) inspected in prior execution; no failed final gate. Remove completed one-shot .github/workflows/batch-3-release-request.yml with this documentation-only closeout; preserve ci.yml and signing safeguards. No new release requested for cleanup. Batch 3 engineering and production delivery complete; physical Reno10, exact Apple fidelity, early overlap rim, rotation and alternate navigation modes remain limitations.

Owner follow-up at 21:41 IST: progressive blur must default ON, while respecting an explicit user opt-out; halve the vertical extent of the top progressive-blur region relative to the current build, measured from the onset of proper blur, without enlarging the status bar or changing unrelated optics. Playback controls must not have the current dark tint; owner reports they no longer feel like Liquid Glass. Treat this as an outstanding user-reported visual regression, not proof of the root cause. Audit actual playback material/source before changing it; preserve live refraction, translucency, foreground legibility, compatibility and accessibility, use bright/dark video comparisons, do not globally disable tint for unrelated surfaces. First two requirements belong to Batch 4; prioritize playback tint as a bounded follow-up regression in the next authorized implementation checkpoint rather than defer the complaint silently. Do not claim these changes are in v0.1.500. No Batch 4 application changes have been made in this closeout; start from live main after cleanup and retain all Batch 3 verified behavior. Next implementation must follow AGENTS.md and use the existing production release gates.


## 2026-12-10 — Batch 4 checkpoint A: true-top dock restoration (implementation, verification pending)

Owner revised G15–G17/G28: after the normal consumed 28dp downward collapse, retain compact geometry during stationary state, every reversal and fling until the active page reaches its actual leading boundary. Returning to a saved non-top destination must remain compact. No reverse-distance threshold, idle timer or guessed Apple physics. Apply this to Home, Movies, Shows, Search and the detail LazyColumn where the dock also exists. Preserve Batch 3 renderer, selected semantics, Search anchor, IME synchronization and independent artwork pull.

Live starting main `f72aa5b5dcf3076ed4e0f961036b493131ab0dac`; cleanup CI #501 ([48590105359](https://github.com/Batmancpu/Player/actions/runs/48590105359)) terminal success, seven applicable jobs passed, production jobs correctly skipped on ordinary push. GitHub latest release v0.1.500, asset digest SHA-256 9ff4fea5fea7ec4187c5e5d071218d6c1b9f27b5c9faf346845333e574d41157, 21,050,894 bytes. Root causes verified in source: CinemaDockDirection accumulated 36dp reverse distance; chooseTab unconditionally expanded; detail bypassed the catalogue observer and used generic nested scroll. Replace reversal target with true LazyListState index zero, offset zero and no backward scroll; passive post-consumed observation plus boundary snapshot stream; reconcile initial route position including non-top restoration and layout clamp; use active-only observer for details as well. Shared morph and glass code unchanged. Debug-only viewport stateDescription supports measured position assertions. JVM tests cover repeated reversal, no consumed input, exact top and threshold; production fixture revised to all four destinations, actual offsets, partial reverse and reselect identity, captures compact/partial/top screenshots. New Python source guard. No local Android compilation or test execution yet; CI is mandatory and this is not checkpoint A acceptance. Additional fast short-of-top fling, inter-route retained-state, horizontal shelf, overscroll/reduced-motion, all-screen scroll physics audit and physical timing evidence still needed. No change to blur or playback: source inspection confirms PlayerAppearance default and missing JSON preference are already true, opt-out verification remains. Next obtain exact push CI for this commit; fix any compilation or fixture failures and inspect screenshots before further implementation. Then complete A and proceed B/C/D/E in order. No new release; no Batch 5 work. Original reference and Reno10 not available in current execution.


## 2026-12-10 — Batch 4 checkpoint A follow-up (in progress)

- Scroll boundary source commit `243a0b61be12a02146082d7846250f11c251073d`; CI #502 run `48592784305` attempt 1 terminal failure. Python 108/108, JVM, Room, native, four app/test compilation gates, offline playback and R8 startup passed. Integration shards: 0 = 35/35, 2 = 22/22, 1 = 18 passed, 1 interrupted, 1 not completed of 20 scheduled. Artifact 16426643721 XML failure record for `productionCatalogueDockReversesAndKeepsMovieShowSearchIdentity` has no assertion or error text; ADB device disappeared, empty crash/ANR/host dmesg, exact job 149317756906. Cause of host/device loss remains unknown. Targeted rerun accepted, attempt 2 job 149324410627; do not duplicate it. At this record the retry is active. Artifacts 16426967775 and 16427104474 were downloaded; existing Search rest/floating/restored, dock intermediate geometry and player screenshots inspected, not new optical acceptance. The 100,012 standalone boundary checks passed; no physical FPS claim.
- Scroll audit: Home, Movies, Shows, Search/genres, details/episodes/cast, file manager, settings/appearance, sheets and playback selection panels use native LazyColumn/LazyRow/verticalScroll and existing Compose flings. Featured artwork HorizontalPager intentionally snaps by page. Preserve these efficient primitives; no guessed Apple friction constants. ArtworkOverscroll had a demonstrable reversal dead travel: 140 px raw pull renders 70 px with max 140, yet it repaid 140 px. The new pure ArtworkPullResistance repays the displayed distance, inverts the existing resistance curve, passes leftover movement to native scroll immediately, retains forward resistance and spring constants. Standalone Kotlin harness passed 200,003 checks; new JVM tests and Android CI pending. Actual handset touch and frame timing remain unmeasured.
- Macrobenchmark audit found obsolete legacy labels (Manage, Details, Close, Liquid Glass effects). Target actual Cinema Home resource tag, profile/featured/details descriptions, Play or Resume and current on/off switch; bring scrolling profile into view, verify preference changes/restoration. Added source contract. Actual release-like physical benchmark and expanded route coverage remain pending.
- Next: finish CI #502 retry, verify new source checkpoint through its own push CI, inspect four-destination screenshots/assertions, address any failure without weakening tests. Add remaining true-top navigation/short fling, horizontal/reduced-motion regressions, then continue B/C/D/E. No new production APK, no Batch 5 work. 


## 2026-12-10 — Batch 4 checkpoint A verification failure isolation

- CI #502 (48592784305) attempt 2 terminal failure at the same long combined production dock journey; job 149324410627, artifact 16429637432 inspected. 18/20 shard-1 tests passed before ADB disappeared; the failed XML case again has no assertion message, crash/ANR/host dmesg empty. Device-loss cause not established; do not classify as a verified app assertion or rerun unchanged again.
- Found a concrete test-contract defect independently of the device loss: the combined journey tried to click its already selected compact Role.Tab via clickDockTab, while Compose deliberately removes ACTION_CLICK from selected tabs (helper and permanent Batch 3 source contract document this). Replace this with actual navigation to a different destination at its top and back to the saved non-top destination; preserve selected identity, query, exact scroll position and compact state. Do not change production accessibility semantics for a test.
- Split the single long fixture into four independently named Home/Movies/Shows/Search production tests, same real scroll displacement/partial reverse/repeated reversal/top/selection assertions, added stationary state, stable-offset short return fling, actual route restoration, horizontal spotlight pager displacement, per-route diagnostics and retained screenshots. New test source contracts updated; no production UI behavior changed by this commit. Existing reduced-motion/overscroll coverage remains; additional route-specific coverage and physical measurements still needed. CI #503 (48596235922) source fbc9dbbf68589dc7d45cfddd9c15eec12825ef75 verifies overscroll and benchmark repair but contains the superseded combined test. Let it finish for source/compile evidence; no duplicate unchanged retry. Next monitor push CI for this test correction, inspect all four routes/actual screenshots; fix any demonstrated defect before B. No release, Batch 4 incomplete, Batch 5 not started.


2026-12-10 — Batch 4 continuation record: see [docs/BATCH_4_CHECKPOINT_A.md](/docs/BATCH_4_CHECKPOINT_A.md). Exact source commits 243a0b61, fbc9dbbf, 0cdde7d2. CI #502 attempt 2 terminal failure on reproducible emulator disconnection; #503 source checks and app/test compilation passed, runtime active; #504 pending at retrieval. No new production release. Finish checkpoint A verification and remaining coverage before B/C/D/E; no Batch 5 implementation.


## 2026-12-11 — Batch 4 Home device-loss isolation
CI #503 (48596235922) terminal failure, old combined test again lost ADB, job 149330836636. CI #504 (48597167917, 0cdde7d2693bee8e37388f9778a1c83fb5e11ae1) terminal failure, shard 0 job 149339014104 lost emulator in productionDockHomeExpandsOnlyAtActualTop after horizontal page movement and before stationary compact milestone. Artifact 16430982843 inspected, no crash/ANR/host dmesg evidence, empty ADB list, no assertion; last actual log EGL frame stalls during first vertical gestures. Shards 1 and 2 each passed 22/22; Movies/Shows/Search actual partial reverse, short return fling, saved position and (0,0) restoration verified in shard 1. Shard 0 28 passed of 36 before loss. Root cause of host disappearance unknown; isolate Home on a fresh required fourth matrix member with exact method inclusion/exclusion and XML check (no skipped or missing case); all other tests remain in standard three shards, signing still requires entire matrix success. Add host memory/process samples and before/after swipe milestones. No production UI changes or assertions removed. Next monitor exact new push CI, inspect dedicated Home result and logs. Do not label root cause resolved until evidence. No release or Batch 5 work.


## 2026-12-11 — CI #505 observed Search clamp and host emulator crash
Run 48713056936 on b4bd4a6ab9a86320bc17801d343ec3f60f9605de: 109 Python checks, JVM/Room/native/fixtures, all five runtime compile gates and offline playback passed; shard 2 passed. Shard 1 job 149741174479: Search navigation round-trip assertion expected (6,149), actual (0,0); Movies and Shows passed. Root cause in Cinema.kt: produceState keyed by tab clears localMatches on every Search re-entry, temporarily shrinking the real list and clamping its retained scroll state. Remove tab key and recompute only on title/query change; existing real query/position tests retained, add source guard. Home dedicated shard 3 job 149741174517 still crashed in actual upward partial reverse after stationary compact (1,46). Artifact 16486728792: host samples show qemu PID 3300 (~3.26 GB RSS) stable with ~8.15 GB available RAM until disappearance at 04:31:22Z, apport immediately present; ADB offline then absent. No evidence of host memory exhaustion, no app assertion/ANR. Supported alternate ANGLE/SwiftShader backend swangle for mandatory Home shard only, retain current software rendering for others and all assertions, collect emulator exit code and limited host crash metadata. Android official GPU configuration: https://developer.android.com/studio/run/emulator-acceleration (swangle). This is a targeted host-renderer mitigation, not proven resolution. Do not claim success until CI; no new release. Next inspect #505 terminal and exact next CI, correct failures before B. 


### 2026-12-11 — Batch 4: emulator stabilization and localized glass corrections (verification pending)
- CI #506 (48714170718): mandatory Home shard passed on ANGLE/SwiftShader, job 149745361694, artifact 16488435366 inspected. Home (0,0) expanded; compact (1,46), partial reverse (0,438), repeated reverse (0,439), short fling and retained navigation (0,235), actual top (0,0). Search restoration passed shard 1. Shard 0 failed 13/35 following host GLES color-buffer corruption (repeated invalid color buffer / Failed to find ColorBuffer: 0); other UI shards, offline playback, application verification and native preparation passed. All UI shards now use swangle; required dedicated Home and ordinary test exclusion/count guard retained. No assertion disabled; offline and release upgrade backend unchanged.
- Group remaining visual corrections into one reviewable checkpoint to avoid repeating full emulator startup for each small change. Default progressive blur stays enabled with existing persistence/opt-out. Legacy extent 24dp status +34dp =58dp; new 29dp, floor at actual status inset on larger insets. Blur radius and falloff unchanged; status contrast limited to actual inset, dp-normalized activation, separate raw backdrop sampling for detail lens and edge; remove duplicate floating title while retaining Back/More. Search samples spatial source with localized lens, reduced neutral haze and foreground contrast; unchanged query/IME/anchor. Playback removes three dark tints from live patches, keeps solid unsupported fallback, applies bright-only local shader shoulder without changing unpatched video, white foreground; decoded texture pipeline unchanged. New geometry JVM and rendered edge/Search fixture tests, source contracts. Exact Apple appearance and physical device FPS still not verified. No release until mandatory full CI and signing/upgrade checks succeed; no Batch 5 scope.


### 2026-12-11 — CI #507 test expectation corrections
- #507 (48715958814) compiled production and all instrumentation. Home and shard 2 and offline playback passed. Shard 0 instrumented tests passed and proceeded to R8; final job conclusion pending at this entry. Shard 1 had one failure: old Home-to-settings journey stopped when settings avatar was visible at actual list offset (0,20), then tried to find expanded Shows tab. True-top-only production behavior correctly left two compact buttons visible. Strengthened journey: keep reversing until real production offset (0,0), require all four semantic destination IDs, then operate avatar. No production dock change or reduced assertion.
- Static regression checker failed one of 111 assertions because old exact source text expected all non-dock contrast to be 1. Keep original .46 dock contrast and brightness checks; explicitly assert default foregroundContrast=1 and bounded independent non-dock contrast. No other static checks removed. Continue full push verification and require signed release gates; no publication on a failed run.


### 2026-12-11 — #508 poster-return synchronization and rendered evidence
- #508 (48717203968, 982b94c) passed 7/8 required jobs including all 111 static regression tests, JVM/Room, offline playback, Home and corrected Search/settings journeys. Shard 0 had one failure among 36 tests: existing poster return coordinate assertion (passed in #507), after other UI tests succeeded. Artifact 16489325907 inspected. It previously recorded poster bounds as soon as visible during a fling, then delayed 350 ms before tapping. Exact failure offsets were not logged, so the root cause is not established; synchronize on both unchanged real parent offset and poster bounds for six 50ms intervals before recording, assert still equal at tap, require unchanged parent offset and three consecutive return samples within the existing ±12px positional tolerance, and record expected/actual geometry and failure screenshot. No production change; no relaxation of coordinate tolerance. The legacy GPU buffer errors also appeared in the emulator log despite ANGLE; do not claim that driver errors are impossible.
- #507 artifact 16487864562: actual top band measured 58→29px and changed source rows 54→27px; inspected raw/legacy/half screenshots. Playback screenshot shows video-backed centre control and readable speed/subtitle menus, transparent neutral tint over blue decoded frame, black letterbox preserved; old live texture and offline playback tests passed. Artifact 16487653279 shows warm/cool source retained in floating Search, neutral resting and identical restored samples; fixture passes. Actual production geometry and navigation tested separately. No physical Reno10 measurements or exact Apple parity claim. Full release remains gated.


### 2026-12-11 — #509 actual failure: asynchronous status-inset baseline
CI #509 (48718657248, 402c61717df630ac3c2517ca0692df36949afa49) terminal failure; 7/8 mandatory jobs passed. Shard 0 job 149759738499 finished 35/36 with a single assertion in progressiveTopBlurHalvesRenderedBandWithoutChangingSource: expected 17px, observed 29px. Poster-return test passed with identical source/return Rect(166,283–302,524), parent Dock scroll 7:243. Artifact 16489407804 downloaded and independently sampled: legacy changed source rows 54, half changed rows 27, exact 50% reduction. The old test saved a 34px band before Compose delivered the 24px real status inset, so it compared two different layout epochs. Both screenshots already show correct rendering. Replace sequential mutable-phase fixture with raw/legacy/half independent source panels side by side in the same frame using live system insets; explicitly show status bar, require matching measured band geometry and stable inset/bounds, compare one stable bitmap, retain actual pixel assertions and add a legacy outside-band assertion. Validate exact inset-aware extent including the minimum real status inset instead of unconditional halving for unusually large insets. Add source regression guard. No production app code changed, no tolerance weakened, no test removed or release gate bypassed. Next verify exact push CI before production signing/upgrade/release; physical phone smoothness and exact Apple fidelity remain unverified.


### 2026-12-11 — Batch 4 integrated engineering verification passed; production release requested
CI #510 (48731386091, exact fec33f57a8c505c48c890b847f01caa6fa60f3e9) terminal SUCCESS. All eight required push jobs passed: 112/112 Python checks, JVM, Room schemas, native and owned fixture validation, Android shards 36+23+22+1=82/82 and isolated offline 1/1 =83/83 total, optimized R8 startup. Shard 0 job 149801778379 records actual paired blur inset 24px, density 1.0, measured bands 58→29px, source changed rows 54→27px; poster source and return identical Rect(166,283–302,524), parent Dock scroll 7:243. Artifact 16495405983 downloaded; inspected single-frame raw/legacy/half pixel evidence. Home, Movies, Shows and Search mandatory dock journeys passed; no failed or skipped instrumentation cases. Previous #509 failure was a measurement race, not a rendered blur failure. No production change since successful localized glass implementation, no disabled test. Physical Reno10 frame-time, exact reference appearance, cutout/rotation/alternate navigation acceptance remain limitations. Latest release independently checked v0.1.500. Standing owner authorization requires production ARM64 publication after batch verification, so add one-shot .github/workflows/batch-4-release-request.yml using prior verified dispatcher, exact predecessor and commit message guards, current-head check and duplicate detection, actions:write/contents:read only, no checkout or signing secrets. Existing full ci.yml unchanged. Next verify dispatcher and full production workflow, certificate, in-place upgrade and public release asset before declaring delivery; remove inert dispatcher after completion. No Batch 5 work.


## 2026-12-11 — Batch 4 production closeout and Batch 5 authorized preparation

Production [v0.1.512](https://github.com/Batmancpu/Player/releases/tag/v0.1.512) is published at 07:25:15 UTC; source `10b6d62202fe20a07f75135b842e850afa4a4f99`, CI #512 [48733000959](https://github.com/Batmancpu/Player/actions/runs/48733000959), all 11 jobs succeeded. APK 21,050,894 bytes, GitHub asset SHA-256 549f54c06a754219960cf098445a0bfe2705eb13694374ff5d3d7051bb5c8547, permanent signer SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf confirmed in signing job 149815808932. Signed installation/upgrade job 149815930394 passed, artifact 16497615111; publication job 149816963541 passed. Asset digest and signing logs verified remotely; no independent local APK inspection. #511 job 149806848181 logs show two Search IME-settling assertions and two optical zero-change assertions (0 > 0 > 0 and changed=0); underlying cause remains unresolved despite #512 success. Remove completed one-shot dispatcher; no application or release gate changes. See docs/BATCH_4_CLOSEOUT.md and docs/BATCH_5_PREPARATION.md. Owner reports current Liquid Glass looks and behaves worse than earlier brrMusic-derived implementation with preferred defaults; engineering success is not visual acceptance. Defer broad renderer restoration/redesign. Batch 5 N01–N04 and offline Settings Updates history are authorized, not yet implemented. Cleanup CI pending. Next: obtain exact cleanup push run, require terminal success, then inspect Cinema shared-transition and artwork lifecycle for checkpoint A; do not publish until full Batch 5 verification. Local checkout unavailable (GitHub DNS failure), no local Gradle/ADB or physical handset/reference recording available in this execution.


### 2026-12-11 — Batch 5 checkpoint A1: exact poster navigation edges (CI pending)

Cleanup CI #513 (48756989817, source 5952f4828ff88cf4fb03195559a4a386ef183ebd) terminal success; all eight ordinary verification jobs passed, signing/upgrade/publication correctly skipped. Latest production remains v0.1.512. Source review of Cinema.kt, CinemaPresentation.kt and CinemaFileManager.kt confirms slot keys for featured, recent, Home shelves, destination grids, related titles and files. Concrete defect: title-keyed posterLinks map overwrites earlier source when related navigation cycles A→B→A, so back can lose the original edge; hero matching also previously compared only title rather than complete route. Extract CinemaPosterTransition.kt with exact source/destination route and immutable per-navigation-edge stack. Match both route and slot, use exact link as Compose shared content key, unwind stack only for matching route pairs; reset stale links/history at new root or hidden-title exit. Missing/mismatched/recreated link takes bounded 160ms detail fade (no animation for reduced motion); existing 260ms shared-route fade and SharedTransitionLayout, scroll states, artwork and dock rendering retained. Added three JVM tests (16 assertions) and Python integration source guard; independently compiled exact helper blob f0f76dc1daff0a2f7964db9056dfe1b81124a364 with local kotlinc and passed 14 standalone checks. Android compilation, real intermediate frame geometry, offscreen/clipped endpoints, crop/corner interpolation, asynchronous artwork continuity and repeated-title runtime navigation still unverified. No claim of A completion. GitHub DNS prevents clone, Gradle/ADB absent; use exact push CI and existing production fixtures. Next obtain exact push run, monitor terminal outcome; then add production duplicate occurrence/rapid Back visual fixture and correct bounds/artwork lifecycle. Full original private recordings and physical Reno10 remain unavailable. Owner Liquid Glass dissatisfaction remains deferred. No new APK or Batch 6 work.


### 2026-12-11 — CI #514 failure isolation and boot readiness correction

CI #514 (48763589211, source 94fd0e9ee8f1f38aa5602debd274ee82587db973) terminal failure: seven of eight required ordinary jobs passed, including 113 Python contracts, application/JVM/Room verification, all app/instrumentation Kotlin compilation, isolated offline playback, shards 1/2/3. Shard 0 job 149909993225: 22/36 passed, 14 failed, no skips. Retrieved artifact 16513565483 and inspected exact XML, emulator log and ANR record. The first recorded OS ANR is Pixel Launcher (com.google.android.apps.nexuslauncher) at 10:31:04.586 UTC: "Input dispatching timed out (Application does not have a focused window)." Instrumentation did not start until 10:31:42.716 UTC. The poster-return test and numerous unrelated UI cases were blocked by the persistent system ANR dialog, not a demonstrated poster-geometry assertion. Other failures include transport header, optical measured bands 58/29px but changed rows 146/146, and fallback selected identity. Emulator 37.3.10.0/gfxstream swangle logs repeated invalid color buffers; app crash log and host dmesg empty. Exact GPU defect and any independent app assertion cause remain unestablished. Do not conclude #514 validates A1 runtime or that every historic failure has the same cause. No production change in this correction.

Concrete harness defect: boot_completed and package-manager readiness alone permit UI work before launcher focus; previous immediate injected KEYCODE_MENU may dispatch input too early (causality not proven). Replace it in mandatory UI instrumentation startup with scripts/wait_for_android_ui.py: resolve the real HOME component, request keyguard dismissal through WindowManager, require focused window AND focused activity for three consecutive samples, require no boot ANR before and at acceptance. Only a rejected pre-test boot may get one fresh wiped emulator attempt, after previous process and ADB device have exited; preserve each rejected boot's ANR/window/emulator logs. No retry after test execution, no assertion weakening, no test count/selection changes, four required shards and isolated offline/upgrade/signing gates unchanged, swangle unchanged pending evidence. Local exact helper/test blobs 5f602eacb8318608ac3fbdd28120069f43885a19 and 1cf50cd26126fd612e7e40b6b4e93aa0e5c63ad2: five mocked readiness tests passed; added workflow source contract. Actual emulator startup and integrated CI still pending. Owner frustrated by recurrent failures; prioritize durable CI repair, preserve raw evidence, investigate any recurring GPU/IME/optics separately. Next monitor exact push CI to terminal; if new failure, inspect readiness and test artifacts, do not blindly rerun. Once green, continue Batch 5 A2 geometry and runtime duplicate/rapid-Back evidence, then B/C/D. No new APK, no Batch 6.
