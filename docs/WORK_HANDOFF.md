# Current work handoff — 2026-11-29

> **Authoritative continuation state:** finish the integrated brrPlayer features and final privacy/security/size/efficiency audit before one signed install APK. The user wants autonomous implementation without per-edit APKs or routine phone pauses. Work directly on `main`; preserve `com.mangoloads.player`, its permanent signing certificate, increasing versionCode, disabled backup, one persisted read-only SAF tree and no source-media writes. No online metadata/artwork/subtitles, network provider, credentials, server, telemetry or cloud. OPPO appearance/performance/acceptance remain unverified until actual handset evidence exists.

## Live GitHub and verified baseline

- Remote `origin/main` is `a9d61e7d8ba657faf01ba2ec116b5742ee9e5c3a`. CI #318 (`46214655320`) compiled production and ran 36 Android 15 tests; 35 passed. It exposed H-064: after opening the speed popup during playback, player chrome auto-hid at 2.5 seconds. The local repair makes popup state parent-controlled, pins chrome on open and rechecks current state after the idle delay; CI #319 must verify it and the after-idle screenshot. CI #315 (`46211522069`) remains the latest fully green end-to-end baseline: Android instrumentation and touch-driven dock/cancellation tests, R8 launch, JVM/build/benchmark assembly, Room v1–v5 and privacy. Its `.benchmark` size is 4,699,404 bytes, a proxy only; release signing/publication were skipped.
- Current signed release is brrPlayer v0.1.272 / versionCode 272 / `com.mangoloads.player`: https://github.com/Batmancpu/Player/releases/tag/v0.1.272. Do not publish an interim APK.
- Offline catalogue, local artwork, Continue Watching, Media3 local playback/resume, track selection, independent sidecar captions, caption controls, fullscreen/speed/resize and production brrMusic-derived Glass dock are implemented with CI coverage. The fake Glass Lab route was removed because its tabs did not navigate. CI is synthetic evidence only; CPH2531 presentation, frame pacing, thermal/battery behavior and codec coverage remain unknown.
- R8 release optimization and Room v5 provider-residue removal are in source. CI #312 reported 4,724,692 bytes for the minified `.benchmark` APK, only a size proxy; CI #315 confirms minified first-run launch. The actual final signed APK size remains to be measured.

## Product and release constraints

- The user reported that legacy v0.1.79 recognized four local videos, retained the library after an airplane-mode restart and switched folders. This is not acceptance evidence for the newer brrPlayer package, player, Glass or measured performance.
- Scan/read only within the one selected SAF tree and descendants. Preserve the read-only grant. Never enumerate arbitrary storage, modify source media, send media, upload subtitle contents, or run a server.
- No broad storage, backup, network permission, metadata provider, API key, title/image/subtitle request, telemetry, ads, analytics, crash upload or cloud state.
- Keep AGENTS, DEVELOPMENT_LOG and accurate canonical project context current for every change. No branches or task PRs.
- Emulator and CI evidence are not CPH2531 measurements. Do not claim 60/120 FPS, thermals, battery, appearance or acceptance without device traces/report.

## Product and release constraints

- The user reported that legacy v0.1.79 recognized four local videos, retained the library after an airplane-mode restart and switched folders. This is not acceptance evidence for the newer brrPlayer package, player, Glass or measured performance.
- Scan/read only within the one selected SAF tree and descendants. Preserve the read-only grant. Never enumerate arbitrary storage, modify source media, send media, upload subtitle contents, or run a server.
- No broad storage, backup, network permission, metadata provider, API key, title/image/subtitle request, telemetry, ads, analytics, crash upload or cloud state.
- Keep AGENTS, DEVELOPMENT_LOG and accurate canonical project context current for every change. No branches or task PRs.
- Emulator and CI evidence are not CPH2531 measurements. Do not claim 60/120 FPS, thermals, battery, appearance or acceptance without device traces/report.

## Current local batch and next exact action

CI #318 confirms the speed popup can stay active while player chrome disappears; this is a production regression, now corrected locally with controlled expansion state and a post-delay guard. The regression waits three seconds, verifies the popup and title remain, selects a rate and captures Glass-enabled before/after screenshots. Static verification passes 40 Python contracts, 22 XML parses and `git diff --check`. Next: commit/push this repair with current context to `main`, inspect full CI #319/screenshots, fix failures, then finish the offline decoder/licensing/size and final privacy/security/efficiency reviews. No APK; signed v0.1.272 remains current. CPH2531 testing awaits the final integrated APK.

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
