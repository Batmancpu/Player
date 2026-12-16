# Resume J0–J7 from the verified interruption

16 December 2026 · This amendment supersedes the original “pending GO” status and the controls=1 preference for ambient previews. Continue the existing authorized implementation. Single writer on main. Check current main, recent runs and [the ledger](IMPLEMENTATION_LEDGER.md) again before touching files. If another session is pushing, take its work forward and avoid competing dispatches. Never reset to the snapshot below.

## State at 42a07f8890dce33265a8bfb89053a4b309a7f45d

Seven implementation commits since c8858cc. Public release at review still 1148. [1166 ordinary](https://github.com/Batmancpu/Player/actions/runs/49783363878) and [1167 optimized](https://github.com/Batmancpu/Player/actions/runs/49783388871) passed. Publishing was disabled. [1168](https://github.com/Batmancpu/Player/actions/runs/49783392542/job/153372721373) reached the visual relay and failed with FileNotFoundError for ffmpeg. [1169](https://github.com/Batmancpu/Player/actions/runs/49783396641) failed 22 device cases across three jobs. The spent phone-parity-check-once workflow is parent-guarded. Retire it when finished. Do not assume the other chat's execution status from Actions alone.

Earlier failures included callback scope, Kotlin compilation, invalid dispatcher YAML, an unavailable UiAutomation constant and a native RenderNode recursion in the new hero control. 14bb28c isolated its backdrop. This emulator incident came after 1148. Never assign it as the old phone crash cause without matching evidence.

## First recovery pass

1. Read this entire file and chapters 01–07. Reconcile every existing commit with the matrix. Record exact HEAD, tests and residual gaps, including J3 optics and v3 incident tests. Keep all existing substantive changes. Check for commits beyond this amendment.
2. CI now separates focused tests from full device runs to reduce queue blocking, preflights FFmpeg/libx264 on the exact synthetic selector, avoids duplicate pulls and summarizes XML. Confirm on the next focused run. Use publish_release=false and run_device_tests=true with com.mangoloads.player.ui.library.PreviewUiAndroidTest#phoneParityNavigationCapturesRenderedFrames. Verify actual PNG and playable MP4 plus digest, open both and inspect. Never publish real captures. If the relay exceeds budget keep original artifacts, adjust the derivative only. Avoid duplicating optimized checks on every test-only edit. Keep full acceptance on exact final source.
3. Inspect the shared ResumeFrameDocumentsUiAndroidTest helper near 2153 before touching eight callers. It assumes a six-pixel gap of RGB(29,29,31). CinemaHeroBackground now resolves #19181B. Observed pixels also include #151618 and #141517. Trace header, dock occlusion, progress, shadows and actual rest bounds on the 320 px emulator. Compare expected page with two independently sampled unobstructed patches after settling. Preserve exact solid join checks in an isolated fixture and real portrait/mark assertions in production. Do not merely relax the tolerance or skip the gap. Check PreviewUiAndroidTest near 621 and 2329 for stale #1D1D1F too. Retain a separate true-black AMOLED gate.
4. Trace real profile → Account Settings → section → action. ReplayScreenAndroidTest still waits for Library Settings after Back. Check Settings and Open Replay together and preserved origin. Update Backup & Restore and Storage selectors, scroll inside the actual sheet, verify actions before and after. Inspect missing nodes in Details, series, cast and Search. Reconcile roster push, result rows and inline MORE with the new semantics. Check lazy composition, IME focus, true top and actual click bounds. Fix production if intended actions cannot be reached. No test-only controls in release.
5. Isolate ownedHeroPresentsRealMotionThenStopsBeforeTrailerRow and sameMedia3SamplerQualifiesARealEndingButNotAForwardSeek on clean emulators. Inspect fixture SHA and grant, playback errors, track support, video size, first rendered frame, clock and resource disposal from prior tests. Compare order-dependent and isolated runs. Keep forward seek rejection and true playback proof. Never substitute fake elapsed time or disable tests.
6. Repair and rerun a representative per family before full suite. Collect XML, distinguish failures, skipped, missing and green cases. Inspect every failed job, rerun with cause recorded. Preserve native, Room, privacy, offline, signing and visual requirements. Do not publish to get an update while these fail. After all remaining J work and gates, deliver one permanently signed ARM64 release and verify actual latest public asset, signer, version and update path.

## Trailer change requested after the plan

Use the official [controls parameter](https://developers.google.com/youtube/player_parameters#controls) set to 0 in the ambient inline wrapper only. At 42a07f8 OnlineTrailerPanel.kt still sets controls=1. Keep explicit manual playback with ordinary controls or Open in YouTube. Implement accessible app-owned pause/resume and sound beside the viewport, never over it. Ensure explicit pause persists through focus changes. If controls are unavailable, the embed is blocked or required controls cannot fit, retain still and manual option. Check current [player rules](https://developers.google.com/youtube/terms/required-minimum-functionality). No guarantee of suppressing provider branding, loading UI, ads, errors or end screens. Quality is adaptive. Test clean start, control visibility, mute, pause, focus, denial, recovery and teardown with the real provider separately from the fake.

[NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) is a separate extraction architecture, not a skin for the official iframe. Do not silently introduce it, a proxy or signature-parsing dependency. Evaluate reliability, maintenance, licensing, permissions and provider terms before any future architecture change. Keep the owned Media3 path for complete compositing.

## Glass reuse decision

Retain [Kyant AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) with the existing brrMusic motion code as the first choice. The actual dependency is backdrop-android 2.0.2 in app/build.gradle.kts, with local capture adaptations. THIRD_PARTY_NOTICES also references historical 2.0.0. Verify resolved dependency, notices and compatibility on upgrade. [FletchMcKee Liquid](https://github.com/FletchMcKee/liquid) offers shader-based distortion as a comparison. No benchmark establishes a faster replacement on the OPPO. Replacing the engine alone cannot fix contact ownership, masking or animation timing.

Audit the real dock and shader changes against chapter 04. The seven commits do not modify the core ui/glass implementation. Prove stationary lift, illumination at different touch offsets, diagonal stretch/reversal, masked half-glyph, double refraction, compact split and interrupted recovery. Draw an acyclic layer ownership diagram in the implementation report. Never sample a layer from a child recorded inside that layer. Record release-like frame times on identical moving fixtures before adopting another engine. No new runtime engine unless demonstrably superior and licensed.

## Failed methods from 1169

### [Job 153377346816](https://github.com/Batmancpu/Player/actions/runs/49783396641/job/153377346816)

- com.mangoloads.player.ui.library.PreviewUiAndroidTest.productionDetailsKeepsPlayInPlaceAndScanMotionCanStop
- com.mangoloads.player.ui.library.PreviewUiAndroidTest.generatedCacheSettingsClearsOnlyTheSelectedCategoryAndKeepsPlaybackPosition
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.ownedHeroPresentsRealMotionThenStopsBeforeTrailerRow
- com.mangoloads.player.ui.player.WatchSessionArchiveAndroidTest.sameMedia3SamplerQualifiesARealEndingButNotAForwardSeek

### [Job 153377346863](https://github.com/Batmancpu/Player/actions/runs/49783396641/job/153377346863)

- com.mangoloads.player.ui.library.PreviewUiAndroidTest.productionCinemaSeriesDetailsPlaySelectedEpisode
- com.mangoloads.player.ui.library.PreviewUiAndroidTest.castSheetPersonCanReverseToTheOwnedRoster
- com.mangoloads.player.ui.library.PreviewUiAndroidTest.productionSeriesKeepsBothUnconfirmedEpisodeFilesIndividuallyPlayable
- com.mangoloads.player.ui.library.PreviewUiAndroidTest.heroJoinPreservesUpperArtworkAndEndsInTheLiveCanvasColor
- com.mangoloads.player.ui.library.PreviewUiAndroidTest.searchFieldFloatsOverResultsAndReturnsWithReverseScroll
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.ownedLocalTrailerRendersAndReturnsWithoutChangingMovieResume
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.realIndependentLocalLogoPairsWithExplicitTextlessPortrait
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.realCaptionScopeRequiresCurrentReadOnlyEditionAndRechecksCorrection
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.realDetailsSearchLetsTheOwnerSelectTheExactEdition
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.realPosterChoiceSurvivesLibraryRebuildAndCanReturnToAutomatic
- com.mangoloads.player.ui.replay.ReplayScreenAndroidTest.opensReplayFromTheRealLibraryProfileAndCanChangePeriodAndTurnAStoryPage

### [Job 153377346883](https://github.com/Batmancpu/Player/actions/runs/49783396641/job/153377346883)

- com.mangoloads.player.data.backup.PortableBackupSettingsAndroidTest.previewIsReadOnlyAndOptionalSectionsRequireIndependentOptInAndApply
- com.mangoloads.player.ui.library.PreviewUiAndroidTest.rebuiltLibrarySearchFindsAccentedTitleAndOpensDetails
- com.mangoloads.player.ui.library.PreviewUiAndroidTest.amoledSwitchPersistsBlackCanvasWithoutChangingStoredOptics
- com.mangoloads.player.ui.library.PreviewUiAndroidTest.productionDockSearchExpandsOnlyAtActualTop
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.realDetailsManualResetCancelsThenClearsOnlyTheSelectedMatch
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.realReadOnlyPortraitRendersInHomeAndDetails
- com.mangoloads.player.ui.library.ResumeFrameDocumentsUiAndroidTest.realReadOnlyHomeAndDetailsChooseIndependentOwnedPortraits
