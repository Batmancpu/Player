## 2026-12-21 · Player quality and Water separation

[Superseding direction](../../player-quality/README.md) · Owner paused the Mango sequence. Keep current rendering frozen. The next explicit Player quality GO starts Q0.00, never automatic B5 publication or B6/B7. Water owns future controls, motion, glass and scroll behavior. Integration requires measured handset readiness and separate approval. Earlier resume instructions below are historical.

# Paired implementation ledger

20 December 2026 · Planning complete. No implementation, builds or publication by the planner. Baseline Player 042d19d, Mango 422f361. [Sequence](05-WORK.md) · [Engine ledger](https://github.com/Batmancpu/expmango/blob/main/docs/engine-implementation/STATUS.md)

| Batch | Player tasks | Mango | Status | Required artifact |
|---|---|---|---|---|
| B1 | W10–15 | E0 | Released and upgraded | Signed launch/seek build + lab |
| B2 | W20–23 | E1–E2 | Pending | Signed menu build + lab |
| B3 | W30–33 | E3 | Pending | Signed dock/Search build + lab |
| B4 | W40–43 | E4 | Pending | Signed sheets/navigation build + lab |
| B5 | W50–53 | E5 | Pending | Signed metadata build + lab |
| B6 | W60–63 | E6 | Pending | Signed video build + lab |
| B7 | W70–73 | E7 | Pending | Signed optimized build + lab + reusable artifact |

After GO start W10. Fetch both main heads, compare with the ledger and verify active jobs before edits. Run python -m unittest discover -s scripts -p 'test_*.py' from Player.

For each W append date, exact SHA and engine pin, observed mode, commands, jobs/attempts, artifact links, observed differences, negative control, fixes, unresolved limits and first next command. Keep implemented, rendered, inspected, verified and released independent. Record version, public download URL, SHA-256, signer and upgrade. Outstanding at planning: exact phone performance, true HDR/DV and device failures, movie portrait failure stage, actual seek trace, rights for branded assets and visual calibration.

## 2026-12-20 · GO, W10–15 implementation checkpoint
Player baseline 0ba6548976c97372e7acaf31de405548cd09647e; latest public release 1580.
Mango baseline 55041a6d04ea87430e9b5a9b68a5ffa98a74408d. Initial recent run lists showed no active jobs. Restored the pinned NextLib submodule; the full host suite passed 161 tests after initialization.
Mango E0 lab is implemented independently. Its exact-head Actions verification and rendered capture are pending. Player has no Mango dependency in B1.
Local B1 work adds a launch cover over the prepared catalogue, waits for loaded resume and local watch state, and gives optional artwork a bounded 700 ms grace. Relative seeks accumulate accepted intent during a 1.5 s burst; absolute seeks and release clear it. Playback opening waits for picture geometry, and caption sizing uses the short viewport dimension. Added stale-snapshot, bounds, lifecycle and viewport tests and a synthetic decoder burst exercise.
Android compilation, actual launch/seek frames, negative controls, paired performance, signed publication and upgrade remain pending. Next: run exact-head Android CI, full device and optimized gates. Preserve rollback to baseline and do not publish until all gates pass.

The first exact-head Android run 50605921235 stopped at two stale Python source assertions after the seek and viewport changes. Updated the assertions to check the new controller and viewport gates. All 161 host tests pass locally. Rerun full and optimized checks on the corrected source.

Corrected source c92e4e7 passed ordinary Android CI 50606326767. Full device and optimized gates remain in progress. Added a paired synthetic decoder test comparing the previous direct-seek path with the coordinator, with three trials per path and bounded timing logs. Added public signed APK install/upgrade verification after publication. Re-run the exact-head gates after this test and workflow change. Mango device run 50606414375 passed PreviewHostTest; capture failed after the test runner removed the app. Mango d9c3d91 reinstalls it before capture.

## 2026-12-20 · B1 gate evidence

Product head b7e5e39311f81323ffc930801eb4f705b3302f6c; no Mango dependency. E0 lab [APK](https://github.com/Batmancpu/expmango/actions/runs/50607543173/artifacts/17358008119) and [recording](https://github.com/Batmancpu/expmango/actions/runs/50607543173/artifacts/17358662274) inspected independently. E0 is debug signed. E1 and E2 are for B2.
Host suite 161 passed. Ordinary CI [50607461427](https://github.com/Batmancpu/Player/actions/runs/50607461427), optimized candidate [50607476373](https://github.com/Batmancpu/Player/actions/runs/50607476373), full Android 15 and offline [50607478199](https://github.com/Batmancpu/Player/actions/runs/50607478199) passed. Earlier c92e4e7 full run 50606343163 failed two screenshot-sensitive artwork tests. The captured failure showed a black trailer hero after its transient window, and the shelf capture showed adjacent round cards. The same tests passed on the final head without weakening assertions. Intermittent emulator timing remains a risk.
Three alternating synthetic seek trials, baseline 151/142/138 ms and candidate 130/154/116 ms to frame metadata near 80 s. Median 142 to 130 ms, maximum 151 to 154 ms. These are decoder metadata timings on an emulator, not physical display presentation or OPPO measurements. Both paths reached 80 s. Per-test logcat in shard 0 [artifact](https://github.com/Batmancpu/Player/actions/runs/50607478199/artifacts/17358754711) contains the records. Added collection from UTP logs because logcat was cleared before the old collection step.
Reviewed portrait/landscape opening screenshots in shard 0. Negative checks cover stale seek snapshots, boundary and viewport readiness. No physical device or HDR/DV validation. Release commit changes only notes, log collection and ledgers. Next: verify public APK and in-place upgrade, then B2 after E2 verification.

B1 [v0.1.1596](https://github.com/Batmancpu/Player/releases/tag/v0.1.1596), source 93b0fcc1674d7476d0db2c23bc373a3cc8142995, public [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.1596/brrPlayer-release-1596.apk), 22,420,513 bytes, SHA-256 a4025cd24117a4433d471a72eb88f0d7988ff5b5e32adf460558ff9ed87bd869. Permanent certificate SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf. [Release CI](https://github.com/Batmancpu/Player/actions/runs/50610755814) signed, downloaded and compared public bytes. The public in-place upgrade job passed on Android 15. The upgrade smoke checks package, version, certificate, ABI and launch; a user-selected folder grant and populated database were not seeded. B2 waits for E2 device evidence and immutable pin.

## 2026-12-20 · B2 integration checkpoint

Mango E1 and E2 verified. E2 source pin 484428f777976f13b02e573e2432485ee8561b3d, [device and library CI](https://github.com/Batmancpu/expmango/actions/runs/50613811128), [lab APK](https://github.com/Batmancpu/expmango/actions/runs/50613811128/artifacts/17361555809), [recording](https://github.com/Batmancpu/expmango/actions/runs/50613811128/artifacts/17361352051). Reviewed menu contact sheet. The lab is debug signed. Player uses a recursive, immutable source submodule and separate library modules. Root scene owns profile and anchored menu morphs; existing window-local menus remain available for separate dialogs. The existing glass toggle and reduced-motion policy remain in force.
Added a legacy-path control and paired production profile interaction test, intermediate compositor frame capture and settings handoff check. The timed metric includes accessibility polling. Compilation, device gates, visual inspection, negative controls and release await exact-head CI. Roll back to Player 2d214b7 or the previous engine pin. No release yet.

B2 initial CI 50615214341 failed during Gradle configuration on an AGP 9 source-set cast. Replaced legacy source-set access with variant static source directories. No device tests ran. Reverify corrected head.

B2 source f9c4537 passed optimized CI 50615618544 and focused menu test 50615623155. The full run 50615620817 passed three shards and offline playback, with one failure in the expanded episode-file test. The test acted on a scrolling accessibility node; it now waits for stable touch bounds. Focused capture showed clipped text on return, corrected in Mango 3b41f39321379c1f9dbedec8a44615e7da48c732. Its [library and device CI](https://github.com/Batmancpu/expmango/actions/runs/50617404227) passed. Downloaded [debug lab](https://github.com/Batmancpu/expmango/actions/runs/50617404227/artifacts/17361704576), SHA-256 ea64697c4c604ff9ba82decadaae0aef61bb0062fab7905ce499f507f0a69aa1, debug certificate SHA-256 5798cf80235bfc902d790a1da9a1edcdd154d9d380c75a567f86ebae25ebeb3e. Reviewed the [sequence](https://github.com/Batmancpu/expmango/actions/runs/50617404227/artifacts/17363255093). The initial consumer paired accessibility-ready times in ms were legacy 1491/3656/1483 and Mango 1118/2461/1131, median 1491 vs 1131. These include accessibility polling and are not frame or GPU times. New pin and live-source assertion require fresh verification. No B2 release yet.

B2 corrected pin 3b41f39 passed optimized 50618142809 and focused 50618146963, including live sampling and settings handoff. Reviewed corrected [frame capture](https://github.com/Batmancpu/Player/actions/runs/50618146963/artifacts/17363147328). Paired accessibility-ready ms were legacy 3679/1779/2077 and Mango 1632/1361/1703, medians 2077/1632. Full run 50618144868 passed three shards and offline playback. Shard 2 first failed a 110 ms caption-cache timing assertion, then on retry failed waiting for a poster row. Poster options already validate portrait dimensions and scope before display, so the row no longer waits on asynchronous image painting to enable. Save still revalidates. Added failure screenshot. Re-run all gates on corrected head.

B2 head 8f15f00 passed ordinary 50621340596, optimized 50621354405, focused 50621358464 and full Android/offline 50621356447. Profile button now draws in the root-owned Mango press layer, with the original accessible action and anchor preserved. Reverify exact source after this migration before signing.

B2 exact head c2fe1c2 passed ordinary 50623271074, optimized 50623285008 and focused 50623290076. Full 50623287718 passed offline and three shards; shard 2 failed the automatic-poster footer action. The screenshot showed the footer below a nested poster list. Moved sheet actions outside the scrolling body so reset remains reachable. Reverify all gates before signing.

B2 source f414bce pins sheet actions outside the scrolling body after the poster reset failure. Exact-head gates and signed release pending.

## 2026-12-20 · B2 verified

Source f414bce passed ordinary [50625534128](https://github.com/Batmancpu/Player/actions/runs/50625534128), optimized [50625543283](https://github.com/Batmancpu/Player/actions/runs/50625543283), full Android and offline [50625545382](https://github.com/Batmancpu/Player/actions/runs/50625545382), and focused [50625548218](https://github.com/Batmancpu/Player/actions/runs/50625548218). Reviewed intermediate open/close frames from the [device artifact](https://github.com/Batmancpu/Player/actions/runs/50625548218/artifacts/17365967055). Live source check passed. Paired accessibility-ready times in ms were legacy 1689/1944/1387 and Mango 3023/1550/1784, medians 1689/1784. Earlier paired run was 2077/1632. The spread and reversal do not establish a consistent speedup. These include UI automation latency and are not GPU timings. The fixed footer corrects the nested-scroll reset reachability failure. Signed release verification follows.

B2 [v0.1.1622](https://github.com/Batmancpu/Player/releases/tag/v0.1.1622) published from 518234f9ac831c2d0f89ca887b404ab078d38d6d. [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.1622/brrPlayer-release-1622.apk), 22,486,049 bytes, SHA-256 84b84b7caf4f1191d7b906e764aa411935b0fbea195603398ddbec5d49d5e161. [Release CI](https://github.com/Batmancpu/Player/actions/runs/50628005593) verified public download and permanent signer; Android 15 in-place upgrade 1596 to 1622 passed and launched. The upgrade smoke did not seed a user folder grant or populated database.
B3 pins Mango 58063ee4156666e13d2b948da2bd4fcad20bc693, with [lab](https://github.com/Batmancpu/expmango/actions/runs/50623859646/artifacts/17365700488) and [library/device CI](https://github.com/Batmancpu/expmango/actions/runs/50623859646) passed. Lab SHA-256 c7d2266ad9df5c930396cec69ae089223dab5831e939e26c009f412c1bf3245c, debug certificate SHA-256 86aabc6f65b4159a7bce592d7039b5db5c40a505ae351f3f78e04abc342b20cd.
B3 integrates root-owned rail, residual edge and single-editor Search. Paired Android frame metrics and accessibility timing, cancel and Back tests await exact-head CI. No physical phone measurements.

B3 initial CI 50629950608 failed compilation on an existing trailing Search callback and a missing edge-controller return. Corrected both; rerun all gates.

B3 focused 50631080063 exposed selected tab accessibility click suppression. Match the previous dock's localized state description so selected Home actions remain available. Reverify.

Full 50631077142 also exposed the nested poster list intermittently hiding its second choice. The poster sheet now owns one scrollable list with a fixed reset footer. Reverify full coverage.

B3 compile correction: restore the Material opt-in on the generic sheet after extracting the poster sheet.

B3 accessibility test now recognizes a navigation action that commits before Android reports the action result, and uses the real target for selected-tab reactivation.

B3 paired instrumentation now samples scroll and reversed dock drag frame durations alongside selection latency.
B3 exact-head CI found a stale virtual-node refresh and a source-contract assertion tied to the previous helper spelling. Corrected both; all 161 host tests pass locally. Reverify Android and performance.
B3 Android exposed an accepted accessibility action without a committed selection in the paired test. Corrected Mango tab selection semantics and wait for actual selection with a physical touch fallback. Reverify.
B3 captured Movies content with Home still marked selected in the legacy dock. Read the latest selected key inside animated dock content to prevent stale accessibility and visual state. Reverify paired and full gates.
The route committed Movies while UIAutomation continued returning the previous virtual dock selection. Clear the accessibility cache before reading the virtual nodes; retain the committed-selection assertion.

B3 [focused 50640238561](https://github.com/Batmancpu/Player/actions/runs/50640238561) and [ordinary 50640234380](https://github.com/Batmancpu/Player/actions/runs/50640234380) passed at e1f76d6. Full device run is queued behind obsolete heads. Isolate full-device concurrency by commit SHA, preserving release serialization and all tests. Reverify the new exact head.

B3 full verification found Search hides the dock after opening its editor. The navigation test now accepts the actual Search route as completion. Emit paired frame metrics and a rendered Search sequence for direct review. Focused and ordinary gates passed at 7a022c9; reverify this correction.

B3 focused interaction passed, but review emission searched the UTP results directory instead of its additional-output directory. Corrected the path; the emitted frame review remains required.

Focused B3 interaction and measurements passed at 2d43258. Review emission failed because ImageMagick is absent on the runner. Use JDK ImageIO for the contact sheet and reverify.

Rendered B3 review now emits successfully. The captured sequence starts after the navigation helper settles, so capture from the actual touch to include the Search transition. Reverify the exact head.

B3 touch-onset review at 82846e5 showed a brief dark interval during route replacement. Retain the outgoing page during tab transitions and record only the underlying shared content, excluding the dock and overlay controls from their own source. Paired emulator frame durations varied widely, with no established improvement. Reverify this source change.

B3 ordinary CI found a source-contract assertion tied to the previous transition spelling. Updated it to check the expanded route transition condition. Reverify.

B3 focused test sent two Back events before the IME or route could settle. Wait for the first result and only send a second if Search remains. Reverify.

B3 full device shard found an intermittent poster-reset test failure after reopening the chooser. The test now touches the visible actions, waits for a real poster row and refreshes virtual nodes. Reverify full coverage.

The full B3 run passed three shards and found a transient Search result hit after IME dismissal in the fourth. The visual test now waits for stable, fresh result bounds and retries the actual touch if the route has not opened. Reverify.

Full B3 found delayed IME/dock restoration and unreliable result bounds on the emulator. Retain destination assertions with a longer settlement budget and use the accessible result action with physical fallback. Reverify.

A full-device test rejected a visible viewport because Android refused to refresh a virtual node. Read a fresh accessibility tree and wait for the actual viewport before injecting swipes. Reverify.

The same virtual-node refresh issue also affects the Continue Watching geometry helper. Removed its stale refresh and read a fresh tree before measuring. Reverify.

B3 passed [focused visual and paired performance](https://github.com/Batmancpu/Player/actions/runs/50677551373), [four device shards and offline playback](https://github.com/Batmancpu/Player/actions/runs/50677549126), and [ordinary checks](https://github.com/Batmancpu/Player/actions/runs/50677743505). Engine pin 58063ee4156666e13d2b948da2bd4fcad20bc693. Reviewed the Search transition frames. Three alternating emulator trials, median of per-trial frame percentiles in ms, legacy / Mango

| Scenario | p50 | p95 |
| --- | --- | --- |
| Scroll | 529.96 / 460.79 | 758.80 / 667.37 |
| Reversed drag | 437.02 / 238.21 | 498.56 / 267.19 |

Selection ready medians 2173 / 1863 ms. Software-emulator results are highly variable and do not establish physical-device performance. Signed release and public upgrade verification follow.

B3 [v0.1.1751](https://github.com/Batmancpu/Player/releases/download/v0.1.1751/brrPlayer-release-1751.apk) published from 467fe470a3e9eca95e43b99f5532ec4ea7fbb5e9. [Public upgrade verification](https://github.com/Batmancpu/Player/actions/runs/50679526367) downloaded 1622 and 1751, verified the permanent signer and installed 1622 → 1751 in place. APK SHA-256 b61b05e34f131075d99af10c5ea004b2bf4ab098a1170f947896f18bb2a208d4. Signer SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf.
B4 pins E4 131dd4e610a0caff8f3999dac6fc5a3b18b8f6ef. Settings, synopsis, cast and track sheets are migrated to the root-hosted material; legacy paths remain available. Route, canceled-drag, keyboard, paired frame and device verification are pending.

B4 follow-up: the shared Mango track respects caller width and exposes its action on the same node. Pin 8e67f6b2d7ff387c46bbfb04d3ebbbf3bb5ad18d, verified in [Mango CI](https://github.com/Batmancpu/expmango/actions/runs/50698262024). Player retains separate root and detail scroll positions and clears Search focus after keyboard dismissal. Full device verification is pending.

B4 full run 50721328939 exposed an intermittent poster-picker action lookup. Open the menu through current accessible controls, refresh the tree and retain the fixed footer assertion. Reverify the full suite.

B4 rerun found stale settings-mode and virtual poster footer lookup failures. Synchronize the requested Compose mode, activate current route controls, and touch the visible enabled poster footer. Reverify all gates.

B4 passed [full Android and offline gates](https://github.com/Batmancpu/Player/actions/runs/50725576219), [ordinary build](https://github.com/Batmancpu/Player/actions/runs/50725573658) and focused settings, search, AMOLED and backup journeys. Reviewed the [rendered settings sequence](https://github.com/Batmancpu/Player/actions/runs/50725585345). Three alternating emulator trials, median legacy / Mango: ready 2293 / 2344 ms, window p50 473.74 / 453.06 ms and p95 653.93 / 669.95 ms. These software-emulator measurements are variable. Pin 8e67f6b2d7ff387c46bbfb04d3ebbbf3bb5ad18d. Signed release publication follows.

B4 [v0.1.1861](https://github.com/Batmancpu/Player/releases/download/v0.1.1861/brrPlayer-release-1861.apk) published at d8cf5be2af2db0b4a9906165784043581b816448. APK SHA-256 d41a8633f26773c158e5c3b79aecf9c1f2de410d367860628162b1706a0c6b94, permanent signer 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf. [Public upgrade verification](https://github.com/Batmancpu/Player/actions/runs/50727900829) is running.
A supplemental focused poster rerun found a virtual row lookup race after the full suite passed. Use the visible row bounds and accessibility scrolling, and recheck it with B5.
B5 pins the verified E5-capable revision 8e67f6b2d7ff387c46bbfb04d3ebbbf3bb5ad18d. Metadata projection, artwork host validation, local edition facts and preview consent are under verification.

B5 ordinary CI caught a source-contract assertion using the previous artwork argument. Update it to require approved-host validation for both poster and backdrop, and rerun all gates.

B5 device verification caught edition-picker accessibility labels losing exact filenames. Keep the concise visible label and restore the full filename in the accessible description. Reverify all gates.

The [synthetic failure screenshot](https://github.com/Batmancpu/Player/actions/runs/50733153554) showed the poster sheet footer outside the viewport. Bound the sheet to the available height, keep the action footer visible, and reverify.

## Paused at owner request — 2026-12-21
The owner explicitly requested an immediate pause. Stop implementation, further dispatches and releases until a new GO. Previously dispatched runs may finish independently.

B1–B4 are published. B4 [v0.1.1861](https://github.com/Batmancpu/Player/releases/download/v0.1.1861/brrPlayer-release-1861.apk) passed [public download and in-place upgrade](https://github.com/Batmancpu/Player/actions/runs/50727900829), 1751 → 1861. APK SHA-256 d41a8633f26773c158e5c3b79aecf9c1f2de410d367860628162b1706a0c6b94, permanent signer 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf.

B5 is unshipped. Last implementation head 040e2f876151de70cc3ef1be7e586c971696665b fixes the poster sheet footer after a synthetic failure screenshot showed it below the viewport. [Verification dispatch](https://github.com/Batmancpu/Player/actions/runs/50733618480) launched [full/ordinary and focused runs](https://github.com/Batmancpu/Player/actions?query=branch%3Amain). At pause the ordinary run 50733618502 was pending and the dispatched runs 50733643714, 50733640385, 50733637587, 50733635002 were queued or running. Recheck their conclusions and exact head before resuming. No B5 release has been authorized by a passing gate yet.
B6/B7 remain unintegrated. Partial B6 draft Git object 2ad5ffc938a0e97e1f278c13f723e7eb432f4a44 is unreferenced and may be garbage-collected. Rebuild or recover it if available. Resume B5 verification and signed release first, then B6 and B7 in order. Preserve existing signing, data and all gates.
