# Current work handoff — 2026-12-08

## Active implementation state

The authorized implementation continues on `main`. User checkpoint `ff6609c7a954deae4f5b86aeab707edd486ff73b` was verified. Current GitHub main is `ddbc87e19b154abc4f75ece54d7980a1718181b3`; it includes the diagnostic BuildConfig repair and the full documentation restoration. N02/G21 diagnostic changes are at `b42baf97a37dc43fe28ddbfd158753beebf3061f`. Its Git tree matches the intact local files. No reset, force push, or history rewrite occurred. Current G21 accessibility tracing and N02 instrumentation are local changes pending commit.

### G21 — Search float diagnosis

CI 445 (`47987997615`) and CI 446 (`47995065814`) both fail only in Android shard 2 at `PreviewUiAndroidTest.searchFieldFloatsOverResultsAndReturnsWithReverseScroll` line 1612: `resting=148 floating=148`. I inspected artifacts `16134579254` and `16138223831`: each resting frame shows the editable capsule; each post-scroll frame shows result cards moved and the Search lens absent, while the accessibility node retains y=148. This is a rendered-placement/semantics mismatch.

The source-only snapshotFlow fix in `33ad3f0` did not change the result. Therefore missed state observation is not a sufficient root cause. The specific transform/viewport/clip error remains unproven. A diagnostic follow-up now records, on a single test run, raw `LazyListItemInfo.offset`, resting root top, LazyColumn root/window top, anchor root/window top, requested overlay x/y, actual overlay root/window position, overlay size, and status-bar inset. The Android CI logcat filter includes the debug-only `G21Search` tag and uploads it in the shard artifact. Do not alter the assertion; use the trace before another geometry correction.

ARM64 run 32 (`47997440489`) and Android CI #448 (`47997440632`) failed at Kotlin compilation with unresolved `BuildConfig`; H-093 diagnosed AGP 9.3's default-off generation and `bfdc352` enables it. ARM64 run 33 (`47998429111`) succeeded. CI #449 (`47998429070`) compiled/source/JVM/offline and shard 0 passed; shard 2 still fails G21 (`resting=148 floating=148`), shard 1 lost its emulator at 12/23 tests. Shard-2 artifact `16139493668` shows the capsule absent after scroll and no `G21Search` lines in the 120-byte milestone log. The debug-only accessibility coordinate trace and N02 scrolled-poster-return test are committed as `b42baf97a37dc43fe28ddbfd158753beebf3061f`; CI #451 (`48000317143`) is pending with those changes. A local follow-up adds N01 early-transition screenshots, endpoint geometry assertion and correct baseline trace recording; it needs its own CI.

### Verification snapshot

- CI 445/446: app/JVM, offline playback and shards 0/1 passed; shard 2 failed G21; signing/publication skipped.
- ARM64 development run 31 (`47995065562`) succeeded. It is a signed installable development artifact, not a release; no implementation batch is complete.
- Local Python: 79/79; `py_compile` and `git diff --check` pass. No local Gradle or Android SDK.
- Latest signed release checked via GitHub API: v0.1.432. Two original recordings remain inaccessible; Reno10 optics, performance, thermal/battery and device acceptance are pending.

**Exact next action:** poll CI #451 (`48000317143`) and inspect its G21 trace/N02 results. Commit the current N01/G21 follow-up with its handoff records and run fresh Android CI for the transition frame/endpoint checks. Determine the item/list/overlay/inset relationship from actual values before changing geometry. Keep G21 assertion intact and continue independent requirements while CI runs. The new coordinate trace and N02 regression have not run. The local Gradle/SDK are unavailable.

## Historical separate UI-fidelity Work handoff (superseded above)

2026-12-07 — User authorized documentation handoff for one separate ChatGPT Work execution prompt and three internal UI-fidelity batches. Read `docs/ui-fidelity/UI_FIDELITY_MASTER_PLAN.md` and linked specification/checklist/evidence/ledger/launch prompt; original Issue #9 audit preserved verbatim. Goal is one-to-one observable Apple TV fidelity on Android, especially lower-dock compound refraction, finger-following haze, hold/drag, floating Search/top-edge blur, transitions and full typography/icon/layout, with lawful assets/local-first constraints. User launches implementation separately with six original videos. Do not interrupt the existing agent, overwrite changes, or begin implementation solely because docs exist. Baseline current main, reconcile overlapping work, then proceed through all internal batches and record measured results. Documentation-only commit; no app changes/build/device/release test; physical acceptance pending.

## Current published checkpoint — 2026-12-07

CI [432](https://github.com/Batmancpu/Player/actions/runs/47797952212) published [v0.1.432](https://github.com/Batmancpu/Player/releases/tag/v0.1.432) from `18b43d3`. All 63 integration tests passed across three shards after the retry of a disconnected emulator. Isolated offline H.264 playback, JVM, Room, optimized launch, package checks and permanent signing passed. The Android 15 x86_64 emulator used ARM64 translation and selected `arm64-v8a` for both real signed APKs. It clean-installed v0.1.423, installed v0.1.432 over it and opened the folder chooser on both versions. The public download was verified as `com.mangoloads.player`, versionCode 432, ARM64 only. APK SHA-256 `af6be3944b3e65e72313453edcd0b9ba633d496331d7bf3787400cb8738efa5e`. The permanent signing certificate SHA-256 is `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.

Physical Reno10 CPH2531 install, optics, frame pacing, codecs, thermal and battery checks remain pending. Static screenshots covered representative routes and controls. A full accessibility and motion sweep, recordings at a measured refresh rate, and a spatial Play/Resume expansion remain open.


2026-12-07 — User approved implementation of `/workspace/shared/brrPlayer-glass-continuity-and-portraits-plan.md`. Initial implementation strengthens the center player glass, stabilizes cast tile height and portrait errors, replaces cast/subtitle dialogs with a draggable sheet, and retries sparse portrait metadata after ten minutes. Local app Kotlin compilation and JVM tests pass. Continue with shared artwork and playback transitions, verify portrait recovery paths, and finish all remaining plan batches. Signed CI dispatch still requires the user's sign-in to GitHub in the held browser tab.

2026-12-07 — The integrated player includes the iPad-inspired seek track, Arc phone control layout, local subtitle import and appearance controls, three-second playing timeout, live glass, locked gestures, English-first audio selection and brrMusic-style library dock. Run 47752871626 passed all release gates and published v0.1.423 from `fd20e09`; all 61 Android 15 tests passed. APK SHA-256 is `21abb031c879735426c43cf139d4d44f6a224c4f3ef8cf46654410937537163d`, with the permanent certificate. Visual review confirmed the integrated subtitle menu's white title and track labels are readable. Runs 47755661168 and 47756953898 passed release preparation and the airplane-mode H.264 test, then lost the x86_64 UI emulator at the same search test after 37/61; cause remains unknown and no app crash was captured. Current correction isolates offline playback on a fresh AVD and excludes it from the long suite; the prepublication ARM64 signed upgrade remains a separate gate. Python 79/79, Gradle Android-test compile/JVM and local shell syntax pass. The isolation correction and upgrade runtime are pending CI. Reno10 appearance, frame pacing and original-file reproduction remain device checks.

2026-12-06 — Candidate `517704c` integrates the iPad-inspired seek rail with the Arc phone player, nested live-glass selectors, local caption controls, film portraits, title blur and the brrMusic dock. CI #411 exposed two instrumentation failures; CI #412 confirmed the playback correction and passed all 16 playback tests, with one dock-collapse test still opening the clickable Amélie hero. The updated test scrolls from the page gutter and logs endpoint bounds. Local compilation, JVM and 75 Python checks pass. No new APK has been released. Next rerun Android 15 and publish one signed release if green. Confirm visuals, playback and upgrade on Reno10 when available.

2026-12-05 — Verified and published v0.1.409 from df974c9. Search stays inside the expanded dock. The full dock stretches during drags and springs into corner buttons. Detail artwork blurs toward its fixed edge. Android 15 passed the Bugonia cache fixture, dock and playback glass tests. Confirm the original file, visual appearance, frame pacing and in-place update on Reno10. [Release workflow](https://github.com/Batmancpu/Player/actions/runs/47543021408)

2026-12-05 — Signed and download-verified v0.1.404 carries the live SDR glass and motion changes. CI_BUILD_PERFORMANCE.md records the separate ARM64 development path, cold and cached benchmarks, and the verified comprehensive flow. Use the manually signed development artifact for quick phone checks. Device color, codecs, frame pacing, full brrMusic settings parity and shared-cover transitions still need separate verification or implementation.

2026-12-05 — The present candidate integrates the brrMusic dock fold and jelly menu, changes the top-edge blur and artwork zoom geometry, groups appearance and library settings, and removes stills from production playback glass. The new decoder texture compositor targets SDR and uses a direct fallback on unsupported paths. Validate synthetic moving-frame proof and signing through Android CI before reporting a release. Finish full source asset/settings parity, shared card flight and phone verification separately.

2026-12-05 — Signed v0.1.402 from f75577a is published and download-verified. The synthetic Android 15 test captures show live content through the expanded dock and separate corner controls. The 59 Android tests and optimized launch passed. Check bright and dark poster art, motion and in-place upgrade on Reno10. Full brrMusic settings parity remains pending for capture-quality and chromatic-strength controls. [Workflow](https://github.com/Batmancpu/Player/actions/runs/47482665625) · [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.402/brrPlayer-release-402.apk)

2026-12-05 — Current main includes the amber launcher identity and brrMusic-inspired transparent floating dock. Validate the new optics, artwork pull and emulator retries through the next signed run. Check phone frame pacing, upgrade and final visual parity on Reno10, and retain the safe appearance-only profile boundary.

2026-12-04 — User approved the orange/amber glass clapperboard (no center play symbol) as the default brrPlayer identity. The exact approved artwork is cropped to transparent edges and encoded as a 256×256 WebP for the launcher, round launcher, Android 12+ splash and README. Adaptive light/dark backplates and API 33+ monochrome vector use the same clapperboard silhouette. Editable simplified amber/monochrome SVGs and the previous artwork are retained outside the APK. Package, signer, playback, permissions and UI controls are unchanged. Static resource checks added; Android CI and Reno10 launcher/splash/themed-icon verification remain pending. No standalone release requested or published.

2026-12-04 — Current candidate follows v0.1.397 with the brrMusic appearance defaults, spring zoom, slim dock, reduced highlights, local NFO identity and Files. Scope verification to signed CI, real motion/contrast and in-place upgrade on Reno10. Backdrop capture quality and adjustable rainbow intensity, full theme parity, episode-sidecar metadata and broad file-manager tooling remain outside this candidate.

2026-12-04 — Signed v0.1.388 includes brrMusic-derived navigation, the artist-inspired title reveal and the season picker. Added real touch handling and scrolling to track selection, visible buffering, and correct pause/replay transport behavior. The Android test now physically taps the subtitle row. Reviewed LibVLC 3.7.8 as a candidate behind the existing skin. Next verify Android and ship one signed run.

2026-12-03 — Restored the brrMusic-derived collapsing navigation on the live library and adapted the artist title reveal and season pill interaction. Cinemeta caches title logos, cast, trailers and episode art. Season artwork uses a representative episode still or the show poster. Local episode identity controls Play. Verify the dated-series parser, metadata cache and Android UI.

2026-12-03 — Automatically enrich loaded and rescanned titles via Cinemeta. The parser strips release suffixes and recognizes compact years. Manual picks take precedence. Details can show a playable local video frame alongside the fetched art. Reviewed Plex and GuessIt naming conventions and selected AndroidLiquidGlass 2.0.2 for a later device comparison. Next verify parser, Android CI and signed release.

2026-12-03 — The rebuilt title page now lists Cinemeta matches with posters and years and saves artwork only after the user picks a result. Verified live Blade Runner results and all 71 source checks. Added synthetic result ranking, malformed ID and selected-listing coverage. Next verify Android CI and publish the signed update.

2026-12-01 — The user reported broken search and Glass after v0.1.363 and requested a fresh app. Cinema replaces the production library, title details, search, navigation, folder setup and settings. SAF, catalogue storage, decoder compatibility and shipment plumbing carry forward. Added Android instrumentation on the new library search and navigation route. Verify the replacement in Android CI before publishing.

2026-12-01 — Title details now offer an explicit Cinemeta lookup. The parsed title and media type enter search. Matched listings add a synopsis, genres, poster and backdrop. Local artwork takes priority and playback remains local. The featured hero is taller and uses the existing Glass material on Details. This supersedes D-039 for title lookup and artwork only. All 71 Python contracts passed. Next verify the Android build and the OPPO handset experience.

> **Authoritative continuation state:** the user's requested product is one complete, signed brrPlayer build after the integrated implementation and final privacy/security/license/size/efficiency review. Continue autonomously in small commits on `main`; no intermediate Release APKs and no routine phone-test pauses. Preserve package `com.mangoloads.player`, the permanent signing certificate, increasing versionCode, disabled backup, one persisted read-only SAF tree, and no writes to selected media. Folder selection is the only setup; automatically use keyless Cinemeta/MetaHub title and artwork lookup, TVmaze credits for confirmed IMDb series, and Wikidata/Commons credits and licensed portraits for confirmed matched movies. Do not require an API key/account/provider setup or guess faces. Only public identifiers/image URLs leave the device; media bytes, folder paths and subtitle contents remain local. Real CPH2531 appearance/performance/acceptance remains unverified and cannot be inferred from CI.

## Live repository and release state

- Latest public signed Release: brrPlayer v0.1.423/versionCode 423 — https://github.com/Batmancpu/Player/releases/tag/v0.1.423.
- APK asset: `brrPlayer-release-423.apk`, 21,034,510 bytes, SHA-256 `21abb031c879735426c43cf139d4d44f6a224c4f3ef8cf46654410937537163d`.
- Certificate SHA-256 matches the permanent identity: `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.
- CI run `47752871626` passed 61/61 Android 15 tests plus release preparation, JVM, Room v1–v6, offline policy, R8 startup, ABI/alignment, native license/privacy, signing and publication. The production inline Subtitles screenshot was inspected after download. Runs `47755661168` and `47756953898` both passed release preparation and airplane-mode H.264 playback, but lost the x86_64 integration emulator later in the UI suite at 37/61; the trigger is unresolved. Commit `897ea78` on main isolates that test in a fresh-device job. A separate ARM64 emulator upgrade job installs the actual last public signed APK, checks its clean first-run folder picker, applies the candidate with `adb install -r` and verifies version/signature continuity. Python 79/79 and Gradle Android-test compile/JVM pass locally. Isolation and upgrade runtime are not yet CI-verified. The workflow needs manual dispatch; the connected browser is signed out, the CLI has no Actions login, and the available GitHub connector cannot dispatch. The browser is held for user-controlled sign-in.
- The real OPPO phone checklist is still required to record device behavior. CI does not establish CPH2531 codecs, appearance, 60/120-Hz performance, battery, thermals or phase acceptance.

## Exact next actions

1. After user-controlled sign-in in the held browser tab, dispatch `ci.yml` from `main` with `publish_release=true`.
2. Diagnose the repeated x86_64 emulator drop and any offline/ARM64 install-upgrade failure from retained logs; only publish after the main suite and isolated test pass and the actual signed upgrade succeeds.
3. Download the resulting ARM64 APK and verify package, version, SHA-256 and permanent signing certificate.
4. Keep Reno10 appearance, codec, battery/thermal, frame-time and physical install checks explicitly unverified until device evidence exists.

## Fixed product and release boundaries

- Scan/play/read only the one user-selected local SAF tree and its descendants. Persist only read permission. Forget/reset clears Player-owned index, checkpoints, previews and grant, and never deletes user media.
- No broad storage permission, backup, embedded credential, analytics, telemetry, ads, crash upload, cloud or server. Internet is limited to approved keyless catalogue enrichment; subtitle Download opens a public web provider in the external browser and does not submit media identifiers or fetch subtitle data in brrPlayer.
- Keep upstream modules pinned and source notices in the app/repository; no blind repository copies. FFmpeg's generated build is offline-protocol restricted and needs full CI/native/license/size checks.
- Synthetic Android 15 coverage is not actual CPH2531 codec, visual, thermal, battery or frame-time evidence. Never claim an FPS target or phase acceptance without real device evidence.

## Product and release constraints

- The user reported that legacy v0.1.79 recognized four local videos, retained the library after an airplane-mode restart and switched folders. This is not acceptance evidence for brrPlayer.
- Keep AGENTS.md and DEVELOPMENT_LOG.md current for every change, and reconcile CHAT_HISTORY.md, PROJECT_CONTEXT.md, roadmap, architecture, decisions, issue records, notices and test instructions when material changes.
- Preserve the authorized main-only workflow: no task branches or pull requests.

## Historical CI chronology
## CI #255–#258 history
CI #255 (`44989857527`) ran 58 Android 15 tests; 56 passed. Production compiled. The new controller match/cache and Room suppression tests passed. Two UI helper failures (Manage's clickable node timing and an offscreen status row) were corrected; the cancellation/re-entry regression was added. CI #256 (`44990549563`) compiled and ran 58 tests; 57 passed. Its only failure was the test clicking About after scrolling the same activity. The local follow-up relaunches between states and clicks About before scrolling. The publisher-key/consent distinction and keyless-details regression also need the next run. No full JVM/build/schema/privacy suite or APK ran after these instrumentation failures. Next: commit/push this correction directly to main and inspect CI #257.
CI #257 (`44991307788`) compiled and ran 59 Android 15 tests; 58 passed. The newly added keyless details regression queried long sheet content before the modal entrance/lazy content was accessible. The test was changed to wait with the existing finite screenshot/transition-settle helper. CI #258 (`44991846015`) then passed 59/59 Android tests plus Python release-checker fixtures, JVM unit tests, CI-only debug assembly, and Room v1–v4 schema checks. Release-only stages were skipped on the normal push, so no APK was signed or published.


## brrPlayer identity batch — 2026-11-22
The current work changes display name/package identity to brrPlayer / `com.mangoloads.player`, migrates source/test package paths and Room schema directory, updates CI manifest checks/release metadata, adds an original generated adaptive launcher icon, and replaces README with a premium concept-art overview. The hero art is illustrative, not a screenshot. The regenerated icon has a true transparent alpha channel. brrMusic is the only Glass engine/collapse-motion reference; brrrBoard is icon inspiration only. Static checks now pass: 13 Python tests, `git diff --check`, and XML parsing of 22 Android XML files; production/Kotlin/Android emulator tests remain pending because this workspace has no Gradle executable or Android SDK. CI #261 / `44995172468` compiled the package migration and ran 59 Android 15 tests; 58 passed. One stale legacy-brand assertion failed; UI strings, test wording and TMDB User-Agent are corrected locally. CI skipped release/signing/publication, so no APK exists. Next: commit/push the correction to main, inspect full CI, then one signed batch APK after every gate passes.


## Current continuation — 2026-11-22 (main-only)
- Identity batch commit `5676942` is released as signed brrPlayer v0.1.262 / versionCode 262 / `com.mangoloads.player`: https://github.com/Batmancpu/Player/releases/tag/v0.1.262. CI run #262 passed Android instrumentation, JVM/static checks, privacy manifest, permanent signer certificate and APK hash checks. It is a new app separate from legacy Player and requires one initial folder pick. The APK predates the Glass engine batch.
- User clarified: only the Music app is a Liquid Glass implementation reference; the keyboard app is used only as broad launcher-icon identity inspiration. No keyboard source/code/art is included. Continue brrMusic renderer + generic collapse/expand dock only; do not import music screens or controls.
- Glass batch commit `51be014` is pushed to main. It adapts brrMusic pinned commit `654aecdb7b2777363db3585d1f59f3952aabb603`, Kyant0/backdrop 2.0.0, generic floating-tab bar, selected-pill motion, GPL-3.0 root and packaged notices. Haze is removed. `LocalLibraryScreen` and Glass Lab connect the brrPlayer dock with system animator-scale reduced-motion preference. An Android UI regression asserts scroll collapse; CI #263 / `44997836152` is running. Local checks: 17 Python tests pass, 21 Android XML files parse, `git diff --check` passes. No Gradle wrapper/Android SDK exists in this workspace.
- The code is committed to main, but CI verification and any signed Glass release are pending. Do not claim Glass appearance, Reno10 FPS/battery/thermal performance or phase acceptance. Next: inspect/fix CI #263, verify the single Glass-batch release if green, then provide its APK and checklist.

## 2026-11-22 Glass compiler repair handoff
CI #263 (`44997836152`) failed at Kotlin compilation due to an invalid stale Glass Lab wrapper, missing reduced-motion helper imports, and missing transforms called by the vendored brrMusic dock. The local fix removes the invalid wrapper, imports the helper, and restores subtle spring stretch/neighbor pull graphics modifiers. 17 Python tests and diff whitespace checks pass; Android compile remains unverified and no Glass APK exists. Next: commit directly on main and inspect the complete CI run; release one signed batch APK only after all gates pass.

## Metadata provider update — 2026-11-22
The user will not provide a postal address to obtain TMDB credentials. Remove publisher-key availability as a release prerequisite and do not request address/token again. TMDB currently has no anonymous lookup endpoint. Investigate keyless Wikidata title search and Commons image/license metadata (partial coverage; image may not be a poster) as an explicit opt-in option that transmits only normalized title/year/type. Keep Phase 1 offline and local artwork/NFO available. Must validate provider terms, User-Agent/rate limits, license credits, destinations, bounds and cancellation before production network integration.

## Current metadata decision — 2026-11-22
Supersedes the keyless-provider proposal: the user says online metadata must not be opted in because results can mislead and could cause fees. Do not implement or call TMDB, Wikidata, Commons or any metadata provider; do not ask for an address/key. Plan a local-only privacy cleanup: remove INTERNET permission, metadata online toggles/actions and transport in a focused tested batch, while keeping local media scanning/playback and local artwork/sidecar options. Until removal is verified, do not trigger online requests or claim the shipped app is fully offline.

### CI #270 update
CI #270 (`45000255823`, commit `180d193`) compiled the offline-only permission/credential source and ran all 59 Android tests; 58 passed. One dock-collapse test sampled accessible bounds before its finite animation settled. The regression now waits for collapsed bounds. Next: run full CI against that test fix and check the release manifest/signature gate. No APK yet.

### CI #271 green; release candidate next
CI #271 (`45001123629`, commit `0ef027a`) passed Android 15 instrumentation, Kotlin compilation, release-checker fixtures, JVM tests, debug assembly, Room schema v1–v4 and manifest/privacy gates. The merged manifest test confirms no Internet permission. Normal source push did not create an installable release APK. Next: trigger a single signed candidate for the Glass/offline batch; verify package `com.mangoloads.player`, increasing versionCode, permanent certificate, APK hash, manifest and actual GitHub publication. User phone acceptance and Reno10 visual/performance results remain pending.

### Current published candidate — 2026-11-22
The Glass/offline batch is published as [brrPlayer v0.1.272](https://github.com/Batmancpu/Player/releases/tag/v0.1.272), `com.mangoloads.player`, versionCode 272. CI #272 (`45001848034`, `8abf4a9`) passed all Android and release jobs. APK SHA-256 `575676d2724ab127c6ec4eb1b672eda981568e9f7e6c103c91c165f20420d21c`; permanent signer SHA-256 `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`. Release verifier confirmed no Internet permission and backup disabled. User's OPPO test checklist is `docs/PHASE1_PHONE_TEST.md`; do not require routine stop-and-test before continuing engineering. Next engineering: local-only artwork/sidecar improvements, player/accessibility edge cases, then measure performance; preserve real handset acceptance as pending evidence.

### Historical next batch — local artwork (pending CI at the time)
New `LocalArtworkResolver.kt` performs lazy, read-only lookup of exact-title and safe generic JPG/JPEG/PNG/WebP images beside local media in the selected SAF parent. It validates the persisted tree grant and ancestry, uses bounded cancellation-aware cursor reads, and keeps a small per-screen cache. Matcher JUnit/Python contracts are added and the library's cards/hero now prefer local art. This work is uncommitted to the live GitHub main at this handoff point and has only 19 passing local Python tests plus whitespace checks; no Android compile/instrumentation yet and no APK. Next: commit on main, inspect full CI, repair failures, then one signed APK only after the substantial local-art batch is green.

### Local artwork CI #274 correction pending verification
CI #274 compiled source, then 7 Android synthetic UI tests failed because their placeholder `synthetic-tree` string is not a DocumentsContract tree URI. A guarded `LocalArtworkResolver.create` now returns null for invalid/non-tree/unsupported-authority fixture values; screen cards fall back to original placeholder visuals. 19 Python tests and diff checks pass. Next: CI #275; inspect compile, unit/JVM matcher and Android suite. This feature remains unreleased.

CI #275 compile correction: Kotlin permits one companion object per class; merged the guarded factory and the bounded listing/cache constants. Also made the SAF row-count bound apply to directories and files. Local 19 Python checks pass; run #276 must verify Android compilation and integration. No APK.

### CI #276 local artwork update
All Android 15 tests passed under CI #276; JVM unit tests failed only the new poster test's expected document ID (`art-poster`). The test is corrected. Matcher now also refuses a generic TV poster when sibling episodes belong to multiple series, with a regression test. Local Python checks/diff pass; rerun CI #277. No candidate APK.

CI #277 unit tests found/fixed a real matcher bug: a one-episode series could inherit the generic movie poster. The generic one-video cover rule now applies to movies only; series generic art is separately constrained to a single matching sibling show. CI #278 must verify JVM and Android suites. No release APK.

### Historical continuation — Apple TV audit and local hero art (2026-11-22)
User asked for direct visual research of Apple TV on iOS 27, including Reddit feedback, and for the next release to follow that intent. Browsed Apple's iPhone TV-app screenshots, HIG/WWDC Liquid Glass and playback/focus guidance, iOS 27 update reporting, and several Reddit threads. The practical evidence and itemized acceptance mapping are in `docs/APPLE_TV_REFERENCE_AUDIT.md`; Reddit reports are anecdotal regression risks, not design authority. Updated the current design contract/roadmap for the user's strict no-network/no-provider decision.

The offline artwork batch now distinguishes portrait poster matching from wide hero backdrop matching. The hero queries only locally adjacent image names explicitly suffixed `backdrop`, `background`, `fanart`, `banner`, `wide` or `landscape`, with exact-title-first matching and safe generic use. It no longer crops a portrait poster into the feature-wide hero. New JVM edge cases and Python source-contract tests were added. Local verification: 20 Python tests, diff whitespace and Android XML parse pass; Kotlin/Android tests/screenshots are pending CI. No APK yet. Next: apply the audit's remaining high-impact visual/accessibility items in the existing batch, synchronize with current GitHub main, run full CI, repair all failures, then publish only one signed higher-version APK at this batch boundary. No performance/OPPO acceptance claim.

## 2026-11-28 — Reconnected planning state
- Added the source-backed component selection and five-batch roadmap in docs/REFERENCE_PROJECTS_AND_IMPLEMENTATION_PLAN.md.
- Current user decision remains local-only metadata/artwork, no online poster source or API credentials. Media3 stays primary; LibVLC is only a measured fallback.
- Live GitHub main was checked at 76512fc; CI #277 passed Android instrumentation but failed a JVM matcher case. Proposed fix is pending locally. Multiple old/new checkout directories exist; reconcile the brrPlayer com.mangoloads.player tree before committing.
- No Android verification or new APK for pending work. Next: verify the artwork correction in CI, then resume-shelf/player-overlay tasks; one installable APK only at an integrated batch boundary.

### CI #278 correction
Commit b405f1a triggered CI #278. Compose compilation found one extra close brace in LocalLibraryScreen after the metadata UI removal, which moved the dock outside BoxScope and caused cascading syntax failures. The brace is fixed locally. Push and verify CI before starting the next feature; no Android tests or APK for this run.

### CI #279 result and correction
Commit 6b3bd5d compiled; Android attempt 1 hit Pixel Launcher ANR dialogs and attempt 2 passed 56/57 tests. The only test failure came from an obsolete settings-heading screen-position threshold; the accessibility dump showed the actual Glass switch already visible and checked. Test helper now waits for its bounds to stabilize and scrolls only when the switch is not visible. CI #280 pending. No APK.

### CI #280 result and correction
Run #280 compiled and 56/57 Android tests passed. The lone settings test raced sheet entrance: its accessibility tree briefly contained only Close sheet, so no safe scroll target existed. Helper now waits for the Library settings heading to appear and stabilize without assuming screen coordinates, then resolves the switch. CI #281 pending.

### CI #289 follow-up — lazy shelf visibility
CI #289 (`46181858335`, `9a234e1`) compiled and passed 56/57 Android 15 tests; the single failing preview test looked for a Movies shelf card before the lazy row was onscreen. Continue Watching adds a preceding Home shelf, so the old assertion was invalid. It has been removed; Home selection and the later filtered Movies card/accessibility/portrait assertions remain. The corrected run is pending. No APK. Next: publish and verify the correction; only then remove obsolete online provider/cache/credential implementation and migrate Room without losing indexed media or playback checkpoints.

### CI #290 follow-up — series sheet scrolling
The corrected Home test passed in CI #290 (`46182772558`, `58d729c`), but one series-details test still failed: a broad test swipe dismissed its modal before Season 2 Episode 1 appeared; 56/57 Android 15 tests passed. The test now enters Shows first and scrolls only the modal accessibility list under the drag handle. This changes test behavior only. Run full CI after publishing it. No APK. Then continue provider/code/Room residue removal without affecting indexed local files or resume state.


## Immediate continuation

Push the playback-selection cancellation follow-up plus AGENTS/development/handoff records on `main` after checking the current ref is still c757a9d. Inspect its full Actions run alongside CI #340. After Room v6 succeeds, inspect and check in only the exact generated Room v6 schema and update schema-set validation to v1–v6. Continue resolving CI failures and the integrated player/privacy/license/size review. Do not publish a batch APK; prepare one final signed candidate after the work is complete. Physical-device OPPO acceptance/performance remain pending and must be reported as such.


## Current next action — exact Room v6 snapshot

The CI verifier now emits the generated `6.json` object between `ROOM_SCHEMA_6_JSON_BEGIN` and `ROOM_SCHEMA_6_JSON_END` after its structural checks. From the complete passing verification job, copy that JSON exactly, add `app/schemas/com.mangoloads.player.ui.library.PlayerLibraryDatabase/6.json`, and update `scripts/test_app_identity.py` to require schemas v1–v6. Do not hand-author the generated snapshot. Commit with AGENTS/development/handoff updates and rerun the complete suite. No APK until final integrated audit.

## 2026-12-04 · Integrated redesign verification
Run `python -m unittest discover -s scripts -q`, then Kotlin/Android checks and a single signed workflow on the final main head. Compare APK package, version and permanent certificate against v0.1.390. Inspect all instrument failures through the new Cinema route. Android's system keyboard owns its own background. The signed release is ARM64. Record the actual emulator or handset used for each verification.

### Signed result
v0.1.392 is published from cda3ab09407548568c61ecf9ef23175c71518bdf. The signed package/ABI/certificate and higher version were checked against the v0.1.390 download. Android 15 fixtures verify local playback and rotation. Next check actual Reno10 install over 390, folder grant and resume continuity, IME translucency, and Glass frame timing. [CI](https://github.com/Batmancpu/Player/actions/runs/47267589024) · [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.392/brrPlayer-release-392.apk)

### Glass and credits release
v0.1.395 is signed and published from cf08bfefa048a8bd4206f6edfcc849121f326db0. Check real artwork under the dock and toolbar, scroll collapse/expand, first opening of matched film credits, and tagged English preference on a multilingual file. The clip/transition and edge buttons passed compact emulator tests. [CI](https://github.com/Batmancpu/Player/actions/runs/47298559579) · [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.395/brrPlayer-release-395.apk)

### Published liquid engine
brrPlayer v0.1.397 uses the pinned published Backdrop engine and keeps the playback transport out of the open menu. The new optical fixture and Android 15 playback checks passed. Download-verified permanent-signed ARM64 APK. Next check the clear material over real artwork and bright/dark playback on Reno10, including press, dock collapse and seek. [Workflow](https://github.com/Batmancpu/Player/actions/runs/47348701081) · [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.397/brrPlayer-release-397.apk)
## 2026-12-07 · Fresh-workspace recovery

The continuation failure was an environment issue: a new task workspace had neither `/workspace/Player` nor the former `/workspace/shared` handoff files. The repository was restored from GitHub main at `2482a6f`. Use the tracked [`CONTINUATION_HANDOFF.md`](CONTINUATION_HANDOFF.md) as the detailed checkpoint, including exact bootstrap commands, what remains, test/release constraints and a resume prompt. First check/clone `https://github.com/Batmancpu/Player.git`, read `AGENTS.md` and required context, and reconcile against live `main`. Documentation-only commit `f613312` is pushed to `main`; no new APK or implementation is claimed.
## 2026-12-07 · Cloud startup error recorded on GitHub

The next task could not access its selected Cloud environment after startup and reported an unreachable proxy. GitHub’s repository API confirms the tracked code and continuation handoff remain on the default branch. Read [`CONTINUATION_HANDOFF.md`](CONTINUATION_HANDOFF.md) directly from GitHub if no shell is available; continue implementation once a working checkout/shell is accessible. Progress does not depend on a workflow artifact or shared task workspace.
## 2026-12-07 · GitHub-first continuation

The user confirmed `Batmancpu/Player`. GitHub API confirms it is public and uses `main`. All durable project state is in the repository. Agents should use GitHub tools directly when a Cloud shell is unavailable, avoid asking for repo clarification or shared files, and record any build/signing/device checks that cannot be performed. See [`CONTINUATION_HANDOFF.md`](CONTINUATION_HANDOFF.md).
## Active continuation — 2026-12-07

Owner authorized implementation through all three UI-fidelity batches in this Work chat. Continue on `main`; this supersedes older handoff language that expected another approval/prompt. Baseline was `169bee46e8e4eaffbfbc9ae3203a2626c47f8efd`; first GitHub implementation commit is `b04cfc5740ec63859dc043b17358df52ae10e293`, a fast-forward child of the verified baseline. CI run 433 passed app verification, offline playback, and all three instrumentation shards (64/64 tests); shard 1 was rerun after an emulator disconnect. Four originals were inspected; two remain unavailable.

The first patch adds two-axis selected-lens contact tracking, resisted vertical elastic deformation, a separate soft contact haze, and an Android synthetic pointer/screenshot regression. CI 433 (`47865542780`) passed all 64 Android 15 integration tests; the new G27 hold/move/release screenshot test passed in shard 2. Commit `531627fd222da5b6971194046fb9205923ebec4d` adds pointer-coroutine cancellation cleanup and an `ACTION_CANCEL` screenshot assertion, but the initial API blob transfer truncated files at base64 padding boundaries. CI caught four Python source-contract failures; a fast-forward transfer repair and full rerun are pending. Local Python tests pass 79/79. There is no Gradle wrapper, Gradle, Android SDK, emulator, or connected handset locally. Four requested original recordings are available and directly inspected; timestamped results are in `docs/ui-fidelity/UI_REFERENCE_OBSERVATIONS_2026-12-07.md`. The Apple 13:39 clip and historical 9181608851565208147 remain unavailable. Do not mark P02/reference comparisons complete. A newly observed scroll collapse/rejoin behavior is tracked as G28. Continue G01–G28, then navigation and full UI batches, updating this handoff, AGENTS.md, DEVELOPMENT_LOG.md, and the progress ledger every commit.
