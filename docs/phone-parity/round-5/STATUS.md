# brrPlayer Round 5 status

The paired benchmark on 71382549 completed candidate trial 0, then timed out because the baseline uses a different menu landmark. The harness now recognizes both implementations. Full verification and a complete paired run remain required.

71382549 passed optimized host checks and offline playback. Device runs found an unnecessary orientation request that disrupted paused-frame capture, plus stale accessibility nodes and slider injection timing. This checkpoint corrects the test handoffs. The paired benchmark remains in progress.

fa60b14e passed optimized host verification. Android test compilation failed on a duplicate local fixture variable, preventing device execution. The next checkpoint removes that compilation error. No release has been published.

Integrated c24b69f7 passed the optimized build, host contracts and offline playback. Device runs exposed paused-surface recovery, menu-cycle synchronization and legacy accessibility assertions. This checkpoint addresses those failures and expands motion-frame review. Release remains gated on fresh full verification and paired measurements.

Focused transport verification passed on 76c31912, including synthetic composed frames and menu transitions. Offline playback and the focused landscape gesture check passed. The optimized gate found an obsolete physical-side source assertion, and the benchmark timed out while reopening menus. The next checkpoint corrects these and adds reducer-backed visibility and pointer capture. Integrated validation and release remain pending.

Latest verification found reversed side gestures, obsolete title-based test selectors and insufficient caption clearance in short landscape viewports. Corrections are in this checkpoint. Full verification and release remain pending.

2026-12-19 · GO received. Baseline main `cbc1e2b5d4c4e5cda142baa5e993d1aad27a19af`; reference release source `582a5863`. Initialized the pinned NextLib submodule. Baseline host suite passed 161 tests. Initial checkout lacked the submodule.

| Checkpoint | State | Evidence |
|---|---|---|
| P0 | In progress | Baseline host suite passed. Added owned 100 s moving-grid, clock, dual audio, captions and chapters fixture. Device layout and timing evidence pending. |
| P1 | In progress | Transport cells capture one pointer and cancel on disposal or leaving the cell. Existing session controller and idle policy retained. Full reducer and lifecycle verification pending. |
| P2 | In progress | Close and system volume at top; central transport; context above timeline; remaining time toggle. Rotation, collision and accessibility verification pending. |
| P3 | In progress | Fixed 10 s skips, bounded hold scan, symbol interpolation and separate arrow rotation. Tests added; device and optimized verification pending. |
| P4 | In progress | Shared transport pose drives the rotated GL patch and glyph travel. Optical tuning and rendered verification pending. |
| P5 | In progress | Anchored single menu shell and descending speed list. Nested pages retained. Transition and route verification pending. |
| P6 | Pending | Caption exclusion geometry, route metrics and paired performance evidence remain. |
| P7 | In progress | Added transport unit tests and synthetic paused transport/menu instrumentation. Full V01–V12 and rendered review pending. |
| P8 | Pending | Signed release requires all gates. |

Next: inspect exact-source CI, focused Android frames, full Android and private optimized results. No release or physical-device acceptance claimed.

## Compilation correction

Source c95bcfff: [ordinary 1423](https://github.com/Batmancpu/Player/actions/runs/50466258063), [focused 1425](https://github.com/Batmancpu/Player/actions/runs/50466268133) and [full device 1426](https://github.com/Batmancpu/Player/actions/runs/50466269975) failed during Kotlin compilation because the local trailer adapter lacked the new chrome arguments. Private optimized 1424 was requested on the same source. No device evidence was produced. The correction supplies compatible defaults for the trailer adapter, adds caption menu clearance, and records bounded per-phase presentation metrics. Recheck all gates on the correction.

## Presentation and test correction

Source 6c202ed3: ordinary 1427 and optimized 1428 stopped at the stale first-frame source contract after adding metrics. The correction updates that contract and adds Info, accessible selected speed markers, per-page menu scrolling, bounded seek feedback and revised device assertions for the new chrome. Focused 1429 and full 1430 results still require inspection. Host suite passed 161 tests locally. New exact-head gates are required.

## Focused test recovery and performance evidence

Source 487015e1 passed [ordinary 1431](https://github.com/Batmancpu/Player/actions/runs/50467344279). Focused 1429 on the preceding revision failed before capture because the test called runOnMainSync recursively. Correct the helper, tag the synthetic video as BT.709, and require the live surface. Add adjacent-frame capture and a paired benchmark with three alternating trials, 30 s and 10 min playback, toggles, seeks, drags, menus and enter/exit cycles. This benchmark requires a separate opt-in dispatch and is pending verification. No release is claimed.

## Verification dispatch recovery

Source 3852aac4 did not dispatch checks because the one-shot workflow retained the preceding SHA in its guard. Correct the guard to the actual parent and exact commit message. The product source remains unchanged. Monitor the new dispatch and verify its four requested runs.

The new baseline checkout increased the pinned-submodule workflow count from six to seven. The host contract still expected six. Update the assertion and require the exact Round 5 baseline ref and benchmark selector. All 161 host tests pass locally. The prior benchmark uses identical application code; the new source changes only the host contract and dispatch records.

## Synthetic capture recovery

Focused 1438 on 5ea49dc9 passed its single Android transport test, including paused seeks, hold cancellation and menu selection. Its evidence collector failed because connected instrumentation removes the app's external files on uninstall. Copy synthetic frames to Download before the test ends and collect from there. The recorded screen was launcher-only, so it cannot establish optical fidelity. Re-run the focused capture and inspect the actual PNGs. Paired benchmark 1440 and full-device 1439 remain separate exact-source runs with identical application code.

## Verification scheduling

The long paired benchmark shared the focused-device concurrency group. Give it a separate group so motion review can run while the benchmark continues. The application code is unchanged. Recheck the focused capture and full device suite on the new source.

## Capture and benchmark recovery

Focused 1451 passed its Android test and copied the synthetic frames, but the collector hit a transient ADB offline state. Retry the bounded pull. Benchmark 1440 completed the ten-minute playback phase, then timed out seeking the hidden Back control. Reveal chrome before the enter/exit phase. Re-run paired measurements on this revision. No release is verified.

## Rendered frame inspection

The successful focused test's composed screenshots show black video behind the controls and captions. These cannot validate glass. Add a landscape profile, PixelCopy surface evidence and a synthetic color check on the composed capture. Preserve diagnostics even on failure. The next run must establish the cause and verify the actual video and optics before release.

## Surface capture diagnosis

The landscape capture failed the synthetic color check. PixelCopy also shows no video, with only optical outlines visible. The compositor alone cannot explain this. Explicitly bind the external sampler, check the first GL draw for errors and use the existing direct fallback on GL errors. Capture the direct surface for comparison if the live color check fails. Reverify before release.

## Landscape visual review

Focused 1466 passed with visible synthetic video and live optics after explicit sampler binding. Inspected paused, hold, drag, speed and transition frames. Captions cross the central controls and the menu covers the timeline. Reserve a side lane for captions when needed and constrain the menu above bottom chrome. Keep the selected speed visible in the scrolling menu. Benchmark 1458 timed out on a hidden Play control before the long-drag phase; reveal chrome before benchmark interactions. Recheck all gates and paired trials.

## Test navigation recovery

Full 1457 exposed legacy tests that still expect a persistent title and unbounded menus. Update tests to verify actual controls and scroll the real menu, including the focused speed selection. Opening clearance now checks rectangle intersection. Focused 1471 reached the speed menu but timed out on an offscreen row. Cancel superseded queued checks only, preserving active runs.

## First-frame capture race

Focused 1476 captured before the first colored frame reached the composed surface. Retain the direct-surface comparison on failure and wait for both the composed and GL captures to contain the owned fixture color. The earlier test edit accidentally dropped the direct comparison; restore it. Re-run verification.


Verification follow-up: optimized build and focused landscape motion capture passed at a422b9b. Full suite exposed intermittent dock reversal, modal choice and slider input tests. Synchronize actual list movement, use the checkbox accessibility action, and settle slider bounds before direct touch. Correct baseline menu detection for paired trials.

Full-suite follow-up: preserve duplicate caption row identity, wait for navigation to settle before measuring Play, and renew side-control visibility immediately before touch. Source  acb5fca paired benchmark remains active against unchanged product code.

Source 752287f fixed duplicate caption selection; full-suite retry still exposed route transition timing and landscape injection issues. Measure the settled route and dispatch screen-corrected touch events through the Activity view hierarchy.

P6: six alternating paired trials completed on acb5fca against 582a586. The comparison flagged clean UI p95 +82%, long-drag p95 +68%, menu p95 +25%, and 10-minute UI p95 +74%. These are emulator measurements with sparse clean-window frame reports. Optimize the external texture filter and redundant redraws, then repeat all paired trials and inspect motion. No release authorized while verification remains outstanding.

Source 33d4ae8 optimized the optical filter and redundant redraws. Optimized build passed. Full-suite test identified ambiguous Play text bounds and delayed slider rendering; target the actual tagged action and wait for pre-draw. Focused capture had a black synthetic frame; rerun while the paired benchmark continues.

Source ff1319f passed focused motion and optimized build; tagged Play action passed its full-suite test. The landscape slider still failed. Claim direct slider events on the initial pointer pass and start the injected gesture clock at actual down; verify focused and full paths.

Focused landscape test still fails after initial-pass ownership. Temporarily trace synthetic pointer delivery and accepted system-volume requests to identify the actual failure. Remove temporary tracing after diagnosis.

Trace showed the synthetic Activity received the down but the slider did not. Compare system-injected coordinates with the Compose root and measured slider bounds.

System trace confirmed the slider was laid out at the correct coordinates while a higher full-width chrome observer won hit testing. Raise the side control above chrome and move it clear of the bottom row in short landscape. Remove temporary tracing.

P6 comparison on 33d4ae8 completed all six trials. Remaining emulator regressions include drag p95 +112%, menu p95 +48%, clean-window p50 +143% with 12–16 reports, and 10-minute video drops 50 vs 0. Specialize clean video shader, reduce optical sample count and move diagnostic callbacks to a worker. Repeat paired trials and inspect optical frames. Full run passed slider and all but one subtitle-off input assertion; use the accessible row action and retain native track assertions.

Host source-contract test still expected the previous nine-tap coefficients. Update it to verify normalized five-tap weights and the separate clean-video program. Product remains unchanged from 440ec58; its Android checks and paired benchmark are running.

Focused motion passed with the specialized shader. Full suite passed slider and subtitle interaction, with one stale nine-tap assertion. Update it to the measured five-tap budget while retaining real pixel, playback and quality-tier checks.

Coalesce pose updates from multiple controls into one immutable snapshot per display tick. This removes repeated list copies and GL requests during simultaneous pose updates. Repeat the visual, full, optimized and paired checks on the integrated revision.

Visual review exposed capture latency after synchronous accessibility actions. Start the capture clock before dispatch and record actual capture times alongside requested times.

Sequential screenshots took hundreds of milliseconds per capture. Extract chronological contact sheets from the synthetic screen recording using device uptime markers to inspect the actual transition frames.

The coalesced-renderer full suite passed playback checks but one catalogue fixture could not bring its circular marker clear of the navigation area. Scroll via the catalogue gutter in bounded steps and repeat the full suite.

- Stabilized the optical playback test by pausing immediately on its first decoded frame before measuring red, then resuming after the blue seek. Full-device verification requested.

The full 77ff0c7 suite passed on all four shards and offline playback. The focused recording exposed a pre-seek frame readiness race. Keep playback active until real surfaces show the synthetic grid, then pause and seek. A previous paired run failed at the final navigation phase after a chrome action expired. Retry rejected accessibility actions with fresh nodes and request the paired measurements again.

Focused motion passed at 3c50e5e. Inspection showed the screen recorder's asynchronous start made uptime-based contact sheets misalign with actions. Add test-only visible synchronization markers and extract sheets from their actual recorded appearance. The integrated run also exposed intermittent optical readiness and nested catalogue scrolling. Keep the synthetic video active until pixels are measured, select the outer details pane and wait for stable preview touch bounds. Repeat integrated and focused checks. Paired benchmark 3c50e5e is queued behind the active earlier run.

The first marker run lost its screen recording during a transient ADB disconnect after test execution. Retry stopping and pulling after reconnect, and require focused test XML with a successful non-skipped result. Re-run focused motion. The integrated 49115c2 suite is running.

Paired run 50519395100 on d9c6aaf completed all six trials. Clean p95 improved 67.1%, drag p95 65.6%, menu p95 49.2% and 10-minute p95 34.8%. Video drops were 0/0 at the 10-minute median. Drag p50 regressed 112.8% (21.8 to 46.5 ms, non-overlapping trial ranges) and enter/exit p50 regressed 8.7%. Investigate the repeated per-tap texture transform and redundant full-surface clear. The next revision maps affine texture steps once per draw and interpolates the base coordinates. Repeat motion, full, optimized and paired verification.

On 367f86f, full Android, optimized and focused motion checks passed. Benchmark 50532877347 completed three trials before a session-reopen readiness timeout during the fourth. Synchronize composition disposal and player release before reopening. Run the 20 navigation cycles before the ten-minute phase to detect lifecycle failures early. Repeat the complete paired experiment.

Paired run 50538768817 passed all six trials on 367f86f's product. Drag p50 remained 76.2% higher (17.0 → 29.9 ms), while p95 improved 78.7%, missed reports fell from 169/565 to 28/828, and 10-minute video drops were zero on both sides. Clean p95 improved 66%. Per-frame composition of each animated lens is a remaining cost. Move animated state reads into graphics layers and a geometry snapshot flow, preserving the same poses. Repeat all gates and paired measurements.

Integrated 6891684 passed optimized, full Android, focused motion and all six paired trials. Clean p95 improved 70.7%, drag p95 improved 66.4%, and 10-minute p95 improved 18.1% with zero video drops. Drag p50 remained 126.3% above baseline (21.4 → 48.4 ms), while missed reports fell from 181/548 to 105/803. Enter/exit p50 rose 15.8% with improved p95. Investigate the residual median using paired frame-stage timings. The opt-in profile keeps the same drag gesture and records input, animation, layout, draw, sync, command, swap and GPU timing separately.

## 2026-12-19 · Integrated verification and release

Product source 6891684 passed [optimized validation](https://github.com/Batmancpu/Player/actions/runs/50548375506), [full Android and offline playback](https://github.com/Batmancpu/Player/actions/runs/50548379707), [focused motion](https://github.com/Batmancpu/Player/actions/runs/50548377701) and [six paired trials](https://github.com/Batmancpu/Player/actions/runs/50548381778). The exact-source push checks also passed. The later e960693 change adds opt-in profiling only, with no product changes. [Frame-stage profile](https://github.com/Batmancpu/Player/actions/runs/50556276737) passed.

Reviewed synchronized open, close and skip contact sheets from the focused run. The menu travels from its anchor, expands into the list and reverses on dismissal. The grid remains registered behind the controls. Owned synthetic media supplied all visual evidence. Hardware GPU, thermals and real HDR/Dolby Vision decoding remain unverified.

Paired medians versus 582a586 show clean p95 114.7 → 33.6 ms, drag p95 199.4 → 67.0 ms, menu p95 250.4 → 68.6 ms, and 10-minute p95 54.5 → 44.6 ms. Both sides recorded zero video drops in the 10-minute median. Drag missed reports fell from 181/548 to 105/803. Drag p50 rose from 21.4 to 48.4 ms and enter/exit p50 from 34.4 to 39.8 ms. The follow-up profile found median swap time 1.2 → 14.1 ms and GPU time 11.9 → 17.9 ms during drag, with 583 versus 781 stage reports. Stage timings can overlap. The remaining median cost is an observed emulator tradeoff with live optical rendering. Physical measurements are needed to characterize it on the owner’s phone.

The release commit removes the temporary dispatcher and triggers the existing guarded permanent-signing workflow. Next action is to verify the public tag, APK bytes, package, ABI, version and certificate from the release run.

## Published release and upgrade verification

[**v0.1.1580**](https://github.com/Batmancpu/Player/releases/tag/v0.1.1580) is public and stable. [brrPlayer-release-1580.apk](https://github.com/Batmancpu/Player/releases/download/v0.1.1580/brrPlayer-release-1580.apk) is the single asset, 22,420,513 bytes. SHA-256 `b072f53236a17caa3e37b52efcc74550f09cb4bb477ed76ff3b1f6f7e9f61cae`. The tag resolves to `1e1a3a3f8647c7189cdc288268f29737ce07c72e`. [Release run 50557627680](https://github.com/Batmancpu/Player/actions/runs/50557627680) verified package `com.mangoloads.player`, versionCode 1580, ARM64-only native libraries, alignment and certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. Public bytes were compared to the signed build.

[Upgrade smoke 50561118284](https://github.com/Batmancpu/Player/actions/runs/50561118284) installed the public 1422 APK, opened the app, installed 1580 with `adb install -r` and launched it successfully. Both selected ARM64 native code. This verifies the signed in-place update path on the emulator. Obtainium can use the stable GitHub release and its APK asset. The automated test did not exercise the owner's private data.

The temporary upgrade workflow was removed in the cleanup commit. No additional product changes followed the release. Physical-device GPU/thermal behavior and actual HDR/Dolby Vision decode remain unverified. The drag median variance and stage-profile evidence are recorded above.
