## 2026-12-21 · Player quality and Water separation

[Current programme](docs/player-quality/README.md) · Owner paused the Mango sequence. Keep current rendering frozen. The next explicit Player quality GO starts Q0.00, never automatic B5 publication or B6/B7. Water owns future controls, motion, glass and scroll behavior. Integration requires measured handset readiness and separate approval.

2026-12-20 · Owner authorized paired Mango and Player implementation B1–B7, signed releases after passing batches. B1 verification pending.

2026-12-20 · [Glass experience plan](docs/phone-parity/glass-experience/README.md) links the Mango engine plan. Reviewed launch handoff, seek intents, caption geometry, menu clipping and catalogue evidence. Documentation only. No runtime changes or Android validation. After separate GO start W10 by fetching both main heads and running host contracts.

2026-12-19 · Published [brrPlayer v0.1.1580](https://github.com/Batmancpu/Player/releases/tag/v0.1.1580) from 1e1a3a3. [Release CI](https://github.com/Batmancpu/Player/actions/runs/50557627680) verified the public ARM64 APK, permanent certificate and SHA-256. [Upgrade smoke](https://github.com/Batmancpu/Player/actions/runs/50561118284) installed 1422, updated to 1580 in place and launched successfully. Remove the temporary upgrade workflow. Physical GPU, thermal and HDR/Dolby Vision behavior remain unverified. See [Round 5 STATUS](docs/phone-parity/round-5/STATUS.md).

2026-12-19 · Round 5 P0–P8 implementation is integrated. Product 6891684 passed full Android, offline, optimized, focused motion and paired performance checks. The opt-in frame-stage profile e960693 passed. Drag median remains elevated on the emulator despite improved tail latency and missed reports. See [Round 5 STATUS](docs/phone-parity/round-5/STATUS.md). Permanent ARM64 release is being verified. Next action is public asset and certificate readback.

2026-12-19 · [Round 5 fullscreen playback directive](docs/phone-parity/round-5/README.md) and STATUS.md prepared from 1422 playback review. Transport, lens alignment and morphing menu work pending. Planning only, no app changes or runtime verification. After owner GO start P0 on current main with host contracts.

2026-12-18 · [Round 4 implementation directive](docs/phone-parity/round-4/README.md) and companion STATUS.md prepared for next owner GO. Start F0. Preserve 1348 dock geometry and icons, replace active engine with pinned brrMusic 869add8. Prioritize personal IMDb import, episode cards, overlay and blur defects, title composition, outstanding previews and crash evidence. Docs only, relative links checked. No product changes or new tests run.

2026-12-18 · Published [brrPlayer v0.1.1348](https://github.com/Batmancpu/Player/releases/tag/v0.1.1348) from 5458a91. [Release CI](https://github.com/Batmancpu/Player/actions/runs/50305789459) verified optimized ARM64, manifest, alignment, notices, permanent certificate and public APK download. SHA-256 4df9e845f8998f0971df86e114bff49a0132efe045ae9b2b150ca0e1b84ab763. Online autoplay remains contained and unverified; physical-phone fidelity and performance remain unverified.

2026-12-18 · Round 3 candidate 75e8268 passed ordinary, optimized, full Android/offline and focused visual gates. Reviewed synthetic portrait Home/Details, dock crossing and recorded navigation. Remove the temporary review workflow and publish one integrated permanently signed ARM64 APK. Release verification checks the public asset, tag and checksum. Online autoplay remains contained; handset performance is unverified.

2026-12-18 · Reviewed high-rate synthetic navigation frames and the menu handoff. The Search result uses a placeholder, so those frames cannot establish artwork continuity. Retrieve the real read-only SAF portrait and independent artwork-role captures from the full-device artifacts. Product sources remain unchanged.

2026-12-18 · Reviewed the timestamped synthetic recording at one-second intervals. Home, profile, settings, Search, Details and anchored menu render; the transition occurs between samples. Extract higher-rate motion sheets around the observed routes for closer review. Product code unchanged.

2026-12-18 · The recording archive contains the validated synthetic video and no individual frame files. The first contact-sheet attempt lacked ffmpeg on the runner. Install the same video tooling used by the capture job, then inspect timestamped motion sheets. Product sources unchanged.

2026-12-18 · Focused dock passed with measured hues +78 and -84. The uploaded artifact did not contain the individual compositor files, so review the verified synthetic screen recording as timestamped contact sheets. Product sources remain unchanged. Publication awaits this review.

2026-12-18 · Round 3 integrated source 75e8268 passed ordinary 1337, optimized 1338, full Android and offline 1339, four-profile visual and matched comparison 1340, Home dock 1341 and compound dock 1342. Reviewed Home, Details, navigation, and actual held dock captures. The dock crossing measured red-minus-blue +78 / -84 across the artwork boundary. Retrieve the recorded synthetic transition frames for final visual inspection. No release yet. Online autoplay remains contained and physical-phone behavior unverified.

## 2026-12-18 · Round 3 dock capture synchronization

Episode grouping passed after expanding the file list. The compound-dock pixel check sampled before the held frame was known to be rendered. Require touchscreen input and a changed frame, log measured hues and export synthetic dock captures for review. Retry the focused and integrated gates.

## 2026-12-18 · Round 3 integration test corrections

Use the measured dock boundary for landscape Search swipes and explicitly expand the episode file list in its grouping test. Resolve the review script from the workspace after baseline checkout changes directory. Comparison captures and metrics now survive test cleanup. Retry all gates.

## 2026-12-18 · Round 3 visual evidence correction

Portrait navigation and rendered captures passed and were inspected. Landscape requires a real scroll to the result. Copy synthetic comparison captures to shared Download before the test runner removes app data. Retry the visual matrix and matched comparison. No release.

## 2026-12-18 · Round 3 visual selector correction

The synthetic Search screenshot and tap bounds show the visual test selected an autocomplete suggestion with the same title. Target the result row by its caption-bearing description and remove temporary debug logs. The snapshot equality regression remains covered. Retry all gates. No release.

## 2026-12-18 · Round 3 Search navigation diagnostics

Search navigation still failed across all visual profiles after aligning snapshot equality. Add debug-only readiness counters without query text and capture synthetic failure frames. Inspect the actual guard and touch bounds before closing the issue.

## 2026-12-18 · Round 3 search snapshot correction

Visual runs exposed Search navigation blocked after an equal catalogue rebuild. Align projection equality with Compose effect keys, disable stale row clicks, add an equal-snapshot regression test and use a real touch in visual capture. Emit explicitly named synthetic captures for visual review. Retry all gates. No release.

## 2026-12-18 · Round 3 visual fixture correction

Ordinary and optimized builds passed and offline playback passed. The visual profile failed on an RTL configuration that did not take effect and a landscape search result rendered as a list. Set a per-app RTL locale before launch and accept the actual clickable list row alongside the grid semantics. Retry all exact-head gates. No release.

## 2026-12-18 · Round 3 test compilation correction

The handoff test omitted the required onResolved callback. Supply an empty callback and rerun all exact-head gates. The product source is unchanged. No release published.

## 2026-12-18 · Round 3 verification dispatch correction

2026-12-18 — Round 3 verification dispatch correction. The guard on a82ada3 retained the previous predecessor and skipped. Correct the exact parent check for this one-time dispatch. Product sources remain unchanged. Ordinary CI is running. Verify optimized, full-device and focused workflows on the next exact SHA. No release.

## 2026-12-18 · Round 3 compiler correction

2026-12-18 — Round 3 compiler correction. Source 8260eec failed ordinary, optimized and device compilation because the decoded-painter change left one obsolete acceptedModel reference. Replace it with acceptedPainter. The four visual profiles and matched baseline comparison have not run. Retry exact-source checks before release.

## 2026-12-18 · Round 3 matched visual verification

2026-12-18 — Round 3 matched visual verification. Source 50f95a2 passed focused navigation, dock and offline playback; full Android failed a season tap and ordinary/optimized checks found one stale mute contract. Repair those tests, retain decoded hero painters during handoff, and add real rendered handoff, four visual profiles and a pinned baseline comparison with 30 navigation cycles and 20 dock scrubs. Reviewed navigation frames. Verify the new exact SHA in all gates and inspect its artifacts. Online autoplay and physical-device evidence remain unverified. No release. See docs/phone-parity/round-3/STATUS.md.

## 2026-12-18 · Round 3 episode and preview recovery

2026-12-18 — Round 3 artwork recovery and preview lifecycle. Source dde672e passed ordinary 1282, optimized 1283 and focused navigation 1285; full 1284 passed offline playback and shards 1 and 3, with shard 2 failures in Search accessibility and episode artwork fallback. An invalid catalogue image prevented the local video frame from being resolved. Resolve the local frame on actual image error and retain it for playback. Drive local preview presentation from a lease-checked state machine and dispose its decoder when the preview ends. Add state ordering and stale-callback tests. Verify the next exact SHA in ordinary, optimized, full-device, navigation and dock gesture checks. Online autoplay and physical-device evidence remain unverified. No release published. See docs/phone-parity/round-3/STATUS.md.

## 2026-12-18 · Round 3 foreground lens and journey repair

2026-12-18 — Round 3 foreground lens and journey repair. Exact source 8b94fef passed ordinary, optimized and focused checks; full Android failed three shards while offline playback passed. Reviewed focused menu, profile, settings and navigation frames. Add a bounded API 33 foreground sampling shader with fallback, stable episode card/still semantics and finish control descriptions. Repair season, episode, settings and Search accessibility journeys against the new production UI. Verify the next exact SHA in ordinary, optimized, full-device and focused CI. Visual artwork, lens motion, live online playback and physical-device evidence remain open. No release. See docs/phone-parity/round-3/STATUS.md.

## 2026-12-17 — Round 2 K4/K5 engineering checkpoint

K4/K5 engineering checkpoint: exact K2/K3 push CI #1216 (49971872084) and guard (49971872151) passed; focus #1217 is queued. K1 Home focused #1214 (49971045489) passed; artifact 17079106730 SHA-256 a2c8c04cd508748485d4f483e508a3a1c594ad06aefa07bc0d9ebba0f896da7c was actually downloaded, checksum verified and decoded (320×640, 397 video frames, 74.815 s). Inspected exact red/blue captures and late recording contact sheet: synthetic poster, real displayed color transition, route into Details; recording includes lengthy setup and visible dark placeholder during route arrival. Not proof of full playback/recovery or artwork continuity, no R01–26 acceptance inferred. Introduce original dock-only vectors, shared 25/50 dp glyph/compact metrics, larger carrier, correction of reference/fresh blue while preserving explicit saved colors and legacy decode, bounded independent lens lift, direct single pointer ownership for production tap/drag, source/material policy. Replace production detached dropdown with root-coordinate animated rounded body, one source avatar, local actions, focus dismissal, and keep Home/dock rendered during Settings entrance and animated exit. K4 optical and K5 live sheet-header blur/geometry, accessibility and interruption still require real verification and correction. Host tests previously 161/161; rerun with this exact checkpoint. Focused production/fixture captures requested; no release.

## 2026-12-17 — Round 2 K2/K3 behavior checkpoint

K2/K3 behavior checkpoint: K1 exact ordinary CI #1213 (49971025553) passed; nonpublishing K1 focused #1214 and #1215 dispatched by successful guard (49971025527); runtime and visual results pending. Add pure Home activation reducer, separate explicit expansion override from passive consumed-scroll rule, stop fling, return via real retained list, arm and coalesce scan intent, named custom accessibility actions and synthetic physical-tap test. Preserve other tab restoration. Match folder/index snapshot before showing empty and recreate local artwork discovery/cache keys at committed scan revision, retaining old decoded artwork until replacement; remote revalidation and full transactional R12–R14 still incomplete. Replace painted Home header with scroll-linked translation/fade/blur and disable hidden input. Source tests updated only for intentionally superseded constraints; 161/161 Python passed. New JVM, Android and motion evidence pending. One-time focused Home verification requested. No publication.

## 2026-12-17 — Round 2 K1 framing and diagnostic checkpoint

K1 local preview/diagnostic checkpoint: exact containment SHA 30a0ebf ordinary CI #1212 (49970207239) succeeded. Replace abandoned reflected video extension with aspect-correct TextureView cover and bounded wide-source feather into retained artwork; stop at approved clip end, require consecutive advancing samples, silence on stall and move sound action to upper trailing safe band without recursively sampling the page. Incident schema 2 retains attributed versions including same-build, separates current/incident transitions and records interruption elapsed unknown; exact lease rollback on cancellation. Added JVM framing and historical-exit tests and save exact validated red/blue frames. Host 161/161; Android/JVM new checks and actual visual evidence pending. One-time dispatch requests nonpublishing focused Home and Details visual tests. Native cause remains unknown. No production release.

## 2026-12-17 — Round 2 K0/K1 containment checkpoint

K0/K1 checkpoint: authorized Round 2. Main baseline 2bd14ad, production v0.1.1211; recent runs completed, pinned NextLib 539411c initialized, 160/160 baseline Python tests. Removed production Home/Details automatic online host and lookup, retired inset-only height feedback and obsolete Try once UI; kept explicit validated external action and stored historical preference unchanged. Revised only obsolete layout contracts; 161/161 host tests. Native cause, Android build, visual and release gates unverified. Next: exact push CI, exclusive local hero, actual motion and incident reliability. See docs/phone-parity/round-2/IMPLEMENTATION_LEDGER.md.

## 2026-12-11 — Batch C01: active playback diagnostic copy

Player More now copies the same local report without closing playback, augmented at tap time with the selected render path, format category, callback/texture readiness, registered regions, source size, live position, system media-volume readback and independent player gain. Unknown values stay unknown; no URIs, titles, free-form format strings, exceptions or additional polling. JVM covers known/unknown and system-vs-player volume. Settings report CI 48884498572 passed JVM/Room; emulator/signing skipped. Next verify these paths at exact CI and plan a bounded emulator journey; broader layout/device/cache diagnostics remain. No Batch C APK.

## 2026-12-11 — Batch C01: local scan diagnostics and copy action

Add a versioned one-tap diagnostic report in Cinema Library Settings. Its in-memory 12-event buffer records only typed scan mode/outcome, monotonic elapsed time and visible entry count from committed rows; raw errors and IDs cannot enter it. Clipboard preview is marked sensitive following the Android ClipDescription API; report is not transmitted or written to disk. Added JVM checks for bounds, unknowns and exception/media redaction. Foreground scan CI 48878335982 passed native/JVM/Room; emulator and signing skipped. Next verify settings and prepare playback copy plus observed renderer/track/system audio metrics. No Batch C APK.

## 2026-12-11 — Batch C02: coalesced foreground refresh

The Activity now requests a silent refresh on return after at least 60 seconds backgrounded, using monotonic time and the same serialized scan generation. First lifecycle start, rapid bounces, concurrent operations and active/opening playback do not schedule a second scan. It does not restore the folder, close playback, reset the catalogue or trigger enrichment for unchanged results. Added lifecycle coalescing and production wiring regressions. Incremental scan CI 48871445105 passed native/JVM/Room; instrumentation and signing skipped. Verify this checkpoint, then provider revisions and emulator flow. No Batch C APK.

## 2026-12-11 — Batch C02: transactional incremental index writes

Complete scans compare parsed metadata to current rows in one Room transaction, leave unchanged rows untouched, upsert only new/changed records, and delete absent index IDs in SQLite-safe chunks scoped to the tree. Duplicate identities are rejected before mutation. Keep committed visibility, reversible hidden preferences, read-only SAF and Room v6. Added Android assertions for no-op tokens, rename/add/remove, duplicate rejection and tree isolation. Cold refresh CI 48863969976 passed native/JVM/Room; emulator and signing skipped. Next verify exact CI and add nullable SAF size/mtime with real generated migration evidence, then foreground coalescing. No Batch C APK.

## 2026-12-11 — Batch C02: silent cold refresh of cached library

Cold restore now displays the cached visible catalogue before automatically rescanning the same read-granted tree. Existing rows keep their normal loading and error UI; a failed refresh retains cached rows, while no visible cache uses explicit initial progress. Manual scan or an index mutation can supersede automatic work through the same serialized generation. Added unit coverage for cached visibility, incomplete provider failure, supersession and initial-empty UX, plus a production loading-route guard. Prior projection CI 48856879017 passed native, JVM and Room; emulator and signing skipped. Next verify this commit and work on row-level diff and SAF revision metadata, then foreground coalescing. No Batch C APK.

## 2026-12-11 — Batch C02: stable committed scan projection

Scan completion now publishes the same ordered, visibility-filtered Room snapshot as reload, not raw SAF discoveries. Hidden identities survive temporary absence in the selected tree; a confirmed non-video type clears the preference, and folder forget/switch still clears scoped preferences. No schema, SAF permission or media mutation change. C05 Android CI 48850615980 passed native, JVM and Room checks; Android runtime and signing were skipped. Next verify C02 CI and add silent cached refresh with explicit/automatic status and cancellation tests. No Batch C APK.

## 2026-12-11 — Additional Batch C first implementation slice (C05)

Right playback swipe now requests actual Android STREAM_MUSIC volume steps and reports readback; hardware controls are directed to the same stream while the playback surface is active. Preserve Media3 gain/audio focus and left brightness. Add narrowly scoped normal audio-setting permission to the APK boundary and check microphone and other unrelated permissions stay denied. Exact-commit CI and Reno10 hardware parity pending. No Batch C release; continue with [the requirement matrix](docs/BATCH_C_MATRIX.md).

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

## 2026-12-08 — Production accessibility and fixture results

CI #461 (`48015749474`) confirmed all three shards compile, offline playback passes and Android emulator startup is stable. Shard 1 passed 18/18 tests and its transient tint screenshot shows tint on Movies while Home remains committed. Shards 0 and 2 failed because production Cinema posters lacked semantic labels that tests and accessibility users need; one series test also exercised `LocalLibraryContent` while asking for Cinema Shows navigation. Added title/year/type/episode semantics, deterministic catalogue readiness, and migrated series selection/playback verification to production Cinema. Search has not yet reached its scroll geometry assertions; poster selection/return still needs CI proof.

## 2026-12-08 — Repair the preference snapshot compile failure

CI #460 passed workflow planning and source/JVM/schema checks, then caught an `Any?` class-literal compile error in the new SharedPreferences snapshot helper across all three shards and offline playback before tests ran. The playback emulator did boot successfully. The helper now checks values non-null before capturing; a source test locks the condition in. No UI test or APK came from #460’s failed shard. Push the exact correction and rerun.

## 2026-12-08 — Repair CI #459 workflow planning

Run #459 (`48013789479`) failed before any jobs existed. The run API has no logs because the job matrix was not created. GitHub evaluates job-level conditions before expanding a matrix; the targeted shard condition used `matrix.shard` too early. The workflow now computes one or three shard entries in the matrix expression. Push and confirm valid job creation before using the focused test path. No Android result or APK from #459.

## 2026-12-08 — Restore deterministic production UI verification

Recovered live `main` at `d5e4faac4411ac01fc57e7ca21eeee07064c59af` after CI #458. Three UI failures exposed a production fixture whose seeded SAF folder was asynchronously overwritten, a V06 test still aimed at legacy LocalLibraryContent, and a G08 screenshot count too sensitive to tiny changes. Updated the fixture to own its ViewModel lifecycle and preserve synthetic catalogue state, added route identity, moved V06 to Cinema, and made G08 wait on stable pixels and check cancellation. Audited workflows: device APK builds now wait for batch checkpoints; docs-only pushes are filtered; queued checks use queue max; focused test dispatch avoids unrelated release work; compile and fixture preparation happen before emulator startup. Local source suite is 87/87; Android is pending Actions. No APK has been signed or published.

## 2026-12-08 — V06 accessible animated Home pagination

The Home spotlight dots used the correct six real local pages but switched shape/opacity instantly and exposed no page status. Added spring animation, obeying Reduce Motion, and semantics `Spotlight page X of Y`. New Android journey supplies eight synthetic local titles, verifies the bounded six-page count and swipes to page two; it captures screenshots. CI verification pending.

## 2026-12-08 — N03 artwork fallback checkpoint committed

The shared async artwork fallback change is committed on main at `73cd087e8a2c8ebfa2661ec79077adec0b412783`. The title initial remains beneath the local image request and is hidden from accessibility to prevent duplicate announcement. New source contract passes. Python suite 80/80, bytecode compilation and diff checks pass. ARM64 run 36 (`48002617856`) is in progress; Android CI #454 remains queued. Next inspect those results and the new N01/N02 screenshots/G21 coordinate trace.

## 2026-12-08 — N03 stable placeholder during artwork loading

Source review found that `CinemaArtwork` only drew a letter fallback when no URI existed; with a known local poster/frame URI, asynchronous loading could briefly leave a blank surface. The initial is now always drawn under the image request and its semantics cleared. Added a Python contract. This affects Home, Search, shelf, detail and local-frame artwork via the shared renderer and preserves the existing image sources. Runtime screenshots/CI pending; no device claim. Next verify N01/N02 integer-range test and G21 trace in #454, and inspect the N03 screen state.

## 2026-12-08 — CI #452 N02 test compile repair

CI #452 (`48000950340`) reports a Kotlin type mismatch in the bounds tolerance: the screen coordinates are `Int`, but the `<= 12` expression resolved against a `Double` overload. App/JVM and schema gates passed; Android shards and isolated offline playback failed before tests at `compileDebugAndroidTestKotlin`. Replaced coordinate tolerance comparisons with inclusive integer ranges. CI #453 (`48001473491`) contains the pre-fix source; fresh run #454 will verify. The N02 test and N01 screenshot captures remain enabled. G21 trace still awaits a test run reaching the assertion.

## 2026-12-08 — N01 transition capture and trace baseline correction

Extended the existing N02 test for N01 source-to-detail bounds: it captures the selected poster, 90 ms expansion frame, detail hero, and 90 ms reverse frame; it asserts the hero is landscape and wider than the selected portrait, then checks the source grid returns to matching bounds. Updated the Search diagnostic to record the initialized list baseline after the first measurement. Python/py_compile/diff checks remain the local gate; Android CI #451 is running older source and cannot verify this follow-up. Fresh CI and screenshot review are required.

## 2026-12-08 — G21 trace channel and N02 route-state coverage

ARM64 run 33 (`47998429111`) passed after enabling generated BuildConfig in `bfdc352`. Android CI #449 (`47998429070`) passes source/JVM/offline and shard 0, but shard 2 still has `resting=148 floating=148`; shard-2 artifact `16139493668` shows moved grid cards and missing Search capsule. The uploaded milestone log is only 120 bytes and has no G21Search messages. Shard 1 lost its emulator after 12/23 tests around an unrelated accented-title test; no app exception is captured. Added a debug-only accessibility coordinate description on the Search overlay and added its values to the failing assertion. This should preserve raw item offset/baseline, list/anchor/overlay root/window positions, requested coordinates, size, and status inset in test results. Also added N02 synthetic journey to verify a scrolled poster returns at the same screen bounds after details. The source/test changes are committed as `b42baf97a37dc43fe28ddbfd158753beebf3061f`, and Android CI #451 (`48000317143`) is pending. Next inspect its diagnostic string and poster-return screenshots, then fix only a measured cause.

## 2026-12-08 — N02 retained poster position regression

Added `detailsReturnToTheSameScrolledPosterAndShelfPosition` to `PreviewUiAndroidTest.kt`. With a synthetic 18-film library, it navigates to Movies, scrolls to Film 9, records bounds, opens title details, returns with Back, and checks the same poster and horizontal/vertical position are restored. This verifies route state continuity only; the shared-poster transition and offscreen fallback remain unverified. Updated N02 checklist/progress/handoff. No Android SDK locally; CI execution pending. Continue inspecting run #449 and ARM64 run 33 for G21 diagnostic compile, then commit this test change and run fresh CI.

## 2026-12-08 — G21 diagnostic compile gate

Coordinate tracing commit `b13ccebdfc148bc8488c4ba4cc9ebf4822fe95dc` did not reach Android instrumentation: ARM64 run 32 (`47997440489`) failed at Kotlin compile because AGP 9.3 has generated BuildConfig disabled by default and `Cinema.kt` uses it for debug-only G21 logs. Added a local Gradle fix to enable `buildFeatures.buildConfig`; Android CI #448 (`47997440632`) uses the same broken diagnostic source and requires terminal inspection. Progress, handoff, checklist, AGENTS, development log and issue record capture this exact state. Search coordinate root cause remains undetermined. Next commit the fix/docs, run fresh CI, inspect raw G21Search coordinates/screenshots, and continue nonconflicting requirements meanwhile.

# Player — chronological chat and session history

CI 442 (`47983745196`) shows the catalogue moved but the sibling Search field disappeared above the viewport; field accessibility bounds remained stale at y=148. The `search-after-scroll` capture was inspected. Production placement now clamps the overlay at the status-bar inset after the field reaches the top, while preserving anchor progress. Shard 0 also hit a Pixel Launcher ANR and unrelated failures; shard 1 had a search-journey failure without useful assertion output. The next CI run must verify the clamp and re-evaluate the emulator failures.

CI 443 (`47985134103`) shows the safe-top clamp alone did not make the field float: bounds remain y=148 and the captured field stays at that coordinate while cards scroll behind it. The follow-up changes the placeholder to a normal scrolling list item and lets the sibling glass overlay track it, clamping only after it reaches the status-bar inset. The G08 initial tint sample failed before the selected tint had appeared; the test now waits 450 ms after initial idle. ARM64 run 28 succeeded.

CI 444 (`47986493776`) passed Android shards 0/1, app/JVM and offline playback; the G08 tint check now passes. G21 still failed with field bounds unchanged at y=148 after the regular item scroll. The next implementation reads the anchor item’s keyed offset from LazyListState layoutInfo and derives the field y from its movement; this is the proper list coordinate for the scroll transition. ARM64 run 29 succeeded.

## 2026-12-08 — Recover and continue brrPlayer reference fidelity

CI 441 (`47982489746`) verifies the G08 tint-settle fix (shard 1 passed), and Search now scrolls after the test dismisses IME. However, shard 2 failed the floating Search field bounds assertion; the test was extended to record resting/floating coordinates and capture immediately after scroll for diagnosis. Shard 0 also failed a separate player test because Playback speed was not exposed during a 4-second wait; no playback source was changed, and this requires a retry/reproduction. App/JVM source verification and offline playback passed.

Reconciled live `main` at expected checkpoint `23307b8aa603fddf8ce0c58d6d6913f3d177a62b`, then resumed G21. Commit `3342dcf8371ca4fc147957661bdb92d1433eecbb` adds a transparent sticky Search anchor, single editable overlay with charcoal-to-live-glass progress, and Android float/reverse/query/screenshot coverage. ARM64 run 26 exposed a `Backdrop` type collision and missing float lambda; correction is committed as `2a2699c00081ee0334fdda9b01473d1c905c5382`. CI 439 (`47979761229`) failed on those compile errors. CI 440 (`47980608940`) verifies Kotlin/JVM and offline playback, but Android shard 1 failed the existing G08 tint pixel assertion before its spring settled and shard 2 showed that the Search test tried to scroll with the IME viewport still constrained. Fixed the test setup to dismiss the keyboard before scroll and allow the G08 tint spring to settle before pixel sampling; both await CI. ARM64 run 27 (`47980608955`) succeeded and produced the installable development artifact. CI 438 remains queued with zero jobs; latest signed release is v0.1.432. Local Python 79/79, `py_compile`, and diff hygiene pass. Exact next action: commit the two instrumentation corrections and accurate handoff records on the latest `main`, then poll fresh Android/ARM64 runs and inspect Search screenshots.

2026-12-07 — User directly authorized implementation in this Work session of the complete three-batch brrPlayer reference-fidelity assignment, superseding the earlier documentation-only handoff. Established clean main baseline `169bee46e8e4eaffbfbc9ae3203a2626c47f8efd` and initialized the pinned NextLib submodule. Source review confirmed page + exported dock glass + dock rim are already composed into the upper lens, and found missing two-axis drag/contact-light paths. Working tree now adds resisted vertical deformation, finger-positioned diffuse haze, release/cancel recovery, reduced-motion handling, an Android pointer/screenshot regression and automatic CI on `main` pushes; release jobs remain manually gated. Python 79/79, `py_compile`, and diff hygiene pass. No local Android SDK/Gradle, so Kotlin/emulator checks await Actions. The six referenced video files were not available in the workspace; the user was asked to attach them. No claims of source-video comparison, device FPS or physical acceptance. Exact next action: finish docs, commit/fast-forward to current main, poll CI, and proceed through remaining batches.

2026-12-07 — User authorized documentation handoff for one separate ChatGPT Work execution prompt and three internal UI-fidelity batches. Read `docs/ui-fidelity/UI_FIDELITY_MASTER_PLAN.md` and linked specification/checklist/evidence/ledger/launch prompt; original Issue #9 audit preserved verbatim. Goal is one-to-one observable Apple TV fidelity on Android, especially lower-dock compound refraction, finger-following haze, hold/drag, floating Search/top-edge blur, transitions and full typography/icon/layout, with lawful assets/local-first constraints. User launches implementation separately with six original videos. Do not interrupt the existing agent, overwrite changes, or begin implementation solely because docs exist. Baseline current main, reconcile overlapping work, then proceed through all internal batches and record measured results. Documentation-only commit; no app changes/build/device/release test; physical acceptance pending.

2026-12-07 — User reconfirmed `Batmancpu/Player` and asked that all progress remain directly accessible from GitHub, independent of Cloud environment/workflow. GitHub API confirms the repo is public and `main` is default. Updated the tracked handoff to prohibit unnecessary repository clarification, prefer GitHub tools for safe source/doc work without a shell, and accurately mark build/device checks blocked until required tooling exists.

2026-12-07 — The next task's selected Cloud environment became unavailable after startup and its configured proxy could not be reached. Verified via GitHub API that the source repository and tracked continuation report remain accessible on `main`. Recorded this second environment failure and GitHub-only recovery instructions in the continuation handoff and project records. The work is stored in GitHub, independent of the broken workspace/workflow; implementation/build requires a functioning shell.

2026-12-07 — Fixed the continuation bootstrap failure: the next agent's task workspace was fresh and did not contain `/workspace/Player` or ephemeral `/workspace/shared` handoff files. Restored the repository from GitHub `main` at `2482a6f` and added tracked `docs/CONTINUATION_HANDOFF.md` with the verified checkpoint, remaining implementation/verification work, release limits and exact recovery prompt. No app code or APK changed. Documentation commit `f613312` is pushed to `main`; future agents can clone this repository and resume without the shared directory.

2026-12-07 — Began implementation of the approved glass/continuity/credits plan. The center player control now has a pale live source tint, cast portrait tiles hold stable geometry and show initials on image failure, Cast & Crew/full subtitles use a draggable sheet, and sparse film/series portrait results can retry after ten minutes. Kotlin app compilation and JVM tests pass. Poster-to-title and play-to-video continuity is not implemented yet. Physical device and CI evidence remain pending.

2026-12-07 — Pushed isolated offline-playback correction as `897ea78` on `main`. Local Kotlin/JVM compilation, Python 79/79, workflow YAML and shell syntax pass. The CI workflow runs only on pull requests or manual dispatch; the Actions page is signed out, the CLI has no authenticated Actions session and the GitHub connector cannot dispatch. Stopped at the sign-in wall and held the browser tab for user-controlled sign-in without entering or requesting credentials. After sign-in, dispatch `ci.yml` with `publish_release=true` and continue through ARM64 upgrade and publication. Latest release remains v0.1.423; no new APK is claimed.

2026-12-07 — Continued the requested offline-playback and package-upgrade acceptance work. Two CI runs (47755661168, 47756953898) passed release preparation and the airplane-mode H.264 test, then lost the Android 15 UI emulator at the same later search test after 37/61; no app exception/crash/OOM was found, and SwiftShader reported invalid color buffers, leaving cause unresolved. Isolated the offline test into its own fresh-device job and excluded it from the longer UI suite; signing requires both jobs. Kotlin Android-test compilation/JVM pass, Python 79/79 pass. This correction and the ARM64 actual signed-release upgrade check need a fresh full signed workflow. Latest release remains v0.1.423; Reno10 status is unverified.

2026-12-07 — Signed workflow 47752871626 published v0.1.423/versionCode 423 from `fd20e09`. All 61 Android 15 tests, release/JVM/Room/offline/R8/ABI/alignment/license/privacy gates and permanent-certificate signing passed. APK: 21,034,510 bytes; SHA-256 `21abb031c879735426c43cf139d4d44f6a224c4f3ef8cf46654410937537163d`; V3 signer matches the permanent certificate. The integrated inline Subtitles screenshot now has readable text. Continued the requested release acceptance work: local synthetic playback now executes with airplane mode enabled and restores connectivity; CI now downloads the actual last signed release and exercises a clean install plus in-place update on an ARM64 Android 15 emulator before publication. Local Python 79/79, Gradle test compilation/JVM and shell syntax pass; new runtime gates await CI. Reno10 device tests remain unverified.

2026-12-07 — CI 47679238187 passed native preparation, Room v1–v6, offline policy, JVM and optimized unsigned APK checks. Android 15 passed 60/61; the prior Home-header correction and integrated More → Subtitles → Back test both passed. The remaining test reached Amélie details, then expected “Play” even though its synthetic fixture includes saved progress and correctly shows “Resume.” Updated the action and added a Python contract tying it to the resume fixture in `db3245c`. No production changes. Python checks pass 77/77; Gradle Android-test compilation/JVM and diff hygiene pass locally. Push and rerun the full signed workflow. v0.1.409 remains latest. Reno10 checks remain outstanding.

2026-12-06 — Run 47677246034 passed release preparation, Room v1–v6, offline policy, JVM and optimized unsigned APK checks. Android 15 passed 60/61 tests; one synthetic Home/search journey looked for the settings avatar before reversing Home's retained scroll offset. Updated it to wait for the visible header, kept the no-rescan assertion, and added a source contract. The screenshot review showed the separate bottom-sheet capture was the isolated picker component, not the production nested More menu; added an integrated Subtitles/Back journey and screenshot. Commit `424a7a2` is committed on main. Local Android-test Kotlin/JVM compilation, Python 77/77 and diff hygiene pass. These test corrections await CI. No APK was signed; v0.1.409 remains latest. Next push the correction and verify the complete signed workflow. Reno10 visual/performance checks remain outstanding.

2026-12-06 — Continued after run 47675926369. CI run 47675969944 passed release preparation and completed all 61 Android 15 tests with 59 passing; the emulator stayed online and diagnostics were uploaded. The GL check now confirms red through PixelCopy but timed out waiting for blue after pausing during its long red fixture. It now seeks directly to blue while the Glass patch stays open. The collapsed dock screenshot already showed Home/Search at opposite edges; the test failed because it did not follow a non-clickable accessibility node to the clickable parent. The dock check and Home activation now resolve the clickable parent. Android-test compilation/JVM, all 75 Python checks and diff hygiene now pass locally. Next run one complete signed workflow. Latest signed release remains v0.1.409.

2026-12-06 — Continued after CI 47673926369. The release-preparation gates passed, but Android 15 completed only 37/61 tests before the emulator went offline. The live-glass color probe and nested-menu assertion were brittle; QEMU emitted invalid color-buffer errors after the disconnect, with the emulator-loss trigger still uncertain. Updated the glass regression to use reduced-size PixelCopy from the real GL surface, a grid of interior pixels and a longer red fixture; the nested menu now verifies its `Full screen` action stays available. Android-test compile/JVM pass locally. Next rerun all checks and the complete signed workflow; v0.1.409 remains latest signed APK.

2026-12-06 — Fix commit `3a4ad36` follows CI run 47671819227, which passed optimized release preparation, Room v1–v6, offline policy and JVM gates; 58/61 Android 15 tests passed. Failure evidence showed a dock morph accessibility-node mismatch, a player Lock query at menu dismissal, and a fragile single-pixel Glass check. Updated the regression to search every dock node and activate Home, retry the player click against a fresh node, and check a grid inside the live video frame. The nested menu test now waits beyond the three-second timeout; fullscreen return restarts the idle epoch. Android-test compile/JVM, 75 Python checks and diff hygiene pass locally. A full signed workflow is still required; current signed release remains v0.1.409. The actual Reno10 player and animation remain unverified.

2026-12-06 — CI #415 passed optimized production, schema, offline and JVM checks but failed the same dock assertion (60/61 Android tests passed). The saved frame remained on Home: this two-movie test fixture did not overflow enough to cross the 28 dp collapse threshold, even after moving the swipe above the dock. Added a synthetic Continue Watching shelf from a local resume checkpoint. Android-test compilation, JVM task, 75 Python checks and whitespace pass locally. Next: rerun the signed workflow and verify the artifact. No new APK is signed; Reno10 checks remain pending.

2026-12-06 — CI #414 passed production build, Room, offline and JVM verification but failed one Android UI regression: the Cinema dock gesture began at y=548 near the dock's hit region, leaving the full navigation visible. All other 60 Android tests passed. Raised the shared center-swipe start above the dock and navigation inset. Updated Android-test Kotlin compilation, JVM task, 75 Python checks and whitespace pass locally; a fresh signed workflow is next. The v0.1.409 APK remains latest; the new candidate was not signed. Reno10 verification is still pending.

2026-12-06 — Continuing the Arc/iPad player implementation and final verification. CI #413 passed playback/menu cases but the Cinema Home test again failed at the collapsed dock; this time its tree showed no title route, only disabled edge buttons. The unreliable edge swipe was replaced by the established center-page catalogue gesture and a failure-frame capture. Local Android-test compilation, JVM task, 75 Python checks and whitespace check pass. No new APK has been signed; rerun the full workflow and verify the published APK before delivery. Physical Reno10 checks remain outstanding.

2026-12-06 — CI #412 verified that all 16 playback Android tests pass, including the three-second controls and open speed-menu behavior. The remaining dock-collapse test swiped over the tappable feature artwork and opened Amélie details. The next change keeps that navigation test in the safe page gutter and adds diagnostics for the endpoint buttons. Rerun the full 61-test Android 15 suite, then publish the signed APK on a green run.

## 2026-12-06 — Continue the Arc playback and glass integration

The user asked to continue without pausing. The integrated candidate keeps the iPad-inspired thin seek rail and seek-on-release behavior while applying the Arc phone layout, lock, speed, touch gestures, nested live-glass menus and independent local caption controls. CI #411 ran 61 Android 15 tests and found two instrumentation failures before signing. Explicitly restore the player chrome when opening a selector and scope the dock collapse assertion to the bottom dock area. Local development and Android-test compilation, JVM tests and 75 Python contracts pass. Next run the full Android 15 and signed release gates; confirm handset appearance and frame pacing on Reno10.

2026-12-05 — The user reported motion, Search and Bugonia issues. The signed v0.1.409 release contains the integrated dock, artwork blur and optional metadata guards. Run 47543021408 passed all 61 Android 15 tests and published in 9m53s. The separate updated development build took 5m36s with signing. Reno10 frame pacing and the user's original media remain phone checks.

2026-12-05 — The APK pipeline audit measured 5m58s cold and 3m28s cached on the same revision. The manual signed development route took 3m57s. The full cached production validation took 12m13s. The user then reported a choppy dock fold, wanted Search inside the full dock, and identified the Bugonia title crash and gray hero blend.

2026-12-05 — Implemented the next brrMusic-derived motion pass and published v0.1.404 after Android and signing checks. The user then requested a pipeline audit and fast ARM64 device artifacts alongside full release validation.

2026-12-05 — The user specified that the floating dock should use the transparent brrMusic material. v0.1.402 removed its opaque underlay and restored the brrMusic tint and selected accent. Android 15 verification and permanent signing passed. [Workflow](https://github.com/Batmancpu/Player/actions/runs/47482665625)

2026-12-04 — User approved the orange/amber glass clapperboard (no center play symbol) as the default brrPlayer identity. The exact approved artwork is cropped to transparent edges and encoded as a 256×256 WebP for the launcher, round launcher, Android 12+ splash and README. Adaptive light/dark backplates and API 33+ monochrome vector use the same clapperboard silhouette. Editable simplified amber/monochrome SVGs and the previous artwork are retained outside the APK. Package, signer, playback, permissions and UI controls are unchanged. Static resource checks added; Android CI and Reno10 launcher/splash/themed-icon verification remain pending. No standalone release requested or published.

2026-12-04 — The user approved implementation of the five-batch appearance, motion and library plan. Use the authorized brrMusic component reference, visual-only artwork pull, folder-only setup and app-owned appearance presets. Finish with the signed package after automated verification.

2026-12-01 — The user reported broken search and Glass after v0.1.363 and requested a fresh app. Cinema replaces the production library, title details, search, navigation, folder setup and settings. SAF, catalogue storage, decoder compatibility and shipment plumbing carry forward. Added Android instrumentation on the new library search and navigation route. Verify the replacement in Android CI before publishing.

2026-12-01 — Title details now offer an explicit Cinemeta lookup. The parsed title and media type enter search. Matched listings add a synopsis, genres, poster and backdrop. Local artwork takes priority and playback remains local. The featured hero is taller and uses the existing Glass material on Details. This supersedes D-039 for title lookup and artwork only. All 71 Python contracts passed. Next verify the Android build and the OPPO handset experience.

## 2026-11-29 — Publish signed brrPlayer v0.1.354

CI #354 passed 47 Android 15 tests, R8 launch, all 71 Python checks, JVM/build, offline/privacy/license/ABI/alignment and Room v1–v6 gates. The isolated signer preserved the permanent certificate. The publisher fix explicitly supplied `--repo "$GITHUB_REPOSITORY"`, and GitHub Release v0.1.354/versionCode 354 was created. APK: 20,697,682 bytes, SHA-256 `0647e783c72fd8d4d5a843bfcd3b568f8814bd9983bf9f1297265b9cdaf02e06`. This remains pending the user's real OPPO checks; CI does not establish handset FPS, codecs, thermals or phase acceptance.

## 2026-11-29 — Candidate fully signed; correct publisher repository context

CI #353 passed all 47 Android tests, R8 launch, 71 Python checks, JVM/build, offline/privacy/license/ABI/alignment and Room v1–v6 gates. The separate signing job verified the permanent certificate and signed the 20,697,682-byte candidate (`1ef666cd85bf18fcbc28627004bd7d693ef6b86fd4de18bf4a79680824416d91`). The publisher then failed because it has no checkout and `gh release create` was not told `--repo "$GITHUB_REPOSITORY"`; GitHub CLI returned “not a git repository.” No GitHub Release was created. Add that argument and guard it statically, then run the release gate again. Latest public Release remains v0.1.272.

## 2026-11-29 — Fix case-sensitive macrobenchmark guide assertion

CI #351 passed 47/47 Android 15 tests and the R8 launch smoke but then failed one of 71 source-contract checks. The failed macrobenchmark test searched for lowercase “peak app memory”; the valid guide sentence begins with “Peak app memory.” Updated the contract to compare lowercase text. Verified all seven macrobenchmark setup checks locally. CI #352 began before the correction, so it does not verify the updated assertion. No signed APK has been published.

## 2026-11-29 — Correct hide-details instrumentation scroll assumption

CI #350 completed with 46/47 Android 15 tests passing. The only failure was the hide-title details test requiring a scroll action before waiting for modal/lazy-list semantics to settle. Its failure snapshot showed “Hide from brrPlayer” already visible and the single-item details content had no scrollable node. Updated the helper to wait up to one second for the target to become visible and only scroll if it remains offscreen. This is a test-only stabilization; no app behavior or permission changed. The corrected release-triggered run must pass before a signed APK is published. CI #351 started before this correction, and v0.1.272 remains the latest Release.


## 2026-11-29 — Fix false apksigner match in release workflow regression

After CI #350 began on commit `d5a9d93`, source review caught a mismatch in the new static test: it expected the text `apksigner sign`, but the valid workflow command is `"$tools/apksigner" sign`. The verify assertion had the same mismatch. Both tests now check the path-qualified executable. This does not change the signer command or app.

CI #350 uses its already-checked-out earlier commit and may reach this deterministic static assertion after its Android test job. The release-triggered follow-up will run the corrected test and publish only if every gate succeeds. CI #349 remains the latest green full verification (47/47 Android 15 tests, R8, Room v1–v6, offline/privacy/license/ABI). No APK has been published from this batch.

## 2026-11-29 — Pass Android 15 and Room v6 verification; harden release pipeline

CI #349 (`46259917351`, commit `eccd446`) passed all 47 Android 15 instrumentation tests, including hide-confirmation cancellation and restore. The optimized benchmark variant installed and launched. Its verifier passed Python release-policy tests, JVM tests, app/benchmark assembly, generated NextLib offline-policy validation, benchmark ABI, manifest privacy and native-license checks, plus serialized Room KSP export and v1–v6 structural validation. The arm64+x86_64 benchmark APK measured 40,516,283 bytes. These are CI results only; no CPH2531 evidence and no Release APK.

The generated Room v6 JSON is checked in, and schema-set tests require v1–v6. H-083's KSP race and H-085's UI test wait are verified fixed.

To resolve H-082 before final publication, the release workflow is changed to read-only source verification, a key-isolated signing job with no checkout/Gradle, and a write-scoped publish job. Secrets are confined to the signing step and never exported through GITHUB_ENV. The release path checks app permissions/backup, native license assets, arm64 ABI, size, permanent certificate, signature and 16 KiB alignment. A Python regression test enforces isolation. The release-triggered run must verify this workflow before creating one signed Release; the latest signed release remains v0.1.272 until it completes.

## 2026-11-29 — Synchronize the confirmation dismissal in the hide-title test

CI #348 (46258309276) compiled the missing app R import, then passed 46/47 Android 15 tests. The only failure was test timing: after **Keep library**, the second accessibility scroll started while the hide-confirmation ModalBottomSheet was still active. The failure snapshot showed the confirmation dialog, **Keep library**, and **Hide title**; it did not establish a production hide failure. Added a wait for the dialog to disappear and the Details **Play video** action to return before scrolling. This changes test code only. CI did not reach KSP/schema/offline/license/size verification; no Release APK. v0.1.272 is still latest.


## 2026-11-29 — Correct Android-test resource import after CI failure

CI #346 (46253602796) failed while compiling Android tests, before instrumentation, because PreviewUiAndroidTest.kt line 781 referenced R.string.catalogue_detail_pane_title without importing com.mangoloads.player.R. Added the app R import. CI #347 was already running from pre-fix main and does not verify it; the next run must complete the details/hide journey and KSP v6/privacy/license/ABI/size gates. No app runtime change or Release APK. v0.1.272 remains latest.


## 2026-11-29 — Diagnose Room v6 KSP race; security audit continues

CI #345 (46252459380) passed all 47 Android 15 UI/SAF tests and the R8 launch smoke. Its verification job failed before unit/build and downstream privacy/license/size gates: :app:kspDebugKotlin parsed a Room v6 JSON file ending after identityHash. Debug and benchmark KSP variants both export to app/schemas, so the truncated output strongly indicates concurrent writers. Added ordering Debug → benchmark → Release plus a static regression. The exact v6 snapshot remains pending; never hand-author Room output. CI #346 is queued on the prior source and will be superseded by the correction. No APK; v0.1.272 remains latest.

A separate review found requested releases load signing secrets into the same job environment before project-controlled Gradle scripts. This creates avoidable exposure, but no key leak is evidenced. H-082 records the issue; after KSP is green, separate read-only build, isolated signing, and contents-write publishing jobs. Next: full CI and exact v6 schema, then signer isolation and one final integrated release.

## 2026-11-29 — CI #329 repeated the test-thread issue; details-transition benchmark added

CI #329 (46231857466, commit ee4c7cd) completed 38/39 Android 15 tests. Its AVI/SRT case again hit the JUnit timeout thread's ExoPlayer wrong-thread diagnostic; this confirms the diagnostic defect, not whether AVI or its subtitle played. The looper-safe fix is committed in 6f600a9 and CI #331 (46232874243) is running it. The details-sheet Macrobenchmark is on main; the current test refinement also reports atomic video/SRT state, tracks and errors without touching ExoPlayer from the timeout thread. The benchmark runs repeated details open/close transitions with Glass enabled/disabled, frame timing, peak memory and transition-settle waits; it needs a recognized title, not a playable video or new permission. Static suite 58/58; XML, workflow, Python and shell checks pass. No timing result, Release APK, CPH2531 evidence or acceptance. Next: push this refinement and inspect #331 plus the full CI for the current batch, then complete downstream release/security/size gates and issue only one final signed APK.


## 2026-11-29 — CI #328 exposed a wrong-looper test diagnostic

CI #328 (46230848226, commit 4810694) completed 38/39 Android 15 tests. The remaining Xvid regression failed in its timeout message because JUnit's timeout thread queried ExoPlayer.playbackState off the player application looper, obscuring whether the native AVI route rendered or what error it returned. CI #329 (46231857466) is already running the local-caption revision with this same test diagnostic. The follow-up correction snapshots state, tracks and decoder mode on player callbacks and makes the SRT track wait independent. It changes test code only. No Release APK; v0.1.272/versionCode 272 remains latest. The fix is committed/pushed as 6f600a9, and CI #330 (46232769365) is queued behind #329. Next: inspect both runs plus fresh Android/native/R8/privacy/license/size CI before continuing the integrated final audit.


## 2026-11-29 — CI #327 exposed AVI demux and popup-query gaps

CI #327 (`46228858353`, commit `70c8a54`) compiled production/native code and passed 37/39 Android 15 tests. The Xvid AVI fixture revealed that a decoder allowlist alone does not provide a matching container extractor. The speed-menu accessibility test also could not query the title behind Compose's popup even after enumerating visible windows; its screenshot showed the chrome remained drawn. The local repair routes only AVI/DIVX/ASF/WMV/FLV through pinned NextLib `FfmpegMediaSourceFactory` with the same read-only SAF `ContentDataSource`; ordinary containers stay on Media3. Scanner/artwork/subtitle suffix matching and unit/Android route assertions were expanded; a follow-up Xvid case now selects and decodes a local SRT sidecar cue through the custom legacy source. Updating its Python method-name contract restored the static suite to 57/57. CI #328 already runs commit `4810694` and does not contain this follow-up, so it needs the next full CI. The UI test observes actual Compose `controlsVisible` state through a default no-op callback. Python 57/57, 24 Android XML files, Python compilation, smoke syntax and `git diff --check` pass. Fresh Android/native and downstream CI are pending; #327 skipped R8/Room/privacy/license/size/signing and created no APK. v0.1.272 remains latest. Next: inspect #328 and screenshots, push the SRT-over-legacy-source regression and context to main, inspect every CI job and screenshot, repair failures, then continue final integrated privacy/efficiency review before one signed APK. CPH2531 evidence is not available.


## 2026-11-29 — Expand practical offline decoder coverage

- While CI #326 validated the Android-test-import repair, source review found that the pinned FFmpeg fallback did not explicitly include several familiar legacy video decoders. The local patch expands its allowlist for MPEG-1/2/4, Microsoft MPEG-4, VC-1/WMV, MJPEG, H.263/FLV, Cinepak and DV; Android platform decoding remains first.
- Added a generated small Xvid-tagged AVI and an instrumented test that forces the bundled FFmpeg decoder to read it through the synthetic local SAF `content://` provider. The generated fixture was locally confirmed as MPEG-4 Part 2/XVID (12,178 bytes). The verifier now requires the decoder allowlist and the Gradle source-copy signature is bumped.
- CI #326 (`46226752636`, commit `70a7f11`) completed with 37/38 Android 15 tests; its lone failure is a test-only window-query issue. The screenshot shows the speed popup, player title and transport still visible after idle. Added an all-visible-window accessibility helper for that assertion. The codec allowlist/Xvid AVI test is still an uncommitted local batch and needs a fresh Android CI run. Current local checks pass Python 57/57, XML 24/24, YAML, Python compilation, smoke syntax and diff checks. The failed run did not reach R8/JVM/Room/privacy/license/size. No APK/release; v0.1.272 remains latest. Next: push the combined repair/codec batch and verify all CI gates; inspect screenshots and fix concrete findings. CPH2531 format/heat evidence remains pending.

## 2026-11-29 — Continue integrated work after user request; repair CI compile error

- User reaffirmed: continue implementation through concrete build/test issues without stopping for routine phone checks, and deliver the app only after integrated work. Keep one APK cadence and the existing offline/security boundaries.
- Commit `50e45aa` is on `main`. CI #324 compiled native FFmpeg/dav1d sources, then Kotlin compilation failed because `DefaultExtractorsFactory` used the wrong Media3 package. Corrected it to `androidx.media3.extractor`, added a source-contract regression and pushed `b40bcd6`.
- CI #325 (`46225675237`, commit `b40bcd6`) passed production Kotlin/native compilation but failed Android-test compilation because `LocalPlaybackAndroidTest` used `MediaItem` without importing it. No instrumentation or downstream gates ran. Added the import/source regression and updated the guide's removed Glass Lab step. Static checks passed Python 54/54, XML 24/24, YAML, Python compilation, smoke syntax and diff hygiene. Commit `70a7f11` is on `main`; its CI #326 follow-up ran 38 Android tests, 37 passing. H-072 tracks the popup-only accessibility assertion; no APK/release, v0.1.272 remains latest, and CPH2531 behavior/performance/acceptance remain unverified.

## 2026-11-29 — CI #323 found the included-build AGP conflict
- CI #323 (`46223139647`, source `7389291`) successfully prepared its synthetic Android 15 device and fixtures, then failed resolving `nextlib-media3ext`: the app root requested AGP 9.3.1 while NextLib's included source build requested AGP 9.5.1. App/native compilation and tests did not run.
- Kept the pinned upstream submodule untouched. The generated copy now rewrites only its exact AGP catalog pin to the identical version declared by both root app and Macrobenchmark plugins. Its content signature is bumped; Gradle checks exact upstream anchor and consistent root declarations. CI also checks the generated catalog after settings evaluation.
- Added matching/mismatching regression fixtures. Local checks pass 53 Python tests, 22 Android XML parses, Python compilation, workflow YAML parse and `git diff --check`. No APK; v0.1.272 remains current. Next: commit/push on main, run the full Android/native/manifest/license/size suite, and repair each observed integration issue before the single integrated signed release.

## 2026-11-29 — Hardened NextLib source integration and player controls
- Replaced the prebuilt NextLib AAR trial with the exact pinned source submodule. Its FFmpeg 9.0.1/native network-protocol configuration was unsuitable for a strictly offline player; Gradle now makes a content-addressed copy and exact-anchor patch to FFmpeg 9.0.3, disables all network protocols, permits only `file`/`pipe`, and removes the unused mbedTLS source/build. CI checks out the pinned submodule recursively and verifies the generated build and direct/transitive licenses in APKs.
- The current player batch adds source-built NextLib decoder/subtitle support, local ASS/bitmap subtitle timing, explicit decoder retry for codec failures, and keeps the captions in their own overlay outside zoomed video. H-064 speed-menu chrome is now kept composed while its popup is open. The Manage Back regression now waits until the settings sheet leaves the accessibility tree; the dock test retries a bounded number of real gestures and checks animated size. CI installs the required Android CLI/native tools and verifies the transformed source policy after Gradle.
- Verification locally: 51/51 Python tests, 24 XML parses, exact tagged setup patch simulated and validated, `git diff --check`. CI/Gradle/NDK cannot run in this workspace; the Kotlin/Android tests, #320's two additional UI failures, source-generated APK size, manifest/license/signing checks and OPPO device evidence are pending. No new APK. Latest signed release v0.1.272. Next: commit/push on main, inspect CI/screenshots/size and fix any failure, then continue remaining app batches and final efficiency audit.

## 2026-11-29 — CI #320 and decoder integration batch
- CI #320 (`46216693464`, commit `4652e45`) compiled and ran 36 Android 15 tests; 33 passed, 3 failed. H-064 still occurred after idle even with the latest-state timer guard. The new fix keeps player chrome composed while the speed menu is expanded and restores the controls/grace period on dismissal. A Manage-sheet Back assertion and a dock-collapse assertion also failed and need rechecking.
- Added pinned NextLib `media3ext` v1.11.1-0.19.0 (upstream commit `539411ccb4740251252a2cc8896c6579d0c43c3d`) as a Media3 renderer extension only. A `LocalPlaybackEngine` attaches/detaches its decoder manager at the correct lifecycle points; platform MediaCodec remains first and the SAF `ContentDataSource` remains the only source. Added a synthetic FFmpeg→AUTO same-surface test, offline dependency contract, D-042 and native license/source notes. Local test run and CI are pending; no APK. Next: static verification, push, inspect full CI, fix issues and continue subtitle/caption and efficiency work.

## 2026-11-29 — CI #319 reproduces speed-menu timer race
- CI #319 (`46215777690`, commit `ff6e86d`) ran 36 Android 15 tests; 35 passed. The failing playback journey's after-idle screenshot shows the speed popup and player title chrome both gone. The prior repair's delayed check read values captured by the old `LaunchedEffect`; it did not read the latest popup state.
- Updated the timer guard to use `rememberUpdatedState` for the current hide predicate. Static/Kotlin verification and push are pending. No APK. Next: run source checks, push with context, verify a full CI run, then continue the pinned offline decoder assessment before the single integrated signed release. CPH2531 acceptance/performance remain unverified.

## 2026-11-29 — CI #318 exposed speed-popup auto-hide regression
- CI #318 (`46214655320`, commit `a9d61e7d8ba657faf01ba2ec116b5742ee9e5c3a`) compiled production and ran 36 Android 15 tests; 35 passed. Its real playback journey showed that opening speed did not stop chrome from hiding after the 2.5-second idle timeout. The existing callback/state approach was insufficient.
- Local fix makes `PlayerSpeedButton` controlled by its parent's expansion state, restores/pins chrome when opened, and rechecks current conditions after the timer to cover a timeout/open race. Updated component preview test to provide the controlled state; added a post-idle screenshot and changed regression assertion order to identify popup dismissal distinctly.
- Local verification: Python 40/40, Android XML 22/22, `git diff --check`. No Kotlin/Android rerun yet; no APK. Next: push focused fix and handoff records to `main`, inspect CI #319 and after-idle screenshot, repair any failure, then continue offline codec engine and final efficiency/privacy review. Latest signed release remains v0.1.272. CPH2531 performance, appearance and acceptance are still pending.

## 2026-11-28 — CI #288 found and corrected resume-test import
- Continue Watching source/docs are on remote `main` at `723f23d4f0464e50a084cf31d194f6d95f311196`. CI #288 (`46181059135`) compiled production/KSP and stopped at Android-test compilation: the new completion-key removal assertion referenced `Context.MODE_PRIVATE` without importing `android.content.Context`. No Android tests or screenshots ran; dependent unit/build/privacy gate was skipped.
- Added the missing import and recorded the exact failure in `DEVELOPMENT_LOG.md`/H-039. Python 24/24 and `git diff --check` pass. Next: publish the correction/context to main and inspect full CI #289. No APK.

## 2026-11-28 — CI #287 verified episode navigation; Continue Watching integrated
- CI #287 (`46178960135`, main `e501bf85367e64e527e96f4fd27d22bcc2b53876`) passed both jobs, all 57 Android 15 instrumentation tests and unit/build/Room v1–v4/privacy gates. H-038 series navigation is synthetically verified; no APK or handset claim.
- Current working batch adds last-played timestamps and duration to app-private hashed resume state; a selected-tree-only Continue Watching shelf with one latest episode per title; local backdrop/progress cards; accessible card labels and resume activation; tests for latest/legacy/completed state and preference clearing. Resume/forget writes serialize. User-facing artwork copy now reflects local-only scope.
- Python source/privacy tests 24/24, 22 Android XML resources and whitespace checks pass locally. Kotlin, Android UI and screenshot remain pending CI #288. Next exact action: update all canonical context, commit this integrated feature/test slice on `main`, inspect all #288 jobs and screenshots, fix all failures, then audit/remove dormant network metadata code and tables without breaking historic Room migrations. No intermediate APK.

## 2026-11-28 — Current continuation and APK cadence
- User asks for the full integrated app and final optimization pass before one installable APK; do not publish APKs after small edits or intermediate slices, and do not pause for routine phone checks. Keep making focused main-only commits and use CI/debug screenshots to resolve issues autonomously.
- Latest user product scope: original Apple TV-inspired cinematic catalogue; brrMusic-derived Liquid Glass engine only for the app's glass/control behavior; Media3 local player with seek, audio/subtitle selection and independent caption sizing/placement; preserve offline local-first behavior. Keyboard app is only icon-design inspiration.
- User rejected online poster/metadata lookups because results may mislead or create fees and does not want to share an address or credentials. D-039 is authoritative: no TMDB/Wikidata/Commons or network subtitle provider, no API credentials, no `INTERNET`; local SAF artwork/metadata, embedded tracks and local sidecar subtitles only.
- Main `7f92a34` passed CI #286: all 57 Android 15 tests and unit/build/schema/privacy gates succeeded. H-037's one-shot quarter-resolution PixelCopy assertion now samples the synthetic blue frame; that does not establish OPPO Glass quality or performance. The active unverified slice adds accessible previous/next actions for recognized episodes in the same parsed series, deterministic season/episode order, and hidden boundary actions. JVM and Android UI regressions are added; local Python source/privacy tests remain 24/24. CI #287 is next. No APK or Reno10 evidence.

## 2026-11-22 — Caption controls, batch APK cadence and private metadata request
- User clarified that APKs must not be generated/published for individual edits: finish a substantial batch and all its automated fixes, then make one installable APK for that batch. GitHub push CI includes an unpublished debug/test build, not an Obtainium Release APK; no signed Release has been created during the current fix sequence. Continue without phone-check pauses.
- CI #240 / 44978138086 passed 53 Android 15 tests plus unit/build/Room/privacy gates after fixing the settings inset and modal readiness. Started a caption presentation batch: subtitle size and independent vertical position controls are kept in the separate SubtitleView viewport, and preferences persist locally. Instrumentation/resource/privacy checker evidence is pending CI; no signed APK yet.
- User wants automatic poster/metadata lookup without a per-user TMDB connection, and authorizes only the normalized movie/episode title plus necessary year/type to leave the device. They clarified Player is currently non-commercial and instructed us to use the best private method. Official TMDB auth requires an API key or access token; its FAQ limits free use to non-commercial projects and requires attribution; commercial use needs a license. A shared app key can remove user setup but is visible/extractable in the client APK. Implement a one-time app-wide credential path through release CI configuration; never include the value in source or logs. We will not add a backend, send local paths/filenames/SAF URIs/subtitles/media bytes, or use an unreviewed provider. The one-time app-key dependency and request boundary are in `docs/DECISIONS.md` and `docs/UPSTREAM_AND_PRIVACY.md`.

## 2026-11-22 — Integrated build continues, no interim APK
- User reiterated: do not stop for incremental phone checks or generate APKs after every batch; build the complete integrated app, then perform final efficiency/security checks, then provide one signed APK. Keep all code on `main` and preserve a detailed handoff so another agent can continue.
- CI #236 ran 53 Android 15 tests (51 passed). Product compiled; local Movies poster bounds and Media3 subtitle-off parameter tests passed. Two accessibility/test issues remain: selected track state and Glass settings sheet entrance timing. Follow-up working-tree changes make disabled state independent Compose state, account for the explicit selected-state announcement, and wait for a settled settings heading. Next: run/inspect full CI, then keep advancing the integrated app batches. No interim APK, handset acceptance or performance claim.

## 2026-11-22 — CI #237: move Manage controls above system navigation
- Commit `5b59246` is on main. CI #237 compiled and ran 53 Android tests: the track-picker selected-state regression passed; one Glass settings test still failed. The accessibility snapshot placed the switch below the configured gesture-safe boundary (y528–576 with safe bottom y544 on a 320×640 viewport).
- This identifies a production layout accessibility issue. Manage settings now applies navigation-bar insets before its scrolling content so controls can move fully above system gestures. Local validation and CI are pending. Continue the integrated feature work after green verification. No APK or handset claim.

## 2026-11-22 — CI #238 modal-entry timing follow-up
- CI #238 / 44977098444: 53 Android tests ran; the track picker passed. Only the Glass settings test failed, because y599 was treated as upper-half by a helper using `displayMetrics.heightPixels`, while accessibility coordinates use a different density scale. Its tree contained only the sheet heading during entry. The test now waits for the heading to be within the top third before scrolling. Re-run full CI and confirm the inset fix. No APK/device claim.

## 2026-11-22 — CI #239 density-normalized sheet wait
- CI #239 / 44977605927: 53 tests ran, track selection passed, and the same Manage-sheet transition still failed. The proportional height threshold remained too permissive because the two coordinate scales differ. Test now uses a fixed 100dp top band converted through display density; the in-flight heading was observed at y599, while the settled heading had previously appeared at y72. Next: inspect CI #240 for safe switch placement, state persistence and all downstream gates. No APK or device claim.

## 2026-11-22 — CI #241 caption sheet compilation
- Caption batch commit `afe04f1` compiled until Material3 flagged `ModalBottomSheet` as experimental. Added a scoped `ExperimentalMaterial3Api` opt-in; no tests ran and no APK was made. Next CI must validate the caption controls and storage, then all batch gates. No signed candidate until that batch is green.

## 2026-11-22 — CI #242 caption test compilation
- CI #242 / 44980533537 compiled production code, but Android-test compilation found two helper errors: `PreviewUiAndroidTest` had no local screenshot function, and the set-progress action constant is under `AccessibilityAction`. Added the test-local screenshot helper and corrected the constant reference. No instrumentation ran or APK was created. Next: re-run the full batch and fix any actual slider/preferences/runtime failures.

This file is the durable, accumulating record of important user requests, product decisions, implementation history and unresolved actions. It is written for future AI agents to continue work without depending on a lost chat context.

**Format:** decision-focused session summaries, not a verbatim export of every message. Preserve the meaning of user requests and reasons behind decisions. Never include private signing files, passwords, base64 secret values, API keys, tokens or other credentials.

## 2026-11-21 — Glass Lab dock follow-up
- CI #134 failed from a Pixel Launcher system ANR across five unrelated UI tests; identical source passed #133. CI #135 ran 41 Android tests: 40 passed, including dock bounds, safe area and both Glass modes. The only failure queried selected state on the text child instead of Compose's selectable parent. Updated the test to walk the accessibility parent chain; CI #136 / 44913968127 passed all 41 Android 15 tests and the full unit/build/schema/privacy gates. Signing/release steps were skipped.

- User reported that the Glass Lab bottom navigation looked broken/floating in the older installed build. No current OPPO screenshot or latest-source handset report is available, so it remains a user-reported visual issue rather than a reproduced current-source defect.
- Refined the original dock's material edge, selection highlight and shadow, and added Android UI assertions for safe-area proximity, selected accessibility semantics, tab fit and Glass enabled/disabled. CI #136 verified the dock assertions and both Glass modes in synthetic Android 15 tests. No APK/Release.
- Next: continue integrated player/Glass/accessibility implementation. The user still wants one installable APK after the whole app is ready.

## 2026-11-21 — One integrated APK request and local subtitle playback

- User clarified: do not create an installable APK at each engineering step; complete the integrated app and then produce one APK for the broad phone test.
- Live main was verified at Room v4 schema commit 55fbaac; CI #131 passed, and latest signed Release remains v0.1.91. No new Release was made.
- Implemented local same-parent sidecar attachment in the working checkout: a fresh bounded immediate-child provider query confirms the video and exact candidate subtitle remain together; only supported text subtitle types are attached through read-only content URIs. Synthetic fixture exercises Media3 external SRT and selectors. CI #132 / 44911456180 passed Android 15 41/41 with zero failures, JVM/build, Room v1-v4 schema and privacy gates. CI artifacts were test/schema only; no installable APK was published.
- Next: commit directly on main, inspect CI and fix failures; continue subtitle delay/reset, cinematic navigation, original Glass and accessibility/performance. Device acceptance remains pending; build one signed APK only after integrated completion.

## 2026-11-14 — Project bootstrap, product scope, folder setup and release continuity

### Project origin and working method
- User created `Batmancpu/Player` as the source repository for a new local-first Android media catalogue/player. The separate `Batmancpu/InfuseKt-release` repository is release-only and must remain untouched.
- User has no PC and works from Android/iPad. GitHub and GitHub Actions are the remote source/build workstation; only provide installable artifacts after build verification.
- User expects the AI agent to be the main implementation worker: inspect the current repo and CI, make focused commits on `main`, run tests, fix failures and keep handoff docs current.
- User prefers direct, low-friction execution. Do not overcomplicate tasks with unnecessary terminal environments, setup scripts, cosmetic decisions or giant speculative architecture. Ask for user action only where account permissions or physical-device access genuinely require it.
- Repository records are canonical; a new agent must inspect the live branch/workflows and not assume old chat statements remain true.

### Product and visual direction
- One user-selected local folder and its descendants; read-only discovery of local movies and TV episodes.
- Normalize filenames, match against TMDB, retrieve high-quality posters/backdrops/details, cache locally for offline browsing.
- No media server, streaming, uploads, cloud storage, user accounts, ads, analytics or telemetry. Never send local paths, raw SAF URIs, folder names, complete filenames, subtitle contents or media bytes to metadata services.
- User explicitly approved a built-in local video player: broad practical format support, play/pause/seek, embedded audio and subtitle selection, local external subtitle loading, online subtitle search/download after a provider privacy/terms review, and adjustable subtitle delay with reset. “Every format” is an aspiration requiring a real compatibility matrix, not a guarantee.
- Apple TV-like cinematic catalogue and iOS 27-inspired Liquid Glass are the design target. Glass belongs on functional chrome (navigation, sheets, player controls), not posters or video. The user reprioritized functional foundations before production Glass polish.

### Architecture and implementation decisions
- Native Kotlin + Jetpack Compose; Room for indexed library; Storage Access Framework for one-folder permission; direct TMDB integration subject to secure credential design; offline metadata/artwork cache.
- Keep exactly one local selected tree. Validate providers, persist read permission, scan only descendants, never mutate media.
- Media engine undecided: evaluate AndroidX Media3 first; compare LibVLC only if the test corpus shows material gaps and after licensing/APK-size/performance review.
- Online subtitle provider remains unselected. User wants minimal, uncluttered player UI.
- Target verification device: OPPO Reno10 5G CPH2531, Android 15 / ColorOS 15, Dimensity 7050, stable 60-Hz target.

### Implemented before the current signing handoff
- Android/Compose app foundation, shared dark cinematic theme/tokens, Lucide icon registry and three JVM theme tests.
- Haze 2.1.0 Glass helper and isolated Glass Lab; Glass Lab is a developer preview, not the real product screen.
- Plain folder setup screen replaced Glass Lab as launcher. Android system OpenDocumentTree picker, allowlisted external-storage DocumentsProvider, persisted read tree grant, startup grant validation and stale-grant recovery.
- Corrected folder setup CI passed in workflow runs 43569710969 and 43569752178. Real OPPO provider/permission testing remains pending.
- Recursive scanning, filename parser, Room, TMDB/artwork, catalogue/detail screens, playback engine and audio/subtitle controls are not implemented yet.

### Stable APK update requirement and signing-key decision
- User wants a permanent signing identity so subsequent APKs can update the installed app in place rather than repeating uninstall/reinstall.
- Gradle release signing and GitHub Actions release path are committed. They read four encrypted repository secrets, keep debug artifacts CI-only, verify Release APKs with apksigner, upload a separately named Release artifact and derive versionCode from the monotonic GitHub Actions run number.
- Required Actions secrets: `PLAYER_RELEASE_KEYSTORE_BASE64`, `PLAYER_RELEASE_KEYSTORE_PASSWORD`, `PLAYER_RELEASE_KEY_ALIAS`, `PLAYER_RELEASE_KEY_PASSWORD`.
- Signing scaffold workflow run 25 (`43570229274`) passed, but correctly skipped signed Release because secrets were absent. Run 26 (`43570272899`) also passed.
- User rejected the proposed Termux process and asked the agent to create the key directly, with its password stored in Proton Pass. This was done in the current ChatGPT session: a permanent JKS was generated with keytool, reopened and verified, and delivered as private downloadable files. The JKS and secrets are intentionally absent from this public repository.
- Key identity: alias `player-release`; RSA-2048 / SHA256withRSA; 10,000-day validity. Public SHA-256 certificate fingerprint: `62:A0:97:B7:BE:7D:22:A9:88:3D:9E:09:01:5C:04:17:72:72:16:D7:3E:25:06:ED:F4:70:B2:4A:61:CD:AD:C0`.
- Private deliverables in the originating ChatGPT session: `player-release.jks`, `PLAYER_RELEASE_KEYSTORE_BASE64.txt`, `PLAYER_RELEASE_CREDENTIALS.txt`, `PLAYER_RELEASE_CERTIFICATE_FINGERPRINT.txt`. User must save the JKS and a separate backup, store its password in Proton Pass, then add the four GitHub repository secrets through Settings. Never ask for key/password/base64 in chat.
- The user clarified that app name and applicationId are temporary; do not waste time on branding/package makeover while core functionality is missing. Current applicationId is `com.batmancpu.player`. Signing keys are not tied to application IDs and can be reused after a package rename. A changed applicationId is a different Android package and cannot update the old package in place. No new key is needed.
- User specifically rejected Termux. The initial helper script and its CI syntax check were removed. Do not reintroduce Termux or device-side terminal steps for signing.

### Current status and next actions
- 2026-11-22: CI #227 built the Compose track picker and ran 53 Android tests; the only failure found its subtitle-off option was described but not clickable to AccessibilityNodeInfo. Fix now uses one explicit radio semantic node with activation, selected state and label. Source uncommitted; CI #228 will verify. Keep current task active.
- 2026-11-22: Committed `91aabf2` with a Compose audio/subtitle sheet: Automatic, explicit Off, supported track rows, language/channel details and accessible radio state. The synthetic test switches through subtitles Off → Automatic → local SRT, then selects AAC. CI #227 is running. Keep one final APK cadence.
- 2026-11-22: CI #224's product code compiled, but test compilation stopped at a missing class-local `awaitNode` helper in the new clickable-surface test. Added that bounded helper; #225 was triggered by documentation/artwork and uses the old source, so #226 must verify the fix. Next: inspect #226 and keep working through the larger integration plan. README concept image is committed as compressed original concept art, not a screenshot. No APK yet.
- 2026-11-22: Committed player control restoration/header compaction as `1c19a08`; CI #224 is exercising Android 15 UI and playback tests. README now uses a newly generated, compressed visual-direction concept image, explicitly labeled as nonliteral concept art. No intermediate APK is planned. Next: inspect CI results and continue the integrated player/caption and production Glass batches.
- 2026-11-22: CI #223 confirmed local SRT selection and cue delivery pass; the sole failure was the overlay test's shell-injected tap not restoring controls. The surface now has an accessible click action, replacing the brittle coordinate tap; player header uses original compact icons so its title fits. CI #224 pending; the previous screenshot truncated the title to “Synt”.
- 2026-11-22: CI #222 Android ran 53 tests: the Glass Lab dock-clear scroll check passed; one new caption cue assertion failed because the SRT track had not been explicitly selected in the test. Now selects it via `TrackSelectionOverride` and seeks to cue start before waiting. CI #223 pending. Do not infer decoder or user-facing subtitle bug from that test setup.
- 2026-11-22: CI #221 passed 52/52 Android 15 tests plus unit/build/schema/privacy checks and its new `player-controls.png` was inspected. Controls work but look cramped/plain in the 320px synthetic capture; the video area is black, so decoder visuals remain unverified. Latest source adds SRT cue delivery assertion and fixes Glass Lab scroll occlusion by reserving dock space, with an artwork/dock regression test. CI #222 pending. Stable Media3 1.11.1 lacks the newly documented unstable caption offset API, so delay UI waits for stable support.
- 2026-11-22: CI #220 passed all 52 Android 15 tests plus JVM/build/schema/privacy checks. Confirmed #219's lone failure was an obsolete swipe helper; the direct accessible Glass switch assertion passes. Added synthetic player-controls screenshot capture and corrected README's feature/Glass status; CI #221 pending. Continue to one integrated APK after remaining features and final efficiency review.
- 2026-11-22: CI #219 ran 52 Android 15 tests (51 passed). Its sole Glass settings failure snapshot actually contained the visible, checked switch; an unnecessary swipe fallback caused the assertion. Simplified the test to await the accessible node and assert visible bounds, localized On/Off semantics, native state and persistence. Next: full CI #220, then continue captions/player polish. No APK until integrated feature completion and efficiency review.
1. User downloads and securely backs up `player-release.jks`, saves the password in Proton Pass, and enters the four GitHub secrets using repository Settings.
2. Trigger Android CI. Verify the signed Release artifact exists and its certificate fingerprint exactly matches the public fingerprint recorded above.
3. Do not recommend CI-only debug APKs as the update channel. A one-time uninstall may be needed if a previously installed build uses a different debug certificate.
4. Continue the functional roadmap: validate folder picker/provider behaviour on CPH2531, then implement a cancellable read-only recursive scanner bounded to the saved SAF tree. Add tests for tree boundaries, nested folders, cancellation, duplicates and permission loss. Do not jump directly to TMDB/player before scanner correctness.
5. Keep the user informed about real blockers only; the user expects the AI agent to handle implementation and avoid unnecessary setup/cosmetic decisions.


### CI sequencing note — signing helper removal
- The helper-deletion commit temporarily left its Bash syntax-check step in the workflow; run 29 (`43574064538`) failed with file-not-found. The next workflow commit removed that stale step; run 30 (`43574233803`) passed tests, debug build and artifact upload. This was a transient workflow cleanup failure, not an application-code defect.
- The cumulative log is now part of the mandatory reading order and must be appended at each future session end. Keep all secrets out of it.


### Handoff verification update — 2026-11-14
- The canonical `AGENTS.md` now requires every agent to read `CHAT_HISTORY.md` first and append a dated session summary before ending work; secrets must never be written into the chat log.
- Historical signing snapshots 22–23 in `PROJECT_CONTEXT.md` are explicitly marked superseded by the current generated-key status in section 24; the obsolete Termux instructions are not current.
- Verified Android CI run 34 (`43574546390`) passed tests, debug APK assembly and artifact upload. Release signing remains skipped until the user configures the four exact repository Actions secrets.
- Corrected run numbering in this record: run 29 (`43574064538`) was the temporary missing-helper failure; run 30 (`43574233803`) was the successful workflow correction; runs 31–34 all passed.

## 2026-11-14 — User-approved six phone-verified phases and Obtainium release handoff

- User requested that one-folder access and offline file discovery/filename parsing/Room persistence be merged into Phase 1 rather than separate milestones.
- Adopted six deliverable phases recorded in docs/ROADMAP.md: (1) one-folder offline library; (2) TMDB identification and cached artwork; (3) cinematic real catalogue; (4) local video playback; (5) audio and subtitles; (6) polished Glass, QA and launch.
- At the end of each phase: pass CI and signing checks; publish a distinct Release APK on GitHub Releases with changelog; user tests on OPPO CPH2531; record evidence and gate acceptance before next phase.
- User intends to track released APK updates through Obtainium. Preserve existing permanent signing key and stable package identity and monotonically increase versionCode. Never use a debug APK as install/update channel.
- The canonical instructions for a future ChatGPT Work agent are docs/WORK_HANDOFF.md and AGENTS.md; all product history remains in existing repo Markdown.
- Checked main 95881e4 and CI #36 passed. GitHub Releases was empty; signed release steps were skipped because Actions signing secrets were not configured. No signed installable APK can be claimed now.
- Next: implement Android SAF adapter + scanner list UI and build gate, then parser, Room, incremental reconciler. Add manual signed release publication workflow; user must configure four signing secrets before publishing.

## 2026-11-14 — Six-phase Work handoff and Phase 1 code progress

- User explicitly requests that each phase culminate in an installable, permanently signed APK in GitHub Releases for Obtainium, and that the phase is not marked complete until the OPPO handset installation/test is verified.
- Phase 1 merges one-folder local SAF access, nested video scanning, filename parsing, a Room offline index and incremental rescans. Later phases cover TMDB artwork/metadata, cinematic catalogue, local playback, audio/subtitles and production Liquid Glass/performance.
- New canonical docs/ROADMAP.md replaces ten-phase delivery order; docs/WORK_HANDOFF.md contains session continuation and operational rules for ChatGPT Work.
- Implemented after old main 95881e4: scanner Android SAF adapter, manual scan/cancel UI, local filename parser with tests, Room/KSP dependency setup and offline Room index, lazy grouped video list. Room only deletes stale rows in an atomic transaction following a completed scan; reads/writes are app-private only.
- CI: #37 docs plan passed; #38 Android SAF UI passed; #39 manual publication workflow passed normal CI; #40 parser passed; #41 Room deps passed; #42 offline DB passed; #43 lazy grouped list passed. Latest tested code commit: d3ecc17c0036f4ef2f5db036c970d9c810b2f206. CI evidence https://github.com/Batmancpu/Player/actions/runs/43582079994
- NOT verified: real device, provider compatibility, large-library scrolling, selected folder restricted access, permission-loss handling, manual release publication signing branch, full parser corpus or Room migrations.
- GitHub Releases was empty and no signed Release APK existed at review; user still needs to provide existing key through GitHub Actions secrets. Do not create a new signing identity, do not publish debug APK and do not claim a phase test happened.
- Next action for AI: strengthen Phase 1 acceptance tests and review actual provider behavior when the user has an installed signed APK. Next action for user: add the four existing release secrets as described in docs/ANDROID_SIGNING.md; no key/password material in chat.

## 2026-11-14 — Explicit signing reset before the first published release
- The user explicitly requested: discard the old unreleased key identity, generate a new key, and begin adding repository secrets without extra terminal steps. GitHub Releases was confirmed empty at that moment. No signed-release APK existed in the repository; no claim is made about unverified sideloaded APKs.
- A new JKS release keystore and private Base64/credentials files were generated in the current ChatGPT session and delivered privately for download. Current public fingerprint: `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`, alias `player-release`, RSA-3072. No secret content was committed.
- This new identity supersedes the old fingerprint and instructions in historical signing notes. CI and docs/ANDROID_SIGNING.md now pin the NEW fingerprint. After the first signed install, retain this key for updates. Only the owner can configure the four GitHub Actions secrets; never paste their values in chat.
- Next user action: save the new files and copy the Base64 file content into `PLAYER_RELEASE_KEYSTORE_BASE64` in GitHub Settings. Then add the other three secrets (password, alias and key password). Signed publishing must not proceed until all secrets are saved and CI validates the new certificate.

## 2026-11-14 — FIRST signed GitHub Release: v0.1.51
- **Verified public release:** https://github.com/Batmancpu/Player/releases/tag/v0.1.51
- **Direct APK asset:** https://github.com/Batmancpu/Player/releases/download/v0.1.51/Player-release-51.apk (24,869,875 bytes).
- **GitHub Actions run #51:** https://github.com/Batmancpu/Player/actions/runs/43584487865 — completed SUCCESS. Automated tests/debug build, signed Release assembly, APK signature verification, pinned certificate SHA-256 validation and GitHub Release publication all succeeded.
- Release commit: b2d766132438f94a2e4bbe3add9bff6aad53622d. Android package `com.batmancpu.player`, versionCode 51, versionName `0.1.51`. Certificate fingerprint is in docs/ANDROID_SIGNING.md.
- This is a **test release of incomplete Phase 1**. No OPPO CPH2531 installation, folder-permission or actual Obtainium update has been verified. Do NOT mark Phase 1 accepted.
- **Next user action:** add https://github.com/Batmancpu/Player to Obtainium, install signed v0.1.51, and report that it installs and launches. Do NOT publish a second test release until first install is confirmed; then publish a higher run-number signed release with same app ID/certificate to test an in-place update without uninstalling.
- Secret diagnostic history: run #47 failed from missing separate key-pass secret; workflow now derives it from store pass for this JKS. Run #49 identified an incorrect non-secret alias and CI now pins `player-release`. Run #50 successfully signed APK but custom certificate comparison expected an obsolete apksigner output prefix. Run #51 changed the parser to match current output and completed full publication. All secret files remain private, never in source control.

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

## 2026-11-14 — Codex takeover: Phase 1 audit and first focused fix
- User delegated implementation/testing/documentation, requested canonical/source/CI/release audit, official Apple/GitHub research, and Phase 1 correctness before visual experiments.
- Audited baseline acb9829 and successful CI 43588156049; v0.1.53 remains latest published test release. No further signing setup needed; OPPO acceptance remains pending.
- First focused change rejects incomplete/error SAF directory cursors and invalid mandatory cursor fields before scan reconciliation. Added JVM regression coverage; CI pending at authoring. Detailed audit/order/research in docs/PHASE1_AUDIT.md.
- Remaining work: scan/folder lifecycle and grant races, provider cancellation/bounds, Room instrumentation/schema fixtures, conservative parser corpus and meaningful UI states. No device/FPS claims, dependency adoption or release publication.



- Verification follow-up: storage fix 9557723 merged via PR #1 as 79ee09d after successful CI https://github.com/Batmancpu/Player/actions/runs/43612121975. Upstream root licenses/activity pinned in audit. Main signed build pending; no new release/device acceptance. Next H-009 lifecycle ordering.

- Main verification completed: https://github.com/Batmancpu/Player/actions/runs/43612318514 (#61) passed tests/debug and signed release/certificate pin at merge 79ee09d. Signed CI artifact retained, publication skipped. No new phone-test request; continue H-009 lifecycle ordering.

## 2026-11-14 — Next goal: lifecycle ordering
- User requested next goal and very brief whole-plan/progress points. Reported rough planning estimate 10–15% overall, Phase 1 about half implemented; no accepted-phase or on-device claim.
- Implemented H-009 retained session/serialized operations and transactional selected-tree cache activation with deterministic tests. PR CI pending at recording. No new Release; no manual user work needed yet. Next: verify/integrate, then root/grant recovery H-010 and provider cancellation/bounds H-011.

- H-009 outcome: PR #2 merged as 10dab08, six regression cases added and unit/debug CI passed (43613459732). Main signed CI 43613651152 also passed including permanent certificate verification. No new Release or manual work requested. Continue H-010 grant/root recovery; broad product estimate remains rough 10–15%, 0/6 phases phone-accepted.

## 2026-11-14 — Continuous Phase 1 authorization and grant recovery
User requested sustained work until signed Phase 1 candidate in Releases; actual phone acceptance still requires user report. Two one-time continuations created for five and ten hours later, instructed to resume from live GitHub/pending CI without duplicate work. Implemented H-010 serialized grant/root recovery with nine fake-store cases; PR CI pending. Next H-011 query cancellation/bounds and remaining Phase 1 acceptance coverage.

## 2026-11-14 — Phase 1 automated candidate gates
- H-010 PR #3 and H-011 PR #4 passed; test harness PR #5 passed; Android PR #6 passed all 9 Android 15 emulator cases; plain UI/parser PR #7 passed. All integrated. No OPPO test inferred.
- PR #8 prepares final built-APK privacy/identity gate and packaged runtime attribution; no publication yet. Next merge green prep, verify signed main, publish candidate via explicit release(test): commit, then deliver phone checklist. Future scheduled runs must avoid duplicate changes and respect actual acceptance gate.

## 2026-11-14 — v0.1.79 published; latest main-only branch instruction
- Signed Phase 1 phone-test candidate v0.1.79 verified live in GitHub Releases; source f1d7f27, CI 43618442469 succeeded. Actual APK backup representation is literal false, confirming H-013 verifier-format fix. User has not yet supplied phone acceptance.
- User objected to eight task branches and requested main only with maximum one optional backup. All work is already merged into main, no open PRs and zero branch-only commits. Direct connector deletion absent/CLI auth invalid; temporary Actions cleanup uses existing repo token with exact SHA and ancestry guards, then will be removed. Both scheduled prompts updated without rescheduling.
- First +5h scheduled continuation resumed this work; second +10h remains 02:14 UTC Nov 15. Continue from live main/user report; no branch recreation, signing changes, duplicate candidate or invented handset tests.

- Branch request fulfilled: all eight extra task branches deleted after unchanged-head/ancestry checks by CI 43642157896; fresh branch list contains main only. Temporary workflow removed. No work/history/release lost and no manual branch deletion needed. Both scheduled prompts updated to main-only; no new branch to be created for ordinary work.
- Signed v0.1.79 is available; final user action is Obtainium update without uninstalling plus short OPPO checklist. Phase 1 acceptance remains pending, zero real-device FPS results claimed.

## 2026-11-15 — Second scheduled continuation
- Verified main-only repository, no open PRs, green latest CI and published signed v0.1.79. No user phone acceptance arrived. Avoid duplicate release/new branches or gated Phase 2 implementation.
- Found and addressed H-014 background-thread/cancellation boundaries in SAF traversal and index parsing/mapping; added 1,000→100 synthetic Android reconciliation from main caller. CI pending at authoring, no FPS claim. Latest released APK remains v0.1.79; this is unreleased main maintenance.

- Second continuation outcome: H-014 57e4539 passed full CI #82 (https://github.com/Batmancpu/Player/actions/runs/43667022100), now 10 Android integration cases plus unit/build/signing/privacy. Remains unreleased on main; v0.1.79 is still the only current phone candidate. No extra branch, APK, task, Phase 2 production or actual-device claim. Next actual OPPO checklist report/Phase 1 defect triage.

## 2026-11-15 — Phone findings and larger offline preview authorization
User reports v0.1.79 selection/offline persistence/folder switching success; cancellation feedback unclear and Glass Lab nav looks broken. Media called audio, clarification pending. User rejects night-long micro-updates and asks larger useful progress, specifically FC Zenith and immediate Zenith upstream as rendering reference. Proceed with larger offline browsing/local playback preview and visible Glass/scan fixes; retain real-device/phase gaps instead of blocking all independent implementation. Main only; no app delete/original writes, network/backend, secret/key changes.

- User clarified all four files are movies/videos and naming/year parsing is correct. Continue larger offline browsing/playback preview; no audio-library scope change. Glass dock changed to original bounded single-surface layout with spring selection; actual OPPO validation remains pending.

- 2026-11-15 — Latest user authorizes next planned phase implementation without routine APK-install pauses while absent. One requested continuation confirmed for today 13:30 Asia/Kolkata (08:00 UTC); inherit latest GitHub state, no task branches. Continue independent implementation/tests and record phone acceptance/performance as pending; preserve privacy/provider controls. Current preview source 3c62a71, CI #85 (43676678448) in progress. Next: finish preview gate, inspect screenshots, publish, then next roadmap work without inventing acceptance.

- 2026-11-15 — User explicitly requested stopping until the next automation; development paused. Latest functional source e4cc4b1 (main), CI90 / 43678768709 in progress at checkpoint; CI87/88 passed full automated/signing/privacy gates, CI89 screenshots visually confirmed corrected two-column catalogue/filter allocation and readable bounded dock, but search test required asynchronous-result synchronization (fixed in e4cc4b1). No larger preview Release published; v0.1.79 remains latest installed candidate. Confirmed one-time continuation today13:30 Asia/Kolkata (08:00 UTC). Next: inspect CI90 and retained images; repair only actual failures, publish verified larger signed preview through release(test) gate, then next-phase schema/metadata work per D-026 without routine phone-install pauses. This shutdown checkpoint is docs-only; skip redundant CI.


## 2026-11-15 — Resume after cancellation and verify offline preview
User's latest instruction is to continue. Scheduled automation is not part of the work plan; the user had requested its cancellation. Rechecked live GitHub rather than relying on the stop checkpoint: `main` is the only branch, there are no open PRs, and the source matches `e4cc4b1` under docs checkpoint `6a4b61c`. Latest release is v0.1.79. CI90 completed successfully after the prior checkpoint: all 15 Android 15 integration tests plus JVM/build/privacy/permanent-certificate gates passed, and five retained synthetic screenshots were retrieved/inspected. No new APK/Release or actual OPPO preview test existed at resume time. Corrected the handoff to remove stale “do not continue” wording. Next: publish the already-tested offline preview through existing signing workflow, verify its Release asset, then continue Room schema/Phase 2 privacy-contract groundwork without claiming phone acceptance or performance.


## 2026-11-15 — Verified offline preview release v0.1.91
Published [signed v0.1.91](https://github.com/Batmancpu/Player/releases/tag/v0.1.91) through the existing main-only release gate. CI #91 / 43726886945 completed successfully: 15/15 Android 15 integration tests, JVM/build, actual signed APK, privacy/identity and permanent-certificate gates. APK SHA-256 `7c9ff8287405be9b1f607259608d84a256e5aed1fcc4cea24e3f9b882dd05e17`; versionCode 91, package and certificate unchanged. The current preview adds local searchable movie/show browsing, details, content-only Media3 playback with pause/seek/private resume, scan feedback and the repaired one-surface Glass Lab dock. Only v0.1.79 behavior has real OPPO evidence so far; do not mark Phase 1 accepted or claim any new device performance. Next engineering task: Room v1 schema export and Phase 2 normalized opt-in metadata contracts, without adding HTTP yet.


## 2026-11-15 — Phase 2 database-safety foundation started
After publishing v0.1.91, began a focused schema-only update: Room/KSP exports version1 through an incremental-build-aware Gradle argument provider; CI validates the schema is the expected single `indexed_media` entity and retains its JSON for review. No database version/entity/runtime behavior changed, and no network functionality was added. CI and schema artifact are pending. Next: inspect generated JSON from Actions, commit that exact baseline, then add the offline normalized metadata/opt-in contract tests before an HTTP client. Real OPPO preview acceptance/FPS remain unverified.


## 2026-11-15 — Room v1 snapshot verified and preserved

- Main schema-export commit 1e4e63a initially hit a transient Gradle plugin-resolution failure before build/tests. The identical pinned plugin passed CI #91; retrying only failed jobs as CI #92 attempt 2 then passed Android 15 and verification gates. Android XML confirms 15 tests with 0 failures/errors/skips; signed APK, privacy/identity and permanent certificate verification also passed. No Release publication from this schema task.
- Inspected Actions artifact `Player-Room-Schema-1e4e63a473bb20f90119412acb1ed1a69f3fbab9`; committed its exact generated v1 JSON at `app/schemas/com.batmancpu.player.ui.library.PlayerLibraryDatabase/1.json`. It declares one `indexed_media` table, ten fields and the composite `treeUri/documentId` key; SHA-256 `820f2e814c9fcc3780be7c4bf6a1cbcb2498d52d1f92a0439b58aef11c9d6d04`. No user data or runtime change.
- Next: check the committed schema through CI, then add offline normalized title/year/type query and default-off opt-in tests. No HTTP/client/credential/permission addition in this slice. User's v0.1.79 OPPO evidence stands; v0.1.91 preview, full Phase 1 acceptance and all performance targets remain unverified.


## 2026-11-15 — Implement credential-free, default-off metadata query terms

- Following the preserved Room v1 baseline and green CI #93, added a pure query-term contract derived only from recognized movie/show parsing. It holds normalized title, optional in-range year and typed media kind. Consent defaults off; series include only the series title. No filename, SAF URI/document identity, season/episode data or media bytes fit the model.
- The builder rejects path/URI-like and file-suffix inputs, controls, blank/over-120-code-point values; it preserves Unicode NFC and omits invalid years. Seven JVM regression cases added. No HTTP client, API key, new dependency, permission, persistent user setting or metadata request is included. CI pending.
- Checked official TMDB movie/TV search references and FAQ: separate endpoint/year parameters; adult content defaults false; API use requires TMDB attribution, approved logo and the stated non-endorsement notice in About/Credits. No TMDB data use yet.
- Next: verify CI, then design secure user-managed credentials and exact API/image host controls before any network code. Phase 1 remains pending OPPO acceptance; v0.1.91 preview/performance is not handset-verified.


## 2026-11-15 — Metadata query contract verified

- CI #94 / 43731972463 passed after the `TmdbSearchTerms` implementation. Android 15 XML shows 15 tests, zero failures/errors/skips; JVM `:app:testDebugUnitTest` passed, including all seven new consent/normalization/privacy cases. Schema validation, signed APK assembly, package/manifest privacy and permanent certificate gates passed.
- Signed artifact `Player-release-v94-935601313171e1f43bb6632bb693787b1f84720f` is CI-only. No GitHub Release, network permission, HTTP/API integration, credential, persistent opt-in setting or migration was added.
- Next: review safe persistence for explicit opt-in and a user-managed encrypted TMDB credential, plus a strict API/image host allowlist. Keep external requests disabled until those controls are implemented and tested. No OPPO preview acceptance or performance evidence.


## 2026-11-15 — Started safe local manual-match persistence

- With Room v1 JSON now captured and CI #94 green, the next task is a separate `manual_tmdb_matches` table keyed by selected SAF tree/document, storing a provider ID/type and local confirmation timestamp. It is explicitly separate from `indexed_media`; v1 file data remains unchanged.
- Plan includes explicit tested Room v1→v2 migration, CI schema validator update, resume-safe cleanup after completed scans/tree switches/forgetting, and no cascading FK because `indexed_media` uses `INSERT OR REPLACE`. No network/client/permission or user matching UI is part of this migration slice.
- Official Android Room migration guidance and `MigrationTestHelper` were reviewed. Source/build/test changes are on main; CI/schema v2 artifact pending. Next retrieve and review exact generated v2 JSON before preserving it. Phase 1 OPPO acceptance/performance remain pending.


## 2026-11-15 — Room migration test failure, correction, and privacy research

- Main commit 76330c96 introduced the Room v1→v2 manual TMDB-match table and explicit production migration. CI #95 / 43734224640 exposed that the new `MigrationTestHelper` case crashes in `SchemaBundle.deserialize` with `AbstractMethodError` for `GeneratedSerializer.typeParametersSerializers()`, before the migration executes. The runner reported 13/17 tests completed and this as the one failure; other migration/schema/signing gates were skipped because instrumentation is a prerequisite.
- Corrected the Android test to build a genuine v1 SQLite database from the exact committed v1 Room JSON asset and open it with the production Room migration. The test-only helper dependency was removed. CI #96 must verify preserved data, v2 DAO operations, schema generation, build/privacy and permanent signing. No release was published.
- Researched official TMDB authentication and Android cryptography: TMDB supports the user's API Read Access Token in an Authorization Bearer header; Android recommends AES/GCM, with Android Keystore providing protected key use. This is a future storage design, not implemented networking or credential collection.
- Researched Android backup docs: some Android 12+ OEMs may still allow device-to-device app-data transfer when allowBackup=false. Add explicit extraction/legacy transfer exclusions before persisting user credentials.
- CI #96 / 43735914768 completed: Android 15 XML has 17 tests, 0 failures/errors/skips. The replacement migration test preserves a v1 row and exercises the new DAO. Verify job failed at schema validation because `:app:kspDebugKotlin` was `FROM-CACHE` but the schema JSON side effect was absent; downstream signed privacy/certificate steps were skipped. H-021 is resolved and H-022 tracks schema export.
- CI #97 / 43737778787 completed successfully. Android 15 XML reports 17 tests, 0 failures/errors/skips, including the production v1→v2 migration and manual-match DAO operations. Forced KSP export recreated v1/v2 JSON and schema validation passed; v1 is byte-identical to the prior snapshot, and exact v2 JSON was reviewed and committed. Unit/build, signed APK, production manifest privacy/identity and permanent-certificate gates also passed. VersionCode 97 remains a CI artifact only; no GitHub Release, OPPO acceptance or performance claim.
- Next: harden Android backup rules against cloud/D2D restore (legacy Android 11 and older plus Android 12+ extraction modes), verify packaged configuration, then implement user-managed encrypted credentials and persistent opt-in/destination controls before any HTTP. Phone acceptance/performance remain pending.


## 2026-11-15 — Explicit Android backup exclusion work

- Resumed from live main `655dd19209c7a5166146398fa1a488bd4beac348`; CI #98 passed, v0.1.91 remains the latest signed Release, and no PR/other branch is open. Implemented backup hardening as `20a3bceb2fac31cf381bcb265a4424e35cf3fe8f`.
- Reviewed Android's current Auto Backup docs. Some Android 12+ OEMs can allow D2D transfer despite `allowBackup=false`; an omitted transfer-mode rule defaults to including all app data. Added explicit legacy and Android 12+ cloud/device-transfer exclusions for all app-data domains.
- Added source XML/manifest tests and hardened the compiled-APK verifier. Focused local Python test suite passed 7/7. CI #99 / 43740997631 passed 17/17 Android 15 tests, complete Python suite, build/schema/compiled manifest privacy, APK signature and permanent certificate. VersionCode 99 signed artifact SHA-256 `29f3945c4c8aa5e1501e90a3f05ad5de7685d7acc543821bb3fc74e57f9296fb` is CI-only; no APK Release or phone acceptance is inferred.
- Android 16 QPR2 cross-platform transfer to iOS requires actual target-app bundle/team/content identifiers; there is no iOS Player app, so identifiers are not fabricated and that mode is not claimed as excluded.
- Next: continue independent privacy work on credential-free opt-in/destination-policy tests; keep HTTP and credential storage gated. OPPO behavior/performance remain unverified; no new Release from this config-only slice.


## 2026-11-21 — One complete-app test APK
The user clarified that they want the whole app built before receiving an installable test APK. Continue all six engineering phases and CI autonomously; do not ask for phone checks or publish APKs after each step. Updated CI to withhold intermediate debug artifacts and only sign/upload a Release candidate for an explicit candidate request. The single final candidate must preserve the permanent signing identity and include a complete OPPO checklist.

## 2026-11-21 — Continue without per-step APKs
The user reiterated that an APK should not be produced after every step. Keep implementing and validating the integrated app; prepare one signed APK when the full experience is ready. The Room v3 offline metadata-cache foundation is the current development slice, with automated migration/cache/schema checks and no device acceptance claim.


## 2026-11-21 — Room v3 foundation verified
CI #102 passed: Android 15 tests 20/20, including the production v1-to-v3 migration and offline metadata cache cases; unit/build and exported schema validators also passed. The exact generated v3 schema is committed. Release signing/publication were skipped. Development continues toward one complete app APK, with OPPO acceptance/performance still pending actual device evidence.


## 2026-11-21 — Remove a folder without deleting files
The user reported that the app did not offer a way to remove its selected folder. Added a confirmed remove-from-Player action that deletes only Player's index/cache and persisted SAF grant. The dialog states that the original videos/subtitles remain untouched; a retry action handles cleanup failures. CI #104 passed; the operation also clears app-private resume state, and grant cleanup now survives lifecycle cancellation. CI #105 is checking the confirm/cancel UI and resume cleanup. This will be included in the one final phone checklist.


## 2026-11-21 continuation — defer the installable APK until integration is ready
The user clarified that they do not want an APK at each step; continue the full app and provide one integrated APK to test. CI #105 reported three synthetic accessibility label lookups timing out in existing UI coverage plus the new remove-folder flow, while storage/playback/schema checks passed. Added a bounded active-window accessibility snapshot for CI #106. Next: diagnose the CI tree and fix the actual mismatch. No installable APK or Release was created; real OPPO evidence remains pending.


CI #106 / 44891844084 passed after the prior run’s three UI accessibility timeouts failed to reproduce: Android 15 instrumentation 22/22 and the unit/build/schema/privacy gates passed. The active-window diagnostic was retained; no product UI change or installable APK was made. Next engineering task: integrate the explicit opt-in TMDB search, manual match confirmation and offline cached presentation, while keeping all network actions user-triggered.


## 2026-11-21 — Secure metadata settings foundation
Added a Library Manage entry for metadata/connection settings using a user-owned token stored with Android Keystore AES-GCM in no-backup app-private storage. Consent defaults off, tampered/lost credentials fail closed, and clearing completes even during lifecycle cancellation. No network permission/request or installable APK was added. CI pending. Next: explicit user-initiated matching with approved attribution, bounded transport and offline cache.


## 2026-11-21 — Encrypted TMDB connection settings verified
Commit 7501006 added Library Manage → Metadata and connections, encrypted user-provided TMDB Read Access Token storage (AES-GCM/Android Keystore, app-private no-backup path), explicit default-off consent and clear/disable behavior. CI #108 / 44893247270 passed Android 15 30/30 plus unit/build/schema/privacy; only internal test/schema artifacts were produced, no user APK/Release. Current settings explicitly state they do not start a lookup yet. TMDB official attribution requirements were rechecked; next is the manual match flow and About/Credits logo/notice before any network request.


## 2026-11-21 — TMDB attribution screen integrated
Added Player's About/Credits route, the official approved TMDB logo converted at its original aspect ratio, and the exact required non-endorsement notice. The logo is visually secondary to Player; visiting TMDB is a manual link. Synthetic Android UI coverage added. No TMDB data is requested and no INTERNET permission or installable APK was added. CI #110 pending; next is manual search/matching with the privacy-limited request contract.


Credits screen follow-up: source review caught and corrected a Kotlin quoting typo in the button callback. CI #110 is for the preceding commit; CI #111 must verify the corrected source and new UI assertions. No APK/Release was made.


CI #110 failed before tests at Kotlin compile: an escaped quote in the Credits callback and an incorrect verticalScroll import. The callback fix is on main and the import is now corrected; CI #111/#112 verify the changes. No installable APK/Release was produced.


## 2026-11-21 — Bounded TMDB client groundwork

Added the fixed HTTPS API policy/client and synthetic tests for safe normalized search, bounded responses, explicit consent/credential checks, cancellation and redirect rejection. The UI still cannot dispatch lookups and INTERNET permission is still absent. No installable APK or Release was produced, following the user's preference to receive one integrated build when ready. CI #113 pending; next integrate manual matching and offline cache presentation before enabling network permission.


## 2026-11-21 — Credits test viewport fix

CI #112 found that the synthetic UI test attempted to locate the Credits action below the initial viewport without scrolling. Added a scroll-to-visible helper to the test and retained the actual tap and attribution assertions. No app control or network policy change; no APK/Release. CI #113 is running; follow with the broader explicit manual metadata flow.


## 2026-11-21 — Make Credits immediately visible

CI #113 showed that the synthetic Android accessibility root did not expose a scroll-forward action for the settings content, so a test-only scroll helper could not reveal the offscreen Credits link. Moved About and credits under the settings intro and returned the test to a direct tap. This improves discoverability and verifies the actual route. No APK/Release; follow-up CI pending.


## 2026-11-21 — Manual TMDB matching integration

After green CI #115 for the bounded transport and Credits route, integrated explicit search from title details, selection of one provider candidate and separate confirmation into Room. Controller verifies the currently selected SAF tree/title and current credential consent; cached provider data is available offline and a manual unmatch action is included. Search is never triggered by scan, startup, browse or playback. Manifest now includes the narrow install-time INTERNET permission for this user-opt-in stage; no broad storage permission, shared API key, backend or source-media write is added. Added synthetic Android controller/UI tests and updated manifest/privacy gates. No signed/user-installable APK or Release was produced. Current CI pending; next is bounded artwork cache/display and offline/accessibility verification.


## 2026-11-21 — Fix metadata test compile error

CI #116 compiled production code, then failed compiling the new Android controller test because it referenced OfflineMetadataCache without importing it. Added the missing import; no app behavior, permission or APK changed. Follow-up CI still needs to verify instrumentation and manifest privacy checks.


## 2026-11-21 — Keep playback visible and test manual metadata scrolling

CI #117 found the manifest test still disallowed the narrow INTERNET permission now used by opt-in TMDB, and metadata UI placement pushed Play video offscreen. The manual result test also needed to scroll to the candidate. Updated the exact permission allowlist assertion, placed metadata below playback controls, and added a small synthetic swipe helper. No APK/Release. Follow-up CI pending.


## 2026-11-21 — APK cadence
User explicitly asked to complete the app before receiving an APK rather than produce an installable build at every step. Continue small CI-verified main commits and withhold user-installable APKs/releases until one integrated phone-test build is ready. Added confirmed artwork cache/display slice; test pending. Target performance remains unmeasured.


## 2026-11-21 — artwork verification and grid continuation
User asked to wait for one complete APK, not milestone downloads. Artwork cache was added after manual confirmation and local poster display passed CI #121 on retry. Initial UI test failure was a transient Pixel Launcher ANR; run attempt 2 passed both Android 15 and build/schema/privacy jobs. Follow-up adds lazy cached artwork to catalogue cards without networking; no installable APK or Release. OPPO acceptance/performance still unmeasured.


## 2026-11-21 — lazy offline posters and reference review
CI #122 passed Android 15 UI/screenshots, JVM/build, Room-schema and privacy checks for grid poster rendering. User requested one complete APK at the end, so no installable build was published. Original FCZenith repository URL now redirects to Batmancpu/brrMusic; it and rezapranata089-bit/Zenith use GPL-3.0. We are using the user's reference for visual research only, no code/assets copied. Added tests for offline cached poster and disabled-settings behavior; pending CI.


## 2026-11-21 — bounded Compose test waits
CI #123 had a transient first-run Compose UI timeout at waitForIdleSync; the identical second attempt passed the entire Android 15 suite plus build/schema/privacy. The poster offline test passed both attempts. Removed unbounded idling in UI instrumentation in favor of deadline polling and fixed stale copy saying artwork was disabled. No APK/Release; CI for helper/copy fix pending.


## 2026-11-21 — one integrated APK request
User clarified: do not provide APKs after every small step; finish the whole integrated app first, then provide one APK for testing. Continued Phase 4/5 integration with Media3 embedded audio/subtitle track selectors. No user-installable APK produced. CI #124 passed the preceding bounded UI wait fix; selector commit awaits CI. Next implement sidecar subtitle association and delay controls; later complete Glass/accessibility/performance and build one signed candidate.


## 2026-11-21 — selector source correction
The assistant audited commit 9200aaeed66c08eb30f29b27d9d8713f8afe5c67 and found its notes said audio/subtitle selectors were implemented, but the source tree contained no selector code. CI #125 therefore tested the previous player. This is being corrected with actual Media3 selector controls, localized labels and a synthetic audio-selector integration test. No user APK produced. Next: verify exact blobs and full CI, then local sidecar subtitles and delay.


## 2026-11-21 — Phase 5 sidecar foundation
CI #126 / 44906299456 passed Android 15 selector testing and all unit/build/schema/privacy gates. Work continues on local sidecar subtitles: scanner now captures the opaque parent document ID and a pure matcher limits candidates to supported subtitle files in that exact directory, including bounded language/forced suffix matching. New tests check no sibling-folder bleed and no opaque ID/path guessing. Pending CI; no persistence or playback attachment until Room v4 is safely migrated. No APK produced for this step.


## 2026-11-21 — Room v4 sidecar identity
CI #129 / 44908615223 passed the matcher regression and full schema/build/privacy gates. New work persistently stores the immediate SAF parent document ID in Room v4 with a default-empty additive migration; includes v1→v4 migration and offline round-trip tests. CI pending. Sidecars are not yet attached to the player, and no user APK is produced each step.


## 2026-11-21 — Room v4 migration green
CI #130 / 44909463881 passed v1→v4 Android migration, offline parent-ID round-trip, unit/build/schema/privacy. Added the exact generated v4 schema snapshot from artifact 14709327372; historical schemas remain preserved. Next: local same-parent sidecar attachment and playback tests. No user APK.

## 2026-11-21 — Glass dock assertion verified
- Corrected accessibility parent-chain check passed in CI #136 / 44913968127; all 41 Android 15 tests, unit/build, Room v1-v4 schema and privacy gates succeeded.
- No signed APK/Release was created; latest installable remains v0.1.91 per the one-integrated-APK request.
- Continue the integrated product; actual OPPO visual/performance acceptance is pending.


## 2026-11-21 — Player immersive control
- User reiterated that they want one APK after the whole app is assembled, not per-step builds.
- Added a reversible player action for immersive system-bar hiding, reset per media item, and an Android UI test for enter/exit accessible labels. System bars restore on lifecycle disposal.
- CI #138 / 44915530791 passed 42/42 Android 15 instrumentation tests plus unit/build/schema/privacy gates. Signing/publication were skipped; no installable APK. Actual OPPO behavior and all other integration/performance checks remain pending.


## 2026-11-21 — Player overlay auto-hide
- To improve the cinematic local playback view, the title/track toolbar now auto-hides together with Media3 controls and returns when the video is tapped. CI's synthetic video is ten seconds; an Android test covers hide, restore and accessible full-screen action.
- CI pending; no installable APK. Continue to one final integrated build.


## 2026-11-21 — Media3 visibility listener compile correction
- CI #140 failed to compile because the listener lambda matched both PlayerView and PlayerControlView overloads. Explicitly typed the PlayerView callback; rerun pending. No installable APK.


## 2026-11-21 — Playback test activity typing
- CI #141 app compilation passed after explicit Media3 listener typing. Android-test compilation found the test used generic Activity; it is now explicitly MainActivity so Compose/lifecycle APIs resolve. Rerun pending; no APK.


## 2026-11-21 — Auto-hide exit-control timing
- CI #142 passed 42/43 tests. Auto-hide, tap restore and fullscreen entry worked; the exit label timed out before assertion. Full-screen action now calls `showController()` to restart the auto-hide timer. Rerun pending; no APK.


## 2026-11-21 — Exit action reveal regression
- CI #143 again timed out the exit-label assertion after fullscreen entry; transport/title auto-hide and tap restore worked. Updated the test to tap video to reveal controls before checking the exit action, and added an explicit localized accessibility description. Rerun pending; no APK.


## 2026-11-21 — Playback chrome verified
- CI #144 / 44920009659 passed 43/43 Android 15 tests. Synthetic playback verifies title/track overlay auto-hide, video tap reveal, and accessible full-screen action; full JVM/build/schema/privacy gates passed.
- No signed APK/Release. Continue integrated app work; latest user installable remains v0.1.91.


## 2026-11-21 — Player overlay test race
- CI #145 / 44920952692 had one failing test out of 43. The test's conditional tap branch skipped the tap when the exit label was already visible, then it waited longer than the 2.5-second hide timeout and misreported the correct auto-hide behavior.
- The test now waits for controls to hide before tapping video and requiring the exit action to return. Product source unchanged. CI rerun pending; no APK.
- Keep one integrated APK for broad phone testing; current release remains v0.1.91.


## 2026-11-21 — Follow-up CI #146
- The revised chrome test was still too strict: in the test host, it could not rely on a second auto-hide timeout after the fullscreen callback. It now checks the exit action immediately with controls visible; separate UI test covers reversible accessible labels.
- CI also had one metadata UI test unable to find its synthetic detail sheet while the active window showed app content. Treat as an open test isolation/emulator issue until a rerun confirms it.
- 41/43 tests passed; no APK. Subtitle zoom separation is next after CI stabilizes.


## 2026-11-21 — Separate subtitle viewport and video resize modes
- The user wants captions/lyrics independent from movie zoom. Review of the pinned Media3 1.11.1 layout showed its SubtitleView was nested inside the resize-managed content frame, so merely switching engines was unnecessary but the current geometry needed correction.
- Added app's Apache-2.0 attributed layout adaptation with SubtitleView as a sibling overlay and accessible Fit/Fill/Zoom controls. Added synthetic UI and Android hierarchy tests. No VLC dependency.
- Current CI pending; no APK. Revisit upstream layout when Media3 is upgraded.


## 2026-11-21 — Fullscreen overlay test isolation
- Repeated Android 15 CI runs showed the accessibility tree for the Compose header could change during Media3 controller visibility callbacks, even after its button activated successfully. CI #147 passed 42/43; the only remaining error was a timing-sensitive exit-label lookup. The dedicated fullscreen composable test checks both accessible labels and reversible state, so the player integration now stops after proving action activation changes fullscreen state. It retains auto-hide and tap-restore coverage.
- The unrelated metadata fixture failure from #146 did not recur in #147. CI #148 tests subtitle-zoom implementation; no APK.


## 2026-11-21 — Subtitle zoom CI follow-up
- CI #148 / 44923450336 compiled the new player layout and ran 45 tests. The new subtitle sibling assertion and Fit/Fill/Zoom cycling passed; one auto-hide integration timed out. Increased the CI-generated video fixture to 30 seconds to avoid playback ending during emulator setup and restored buffering/error placeholders in the adapted Media3 layout.
- CI #149 on the state assertion correction is running; next full run pending. No APK.


## 2026-11-21 — Playback startup race in auto-hide test
- CI #149 passed all 45 Android tests; #150 passed 44/45, failing only auto-hide while the engine was not yet in confirmed active playback. A 30-second fixture alone did not remove the startup race.
- Added an optional state callback and changed the test to await Media3 isPlaying before checking auto-hide. Product UI remains unchanged; no APK.


## 2026-11-21 — Season-grouped series sheet
- User requested a polished cinematic catalogue. Series details now show localized season headers and concise Sxx · Exx episode rows rather than release filenames, using the local parser only.
- A synthetic Android interaction test verifies out-of-order season grouping and that tapping S02 · E01 plays its exact indexed document. CI pending. No APK.


## 2026-11-21 — Playback chrome behavior fix
- CI #151 confirmed the player header remained visible even after a real `isPlaying=true` callback. This was a product issue, not the earlier synthetic startup race.
- Added an explicit 2.5-second Compose timeout synchronized with Media3. It hides the controller and header while playing; pausing preserves controls; revealing them restarts the timeout. CI pending; no APK.


## 2026-11-21 — Timer interaction behavior
- CI #152 passed all 46 Android 15 tests, including new season grouping and subtitle/zoom cases.
- The Compose playback chrome timeout now restarts after seeks, track changes, resize selection and fullscreen action; pause holds controls open. CI #153 verifies the hide behavior, and the interaction refinement is queued.


## 2026-11-21 — VLC engine evaluation
- The user suggested VLC for broad codec support. Official docs show Media3 covers common containers but relies on device decoders; official VideoLAN docs describe LibVLC's broader engine and LGPLv2 engine license (VLC app license differs).
- DEC-021 keeps Media3 primary pending real local corpus evidence. A LibVLC comparison must measure app size/ABI, license notices, decoder stability, subtitles, memory, thermal and battery; no external media route may be enabled. No VLC dependency added.


## 2026-11-21 — Cinematic catalogue shelves
- The default offline library now separates movies and TV shows into horizontal poster shelves, while filters/search retain the dense grid. Cards use the same cached-only artwork and indexed playback identity.
- CI pending; no APK.


## 2026-11-21 — Synthetic Compose test isolation
- CI #155 had two UI failures: the selected season-2 episode was not brought into view before click, and a metadata test occasionally saw production MainActivity content instead of the synthetic test screen. The season test now scrolls the exact episode node into view, and synthetic UI tests use an empty debug-only host activity so app startup cannot overwrite their content.
- This is test-only; release APK source and user data behavior are unchanged. Verification is pending the next Android CI run. The user has asked to receive a single APK after integrated readiness; no milestone APK was published.


## 2026-11-21 — Follow-up for CI #157 compile failure
- CI #157 found one missed `MainActivity` reference in the fullscreen test when synthetic screens were moved to the debug-only host. Corrected the Intent target to `PreviewTestActivity` and recorded H-027.
- This build failed before running tests. CI #158 is required before further app changes.


## 2026-11-21 — User sets visible work batches and requests current APK
- User wants no more than five substantial published checkpoints and continuous work between them, without APK-install waits after each. Approximate ranges were shared for four batches; they are planning estimates, not guarantees.
- User also explicitly asked for an APK now, then continued development. This supersedes the earlier wait-until-final-only APK timing for this request, while preserving the permanent application ID/signing key and higher versionCode. Package only after the current source passes CI.
- Began batch 1: refreshed README and added original generated concept artwork plus labelled synthetic Android 15 CI screenshots. No claim that these concept/CI images represent an OPPO device or finished production Glass.


## 2026-11-21 — CI #158 fixture regression diagnosis and correction
- CI #158 passed Kotlin compilation but 6/46 Android tests failed. I traced five playback/SAF failures to my test-host change overwriting the pre-existing debug manifest entry for SyntheticSafProvider; restored both debug-only entries.
- The season test's scroll gestures could dismiss the details sheet, leaving the underlying library in the active window. Changed test interaction to accessibility scroll actions on the smallest nested container.
- CI #159 was already running the broken intermediate source; CI #160 is required for verification. The APK remains withheld until a full green source gate.


## 2026-11-21 — User requests signed APK now and continuous batched work
- User wants up to five substantial published batches, no pause for a phone install/check after each, and specifically requested an APK now before continuing. We are using four visible batches with rough planning estimates. Batch 1 is the README and visual identity.
- Queued a higher-version signed checkpoint using the existing permanent release key/workflow. Full Android tests and signing/privacy checks must pass before the release can publish. Development continues after that release; it is not represented as the final premium app.
- Next: inspect CI #160 for the restored synthetic SAF provider and safe scroll correction, then the new release workflow. Continue Batch 2 without waiting for the user to install the checkpoint.


## 2026-11-21 — CI #160 narrows UI test correction
- The restored debug provider fixed the playback and SAF failures. CI #160 left two UI failures because nested details sheets exposed no accessibility scroll action; snapshots showed the sheet was still present.
- Test helper now falls back to an upward gesture starting from the bottom-most visible text node, rather than fixed screen coordinates. The queued #161 release checkpoint contains the older helper, so it is not valid as release evidence; CI #162 must pass before a replacement release trigger.


## 2026-11-21 — Refactor detail-sheet scroll after CI #162
- The attempted test gesture fallback still dismissed the modal. The source's nested vertical scroll column and episode LazyColumn were competing with ModalBottomSheet's drag handling.
- Refactored the sheet to one LazyColumn containing title/year, movie action or lazy season/episode rows, and metadata card. This fixes scroll ownership rather than adding more coordinate-specific test behavior.
- CI #163 must verify the behavior. No signed APK has been published from the failed #158–#162 runs.


## 2026-11-21 — Fix a stale closure in the detail-sheet refactor
- Review after `0f8b514` caught old outer closing braces left inside the new metadata item. They would prevent compilation.
- Removed the duplicate closures before treating the scroll refactor as verified. CI #164 must compile and run the tests; no APK/release is considered until then.

## 2026-11-21 — User asked for continuous completion and visible work batches
- User clarified that CI failures are ours to fix; do not pause for routine phone checks between implementation batches. Requested a signed APK checkpoint now, then continued work toward the premium local-first app and final performance/size/efficiency pass.
- Current issue: CI #164 had 45/46 tests pass; manual metadata search could not scroll the long details sheet. Added sheet scroll/dismiss fix with Close control; verification pending. No Reno10 measurements may be claimed without actual device evidence.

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

## 2026-11-21 — User authorized signed checkpoint and continuous batches
- User asked to produce a signed APK now, continue implementation without waiting for interim phone install checks, and stop only after the complete app and final efficiency/size/performance pass.
- CI #173 passed 46/46 Android 15 instrumentation plus unit/schema/privacy/identity checks on `7cbff28881332f7da8de418b8b348166885ff857`. First signed checkpoint release workflow is being triggered. README and visual identity batch is complete. Remaining work includes polished Glass Lab/navigation, production player format/subtitle reliability, accessibility, measured performance and final release readiness. Reno10 hardware claims remain unverified until actual device data exists.

## 2026-11-21 — Glass Lab usability work
- User reported the Glass Lab opened in a broken-looking state and the dock floated awkwardly. Screenshot review confirmed the dock covered demo copy; the screen lacked a visible back action. Added a Back to library control, transparent description of preview-only tabs, lower fade and additional scrolling room. CI pending; keep user-visible Glass in a lab until it is polished and measured.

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

## 2026-11-21 — Completed playback checkpoint reset
The playback layer now clears its resume position on natural completion and makes the controls visible again. A synthetic local-media instrumentation test checks the zero/paused checkpoint. Automated CI is pending. This is a playback behavior correction only; no device performance or acceptance is inferred.

## 2026-11-21 — Resume checkpoint timer regression coverage
After discovering that the periodic checkpoint may run after the end event, all save paths normalize an ended player to position zero and false play intent. The synthetic Android test waits over one timer interval and verifies the zero checkpoint persists. CI pending.

## 2026-11-21 — Completion test fixture timing
CI #180's 30-second synthetic video made the new 20-second natural-end wait time out. The test now seeks to 29 seconds before playback, then checks end state and a later timer save. CI pending.

## 2026-11-21 — Completed playback checkpoint verified
The corrected near-end synthetic fixture passed in CI #182 / 44949435610. All 48 Android 15 instrumentation tests, unit tests, app build and Room schema v1-v4 verification passed. Earlier #180/#181 attempts timed out against the 30-second fixture; #181 also had a Pixel Launcher ANR. No signed artifact was produced by this normal push.

## 2026-11-21 — Home, Movies, Shows and Search destinations
- Started the production navigation batch. The library bottom bar now switches real catalogue state: Home shelves, movie-only results, series-only results and focused local search. Search results remain on-device.
- Added UI instrumentation for the destination state and behavior; CI pending. The solid nav is a functional foundation, with bounded Glass still reserved for the later Glass phase.

## 2026-11-21 — Navigation accessibility test lookup
CI #184's only failure was a test helper choosing a duplicate static Movies heading while checking the selected tab. The movie filter assertion passed. The helper now searches all label matches and their ancestors; await the rerun.


## 2026-11-21 — Navigation accessibility follow-up
- CI #185 ran all 49 Android 15 instrumentation tests; the only failure was the new selected destination assertion. Catalogue screenshot shows correct bottom navigation and Home selection. Movies filtering had passed before the failed check.
- Added explicit selected-state descriptions to each production navigation destination and adjusted the test to inspect these accessible descriptions. CI pending; continue toward the integrated app release rather than emitting intermediate APKs.


## 2026-11-21 — Accessible playback speed selector
- Corrected the library navigation selected-state accessibility issue with explicit state descriptions; CI pending.
- Added an in-player speed menu using Media3 playback parameters, with common rates from 0.75× to 2× and Android UI interaction coverage. The single integrated APK remains deferred until the requested efficiency review.


## 2026-11-21 — Navigation and playback-speed CI result
- CI #203 passed all 50 Android 15 instrumentation tests, unit/build and Room v1-v4 schema checks. The current tree includes explicit tab-selection accessibility state and a local Media3 playback-speed selector.
- Release signing/privacy gates were skipped for this normal commit; no intermediate APK was generated. Continue the Glass/player batches until the integrated app and efficiency review are ready.


## 2026-11-21 — Production library Glass dock starts
- After CI #203 passed (50/50 Android 15 tests and unit/build/schema checks), integrated the existing bounded Haze navigation material into the real library. Manage includes a persistent local Glass toggle; off mode removes Haze source capture and uses the solid fallback. The bar keeps the four real local catalogue destinations.
- Added synthetic activity-recreation coverage. This change awaits CI; no handset performance claim or APK. User’s Glass Lab report remains a placement/experience item to verify from the new capture and later OPPO use.


## 2026-11-21 — Glass settings compile correction
- CI #205 caught a missing `contentDescription` import for the new Liquid Glass settings switch. Fixed the import; instrumentation did not start. Full CI for the corrected production dock is pending. No APK.


## 2026-11-21 — Production Glass CI regression follow-up
User asked to continue the integrated app through completion and the final efficiency review without pauses for intermediate installs. CI #206 reported three defects after production Glass was added: dock selection wasn't detected by accessibility, the switch state wasn't explicit, and the added row displaced folder actions. The focused fix adds selected semantics and localized On/Off announcements, moves the appearance setting after existing Manage actions, and makes tests scroll to it. Android CI is the verification gate; no APK is produced per step. Continue implementation after the test passes.


## 2026-11-21 — CI #207 accessibility follow-up
CI #207 compiled the code and ran 51 Android 15 tests; two assertions failed. The Manage-sheet scrollable column did not appear as an accessibility scroll action, and selected tab state was still not associated with its item label. Added a safe gesture fallback to the synthetic test, explicit merged descriptions for tab labels and richer test diagnostics. Run #208 is pending. Continue implementation after resolving the regression; no APK at this step.


## 2026-11-21 — CI #208 compile correction and portrait offline artwork
CI #208 failed before instrumentation because `stringResource` was called inside a non-composable semantics lambda. The dock now resolves the label in composable scope. The offline artwork card is also being adjusted to a portrait 2:3 poster with an original title initial and an accessible description; its bounds are covered by an Android UI assertion. CI #209 is pending. No APK is produced during this integrated work.


## 2026-11-21 — CI #209 localized poster label compile correction
CI #209 stopped before Android tests because the new poster accessibility description resolved a string resource inside a non-composable semantics lambda. The value now resolves in LocalTitleCard composable scope. CI #208 had the same issue for the dock label; that is also corrected. The next run verifies both plus the portrait artwork test. No APK yet.


## 2026-11-21 — CI #210 failures and integrated detail/accessibility correction
- CI #210 compiled and ran 51 Android 15 tests, with 46 passing and five new UI assertions failing. Failures involved Switch state surfaced differently by Android, dock selected state, poster art hiding clickable catalogue titles, and scrolling a details-sheet action into safe bounds. Offline library, player decode/resume, SAF, Room and metadata-security tests passed. Artifact screenshots and test reports were inspected.
- The current correction makes title posters decorative (so card titles remain screen-reader labels), exposes dock tabs through explicit semantics including selected state/click, announces Glass switch state and checks native `isChecked`, and adds an in-modal gesture fallback with accessibility bounds diagnostics. The detail screen gains a wide original gradient hero and uses optional cached TMDB backdrops. A backdrop can only be fetched after the already separate user confirmation; opening details remains offline.
- Android CI #211 has not yet verified this source. Local `git diff --check` and Android resource XML parse pass; there is no Android SDK in this workspace. No APK or actual OPPO evidence. Next: commit with the context update, inspect CI #211, continue integrated player/subtitle/Glass work and defer the single signed APK until final efficiency analysis.


## 2026-11-21 — CI #211 narrows Android accessibility issue
- CI #211 / 44959819745 compiled and ran 51 Android 15 cases: 47 passed and four UI checks failed. Production dock selected semantics and series-details navigation pass. Android omitted card title labels after clear semantics on the decorative initial; the metadata route therefore could not open its card. The Switch `isChecked` node flag was false despite the default-enabled preference.
- The follow-up gives each clickable poster card an explicit localized title/type/year description and switches UI automation to that accessible card. Glass exposes explicit Role.Switch/ToggleableState semantics and a localized On/Off announcement; tests check the Android checked flag and saved preference across recreation. CI #212 must validate the source and full modal route.
- No APK or handset evidence. Next: commit with updated context, inspect CI #212/screenshots, then continue player/subtitle and final efficiency work.


## 2026-11-21 — CI #212 import correction
- CI #212 / 44960830044 stopped before Android tests at `LocalLibraryScreen.kt:576`: the explicit `Role.Switch` semantics assignment was missing the Compose `role` extension import. This is a compile-only error; no UI or privacy behavior was evaluated and no APK/artifact was produced.
- Added the extension import and clarified the accessibility semantics comment. Next: commit with updated docs and inspect CI #213 for compilation, 51 Android 15 tests, screenshots and privacy/schema gates. Continue integrated player work after this gate.


## 2026-11-21 — CI #213 UI semantics and modal follow-up
- CI #213 compiled and ran 51 Android 15 instrumentation tests: 47 passed, 4 UI checks failed. Explicit card labels now appear and series detail works. The Switch remained a generic unchecked node; dock labels as contentDescriptions weren't recognized by a test helper; selected semantics were asserted before recomposition; and the metadata confirm button was visible in safe bounds but rejected by the generic scroll fallback.
- Current correction uses a clear Switch semantics node including role/state/accessibility click, searches either exact text or contentDescription, waits for navigation state settlement and asserts safe on-screen bounds before clicking the final confirmation. CI #214 must verify; no APK or actual-phone evidence.
- Next: commit with updated repo context, inspect CI #214 and screenshots, then continue player/subtitle/Glass, Macrobenchmark and the final efficiency review.
## 2026-11-21 — CI #214 green; custom Compose transport started
- CI run ID 44961886974 for `4aa127595ec164dbfdd9ba71d2a2e08169ca27eb` completed successfully: 51 Android 15 tests passed; unit/build/schema/privacy gates passed, release steps skipped. Inspected emulator Details and Glass On captures. No handset validation.
- Implemented Compose-owned local player transport (play/pause, ±10-second seek, accessible seek slider and timestamps), disabled duplicate PlayerView controller, and prevent auto-hide while scrubbing. Added localized control strings and instrumentation assertions/time formatting regression. Local diff whitespace check passes; Android CI is pending.
- User wants no per-step APK and one integrated signed test APK only after feature completion and final efficiency review. Continue on main; exact next action is commit with mandatory docs then run/inspect Android 15 CI.
## 2026-11-21 — CI #215 compile correction
- CI #215 / 44962980148 failed at compile time: custom transport Button semantics lacked the `androidx.compose.ui.semantics.role` extension import. No instrumentation or screenshot ran. Added the import in `684c35f`, pushed to main; CI #216 is running. Current handoff SHA/status is reconciled. Next: inspect CI #216 and fix any real regression it finds.
## 2026-11-21 — CI #216 exposed Manage-sheet reveal regression
- Transport compiled and all nine local-player tests passed. Android 15 total was 51/52; the existing Glass preference persistence test could not reveal the toggle after activity recreation. The active accessibility snapshot showed only the top Manage actions.
- Changed the settings sheet to start expanded and strengthened its test to require a visible control, with accessibility scroll and safe swipe fallback. Updated R-036 and current handoff. `git diff --check` passes; CI pending. Next: push and verify all 52 Android 15 tests plus build/privacy/schema gates.
## 2026-11-22 — CI #218 sheet-entry timing diagnosis
- CI #218 compiled the app and reached all 52 Android tests. The settings test failed before scrolling because it acted during the full-height sheet's entrance; active accessibility tree only contained “Close sheet.” Wait for the localized settings heading and visible bounds before gestures. Product control remains required to be revealed. Next: push correction and verify the full suite.

## 2026-11-22 continuation — Home hero and picker regression
CI #228 found the last picker accessibility adjustment did not compile because the pinned Compose API rejects setting `role` inside `clearAndSetSemantics`. Current source retains `selectable` radio semantics and merges the accessible label/selected state/activation. A Home hero was added with local Play/Details actions and cached-artwork-only rendering. The UI test covers the hero action; all code/tests are pending CI. The correction and feature are documented in AGENTS.md, DEVELOPMENT_LOG.md, roadmap and handoff. Continue implementation; user wants one APK after integrated feature completion and final efficiency review.

CI #229 compiled production Kotlin, then stopped at Android test compilation: Home hero test referenced undefined `awaitText`. Replaced it with existing `text()` bounded node helper. No runtime tests ran; next CI is pending.

CI #230 ran 53 Android tests, 48 passed and 5 failed. The Home hero occupied the compact screen and its duplicate “Play video” text confused node lookup; reduced its minimum height to 188dp and changed its own CTA to “Play”. The new test now clicks through the shared accessibility helper. Picker label/action semantics are reordered so selectable owns the merged label and state. Re-run pending.

CI #231: 51/53 Android tests passed; only picker label click and dock-clipped poster bounds failed. Current source restores one explicit RadioButton semantics node, including the previously missing `role` extension import and onClick. Poster layout test scrolls Home before measuring. CI #232 pending.

CI #232 compiled and ran 53 tests (51 passed, 2 failed): picker click works but selected state stays stale; poster bounds remained clipped after the shell swipe. Current fix observes Media3 parameter changes into Compose state and scrolls the largest accessibility scroll container, with a new scrolled-home capture. CI #233 pending.

CI #233 stopped before tests: `onDispose` was incorrectly imported as a top-level Compose symbol. Removed the import (the call remains in `DisposableEffect` scope). CI #234 pending.

CI #234 compiled the app; 51/53 Android tests passed. Subtitles Off clicks but the selected accessibility state still fails; new assertion checks Media3 disabled parameters immediately after click. Poster bounds stayed clipped because the scroll action made no progress; artwork ratio check now runs after opening Movies and captures `movies.png`. CI #235 pending.

CI #235: app compiled; 51/53 Android tests passed. The new Media3 assertion read ExoPlayer off its main application thread; wrapped it in `runOnMainSync`. Movie-tab portrait poster check passed. Existing Glass preference test found the switch below the visible safe area; helper now scrolls the sheet before asserting. CI #236 pending.
# 2026-11-22 continuation — Caption slider accessibility and metadata privacy

- User reiterated that a single APK per completed substantial batch is the useful cadence; do not generate APKs for each edit. Continue after batch publications without pausing for routine phone checks.
- User wants automatic TMDB posters with no per-install connection setup and only normalized title/year/type sent. Their app is non-commercial for now; they asked us to choose the best private method. Existing decision is a shared Player-wide application credential delivered through publisher CI, explicitly treated as extractable/public and not a secret; direct TMDB only, no proxy/backend. No credential exists yet, so implementation must remain fail-closed without one and the one-time publisher setup can be addressed after implementation is ready. HTTPS also reveals client network IP to TMDB; document that clearly. Preserve opt-out and offline operation.
- CI #243 / `44980944579`: app and test compilation passed; 54/55 Android 15 instrumentation tests passed. Caption accessibility test found missing slider range semantics. The size/position sliders now merge their labels with explicit bounded ranges; full rerun pending. No APK produced.
- CI #244 / `44981445066`: the first range semantics correction missed Compose's required extension import, so app compilation stopped before tests. Added the import; it still needs full verification.
- CI #245 / `44981754235`: 53/55 instrumentation tests passed. Both caption slider labels lacked range on the same accessibility node; use one explicit clear-and-set accessible label/range/action. Captured screenshot revealed Reset was offscreen on compact 320×640; make the settings content scroll and assert the button is safely reachable. An existing confirmation assertion also needed to scroll its long detail sheet first. No APK produced.
- CI #246 / `44982372098`: 54/55 tests passed. Slider labels/ranges/set-progress behavior and the metadata confirmation scroll passed. Screenshot/accessibility evidence showed the modal stopped at half-height; the reset action was completely absent, so internal scrolling could not reveal it. Set the caption-only sheet to skip partial expansion and verify Reset appears within safe bounds. No APK produced.
- CI #247 / `44982837242`: 55/55 Android tests passed; unit/debug build, Room v1–v4 schema, and release-checker fixtures passed. Reviewed the 320×640 capture: both caption sliders and Reset are visible in the expanded safe-area sheet. Release-only privacy/signing checks were skipped on the development commit; no signed APK yet.
- Release-trigger CI #248 / `44983614803` stopped before signing on an existing metadata confirmation test. Failure snapshot showed the action at y=535–553 inside the 640px screen; the helper incorrectly mixed display metric scaling with screen-space AccessibilityNodeInfo bounds and an ineffective swipe. The helper now derives screen/safe/gesture bounds in one coordinate system. No APK/release was produced.
- CI #249 / `44984427809` passed 55/55 Android tests, release-checker fixtures, unit/debug build and Room v1–v4 schema. The active-screen coordinate helper and corrected Drag handle swipe anchor passed. No signed APK produced on this development run.
- Exact next action: publish this completed batch with one `release(test):` commit and require repeat tests, merged-manifest privacy, permanent-certificate and signed Release verification. Then continue automatic TMDB matching/artwork implementation and make one app-wide credential path; no per-user credential setup, no credential in source, local path/media never sent. Never claim Reno10/FPS acceptance without real device evidence.
# 2026-11-22 continuation — Signed caption-controls batch and metadata direction

- Published signed `v0.1.250` (`versionCode` 250) after CI #250 passed all 55 Android 15 instrumentation tests, unit/debug build, Room v1–v4, manifest privacy, permanent signature, and release artifact checks. APK SHA-256 `445ef633f4ac0f09fb27dfd1affad43e5d250c73cd245b4a17ed266601b964b1`.
- User clarified TMDB should be automatic without per-install configuration. Chosen direction: one publisher-configured app credential, explicitly disclosed as extractable/public, plus local opt-in and direct TMDB requests carrying only normalized title/year/type. No credential is currently configured, so missing-key behavior must stay offline and fail closed.
- Next: implement and validate the automatic metadata/artwork flow as one substantial batch; publish one signed APK only when its combined changes pass.

## 2026-11-22 continuation — Automatic title-match foundation

- The caption batch was published as signed v0.1.250. Current source/docs checkout is ahead by local documentation commit `5bbb83f`; push is blocked by the workspace proxy, so this commit is not yet on GitHub and no CI ran.
- Added a pure match-selection policy and six JVM tests for exact normalized matches, year/type mismatches, ambiguity and duplicate IDs. This does not yet trigger requests or display posters automatically.
- Next: integrate it behind local explicit opt-in, configure shared app-credential injection (default empty/off), automatically bind only unique matches, cache/fetch artwork, test the offline and revoke/cancel paths. No app credential is configured yet; do not claim online metadata works until it is configured and tested.

## 2026-11-22 continuation — Automatic metadata integration in progress

- Added the app-wide credential build path, injected only from a release CI secret and kept out of local storage; the UI no longer asks users for a personal key. Local opt-in remains off by default. An exact unique title/type/year match on an open title detail can save metadata and private artwork; ambiguous choices still require confirmation. Catalogue scan and scrolling remain offline-only.
- Added match unit cases and Android integration/storage cases. They are not run because this workspace has no Gradle/Android SDK and the GitHub proxy is unreachable. Documentation records this explicitly. v0.1.250 remains the latest published APK; this source is not yet verified/released and no publisher key is configured.
- Next: CI validation, fixes, bounded opt-in catalogue poster enrichment, full privacy review, then one signed APK when the metadata batch is complete. Do not claim phone acceptance or live metadata before the app credential is configured and tested.

## 2026-11-22 continuation — First automatic metadata CI compile result

- CI #251 compiled the app, then test compilation found a missing JUnit `assertFalse` import in the new controller privacy assertions. Added the import. The earlier UI test correction was also pushed separately; the queued CI #252 does not include this later import. Next run must pass test compilation and the Android 15 suite before more metadata work is merged.

## 2026-11-22 — User requests automatic posters with minimal disclosure

The user confirmed Player is currently non-commercial, wants the most private workable method, and does not want each install to configure a personal TMDB account. They clarified that the only app-level information allowed to leave is the normalized movie/show title and any necessary year/type. Continue the existing direct-to-TMDB design with one publisher key, explicit local opt-in and clear disclosure that TMDB also sees the public key and network IP; no backend or source media data. User explicitly objected to frequent APK generation; the last APK remains v0.1.250 and the metadata batch gets at most one Release after integrated fixes and green checks.

CI #253 compiled app code but had two Android test failures: expected-enabled state after persisting disabled consent, and an offscreen settings status assertion without a scroll. Both test fixes and new foreground visible-card enrichment are now local and unverified. The user wants ongoing substantial progress without waiting after each batch; no routine phone prompt should block independent implementation, but actual phase/device acceptance must not be invented.

## 2026-11-22 — CI #254 compile failure and stale metadata response review

The first visible-catalogue enrichment commit `4fcb20b` pushed to main and triggered CI #254 / 44989496794. It failed before instrumentation because Kotlin reported `currentCoroutineContext()` inside a synchronized critical section. The context is now captured before locking. A manual review also identified a race where automatic results might overwrite a recent user's Remove action. Automatic Room binding now atomically honors the suppression sentinel, while explicit confirmation still overrides it. Added a Room regression and updates an open detail sheet after a shelf match. These corrections are local pending a new full CI run. No new APK/Release.

Additional cancellation review during CI #255 wait found an eligibility edge: immediate card re-entry could arrive before the canceled coroutine cleared its per-title attempt marker. The hide/background path now clears markers synchronously, and the fake controller test deliberately cancels an already-dispatched request then verifies retry on re-entry. This follow-up is local and needs a full CI run after #255.

## 2026-11-22 — CI #255 instrumentation outcome

CI #255 / 44989857527 compiled production and instrumentation code; 56/58 Android 15 tests passed. The synthetic automatic visible-card controller path and transactional remove-suppression behavior passed. Two UI test infrastructure cases failed: Manage's accessibility label appeared a frame before the clickable parent, and the longer shared-key explanation was offscreen. Tests now poll for a fresh clickable node and scroll to both long notices. A separate local cancellation/re-entry regression is also pending the next run. No release APK/Release was generated.

A further review addressed the exact “it asks me to connect TMDB” complaint. Although this source branch no longer asks users to paste a token, the detail sheet still offered “connection settings” when the publisher key was absent. Local copy/flow now says no personal account/key is needed and removes that impossible action; only a key-configured build with local consent off links to the metadata privacy switch. This is local and requires a fresh CI after run #256; no APK has been made.

## 2026-11-22 — User clarified no personal TMDB setup
CI #256 compiled and ran 58 Android 15 tests, 57 passing. One UI test itself reused a scrolled activity and failed to tap an offscreen About row. Fixed the test ordering. In response to the user's report about being asked to connect TMDB, details now distinguish publisher key missing from local consent disabled: the missing-key state explicitly says no personal key/account is needed and has no impossible setup button; consent-off with publisher access available can open local privacy settings. Added a synthetic regression test. Local diff/Python/XML checks pass; CI #257 has not run. No APK yet. Next: push the coherent fix on main, resolve full CI failures, then one APK at batch boundary if the required publisher Actions secret is configured.

## 2026-11-22 — CI #257 follow-up
The publisher-key/consent detail changes were included in CI #257. Production and tests compiled; 58/59 Android 15 tests passed. The sole new regression test queried a long message before the details sheet entrance completed, so the accessibility window only exposed Close. Added the same finite screenshot settle used by adjacent details tests. This correction is local pending CI #258; the instrumentation failure skipped later verification and no APK was produced.

## 2026-11-22 — Metadata UX batch CI green
The modal timing correction passed CI #258. All 59 Android 15 tests passed, along with unit tests, CI-only debug assembly, release-checker fixtures, and Room v1–v4 checks. This was a normal push, so signed release, manifest/certificate and publication checks were skipped; no APK was built for Obtainium. The UI no longer asks for a personal TMDB key. A poster-capable release still requires one repository-level publisher credential; its public/extractable nature and TMDB network-IP receipt are disclosed, and local consent remains opt-in. Next: continue Glass/navigation/player production work and package one signed APK at a completed batch boundary.


## 2026-11-22 — brrPlayer identity and reference-role clarification
User requested full identity migration: display name brrPlayer, applicationId `com.mangoloads.player`, generated icon inspired only by the keyboard app, README refresh with generated imagery, and Glass engine/collapsing dock behavior sourced only from their music app. User clarified: “For the Liquid Glass only check the Music app. The keyboard app is just for the icon.” The identity change makes a new Android package beside legacy `com.batmancpu.player`; keep existing certificate and increasing versionCode, but do not claim in-place update or old data/grant migration. This batch updates package references, tests, schema path, CI release identity, adaptive icon, Android 12+ splash and README. Local checks passed (12 Python tests, `git diff --check`, 22 XML parses); production/Android CI and publication remain pending. A first splash-icon test failed because the test initially misunderstood XML attribute representation; the test was corrected and is green. Next: inspect final diff, push to main, inspect CI, then one signed APK if all release checks pass.


## 2026-11-22 — Identity CI correction
CI #261 compiled the brrPlayer rename and ran 59 Android 15 cases; 58 passed. One test still queried legacy “Player” button text even though app copy was renamed. The identity batch also still contained several user-facing TMDB/credits strings branded “Player”. Corrected UI text, tests and TMDB User-Agent to brrPlayer while retaining internal Kotlin identifiers. Added a static visible-brand regression. Local checks pass: 13 Python tests, 22 XML parses and `git diff --check`. Because Android instrumentation failed, CI skipped release manifest/signing/publication; no APK exists yet. Next: commit/push the correction and inspect green CI before one signed identity-batch APK.


## 2026-11-22 — brrPlayer identity APK and Music-only Glass reference
The user clarified that the Music app should be inspected only for Liquid Glass rendering and dock collapse/expand motion; the keyboard app is only an icon reference. The brrPlayer identity batch finished CI #262 and published signed v0.1.262 (`com.mangoloads.player`) with the permanent certificate. It installs separately from legacy Player and requires first folder selection. I then began a focused brrMusic-based Glass batch: renderer/dock adaptation, GPL/Apache/MIT notices, Haze removal, reduced-motion observer and dock collapse instrumentation. That new source work is not yet CI-verified or released. Do not stop for an interim device check; finish the batch then publish one verified signed APK.

## 2026-11-22 — Glass compiler repair and user rejects online metadata
CI #263 failed Kotlin compilation. The first fix removed a stale Glass Lab wrapper, restored missing dock spring modifiers and added reduced-motion imports. CI #268 then exposed remaining issues: imports were below declarations, tab-builder labels were resolved outside a composable context, and adapted lens calls mismatched the vendored API's Boolean depth argument. CI #269 (`44999320588`, commit `2673757`) passed Android 15 instrumentation, unit tests, debug assembly, Room schema v1–v4 and privacy checks; this was not an APK release. User declined TMDB registration requiring an address and then clarified not to opt in to online metadata because remote listings/details can mislead and fees may apply. We superseded Wikidata/Commons exploration, removed INTERNET permission and removed release secret injection, hard-coded app credential empty, changed Android/release checks to reject network permission, and updated release notes/handoff to offline-only. These latest privacy changes are committed to main as `180d193`; CI #270 (`45000255823`) is in progress. Do not publish until all checks, especially merged manifest and permanent signing, pass. No new APK yet. Keep all later metadata/artwork local-only. Music app remains the Liquid Glass source; keyboard app is icon inspiration only.

### CI #270 update — offline permission source builds
CI #270 compiled the source removing INTERNET permission and release TMDB secret injection, and 58/59 Android 15 tests passed. The only failure was the Glass Lab dock test checking tab bounds before the collapse animation completed. It now waits for the collapsed bounds through the bounded accessibility helper. Offline manifest boundary itself did not fail. No APK; run full CI again.

### CI #271 green and batch release authorization
The regression update passed CI #271 (`45001123629`, commit `0ef027a`): Android 15 suite, compile, Python/JVM checks, debug build, Room v1–v4 and no-INTERNET merged manifest all passed. No APK was produced by normal CI. Next action is one release-candidate workflow for the completed Music-derived Glass dock plus offline-only boundary. Publish only if the permanent signer, increasing versionCode, manifest, hash and release gates pass. Still awaiting actual OPPO appearance/performance/phone acceptance. No online metadata provider or credential is part of the batch.

### 2026-11-22 — First brrMusic Glass/offline APK
Published signed brrPlayer v0.1.272 from CI #272 (`45001848034`, commit `8abf4a9`). All Android 15 tests and release verification passed, including Room schema, no-INTERNET production manifest, backup-disabled mode, APK signature, permanent certificate and versionCode/hash. Release URL: https://github.com/Batmancpu/Player/releases/tag/v0.1.272. APK SHA-256 `575676d2724ab127c6ec4eb1b672eda981568e9f7e6c103c91c165f20420d21c`; permanent signer SHA-256 `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`. The user requested no online metadata because it may mislead/cause fees; release has no Internet permission or API credential. OPPO appearance, Glass motion, playback and performance remain unreported; checklist is in `docs/PHASE1_PHONE_TEST.md`. Next: continue local artwork/player polishing, not provider integration.

### 2026-11-22 — Continue after v0.1.272: local artwork batch
The signed Glass/offline batch is published and docs record its release/hash/checklist. I continued into local artwork rather than pausing for a phone report. Added SAF-bounded sibling image resolution/matching for JPG/JPEG/PNG/WebP, exact video/title names and carefully limited generic covers; no network, media-byte reads, or writes. UI cards/hero prefer this local artwork. Added JVM matcher and Python privacy contract tests (19 Python checks now pass). Kotlin/CI and visual behavior are not yet verified; no new APK. Next: commit, inspect CI, fix issues, then one next-batch APK after green.

### Local art CI #276 and matcher corrections
CI #276 passed Android compilation and all 59 Android 15 tests. The JVM suite found one incorrect expected string in the new local art matcher test (expected display name, actual candidate document ID); test is corrected. A further false-positive review added protection against assigning a generic series poster in a folder with episodes from multiple shows. CI #277 needed for unit/JVM verification; no APK.

## 2026-11-22 — User asked for Apple TV iOS 27 / Reddit visual reference audit
The user asked for a deeper online review, including Reddit, and for the next update to implement the intended Apple TV-inspired look/motion. Reviewed official Apple TV/iPhone screens, HIG and WWDC Liquid Glass/playback/focus references, current iOS 27 feature reporting and Reddit usability concerns. Added `docs/APPLE_TV_REFERENCE_AUDIT.md`, which separates official visual principles from anecdotal community complaints and maps both into brrPlayer checks. Initial implementation improves the local-only hero: explicit wide-art suffixes resolve to the hero; portrait posters are not blindly cropped there. Added matcher/source contract cases; local 20 Python tests, whitespace check and XML parse pass. CI/Kotlin/screenshot review pending; no APK. Current user decision remains no remote metadata/provider, credential or network permission. Continue through the full visual batch before one APK.

### 2026-11-28 — User requested project selection plan and completion
User asked to identify proven GitHub projects for presentation, navigation, posters and player controls and combine only appropriate components. Reviewed Media3, VLC/LibVLC, Next Player/NextLib, Coil, Findroid/Jellyfin, brrMusic Glass and Apple design sources. Added docs/REFERENCE_PROJECTS_AND_IMPLEMENTATION_PLAN.md with license/privacy evaluation, five implementation batches and exit evidence. Remote server poster fetching remains excluded by the explicit no-online-metadata decision. Next: reconcile correct brrPlayer worktree, verify pending local-art matching in full CI, then proceed to reliable resume shelf and player overlay. No new APK yet.

## 2026-11-28 — CI #289 shelf-navigation assertion diagnosed
CI #289 (`46181858335`, `9a234e1`) compiled the resume shelf and all instrumentation sources; 56/57 Android 15 tests passed. The lone failure was not a product crash: the test looked for the Movies card while its lazy row was offscreen below the new Continue Watching shelf. The Home-selected assertion and the later Movies-filtered card assertions already verify navigation. Removed that invalid initial query; the full CI result is pending. Next: publish the test-only correction and verify every job, then perform the focused offline provider source/Room/cache cleanup. No APK was generated.

## 2026-11-28 — CI #290 found a modal-scroll test regression
CI #290 (`46182772558`, `58d729c`) compiled the Continue Watching change and passed 56/57 synthetic Android 15 cases. The corrected Home test passed. A separate series-details test returned to Home before it could reveal Season 2 Episode 1 because its test helper searched all scrollable content and could fall back to a broad swipe. Updated the test to enter Shows first and only scroll the modal content below its drag handle. This is a test-only correction; full CI remains required. No APK.


## 2026-11-28 — Resume integrated offline-only cleanup
User asked to continue the full app without stopping for routine install checks or producing an APK after each edit. Re-read the current source/handoff and verified CI #291 as the green 57/57 Android baseline. User's offline-only rule supersedes all historical provider plans. Removed the unreachable metadata provider/settings/cache code and provider Room entities, added v4→v5 provider-table removal plus bounded private residue cleanup, and updated migration/privacy tests and authoritative roadmap text. Local Python suite passes 25/25 and whitespace is clean; Kotlin/Android runtime and generated schema are still unverified. No APK. The cleanup is now published directly to main as `bd6b193d2db11d16ce98abf90d2316d0567beb72`; CI #292 (`46185956662`) failed before instrumentation at a test-only suspend DAO call; production compiled. Fixed both migration test entry points with `runBlocking` and made the helper suspend. Next: publish this correction, inspect the next full CI run and commit the exact Room v5 schema only after migration/instrumentation passes. OPPO acceptance and measurements remain pending user/device evidence.


## 2026-11-28 — Offline metadata removal passes CI
The CI run after the Room migration-test coroutine fix passed 36/36 Android 15 instrumentation tests, JVM/debug, Room v1–v5 and offline privacy gates. Both v1→v5 and v4→v5 synthetic upgrades preserve indexed media; cleanup tests preserve unrelated private data and refuse artwork symlink escapes. Retrieved the exact CI-generated Room v5 schema and added it to the main-based follow-up; the Python identity fixture now requires exactly schemas v1–v5. No signed APK was produced. Next: verify this schema-recording change and continue local caption/player plus visual quality work.


## 2026-11-28 — Checked-in Room v5 schema verified
CI #294 (`46187829152`, commit `25e50ae`) passed 36/36 Android 15 tests, JVM/debug, schema and privacy gates. The exact KSP-generated Room v5 snapshot is checked in, and Python now requires exactly v1–v5. No installable APK was made. Next substantial change: derive privacy-safe poster/backdrop thumbnails from local videos when no exact neighboring image exists, then continue captions/player and final optimization work.

## 2026-11-28 — Local video artwork continuation
Implemented lazy read-only frame artwork from a locally selected video only when no matching sidecar image exists. Frames are scaled to at most 480×720, cached privately under opaque tree/document-revision hashes with 48 MiB/512-entry limits, and removed for a tree on folder switch or Forget. Added unit, synthetic SAF and source-immutability coverage. The fallback does not add network, metadata access, or source writes. Local Python tests pass 26/26, 23 XML files parse and whitespace checks pass. Android/Kotlin CI is pending; no APK. Continue with CI, fix issues, then subtitle timing/player polish; the one integrated signed APK remains deferred until the full app and final review are ready. Reno10 evidence is still required for visual/performance acceptance.

CI #295 compiled neither tests nor production: Kotlin reported a missing explicit return in the new block-bodied resolver at line 173. Corrected the return and added a source-level regression check. Android instrumentation did not run, so the thumbnail feature is still unverified. Next push the fix/context and inspect a complete new CI run; no APK.

## 2026-11-28 — CI #296 test harness follow-up
CI #296 (`46190605360`, `687ed71`) compiled production but JUnit rejected the thumbnail instrumentation method because its last `File.delete()` made `runBlocking` infer Boolean. The resulting Pixel Launcher ANR prompt contaminated later UI tests. Changed the method to explicit `runBlocking<Unit>` and added a Python signature check. This is a test-only repair; no artwork instrumentation result exists yet. Local checks and clean full CI are pending. Next push the repair/context, inspect all jobs and screenshots, fix actual failures, then continue integrated subtitle delay/player controls. No APK or handset claim.


## 2026-11-28 — Artwork test repair and subtitle timing batch
CI #296 compiled production at `687ed71` but Android test discovery failed because the new thumbnail test returned Boolean from `runBlocking`. Changed it to `runBlocking<Unit>`; the subsequent launcher ANR screen made several later UI results unusable, so the suite needs a clean rerun. Continued the player batch with a bounded local subtitle-delay slider/reset, Media3 cue-timing wrapper, current-position/play-intent restoration, seek-window handling, and parser/store/accessibility/synthetic-SRT tests. For negative delay the parser retains pre-seek cues that may still be active. Local checks currently pass 30/30 Python, parse 21 Android resource XMLs and pass `git diff --check`; no Gradle/SDK is installed here. All new Android/Kotlin behavior is unverified until main CI. No APK; the sole integrated signed APK remains deferred until the full app and final privacy/efficiency review.

## 2026-11-28 — CI #297 Media3 type correction
CI #297 (`46192469798`, main `97677a3`) stopped before tests at Kotlin compile: `CuesWithTiming` is in the pinned Media3 `androidx.media3.extractor.text` package, not `androidx.media3.common.text`. Corrected the production/test imports and added a source contract. CI #296's thumbnail-test JUnit return fix is included in `97677a3`, but instrumentation has yet to reach that test. Reconciled the active handoff/roadmap/architecture/reference/phone-test documents to D-039 offline-only scope and current CI. Next: rerun local Python/XML/diff, commit/push this correction/context, inspect all CI jobs/screenshots, and continue. No APK/device claim.


## 2026-11-28 — Caption delay compile repair in progress
The integrated local artwork/subtitle batch reached CI #298, where Kotlin compilation found a missing `androidx.compose.ui.semantics.stateDescription` import in the caption-delay slider. Added the import; Android tests and the secondary gate did not execute in that run. Current action is to run source/XML/privacy contracts, push the corrected batch and inspect/fix a fresh full CI run. No interim APK or phone/performance claim.


## 2026-11-28 — CI #299 Android-test compile repair
CI #299 successfully compiled the production app but stopped compiling Android instrumentation because the new caption-delay UI test used `mutableIntStateOf` without an import. Added that Compose runtime import and a Python contract assertion. No Android/JVM/privacy test ran in the failed job; a new full CI is required. The current plan is to verify the complete caption/artwork batch, inspect its screenshots, then prepare reproducible Macrobenchmark/Perfetto coverage. No APK is being produced at this edit.


## 2026-11-28 — Subtitle test correction and benchmark setup
User reiterated that work should continue through the complete app rather than stop for intermediate APK or phone checks. CI #300 passed all 59 Android 15 tests (artwork/player/Glass UI) and failed two JVM subtitle tests: invalid 750 ms expectation vs 100 ms normalization, and invoking maintained Media3 parsing without Android runtime. The unit fixture now uses 700 ms; actual delayed SubRip cue coverage remains in Android playback. Added a release-like `.benchmark` package and isolated Macrobenchmark module for startup plus Glass-enabled/disabled catalogue scrolling, CPH2531/Perfetto guide, notices and static contracts. The benchmark app is separated so debug signing cannot replace the permanent release or disturb its SAF grant. Local checks pass: 35 Python tests, 25 XML files, clean diff; Gradle/Kotlin and full CI remain pending. No install APK or physical performance evidence. Continue on main, fix all CI findings, then resume app work before final review and one final signed APK.

## 2026-11-28 — CI #301 benchmark task selector correction

Resumed from main `d900b50`. CI #301 passed all 59 synthetic Android 15 integration tests, but its second job stopped before JVM/build/schema/privacy checks because the workflow requested nonexistent `:macrobenchmark:assembleBenchmark` on a `com.android.test` module. Corrected the CI invocation to the module's aggregate `:macrobenchmark:assemble` task. Updated the current handoff, roadmap, project context, reference plan, benchmark guide, issue log and development log. No APK produced. Next: static tests/XML/diff checks, commit/push workflow and context to `main`, inspect complete CI including actual benchmark APK assembly, JVM, Room schema and production privacy gates; continue product work after green. Glass visuals/player screenshots and Reno10 device measurements still need later review; no FPS, battery/thermal or acceptance evidence is claimed.

## 2026-11-28 — CI #302 validated task selector; benchmark label merge repair

CI #302 (`46197802572`, source `bb174c4`) passed all 59 Android 15 integration tests. The corrected `:macrobenchmark:assemble` target is valid; Gradle advanced to `:app:processBenchmarkMainManifest`, where the benchmark-only label conflicted with the main app's resource label. Declared `tools:replace="android:label"` and added a static contract. The actual Kotlin/JVM/benchmark compilation and schema/privacy gates have not run yet. Local fix awaits static checks and a new CI run. No APK or device performance claim. Next: verify Python/XML/diff, push fix+context to main, inspect the complete build and all outputs, then continue the visual and player batches.

## 2026-11-28 — CI #303 validated benchmark sources; repair invalid cue fixture assertion

CI #303 (`46198470915`, `c0412f8`) passed Android 15 59/59, verified the benchmark-only manifest override, and compiled the app benchmark and Macrobenchmark Kotlin sources. It stopped at 1/68 JVM tests because a fake parser generated a new `Cue` object each call while the test expected reference identity across two calls. The fixture now shares one stable Cue instance and asserts each output preserves it. The first local Python run also exposed a source contract still matched to the old constructor; updated that contract to check the fixture and both assertions. No target/test APK packaging, Room schema or privacy gates finished. This local test-only repair is pending CI. Next: rerun Python/XML/diff checks, push the repair and canonical context to main, inspect the full next run and artifacts, then proceed with Glass/player polish. No final APK, CPH2531 appearance or performance claim.

## 2026-11-28 — CI #304 verified; player Glass/contrast audit

CI #304 (`46199303702`, source `c57ba2d`) passed the 37-test synthetic Android 15 suite, JVM/unit checks, CI-only app/benchmark assembly and Room v1–v5 schema verification. Release signing and release-manifest shell checks were intentionally skipped; the user asked to defer install APKs until the integrated app is ready. CI #303's fake subtitle Cue identity correction is now verified.

Review of CI #300 screenshots exposed near-black caption-setting text on a dark sheet, a 78%-opaque Glass dock tint, and a 176dp/98%-opaque Glass Lab fade that masks the renderer's source. Local commit `3bc9022` sets explicit caption text colors, accessible monochrome sliders, active/focused/dragged Glass thumbs with animator-scale reduced-motion behavior, and more translucent dock/demo backing. A new Python source contract is included. Local verification passes 37 Python cases across 8 scripts, parses 25 XML files and reports a clean diff. Further source audit found the seek thumb/time did not use the in-progress scrub value; this batch adds one clamped displayed-position helper and three JVM regression cases. Kotlin/Android CI and updated screenshot review are pending; the commit is ready to push. Continue the offline storage/player/accessibility audit and final efficiency/privacy review; no APK or CPH2531/performance evidence yet.

## 2026-11-28 — Player Glass/seek batch CI compile repair

The UI/seek correction `3bc9022` and handoff `89985d3` were pushed to `main`, but CI #305 (`46201664062`) stopped before tests at `GlassLabScreen.kt:286-287`: `Color.lerp` does not resolve in Compose. Replaced both calls with the imported top-level `androidx.compose.ui.graphics.lerp` API. The first Python rerun caught a stale source contract that still required the old expression; updated it to assert the valid import/call. Static verification now passes 37 Python contract cases, 25 Android XML parses and `git diff --check`. This is a source/test compile repair only; CI has not verified it, and the failed workflow produced no screenshots. Updated the authoritative handoff, roadmap, project context, H-058, AGENTS ledger and DEVELOPMENT_LOG. Next: commit/push on `main`, inspect all gates/screenshots, fix findings and continue the integrated offline product. No APK was built. Current signed release remains v0.1.272; actual CPH2531 acceptance/performance remain pending. No interim APK requested.

## 2026-11-28 — Player Glass/seek batch verified; integrated work continues

The `Color.lerp` failure from CI #305 was repaired in `578a5a4`, including the static regression contract. CI #306 (`46202401531`) passed all 37 Android 15 integration tests, JVM/unit checks, CI-only app/benchmark assembly and exact Room v1–v5 schema verification. All 37 Python contracts, 25 XML parses and `git diff --check` pass. Inspected the synthetic screenshot artifact: caption labels are readable, the scrub thumb/time are visible, and the Glass Lab dock stays clear of system navigation. This is emulator evidence only. Release signing/manifest checks were skipped because no final APK was requested; the latest published signed release remains v0.1.272. Updated current docs and corrected README to state that internal batches produce commits/CI only and the one installable APK waits until the full integrated app and final review are ready. Continue with local library/player/presentation audit and later privacy/security/size/efficiency review. No CPH2531 visuals, performance or acceptance are claimed.

## 2026-11-28 — CI #307 found intermittent details-sheet scroll semantics

CI #307 (`46203476961`) ran the unchanged source from `578a5a4`; 36/37 Android tests passed. The sole test failure was `seriesDetailsGroupSeasonsAndPlaySelectedIndexedEpisode`: Season 1 items were visible and the details sheet stayed open, but AccessibilityNodeInfo exposed no scroll-forward action to reveal Season 2. CI #306 passed the same test. Updated the synthetic test helper to try an existing safe upward swipe constrained within visible sheet content when the scroll action is omitted; the test still asserts that Season 2 E01 becomes visible and plays its indexed item. This is an instrumentation correction, not a confirmed app defect; no product source or APK changed. Static checks pass (37 Python contracts, 25 XML parses, clean diff). H-059 and handoff record the pending CI. Next: commit/push on `main`, inspect complete CI #308, then proceed with missing player seek/Glass and peak-memory Macrobenchmark journeys. No phone performance/acceptance claim.

## 2026-11-29 — Player seek and memory benchmark expansion

The H-059 scroll fallback was pushed on main as `ff09a5f`. CI #308 passed Android 15 instrumentation; its JVM/build/Room/privacy job was still running. H-060 adds release-like player-seek Macrobenchmarks with Glass on/off, bounded playable-duration setup and in-bounds slider drags, plus peak process-memory capture alongside frame timing for scroll/seek. The existing benchmark package's separate SAF grant remains isolated and its Glass preference is restored. Updated `MACROBENCHMARK_GUIDE.md`, the binding performance contract, source-contract coverage, work handoff and issue log. Official AndroidX docs describe `MemoryUsageMetric.Mode.Max` as the highest sampled value and default ART heap/RSS/GPU process counters when present; this is neither device-wide memory nor a battery/thermal measure. Local checks pass 38 Python tests, 25 XML parses and `git diff --check`. The new Kotlin has not yet been compiled by CI; no CPH2531 timing, APK or product playback change. Next: commit this tested static batch to main, inspect #308 and the new CI compilation, fix errors, then continue remaining library/player and final efficiency/privacy review.

## 2026-11-29 — CI #308 green; player seek/memory batch in CI #309

CI #308 (`46204365195`) fully passed: Android 15 37/37, JVM/unit tests, CI-only app/Macrobenchmark assembly, Room v1–v5 and privacy checks. I downloaded the Android test artifact and reviewed the Glass-on/off, catalogue, details, player and caption screenshots. This is synthetic UI evidence only. H-060's new player-seek Glass on/off and peak-memory benchmarks are committed/pushed as `6bcbac7`. CI #309 (`46205088616`) passed the Android job; Kotlin/build/schema/privacy verification is still running. Static checks: 38 Python tests, 25 XML files and clean diff. No final APK or handset result. Next inspect the rest of #309, repair compile issues, then continue the planned app and final-efficiency review.

## 2026-11-29 — CI #309 found one benchmark selector API error

CI #309 (`46205088616`) passed Android instrumentation and unit tests but failed while compiling Macrobenchmark: `UiObject2.bounds` is not available. AndroidX documents `getVisibleBounds()` on `UiObject2`; the code and Python regression contract now use that official method. The run did not reach APK assembly, Room or privacy gates. Static verification passes 38 Python tests, 25 XML parses and `git diff --check`. Next commit/push the repair with context and inspect full CI #310. No APK or device performance result.


## 2026-11-29 — Continue integrated brrPlayer work

The user reiterated that the goal is one complete, high-quality offline brrPlayer app, not repeated small APK checkpoints. Their desired design remains Apple TV-inspired with a restrained Liquid Glass layer based on their brrMusic project, local catalogue/artwork, polished video overlay and independent subtitles. The user expects autonomous implementation/debugging and a single installable APK after the complete feature batch and final efficiency/security review. This request does not authorize online metadata: D-039 remains offline-only.

H-060's Macrobenchmark fix `975c831` is on `main`; CI #310 (`46206128266`) fully passed Android 15 37/37, JVM/build/benchmark assembly, Room v1–v5 and privacy gates. The broken `UiObject2.bounds` use was corrected to `getVisibleBounds()`. The run compiles the timing harness but does not measure a device or produce a release APK. The newest signed release remains v0.1.272. Continue focused source-backed improvements on `main`; no APK until integrated completion. User acceptance and OPPO appearance/performance remain pending handset evidence.


## 2026-11-29 — Release size optimization started

Source audit found release v0.1.272 is 31,803,685 bytes and `app/build.gradle.kts` disabled minification. Enabled AGP 9.3.1 release optimization via `optimization { enable = true }`. CI #312 passed R8 `.benchmark` assembly, unit tests, Room v1–v5, offline/privacy and 37/37 Android tests. Its minified benchmark APK measured 4,724,692 bytes (a size proxy, not exact signed-release size); log search showed no R8 missing-class/keep warnings. Added a CI-only Android 15 install/launch smoke after build assembly; it must find the first-run folder-selection UI and is still pending. Static checks now pass 40 Python tests, 24 app XML parses, workflow YAML and shell syntax; no install APK/release was produced.

## 2026-11-29 — Remove the misleading Glass Lab route

Commit `fcf1587` removes the mock Glass Lab route after source review confirmed its tabs only changed a hint, while the production library dock navigates real destinations. It keeps the renderer, settings and production player/library controls; replaces lab tests with catalogue Glass-on/off screenshots and production dock bounds/collapse/expand/selection assertions; adds a CI-only R8 launch smoke; and updates phone-test/decision/audit docs. Focused Glass contracts pass 8/8; all 40 Python contracts, 24 XML parses, workflow YAML, shell syntax and diff checks pass. Android/Kotlin CI/screenshots remain pending. No new APK; no current CPH2531 Glass/performance claim. Next: push on `main`, inspect Android tests, minified startup smoke and screenshots, fix findings, then continue the remaining offline product/security review toward one final APK.


## 2026-11-29 — Continue production dock/cancellation regression work

The user asked to continue autonomously toward the integrated final app, without stopping for per-edit APKs or routine phone checks. Live `main` is `74a2230`; signed release remains v0.1.272. CI #313 ran 35 Android 15 tests: 34 passed and the production dock collapse assertion failed after AccessibilityNodeInfo page-scroll. That test did not generate a finger swipe, so this is not yet proof of a production nested-scroll bug. JVM/build/schema/privacy and minified startup smoke did not run. The local follow-up changes the dock verification to bounded shell touch gestures (upward collapse, downward expansion) and adds a user-facing cancellation regression asserting the previously completed Aurora entry remains visible and playable. Local verification: 40/40 Python contracts, 24 Android XML parses, CI workflow YAML parse, `bash -n` smoke-script syntax, and `git diff --check`. No APK, CI rerun, screenshot inspection, or handset evidence yet. Next: commit/push test and context updates directly to `main`; inspect full CI and screenshots. If the touch test still fails, fix the production nested-scroll path and rerun. Continue catalogue/player/offline SAF work after this batch; reserve one signed APK for the integrated release after security/privacy/efficiency review.


## 2026-11-29 — Phase 1 audit/documentation reconciliation

Current source and test review found `docs/PHASE1_AUDIT.md` was still presenting its 2026-11-14 v0.1.53 baseline, H-009–H-011 source gaps and missing-test list as current. These were superseded by `LibrarySession`, root/grant recovery, bounded/cancellation-aware SAF, transactional Room and the current test suite. The audit now has a source-accurate 2026-11-29 current section and the old issues are explicitly historical. Roadmap steps 1–6 now reflect implementation and CI coverage; step 7 remains partial because CPH2531 provider/revocation/restart/source-immutability and performance evidence is pending. Commit `8c48402` is pushed on `main`, and CI #314 (`46210931685`) is running, including synthetic finger swipes for the dock and the canceled-scan cached-playability test. This was a docs-only change; no APK/release was produced. Next: run static checks, inspect #314, fix any failure, and continue the five-batch catalogue/player/Glass/efficiency work. Latest signed release remains v0.1.272; no current OPPO acceptance/FPS/thermal/battery evidence.


## 2026-11-29 — CI #314 test-order correction

CI #314 (`46210931685`, source `8c48402`) ran 36 Android 15 tests: 35 passed; the dock/navigation test failed before its new dock assertions because it scrolled the Continue Watching episode offscreen before trying to click it. The CI-only minified launch smoke and second JVM/build/schema/privacy job were skipped. The dock's actual collapse/expand from a real swipe remains unknown. The test is reordered to select and verify the episode while visible, then perform independent upward/downward swipes for collapse and expansion. The cancellation/cache-playability test was added in the same run. I also corrected the Phase 1 audit and roadmap checklist, which still described 2026-11-14 findings as current. Static checks passed before the latest doc/test-order edits; rerun now. No APK, device result or performance claim. Next: commit/push the correction and docs, inspect CI #315/screenshots, fix failures and continue the five-batch app work.


## 2026-11-29 — CI #315 passes dock gesture and minified launch; continue player polish

The corrected production navigation journey passed in CI #315 (`46211522069`): CI Android instrumentation reached the episode Play assertion before independently testing touch-driven dock collapse and reverse-scroll expansion; cancellation preserved the cached playable title. The CI-only R8 `.benchmark` package also installed/launched to the initial folder picker. The second JVM/build/schema/privacy job is still running at this checkpoint. No signed candidate was created.

The next local batch gives the playback-speed popup the same bounded brrMusic-derived Glass treatment and high-contrast fallback as the other player control surfaces. The currently selected speed becomes programmatically selected for accessibility; a synthetic regression and screenshot were added. This local source/test work is unverified until the next Actions run. Continue autonomous implementation and final audit on `main`; preserve one final signed APK only. User testing/performance measurement on CPH2531 remains pending and will not be inferred from CI.


## 2026-11-29 — CI #315 fully green

CI #315 (`46211522069`, source `b436c8a6cc3c637adfbaf6f837f896ade41c935e`) passed both jobs: Android 15 instrumentation; R8 first-run launch; unit tests; app and Macrobenchmark assembly; Room v1–v5 export/verification; and privacy/release-checker contracts. The dock test confirms a visible Continue Watching item remains playable before separate real-touch collapse and reverse-swipe expansion assertions. The minified `.benchmark` APK size is 4,699,404 bytes, 25,288 bytes smaller than CI #312's size proxy; this does not establish exact signed APK size or device speed. Release signing/publication were skipped. The synthetic screenshot artifact uploaded, but it was not visually inspected in this environment.

Current local change adds bounded Glass plus a readable solid fallback to the playback-speed menu and selected-rate TalkBack state, with a synthetic UI regression/screenshot. It remains unverified. Continue by committing this focused batch and context to `main`, inspect full CI and correct failures, then continue the integrated app/final audit. One final signed APK only after the whole app is ready; actual OPPO measurements/acceptance remain pending.


## 2026-11-29 — Speed menu must suspend playback chrome auto-hide

A final source check found the player's 2.5-second idle effect did not know when its playback-speed popup was open. The timer could therefore hide the header/transport behind an active menu. The local fix lifts menu visibility to `LocalPlayerScreen`, pauses auto-hide while expanded, and resumes the timeout on dismissal/selection. Android integration coverage opens the menu, waits three seconds, verifies the overlay remains, and selects a rate. This follow-up was uncommitted and unverified when first recorded; CI #316 has now run against the preceding `a55036d` speed-menu change.

## 2026-11-29 — CI #316 failure diagnosed; speed-menu batch repaired locally

CI #316 compiled the Glass speed menu but failed one test because it asked the exact speed Text node for selection semantics. The failure snapshot included all five rate labels; the selected state belongs to the menu item/merged accessibility ancestor. Updated the test to use the existing ancestor-aware helper and localized state label. The independent H-064 fix prevents auto-hide from hiding the chrome during an open speed popup; its three-second regression enables Glass for the synthetic screenshot and restores the original app-private preference in `finally`. Static checks pass 40 Python, 22 XML and diff hygiene. H-064 and the assertion correction are uncompiled/uncommitted. Next: push this focused change and full context directly to `main`, inspect complete CI/screenshots, fix failures and resume the integrated final app audit. No APK; v0.1.272 remains latest signed Release.
CI #316 compiled the Glass speed menu but failed one test because it asked the exact speed Text node for selection semantics. The failure snapshot included all five rate labels; the selected state belongs to the menu item/merged accessibility ancestor. Updated the test to use the existing ancestor-aware helper and localized state label. The independent H-064 fix prevents auto-hide from hiding the chrome during an open speed popup; its three-second regression enables Glass for the synthetic screenshot and restores the original app-private preference in `finally`. Static checks pass 40 Python, 22 XML and diff hygiene. H-064 and the assertion correction are uncompiled/uncommitted. Next: push this focused change and full context directly to `main`, inspect the complete CI/screenshot artifact, fix failures and resume the integrated final app audit. No APK; v0.1.272 remains latest signed Release.

## 2026-11-29 — CI #317 found trailing-lambda test compile failure

Commit `1d7daf32d49eeec84d2f8848c6c30cd2c24b5f17` is on `main`. CI #317 (`46213899077`) compiled production but failed Android-test compilation: `PlayerSpeedButton` gained an optional menu-state callback after its rate-selection callback, so the existing preview test's trailing lambda bound to the Boolean callback and left `onSpeedSelected` missing. Reordered parameters so speed selection stays last and existing calls remain compatible. No instrumentation, R8 launch smoke or second verification job ran; H-064 runtime behavior is still unverified. Next: push this compile repair/context and inspect full CI #318/screenshots. No APK; v0.1.272 remains current signed Release.

## 2026-11-29 — CI #321 diagnosed; patch and manifest gates corrected

CI #321 (`46221788703`, main commit `cc5415b`) failed during Gradle settings evaluation before Kotlin or Android tests. The NextLib tag quotes `$MBEDTLS_DIR` in its mbedTLS CMake build command; the generated-source replacement had omitted those quotes. Corrected the patch anchor and strengthened the exact-tag regression to detect drift. Security review also found the merged privacy manifest check only ran on signed releases, so the normal R8 `.benchmark` APK now receives identity, permission, no-network, backup and debug-provider checks, with variant-specific fixtures. Python 52/52, Android XML 24/24, `py_compile`, YAML and diff hygiene pass. This code awaits a fresh Android/native CI run; no APK was generated. Next: push on main, inspect Android/NDK tests, R8 launch, benchmark manifest/license/size and screenshots, then fix any failures. Keep v0.1.272 as the latest release until the one final integrated APK.

## 2026-11-29 — CI #322 found a Gradle/AGP minimum mismatch

After the mbedTLS source anchor correction, CI #322 (`46222647312`, `030a7d5`) reached Gradle configuration but stopped before app compilation. The pinned NextLib source uses AGP 9.5.1, which explicitly requires Gradle 9.6.0; both workflow jobs still used Gradle 9.5.1. Updating both jobs to 9.6.0 and adding a regression that compares CI setup against the exact vendor plugin version. No Android tests, R8 build, manifest/license gate or APK was produced by #322. Next: rerun local Python/XML/YAML/diff checks, push on main, verify full Android/native CI and fix any actual app findings. Latest signed Release remains v0.1.272.


## 2026-11-29 — Xvid FFmpeg MIME-map correction

User reiterated that implementation should continue through failures rather than pausing for routine phone checks. CI #331 now runs the looper-safe diagnostic and proves the Xvid AVI path has a missing supported video track/frame with no player exception. Tracing the pinned source found its demuxer reports MPEG-4 Part 2 as `video/mp4v-es`, while its renderer map omits that MIME even though FFmpeg's `mpeg4` decoder is enabled. A narrow Gradle patch modifies only the generated NextLib copy, keeps the source submodule pristine, adds CI validation and exposes useful Android track details on failure. CI #334 still tests the pre-fix benchmark commit; next push this fix/context, inspect full #335 for the Xvid first frame and local SRT cue, and continue all release/privacy/Glass/efficiency work. Local Python tests 59/59, XML 24/24, YAML/shell/Python syntax, FFprobe fixture check and diff hygiene pass; no Gradle/Android SDK, APK or CPH2531 evidence here. Latest signed APK remains v0.1.272.

## 2026-11-29 — CI credential hardening while decoder fix is under test

`43037cf` is on `main`. CI #334 (`46234103642`) failed its Xvid test on pre-fix source. CI #335 (`46235650745`) passed Android 15 instrumentation, including Xvid first-frame decode and the selected local SRT cue; R8 app launch and synthetic screenshot capture also passed. The second job passed unit tests, app/benchmark assembly, offline policy, size, native notices and release-like privacy/identity; Room schema export remains active and release-only signing checks are skipped.

For the final security review, disable `actions/checkout@v6` credential persistence in both jobs because they execute project-controlled Gradle and test code; publishing retains `GH_TOKEN` only in the final explicit Release step. No prior credential incident was found. Added a workflow regression and recorded H-066/D-044. Reconcile the current roadmap to show that bounded Glass controls are integrated and local artwork matcher/cache tests exist, with real CPH2531 image/provider quality still pending. Local checks pass Python 59/59, XML 24/24, Python/shell syntax, YAML and `git diff --check`. CI #335 passed Android instrumentation, R8 launch and synthetic screenshot capture; its verification job passed unit/app/benchmark builds, offline policy, size, notices and release-like privacy; Room export remains active. No APK; v0.1.272 remains the newest signed Release. Next: inspect #335's complete verification gates, commit/push the CI hardening, inspect all CI gates, then continue product/privacy/Glass/efficiency work toward one final signed APK. Actual CPH2531 evidence remains pending.


## 2026-11-29 — Resting Glass selection contrast

CI #335 synthetic Android 15 captures showed that the selected tab was semantically selected but its resting Glass pill was harder to see than the opaque fallback. Raised the fill from 20% to 28% and added a source regression. The baseline screenshot supports the diagnosis; the refreshed capture and CPH2531 appearance/performance remain unverified. CI #335 passed instrumentation, R8 launch, app/unit/benchmark, offline source, size, notices and privacy checks; Room export is active. No APK. Next: finish #335, rerun local verification and push the security/contrast batch for full CI.

## 2026-11-29 — Continue the integrated final-app batch

Completed inspection of CI #335 (`46235650745`): Android Xvid AVI frame + selected local SRT, R8 launch/screenshots, unit/app/benchmark assembly, offline/privacy/license and Room v1-v5 gates all passed; the all-ABI release-like proxy was 71,148,087 bytes. This run's Room schema artifact and test screenshots were reviewed. The local combined batch hardens CI checkout credentials, improves Glass selected-pill contrast, adds per-build-type ABI targets (Release arm64 only; benchmark arm64+x86_64), and verifies `.so` architecture/payload sizes from APK ZIPs. Routine CI does not build Release; the one distributable APK is built and checked only at the final signed-release gate, matching the user's instruction not to produce an APK for every small change. Local checks pass Python 62/62, Python syntax, shell syntax, workflow YAML, 24 Android XML files and diff hygiene. No Android SDK/Gradle here; new Android packaging and screenshot remain unverified; latest signed Release stays v0.1.272. Next: commit/push on main and inspect full CI, benchmark size/ABI output and refreshed Glass captures; continue all remaining product and efficiency fixes before one final signed APK. No CPH2531 result is inferred.


## 2026-11-29 — Continue after CI #336 Android pass

CI #336 (`46240237819`) passed 39/39 synthetic Android 15 cases, R8 optimized launch and screenshot collection. Visual artifact review caught the initial Glass-on screenshot before Compose's first frame; this is a test synchronization defect, not proof that Glass blanks during normal use. The local fix waits for the library title. Source review also found scanner/parser/playback extension drift: `.asf`/`.divx` could retain suffixes and `.sub` was indexed without a confirmed MIME/pair path. A shared extension/MIME policy is now used by scanner, parser, local-artwork detection, subtitle matcher and selected-tree playback validation; provider MIME routes share the same legacy mapping, and ambiguous `.sub`/`.idx` are excluded. Python 63/63, resource XML 22/22 and diff checks pass. Kotlin CI for this patch remains pending. The #336 verification job has passed ABI/size/privacy/license gates and is still on unchanged Room schema export/validation; the local patch is pushed for full CI #337 verification. No signed APK; latest Release remains v0.1.272. Next: finish #336, then push/verify this batch in #337 and continue reversible hide/restore catalogue management. Do not claim target-device appearance, FPS, battery or acceptance.


## 2026-11-29 — brrPlayer media/screenshot fix pushed; #337 verifying

The previous batch is `648f0c8bf8d87fa568185b82ae44e19054cdba25` on `main`. CI #336 (`46240237819`) has now fully passed all 39 Android 15 instrumentation tests, optimized app launch and screenshots, unit/app/benchmark builds, offline/privacy/license/ABI checks and Room schema v1–v5 validation. CI #337 (`46244244263`) is running on the new shared file-type policy and first-frame screenshot wait. Locally, Python 63/63, XML 22/22, `py_compile` and diff hygiene pass; Android/Kotlin is delegated to GitHub Actions because this workspace has no Android SDK or Gradle. No Release APK was made; v0.1.272 remains the latest signed release. After #337 screenshot review, implement per-title reversible hiding and a Hidden Items restore flow; all original files and resume data remain untouched.


## 2026-11-29 — Reversible hide/restore feature implemented locally

Committed `534eedfdbb3c09e6882319da3db0290f6a1db7c4` on local main. Details now offers explicit hide confirmation; Manage exposes hidden titles and restore. Room v6 stores only selected-tree/document IDs, validates videos and tree scope, retains resume state, cleans missing rows after completed scans, and clears hidden rows when leaving/forgetting the sole active tree. Scan and mutation operations serialize. Tests cover Room migration, hide/rescan/restore/stale/tree cases, failed/overlapping session operations and accessibility UI journeys. Local Python 64/64, 22 XML, YAML, SQLite query simulation, Python compilation and diff checks pass. No Gradle/Android SDK is present, so Kotlin/runtime verification is pending remote CI. No APK. Next: add detailed issue/decision/handoff records, push on main, review full Android+Room v6 CI and generated schema, then continue remaining final-app checks.


## 2026-11-29 — Hidden list performance and stress coverage

Follow-up `40625a127e68500008ed0dba5b30b77a1288b9d1` moves hidden title grouping away from the UI thread, tests hide/restore in a 1,000-item series-sized dataset, and asserts incomplete scans preserve hidden preferences. Local static checks remain Python 64/64, XML 22/22, YAML, SQLite query simulation and diff hygiene. CI #337 Android and R8/screenshot passed; reviewed Glass-on screenshot is populated. Its secondary verification is still active; #339 is queued for Room v6 and the new follow-up will run after it. No APK. Next: inspect all jobs/schema, repair, continue full app and final audit.


## 2026-11-29 — Move large-library playback selection to cancellable background work

Source review found that tapping a video triggered full-index identity lookup, subtitle candidate matching, and episode-neighbor parsing/sorting synchronously before the playback coroutine began. This could make Play feel stuck in a large library. Added a background `LocalPlaybackSelection` that keeps those operations on `Dispatchers.Default`, checks cancellation every 256 rows and returns only the chosen video, valid same-parent caption candidates, and local episode neighbors. The view model now starts its coroutine before that work. Added JVM selection/cancellation tests and a Python source contract. Local checks passed Python 65/65, XML 22/22, `compileall`, and `git diff --check`; Android/Kotlin/JVM CI remains pending because the selected Cloud executor detached during review; the change is recorded in the current main update for GitHub Actions verification. Latest v0.1.272 remains unchanged; no new APK or device claims. CI #337's secondary job is still active and #340 (Room v6) remains pending. Next: inspect #337 and the new full Actions run created by this main update; complete Android, Room v6/schema, offline/privacy, license and package-size verification.


## 2026-11-29 — Cancel obsolete playback selection work

Review of the new background playback selection found that a second title tap or closing playback only invalidated the generation token; it did not cancel the previous coroutine. That could waste Default-dispatcher CPU on stale requests. `LibraryViewModel` now cancels the previous selection job when a new title opens and clears/cancels it when playback closes or the folder changes. The Python source contract checks both paths. Local Python/XML/compile/diff checks passed before the cancellation assertion was added; the modified contract and Kotlin await CI because the executor detached. CI #337 is fully green, #340 is testing Room v6 Android cases, and #341 was queued for the first selection implementation. No APK; v0.1.272 remains latest. Next: inspect the freshest full CI and repair any failure.

## 2026-11-29 — Cancel stale playback-selection jobs

After the large-library selection change landed on main, review found that generation IDs suppress stale state writes but do not cancel obsolete work. The focused follow-up cancels the selection coroutine when a new title is requested or playback closes; folder changes flow through closePlayback. A regression contract covers both. This patch is included in the current main update but is not yet CI-verified; the earlier 65/65 Python result predates its new assertions. CI #337 passed; #340 was actively testing Room v6 and #341 was queued for the first selection change. Next: inspect all CI for this main update and the generated v6 schema, repair any failure, continue integrated audit. No APK or device-performance claim.


## 2026-11-29 — CI #340 hide-title accessibility race

CI #340 (`46246469920`) passed 46/47 Android 15 tests. The new hide-title test began scrolling immediately after opening the movie details sheet. Failure diagnostics had only the sheet close button in the accessibility tree; details content had not appeared. Added the same bounded wait used by other details tests, waiting for `Aurora` after each sheet opening before scrolling. This is test-only; production UI remains unchanged. The secondary job was skipped, so Room v6 schema/privacy/license/size remain unverified. CI #341 is running c757a9d without the newer explicit playback job cancellation in `4ccdea8`. Next: push the synchronization fix and all records to main, inspect a fresh full CI and exact Room schema, fix findings and continue integrated audit. No APK.


## 2026-11-29 — Hide-title test still chose a clipped Home item

CI #341's failure snapshot was more specific than #340: the app stayed on Home, where its title card extended behind the collapsed dock. The first correction waited for `Aurora`, but Home itself already exposes that title. The test now selects Movies, checks selected semantics, opens the fully visible grid result, and waits for the unique “Play video” details action before attempting to scroll. After dismissing the first confirmation, it reuses the already-open details sheet for the confirm path. No production UI change. Both #340 and #341 passed 46/47; both skipped the verification/schema job. #342 (commit `4ccdea8`) was canceled when #343, the first insufficient wait, became the newer queued run. Next full Actions run must validate the corrected navigation together with playback cancellation and Room v6 schema. No APK.


## 2026-11-29 — Add exact Room v6 schema log output

Both Room v6 feature runs skipped secondary schema verification after the hide-title Android test failed. CI's strict v1–v6 verifier already validates generated table/field/primary-key shape, but only places the snapshot in a ZIP artifact. Added a delimited print of the exact generated v6 JSON immediately after those assertions, plus a static Python contract. This should allow review and byte-for-byte check-in without hand-authoring generated Room output. No runtime/app behavior or privacy changes. CI #344 (`46250836504`) completed with 46/47 Android tests. The corrected Movies-grid route opens Details, but a generic swipe dismisses the sheet before the hide action. The accessibility tree after failure shows the underlying catalogue; no production defect is confirmed. The details sheet now exposes a pane title, and the helper scrolls only its accessibility scroll action; test diagnostics include pane/scroll nodes. CI #345 (`46252459380`) is running its older parent and will not be canceled; the follow-up run will include this pane fix. Next: inspect the new full run, export/check in exact v6 JSON after passing schema/privacy/license/size checks, and continue the integrated audit.

## 2026-12-04 · Phone redesign execution
The user authorized the 17-batch design with folder selection as the entire setup, keyless TVmaze credits for confirmed series, and one signed release after checks. Implemented original brrPlayer layouts with brrMusic-derived control material and motion. Preserve manual correction, offline local playback and the signed upgrade identity. Live Movie/TVmaze source coverage and physical Reno10 performance are separate from emulator evidence.

CI 47267589024 completed successfully and published the signed redesign as brrPlayer v0.1.392. Verified public download and signing continuity with v0.1.390. The user can retain the same installed application identity. Real-device installation and motion/keyboard checks remain pending.

The v0.1.395 polish release responds to the raised glass tab reference, dock edge behavior, abrupt detail transition, missing credit portraits, repeated Browse covers and English audio default. Emulator suite and signed release gates passed. The Backdrop source carries the 2.0.2 shader correction with local capture optimizations. Refer to DEVELOPMENT_LOG.md for checks and device gaps.

Published v0.1.397 with Backdrop 2.0.2 as the renderer, clearer glass and spring interaction, plus playback-menu readability. Verified the signed APK and all release gates. The Reno10 hardware check is still pending.

## 2026-12-07 — Resume implementation toward the Obtainium release

The user authorized working through tool and CI failures until the finished APK is downloadable. Recovered the local Android build, confirmed authenticated Actions dispatch, and pushed the stronger live center control and offline playback test adjustment. Published release verification is still pending. Continue with nested Cast & Crew verification and the title and playback transitions.

## 2026-12-07 — Obtainium release verified

The user asked to continue through all tooling and CI failures. The signed update passed the emulator install and in-place update and the public download was verified as v0.1.432. Physical Reno10 CPH2531 install, optics, frame pacing, codecs, thermal and battery checks remain pending. Static screenshots covered representative routes and controls. A full accessibility and motion sweep, recordings at a measured refresh rate, and a spatial Play/Resume expansion remain open.

2026-12-07 — Inspected the four original recordings that arrived and continued the authorized brrPlayer UI implementation. CI 47865542780 passed verification, offline playback and all 64 Android 15 tests across three shards after retrying only the shard whose emulator disconnected. The synthetic glass interaction regression passed. Frame review added G28 for center dock collapse/rejoin. Source review found a cancellation cleanup gap; commit `531627fd222da5b6971194046fb9205923ebec4d` adds finally cleanup and an ACTION_CANCEL screenshot assertion. Its first API upload truncated files at base64 padding boundaries; CI caught four static-source failures, and the full file contents are being restored before rerun. Two requested originals remain unavailable; no Reno10/60-FPS result is claimed.


## 2026-12-07 — Continue brrPlayer reference-fidelity implementation

The user confirmed two recordings could not upload and directed continuation from the master prompt without delay. Four original clips remain the direct evidence set. Corrected main is `c19c3283b75282550cba3f34014883340fd816ce`; CI 435 (`47872052893`) completed green across source/JVM, offline local playback, three Android 15 shards, R8 launch, Room, ABI/16 KiB, privacy/license and screenshot jobs. The earlier API transfer truncation was caught and repaired. Source comparison found G18 already had a progressively masked live backdrop blur but both fresh and missing-key preferences defaulted it off. Follow-up defaults it on, preserves explicit off, and adds default/migration assertions. Python 79/79, bytecode compile and diff hygiene passed locally; Android CI pending. Physical Reno10 optics and P95/P99 remain unmeasured.


2026-12-07 — brrPlayer G18 CI 436 completed successfully on `84ea12b9f8dd843f795ac035394f2f62000b6ad8`: source/JVM, isolated offline playback, Android 15 shards 0–2, optimized R8 launch, Room v1–v6, ABI/16 KiB, native license/privacy and screenshot collection passed; push-only run skipped signing/publication. G08 tint-follow patch is locally verified by 79 Python checks, Python bytecode compilation and diff hygiene; Android test awaits its commit CI. The two unavailable recordings and physical Reno10 profile remain open.


2026-12-07 — G08 commit `ecdf4d7f66f23eba81f8b31e573499f6caac898c` passed Android CI 437 (`47879232696`, attempt 2). All 65 Android 15 tests passed across shards (26+23+16) after shard 1 emulator disconnection was resolved by isolated retry. Tint-follow screenshot inspected; cyan moves to Movies while Home remains neutral and committed. ARM64 development APK run 25 passed. No signing/publication. Next: implement and test G21 Search material morph; spatial partial-glyph accuracy, two missing recordings and Reno10 profiling remain open.


## 2026-12-08 — Resume brrPlayer after interrupted Work session

Fetched actual `main` at `ff6609c7a954deae4f5b86aeab707edd486ff73b` and fast-forwarded the local `23307b8` checkout to `33ad3f08eb4423a3da7419bd11a069f039070f95`. Preserved then compared the pre-existing dirty workspace; implementation edits duplicated the intervening GitHub commits. Restored the full historical `DEVELOPMENT_LOG.md` after finding prior remote Search updates had truncated its history. Inspected Android CI 445 job log and shard-2 artifact `16134579254`. Exact test failure: Search field `resting=148 floating=148`; screenshot after scroll shows rows moved and lens absent while semantics bounds stayed stale. Source now collects `LazyListState.layoutInfo` via snapshotFlow. CI 446 is in progress and ARM64 run 31 succeeded. Python 79/79, py_compile and diff checks pass; no local Gradle/SDK/device. Next inspect CI 446; capture item/list/overlay/inset coordinates if it fails, then continue other acceptance requirements. Release remains v0.1.432; physical Reno10 and missing reference clips remain open.


## 2026-12-08 — G21 coordinate tracing after CI 446

CI 446 (`47995065814`) falsified the snapshotFlow-only source correction: Search test remains `resting=148 floating=148` and artifact `16138223831` again shows result rows moving with no visible lens while accessibility bounds are stale. Shards 0/1, source/JVM, Room and offline playback passed; ARM64 run 31 succeeded. Added debug-only coordinate tracing for LazyList item offset, list/anchor/overlay root and window positions, requested placement, and status inset, and added the log tag to CI artifact capture. The specific transform/clipping cause remains open until the trace. Next inspect it before another geometry edit. Python 79/79 and diff checks pass; no local Android SDK/Gradle or Reno10. Release remains v0.1.432.


## 2026-12-08 — G21 failure traced to the wrong UI route
CI #455 repeated `resting=148 floating=148`, but source inspection established that the test launched legacy `LocalLibraryContent`, whose Search field is fixed above a separate scrolling results list. Artifact 16142627193 confirms that layout; the production `Cinema` debug overlay never ran, explaining absent coordinates. G21's instrumentation now targets production Cinema with a synthetic seeded library and matching edge-to-edge system bars; this correction is awaiting Android CI. CI #455 shard 0 also fails N02 while locating Film 9; diagnose from the artifact/test path. Current remote main at investigation start: 35b897a02a572ba381e792c0ff8559c798452532.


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

Actual fixture screenshots and scoped G01–G14/G25–G27 dispositions are recorded in docs/BATCH_2_CLOSEOUT.md and the UI acceptance ledger. The only delivery gate is owner manual device-apk.yml dispatch (main, cold=false, sign_device=true); inspect terminal jobs, signed artifact and actual hash/certificate before claiming delivery. Reference and handset validation remain open. No Batch 3 work or production release.


### 2026-12-10 — Owner-authorized signed Batch 2 development APK request
Owner explicitly requests agent obtain signed APK rather than manual dispatch, superseding prior manual-only handoff for this checkpoint. Use the previously successful Batch 1 one-shot dispatch pattern, restricted to exact verified documentation head 58ec3b9d5b0a6d0355369554e5adb8e6ded07c24 and exact commit message. Isolated no-checkout job has actions:write/contents:read and ephemeral GitHub token, no signing secrets; requests unchanged device-apk.yml on main with cold=false, sign_device=true. Current application and tests identical to green CI #488 (76/76 Android, 107/107 Python). Workflow-only addition will also trigger ordinary push CI; no gate skipped. No production release. Inspect exact dispatcher and signed device run, verify actual APK hash, package/version and permanent certificate, record evidence and remove inert dispatcher after terminal result. Batch 3 implementation not started; next scope G15–G17/G28 only after delivery checkpoint. Physical Reno10/reference acceptance still pending.


## 2026-12-10 — Revised Batch 2: permanently signed development APK delivered

Owner-authorized one-shot dispatch run 48503757138 passed; existing [Fast ARM64 device APK #39](https://github.com/Batmancpu/Player/actions/runs/48503788939) completed SUCCESS (workflow_dispatch, main, cold=false, sign_device=true, source 25045a08fce5ac9c6a60c6c528ecaeea80ebded9). Both build job 149004402528 and isolated signing job 149006432782 passed. No production release. Signed artifact [16382646138](https://github.com/Batmancpu/Player/actions/runs/48503788939/artifacts/16382646138) contains brrPlayer-dev-arm64-39.apk, package com.mangoloads.player.dev, versionName 0.1.39, versionCode 39, ARM64 only, 21,050,894 bytes. Actual APK SHA-256 `0ac8a8c98b51d58375e602539a48367be14921bd96de0ae7e11cd4486aecbf9b`; archive digest `1d9ad1562eb53361a7ca35973357470c5c8cd41366e86a80cb5b24456fef9100`. Downloaded actual archive, checked ZIP digest and SHA256SUMS, extracted APK, confirmed native ABI and matched V2/V3 signer certificate DER SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`; workflow apksigner cryptographic verification, identity/manifest, ABI/native notices and 16 KiB alignment passed. No local apksigner binary; independent local certificate extraction is not a separate full signature verification. APK provided directly to owner. Existing production and signer policies unchanged.

Verified application source is identical to CI #488 (76/76 Android, 107/107 Python, all seven jobs). Parallel ordinary CI #489 (48503757189, same APK source SHA) was still active at latest poll; native, fixtures, app/Python/JVM/Room, isolated offline and shard 1 passed; shards 0 and 2 running. Remove exact-predecessor one-shot dispatcher now that signed workflow succeeded; existing ci.yml automatically triggers on workflow removal, not a product change. Do not duplicate manually; inspect terminal #489 and cleanup push CI before new product changes; if failed inspect actual logs and distinguish source from infrastructure. Physical Reno10 profiling and exact original-reference acceptance remain open as documented; signed development install is not production package upgrade. Revised Batch 2 signed delivery complete. Batch 3 prep recorded in docs/BATCH_3_PREPARATION.md; no Batch 3 source implementation in this commit.


## 2026-12-10 — Owner requires production GitHub Releases at every completed batch

Owner's standing delivery rule (2026-12-10): every completed engineering batch must deliver a publicly visible GitHub Release containing the permanently signed production ARM64 APK for `com.mangoloads.player`, with a monotonically increasing versionCode, the existing permanent certificate, and Obtainium-compatible asset naming. A `.dev` APK or Actions artifact alone does not satisfy delivery. This authorizes production publication at completed batch checkpoints, not every edit or failed/unverified run. Preserve all existing integrated verification, signature, upgrade and publication gates. Use existing `ci.yml` with `publish_release=true` and empty instrumentation selector; when direct dispatch is unavailable, use the prior narrow owner-authorized one-shot dispatcher pattern and remove it after completion. Verify actual release/tag, APK identity/hash/certificate and asset link before marking delivery complete. No routine manual owner dispatch request when the existing one-shot method works.

Batch 2 correction: previous development APK #39 is optional only and does not meet this requirement. Latest public release v0.1.478; CI #488 and #489 both terminal success, #490 cleanup CI active at latest poll. Main application unchanged. Request the established one-shot release dispatcher on exact parent 87f4da3b36c5d02abaa2889fb1f41f9d58c1bf4a; dispatch existing ci.yml, no changes to production code/tests/signing or publish conditions. Poll dispatcher and release CI, verify release asset, remove inert dispatcher and record final results. Batch 3 remains preparation only.


## 2026-12-10 — Batch 2 production release verified; Batch 3 authorized

This current checkpoint supersedes all earlier pending-release or manual-dispatch statements. Live starting main `e11ab466b09ba2f797a5ae0a57d13ca9af200ae8` differs from verified production source `8e63e435b4965b0e8f7aa409710811216eb3fee9` in documentation only. [CI #489](https://github.com/Batmancpu/Player/actions/runs/48503757189), [#490](https://github.com/Batmancpu/Player/actions/runs/48504975944), [#491](https://github.com/Batmancpu/Player/actions/runs/48505679239) and [production #492](https://github.com/Batmancpu/Player/actions/runs/48505714572) are terminal success. #492 all seven integrated verification jobs, isolated signing, signed ARM64 install/upgrade and publication passed. Published [v0.1.492](https://github.com/Batmancpu/Player/releases/tag/v0.1.492), [brrPlayer-release-492.apk](https://github.com/Batmancpu/Player/releases/download/v0.1.492/brrPlayer-release-492.apk), production package com.mangoloads.player, versionCode 492, asset 859531243, 21,050,894 bytes. GitHub asset digest and release notes both report SHA-256 `fc1f06a07e3b1f15166f7e5f3499f766f0229931d38523f0c5cd5b6c17597960`; release notes report permanent certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. Independent APK-byte download not performed in this session. Remove completed exact-predecessor .github/workflows/batch-2-release-request.yml; no change to ci.yml, signing or app/test source. Ordinary push verification may run for cleanup; do not dispatch production again. Owner now authorizes Batch 3 only, G15–G17/G28 and applicable G25/G26. Next checkpoint A: actual CinemaDock continuous geometry, preserving ExpandedTabs lower material capture and selection lens; deterministic geometry and production fixture evidence required before checkpoint B. Original reference videos and physical Reno10 unavailable in current runtime; local git checkout fails GitHub DNS. No Batch 3 acceptance or new APK yet.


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


### 2026-12-11 — Batch 4 integrated engineering verification passed; production release requested
CI #510 (48731386091, exact fec33f57a8c505c48c890b847f01caa6fa60f3e9) terminal SUCCESS. All eight required push jobs passed: 112/112 Python checks, JVM, Room schemas, native and owned fixture validation, Android shards 36+23+22+1=82/82 and isolated offline 1/1 =83/83 total, optimized R8 startup. Shard 0 job 149801778379 records actual paired blur inset 24px, density 1.0, measured bands 58→29px, source changed rows 54→27px; poster source and return identical Rect(166,283–302,524), parent Dock scroll 7:243. Artifact 16495405983 downloaded; inspected single-frame raw/legacy/half pixel evidence. Home, Movies, Shows and Search mandatory dock journeys passed; no failed or skipped instrumentation cases. Previous #509 failure was a measurement race, not a rendered blur failure. No production change since successful localized glass implementation, no disabled test. Physical Reno10 frame-time, exact reference appearance, cutout/rotation/alternate navigation acceptance remain limitations. Latest release independently checked v0.1.500. Standing owner authorization requires production ARM64 publication after batch verification, so add one-shot .github/workflows/batch-4-release-request.yml using prior verified dispatcher, exact predecessor and commit message guards, current-head check and duplicate detection, actions:write/contents:read only, no checkout or signing secrets. Existing full ci.yml unchanged. Next verify dispatcher and full production workflow, certificate, in-place upgrade and public release asset before declaring delivery; remove inert dispatcher after completion. No Batch 5 work.


## 2026-12-11 — Batch 4 production closeout and Batch 5 authorized preparation

Production [v0.1.512](https://github.com/Batmancpu/Player/releases/tag/v0.1.512) is published at 07:25:15 UTC; source `10b6d62202fe20a07f75135b842e850afa4a4f99`, CI #512 [48733000959](https://github.com/Batmancpu/Player/actions/runs/48733000959), all 11 jobs succeeded. APK 21,050,894 bytes, GitHub asset SHA-256 549f54c06a754219960cf098445a0bfe2705eb13694374ff5d3d7051bb5c8547, permanent signer SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf confirmed in signing job 149815808932. Signed installation/upgrade job 149815930394 passed, artifact 16497615111; publication job 149816963541 passed. Asset digest and signing logs verified remotely; no independent local APK inspection. #511 job 149806848181 logs show two Search IME-settling assertions and two optical zero-change assertions (0 > 0 > 0 and changed=0); underlying cause remains unresolved despite #512 success. Remove completed one-shot dispatcher; no application or release gate changes. See docs/BATCH_4_CLOSEOUT.md and docs/BATCH_5_PREPARATION.md. Owner reports current Liquid Glass looks and behaves worse than earlier brrMusic-derived implementation with preferred defaults; engineering success is not visual acceptance. Defer broad renderer restoration/redesign. Batch 5 N01–N04 and offline Settings Updates history are authorized, not yet implemented. Cleanup CI pending. Next: obtain exact cleanup push run, require terminal success, then inspect Cinema shared-transition and artwork lifecycle for checkpoint A; do not publish until full Batch 5 verification. Local checkout unavailable (GitHub DNS failure), no local Gradle/ADB or physical handset/reference recording available in this execution.


### 2026-12-11 — Batch 5 checkpoint A1: exact poster navigation edges (CI pending)

Cleanup CI #513 (48756989817, source 5952f4828ff88cf4fb03195559a4a386ef183ebd) terminal success; all eight ordinary verification jobs passed, signing/upgrade/publication correctly skipped. Latest production remains v0.1.512. Source review of Cinema.kt, CinemaPresentation.kt and CinemaFileManager.kt confirms slot keys for featured, recent, Home shelves, destination grids, related titles and files. Concrete defect: title-keyed posterLinks map overwrites earlier source when related navigation cycles A→B→A, so back can lose the original edge; hero matching also previously compared only title rather than complete route. Extract CinemaPosterTransition.kt with exact source/destination route and immutable per-navigation-edge stack. Match both route and slot, use exact link as Compose shared content key, unwind stack only for matching route pairs; reset stale links/history at new root or hidden-title exit. Missing/mismatched/recreated link takes bounded 160ms detail fade (no animation for reduced motion); existing 260ms shared-route fade and SharedTransitionLayout, scroll states, artwork and dock rendering retained. Added three JVM tests (16 assertions) and Python integration source guard; independently compiled exact helper blob f0f76dc1daff0a2f7964db9056dfe1b81124a364 with local kotlinc and passed 14 standalone checks. Android compilation, real intermediate frame geometry, offscreen/clipped endpoints, crop/corner interpolation, asynchronous artwork continuity and repeated-title runtime navigation still unverified. No claim of A completion. GitHub DNS prevents clone, Gradle/ADB absent; use exact push CI and existing production fixtures. Next obtain exact push run, monitor terminal outcome; then add production duplicate occurrence/rapid Back visual fixture and correct bounds/artwork lifecycle. Full original private recordings and physical Reno10 remain unavailable. Owner Liquid Glass dissatisfaction remains deferred. No new APK or Batch 6 work.


### 2026-12-11 — CI #514 failure isolation and boot readiness correction

CI #514 (48763589211, source 94fd0e9ee8f1f38aa5602debd274ee82587db973) terminal failure: seven of eight required ordinary jobs passed, including 113 Python contracts, application/JVM/Room verification, all app/instrumentation Kotlin compilation, isolated offline playback, shards 1/2/3. Shard 0 job 149909993225: 22/36 passed, 14 failed, no skips. Retrieved artifact 16513565483 and inspected exact XML, emulator log and ANR record. The first recorded OS ANR is Pixel Launcher (com.google.android.apps.nexuslauncher) at 10:31:04.586 UTC: "Input dispatching timed out (Application does not have a focused window)." Instrumentation did not start until 10:31:42.716 UTC. The poster-return test and numerous unrelated UI cases were blocked by the persistent system ANR dialog, not a demonstrated poster-geometry assertion. Other failures include transport header, optical measured bands 58/29px but changed rows 146/146, and fallback selected identity. Emulator 37.3.10.0/gfxstream swangle logs repeated invalid color buffers; app crash log and host dmesg empty. Exact GPU defect and any independent app assertion cause remain unestablished. Do not conclude #514 validates A1 runtime or that every historic failure has the same cause. No production change in this correction.

Concrete harness defect: boot_completed and package-manager readiness alone permit UI work before launcher focus; previous immediate injected KEYCODE_MENU may dispatch input too early (causality not proven). Replace it in mandatory UI instrumentation startup with scripts/wait_for_android_ui.py: resolve the real HOME component, request keyguard dismissal through WindowManager, require focused window AND focused activity for three consecutive samples, require no boot ANR before and at acceptance. Only a rejected pre-test boot may get one fresh wiped emulator attempt, after previous process and ADB device have exited; preserve each rejected boot's ANR/window/emulator logs. No retry after test execution, no assertion weakening, no test count/selection changes, four required shards and isolated offline/upgrade/signing gates unchanged, swangle unchanged pending evidence. Local exact helper/test blobs 5f602eacb8318608ac3fbdd28120069f43885a19 and 1cf50cd26126fd612e7e40b6b4e93aa0e5c63ad2: five mocked readiness tests passed; added workflow source contract. Actual emulator startup and integrated CI still pending. Owner frustrated by recurrent failures; prioritize durable CI repair, preserve raw evidence, investigate any recurring GPU/IME/optics separately. Next monitor exact push CI to terminal; if new failure, inspect readiness and test artifacts, do not blindly rerun. Once green, continue Batch 5 A2 geometry and runtime duplicate/rapid-Back evidence, then B/C/D. No new APK, no Batch 6.


### 2026-12-11 — Batch 6 engineering and production delivery (v0.1.520)

Owner-authorized playback-first Batch 6 supersedes the earlier allocation where necessary; retain the original N05–N10 navigation/sheet intent and defer broad Liquid Glass work. Baseline v0.1.517 (5cf96391bad4587d21865f3c4a80550c7d2229d2, CI 48779451857). Batch 5 reconciliation found exact poster edges already implemented, missing Settings history and premature two-second opening-art expiry. Implemented offline history of six verified preceding production tags (517, 512, 500, 492, 478, 432) plus installed-version changes, no invented dates; first-frame/error/end artwork policy, reduced-motion handling, bounded controls, scrub cleanup, captured Play/Resume origin and reverse overlay, saveable poster-link stack, stable shelf/search restoration, identity-keyed artwork/preview, serialized resume reads/writes, session isolation, live supported-track selection and fixed sheet headers/scroll. Existing SAF/local playback, true-top dock policy and native anchored menus preserved. Source commits 1f5e01f0ff5fc3a5c07ccc04a271949052155b82, 465dba3280abc2829049282e5a9293a4830ce959, 67ccb536ae3034facd3940f047a6292f487e48be. New JVM tests and Python source contracts. CI #518 (48791704695) and #519 (48792775018) succeeded; integrated production CI #520 (48793836642) completed SUCCESS: native 150013633580, verification 150014027334 (123 Python checks; JVM tests; Room v1–v6; offline native policy; optimized ARM64 release and notices), sign 150016871073, publish 150017153891. Optional emulator/SAF/offline device jobs skipped by permanent owner policy; no workflow or signing policy changes in Batch 6. Release v0.1.520, versionCode 520, com.mangoloads.player, 21,083,662 bytes, asset 865578041, published 13:43:37 UTC. Release tag independently resolved to exact source commit. APK SHA-256 ff32615c155ce794346372f98e423fdc359ccb9e9c9186619eee494064e47835 matches signer job output and GitHub asset digest; permanent v3 certificate SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf matches baseline. Public release https://github.com/Batmancpu/Player/releases/tag/v0.1.520. Evidence is remote CI and release metadata, not independent binary installation. No physical handset, FPS, exact reference fidelity, intermediate frame, offscreen/clipped return, all gesture/track scenarios, signed upgrade or optional instrumentation acceptance claim. The complete original N05–N10 visual/runtime acceptance and Batch 5 visual acceptance remain open. No new release needed for documentation. See docs/BATCH_6_CLOSEOUT.md and docs/BATCH_7_PREPARATION.md. Backfill canonical records with this closeout; implementation commits carried contemporaneous docs/BATCH_6_CHECKPOINT.md. Stop at Batch 7 handoff.


### 2026-12-11 — Batch 7 engineering and production delivery
Owner instructed direct execution without a prompt. Scope V01–V08/V13: typography, iconography, Home/spotlight, Continue Watching, shelves and Search. Baseline v0.1.520 source 67ccb536ae3034facd3940f047a6292f487e48be. Implemented explicit shared type metrics (Android SansSerif), two original vector symbols, responsive catalogue/genre columns and shelf widths, fixed Home header, stable title/logo slot, higher contrast spotlight controls, source-linked local playback entry, full resume selection independent of limited recent shelf, truthful progress/episode labels, working Movies/Shows browse actions, recent Search rows and filter-specific empty state. Added actual v0.1.520 to offline update history and current source changelog. Preserved dock true-top policy, existing playback, privacy, dependencies, workflow, signer and deferred broad Liquid Glass redesign. Implementation commit 4b100fb44f23e1e2d64029fb2ee2153e67b92f25; CI #521 (48803667659) 127 Python checks passed, compileDebugKotlin failed due to Related shelf positional callback mismatch (Cinema.kt:1111). Corrected explicitly with onOpen named argument, restricted genre filter to Search, and added source guards in 0b100d355316c4bac03ffb894c8fb503bfa433d9; no blind retry or weakened check. CI #522 (48803909710) terminal success: native 150050298619, verification 150050809489 (127 Python checks, JVM and Room, NextLib offline policy, optimized ARM64 APK and notices), sign 150054892648 and publish 150055091373. Optional emulator/SAF/offline-device jobs skipped by unchanged owner policy. Actual public release v0.1.522/versionCode 522, com.mangoloads.player, ARM64, 21,083,774 bytes, asset 865810514, published 14:44:44 UTC. SHA-256 7844cc7d4dbfec9d0ad97b03f901da0603a051f775330412e4ea0c9c39e845b5 matches signing-job output and GitHub asset digest. Permanent v3 certificate SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf. Tag resolves to exact verified source. No independent APK installation or physical-device, FPS, optical fidelity, type/icon measured screenshot, large-font runtime, gestures or upgrade acceptance claim. See docs/BATCH_7_CLOSEOUT.md and docs/BATCH_8_PREPARATION.md. Stop before Batch 8 implementation.


### 2026-12-11 — Batch 9 final engineering production delivery
Owner authorized final Batch 9. Baseline v0.1.523; implementation d4e81990751300c788b45fcb8e88250f3e770253. Off-main SAF artwork provider/metadata parsing, cancellable catalogue construction/search, file-filter computation before lazy composition, filter loading/empty state, reversible file-manager hide confirmation, superseded hidden/resume load cancellation, same-tree resume retention, hidden loading/error/retry; verified v0.1.523 history. No dependency, manifest, schema, decoder, signing, workflow or Glass renderer change. CI #525 (48828143538) failed one of 133 source checks due to an obsolete Back text selector; corrected source assertion without removing coverage at 608bca6f34e1aee3dcea248c8b1b726683adcc8d. CI #526 (48828658093) terminal success: native 150136730556; verification 150137267635 (133 Python checks, JVM, Room v1–v6, offline policy, optimized ARM64 APK, 5 app/7 NextLib notices); permanent signing 150141040834; publication 150141328316. Optional emulator/SAF/offline-device jobs skipped per standing policy. Public v0.1.526/versionCode 526, com.mangoloads.player, arm64-v8a, 21,116,654 bytes, asset 866305894, published 2026-12-11T16:53:04Z. APK SHA-256 ba1968d02483fbbf0ba18eef858bf1a338c1e2295bdfc34f706847146a014da7, matches signer output and public asset digest. Permanent v3 certificate SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf. Tag resolves to exact verified source. Nine engineering batches delivered; physical/reference acceptance remains open. No independent APK installation, frame-timing, optical fidelity or physical acceptance claim. Broad Glass redesign remains deferred per owner direction; track unresolved work in issue #9. See docs/BATCH_9_CLOSEOUT.md.


### 2026-12-11 — Additional Batch A static hero engineering checkpoint (unverified)
Owner authorized A01–A05 only; no Batch B. Live baseline main aadf150c7a6c786dee4120b937de25fb99ff93e0, production v0.1.526/CI #526. Tall heroes requested wide art; Home used heavy shading, Details combined existing source blur with heavy scrim, and top mask held full blur for 60% of its band. Added portrait hero role, bounded off-main read-only header probes, decoded orientation check, approved poster and frame fallback, shared replaceable artwork slot, normalized source runout and restrained contrast, full-band top falloff. JVM/source regression coverage and owned optional paired Android fixture added. No workflow, signing, identity, provider, dependency or navigation policy change (edge activation adjusted for hero). No local Android SDK/handset or owner photographs in this session. CI and rendered evidence pending; no final acceptance or new release claimed. Next inspect exact push CI, correct failures, verify fixture where available, and use existing signed publication gate only when engineering checkpoint is complete. See docs/ADDITIONAL_BATCH_A_CHECKPOINT.md.


### 2026-12-11 — Additional Batch A kernel refinement and gated production candidate
Initial source checkpoint acde54330ad469cd8d43a66727a73beec5209111, CI #527 (48834242653): native preparation and regression fixtures succeeded, Room export succeeded, JVM verification still in progress at observation. Independent readback passed the three new source contracts. CPU stripe model identified residual resonance in the initial 13-tap shader; use normalized 17 taps with staggered sample radii and add coefficient/stripe-energy regression. Model shows preserved sharp top and reduced synthetic stripe edge energy near the bottom; this is not Android GPU evidence. Queue the existing production pipeline via its authorized push marker; signing and publication depend on successful verification of this exact candidate, with no mandatory emulator. No release or physical acceptance claimed yet. Prior records are historical checkpoints. Batch B excluded.


### 2026-12-11 — Additional Batch A production delivery, visual acceptance pending
CI #527 (48834242653) succeeded on initial commit acde54330ad469cd8d43a66727a73beec5209111: 136 Python checks, JVM tests, Room and offline checks; release build/sign/publish skipped. Refined production source 0136f9b1161314057b3d2379ad189931effd0028 passed CI #528 (48835021162): 137 Python checks including numerical stripe response, JVM tests, Room v1–v6, NextLib offline policy, optimized ARM64 compilation, unsigned APK validation, permanent v3 signing and release publication. Optional synthetic Android/emulator/SAF/offline playback device jobs were skipped (not passed); no physical-device or GPU performance acceptance. Published 2026-12-11T17:27:40Z: v0.1.528/versionCode 528, com.mangoloads.player, 21116654 bytes; APK SHA-256 326cb0115af2219de43064498ca3221adc38adbb95111047b8e40b8bed425e35; verified signer SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf. Asset digest and release target matched signing log and source. Release https://github.com/Batmancpu/Player/releases/tag/v0.1.528 ; APK https://github.com/Batmancpu/Player/releases/download/v0.1.528/brrPlayer-release-528.apk . A01–A05 implemented and production engineering delivery complete; issue #9 remains open for physical visual acceptance and other existing requirements. No original checklist statuses silently promoted. Photographs not attached here; observations only; CPU synthetic model at 20% height retained 100% edge strength, at 82% height 50.0%, at 94% 44.3% (not Android rendered evidence). Confirm portrait composition, bright-artwork/status legibility, lower runout, offline fallback and playback/navigation on handset. Batch B not started. No CI workflow or signing policy modifications.


### 2026-12-11 — Additional Batch B production delivery; visual acceptance outstanding
CI #534 (48844154873) completed SUCCESS for exact source cd713d543d9373406713a198494c400f729aa36e: native 150191840532; verification 150192448852 (144 Python checks, JVM, Room v1–v6, pinned NextLib offline policy, optimized ARM64 build and package/privacy/license validation); permanent signing 150196698328; publication 150196927209. Optional synthetic media/emulator/SAF/offline-device jobs skipped per standing policy, not passed. Release v0.1.534/versionCode 534, com.mangoloads.player, arm64-v8a, 21,133,038 bytes, asset 866629571, published 2026-12-11T18:17:18Z. APK SHA-256 83996645a01b56252e346bc66af4801d395f37f2fc01b52b967fe07e9d70e422; permanent v3 certificate SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf. Verified release tag, asset digest, CI signing and publication logs; no independently downloaded binary/installation check. [Release](https://github.com/Batmancpu/Player/releases/tag/v0.1.534) · [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.534/brrPlayer-release-534.apk). Shared UniversalPlaybackPresentation and capability-aware PlaybackController/Media3PlaybackBackend, explicit VideoGlassMode, 60% compatibility tint (88% accessibility fallback), shape-normal circular/capsule displacement, nine-tap normalized source filter, restrained live tint, local Video menu diagnostics and surface retry checkpoint; Settings includes actual 528. #532 numerical tiny-patch failure verified in job 150187904244; epsilon correction and 25×101 sample sweep passed in #534. Earlier failures #530–533 and corrections recorded in checkpoint. No new remote playback or trailer discovery, no change to Batch A hero, package, native decoder policy, workflow or signer. Actual GPU comparison, physical handset performance, HDR/software texture parity, exact iPad likeness and owner acceptance remain unverified. No original visual acceptance requirement promoted. See docs/ADDITIONAL_BATCH_B_CLOSEOUT.md and docs/ADDITIONAL_BATCH_C_PREPARATION.md. Stop before C until separately authorized; next action is physical visual and playback checklist or owner-authorized C.


### 2026-12-11 — Owner consolidated post-B programme (documentation only)
Batch B delivered v0.1.534, CI #534 (48844154873), source cd713d543d9373406713a198494c400f729aa36e; live release verified. Owner requests durable context for any AI agent. Read [authoritative C–I programme](/docs/ADDITIONAL_PROGRAMME_C_I.md), [detailed batch specification](/docs/ADDITIONAL_PROGRAMME_C_I_SPEC.md) and [visual contract](/docs/ADDITIONAL_PROGRAMME_VISUAL_CONTRACT.md). C diagnostics/volume/silent scans/cache/resume frames/backup/encrypted history recorder; D latest compatible brrMusic material and owner defaults, existing collapse with subtle elastic overshoot, reference icon/accent/Google Sans/profile rim/AMOLED/hero corrections and deliberate iOS-like motion; E artwork, paced two-English-subtitle downloads, scoped preferences, watched/recent/editions/metadata locks/seek; F authorized trailers/live blurred extension; G intro/outro tap-only Skip/chapter/next; H audio delay/crop/refresh/quality/system battery saver (not independent 21%)/thermal/3s playing 5s paused; I brrMusic-derived Replay, archive independent of removed media. No PiP/sleep timer/AI subtitle generation/timeline previews, speech sync deferred. Read-only default, optional file deletion only after explicit write grant and confirmed design; no media upload or unauthorized platform extraction. Original history retained; old C trailer scope moves to F. Docs-only, no app/workflow/signing changes or new APK; physical acceptance outstanding. Next: verify live state and start C only on explicit implementation instruction; follow standing delivery/polling protocol.

## 2026-12-16 — Private reference comparison and next implementation handoff

The owner requested planning only, with GitHub instructions for a later Work session. Compared the supplied Apple TV and Android recordings, copied post-relaunch diagnostics and 1148 versus reviewed main. Recorded the observed crash dialog and a separate controlled startup race. Added the [phone fidelity and trailer recovery](docs/phone-parity/README.md) directive, launch prompt and acceptance cases. No private recordings published, app change or release. Next after GO is J0.

### 2026-12-16 — Phone parity implementation checkpoint

GO received for J0–J7. Baseline c8858cc, production 1148. The current work adds a retried wrapper acknowledgment, bounded clock-progress detection, renderer invalidation and a private preview incident marker, plus profile menu and recovery controls. Focused Node/Python trailer checks pass locally. Full host checks lack the pinned NextLib submodule and Android SDK. Android compilation, fault injection, rendered motion and live-provider evidence remain unverified. See docs/phone-parity/IMPLEMENTATION_LEDGER.md. Next run exact-SHA Actions, repair failures and continue the remaining visual and navigation contracts. No release is claimed.

### 2026-12-16 — Preview compilation correction

CI 1154 (49774321172) failed in Kotlin compilation after native preparation. The nested JavaScript callback had an extra closing brace, placing subsequent host methods outside the class. Remove that brace. The focused Node test passed before this correction and cannot verify Kotlin syntax. Next verify the corrected exact source in Actions. Visual and device evidence remain unverified.

### 2026-12-16 — Catalogue and settings checkpoint

CI 1155 (49775316128) passed the corrected source at 984dd5a, including Android compilation and JVM checks. Device and release jobs were skipped. This checkpoint adds a settings sheet with scoped destinations, profile menu, search rows and recents, reference appearance preview, measured pull expansion, roster page and grapheme initials. Preview discovery now waits for local selection. Focused source tests pass locally. Full local tests still lack NextLib. Visual inspection and optimized integration remain pending. A guarded one-time dispatcher requests private optimized and synthetic visual checks. Next inspect their exact-SHA results and rendered frames, then address remaining contracts.

### 2026-12-16 — Catalogue compilation correction

CI 1156 (49776902808) failed at Kotlin compilation. Search completions used remember inside the lazy-list builder, and the portrait request lacked the Coil crossfade extension import. Move the remembered value into composition and import the extension. The one-time dispatcher also failed YAML parsing in run 49776900167. Correct the expression formatting and exact-head guard. Next verify the corrected source and inspect the requested synthetic recordings. Visual acceptance remains unverified.

### 2026-12-16 — UNIQUE CHECKPOINT
CI 1157 (49777834178) passed ordinary verification at 73d40ce. Focused visual CI 1159 (49777859595) failed before emulator startup because the test referenced a nonexistent UiAutomation constant. Replace it with an injected Android Back key. Private optimized CI 1158 (49777855021) remains independently tracked. This change also improves measured synopsis and track summaries, retains accepted artwork while candidates load, adds settings sheet drag recovery, and limits persisted diagnostic transition descriptions to known categories. Local Python suite ran 160 tests with one failure and two errors from the unavailable NextLib submodule. Repeat exact-head optimized and visual checks. Visual acceptance and production release remain pending.

### 2026-12-16 — Render tree recovery checkpoint

CI 1162 (49779160024) reproduced a native RenderThread SIGSEGV with a reported stack overflow, 512 frames, in HWUI RenderNode preparation. The Home information control sampled the same backdrop recording that contained the control. Isolate the hero artwork recording from its controls to remove this self-reference. The stack supports this hypothesis but does not independently prove causation. CI 1160 ordinary verification passed. CI 1158 optimized verification passed at the earlier SHA. Add bounded synthetic visual relay for inspection because direct artifact downloads returned HTTP 503. Record typed preview phase changes and retain protection after a failed retry. Repeat focused visual and optimized checks on the corrected source.

### 2026-12-16 — Visual evidence collection checkpoint

CI 1165 (49781345756) passed the focused navigation test after isolating the hero source. This supports the render-tree fix on the tested emulator journey. The subsequent collection step found the emulator offline and produced no screenshots or recording, so visual inspection remains unverified. Collect both in the test step before background emulator teardown, require evidence for the focused run, and relay bounded synthetic samples for inspection. CI 1161 (49779155609) passed optimized verification for the preceding source. Request focused visual, full device and private optimized gates on this corrected source.

2026-12-16 — [Resume J0–J7](docs/phone-parity/08-RESUME.md) after 42a07f8. CI 1167 optimized passed, 1168 missing FFmpeg, 1169 failed 22 device cases. Added focused encoder preflight, separate focused queue, XML summary and single capture collection. Fifteen local workflow checks passed. Remote validation and release pending. Next run the focused visual selector in the amendment and repair the shared canvas assertions.

### 2026-12-16 — Device navigation and visual correction
Full Android 15 run 1169 exposed stale navigation expectations and canvas samples, plus a dock overlap in rendered Details. Inspected actual compositor stills and profile transition frames. Corrected detail action clearance, Search result accessibility, settings and cast navigation checks, portrait canvas expectations and trailer visibility semantics. Removed the redundant visual relay step; CI retains the original screenshot and screen-recording artifacts. Exact-head device, optimized build and visual verification remain pending. No release has been published.

### 2026-12-16 — Search focus and canvas verification

CI 1170 ordinary and 1172 optimized passed. Focused visual 1171 passed and rendered Details now clears the dock. Full device 1173 still exposed settings selectors, cast return and dock-obstructed portrait sampling. Corrected sample positions to unobstructed page gutters and disabled automatic keyboard refocus when returning from Search Details. Repeat exact-head verification before release.

### 2026-12-16 — Search contract and missing artwork

CI 1174 failed its source contract because it still required unconditional Search autofocus. Update the regression to verify initial focus and suppression on Details navigation. Add a designed poster placeholder for titles without artwork, observed as a floating initial in the synthetic render. Focused visual 1175 passed. Full device 1176 is still being reviewed. Retest the exact source before release.

### 2026-12-16 — Device action positioning

CI 1177 ordinary, 1178 focused visual and 1179 optimized passed. Full device 1180 passed two shards and offline playback, with remaining failures in detail action position, settings scrolling and the preview row below the dock. Limit trailer clearance sizing to active online previews, target the sheet scroll list and reveal the actual preview row before tapping. Repeat all exact-head gates.

### 2026-12-16 — Final device interaction corrections

CI 1181 ordinary, 1182 focused visual and 1183 optimized passed. Full device 1184 passed three shards and offline playback, with two remaining interaction failures. Settings chip search now scrolls in both directions using short swipes. The local preview test reveals and touches the actual heading above the dock and verifies the named action. Repeat exact-head checks.

### 2026-12-16 — Search and poster chooser device verification

The exact-head device suite exposed accessibility lookup differences for the accented search result and a bounded poster chooser. The search journey now uses the result's accessible description. The poster journey reveals and activates the enabled second row, then verifies the stored selection and automatic reset. Ordinary, optimized and focused visual checks passed on the preceding commit. The revised device suite and release remain to be verified.

### 2026-12-16 — J0–J7 integration verified

The integrated source at `e7a50a19a3d0ec662609e6749b8d7ca9a1a48681` passed [ordinary CI](https://github.com/Batmancpu/Player/actions/runs/49823300302), [optimized CI](https://github.com/Batmancpu/Player/actions/runs/49823336504), [focused visual checks](https://github.com/Batmancpu/Player/actions/runs/49823342227), and the [full Android 15 suite and offline playback](https://github.com/Batmancpu/Player/actions/runs/49823349501). All four device shards passed. Captured navigation frames and motion evidence were inspected. The release commit changes only these records and removes the temporary verification dispatcher. The signed ARM64 publication is initiated by this commit. Physical OPPO behavior and live external provider availability remain dependent on the owner's device and network.

### 2026-12-16 — J0–J7 release closeout

[**v0.1.1211**](https://github.com/Batmancpu/Player/releases/tag/v0.1.1211) published the signed ARM64 APK for Obtainium. Release source `83e48c76f23f434f8ed55d3e9de5d43115040b95`. [Release workflow](https://github.com/Batmancpu/Player/actions/runs/49827200571) passed verification, signing and publication. The signing job verified the permanent certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. Package identity remains `com.mangoloads.player`.

The integrated code at `e7a50a19a3d0ec662609e6749b8d7ca9a1a48681` passed [ordinary](https://github.com/Batmancpu/Player/actions/runs/49823300302), [optimized](https://github.com/Batmancpu/Player/actions/runs/49823336504), [focused visual](https://github.com/Batmancpu/Player/actions/runs/49823342227) and [full Android 15 and offline playback](https://github.com/Batmancpu/Player/actions/runs/49823349501) checks. The four device shards completed 229 tests and offline playback completed one test. Captured navigation frames and motion evidence were reviewed. The release commit changed documentation and removed the temporary dispatcher only.

Physical OPPO behavior and live external provider availability remain unverified in this environment. Retain the owner’s private recordings and diagnostics locally. No device data was uploaded for this verification.


### 2026-12-16 — [Owner follow-up after 1211](docs/phone-parity/round-2/README.md)

The owner reports another inset preview and crash. The v3 trail reaches buffering and records a native exit. Root cause remains unknown. New phone observations reopen dock, header, profile and sheet acceptance. Added the requested Home expansion, return and refresh sequence plus R01–R26 verification. Plan only. No implementation or new release.

## 2026-12-16 — [K0 follow-up audit](docs/phone-parity/round-2/06-VERIFICATION.md#k0-follow-up-audit-of-1211-tests-and-rendering)

Owner confirmed Luna keeps implementation. Continued the 1211 test and rendering audit and recorded findings for K1–K7.

### 2026-12-17 · K5 sheet gestures and K7 rendering checks on 9e96661

Main includes the caption and concurrent profile fold. Local work unifies sheet displacement through touch, interrupted recovery and exit. Pass unconsumed list pull to the sheet, retain child state through dismissal and test distance, flick, reversal and reduced motion. Capture menu opening and wait for visible controls. Update the caption contract to require the real text fallback and a labelled visible logo.

R17 run 50016689483 shard 0 artifact 17099707222 reported identical y=291 boundaries, while its later shell PNG showed a lifted lens. The test now measures a two-second stationary hold, saves the exact measured bitmaps and always cancels input. All original optical thresholds remain. R20–21 navigation 50016693518 artifact 17098887127 still revealed Home during handoff on f3fac7c. Review again on the new code. 161/161 host tests passed. New JVM, emulator and release checks remain pending. First compare git fetch origin main and git diff HEAD origin/main for concurrent changes. No production publication by this session.

### 2026-12-17 — fix(round2): label both inline destinations and reveal restored episode selection

Carry localized names and IDs through the icon-only legacy layout. Enable the existing split Search action on the legacy scroll connection, and check the real clickable Search destination. Production continuous morph retains its separate layout. For Android run 1236 wait for Details to remount and reveal the grouped episode before verifying identity, resume and playback. 161 host checks passed. Recheck Android and optimized builds before publication.

### 2026-12-17 · Round 2 release verification

Source d3c350b passed ordinary and optimized CI 1261, full Android and offline playback 1262, and focused Android 1263. The release commit removes the temporary dispatcher and records verification. Signed publication is triggered by this commit. Verify the actual release and APK signature before closing. Native crash cause and physical OPPO behavior remain unconfirmed.

### 2026-12-18 · Round 3 implementation handoff

[Round 3](docs/phone-parity/round-3/README.md) and its STATUS.md turn the 1264 visual audit into one integrated engineering batch. Planning only. No product, workflow or release changes. On owner GO start R3.0, then execute through R3.10 without routine review pauses. Prior native cause and live preview availability remain unverified.


### 2026-12-18 · Round 3 implementation checkpoint

Added explicit launch surfaces and a monotonic diagnostic deadline, retained Search projections, independent glass finishes, dock foreground lift, a reading sheet, local audience scores and a single preview owner. Python regression suite passed 161 tests. Android compilation, rendered evidence and publication remain unverified. Continue Round 3 from [STATUS](/docs/phone-parity/round-3/STATUS.md); no release claimed.

### 2026-12-18 · Round 3 artwork and episode checkpoint

Source ee7cfcf passed [ordinary CI](https://github.com/Batmancpu/Player/actions/runs/50253569202), including Android compilation and JVM tests. Follow-up work retains local artwork by document stamp, adjusts hero crop and branding, adds an episode rail and access to the full file list, and routes remaining menus through LiquidMenu. Updated episode journeys. Host regression suite passed 161 tests before the final menu and cache edits. Android and visual verification of this checkpoint are pending. One-time guarded dispatch requests optimized, full-device and focused visual checks. See [STATUS](docs/phone-parity/round-3/STATUS.md). No release claimed.


### 2026-12-18 · Round 3 anchored menu checkpoint

Source c80c94b passed ordinary CI [1266](https://github.com/Batmancpu/Player/actions/runs/50254817146) and focused Android [1269](https://github.com/Batmancpu/Player/actions/runs/50254845137). Reviewed the focused artifact's Home, Details, Search, profile and settings images and opening frames. Synthetic artwork was absent, so this does not establish artwork fidelity. Full-device [1268](https://github.com/Batmancpu/Player/actions/runs/50254840825) and optimized [1267](https://github.com/Batmancpu/Player/actions/runs/50254836981) were still running when this checkpoint was prepared.

Replace the scaled detached menu with a window-coordinate surface and a single source owner. Migrate detail, search, episode, season, settings, player, replay and file actions. Add a detail menu capture and improve episode card sizing and saved progress. Verify the new exact SHA on Android and optimized CI. Remove the one-time dispatcher after use. No release published.


### 2026-12-18 · Round 3 rendered and device findings

Source ae73e59 passed [ordinary CI 1270](https://github.com/Batmancpu/Player/actions/runs/50256490114) and [focused Android 1273](https://github.com/Batmancpu/Player/actions/runs/50256517823). Reviewed actual detail menu frames. Delay row visibility until the animated surface fits the rows. The earlier full-device run [1268](https://github.com/Batmancpu/Player/actions/runs/50254840825) failed on artwork/title visibility, episode navigation and a report version assertion. Restore a bounded title fallback, explicitly open the full episode file list in tests and update the report assertion. Add a bounded, allowlisted Android native tombstone summary and parser tests, with no raw trace export. The historical crash remains unattributed.

The exact new SHA requires ordinary, optimized, full-device and focused checks. No release has been published. Remove the one-time dispatcher after verification.


### 2026-12-18 · Round 3 diagnostics and presentation checkpoint

Source 0ad6736 passed [ordinary CI 1275](https://github.com/Batmancpu/Player/actions/runs/50258026600) and [focused Android 1278](https://github.com/Batmancpu/Player/actions/runs/50258048272). The [optimized](https://github.com/Batmancpu/Player/actions/runs/50258040809) and [full-device](https://github.com/Batmancpu/Player/actions/runs/50258044819) runs were in progress at this checkpoint.

Add bounded frame deadline percentiles from Android frame metrics, distinguish native and JVM heap observations, and retain sanitized matched exit measurements. Add per-title local branding and crop overrides shared by Home and Details. Native trace parsing follows the Android debuggerd tombstone schema and retains only allowlisted module names, build IDs and relative offsets. See https://android.googlesource.com/platform/system/core/+/6a0266583890fe46838b5e7df4c62cb2fcf3630e/debuggerd/proto/tombstone.proto . No raw trace or source paths are exported.

The host suite passed 161 tests. Verify this exact SHA in ordinary, optimized, full-device and focused CI. The visual and live-provider limitations in STATUS remain open. No release published.

### 2026-12-18 · Round 4 implementation checkpoint

Round 4 work is in progress. See [the execution ledger](https://github.com/Batmancpu/Player/blob/main/docs/phone-parity/round-4/STATUS.md) for verification and remaining work.

### 2026-12-19 Round 4

Integrated the brrMusic dock, private IMDb ratings and presentation repairs. Functional gates passed on c3928f7. Release signing is in progress. Online autoplay and physical performance remain unverified. See docs/phone-parity/round-4/STATUS.md.

### 2026-12-19 — Round 4 delivery verified

Published [v0.1.1422](https://github.com/Batmancpu/Player/releases/tag/v0.1.1422) with the permanent ARM64 signer. Release CI 50456077920 verified public bytes, tag, package, version and certificate. Online autoplay and software-emulator performance remain open as documented in docs/phone-parity/round-4/STATUS.md. Next action is bounded provider and performance investigation when evidence is available.

### 2026-12-20 · Glass Experience B2 checkpoint

Mango 3b41f39 supplies the pinned live menu renderer. Player integrates profile, title and episode menu shells with a legacy window fallback. See docs/phone-parity/glass-experience/STATUS.md for CI, measurements and release evidence. B3 follows the verified B2 release.

B2 footer actions moved outside the nested scroll body.

B2 verified on all gates; release verification follows.

2026-12-20 · Glass B2 v0.1.1622 published and upgrade verified. B3 rail, edge and Search pin Mango 58063ee; verification pending. See glass-experience/STATUS.md.


### Player quality · 2026-12-21

2026-12-21 · Owner authorized Player quality Q0–Q5, one signed release after mandatory gates, with Mango frozen and Water read-only.

### Player quality repair · 2026-12-21

CI found a missing PreviewInput test parameter. Repair and stable local search ranking are under verification.

### Player quality Android repair · 2026-12-21

Repaired Android fixture expectations for bound artwork and selected ratings, added a scoped miss cache and isolated index stress coverage.

### Player quality local verification · 2026-12-21

The failed settings route was a test synchronization race. The route loop now uses the established mode-settled helper. Local app unit tests and Android test compilation passed, the benchmark flavor compiled, and the macrobenchmark APK assembled. Host suite passed 166 checks. Exact-head CI and actual benchmark execution remain pending.

### Player quality redirect follow-up · 2026-12-21

Disabled automatic artwork redirects so catalogue destinations are rejected before they are requested. Local unit and app/instrumentation/benchmark compilation passed. Repeat exact-head CI.
