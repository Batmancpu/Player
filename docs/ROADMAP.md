# brrPlayer roadmap and completion record
**Updated 2026-11-29.** This document is the active six-phase plan. Historical entries below are retained for traceability; the current status here takes precedence.

## Current product and release state

- Product: brrPlayer, package `com.mangoloads.player`; preserve permanent certificate and increasing versionCode. Legacy `com.batmancpu.player` is a separate app.
- Privacy: one persisted read-only local SAF tree, disabled backup, no Internet permission, metadata/subtitle provider, credentials, telemetry, advertising, cloud or backend.
- The user wants one integrated signed APK only after the full app and final efficiency review; normal CI APKs stay internal.
- Latest signed Release: v0.1.272 / versionCode 272.
- CI #336 (`46240237819`) fully passed 39 Android 15 tests, R8 launch/screenshots, unit/app/benchmark, offline/privacy/license/ABI and Room v1–v5. CI #337 (`46244244263`) fully passed Android 15, R8 launch/screenshots, unit/build/offline/privacy/license/ABI and Room v1–v5. The refreshed Glass-on capture was inspected and renders the catalogue.
- The Room v6 hide/restore commits are on main. CI #340 (`46246469920`, head `358c450`) and #341 (`46248117685`, head `c757a9d`) each completed 46/47 Android tests, with only the hide-title test failing. #341 showed Home remained active and the card clipped by the dock; the previous wait matched Home rather than Details. The current correction enters Movies and waits for details-only “Play video”. CI #343 (`46249842606`) failed because it matched Home. CI #344 (`46250836504`) ran 46/47 Android tests: the corrected Movies path opened Details, but the fallback swipe dismissed the sheet before the hide button action. The current UI update adds a descriptive accessibility pane and uses its forward-scroll action, with diagnostic pane/scroll nodes and no ambiguous gesture. CI #345 (`46252459380`) is running on the parent without the pane fix; a follow-up must include both changes. The exact Room v6 JSON log follows structural validation; the v6 snapshot plus migration/privacy/license/ABI/size gates remain pending.
- Playback identity selection, same-parent subtitle matching and episode-neighbor parsing/sorting run on cancellable `Dispatchers.Default`. The new job-cancellation change is in commit `4ccdea8`. CI #340's modal wait fix changes only a test; both are awaiting a fresh full CI run.
- No Release APK from this batch. CPH2531 display/playback, codecs, frame timing, thermals, battery and acceptance are not claimed.

## Phase status

1. **Private offline library** — source and synthetic tests cover one read-only selected SAF tree, scanning/recovery/cancellation, Room persistence and switching/forget flows. User confirmed v0.1.79 recognized four videos, retained the library offline after restart and switched folders. This phase is not device-accepted until its remaining OPPO checks are reported.
2. **Local catalogue/artwork** — title/year/episode parsing, bounded adjacent poster/backdrop matching, deterministic no-art fallbacks and bounded app-private video-frame previews are implemented with JVM/source/UI coverage. Real DocumentsProvider artwork quality on CPH2531 is pending. Local NFO synopsis/genre enrichment remains a candidate only if bounded, safe parsing is justified.
3. **Cinematic navigation and Glass** — Home/Movies/Shows/Search, details, local search, original identity/icon and the brrMusic-derived source-backed Glass dock/collapse behavior are integrated. Glass has a persistent effects-off path and accessibility/reduced-motion handling. CI screenshots verify layouts only; actual handset visual balance and performance remain pending.
4. **Local playback** — Media3 is primary; pinned GPL NextLib/FFmpeg is a local-only fallback for legacy containers. Xvid AVI first-frame and local selected SRT cue passed in CI #335. Do not promise every codec; target-device codec, battery and thermal tests remain pending.
5. **Captions and player controls** — local embedded/sidecar subtitle selection, ASS-family rendering, independent caption settings/placement and accessible transport are implemented and covered by CI journeys. Confirm production behavior across a broader synthetic format matrix before final release.
6. **Integrated polish and efficiency** — finish security/dependency/notice/license and privacy audits, review screenshot/Glass behavior, measure the arm64 Release package, close test defects, and compile device-ready Macrobenchmark/Perfetto procedures. Report only measured target-phone results; no benchmark percentage is claimed from emulators.

## Exact next engineering actions

1. Monitor the newest complete main CI run with the corrected Movies-grid hide journey, playback cancellation and schema JSON log. Inspect every Android, migration/schema, screenshot, offline/privacy/license/ABI/size gate; check in the exact validated v6 JSON.
2. Continue integrated player/caption/accessibility, privacy/security/license, package size and efficiency review.
3. Publish exactly one higher-version signed APK at the final gate. Keep device acceptance and performance evidence pending until actual CPH2531 results exist.

## Historical progress (entries below are retained for traceability; current policy is above)
- CI #240 / 44978138086 passed 53/53 Android 15 tests plus unit/build/Room v1–v4/privacy gates. Manage-sheet navigation-inset/transition readiness and subtitle picker selection are verified in CI.
- Active batch: independent subtitle appearance controls (size and vertical position) with local persistence/accessibility; CI is pending. The user clarified one signed APK per substantial, green batch, not per edit; continue between batches without routine phone-check pauses.
- Metadata direction changed per user: automatic matching/poster retrieval without per-user credentials, with only normalized title/year/type in application request fields. User says currently non-commercial and prefers an app-wide API key. TMDB officially requires a credential; none is available in repository config. Implement the app-level build path and deduplicated title-only matching, but do not make external requests until the credential is configured. Direct TMDB only; no Player backend or unreviewed provider.
- Keep the four remaining substantial work batches: (1) caption/player interaction, (2) automatic privacy-minimized metadata/artwork, (3) production Glass/navigation polish, (4) reliability/performance/security/size and final efficiency. Each batch ends with regression fixes and one signed APK; target-phone measurements/phase acceptance remain pending real device evidence.

## 2026-11-21 progress update — production Glass and title details
- CI #214 / 44961886974 passed all 51 Android 15 tests plus JVM/build/schema/privacy gates. CI #216/#218 compiled the Compose transport and all nine playback tests passed; the Manage-sheet Glass test remains under verification. #218 caught the test gesture firing before the full-height sheet heading appeared, and the helper now waits for the visible heading. No APK or Reno10 performance evidence.
- Before #214, CI #213 had four UI failures. The fixes to accessible Switch semantics, contentDescription lookup, navigation-state settling and metadata confirmation now pass in #214.
- Production library navigation has one bounded Haze dock with an effects-off fallback. The title page has a landscape hero that renders a deterministic offline gradient and can use app-private backdrop artwork only after a separately confirmed TMDB match. Artwork remains unblurred.
- Remaining work: verify the custom transport in CI; finish caption visibility/delay, production player Glass/accessibility, Macrobenchmark/Perfetto, and final release-size/efficiency review. Then publish one integrated signed APK. No interim APK. Reno10 frame-time/thermal/battery and acceptance evidence remain unavailable.

## Current implementation update — 2026-11-21

Room v3 offline metadata storage, encrypted user-managed TMDB settings, official TMDB Credits attribution, bounded fixed-origin HTTPS search client and manual title → candidate → separate confirmation flow are integrated. Confirmed data is cached in Room and shown offline; the only match operation is explicit and scoped to the current indexed folder. CI #115 / 44896086296 passed Android 15 tests plus unit/build/schema/privacy gates for transport and Credits. The app has the INTERNET capability for this opt-in stage, but no request occurs from scan, startup, scrolling or playback. Confirmed artwork cache/display is integrated after manual match; CI #122 passed. CI #123 attempt 2 passed offline/disabled-settings cache tests and all build/schema/privacy gates after attempt 1's transient UI timeout. Catalog poster tiles use local Files only. Live provider behavior, OPPO acceptance and performance remain unfinished. No installable APK/Release between milestones per user's request.

**Latest sidecar work (2026-11-21):** Room v4 persists opaque immediate-parent IDs (CI #130/#131 green). Playback now attaches only freshly revalidated same-parent local SRT/VTT/ASS/SSA/TTML children, with synthetic Media3 SRT decode coverage; CI #132 / 44911456180 passed Android 15 41/41, unit/build, Room v1-v4 schema and privacy gates. No installable APK/Release. Online subtitles remain unreviewed/unimplemented; subtitle delay/reset remains next. Do not publish an APK until the integrated app is ready. A focused Glass Lab dock readability/placement refinement and selected semantics regression passed in CI #136 / 44913968127 (41/41 Android 15 tests). CI #134's unrelated Pixel Launcher ANR and #135's test-query defect are documented. This remains a laboratory screen, not finished production Glass. Current playback follow-up adds a reversible immersive system-bar toggle; CI #138 passed the enter/exit accessibility test and all 42 Android 15 cases. The Compose title/track chrome now follows Media3 controller auto-hide; CI #144 passed 43/43 Android 15 tests, including tap restore and accessible exit. OPPO behavior remains unverified.

**Current QA follow-up (2026-11-22):** CI #221 passed the 52-test Android 15 suite and captured Compose transport; its title was visibly cramped at 320px. CI #222 verified Glass Lab titles scroll clear of the dock. CI #223 verified explicit local SRT selection and cue callback; its sole runtime failure was an intermittently undelivered shell touch against the player's video surface. Commit `1c19a08` exposes an accessible control-restoration click and replaces verbose top-row text with original icon buttons to improve title room. CI #224 stopped at Android test compilation because the new accessibility test lacked a class-local `awaitNode` helper; the helper is added and #226 is pending. A README concept image is labeled as illustrative, not a shipped screen. Subtitle offset UI remains deferred because pinned Media3 1.11.1 stable does not provide the new unstable setter in 1.12.0-beta01.

**Current player/catalogue batch (2026-11-22):** CI #226 passed the 53-test suite, JVM/build, Room v1-v4 schema and privacy checks after the accessible surface control fix. Its capture confirms the player title fits; video remains synthetic black. Commit `91aabf2` replaces the native track dialog with a Compose sheet for supported audio/subtitle tracks, Automatic restore and Subtitles off. CI #227 exposed a missing TalkBack click action; CI #228 then exposed an unsupported `role` assignment in the attempted semantics fix. Current source retains the role supplied by `selectable` and adds merged label/selected/activation semantics. A new Home feature hero uses only already-cached app-private backdrop artwork and local play/details actions. Android test validation is pending. Delay UI remains deferred pending stable Media3 API.

---

## Historical implementation status — 2026-11-15 (superseded by current progress above)

The user-reported v0.1.79 checks on OPPO CPH2531 confirm four movie/video titles with years, selected-folder use, library persistence after airplane-mode restart and folder switching. Cancellation feedback was unclear; Glass Lab looked broken in that version. The newer offline catalogue/details, local Media3 playback/resume, scan feedback and Glass preview are in signed v0.1.91, but that preview and its performance remain untested on OPPO. Phase 1 is not accepted.

Main now has exact Room v1/v2 schema history, the default-off normalized metadata query contract and a separately persisted manual-match foundation. CI #97 and #98 passed 17 Android 15 cases and all build/schema/manifest/signing/certificate gates. The current change adds explicit legacy and Android 12+ cloud/device-transfer backup exclusions while retaining `allowBackup=false`; focused Python tests pass 7/7 and CI #99 / 43740997631 passed Android15 17/17, builds/schema, compiled manifest/privacy and permanent signing-certificate gates. Its versionCode99 signed APK is CI-only; no Release was published. No HTTP, credential, network permission or release is part of this slice. Android 16 QPR2 cross-platform iOS transfer remains unconfigured because no iOS counterpart identifiers exist. Continue on `main`; handset acceptance and performance measurements require actual OPPO evidence.

# Player — six implementation phases

Status: implementation order approved 2026-11-14. This document supersedes the older ten-phase breakdown and remains the engineering sequence. Work is grouped into no more than five substantial batches; use small commits and CI throughout, then publish one signed APK after the integrated app and final audit are complete. Do not create an APK for individual commits or wait for routine phone checks before continuing independent work. Historical details and technical rationale remain in PROJECT_CONTEXT.md, CHAT_HISTORY.md, docs/ARCHITECTURE.md and docs/DECISIONS.md.

## Current progress — 2026-11-29

CI #327 (`46228858353`, source `70c8a54`) built Kotlin/native production code and ran 39 Android 15 tests: 37 passed. The Xvid test revealed missing legacy AVI demux routing; the speed-menu test also needed a state-backed assertion. AVI/DIVX/ASF/WMV/FLV now route through the same local-only NextLib FFmpeg extractor. CI #331 exposed the pinned `video/mp4v-es` renderer-map omission. Commit `43037cf` applies the exact MIME→mpeg4 patch to the generated copy; pre-fix CI #334 failed as expected. CI #335 passed Android 15 instrumentation with Xvid first-frame and selected local SRT cue; its R8 launch and screenshot capture passed; the verification job is assembling unit/app/benchmark builds before its remaining gates. The current CI security slice disables checkout credential persistence and guards both checkout steps; local Python 59/59 and XML 24/24 pass. No APK. Next: complete #335, commit the security slice, inspect its full verification run and continue the final integrated review. Latest Release remains v0.1.272; CPH2531 evidence is absent.

### Historical progress — 2026-11-21

The player has local Media3 playback, title and episode navigation, track selection, sidecar caption rendering outside the video zoom frame, resize modes, fullscreen/auto-hide, resume handling and playback speed. Production library navigation is connected to one bounded Haze dock with an effects-off fallback. CI #206/#207 exposed accessibility/layout regressions; CI #208 stopped before tests due to a composable string lookup inside a semantics lambda. The dock-label scope fix compiled, but CI #209 found a second composable-scope issue in the new poster description before tests ran. Both are corrected; portrait offline poster art and bounds coverage are queued for CI #210. The remaining work includes robust subtitle selection/delay, production player control-surface design, accessibility review, release-like size/performance analysis and a single integrated signed test APK. Reno10 frame timing/thermal/battery results and phone acceptance must remain unknown until measured on-device.

## Completion and phone-test rule

Use the six phases below as a staged engineering plan, with automated CI after focused main commits. Do not stop for a phone install or publish an installable APK after each phase. Continue integration independently while the user is away. Once the complete catalogue/player/Glass experience is implemented, tested and documented as one coherent app, produce one signed Release APK with the permanent certificate and a complete phone-test checklist. Fix findings from that final test with higher-version updates. Never claim OPPO acceptance, FPS, thermal or battery results without device evidence. Keep AGENTS.md and DEVELOPMENT_LOG.md current on every change, preserve small main-only commits, and keep the Obtainium update chain intact.

**Release rule:** Use the established permanent keystore approved and created on 2026-11-14 (see docs/ANDROID_SIGNING.md), alias and current app identity `com.mangoloads.player` for every brrPlayer APK. The older key was superseded before the first signed release. The legacy package `com.batmancpu.player` remains separate. Do not regenerate or rotate the established key. Increment versionCode on every new installable APK. Never publish unsigned/debug APKs as an Obtainium update. Manual milestone publishing is preferred to publishing every small commit.

## Phase 1 — Offline media library and one-folder privacy (ACTIVE)

**User-visible outcome:** choose one Android local folder; Player recursively finds movies/episodes/subtitle sidecars in that folder and subfolders; shows a plain, navigable offline list and remembers it after restart. No TMDB/API requirement, metadata/network request, Glass dependency in production, or playback needed.

Implementation steps in small commits:
1. [x] Android shell and system OpenDocumentTree selector; allowlist local external-storage DocumentsProvider only; persist **read-only** grant, revalidate the selected root on restore, and recover from unavailable/revoked grants. Source and unit/instrumentation coverage are in CI; OEM behavior remains unverified.
2. [x] Pure cancellable, sequential scanner with video/sidecar classification, duplicate handling and containment checks. JVM tests cover nesting, duplicates, cancellation, provider failure, cycles, depth, width and row limits.
3. [x] SAF provider adapter enumerates immediate children beneath the one granted tree, reads bounded metadata without opening source video bytes, rejects unsupported authorities/out-of-root rows, propagates cancellation and fails on incomplete/provider-error listings. Synthetic Android cursor/cancellation tests are in CI; OPPO provider behavior remains pending.
4. [x] Scan/progress/error/cancel/results UI uses real indexed documents, preserves the last complete library after cancellation/failure, and offers folder change/Forget/reconnect. CI #315 passed the cancellation/cache-playability regression; actual CPH2531 provider/revocation/restart acceptance remains pending.
5. [x] Deterministic filename parser handles movie/year and TV episode patterns, noise, Unicode and grouping. Parser/catalogue unit tests run in the Android CI workflow; metadata stays filename-derived and offline.
6. [x] Room persists selected-tree identities and media metadata offline. Complete and successful-empty reconciliation is transactional; incomplete scans cannot remove cached rows; folder activation isolates trees. Historical migrations v1–v5 are verified; v6 adds reversible title visibility and its CI/schema verification is pending.
7. [partial] Automated unit and synthetic Android coverage exists for nested folders, out-of-tree exclusion, duplicate/cycle/bounds, grant recovery, cancellation/failure, empty scans, rescan/reopen/tree isolation, migration, privacy and UI playability. Actual OPPO checks for provider quirks, revocation/regrant, restart, source immutability, performance, thermals and battery remain pending; no phase acceptance is inferred from emulator CI.
8. [x] Add confirmed “Remove folder from Player”: clear Room index and persisted read-only grant with a retry path; original files are never deleted. CI #104 passed grant manager tests; CI #105 is checking resume-position cleanup and confirmation/cancel UI. Real provider behavior remains for the final phone checklist. No MANAGE_EXTERNAL_STORAGE/READ_MEDIA_VIDEO permission.
9. [pending CI] Add reversible title-level hiding and Manage restore with Room v6. Store selected-tree/document identities only, retain originals and resume points, serialize with scans, and prune hidden IDs only after a completed scan.

**Phone test gate:** choose one local Movies folder with nested show folders; scan shows only selected descendants; close/reopen app offline and still see library; rescan reflects additions/removals after success; permission loss recovers; switching folders replaces library without scanning the old tree. Install signed APK from GitHub Release; track subsequent releases in Obtainium. Until the user confirms, phase 1 remains in progress.

## Phase 2 — Local identification, artwork and metadata (ACTIVE DIRECTION: OFFLINE ONLY)

**User-visible outcome:** clear local titles, years, seasons/episodes and nearby artwork without remote lookups, credentials, fees, or inaccurate provider listings.
- Parse supported movie/episode naming patterns on device. Keep the original SAF document identity separate from the displayed title and preserve the filename for the user to inspect.
- Match only supported adjacent image files within the selected tree; prefer exact normalized media/title names and explicit poster/backdrop suffixes. Generic covers are used only when a sibling listing is unambiguous. Never scan outside the granted tree or read video bytes for image matching. When a visible title has no matched image, lazily decode one bounded frame from its already-authorized local video into app-private cache; never write beside the media, and clear the retired tree's generated cache on switch/Forget. JVM matcher/cache-policy tests, source-boundary checks and synthetic Android layout coverage are in CI; real SAF-provider artwork and image quality on CPH2531 remain pending.
- Use local NFO/artwork sidecars only when their parser and size bounds are reviewed. Keep invalid/absent art as a stable designed placeholder; never fabricate descriptions, cast or ratings.
- Do not call TMDB, Wikidata, Commons or any other remote metadata/image provider. Do not request, inject or store provider credentials. The production APK must remain without `INTERNET` permission. This supersedes older online-metadata steps below and D-037; D-039 is current.
**Phone gate:** test exact local poster/backdrop association, ambiguous shared-folder fallback, no-art cases, airplane-mode operation and persisted library on CPH2531.

## Phase 3 — Cinematic catalogue and navigation

The Apple-inspired original design system, quality states and high-contrast/fallback screen layouts begin here. The currently integrated bounded Glass dock/player controls are early Phase 6 components; final screen-by-screen polish and physical-device performance evidence remain in Phase 6. Keep every catalogue flow functional when Glass is disabled.

**User-visible outcome:** complete real home/library with poster shelves, films/series, details, seasons/episodes, local search, empty/offline states and settings.
- Reuse Room state, accessible Compose navigation and image loading. Keep content crisp and functional without Glass.
- Stress with 100/500/1000 files, long titles, no artwork, large text, TalkBack and scroll restore.
**Phone gate:** browse a real mixed library end-to-end, search, open details, switch offline and rotate without lost selection or crashes.

## Phase 4 — Built-in local playback

**User-visible outcome:** open a video from the catalogue, play/pause/seek, resume position, full-screen/orientation and audio focus without uploading/streaming any media.
- Use AndroidX Media3 as the player/UI and content-only SAF source, with the pinned NextLib hardware-first decoder extension as a software fallback. Validate owned MP4/MKV/WebM files, decoder switching, licence notices, universal APK size and CPH2531 thermals; consider LibVLC only if gaps remain after this extension.
- Keep engine behind an interface; handle unsupported containers, codecs or permission failures safely.
- Persist resume points in local app data. No source media edits.
**Phone gate:** test mixed MP4/MKV/WebM assets on CPH2531 with real decoder, performance and failure evidence.

## Phase 5 — Audio and subtitle tools

**User-visible outcome:** embedded audio/subtitle selection, sidecar/local subtitle import, adjustable subtitle delay/reset, local embedded and sidecar subtitle selection, presentation and delay controls; online subtitle services are out of scope.
- Surface language/codec/channel labels as available; compact, uncluttered controls.
- Select embedded tracks or import matching sidecar subtitle documents from the same selected SAF tree; keep captions independent of video scaling.
- Do not add remote subtitle lookup or download without a new explicit privacy decision; original media/subtitles remain untouched.
**Phone gate:** switch embedded tracks, load sidecar captions, verify captions remain independently positioned during video zoom/resize, and test supported delay/reset behavior.

## Phase 6 — Liquid Glass, accessibility, performance and launch

Apply the screen-by-screen brrMusic Glass renderer specification in `docs/DESIGN_SYSTEM_AND_PERFORMANCE.md` and `docs/GLASS_ENGINE_REVIEW.md`. Benchmark its bounded source-backed chrome against fallback on CPH2531, including frame overruns and thermal behavior. Do not promise 60/120 FPS until physically measured.

**User-visible outcome:** polished Apple TV-inspired cinematic presentation with restrained iOS-inspired Liquid Glass on functional controls; reliable fallbacks and verified stable release.
- Validate the vendored brrMusic dock/renderer and licence notices; Glass remains bounded to functional chrome and is not Apple code.
- Glass limited to navigation, sheets and controls, not posters/video; reduced-motion/transparency and unsupported GPU fallbacks.
- Accessibility, battery, cold start, scrolling, offline, caches, source privacy and licences verified on handset.
**Phone gate:** all earlier journeys function with Glass on/off; 60-Hz target and no confirmed instability; final signed APK update and licence/privacy checks pass.

## Current release and implementation state — 2026-11-22

- Latest public installable APK: signed [v0.1.250](https://github.com/Batmancpu/Player/releases/tag/v0.1.250), versionCode 250, package `com.batmancpu.player`, APK SHA-256 `445ef633f4ac0f09fb27dfd1affad43e5d250c73cd245b4a17ed266601b964b1` and the unchanged permanent certificate. CI #250 passed 55 Android 15 tests, JVM/debug build, Room v1–v4 schemas, manifest privacy, signature and certificate checks.
- Release #250 includes local catalogue, local Media3 playback, audio/subtitle selection and persisted adjustable caption size/position with accessible reset. CI screenshot coverage is synthetic; it is not target-handset acceptance, codec coverage beyond the fixture or a performance benchmark.
- User has confirmed on v0.1.79: four videos recognized with names/years, selected-folder use, offline restart retention and folder switching. Full Phase 1 permission recovery/cancellation/change scenarios remain unverified. None of the six phone-testable phases may be called accepted without user/device evidence.
- Current signed v0.1.250 still uses manual opt-in/search/confirmation; the next source batch is in progress locally and is unverified/unpushed. It adds release-only publisher-credential injection (debug remains keyless), removes per-user credential entry from settings, keeps local consent explicit, and performs exact unique title/type/year matching with private artwork caching only when an opted-in detail page is open. Six pure JVM policy cases plus credential and Android auto-lookup coverage are written but unrun. No publisher key exists, so current releases remain offline for TMDB. No path, full filename, SAF/document identity, subtitle or media bytes may be sent.
- CI #250 also verified the new caption control accessibility and release certificate. Actual OPPO CPH2531 profiling, subtitle legibility, Glass quality, thermal/memory and all phase phone gates remain unverified.
- No marketing/120-FPS claim: actual OPPO CPH2531 profiling (60-Hz FrameTimingMetric/Perfetto baseline, then optional120-Hz and thermal/memory checks) remains future evidence.
- Release policy: increase versionCode from GitHub Actions run number, preserve `com.batmancpu.player` and the permanent certificate, install only Release APKs, never debug artifacts; maintain `allowBackup=false`, one read-only local SAF folder and no original-media writes.
- Estimate of whole product completion is intentionally not refreshed here; the six phases have unequal work and no phase has full phone acceptance yet.


## 2026-11-21 — artwork implementation
Coil Compose 3.6.3 Apache-2.0 decodes only app-private cached Files; no image-network module. Fixed unauthenticated CDN transport enforces host/path/redirect/time/byte/pixel bounds and cancellation. Atomic no-backup cache is capped at 96 MiB. Metadata is saved first; poster download follows only the separate confirmation action. Instrumentation uses fake API/artwork and synthetic PNG. CI pending. Do not produce installable APK until the integrated app is ready.


## 2026-11-21 — artwork integration verification
CI #121 attempt 2 passed the corrected manual confirmation/artwork test, Android 15 integration, JVM/build, Room schema and privacy checks. Attempt 1's UI failures all reported Pixel Launcher not responding; rerun passed. No user APK/Release. A new slice displays cached confirmed posters in lazy catalogue cards, with crisp artwork, contrast scrim and original placeholder when no poster exists. It reads only app-private Files; rendering/scroll does not request artwork. Verification pending. Device rendering/performance remain open.


## 2026-11-21 — grid posters and reference license
CI #122 passed the poster card change and all existing Android 15/UI, unit, schema and privacy gates. Cards render only existing app-private confirmed artwork locally; no CDN request while browsing. A new offline/disabled-setting safety regression is in CI. Licensing research recorded below in UPSTREAM_AND_PRIVACY: user's FCZenith project and immediate Zenith use GPL-3.0; Player takes visual/design inspiration only and copies no source or assets. No user APK/Release; continue to one complete final candidate.


## 2026-11-21 — accessibility copy and bounded test waits
Removed unbounded instrumentation waitForIdleSync calls that caused transient CI #123 preview timeout; the exact previous source passed attempt 2. Tests now poll accessibility and callbacks with finite deadlines. Corrected library note to state TMDB artwork/matching are optional and local use remains offline. Follow-up CI pending.


## 2026-11-21 — player controls progress
The local Media3 player now exposes explicit selectors for supported embedded audio and subtitle tracks; the subtitle selector can disable text rendering. This is source work pending CI and is not a completed phase or device result. Continue with safely associated local sidecar subtitles, subtitle-delay controls and playback polish, then finish cinematic navigation/Glass and prepare one integrated signed APK for phone testing. User requested no interim installable APKs. Actual OPPO acceptance and measured frame/thermal/battery evidence remain pending.

## 2026-11-28 — Earlier player batch continuation (superseded by authoritative state above)
At the time of this checkpoint, CI #286 verified the native SurfaceView still-capture fix across 57 Android 15 tests plus unit/build/schema/privacy checks; the blue PixelCopy frame was synthetic evidence only. The then-unverified series-navigation work was subsequently committed as `e501bf8` and passed CI #287. The then-planned resume shelf is in the current working tree and awaits CI #288. The integrated app still needs final player/catalogue review, stale remote-metadata-code cleanup, full privacy/security/size checks, and one signed higher-version APK after the integrated batch is green. No intermediate APK is produced.


## 2026-11-21 — player selector correction
A live source audit found the prior selector commit was documentation-only; its CI did not test selector code. Corrective source now adds Media3 embedded audio/subtitle selectors and an Android test for the synthetic audio selector; this is unverified pending CI. Continue sidecar subtitle discovery, delay controls and later cinematic/Glass work before creating one integrated installable APK. Phase gates and OPPO acceptance remain open.


## 2026-11-21 — Phase 5 sidecar foundation
CI #126 verified embedded Media3 audio selector integration. New source propagates opaque SAF parent identity from immediate-child enumeration and matches only supported same-parent subtitle names with deterministic bounds; scanner and matcher tests are pending CI. This is foundation only: Room still needs a non-destructive migration to persist parent IDs, and playback still needs validated local subtitle URIs. Continue both before calling sidecar support integrated. No interim APK.


## 2026-11-21 — Room v4 parent persistence in progress
CI #129 / 44908615223 verified subtitle-matcher fixes. Current work adds an additive v4 `parentDocumentId` migration, stores scanner-captured opaque IDs in Room and restores them offline. It verifies old rows receive empty parent IDs and historical schemas remain unchanged. Pending CI/schema artifact. Next wire only validated same-parent supported subtitle URIs into Media3; no source file writes.


## 2026-11-21 — Room v4 parent persistence verified
CI #130 / 44909463881 passed Android 15 migration/offline persistence, JVM/build/schema/privacy. The exact KSP-generated Room v4 snapshot is committed, preserving v1-v3. Parent IDs survive database close/reopen; legacy records receive an empty parent value and do not acquire guessed sidecar relationships. Next implement local sidecar URI validation/playback and tests. No installable APK at this intermediate step.


**Catalogue detail update (2026-11-21):** Series details now group local parsed episodes by season and present compact episode numbers; the underlying document IDs remain the playback identity. This is a filename-derived grouping only. Episode titles and artwork still require explicit, confirmed metadata matching. CI pending.


**Playback chrome correction (2026-11-21):** CI #151 reproduced the header staying visible after Media3 reported active playback. An explicit Compose timeout now hides the PlayerView controller and header together while playing, retains controls when paused and restarts on reveal. Verification pending.


**Playback format research (2026-11-21):** DEC-021 keeps Media3 primary while target-device local corpus coverage is unmeasured. Official docs support common containers but device decoder availability determines codecs. LibVLC (LGPLv2 engine) is a candidate fallback only after measured failures and package/performance/license review. No universal format promise.


**Catalogue presentation (2026-11-21):** The default library now groups movies and TV series into horizontal poster shelves; search and type filters use the adaptive grid. This is still the local catalogue milestone, not final Apple TV-inspired polish. CI pending; OPPO scrolling and performance unmeasured.


## Updated delivery directive — 2026-11-21
The user requested a signed APK checkpoint now and wants implementation to continue through the remaining batches without pausing for interim phone installs. This supersedes earlier historical statements that no APK should be published between milestones. CI #173 passed Android 15 instrumentation (46/46), unit, schema, privacy and identity gates on `7cbff28881332f7da8de418b8b348166885ff857`; the next release-triggered run must pass the existing permanent-key signing and asset checks before the APK is called published. Keep actual Reno10 acceptance/performance as final evidence; never infer it from CI.

## 2026-11-21 — Signed APK v0.1.174 verified
- GitHub Release: https://github.com/Batmancpu/Player/releases/tag/v0.1.174; asset `Player-release-174.apk`, 32,313,420 bytes, versionCode 174, package `com.batmancpu.player`.
- APK SHA-256: `87d6af82c695ce61a8ca14dd117340086bd085cfe7f2622325152f5e9a1f2eb2`. Permanent certificate SHA-256: `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`. CI #174 passed Android 15 integration and signing/privacy/identity checks. This is a progress checkpoint, not final app acceptance; user does not need to test before the next batch.
- Current main has a Glass Lab navigation/overlay repair committed as `879b19902672d5e2686c628029800f1df6b03c00`; CI #175 is verifying it. Next action: inspect its UI test/screenshot result, then continue player format/subtitle, production Glass, and measured performance work.
## 2026-11-21 — Glass Lab batch verified on Android 15 CI
- CI #177 passed the Glass Lab return, dock bounds, and effects-off fallback UI checks; its synthetic on/off screenshots were inspected. CI #178 passed the full 46-test Android 15 integration suite plus unit/schema/privacy/identity gates after connecting one shared tab interaction source to the bounded Haze surface.
- Haze's existing pressed style now animates lens lighting/refraction and subtle scale; `GlassReducedMotionPolicy.System` is retained. The spring selection pill remains original Compose code. Haze is still lab-only; the screenshots are emulator evidence, not OPPO frame-time, thermal, or premium acceptance evidence.
- Next: apply measured design principles to production navigation and finish player/format/subtitle workflows; then build reproducible Macrobenchmark/Perfetto coverage and do the final release-size/performance audit.

## 2026-11-21 — Completed local playback resume behavior (verification pending)
- The Phase 4 implementation now resets its checkpoint to the beginning when Media3 naturally reaches STATE_ENDED; controls are shown again at completion.
- The new Android integration test uses only the generated synthetic fixture and asserts zero/paused checkpoint output. Await CI. Phone validation still requires OPPO.

## 2026-11-21 — Guarded completed-video resume state (verification pending)
- A shared checkpoint normalizer keeps zero/paused resume state through periodic and lifecycle saves after STATE_ENDED. The saved play intent is also cleared.
- CI test now waits across a periodic checkpoint interval; device result remains pending.

## 2026-11-21 — CI playback test timing correction
- CI #180's synthetic video is 30 seconds, longer than the test's 20-second wait from position zero. Start at 29 seconds; retain the post-completion timer assertion. No OPPO evidence is implied.

## 2026-11-21 — End-of-playback resume handling verified
- CI #182 / 44949435610 passed all 48 Android 15 instrumentation tests, unit tests, build and Room v1-v4 schema verification, including the near-end synthetic playback test and delayed checkpoint assertion.
- CI #180/#181 failures were test timing issues against a 30-second synthetic fixture; #181 also had a Pixel Launcher ANR. Release-only checks were skipped in #182.
- Continue Phase 5 subtitle tools and the planned production navigation/Glass work. No OPPO acceptance or FPS evidence is claimed.

## 2026-11-21 — Functional library navigation implementation
- Added Home, Movies, Shows and Search destinations for the local catalogue. Movie and series destinations use the same real parsed Room catalogue; Home keeps both shelves and Search focuses local title search.
- Replaced redundant type chips. Search has an empty prompt, and tab selection uses Material3 semantics. CI pending; OPPO layout/accessibility still needs end-of-app validation.
- The production bar is currently a solid fallback; bounded Glass is still scheduled for Phase 6 after navigation works.

## 2026-11-21 — Navigation selected semantics test correction
- The first navigation test run found the Movies shelf heading before the bottom-tab label, so the helper reported a false failure after movie-only filtering passed.
- Search all matching nodes and their ancestors for selected semantics. Build and remaining Android tests passed in CI #184; rerun the corrected assertion.


## 2026-11-21 progress update — production navigation
- Home/Movies/Shows/Search navigation is implemented and filters the local catalogue. Android 15 CI exposed a selected-tab accessibility state reporting gap; explicit selected/not-selected state descriptions and an assertion are now committed, pending CI.
- Sequence: verify navigation → complete player caption controls and playback interaction polish → apply bounded control-surface Glass and accessibility/reduced-motion fallbacks → run release-like size/performance checks and prepare one integrated test candidate. Physical Reno10 FPS/thermal evidence remains a required user-device measurement.


## 2026-11-21 progress update — playback controls
- Production library navigation now announces selected destination state for accessibility. CI #185 surfaced the issue; explicit state descriptions and regression coverage are committed, awaiting a new CI result.
- Added local Media3 playback rate choices (0.75×–2×) and synthetic UI coverage. Next: CI verification, remaining subtitle/player control polish, bounded Glass and release-like performance/size checks. Final user-device acceptance and Reno10 performance evidence remain separate gates.


## 2026-11-21 verification update — navigation and playback controls
- CI #203 / 44952898549 passed 50/50 Android 15 instrumentation tests, unit tests, app build and Room v1-v4 schema export. This verifies the production navigation selected-state announcements and local playback-speed menu selection.
- Release-specific signing, manifest and certificate jobs were skipped on the development push. No APK or release was produced. OPPO device experience and performance remain unverified.
- Next engineering slice: address the user's Glass Lab dock report, continue subtitle/player controls, then production Glass and the final efficiency/performance review before one integrated signed APK.

## 2026-11-22 — Caption controls batch: signed release published
- Local playback now has persisted, bounded subtitle text-size and bottom-position controls that operate on Media3's independent caption viewport (captions remain outside video Fit/Fill/Zoom transforms). The dedicated sheet opens expanded, scrolls with navigation insets, provides reset and accessible range/set-progress actions.
- CI #250 / 44985028603 passed all 55 Android 15 tests, unit/build, Room v1–v4, release privacy, signing and permanent-certificate checks. Published [v0.1.250](https://github.com/Batmancpu/Player/releases/tag/v0.1.250), APK SHA-256 `445ef633f4ac0f09fb27dfd1affad43e5d250c73cd245b4a17ed266601b964b1`, versionCode 250. Reviewed CI #247's 320×640 screenshot; Reset and both sliders are in safe bounds.
- Next: implement automatic normalized-title/year/type metadata and artwork with no per-user connection. Require explicit local opt-in and app-key configuration; fail closed without the publisher credential, preserve manual overrides and offline cache. No Reno10 performance or phase acceptance is implied.


## 2026-11-21 build correction
CI #205 / 44955249002 failed before instrumentation at LocalLibraryScreen.kt:517 because the new Glass toggle used Compose `contentDescription` without importing it. The import is corrected; no tests ran on that commit. Await the new full CI before continuing visual tuning.

## 2026-11-22 — Current automatic metadata batch status
The first visible-card change is pushed on `main` as `4fcb20b`; lifecycle/suppression fixes are `0f1e56d` and `0eb7e3f`. CI #254 exposed a Kotlin critical-section compile error, fixed in `0f1e56d`. CI #255 compiled and ran 58 Android 15 tests, 56 passed; the visible auto-match/artwork and transactional explicit-remove guard passed. CI #256 ran 58 Android 15 tests, 57 passed; its only failure was a test trying to click an offscreen About row after a prior scroll. The test ordering is corrected locally, along with publisher-key versus user-consent details copy and a keyless-details regression. Next run must pass the full Android 15, JVM/debug, Room/schema and privacy pipeline. No metadata APK/Release yet. A live publisher credential is still absent, so the eventual release cannot fetch TMDB artwork until one repository-level credential is configured. No per-install API-key entry is planned; consent remains explicit and default off.

## Metadata setup clarity follow-up — 2026-11-22 (unverified)
Local UI copy now separates missing publisher credential from viewer consent. A keyless build explains that users do not need a personal key/account and does not offer a dead-end settings button; only a key-configured build with consent off links to privacy settings. Old personal token-entry resource strings are removed. CI #256 was already running on earlier source, so this change still needs Android UI/privacy CI before release.

## CI #257 test timing follow-up — 2026-11-22
CI #257 (`44991307788`) compiled app/test sources; 58/59 Android 15 tests passed. The new keyless-details UI regression ran before its bottom-sheet entrance/lazy content settled, so accessibility exposed only Close. The test now waits through the existing bounded screenshot settle before reading/scanning sheet contents. This is local/unverified; next is full CI #258. No APK or downstream gate ran.

## 2026-11-22 — Metadata source CI verified
CI #258 (`44991846015`, commit `76ae8d7`) passed all 59 Android 15 tests, release-checker fixtures, unit tests, debug assembly and Room v1–v4 schema verification. Release-only signing/privacy/certificate/publication steps were skipped on a regular source push. No Obtainium APK exists for this change. Automatic TMDB results still need the one-time publisher Actions credential; user-specific token setup is removed, while local opt-in remains explicit. Continue the next substantial Glass/navigation/player batch. Defer a single signed higher-version APK until the credential is present and all release-only gates pass.


## 2026-11-22 — brrPlayer identity release and next Glass batch
The signed identity/offline-preview build v0.1.262 passed the release gate and is published at https://github.com/Batmancpu/Player/releases/tag/v0.1.262. This is a new package; first-run SAF selection is required. It is not the brrMusic-backed Glass build. The user clarified that brrMusic is the sole Liquid Glass engine/dock reference and the keyboard app is only for icon inspiration. Current in-progress Glass changes replace Haze with the selected brrMusic renderer/dock and include GPL/third-party compliance, system reduced motion, effects-off fallback and collapse UI coverage. This batch remains pending CI and a later signed release; no OPPO smoothness/thermal claims are made.

### Provider credential constraint — 2026-11-22
The user declined supplying an address for TMDB registration. Do not request it again; do not block app release on a shared TMDB credential. TMDB has no anonymous search endpoint. Evaluate a keyless public Wikidata lookup plus Commons imagery (variable coverage, individual file credits, not reliably posters) behind the same explicit opt-in/minimum-title payload, and keep the offline local-artwork path first-class. Provider integration is pending license/endpoint/rate/user-agent and image-attribution validation.

### Superseding metadata scope — local-only, 2026-11-22
The user rejected online metadata opt-in because remote results may mislead and can carry fees. Supersedes the credential/Wikidata exploration: no remote provider integration or requests. Next privacy task removes INTERNET permission, metadata settings/actions and network transport in a focused change; retain local folder scanning/playback and implement local art/sidecar support. Do not describe the currently released build as network-free until removal passes manifest and CI checks.

### Offline-only privacy hardening implementation — 2026-11-22
Removed app INTERNET permission and Actions secret injection; generated TMDB credential is hard-coded empty. Android merged-manifest regression and release verifier now reject Internet permission. CI #269 passed Glass source before this change; run the complete suite again for this stricter permission boundary. Next: CI verify, then one signed Glass/offline candidate at the substantial batch boundary. Do not add provider integrations or request credentials.

### CI #271 — Glass/offline source verified
CI #271 (`45001123629`, `0ef027a`) passed Android 15 instrumentation and the full non-release checks, including compile, unit/Python tests, Room v1–v4, and merged-manifest no-INTERNET assertion. No APK was produced. Next: single signed candidate at batch boundary; then continue from actual CI issues and preserve the real-device acceptance/performance gate.

### Signed Glass/offline candidate published — 2026-11-22
v0.1.272 (`com.mangoloads.player`, versionCode 272) is published at https://github.com/Batmancpu/Player/releases/tag/v0.1.272 after CI #272 passed instrumentation, unit/build/schema, no-INTERNET APK manifest, permanent signer and hash checks. The current substantial batch adds the brrMusic-derived Glass dock and enforces the offline/no-provider boundary. Actual CPH2531 appearance/performance is still unverified. Next: local artwork/sidecar enrichment, finish remaining player/accessibility coverage and inspect release-like performance without unsupported FPS claims.

### Local artwork/sidecar batch started — 2026-11-22
The next offline enhancement resolves nearby artwork from the selected SAF tree only: exact image/video basename or safe poster/cover/folder names, bounded to JPG/JPEG/PNG/WebP and small directory listings. Generic movie art is avoided when multiple videos share a folder. Visible cards/hero use local content URIs; no media image indexing, source writes, video reads or network calls are introduced. Matcher JVM/Python tests are added. CI and phone screenshots are pending; no APK yet.

### 2026-11-28 — CI #296 artwork test-discovery repair
The thumbnail production source compiled in CI #296 (`46190605360`, `687ed71`), but Android test discovery stopped because the new JUnit fixture returned `Boolean` from its `runBlocking` block. The Pixel Launcher ANR dialog that followed contaminated later UI tests; rerun from a clean emulator after changing the entry point to `runBlocking<Unit>`. The correction and an explicit signature contract are local. The video-frame artwork is not CI-verified yet. Next: run full CI, resolve actual failures, then continue subtitle-delay/reset and player controls. No APK or CPH2531 evidence.


### 2026-11-28 — Subtitle timing and clean artwork-test retry prepared
The current uncommitted player batch adds a local ±10-second subtitle delay control in 100-ms increments, reset with caption size/position. The player wraps the pinned Media3 text parser factory and changes cue timestamps without touching subtitle payloads; adjusting a value reparses the current SAF item at the same playback position and restores play intent. Seek bounds are shifted, and negative delay requests pre-seek cues so subtitles spanning a seek point can still render. Added pure parser/timing tests, persisted-setting and accessible-control tests, and a synthetic local SRT playback assertion. CI #296's production compile passed but Android test discovery failed because the video-art JUnit fixture returned Boolean; its `runBlocking<Unit>` correction is included. Local Python checks pass 30/30, 21 resource XML files parse and whitespace is clean. Kotlin/Android checks await CI; no APK. Next: commit/push this integrated batch to `main`, run every CI gate, fix actual failures and inspect screenshots before proceeding to the remaining Glass/accessibility/performance backlog. OPPO acceptance/performance are still unmeasured.


## 2026-11-29 — Playback selection cancellation follow-up

A source review after moving large-catalogue selection to a worker found cancellation was cooperative inside the selection loop but not requested when the user tapped a different title or closed playback. The prepared ViewModel change explicitly cancels the previous job on a new request and clears/cancels it on close; folder switches already use closePlayback. The static contract covers those call sites. CI #337 passed; #340 was actively testing Room v6; #341 was queued for the prior selection implementation. The prepared follow-up and its cancellation assertions await a fresh CI run. No APK or CPH2531 result. Next: inspect the newest full CI and exact Room v6 JSON, check in the generated snapshot and update schema identity coverage, then continue the single final-candidate quality pass.


## 2026-11-29 — Exact schema snapshot review path

Added an after-validation, delimited Room v6 JSON print to CI and a Python contract for its presence. The next fresh full verification run should let the schema be copied verbatim from the Actions log rather than reconstructed. This changes no app behavior and makes no schema claim until the full secondary job passes. Next: review printed v6 JSON, check in it exactly, update the identity test to v1–v6, rerun CI and continue final player/privacy/license/size/efficiency review.
