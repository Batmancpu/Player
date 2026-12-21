## 2026-12-21 · Player quality and Water separation

[Current programme](docs/player-quality/README.md) · Owner paused the Mango sequence. Keep current rendering frozen. The next explicit Player quality GO starts Q0.00, never automatic B5 publication or B6/B7. Water owns future controls, motion, glass and scroll behavior. Integration requires measured handset readiness and separate approval.

2026-12-20 · Active paired Mango Glass and Player programme. Track progress in docs/phone-parity/glass-experience/STATUS.md and the Mango engine ledger.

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

## 2026-12-16 — [K0 follow-up audit](docs/phone-parity/round-2/06-VERIFICATION.md#k0-follow-up-audit-of-1211-tests-and-rendering)

The owner retains Luna as the implementer. The audit extends the existing K0 verification requirements for both preview renderers and the actual navigation path.

## 2026-12-16 — [Round 2 after 1211](docs/phone-parity/round-2/README.md)

The signed J release shipped. Owner phone feedback reopens visual acceptance and crash investigation. The new K0–K7 directive defines a disappearing Home header, explicit compact expansion and real folder/artwork refresh, original dock icons and lens motion, a transforming profile, sheet-local blur and safer preview rendering. Plan only.

## Historical phone parity continuation before release 1211

2026-12-16 — [Resume J0–J7](docs/phone-parity/08-RESUME.md) after 42a07f8. CI 1167 optimized passed, 1168 missing FFmpeg, 1169 failed 22 device cases. Added focused encoder preflight, separate focused queue, XML summary and single capture collection. Fifteen local workflow checks passed. Remote validation and release pending. Next run the focused visual selector in the amendment and repair the shared canvas assertions.

## 2026-12-16 — Next owner directive after the 1148 audit

The [phone fidelity and trailer recovery](docs/phone-parity/README.md) plan defines one future integrated J0–J7 engineering batch. The latest owner recordings guide Android phone layout, motion, profile → Account Settings, cast and language details. Keep the four local destinations and provider boundaries. Recovery and cross-session diagnostics precede presentation. All implementation and release checks remain pending explicit GO.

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

## 2026-12-09 — Owner-authorized production release request

2026-12-09 — Owner explicitly requested an Obtainium-visible production Release, not a separate development APK, and asked the agent to initiate it. For this authorized checkpoint only, add a one-shot push-triggered dispatcher with exact main predecessor and commit message, current-head verification and duplicate-dispatch check. Its isolated job gets only actions:write and contents:read, uses the runner's ephemeral GitHub token, has no checkout or signing secrets, and requests existing Android CI workflow_dispatch with publish_release=true and an empty instrumentation selector. Existing ci.yml, device-apk.yml, permanent signing, app identity, complete test/ARM64 upgrade and publication gates unchanged. Local YAML/shell validation and three mock CLI cases passed (dispatch, duplicate no-op, head mismatch fail closed). A production release is not yet claimed; inspect dispatcher and actual full release run, fix only evidenced failures, confirm release tag/hash/signer, then remove the inert one-shot workflow. No automatic release for future source pushes.

## 2026-12-09 — Batch 1 verified engineering checkpoint; signed device artifact pending

2026-12-09 — Five-batch programme, Batch 1 engineering stabilization: Android CI #476 (48247669360, attempt 1, commit 80e605c17a462942cc12964d8f78b077fc64c72d) terminal SUCCESS. All seven required push-validation jobs passed: native, offline fixture preparation, 103 Python contracts, JVM, Room v1–v6, NextLib offline policy, 30/30 + 18/18 + 21/21 main Android tests and 1/1 isolated offline playback (70/70 total), all four app/test compilation gates, R8 optimized benchmark launch, ABI/16 KiB alignment, native notices and benchmark privacy. Home collapsed and settings opened in shard 1; G21 actual root/window Y=122→24→122 in shard 2. #475 had a shard-1 failure and ADB emulator loss; #476 passed on its first attempt. Production release assembly/sign/upgrade/publication were intentionally skipped on this push; no production APK or handset acceptance is inferred. Engineering stabilization is verified; final signed development APK remains an explicit manual-only closeout gate. See docs/BATCH_1_CLOSEOUT.md for evidence, exact dispatch and remaining items. The GitHub connection used for this session cannot dispatch workflows. Preserve the manual-only signer, never distribute debug-signed APKs, and keep the earlier three-batch UI-fidelity checklist separate from the new five-batch programme. No production code changed during this documentation closeout.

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

## Product identity — current status (2026-11-29)

### UI-fidelity project execution — 2026-12-08

CI #462 (`48018451087`) exposed a source-level regression from the added test callback: `MainActivity`'s trailing lambda no longer bound to the artwork callback. Fixed by naming `onPlaybackArtwork`; no Android test or APK came from the compile-failed run. Added source contracts for callback binding, poster semantics, and seeded catalogue readiness. Current source checks are rerunning; full Android CI remains necessary.

CI #461 (`48015749474`) passed Kotlin compilation, source/JVM/Room checks, offline playback and shard 1's 18 Android tests (including G08; screenshot `16147713813` inspected). Shards 0/2 exposed missing accessible labels on production poster cards, causing four false-negative navigation/search/detail lookups, plus a Shows test still on legacy `LocalLibraryContent`. These fixes are in the current worktree: Cinema poster semantics, test readiness waiting on the seeded catalogue, and a production Cinema series-playback test hook. G21 still has no scroll-geometry verdict; N02 shared transition remains unverified. No batch APK.

CI #460 (`48014439340`) created jobs and passed native/source/JVM/schema stages, then caught a nullable class-literal compile error in the test preference snapshot across all three Android shards and offline playback; the playback emulator booted, but tests never ran. A non-null narrowing fix is pending Actions. CI #459 (`48013789479`) on commit `0ed4b337` failed before creating jobs because its job-level condition referenced `matrix.shard`. The corrected matrix selector now uses `fromJSON`; no job logs, Android result or APK exist for #459. The user has authorized completion of all three brrPlayer UI-fidelity batches. Fresh recovery found live `main` at `d5e4faac4411ac01fc57e7ca21eeee07064c59af`; CI #458 (`48005957349`) passed native, source/JVM/schema and isolated offline playback, but failed all three Android instrumentation shards. Confirmed causes include a seeded folder overwritten by persisted test SAF restoration, spotlight coverage still invoking legacy `LocalLibraryContent`, and an unreliable G08 pixel-count assertion. An uncommitted stabilization patch fixes the production-Cinema fixture and legacy/production labels, replaces fixed G08 sleeps with rendered-surface synchronization and stronger color signal, and introduces focused instrumentation dispatch, queue preservation and pre-emulator compilation. Local Python/release checks pass 87/87 plus bytecode/shell/YAML/diff checks; instrumentation snapshots and restores app preferences; no local Gradle, SDK or ADB, so Android verification is pending. Latest public release remains v0.1.432; no new APK or Reno10 performance evidence. Exact state and next action are in `docs/WORK_HANDOFF.md` and `docs/ui-fidelity/UI_IMPLEMENTATION_PROGRESS.md`.

## 2026-12-08 — Current UI-fidelity continuation

Current main is `73cd087e8a2c8ebfa2661ec79077adec0b412783`. The BuildConfig fix `bfdc352` compiled successfully in ARM64 run 33 and Android CI #449, but CI #449 still reproduces the G21 missing-field failure; its screenshot artifact is `16139493668` and the filtered milestone log contained no coordinate records. Current GitHub main includes the debug-only accessibility coordinate trace and N02 retained-poster test at `b42baf97a37dc43fe28ddbfd158753beebf3061f`; Android CI #451 (`48000317143`) is pending. CI #452 (`48000950340`) found a Kotlin integer/double mismatch in the new N02 tolerance, stopping Android tests before execution; the test now uses integer ranges. CI #453 (`48001473491`) has the pre-fix code; the current fix needs CI #454. N01 early expansion/reverse frames and poster-to-hero endpoint checks remain enabled. G21 trace awaits an assertion-reaching run. Also corrected N03 by keeping the title initial underneath async local artwork/video-frame loads; the accessibility semantics are cleared and a Python contract was added. N03 change is committed at `73cd087e8a2c8ebfa2661ec79077adec0b412783`; Python 80/80 and static checks pass. Runtime verification is pending. ARM64 run 36 (`48002617856`) is in progress; CI #454 is queued. Local V06 work adds animated/accessibly described Home page indicators and an Android swipe test; commit and verify in CI. Latest signed release v0.1.432; no local Gradle/SDK or Reno10. Two recordings remain inaccessible.

The user authorized completion of all three batches. Live `main` was recovered at `ff6609c7a954deae4f5b86aeab707edd486ff73b`; current source is `33ad3f08eb4423a3da7419bd11a069f039070f95`. CI 445 failed only the Search float assertion in shard 2. Inspected screenshot artifact `16134579254`: content scrolls, the lens is absent, and accessibility still reports y=148. The current source switches the LazyList measured-offset delivery to `snapshotFlow`; CI 446 is verifying it. ARM64 run 31 succeeded. CI #445 root cause is not yet isolated beyond this rendered-placement/semantics mismatch; if #446 fails, capture item offset, list root/window origin, overlay root/window position and status inset before another correction. Latest signed release is v0.1.432. Python 79/79 and bytecode/diff checks pass; local Gradle/SDK and physical Reno10 are unavailable. Two original videos remain inaccessible. See progress and handoff for exact next action.

The user authorized continuation of all three batches. Recovered expected main checkpoint `23307b8aa603fddf8ce0c58d6d6913f3d177a62b`; G21 implementation is at `3342dcf8371ca4fc147957661bdb92d1433eecbb`, Kotlin correction at `2a2699c00081ee0334fdda9b01473d1c905c5382`. CI 439 (`47979761229`) failed at Kotlin compile before correction. CI 440 (`47980608940`) compiled and passed JVM/offline-playback, but two instrumentation failures require fixes: dismiss Search IME before the scroll gesture, and let the G08 selection spring settle before color sampling. Both fixes are prepared locally and await commit/CI. ARM64 run 27 (`47980608955`) succeeded. Latest signed release v0.1.432; CI 438 remains queued. G21 runtime screenshots not yet captured successfully. Python 79/79 and Python compilation/diff checks pass. No local Gradle/SDK/device; Reno10 performance and two inaccessible reference recordings remain open. See current progress ledger and handoff for exact next action.

2026-12-07 — **Current implementation authorization supersedes the earlier handoff below:** the user authorized direct work in this session through all three internal UI-fidelity batches. Baseline `main` was `169bee46e8e4eaffbfbc9ae3203a2626c47f8efd`; no pre-existing source was overwritten. First implementation commit `b04cfc5740ec63859dc043b17358df52ae10e293` adds resisted two-axis dock input and a separate pointer-following light. CI run `47865542780` passed verification, offline playback, and 64/64 Android 15 tests across three shards after one disconnected-shard retry. Four original clips were inspected directly; the Apple 13:39 and historical brrPlayer `9181608851565208147` clips were unavailable. A current local follow-up adds coroutine-cancellation cleanup plus ACTION_CANCEL screenshot assertions and has not yet been committed or verified. Local Python 79/79 passes; no local Gradle/SDK/device exists. See the live UI checklist and work handoff; physical Reno10 appearance/performance remains unverified.

2026-12-07 — User authorized documentation handoff for one separate ChatGPT Work execution prompt and three internal UI-fidelity batches. Read `docs/ui-fidelity/UI_FIDELITY_MASTER_PLAN.md` and linked specification/checklist/evidence/ledger/launch prompt; original Issue #9 audit preserved verbatim. Goal is one-to-one observable Apple TV fidelity on Android, especially lower-dock compound refraction, finger-following haze, hold/drag, floating Search/top-edge blur, transitions and full typography/icon/layout, with lawful assets/local-first constraints. User launches implementation separately with six original videos. Do not interrupt the existing agent, overwrite changes, or begin implementation solely because docs exist. Baseline current main, reconcile overlapping work, then proceed through all internal batches and record measured results. Documentation-only commit; no app changes/build/device/release test; physical acceptance pending.

2026-12-04 — User approved the orange/amber glass clapperboard (no center play symbol) as the default brrPlayer identity. The exact approved artwork is cropped to transparent edges and encoded as a 256×256 WebP for the launcher, round launcher, Android 12+ splash and README. Adaptive light/dark backplates and API 33+ monochrome vector use the same clapperboard silhouette. Editable simplified amber/monochrome SVGs and the previous artwork are retained outside the APK. Package, signer, playback, permissions and UI controls are unchanged. Static resource checks added; Android CI and Reno10 launcher/splash/themed-icon verification remain pending. No standalone release requested or published.

2026-12-01 — The user reported broken search and Glass after v0.1.363 and requested a fresh app. Cinema replaces the production library, title details, search, navigation, folder setup and settings. SAF, catalogue storage, decoder compatibility and shipment plumbing carry forward. Added Android instrumentation on the new library search and navigation route. Verify the replacement in Android CI before publishing.

2026-12-01 — Title details now offer an explicit Cinemeta lookup. The parsed title and media type enter search. Matched listings add a synopsis, genres, poster and backdrop. Local artwork takes priority and playback remains local. The featured hero is taller and uses the existing Glass material on Details. This supersedes D-039 for title lookup and artwork only. All 71 Python contracts passed. Next verify the Android build and the OPPO handset experience.

### Current implementation truth

2026-12-07 — Refinement work is underway on top of `89ef2aa`. The center playback control has a pale source-backed tint, credit tiles have stable sizing and explicit initials fallback, cast and subtitle details use a draggable sheet, and metadata enrichment can retry missing portraits after ten minutes. Local Kotlin compilation and JVM tests pass. Shared poster/title and Play/player transitions and final release validation remain outstanding.

2026-12-07 — CI run 47752871626 passed 61/61 Android 15 tests, release preparation, Room v1–v6, offline policy, JVM, R8 launch, ABI/alignment, native-license/privacy checks, permanent-certificate signing and publication. Signed v0.1.423/versionCode 423 from `fd20e09` is download-verified; APK size 21,034,510 bytes; SHA-256 `21abb031c879735426c43cf139d4d44f6a224c4f3ef8cf46654410937537163d`; permanent certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. Review of the production inline subtitle screenshot confirmed readable white title and track labels. CI 47755661168 and 47756953898 both passed release preparation and airplane-mode local playback, then lost the integration emulator at the same PreviewUi search test after 37/61. No app exception or crash was captured; SwiftShader logged invalid color buffers, and the trigger remains unknown. Current uncommitted correction isolates offline playback into its own fresh-device job and excludes it from the longer UI suite; the actual prior-signed-release install/update remains a separate ARM64 job. Local Python 79/79 and Gradle Android-test compilation/JVM pass. Isolation and upgrade runtime remain unverified in CI. Physical Reno10 upgrade, original-file media, codecs, appearance and frame pacing remain unverified.

2026-12-07 — Current main integrates the iPad-inspired continuous seek rail and Arc phone controls with nested live-glass selection, independent subtitles and lock/gesture handling. CI 47679238187 passed native, Room, offline, JVM and optimized unsigned APK checks; Android 15 passed 60/61. The Home-header correction and integrated More → Subtitles → Back route passed. The remaining UI test reached Amélie details but expected “Play” despite a saved resume checkpoint; it now activates “Resume,” with a source contract for the fixture/action pairing. Python contracts pass 77/77; Gradle Android-test compilation/JVM and diff hygiene pass locally. Next run the full signed workflow. Latest signed APK remains v0.1.409. Reno10 appearance, original-file playback and frame pacing remain unverified.

2026-12-05 — Signed v0.1.409 from df974c9 is download-verified. The expanded dock includes Search, the dock stretches and transitions into corner buttons, and title artwork blurs into the page. Android 15 passed 61 tests, including the Bugonia optional-cache fixture and live playback glass. The separate signed ARM64 development build completed in 5m36s for this source. Original-file Bugonia behavior, in-place update and frame pacing still need the physical Reno10.

2026-12-05 — Signed v0.1.404 from 56a5735 is download-verified. Its implemented playback glass uses the current SDR frame, with direct local playback for HDR or when the live surface cannot run. This source also includes spring More menus, measured dock motion, progressive scroll-edge blur and grouped settings. Android 15 passed all 60 tests. CI pipeline optimization work follows this build.

2026-12-05 — Latest signed release is v0.1.402. The brrMusic-derived dock uses transparent backing and a theme tint, the artwork pull is visual only, and the production route owns one live backdrop. The release passed Android 15 instrumentation and verified publication. [Workflow](https://github.com/Batmancpu/Player/actions/runs/47482665625) · [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.402/brrPlayer-release-402.apk)

2026-12-04 — Current main follows signed v0.1.397. Production Cinema uses the approved keyless Cinemeta, MetaHub, TVmaze and Wikidata/Commons routes for metadata and credits. The current appearance candidate reuses brrMusic motion and Backdrop 2.0.2. Source media uses the established read-only grant. A separate Files route tracks app-owned marks and safely reads adjacent movie/show NFO data.

Main contains offline brrPlayer (`com.mangoloads.player`): one persisted read-only SAF tree, local catalogue and artwork/frame previews, Media3 with a pinned local NextLib fallback, independent captions, the licensed brrMusic-derived Glass dock, and reversible title hide/restore. The product has no Internet/provider/API key/cloud/backup/telemetry or original-media writes.

Latest public signed Release is [brrPlayer v0.1.354](https://github.com/Batmancpu/Player/releases/tag/v0.1.354), versionCode 354. CI #354 (`46278088462`, `77e00a7`) passed 47/47 Android 15 tests, R8 launch, all 71 Python contracts, JVM/build checks, NextLib offline policy, benchmark ABI/16 KiB alignment, native license/privacy, Room v1–v6 schema export/validation, signing and publication. APK size: 20,697,682 bytes; APK SHA-256 `0647e783c72fd8d4d5a843bfcd3b568f8814bd9983bf9f1297265b9cdaf02e06`. The permanent certificate remains unchanged. H-089's checkout-free publisher fix is verified.

The hide-confirmation timing, KSP schema-writer race, accessibility wait and macrobenchmark prose matcher corrections passed CI. This is a phone-test build, not actual device acceptance. The user's v0.1.79 report applies to legacy `com.batmancpu.player`; CPH2531 appearance, codec coverage, frame timing, heat/battery and acceptance remain unverified. No phone/FPS claim is inferred from emulator CI.

## Historical implementation update — 2026-11-22 (superseded by current implementation truth above)

User clarified one signed APK at each substantial batch boundary, not per edit; ordinary push CI produces unpublished test/debug artifacts only. Latest committed main is `ca0ce74`. CI #242 / 44980533537 compiled production code but stopped at Android-test compilation because the caption UI test lacked its own synthetic screenshot helper and used a wrong accessibility progress action. The working tree fixes these references; no instrumentation ran. CI #240 / 44978138086 passed 53/53 Android 15 tests and unit/build/Room/privacy gates, verifying the Manage navigation inset, modal wait and track selection. Caption features/test remain pending. User also wants automatic title-only TMDB posters without per-user setup, is currently non-commercial and prefers app-wide authentication. Official API auth requires a credential; no app key exists yet. See D-037 and the work handoff. No signed APK, Reno10 acceptance or FPS claim.

## Historical implementation update — 2026-11-21 (superseded by current implementation truth above)

CI #214 / 44961886974 passed 51/51 Android 15 tests and unit/build/Room v1-v4/privacy gates; Details and Glass-on emulator captures were inspected. The Compose transport compiles on main and all nine playback cases passed in #216/#218. The full-height Manage sheet remains under test: #216 reproduced a hidden Glass control after recreation; #218 began scroll gestures before the sheet heading appeared. The regression helper now waits for that heading before scrolling; next Actions run will verify. No OPPO performance evidence. User wants one signed test APK after all remaining features and a final efficiency review, with no interim APK.

Production navigation now uses a bounded Haze dock with a persisted effects-off fallback; the offline title hero can display only previously confirmed, app-private cached artwork. CI #214 validated all 51 Android 15 integration cases and build/schema/privacy gates. The current unverified change replaces native playback chrome with the Compose-owned accessible seek/play transport. No APK from this change, and no OPPO performance/thermal evidence. One integrated signed candidate remains deferred until all app features and the final efficiency review.

## Historical implementation update — 2026-11-21 (superseded by current implementation truth above)

CI #203 / 44952898549 passed the navigation and playback-speed baseline: 50/50 Android 15 instrumentation tests, JVM/unit checks, debug app build and Room schemas v1-v4. Main has a bounded Haze Glass dock in production navigation with a persisted effects-off fallback. CI #210 (51 Android 15 cases) passed 46 and failed five new accessibility/scroll assertions. The current working tree corrects decorative poster semantics, explicit tab selection/click semantics, Glass switch On/Off announcement, and modal scrolling; it also adds a cinematic details hero with a cache-only offline fallback and a backdrop fetched only after explicit TMDB match confirmation. CI #211 compiled and ran 51 Android 15 tests, with 47 passing and four UI failures. Dock selection and series details now pass; card labels and the Glass switch-state test are being corrected. The latest local fix provides a localized title/type/year label on each card and checks switch announcement/persistence. CI #212 stopped at compilation because the Compose `role` extension was not imported; the import is corrected. CI #213 then compiled but 4 UI tests failed: switch semantics, description-based labels, selected-state timing, and metadata confirmation visibility. The current correction is pending CI #214. This is not full-screen Glass or OPPO performance acceptance. User requested one integrated APK after the app and efficiency review; v0.1.174 is only an older checkpoint.

## Historical development status — 2026-11-21 (superseded by current implementation truth above)

Main includes an opt-in manual TMDB search and match flow: encrypted user token, fixed-origin bounded API client, explicit detail-sheet search, separate candidate confirmation, and offline Room cache. CI #115 / 44896086296 passed Android 15 UI/client tests and verification gates; no real provider request, signed APK or Release was produced. Room v4 parent persistence and local sidecar subtitle playback are now integrated; CI #132 / 44911456180 passed Android 15 41/41, JVM/build, Room schema and privacy gates. This was synthetic emulator evidence, not OPPO acceptance. The Glass Lab repair, subtitle delay, complete player polishing and target-device testing remain in progress. No new installable APK/Release was published. INTERNET permission is used only for the explicit opted-in flow; library scans/playback remain local. The latest user-installable Release remains signed v0.1.91. User's v0.1.79 folder/offline checks are confirmed; later UI/playback and target-device performance are unverified.

## Historical offline preview status — published

Latest signed Release remains [v0.1.91](https://github.com/Batmancpu/Player/releases/tag/v0.1.91), versionCode 91, APK SHA-256 `7c9ff8287405be9b1f607259608d84a256e5aed1fcc4cea24e3f9b882dd05e17`. The user confirmed v0.1.79 scanned four correctly named/year-parsed videos, retained the library offline and switched folders. Newer catalogue, playback and Glass preview remain untested on OPPO. CI #97, #98 and #99 passed 17/17 Android 15 tests and all build/schema/manifest/signing/certificate gates. Room v1/v2 are committed; v2 SHA-256 is `6d2a1dd422834f5cadf3e6c4292aed393bf2a784adc3cef1108ba9975c0bd4fe`.

Current main adds explicit Android backup exclusions for the legacy mode and Android 12+ cloud/device-transfer modes while retaining `allowBackup=false`. The focused Python suite passes 7/7; CI #99 / 43740997631 passed all 17 Android 15 tests, the complete Python suite, build/schema/manifest privacy, APK signature and permanent-certificate checks. VersionCode99 signed APK SHA-256 `29f3945c4c8aa5e1501e90a3f05ad5de7685d7acc543821bb3fc74e57f9296fb` is CI-only; no Release was published. No HTTP, credential or INTERNET permission was added. Android 16 QPR2 cross-platform iOS transfer is not claimed as excluded because Player has no real iOS counterpart identifiers. Phase 1 acceptance and target-device performance remain pending.

# Canonical project context and handoff

Last reviewed: 2026-12-07 (UTC)
Repository: [Batmancpu/Player](https://github.com/Batmancpu/Player)
Working title: **Player** (temporary; the user will rename it later)
Current branch: `main` only. Latest source baseline at this UI assignment was `169bee46e8e4eaffbfbc9ae3203a2626c47f8efd`, followed by UI implementation commit `b04cfc5740ec63859dc043b17358df52ae10e293`.
Current state (2026-12-07): latest public signed release is [brrPlayer v0.1.432](https://github.com/Batmancpu/Player/releases/tag/v0.1.432), package `com.mangoloads.player`, versionCode 432, permanent certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`, APK SHA-256 `af6be3944b3e65e72313453edcd0b9ba633d496331d7bf3787400cb8738efa5e`. UI assignment commit `b04cfc5740ec63859dc043b17358df52ae10e293` has green CI run `47865542780`: verification/offline playback and 64/64 Android 15 instrumentation tests across three shards; one emulator-disconnected shard was rerun successfully. User-authorized three-batch reference implementation continues. Four of six original recordings were inspected; two unavailable. Cancellation follow-up is in commit `531627fd222da5b6971194046fb9205923ebec4d`; initial blob upload was truncated, and CI caught four static-source contract failures. Correct full file blobs and rerun are pending. No local Android SDK/Gradle/device is available, and Reno10 frame times/visual acceptance remain pending.

This is the durable handoff for future ChatGPT/Codex/Claude/other AI agents. It summarizes the project origin, requirements, decisions, references, user context relevant to engineering, and current state. Keep it accurate as the project evolves.

## 1. Origin and intended outcome

The user has been experimenting with AfuseKt (the media scraper/player application) and asked whether a drastically simpler application could be built. The desired app is not a streaming service or media server. It is a private, local media-library catalogue.

The original release repository the user had made available is [Batmancpu/InfuseKt-release](https://github.com/Batmancpu/InfuseKt-release). Inspection confirmed that it is a fork of [AttemptD/AfuseKt-release](https://github.com/AttemptD/AfuseKt-release), and its README explicitly says the repository publishes release builds and contains no application code. It must be preserved unchanged; do not attempt to implement the app there.

The user then created [Batmancpu/Player](https://github.com/Batmancpu/Player) as the new source repository. Its initial state contained only a short README. The name is temporary and must not be treated as the final brand or package identity.

The initial exploration identified [the-mskd-dev/Flux](https://github.com/the-mskd-dev/Flux) as a strong architectural/reference project: an Android local media library with Kotlin, Compose, Room, TMDB metadata, SAF folder scanning, artwork caching, and Media3. Flux is GPL-3.0-or-later. Its code has not been imported into Player. Any future copying/forking must respect the GPL and preserve notices. Flux should be audited before reuse; its current source supports broader/multiple sources and has more functionality than this app needs.

## 2. Non-negotiable product contract

**One folder, one local library, automatic matching, beautiful presentation, no media server.**

The user will select exactly one folder through Android's system folder picker. The app may recursively inspect that folder and its descendants only. It should find local movie and TV episode files, normalize filenames, identify content, retrieve posters/backdrops/metadata and show a browsable library.

The app must never:
- Stream or host media through our infrastructure.
- Upload video files, video contents, screenshots or complete folder listings.
- Send local file paths, folder paths, raw SAF URIs or full personal filenames to metadata services.
- Scan outside the folder the user selected.
- Modify, move, rename or delete source media.
- Add user accounts, cloud drives, Emby, Jellyfin, Plex, SMB, WebDAV, ads, subscriptions, analytics, telemetry or a Player backend.
- Local playback is now explicitly approved by the user (2026-11-14). It must use files inside the selected local folder and must not turn Player into a streaming service or server.

Metadata discovery does require an external provider. The initial provider is The Movie Database (TMDB). The app will send normalized search terms such as title, year and media type directly to TMDB over HTTPS and retrieve images from its CDN. This is not media streaming. Downloaded details/artwork are cached locally and remain visible offline. No custom proxy or server is wanted.

When internet is unavailable, existing content remains browsable. New titles can show an unmatched/pending-artwork state until the next online refresh.

## 3. Visual/product ambition

The user clarified that “Apple TV aesthetics” means much more than a dark theme or translucent bottom bar. The desired result is a fully art-directed, Apple-inspired interface:

- Cinematic, dark, content-first home/library with large and carefully composed movie posters and artwork.
- Artwork-led detail pages, blended hero backdrops, soft gradients/scrims, carefully controlled hierarchy and beautifully typeset metadata.
- iOS 27-inspired Liquid Glass for functional chrome: navigation, floating buttons, controls, transient menus, sheets and selected interactive elements. The video player's audio/subtitle selectors and subtitle-delay controls should use restrained Glass later, with a clean, uncluttered layout.
- Clear and regular glass treatments, source-backed blur, optical refraction, soft highlights, reflective hairlines, subtle shadows, and animated joining/morphing where it makes sense.
- Coherent Apple-inspired icon family, consistent glyph weights/optical sizes, and native-feeling typography/alignment/motion.
- Smooth spring transitions, interactive morphing and polished loading/empty/error/offline states.
- Poster artwork itself remains crisp and is not covered in unnecessary glass.

Apple's own HIG places Liquid Glass in the functional layer (navigation and controls), separate from the content layer. This is important: do not coat every movie card/poster in glass. Use standard material treatment for content surfaces and reserve glass for controls.

“Pixel-perfect” is a quality target, not permission to claim a literal pixel copy of Apple's proprietary implementation. Use publicly available references and original Android implementations; do not copy proprietary source, Apple logos, SF font files, or licensed artwork.

## 4. User's development environment and constraints

The user has no PC and develops using an Android phone and iPad. GitHub and GitHub Actions must be the build/test workstation; provide installable APK artifacts and release links only after verified builds.

Primary handset for real-device validation:
- OPPO Reno10 5G
- Device model CPH2531
- Android 15 / ColorOS 15
- MediaTek Dimensity 7050
- User targets stable 60-Hz behaviour and is sensitive to UI stutter, native crashes, battery drain and privacy.
- Do not presume we can control or inspect the handset directly. CI build success is not proof of device success. Ask the user to install a named artifact and supply logs/screenshots only when a real-device observation is needed.

The user strongly prefers small commits, one main branch, practical verification, no giant patches, no broad refactors, and no moving on while a build is failing. They expect the AI to maintain continuity and act as a technical owner: proactively monitor workflow runs, examine failures, fix root causes, record what happened and verify the fix.

## 5. Relevant existing user repositories inspected

### AfuseKt release fork
- [Batmancpu/InfuseKt-release](https://github.com/Batmancpu/InfuseKt-release)
- Parent: [AttemptD/AfuseKt-release](https://github.com/AttemptD/AfuseKt-release)
- Release-only repository; README says it does not contain application code.
- Preserve it. Player is the source project.

### FC Zenith
- [Batmancpu/FCZenith](https://github.com/Batmancpu/FCZenith)
- Kotlin/Compose music-player fork with a sophisticated Liquid Glass implementation and a performance-focused mobile UI.
- Inspected `app/src/main/java/com/music/zenith/ui/components/LiquidGlass.kt`, `LiquidGlassThumb.kt`, `GlassNavBar.kt`, `GlassSegmentedControl.kt`, `FrostedTopBar.kt`, the vendored `backdrop/` package, `SfIcons.kt`, and `GUIDELINES.md`.
- Its custom glass integration is tied to Zenith-specific application settings, backdrop locals, player/navigation state and vendored rendering code. Do not copy it wholesale.
- Useful observations: 0.33 backdrop resolution in the main glass modifier; full glass gated by platform support; lens path gated to API 33+; fallback paths for reduced dynamic blur/unsupported devices; reduced recomposition by reading animation state at draw time; no expensive per-frame state reads; component reuse; resource-backed UI strings; one icon registry; reduced-blur/reduced-animation/high-performance/low-RAM fallbacks.
- FC Zenith is the visual target/reference for material quality, not the media app source.

### CurrentLens / brrrNews
- [Batmancpu/CurrentLens](https://github.com/Batmancpu/CurrentLens)
- Inspected its README, current source tree, `LaunchCrashDiagnostics.kt`, startup path in `MainActivity.kt`, build workflow and commit `2475970123a2a2fb0e05be25d1d9a45061186c73` (“fix: harden launch, reduce feed jank and finish glass polish”).
- That hardening commit introduced on-device crash diagnostics and a recovery screen, added defensive reads around local preference/cache state, and removed recurring full-screen/bottom-band GPU luminance sampling that could synchronise GPU work during scrolling. Later small commits corrected product-name spelling. These are repository-verified changes.
- Separate historical user-reported incident: the user previously reported a native `SIGSEGV` on OPPO CPH2531 / Android 15, package `com.mangoloads.currentlens.stability`, version `0.2.2-stability`, after the log line “BrrrNewsApp composition started”. The complete native tombstone/root cause is not present in the current repository review. Treat it as a warning and an unverified incident, not as proof that one specific Compose or glass component caused it.
- Important technical distinction: a Kotlin uncaught-exception handler can persist ordinary Java/Kotlin crashes, but it cannot reliably catch a native SIGSEGV that terminates the process. Native crashes need tombstones/logcat/native crash evidence. Therefore Player should avoid JNI/NDK/native graphics in its initial implementation and prove GPU effects independently on the physical handset.

### brrrBoard / FrostKeys
- [Batmancpu/brrrBoard](https://github.com/Batmancpu/brrrBoard)
- Its README documents OEM-specific live-blur limitations, particularly on lower/mid-range Android devices and older APIs. It recommends fallback behaviour when blur is unsupported and warns that some devices may crash or render incorrectly.
- Reuse that lesson: no mandatory live blur, no hard dependency on native window blur, and no glass effect may block basic app use.

## 6. Candidate technical foundation

Flux is an architectural reference, not yet an imported codebase. The simpler Player application can use a conventional native Android app rather than inheriting Flux's KMP and multiple-source complexity.

Candidate components (versions must be pinned and verified in CI before adoption):
- Kotlin + Android Gradle Plugin + Jetpack Compose.
- Haze 2.1.0 as the preferred Glass proof of concept. Its official release (2 November 2026) stabilizes Glass, introduces `hazeGlassContainer` for morphing/joining nearby surfaces, improves fallback/accessibility and reduces some rendering overhead. It updates Kotlin to 2.4.21 and Compose Multiplatform to 1.12.2. Upgrade toolchain components in isolated commits.
- Coil 3 or equivalent for poster/backdrop loading and cache.
- Room for local media/metadata index; app-private storage for artwork cache.
- Android SAF / `ACTION_OPEN_DOCUMENT_TREE` with persisted read permission.
- Direct HTTPS TMDB API client; no proxy/server.
- Coroutines/Flow and WorkManager only where justified for incremental scanning. Do not introduce permanent background services.
- AndroidX Media3 is the first playback-engine candidate to evaluate; LibVLC is a fallback candidate if practical format coverage is insufficient and its native-library/licensing costs are acceptable. No engine has been selected or added yet.

Exact dependency versions, minSdk/targetSdk, Gradle/JDK versions, package ID, app branding, signing strategy and final licence must be confirmed in dedicated, build-tested commits. Do not guess these into a giant initial patch.

## 7. Metadata matching contract

For movies, normalize title and year from filenames; remove release-group, resolution, codec and container noise. For series, parse series title, season and episode from common patterns such as `S01E02`, `S01.E02`, `1x02`, `Season 1/02`.

Identify a series once and group episodes beneath the series/seasons. Do not issue a separate series search for every episode. Retrieve episode-specific details only after matching the parent series.

Use result confidence and allow manual correction. Store the user's chosen TMDB identity so later scans do not overwrite it with a different guess. Be conservative with ambiguous titles and duplicate remakes. Use bounded concurrency, rate limits, cancellation, retry/backoff and incremental reconciliation.

Only normalized title/year/content-type search information may be sent to TMDB. Never transmit full storage paths, URIs, directory names or media content.

TMDB's free developer API is for non-commercial use with required attribution; commercial use requires a separate licence. The app must include the required notice and approved TMDB logo within an About/Credits section, subject to current TMDB terms.

## 8. Roadmap and commit discipline

The detailed roadmap lives in `docs/ROADMAP.md`. Work in small, sequential commits on `main`. Each commit must be independently understood and verified. Keep changes narrow, with a target of 1–3 related files per functional commit. A dependency upgrade is its own commit. A test or docs change may be separate if the code change would otherwise become too large.

Do not report that a stage is done until:
- Its relevant unit/instrumentation tests pass.
- GitHub Actions completes successfully.
- The build artifact exists when the stage produces an APK.
- Real-device behaviour is marked separately and not inferred from CI.

The agent must update the canonical log and issue register as work proceeds. Preserve all failed builds and lessons; do not erase history after a fix.

## 9. Current implementation state and next action

At this document's creation:
- `Player` is the new source repository.
- The only initial project content was `README.md`.
- No Gradle project, Android source, dependency configuration, workflow, APK or app implementation has been committed.
- No code has been copied from Flux or FC Zenith.
- The next step is the repository bootstrap commit set, followed by a minimal Android/Compose build workflow. Establish a passing empty-shell APK before storage, metadata, or Glass work begins.
- The user's first acceptance target is not a mockup alone: a working installable app that demonstrates a real Liquid Glass system and then progressively gains local-folder scanning and metadata.

If the source state changes, update this section immediately. Never leave the next agent guessing whether a feature is planned, implemented, built, installed, or tested.


## 10. Additional visual-system licensing decision
The SF Symbols Compose library used by FC Zenith was reviewed. Its source/generator carries an MIT license, but its README says the symbol artwork and data remain Apple's property and points to Apple's SF Symbols license, which restricts use to Apple platforms. Player will not bundle those glyphs in its Android APK without explicit permission. The visual direction remains Apple-inspired: use a consistent, appropriately licensed symbol family or original vectors, then tune optical size, stroke, alignment, labels and animation. Never use Apple logos, SF font files or unlicensed symbol artwork.

## 12. Current verified implementation state — 2026-11-14

This section supersedes the original repository-bootstrap status above.

### Implemented in main
- Android Gradle app module: namespace/application ID com.mangoloads.player (requested brrPlayer identity), compile/target SDK 37, min SDK 29, AGP 9.3.1 built-in Kotlin, Compose compiler plugin 2.4.21, Jetpack Compose BOM 2026.09.00.
- Edge-to-edge Compose launcher with transparent system bars.
- PlayerTheme.kt: dark cinematic palette, semantic text/surface tokens, system sans-serif type scale, spacing and corner tokens.
- PlayerGlyphs.kt plus four curated Lucide vector assets (home, clapperboard/movies, TV/shows, search). License is ISC with MIT-origin portions; complete notice is included in app assets and THIRD_PARTY_NOTICES.md. No Apple SF Symbols/SF fonts/logos shipped.
- Three JVM palette/contrast tests in PlayerThemeTest.kt.
- CI uses Node24-compatible action majors, JDK21, Android SDK 37.0, Gradle9.5.1, testDebugUnitTest, assembleDebug and APK upload.

### Verified CI
- Runs 2, 3, 5, 6, 7 and 8 passed. Run1 failed from the incorrect SDK package name and was corrected; see ISSUES_AND_FIXES.md.
- Run8: https://github.com/Batmancpu/Player/actions/runs/43562170409. It passed the theme tests, APK assembly and artifact upload. APK artifact ID 14100846293, size 10,386,150 bytes, download URL https://github.com/Batmancpu/Player/actions/runs/43562170409/artifacts/14100846293. ZIP digest is recorded in DEVELOPMENT_LOG.md.
- No APK has yet been installed/visually tested on the user's OPPO CPH2531. CI success is not device validation.

### Not implemented
Haze/Glass, folder selection, SAF scanning, filename parser, TMDB client/credential UI, Room database, image cache, library/detail/seasons screens, offline cache behavior and release signing are all planned, not implemented.

### Next agent action
Read AGENTS.md, inspect latest main and workflow runs, then add Haze 2.1.0 dependencies only (core, Glass and optional Material3 integration) in one focused commit. Run CI. Only then implement an isolated source-backed Glass lab using HazeInput.Sources and hazeSource. Do not enable HazeFeatureFlags.isPlatformBackdropEnabled; native window-backdrop rendering is experimental and not required for v1.

## 13. Haze integration decision
Haze 2.1.0 is now included as dependencies only (core, Glass, optional Material 3 integration). No Glass modifier or backdrop source has yet been implemented. Use the same version across all three artifacts. The first proof must use explicit HazeInput.Sources and hazeSource. Never enable the experimental native Android window-backdrop feature on the target Android 15 device. Haze docs specify that native backdrop is only eligible on Android 17/API 37.2+ and is experimental; source-backed rendering remains the selected route.

## 14. Haze dependency baseline verified — 2026-11-14
The app/build.gradle.kts now includes Haze 2.1.0 core, Glass and Material3 integration. CI run 10 passed with Gradle resolving the dependencies and producing an APK (artifact ID 14101256278). This proves dependency resolution and compilation only; no glass modifiers are yet in app code.
For the first Glass screen, use the Haze 2.1.0 stable API in package dev.chrisbanes.haze.glass: Modifier.hazeGlass and Modifier.hazeGlassContainer. The background content must register with dev.chrisbanes.haze.hazeSource(state), and Glass controls explicitly use HazeInput.Sources(state). Use GlassStyle.clear or GlassStyle.regular, begin with HazePerformanceMode.Default/Balanced, and remember styles rather than constructing new ones on every recomposition.
Keep HazeFeatureFlags.isPlatformBackdropEnabled false. Haze's native Android Backdrop renderer is experimental and only eligible on Android 17/API 37.2+, whereas the user's handset is Android 15. Source-backed rendering is the chosen safe path. Keep the first cluster small; do not put Glass on posters.

## 15. Shared Glass helper compile gate passed
The shared PlayerGlass.kt helper now compiles against Haze 2.1.0; CI run 13 passed and uploaded APK artifact 14101425761. The helper uses a RoundedCornerShape-compatible API, explicit HazeInput.Sources, remembered Clear style, Default performance, shared interaction source support and a tinted/outlined disabled fallback. It has not yet been used by a screen. Next is the isolated Glass Lab screen, followed by a separate launcher wiring commit. No phone/device test has occurred.


## 16. Glass laboratory created and verified — 2026-11-14
- Added ui/glass/GlassLabScreen.kt: local gradient hero and poster-like tiles, four connected Glass navigation items, selected state feedback and Glass-on/off fallback switch.
- Glass background source is local and explicit. No internet, storage permission, folder picker, TMDB or media file access is involved.
- CI run 15 passed and artifact 14101132751 was uploaded. The lab compiled but was not yet connected to MainActivity at that checkpoint.
- MainActivity is now being wired to launch this temporary lab. It is a development verification surface, not the final library/home UI.
- The user must install the next successful APK on OPPO Reno10 CPH2531 and provide screenshots/observations for optical and performance tuning. CI does not prove handset rendering.


## 17. Current launcher state — Glass Lab is now the temporary app entry

CI run 16 passed: https://github.com/Batmancpu/Player/actions/runs/43563620311. The app's MainActivity now launches GlassLabScreen rather than the introductory placeholder. APK artifact ID 14101590882 (11,025,438 bytes), download: https://github.com/Batmancpu/Player/actions/runs/43563620311/artifacts/14101590882. Artifact ZIP digest is in DEVELOPMENT_LOG.md.

The lab is development-only. It uses a local generated gradient backdrop and no user media, permissions or network. It has a 4-item glass navigation group, selected-state feedback and a glass enabled/disabled switch. The app has not been installed or visually validated on the user's OPPO Reno10 CPH2531. Physical-device Glass validation remains required before shipping or tuning production effects, but it no longer blocks the user-approved catalogue implementation. The immediate product work is now the plain, functional library foundation described in section 18.


## 18. User-approved scope expansion — local playback and subtitles (2026-11-14)

This section supersedes the earlier playback-deferred decision (D-010), the original catalogue-only product boundary and the previous immediate Glass-Lab-first next step.

### Product outcome

Player remains a local-first catalogue, but now also includes a built-in player. The intended flow is: select one local folder → scan its descendants → identify movies and TV episodes → fetch high-quality TMDB posters/backdrops/details → browse a polished Apple TV-like library → tap Play → play that same local file.

The player must aim for broad practical format compatibility similar to a VLC-class local player. “Every format” is not a testable or universally guaranteeable promise: container, codec/profile, subtitles, decoder installation and handset hardware all affect compatibility. A documented test matrix on the OPPO CPH2531 is required.

### Player requirements

- Local-file playback only, using the selected SAF tree. No media server, streaming, upload, remote protocol or cloud playback.
- Basic reliable play/pause, seek/progress, full-screen/orientation handling, audio focus and remembered playback position.
- Discover and select embedded audio tracks and embedded subtitle tracks.
- Load a local external subtitle sidecar/file.
- Search for and download an external subtitle from a provider while playback is open; provider selection and API/terms/privacy audit remain open.
- Adjust subtitle delay/synchronization in small and larger increments, show the current offset and reset to zero.
- Store downloaded subtitle files in app-private storage by default; do not write to or alter the selected media folder.
- Keep player chrome minimal. Audio/subtitle choices and delay controls should be compact sheets/menus; production Liquid Glass is applied later to functional controls only, never over the actual video or posters.

### Metadata and artwork requirements

The catalogue must use normalized filename parsing and direct TMDB lookup for title, year, media type, series/season/episode identity, posters, backdrops, synopsis and relevant metadata. It must cache results/artwork locally and remain browsable offline. TMDB credentials must not be hardcoded into a public APK; the credential UX remains an open decision. No file paths, full filenames, folder labels, SAF URIs or media bytes go to TMDB.

### Engine and subtitle-provider decisions

No playback engine or online subtitle provider has been selected or added. Evaluate AndroidX Media3 first against real local files and SAF URIs. Official Media3 documentation lists supported containers and standalone subtitle types, but sample-format support and actual decoding depend on the device/decoder. Evaluate LibVLC only if necessary and after native ABI/APK-size, stability and GPL/LGPL review. Do not claim universal format support.

### Reprioritized implementation sequence

1. Replace the Glass Lab as the default launcher with a plain functional app shell; preserve the lab as a development experiment.
2. Implement one-folder SAF selection, local-provider validation, persisted read permission and recursive read-only media/sidecar discovery.
3. Implement filename normalization/parsing and series/episode grouping.
4. Add Room persistence and the direct TMDB metadata/artwork pipeline with manual matching and offline cache.
5. Build the real poster library, detail pages, shelves and search.
6. Add a broad-format local playback engine and connect Play.
7. Add embedded/external subtitle and audio selection, on-demand subtitle download and subtitle-delay controls.
8. Integrate production Liquid Glass into navigation and player controls after functional and device gates pass.

**Immediate next implementation:** a plain, non-Glass onboarding/library shell that starts the single-folder SAF flow, persists the user's read grant and displays the selected folder/recovery state. Then add recursive scanning in a separate focused commit. The current GlassLabScreen remains available for later isolated testing but must not be treated as the catalogue.

## 19. Current source-verified state after the scope decision

- Repository: Batmancpu/Player, branch main; no open PRs or issues were returned during this review.
- Latest source implementation commit: 20e13b928b9c5ce75b64ecb219f795f7dd8bc67f (Glass Lab is wired to MainActivity). The latest repository commit at review time is the documentation-only state record 6a6875f333465daa9bd276e6fc9c6e9f621a5097.
- Latest source CI run 16 passed: https://github.com/Batmancpu/Player/actions/runs/43563620311; APK artifact ID 14101590882. The subsequent docs-only run 17 also passed: https://github.com/Batmancpu/Player/actions/runs/43563846274.
- The manifest currently has no Internet, media or broad-storage permission. MainActivity opens GlassLabScreen. App code contains no folder picker, scanner, TMDB client, Room database, poster loader, library/detail screen, Media3/LibVLC dependency or playback flow.
- The existing Haze 2.1.0 dependency and PlayerGlass helper are present; the isolated lab compiles. No physical-device installation, Glass performance or playback-format test is recorded.
- The user's prompt on 2026-11-14 is the authoritative approval to add local playback and subtitle/audio features. No online subtitle provider is yet approved.


## 20. Current implementation state after folder setup — 2026-11-14

- Latest source commit: 59216311c92b0619a9550651e9fc1539f749931d. MainActivity now opens FolderSetupScreen; GlassLabScreen remains a developer preview.
- Implemented in source: plain dark setup screen, Android system OpenDocumentTree picker, explicit allowlist for com.android.externalstorage.documents, persisted read-only tree grant, app-private URI preference, startup grant revalidation and stale-grant recovery. Replacing the selected tree releases the old grant after the new grant is saved.
- No manifest storage/media/Internet permission was added. This stage does not enumerate or read media files.
- Not implemented: recursive scan, sidecar subtitle pairing, filename parsing, Room, TMDB, artwork cache, catalogue/detail screens, playback engine or subtitle UI.
- Initial CI run 43569596301 failed because MainActivity imported rememberSaveable from the wrong package. The correction is committed in e20d8aa6bb193acac41414bd9e1f6b6b034ba13f; corrective CI run 43569710969 is pending. Do not call folder setup build-verified until the corrected run succeeds.
- OPPO CPH2531 real-device picker/provider and permission-revocation validation remains pending.
- Exact next task: implement and test a cancellable, read-only recursive scanner bounded to the persisted tree; discover video and sidecar subtitle documents, but do not read/transmit subtitle contents.


## 21. Folder setup CI correction handoff — 2026-11-14

The first folder-setup source commit (59216311c92b0619a9550651e9fc1539f749931d) did not pass Kotlin compilation. Workflow run 43569596301 reported only an unresolved import for rememberSaveable in MainActivity.kt. The import was corrected to androidx.compose.runtime.saveable.rememberSaveable in commit e20d8aa6bb193acac41414bd9e1f6b6b034ba13f. The corrected workflow run 43569710969 completed successfully; the subsequent context/roadmap handoff run 43569752178 also completed successfully. The source folder-setup compile gate is green. OPPO CPH2531 provider behaviour and permission-revocation tests remain pending. If successful, proceed to real-device validation of the accepted external-storage provider and folder permission recovery; only then implement the recursive scanner. The failure and correction are preserved in DEVELOPMENT_LOG.md and ISSUES_AND_FIXES.md.


## 22–23. Historical signing setup snapshots — superseded by section 24

These sections recorded the initial signing-scaffold state and a Termux-based key-generation proposal before the user asked the agent to create the key directly. They are retained in the earlier commit history but are no longer the current instructions. The Termux helper has been deleted. The permanent JKS now exists and has been delivered to the user as private files. For current key identity, secure backups, exact Actions secrets and package-ID implications, follow **section 24** and `docs/ANDROID_SIGNING.md`. Do not follow the old Termux steps or regenerate the key.

## 24. Permanent signing key generated; no Termux required — 2026-11-14

This section supersedes the earlier Termux-based proposal in sections 22–23 and in the first version of `docs/ANDROID_SIGNING.md`.

- The user rejected a Termux workflow and asked the AI agent to create the permanent signing key directly. This was explicitly done in the current ChatGPT session.
- A JKS keystore was generated with `keytool` in the session's file workspace, reopened and verified. It was delivered as a private downloadable file, with a separate base64 secret file, credentials note and public fingerprint file. None of those private files or password values are stored in this GitHub repository.
- Key alias: `player-release`; RSA-2048 / SHA256withRSA; 10,000-day validity. Public SHA-256 fingerprint: `62:A0:97:B7:BE:7D:22:A9:88:3D:9E:09:01:5C:04:17:72:72:16:D7:3E:25:06:ED:F4:70:B2:4A:61:CD:AD:C0`.
- User action still required: download and securely back up `player-release.jks`; save the password from `PLAYER_RELEASE_CREDENTIALS.txt` in Proton Pass; create the four Actions secrets documented in `docs/ANDROID_SIGNING.md`. The GitHub connector cannot write repository secrets. No signed Release APK exists until those secrets are configured and CI verifies the signature.
- Actions secrets: `PLAYER_RELEASE_KEYSTORE_BASE64`, `PLAYER_RELEASE_KEYSTORE_PASSWORD`, `PLAYER_RELEASE_KEY_ALIAS`, `PLAYER_RELEASE_KEY_PASSWORD`.
- The legacy published applicationId was `com.batmancpu.player`. The user later explicitly requested `com.mangoloads.player` for brrPlayer. The existing signing key signs both package identities; Android treats them as separate applications, with no in-place update or app-private data transfer.
- The initial Termux helper was deleted from the repository and its CI syntax step removed. Do not ask the user to install Termux or regenerate this key. Do not create a replacement. Refer to the already-delivered files and the user's Proton Pass/secure backup.
- Signing CI: scaffold run 25 (`43570229274`) passed while correctly skipping signed Release because secrets were absent. Run 27 (`43573474031`) passed after the helper-shell syntax fix. A later cleanup commit removes the obsolete helper/check; verify that cleanup's CI separately.
- Current exact next step: user saves the delivered files/credential securely, adds the four GitHub repository secrets, then trigger Android CI. On success, verify the CI-reported certificate fingerprint equals the fingerprint above. Continue functional development; do not block scanner implementation on a final brand or package-name choice.

## 25. User workflow and continuity preference — 2026-11-14

The user wants the AI to act as the sole implementation worker where connected tools allow, and explicitly prefers a direct, low-friction process over unnecessary setup scripts, Termux steps, device-side terminal work or over-engineered procedures. The user uses an iPad/Android setup and Proton Pass for password storage. Ask for user action only where account permissions or physical-device access actually require it (for example, entering GitHub Actions secrets).

The user also explicitly asked that the project retain a chronological Markdown conversation/handoff record so a new AI agent can resume with the decision history. `CHAT_HISTORY.md` is the accumulating project session log. Keep it updated at every session end, alongside `PROJECT_CONTEXT.md`, `DEVELOPMENT_LOG.md` and `ISSUES_AND_FIXES.md`. Record decisions and actions, never secrets.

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

## 2026-11-14 — Final design/performance/privacy Codex handoff
- User requests exceptional original premium Apple Liquid Glass-inspired UI, accessible interactive glass sliders/controls, real measurable smoothness on OPPO Reno10 5G CPH2531 (Dimensity 7050/Mali-G68 MC4, up to 120 Hz), internet research of Apple official HIG/GitHub code and maximal on-device privacy.
- Added `docs/DESIGN_SYSTEM_AND_PERFORMANCE.md` (60-Hz ~16.67ms goal, optional 120-Hz ~8.33ms, benchmarks/fallbacks, explicit per-screen Glass surfaces). Added `docs/UPSTREAM_AND_PRIVACY.md` (licensed/pinned GitHub code reuse, telemetry/security audit, one-tree read-only SAF, offline Phase 1, opt-in normalized TMDB/subtitles, current allowBackup=false).
- Reconciled `docs/ROADMAP.md`, `docs/ARCHITECTURE.md`, `docs/DECISIONS.md` and `docs/WORK_HANDOFF.md`; `AGENTS.md` is mandatory entry point and must receive a dated concise context update **for every subsequent change**, with detailed `DEVELOPMENT_LOG.md` and additional file updates as needed. Only Codex tasks/short-lived PRs should change code; main is release source.
- Current app code is unchanged by this documentation handoff; no new performance benchmarks/real device UI tests were run. The confirmed v0.1.51 → v0.1.53 Obtainium update/signing identity remains in place. Finish Phase 1 and phone-test before subsequent features.
- Research references and implementation requirements are in the two new documents; do not reinvent mature code or blindly copy from unlicensed GitHub repositories. Never add Apple proprietary assets, excessive Glass, secret exposure, outbound media, unreviewed network hosts or broad storage permissions.
- Docs commits include a4317c8 (new specifications), 3649e7f (agent and Work handoff), 07e1dcc (roadmap, architecture and decisions). CI validation of latest documentation updates pending when recorded. Next engineer action: read docs and implement next focused Phase 1 regression test/change with AGENTS ledger update.


## 2026-11-14 — Phase 1 lifecycle reliability
LibrarySession/LibraryViewModel now retain and serialize cache/scan/save state across screen recreation. Stale operations cannot overwrite newer state; folder cache activation is transactional. Six deterministic JVM scenarios added, with PR #2 unit/debug CI passing. Full OPPO recreation/Room/provider checks remain unverified; next H-010 grant/root recovery and H-011 query cancellation/bounds. Rough planning estimate remains 10–15% overall, Phase 1 about half implemented; zero phases have physical-device acceptance. These estimates are not measured completion or acceptance scores.

## 2026-11-14 — Phase 1 signed candidate preparation
H-010 grant/root recovery, H-011 cancellable/bounded scanning and conservative parser/plain library states/grouping are now integrated after passing PR gates. Android 15 emulator suite passed 9 cases covering Room, cursor helper cancellation/cleanup, manifest privacy and launcher recreation. Release preparation adds actual APK privacy/identity/debug-provider assertions and runtime attribution. No new Release yet at authoring; next verify signed gate and trigger candidate publication. Phase 1 acceptance awaits user's real OPPO report; no FPS claim. Existing signed Obtainium update chain is unchanged. User authorized sustained work and two scheduled resumptions from latest GitHub state.

## 2026-11-14 — Published candidate and main-only rule (current)
Signed Phase 1 candidate v0.1.79 is published at https://github.com/Batmancpu/Player/releases/tag/v0.1.79 (source f1d7f27, versionCode 79); CI 43618442469 passed unit/Android integration/build/privacy/signing/publication. Actual OPPO acceptance remains pending. User explicitly requires main-only normal work (at most one genuinely needed backup), superseding earlier task branches. All eight previous task heads are fully merged; safe deletion via temporary Actions cleanup is pending. Both scheduled continuation prompts updated to main-only; second run remains 02:14 UTC Nov 15. No production Phase 2, actual device test or FPS claim.

Branch cleanup completed: CI 43642157896 succeeded, GitHub API confirms only main. One-time workflow removed. All work/releases preserved; no manual deletion needed. Latest README/handoff now identify v0.1.79 as the signed phone-test candidate; Phase 1 acceptance still awaits actual OPPO report.

## 2026-11-15 — Unreleased Phase 1 thread-boundary maintenance
Main now prepares H-014: whole SAF traversal/index entry points dispatch to IO, record mapping cooperates with cancellation, and an Android main-caller 1,000→100 reconciliation case is added. CI pending at authoring. This is not in released v0.1.79 and does not establish FPS; that signed candidate still awaits actual OPPO acceptance. Main-only rule and release identity unchanged.

H-014 main verification completed: 57e4539 passed CI 43667022100 (#82), 10 Android integration cases including 1,000→100 main-caller reconciliation plus unit/build/signing/privacy. No new Release; v0.1.79 remains the physical-phone candidate and actual OPPO acceptance is pending. Both scheduled one-time continuations have fired; main-only workflow remains in force.

## Latest phone report and broader preview — 2026-11-15
User confirms v0.1.79 selection/offline cache/folder switching; cancellation feedback unclear and Glass Lab nav visually broken. User requests larger useful upgrade and explicitly points to Batmancpu/FCZenith/immediate rezapranata089-bit/Zenith upstream. Research identifies Kyant0/backdrop Apache renderer and GPL app glue, not copied. Proceed with larger local-only catalogue/search/details/basic foreground Media3 playback and bounded lab dock; no online metadata/internet permission. Physical acceptance and real performance remain incomplete; do not describe later phases as complete.


## 2026-11-15 — Explicit Android backup exclusions
The current source retains `allowBackup=false` and now defines legacy Android 11-and-lower exclusions plus Android 12+ cloud/device-transfer exclusions for every documented app-data domain. Focused Python regression tests pass 7/7. CI #99 passed 17/17 Android15 tests, source-rule tests, release build/compiled manifest privacy, signature and permanent certificate. Its signed versionCode99 APK is CI-only; no Release was published. No runtime behavior, permission, network access, Room schema or Release changed. Android 16 QPR2 cross-platform transfer needs a real iOS counterpart and identifiers; none are invented. Next continue credential-free opt-in/destination-policy tests; keep HTTP/credential storage separately gated. Phase 1 still awaits OPPO acceptance.


## 2026-11-15 — CI #99 backup/privacy verification
CI #99 / 43740997631 completed successfully. Android 15 instrumentation reports 17 tests, zero failures/errors/skips. Full Python tests, unit/debug/release builds, Room v1/v2 schema validation, compiled manifest checks for backup disabled/both rule references/no unexpected permissions, APK signing and the permanent certificate check passed. Signed versionCode 99 APK SHA-256 is `29f3945c4c8aa5e1501e90a3f05ad5de7685d7acc543821bb3fc74e57f9296fb`; it is a CI artifact only, not a GitHub Release. H-023 is resolved for configured Android modes; real OEM transfer behavior remains untested. Next: continue credential-free opt-in/destination-policy tests before any HTTP or persisted credential. OPPO acceptance remains pending.


## 2026-11-21 — Final APK cadence
The user wants a single integrated signed APK only after the complete app is ready, with no routine phone install pauses during development. CI remains the verification gate; normal development no longer uploads debug APK artifacts or prepares release signing. Explicit candidate builds use the permanent certificate and publish only at the final phone-test milestone. No OPPO acceptance or performance claim is implied.

## 2026-11-21 — Room v3 provider metadata foundation
A focused Phase 2 database slice is on main: cached TMDB metadata is keyed separately from SAF identity and is exposed only after a user-confirmed mapping. CI #102 / 44888106152 passed the explicit v1-to-v3 migration, cache tests, Android 15 suite 20/20 and generated-schema validation; the exact v3 JSON is committed (SHA-256 a48bab777b7dcad1f02f0e61a1a936b95f91eca61265a1ede03d7cccbc4450db). This is not a network-enabled or user-facing metadata feature yet. No candidate APK was produced; publish only when one complete integrated app is ready.


## 2026-11-21 — Explicit library removal
Added “Remove folder from Player” with confirmation, Room index/cache cleanup and persisted SAF grant release; original files remain untouched. CI #104 / 44890135563 passed Android 15 20/20 and unit/build/schema gates; unit tests cover grant release ordering and refused release. A follow-up also clears resume points and adds confirmation/cancel UI coverage; CI #105 is pending. No intermediate APK is produced. CI #103 has verified the Room v3 snapshot follow-up (20/20 Android 15 tests, build/schema checks).


## Current continuation state — 2026-11-21
CI #115 / 44896086296 passed the metadata client and Credits screen. Main now includes the fixed-host client plus explicit manual search/candidate confirmation and offline Room cache; the integrated UI/permission/test change is pending CI. The token remains Keystore-encrypted in no-backup app-private storage, with consent off by default and clear/disable fail-closed. No APK/Release was published. Next: complete bounded artwork cache/rendering. The six-phase app, OPPO acceptance and device performance remain unfinished.


### TMDB attribution milestone — 2026-11-21
The About/Credits screen displays TMDB's approved logo and exact required non-endorsement notice. The bounded client and explicit lookup are now integrated; automated transport tests use synthetic data only. No live provider request, APK or Release has been made. Artwork cache/display and actual OPPO behavior remain pending.


### Credits compile follow-up — 2026-11-21
CI #110 / 44894615964 reported a malformed quote in the Credits button callback and an unresolved verticalScroll import. Both source fixes are on main; CI #111/#112 are verifying. No user-installable APK or Release was produced.


## 2026-11-21 — reference and release cadence update
User requested a single installable APK after the integrated app is ready, not per-slice. CI #122 passed cached poster cards; no Release. The user's FCZenith URL now redirects to Batmancpu/brrMusic and both it and immediate upstream rezapranata089-bit/Zenith have GPL-3.0 licenses. Player uses them as visual reference only, no code/assets reuse. See docs/UPSTREAM_AND_PRIVACY.md. Current follow-up validates disabled/offline artwork cache and unsafe-route rejection; CI pending.


## 2026-11-21 — CI #123 and UI test stability
Artwork behavior is verified by CI #122 and #123 attempt 2. CI #123 attempt 1 hit a transient Compose test timeout in unbounded waitForIdleSync; attempt 2 passed unchanged. This change replaces global idle waits with bounded accessibility polling and corrects obsolete catalogue copy. Follow-up CI pending; no installable APK/Release.

## 2026-11-21 — Playback completion starts cleanly on reopen
- Fixed stale EOF resume state: natural completion checkpoints position 0 and false play intent, and restores player controls.
- Added completedPlaybackResetsResumeCheckpointToBeginning Android instrumentation coverage with the owned synthetic fixture. CI result pending.
- Next: validate the main CI run and continue Phase 5 subtitle controls; Reno10 playback evidence remains uncollected.

## 2026-11-21 — Completion checkpoint follow-up
- Guarded against the periodic timer overwriting the end checkpoint: all save paths return position zero and false intent while Media3 is ended.
- The synthetic instrumentation test now spans the five-second timer interval; helper assertions cover end, ready and buffering state. Await CI before continuing.

## 2026-11-22 — Glass settings regression test diagnosis
CI #219 ran 52 Android 15 tests with 51 passes. Its sole failure was test-helper logic: the snapshot showed the production Glass toggle on-screen and checked, but an unnecessary generic swipe returned false. The helper now awaits the accessible switch and asserts visible bounds/state directly, while retaining localized state and preference-persistence checks. Full CI is pending. Continue to one integrated signed APK after feature completion and final efficiency review; do not infer OPPO performance or acceptance from CI.

## 2026-11-22 — Glass regression resolved; transport visual QA added
CI #220 / 44965653928 passed 52/52 Android 15 tests, JVM/build and Room/privacy checks. The Glass Manage regression is resolved. Synthetic CI captures still lack the production player transport, so the active synthetic playback test now captures `player-controls.png`; inspect the next artifact before considering player presentation visually reviewed. README now matches current main capabilities and Glass scope. No signed release or handset performance data was produced.

## 2026-11-22 — Player screenshot review and follow-up
CI #221 / 44966329372 passed 52/52 Android 15 tests, JVM/build/schema/privacy gates and uploaded `player-controls.png`; this is synthetic emulator UI only. Inspection found cramped/plain controls and a black video surface in that capture; keep presentation and actual decoder evidence open. The prior `glass-on.png` showed lab artwork obscured by the dock. Source now adds a caption-cue delivery assertion and reserves viewport area above that dock, with scroll regression; CI #222 pending. Subtitle delay remains deferred: stable Media3 1.11.1 is pinned and current docs mark the 1.12 offset builder unstable.

CI #222 / 44967004412 ran 53 Android 15 tests; the only failure was the new SRT cue callback test, which had not explicitly selected the discovered sidecar track. The Glass Lab dock-clear scroll regression passed. The test now explicitly selects the supported track, returns playback to cue start, then awaits the callback. Unit/build/schema verification was skipped after the UI test failure; CI #223 will run the full suite.

CI #223 / 44967664631 passed the explicit local subtitle selection/cue test; its one failure was a shell-injected video tap that did not restore auto-hidden controls. The video surface now exposes an accessible activation, and verbose player header labels are replaced with compact custom icons and accessible state descriptions. CI #224 pending.

Commit `1c19a08` pushed the player surface accessibility/header change to main. Android resource XML parses and `git diff --check` passes locally. CI #224 / 44968650641 is currently running. README's original concept artwork now shows a generic library/player presentation, with an explicit note that it is a visual direction image and not a literal shipped screenshot.

CI #224 completed with failure before instrumentation: Android test compilation reports `awaitNode` unresolved in `LocalPlaybackAndroidTest`; production code compilation passed. Added the helper in source. README/artwork-only commit `8b3eeca` triggered #225 against the same code, so #226 is the first run that can validate the correction.

Commit `91aabf2` replaces platform track dialogs with a Compose audio/subtitle sheet. It exposes decoder-supported track labels, selected radio semantics, Automatic restore and Subtitles off. The generated SRT/AAC test switches between subtitle Off, Automatic, local SRT and supported audio selection. CI #227 is pending; online subtitle retrieval and delay remain out of scope until reviewed/stable.

CI #227 / 44970509938 compiled product and test sources, then ran 53 Android 15 tests with one failure: the subtitle-off accessible node was not clickable. The issue was a semantics/action-node split. Source now combines radio role, label, checked state and activation in one `clearAndSetSemantics` node; CI #228 is required to verify all Off/Automatic/SRT/AAC interactions.

CI #226 / 44969253993 passed the clickable-surface correction: 53 Android 15 instrumentation tests, unit/build, Room v1-v4 schema and privacy checks all passed. The `player-controls.png` capture shows the movie title no longer truncated after the compact icon row; its black video area is synthetic and does not prove device codec output.

## 2026-11-21 — Playback completion test correction
- CI #180 compiled and ran 47 tests; the only failure was a 20-second wait against a 30-second video fixture.
- The synthetic test now seeks to 29 seconds before playback and continues through the five-second resume timer. Await CI.

## 2026-11-21 — Completed playback checkpoint verification
The synthetic near-end playback regression test and delayed periodic-save assertion passed in Android 15 CI #182 / 44949435610 (48 instrumentation tests total). Unit tests, build and Room v1-v4 validation passed. Earlier CI #180/#181 failures were due to the 30-second fixture exceeding the 20-second wait; #181 additionally hit a Pixel Launcher ANR. Release-only privacy/signing steps were skipped for this development push.

## 2026-11-21 — Functional catalogue destinations
Production navigation now switches among Home shelves, movie results, series results and focused local Search, all backed by the indexed local catalogue. Android 15 tests are pending; Glass remains lab-only pending final production design/performance integration.

## 2026-11-21 — Navigation test helper
CI #184 / 44950921953 ran 49 tests with one assertion failure: duplicated "Movies" text made the helper inspect the shelf heading, not the bottom tab. The actual category filter assertion passed. The helper now scans all matching semantic labels and ancestors. Rerun pending.

## 2026-11-22 continuation checkpoint
CI #228 / 44971068059 failed at Kotlin compilation: `role` is not writable in the pinned Compose `clearAndSetSemantics` receiver. The current uncommitted correction preserves the radio role via `selectable` and uses merged semantics for label, selected state and accessibility click. A new Home catalogue feature hero is also in progress; it renders only cached app-private artwork or a local deterministic gradient, and its Play/Details callbacks use existing flows. Android coverage is added but not yet validated. User requests a single integrated APK after all planned features and final efficiency review; do not publish incremental APKs or infer handset performance from CI.

CI #229 / 44971780524 verified app-source compilation but failed Android test compilation on undefined `awaitText` in new hero coverage. The source now calls the local bounded `text()` helper. Full automated validation is still pending; no interim APK.

## 2026-11-22 — CI #230 follow-up
CI #230 / 44972167368: production sources compiled, 53 Android tests ran, 48 passed and 5 failed. Failures revealed Home hero viewport crowding/duplicate CTA text and a picker label node not bound to the radio action. Current source reduces hero min-height to 188dp, gives the featured CTA “Play”, fixes test click semantics, and reorders picker modifiers so selectable owns merged label/state. Revalidation pending.

## 2026-11-22 — CI #231 follow-up
CI #231 ran 53 Android tests: 51 passed, 2 failed. Compact hero fixed prior Home/series/metadata failures. Remaining picker error was non-clickable matched label semantics; use explicit clearAndSet semantics and import `androidx.compose.ui.semantics.role`. Poster-ratio assertion saw a card clipped by the floating dock; test now scrolls Home first. Full CI pending.

## 2026-11-22 — CI #232 follow-up
CI #232 / 44973573949: 51/53 Android tests pass. Track option click exists but selected semantics are stale; implementation now mirrors `Player.Listener.onTrackSelectionParametersChanged`. Poster ratio remains clipped after a swipe; test now scrolls the largest accessible container, captures the scrolled home and reports measured bounds. Verification pending CI #233.

## 2026-11-22 — CI #233 compile correction
CI #233 / 44974218075 stopped at app compile: `onDispose` is a `DisposableEffectScope` member, not importable as a top-level symbol. Removed the invalid import; no Android tests ran. CI #234 pending.

## 2026-11-22 — CI #234 follow-up
CI #234 / 44974536206: app compiled, 51/53 Android tests passed. Picker click succeeds but selected node is absent; test now first asserts Media3's text-track-disabled state. Poster bounds remained at dock-clipped Home coordinates, so portrait check moves to the full Movies destination instead of relying on a no-op scroll action. CI #235 pending.

## 2026-11-22 — CI #235 follow-up
CI #235 / 44975039271 compiled; 51/53 tests passed. The new diagnostic Player read was on the wrong thread; test corrected to main. Movies poster geometry passes. Glass preference helper now scrolls to the fully visible switch rather than finding its offscreen semantic node. Revalidation pending CI #236.

## 2026-11-22 — Current caption batch status
CI #247 / 44982837242 passed 55/55 Android 15 tests, unit/debug assembly, Room v1–v4 schemas and release-checker fixtures. CI #248's release retry exposed a test-only accessibility-coordinate scale mismatch; CI #249 / 44984427809 passed all 55 tests with the root-bounds correction. Signed release CI #250 / 44985028603 passed the repeated suite, Room/schema/build gates, production manifest privacy and permanent certificate, and published [v0.1.250](https://github.com/Batmancpu/Player/releases/tag/v0.1.250) (versionCode 250; APK SHA-256 `445ef633f4ac0f09fb27dfd1affad43e5d250c73cd245b4a17ed266601b964b1`). Caption controls have persisted text-size/vertical-position settings, explicit accessible ranges/set-progress, a fully expanded compact-safe sheet and reachable Reset. The signed build has no OPPO acceptance or performance/FPS evidence.

## Next development batch — automatic metadata/artwork
The currently shipped metadata path remains explicit opt-in/manual TMDB search and confirmation. The user requests automatic posters without per-user credential setup, sending only normalized title/year/type in application request fields. Per D-037, implement a publisher-configured app credential treated as extractable/public, explicit local consent, strict direct TMDB hosts, conservative unambiguous matches, deduplicated/cancellable bounded lookup, Room persistence, private offline poster/backdrop cache and opt-out/offline behavior. No publisher credential is configured yet. Keep a no-key build fail-closed without requests, never include the key in source/logs, and request one-time GitHub Actions secret setup only when the full implementation is ready. Do not send paths, full filenames, SAF/document identities, subtitles, media, locale or device/profile IDs; explain the network IP disclosure. No Player backend/provider expansion.


## Automatic metadata source implementation status — 2026-11-22

The latest public APK remains v0.1.250; the local main checkout contains unverified, unpushed source work for the next metadata batch. It adds release-only publisher token injection, token-free settings UI, opt-in detail-page lookup, strict unique exact title/type/year matching, consent-only encrypted settings format v2 with v1 compatibility, and private artwork fetch. No publisher credential is configured. Seven Python release-checker tests and XML/whitespace checks pass; Android tests are written but not run because the workspace has no SDK/Gradle and cannot reach the GitHub proxy. Next: restore push/CI, fix Android failures, add bounded catalogue poster enrichment, then publish one higher-version signed APK at the batch boundary. No phone acceptance is claimed.

## 2026-11-22 — Current automatic metadata implementation status (supersedes earlier detail-only notes)
The current pushed main is `bafec5750195e217f28e405336a148dd83865564`. The uncommitted metadata batch now adds lazy foreground-card lookups (not just title-detail lookups), a 12-card bound, 800-ms serialization, cancellation on card disposal/activity stop, exact unique matching, Room binding, and cache-revision updates so visible Home/movie/show artwork reloads. Consent remains default-off; debug builds and current configuration have no publisher credential, so the app correctly makes no live TMDB requests until the repo owner configures the one-time Actions secret. Even with the shared public client key, TMDB sees request IP and the key. CI #253 compiled production and ran 57 Android 15 tests with 55 passing; two test assertions were corrected locally. New synthetic enrichment test and all source changes await a fresh full CI. Local checks: Python tests 7/7, metadata XML parse, diff whitespace check. No new Release or OPPO evidence. Next: commit/push, inspect full CI, fix errors, then one Release only after green gates and publisher-key availability. No per-install token flow.

### Follow-up after visible-catalogue CI #254 — pending verification
CI #254 / 44989496794 failed app compilation because the visible-job cleanup read the coroutine context inside a synchronized block; the follow-up moves that read outside the lock. Code review also found a race where a late automatic result could overwrite a just-saved user opt-out. Automatic bindings now guard the opt-out sentinel transactionally, and a new Room Android test covers it. An already-open detail sheet is refreshed after the catalogue match arrives. These follow-ups are local/unverified; no APK was produced.

### Follow-up — cancelled-card re-entry (pending verification)
A fast cancellation/re-entry race could leave an in-process attempt marker until another lifecycle event. Visibility hide/Activity stop now remove the marker before canceling tracked work, and old job completion cannot clear a newer attempt. The fake Android metadata integration test cancels the first request after it starts, re-registers the card and verifies its match/artwork retry. CI #255 predates this local follow-up; no result yet.

### CI #255 update — metadata source compiled, UI checks need a correction
CI #255 compiled product and androidTest Kotlin, then ran 58 Android 15 tests (56 passed). The new exact-match visible-card path and Room suppression tests passed. Two older UI helper cases failed: the Glass Manage text appeared before its clickable parent, and the longer shared-key notice was not visible without scrolling. Both tests are corrected locally. A later local improvement also requeues hidden-card cancellation safely, with a first-request-cancel/re-entry test. No APK/Release; full JVM/debug/schema/privacy gate did not run. Follow-ups need CI #256.

### UI correction — publisher setup is not a viewer action (pending verification)
Title details previously mixed missing publisher credential with missing local consent. The screen could show “Open connection settings” even though a viewer cannot supply the publisher key. It now shows a no-personal-key explanation without that dead-end action when the app key is missing, and links to local privacy settings only when the shared key is available but consent is off. Metadata settings labels/copy now discuss consent/preferences and disclose that the shared key is public/extractable; obsolete personal-token-entry strings were removed. CI #256 predates these local edits; test and full CI remain pending. No APK.

## 2026-11-22 — Latest metadata follow-up
Current remote main remains `0eb7e3f`; CI #256 (`44990549563`) compiled and ran 58 Android 15 tests, 57 passed. One test failed because the About row was offscreen after scrolling the same activity; the test now relaunches between states and opens About before the scroll. Local pending changes also clarify the missing publisher key versus user consent and add a keyless details regression. Local diff check, 7 Python checks and edited XML parses pass. Next is main-only push and full CI #257. No APK produced; do not publish until the whole batch is green and a publisher credential exists.

## 2026-11-22 — CI #257 result
Main commit `b6a08d6` compiled production and androidTest sources; 58/59 Android 15 tests passed. The new keyless-details regression raced the details modal entrance/lazy content and saw only its Close control. The local fix adds the adjacent test's finite screenshot transition-settle before querying sheet contents. Next: main push and CI #258. No APK or later JVM/schema/privacy/signing gates ran.

## 2026-11-22 — CI #258 result
Commit `76ae8d7` passed full non-release CI: Android 15 instrumentation 59/59; Python release-checker fixtures, unit tests, CI-only debug assembly and Room v1–v4 schema checks passed. Release-only signing, manifest, signature and GitHub publication steps were skipped by the normal push trigger. No APK/release. Automatic title/artwork source is green but no TMDB results occur until `PLAYER_TMDB_READ_ACCESS_TOKEN` is set once by the repository publisher. No user token is requested; consent remains explicit/default-off. Next: production Glass/navigation/player batch, with OPPO acceptance/performance pending.


## 2026-11-22 — Identity and Glass source clarification
The first brrPlayer signed APK is v0.1.262 (versionCode 262), package `com.mangoloads.player`, release link https://github.com/Batmancpu/Player/releases/tag/v0.1.262. It coexists with legacy `com.batmancpu.player`; Android will not migrate the legacy app's Room database or persisted folder grant. The APK is the identity/offline-preview batch and does not contain the new Glass engine. The user clarified the Music app is the only Liquid Glass code/behavior reference; the keyboard app is icon inspiration only, with no keyboard code/art reuse. Glass integration commit `51be014` is pushed to main and tracked in `docs/WORK_HANDOFF.md` and `docs/GLASS_ENGINE_REVIEW.md`; release CI #263 is running and OPPO checks remain pending.

## 2026-11-22 latest state — offline Glass candidate (main-only)
Remote `main` now contains `180d193` (`fix(privacy): enforce offline-only release and repair Glass dock`), following successful Glass compile/instrumentation run #269 (`44999320588`, parent Glass-fix source `2673757`). CI #269 passed Android 15 UI/integration, unit, debug assembly, Room v1–v4 and privacy tests but was not a release run. Latest commit removes app INTERNET permission and TMDB Actions secret injection, always builds an empty provider credential, and changes merged-manifest/release verifier tests to reject Internet. It reflects user direction: no online metadata; remote details may mislead and fees are unwanted. No address/key and no other network provider. Run #270 (`45000255823`) is validating this stricter offline boundary. Current actual production APK remains v0.1.262, predating brrMusic Glass and offline hardening. Next: inspect run #270; then one signed release candidate only after green. Keep OPPO appearance/FPS/battery/thermal and user phone acceptance pending. Workspace shell git push cannot reach its proxy; changes are committed directly to GitHub main via the connected GitHub API. Do not create branches.

### Current CI #271 result and release gate
`0ef027a` is on GitHub main. CI #271 (`45001123629`) passed Android 15 instrumentation and all non-release checks, including the no-INTERNET merged-manifest assertion, JVM tests, debug build, release-checker tests and Room schema v1–v4. It was not a release run. Next: one signed release-candidate run for the complete Glass/offline batch, then inspect certificate/version/hash/privacy and GitHub release publication. No APK yet; current released package remains v0.1.262. Do not claim Reno10 appearance, FPS, thermal or battery acceptance before measurements/user report.

## Published batch — v0.1.272 (2026-11-22)
Current signed release: https://github.com/Batmancpu/Player/releases/tag/v0.1.272. CI #272 (`45001848034`, `8abf4a9`) passed Android 15 and release gates. Package `com.mangoloads.player`, versionCode 272, APK SHA-256 `575676d2724ab127c6ec4eb1b672eda981568e9f7e6c103c91c165f20420d21c`, permanent certificate SHA-256 `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`. Release manifest confirms no Internet permission and backup disabled. Includes brrMusic Glass engine/dock; keyboard app remains icon-only inspiration. No online metadata: user rejects it due misleading results/possible fees. User phone checklist at `docs/PHASE1_PHONE_TEST.md`; handset acceptance, device appearance and performance remain pending. Next: local artwork/sidecars and player quality, then measured device performance when evidence is available.

### Local artwork batch in workspace — 2026-11-22
After publishing v0.1.272, work continued on adjacent local artwork. `LocalArtworkResolver` performs a read-only bounded query under the persisted SAF grant and uses filename-only exact matching; generic movie covers are avoided in folders with multiple videos. It supports JPG/JPEG/PNG/WebP siblings, returns local content URIs and adds no image database rows/network permission/media-byte access/source writes. Cards and hero prefer local images. Pure matcher JVM tests and Python contracts are present; 19 Python tests and `git diff --check` pass. Kotlin/Android UI/CI not yet verified; no APK. The source changes are pending commit to main and the next action is a full CI run.

### 2026-11-22 Apple TV visual audit continuation
The user requested deeper research of Apple TV in iOS 27 and Reddit feedback and wants the resulting principles to drive the next release. `docs/APPLE_TV_REFERENCE_AUDIT.md` is the working source index and screen-by-screen acceptance matrix. The content hierarchy is hero + local Movies/Shows poster shelves + direct search; details precede playback; only bounded controls/navigation receive Glass; motion is restrained, stable and reduced-motion aware; titles/art/subtitles must remain readable. Reddit issues (clipped episodes, control-size shifts, overlarge focus movement, low contrast, poster failures) are nonrepresentative reports used as regression cases only. User privacy direction is local-only with no metadata providers, Internet permission or credential. New local art code has a distinct BACKDROP role and avoids cropping portrait art for the landscape feature hero. Local Python suite passes 20/20; diff/XML checks pass. Android compile and screenshot evidence are pending CI; no new APK yet. Continue other high-impact checks before the batch release. Actual CPH2531 visual/performance acceptance is still open.

### CI #289 result (2026-11-28)
The Continue Watching implementation and instrumentation compile. CI #289 passed 56 of 57 synthetic Android 15 tests; the sole failure was an outdated test expecting an offscreen lazy Movies row to expose its card before scrolling. Removed that assertion; Home selection and the filtered Movies card remain covered. This test correction is pending full CI. No APK or handset acceptance. Next: integrate this correction, verify green CI, then remove obsolete online-provider implementation and private credentials/cache with an explicit Room migration that preserves indexed media and resume state.

### CI #290 follow-up — modal episode scrolling (2026-11-28)
CI #290 passed the corrected Home-shelf navigation test and 55 other Android 15 cases, but the series-details test's generic scroll helper dismissed the modal before `S02 · E01` appeared (56/57 passed overall). The regression test now opens the series from the Shows grid and requests forward scrolling only from the accessibility list below the sheet drag handle; it reports the modal tree if unavailable. No production UI change and no APK. Corrective CI pending.


## Current verified state — 2026-11-28 CI #293
Offline metadata-source removal and legacy provider-data cleanup passed CI #293 (`46186833211`, commit `7f9f00d`): 36/36 synthetic Android 15 tests, JVM/debug, Room v1–v5 and privacy gates. Both database upgrades preserved indexed media. No installable APK or handset check was created. The exact Room v5 schema generated by CI is now checked in, and repository tests require a complete v1–v5 schema history. Continue local player/caption work; keep the one integrated signed APK deferred until final review.


## CI #294 update — 2026-11-28
The checked-in schema verification change (`25e50ae`) passed CI #294: 36/36 Android 15 tests, JVM/debug, Room v1–v5 and offline privacy gates. No APK was generated. Next planned functional improvement: on-device, read-only video-frame artwork with a small private cache, improving poster coverage without sending titles or media anywhere.

## 2026-11-28 — Local video artwork implementation pending CI
Working tree adds an offline poster/backdrop fallback: after safe same-tree sidecar matching, lazily read a validated video via its SAF AssetFileDescriptor and decode one frame no larger than 480×720. Generated JPEGs live only in a 48 MiB/512-entry private cache; filenames are SHA-256 names scoped to the tree/document revision. Folder switch and Forget remove only that tree's generated frames. It never writes to original media or adds a network permission/provider. Optional SAF size/modified columns are cache hints; source ranges honor descriptor offset/length.

Coverage adds JVM cache key/timestamp/LRU/tree-cleanup tests, an Android 15 synthetic SAF frame-decode/cache-reuse/source-immutability/Forget test, and Python privacy/source contracts. Local results: Python 26/26; 23 XML resources parse; `git diff --check` passes. No Gradle executable/wrapper or Android SDK exists in this workspace, so Kotlin and Android evidence await CI. Source, tests and documentation are not committed yet. No APK. Next: push directly to `main`, inspect all CI jobs/screenshots, fix every failure, then continue local subtitle timing and player/accessibility polish. Actual Reno10 artwork, performance and acceptance remain unknown.

CI #295 (`46190052292`, commit `859b6d7`) failed production compilation before tests because the new resolver's final cache expression lacked an explicit `return` in a block-bodied function. Corrected it locally and added a Python regression contract; no Android artwork test ran. This source/context correction must be pushed and revalidated by full CI. No APK.

## 2026-11-28 — Current continuation after CI #296
Main is `687ed71be4cec28fbca6e95a6e0eed744e25eb86`. CI #296 compiled production but JUnit rejected the new artwork test due to an inferred Boolean return from `runBlocking`; the later Pixel Launcher ANR dialog contaminated UI cases. A `runBlocking<Unit>` fix plus source contract is local and not yet CI-verified. The thumbnail cache still needs a clean Android decode/source-immutability/Forget result. Subtitle delay/reset is in progress locally after this repair. No installable APK was made. Keep one final signed APK deferred until integrated features and efficiency/privacy checks are complete; actual OPPO appearance/performance/acceptance remain unverified.


## 2026-11-28 — Current pending player batch
The video-frame artwork source fix is on main at `687ed71`; CI #296 compiled production but JUnit rejected the artwork Android test because it inferred Boolean from `runBlocking`, and the Pixel Launcher ANR dialog contaminated subsequent UI cases. The local correction forces `runBlocking<Unit>`. In the same pending integrated slice, the caption sheet adds bounded ±10-second/100-ms timing adjustment and reset, persisted only in the existing app-private visual preferences. A Media3 1.11.1 `SubtitleParser.Factory` wrapper offsets cue timestamps, preserves cue content/duration and handles seek windows; the player reparses the same item at its current position on slider release. Negative delay retains earlier cues to keep active captions across seeks. Synthetic SRT playback, parser-window, preference and accessibility tests are added. Local result: 30/30 Python tests, 21 XML parses and `git diff --check`; Android compile/JVM/instrumentation/screenshot/privacy CI is not yet run for this working diff. No APK.

## 2026-11-28 — Main CI #297 compile follow-up
Current remote main is `97677a313b4c30e12b104685a010be0cd48ad3ea`, CI #297 (`46192469798`). Kotlin stopped at `LocalSubtitleTiming.kt:5`: Media3 1.11.1's `CuesWithTiming` is in `androidx.media3.extractor.text`, not `common.text`. Implementation and test imports plus a Python assertion are corrected locally. No Android/JVM test ran. CI #296's test-discovery issue is also corrected by `runBlocking<Unit>` in `97677a3`, but artwork instrumentation has not run. Current combined player slice includes local accessible ±10-second timing adjustment/reset, player reprepare at the current position, and parser/seek/synthetic sidecar tests. Canonical device-testing steps now reflect D-039 offline-only behavior; no metadata/subtitle online testing. Static checks must rerun, then push the compile/context fix to `main`; no APK or CPH2531 claim.

## 2026-12-04 · Current design implementation
Baseline v0.1.390 previously published. The follow-up redesign includes a charcoal catalogue, artwork-led phone hero, profile/settings, refreshing, local genres, detail credits and file languages, and compact playback with in-session rotation. TVmaze for confirmed series is explicitly authorized alongside Cinemeta and MetaHub. A folder grant automatically starts indexing. Check the integrated signed workflow and OPPO phone evidence before recording release acceptance.

Signed v0.1.392 is now published and download-verified. Source cda3ab0, workflow 47267589024, 54 Android 15 tests plus all release gates. The existing package and permanent certificate match v0.1.390. The release stays arm64-v8a. See DEVELOPMENT_LOG.md for hashes and device checks.

Current signed release is v0.1.395, from cf08bfe via run 47298559579. Matched movie credit photos use keyless Wikidata/Wikimedia Commons and retain individual attribution. The glass dock passed compact emulator swipe verification. Real Reno10 appearance and frame pacing await device measurement.

The previous signed release was v0.1.397 from 56441af, built and published by CI 47348701081. Active controls use the published Backdrop 2.0.2 engine with bounded source capture. The Android 15 emulator verified the optical fixture, navigation and playback-menu behavior. Physical device performance remains pending.
## 2026-12-07 — Durable continuation handoff

The reported “files missing” error came from a fresh task workspace: `/workspace/Player` was not mounted there, and the previous `/workspace/shared` handoff artifacts were not persistent across tasks. The repository was restored from GitHub `main` at `2482a6f`. The authoritative checkpoint and next steps now live in tracked [`docs/CONTINUATION_HANDOFF.md`](docs/CONTINUATION_HANDOFF.md), including clone commands, completed and pending work, known CI/device limits, and a resume prompt. Start a new environment by cloning `https://github.com/Batmancpu/Player.git` if needed, then read `AGENTS.md` and its mandatory context. No application behavior or APK changed in this documentation-only recovery. The handoff is committed and pushed as `f613312`.
## 2026-12-07 — Cloud startup recovery status

A later task reported that its selected Cloud environment became unavailable after startup and its configured proxy could not be reached. GitHub’s repository API confirms the source and `docs/CONTINUATION_HANDOFF.md` are available on the default branch. Future agents can read the project state directly from the repo without `/workspace/shared` or workflow artifacts. Continue implementation after obtaining any working checkout and shell; do not treat the environment error as lost project work.
## 2026-12-07 — GitHub-first continuation

The user reconfirmed `Batmancpu/Player` and requires project state to be available directly in GitHub, not dependent on a Cloud workspace or workflow. GitHub API verified public visibility and default branch `main`. The tracked continuation handoff now instructs agents to inspect and make safe, reviewable changes through GitHub tools when shell access is unavailable, and to report Gradle/emulator/signing/device checks as unverified when they cannot run. Do not ask the user to re-identify the repository or restore a task-local workspace.

## 2026-12-07 — Current published brrPlayer version

CI [432](https://github.com/Batmancpu/Player/actions/runs/47797952212) published [v0.1.432](https://github.com/Batmancpu/Player/releases/tag/v0.1.432) from `18b43d3`. All 63 integration tests passed across three shards after the retry of a disconnected emulator. Isolated offline H.264 playback, JVM, Room, optimized launch, package checks and permanent signing passed. The Android 15 x86_64 emulator used ARM64 translation and selected `arm64-v8a` for both real signed APKs. It clean-installed v0.1.423, installed v0.1.432 over it and opened the folder chooser on both versions. The public download was verified as `com.mangoloads.player`, versionCode 432, ARM64 only. APK SHA-256 `af6be3944b3e65e72313453edcd0b9ba633d496331d7bf3787400cb8738efa5e`. The permanent signing certificate SHA-256 is `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.


## 2026-12-07 — Reference fidelity execution checkpoint

Main is at G08 commit `ecdf4d7f66f23eba81f8b31e573499f6caac898c`, parent G18 `84ea12b9f8dd843f795ac035394f2f62000b6ad8`. CI 436 (`47875930901`) passed G18 source/JVM, offline playback, three Android 15 shards, R8 launch, Room v1–v6, ABI/16 KiB, native license/privacy and screenshots; ARM64 development APK run 24 (`47875930614`) succeeded. G08 CI 437 (`47879232696`, attempt 2) passed 65 Android 15 tests (26+23+16), source/JVM, offline playback, R8 launch, Room, ABI/16 KiB, privacy/license and screenshot checks. Shard 1 was rerun alone after emulator disconnection; all 23 passed. ARM64 APK run 25 (`47879233058`) succeeded. Both main-push runs skipped signing/publication. The inspected synthetic dock capture shows Movies tinted under the lens and Home neutral/committed; exact spatial partial-glyph feathering, artwork-matched optics and physical Reno10 performance remain unverified. Four originals were inspected; the Apple Search recording and one historical brrPlayer clip were unavailable. Next exact action: implement/test G21 Search lens with safe backdrop sampling and inspect CI screenshots.


2026-12-07 — G08 is on main as `ecdf4d7f66f23eba81f8b31e573499f6caac898c`. Android CI 437 (`47879232696`, attempt 2) passed 65/65 Android 15 tests across three shards; shard 1 was rerun alone after its emulator disconnected. The tint-follow test passed and its synthetic screenshot was inspected. Fast ARM64 development APK run 25 (`47879233058`) succeeded; no signing or publication occurred. Next work: G21 Search lens transition. The Search source clip and one historical clip are unavailable; Reno10/Mali-G68 performance is unmeasured.


## 2026-12-08 — G21 test-route correction
The repeated Search `148→148` instrumentation failure was traced to a wrong test fixture: it composed legacy `LocalLibraryContent` (fixed `Column` search field plus separate results list), not the production `Cinema` route. CI #455 artifact 16142627193 shows the fixed field while result cards move. This does not prove a production geometry defect. The regression has been redirected locally to production `Cinema` with synthetic seeded view-model state and the MainActivity edge-to-edge insets; Android runtime trace is pending. CI #455 also exposed an independent N02 test failure before Film 9 selection; inspect its artifact before correcting.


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


### 2026-12-11 — Batch 8 production delivery
Owner authorized direct execution. Scope V09–V12/V14–V17. Details synopsis sheet, truthful local facts, explicitly external trailer links, local preview and episode playback origins, cast navigation, hidden-title restoration, appearance layout, player menu navigation and live caption labels. Actual v0.1.522 added to history. Source dcf66a91a8ddc43cb8ebe6386c73786b82e0df45; CI #523 (48825007238) terminal success, 130 Python checks, JVM, Room, offline policy, optimized ARM64 APK, permanent signing and publication. Published v0.1.523/versionCode 523, com.mangoloads.player, ARM64, 21,100,270 bytes, asset 866240986, 2026-12-11T16:34:52Z. APK SHA-256 93101ba13f8911015c7d2c4a2b7660308f88b29410aefb74dd86253f26104eed; permanent v3 certificate SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf. Exact tag/source and asset digest verified. Optional emulator/SAF/offline tests skipped by policy. Existing file manager/scanning retained; physical fidelity, FPS, gestures, rotation, upgrade and device acceptance not verified. Broad Glass redesign deferred. Optional test selector aligned with new Back description in closeout; not executed. Batch 9 not started.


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

### Round 4 delivery checkpoint

The integrated product source c3928f7 passed the Android, optimized, offline, focused and paired checks. The signed ARM64 release is being published. See docs/phone-parity/round-4/STATUS.md for run IDs and the remaining online autoplay and software-emulator performance limitations.

### 2026-12-19 — Round 4 delivery verified

Published [v0.1.1422](https://github.com/Batmancpu/Player/releases/tag/v0.1.1422) with the permanent ARM64 signer. Release CI 50456077920 verified public bytes, tag, package, version and certificate. Online autoplay and software-emulator performance remain open as documented in docs/phone-parity/round-4/STATUS.md. Next action is bounded provider and performance investigation when evidence is available.

### 2026-12-20 · Glass Experience B2 checkpoint

Mango 3b41f39 supplies the pinned live menu renderer. Player integrates profile, title and episode menu shells with a legacy window fallback. See docs/phone-parity/glass-experience/STATUS.md for CI, measurements and release evidence. B3 follows the verified B2 release.

B2 footer actions remain visible outside the scrolling sheet body.

B2 verified; root-owned profile and menu integration pinned to Mango 3b41f39.

2026-12-20 · Glass B2 v0.1.1622 published and upgrade verified. B3 rail, edge and Search pin Mango 58063ee; verification pending. See glass-experience/STATUS.md.


### Player quality · 2026-12-21

Player quality Q0–Q5 is authorized. Current execution evidence is in docs/player-quality/STATUS.md. Water integration remains separately gated.

### Player quality repair · 2026-12-21

Search now ranks exact, prefix, token, initials and filename matches with stable ties. A test compilation failure was corrected. See docs/player-quality/STATUS.md.

### Player quality Android repair · 2026-12-21

Ratings now caches misses per immutable generation. The isolated Android stress test checks 10,000 IDs, 100 reads and 10 store reopens. Full process-death and handset timing evidence remains pending.

### Player quality local verification · 2026-12-21

Android 15 failure was traced to an unsynchronized settings-mode change in the route test. The fix waits for the existing mode-applied condition. Local app unit tests, Android instrumentation compilation, benchmark variant compilation, macrobenchmark APK assembly and 166 host checks pass. Android execution and exact-head CI remain required. No handset benchmark is inferred.

### Player quality redirect follow-up · 2026-12-21

Catalogue redirect checks now run with OkHttp automatic redirect following disabled, preventing an unreviewed destination request. Local app unit tests and debug, Android instrumentation and benchmark compilation passed. Exact-head CI is pending.
