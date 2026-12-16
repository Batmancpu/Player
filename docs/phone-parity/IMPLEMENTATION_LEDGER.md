# Phone fidelity implementation evidence

> 2026-12-16 — [Resume J0–J7](08-RESUME.md) after 42a07f8. CI 1167 optimized passed, 1168 missing FFmpeg, 1169 failed 22 device cases. Added focused encoder preflight, separate focused queue, XML summary and single capture collection. Fifteen local workflow checks passed. Remote validation and release pending. Next run the focused visual selector in the amendment and repair the shared canvas assertions.

Baseline c8858cc8b85f792dd8910048136c8ec6f1a831f0, production 1148.
Source diff from 9e342154 is limited to OnlineTrailerPanel.kt. Existing focus/pause fix retained.
No handset, live-provider or rendered visual acceptance has been established.

| Case | Environment / evidence | Result | Next |
|---|---|---|---|
| J0 | Host focused Python trailer lifecycle and owned boundary | PASS 1 and 3 | CI Android verification |
| J0 | Host full Python suite, 159 tests | EXTERNAL BLOCK, 1 failure and 2 errors from missing pinned NextLib submodule | Run checkout with recursive submodules in Actions |
| T01 | Node fake wrapper, repeated acknowledged request and stale poll source contract | PASS locally | Android integration |
| R02–R06 | Durable marker and incident protection under implementation | UNVERIFIED | Fault injection and device runs |
| V01–V13 | Recording anchors in 01-EVIDENCE | UNVERIFIED | Capture and inspect rendered fixtures |
| P01–P03 | No Android SDK or emulator in this workspace | EXTERNAL BLOCK | Actions device tests and upgrade checks |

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

### 2026-12-16 — Settings device journey stabilization

Ordinary, optimized and focused visual checks passed. The full device suite identified intermittent settings navigation and backup scrolling failures. The tests now reveal the settings back action, wait for Home after closing settings, and scroll the backup list in small steps while tolerating window transitions. Verification remains in progress.

### 2026-12-16 — Playback side control isolation

The full suite passed three device shards and offline playback. One direct volume gesture failed after alternating controls. The test now waits for previous controls to leave the video surface and for Android volume readback to settle before asserting the actual stream change. The revised full suite remains pending.

### 2026-12-16 — Preview touch verification

The latest full run passed the playback slider, settings and poster journeys but one compact preview touch missed its target. The test now reacquires visible bounds after screenshot capture and verifies delivery through the actual play callback. All other gates passed. The full rerun is pending.

### 2026-12-16 — J0–J7 integration verified

The integrated source at `e7a50a19a3d0ec662609e6749b8d7ca9a1a48681` passed [ordinary CI](https://github.com/Batmancpu/Player/actions/runs/49823300302), [optimized CI](https://github.com/Batmancpu/Player/actions/runs/49823336504), [focused visual checks](https://github.com/Batmancpu/Player/actions/runs/49823342227), and the [full Android 15 suite and offline playback](https://github.com/Batmancpu/Player/actions/runs/49823349501). All four device shards passed. Captured navigation frames and motion evidence were inspected. The release commit changes only these records and removes the temporary verification dispatcher. The signed ARM64 publication is initiated by this commit. Physical OPPO behavior and live external provider availability remain dependent on the owner's device and network.

### 2026-12-16 — J0–J7 release closeout

[**v0.1.1211**](https://github.com/Batmancpu/Player/releases/tag/v0.1.1211) published the signed ARM64 APK for Obtainium. Release source `83e48c76f23f434f8ed55d3e9de5d43115040b95`. [Release workflow](https://github.com/Batmancpu/Player/actions/runs/49827200571) passed verification, signing and publication. The signing job verified the permanent certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. Package identity remains `com.mangoloads.player`.

The integrated code at `e7a50a19a3d0ec662609e6749b8d7ca9a1a48681` passed [ordinary](https://github.com/Batmancpu/Player/actions/runs/49823300302), [optimized](https://github.com/Batmancpu/Player/actions/runs/49823336504), [focused visual](https://github.com/Batmancpu/Player/actions/runs/49823342227) and [full Android 15 and offline playback](https://github.com/Batmancpu/Player/actions/runs/49823349501) checks. The four device shards completed 229 tests and offline playback completed one test. Captured navigation frames and motion evidence were reviewed. The release commit changed documentation and removed the temporary dispatcher only.

Physical OPPO behavior and live external provider availability remain unverified in this environment. Retain the owner’s private recordings and diagnostics locally. No device data was uploaded for this verification.


### 2026-12-16 — [Owner follow-up after 1211](round-2/README.md)

The owner reports another inset preview and crash. The v3 trail reaches buffering and records a native exit. Root cause remains unknown. New phone observations reopen dock, header, profile and sheet acceptance. Added the requested Home expansion, return and refresh sequence plus R01–R26 verification. Plan only. No implementation or new release.

## 2026-12-16 — [K0 follow-up audit](round-2/06-VERIFICATION.md#k0-follow-up-audit-of-1211-tests-and-rendering)

Audited production and test paths, including local texture fit, interaction coverage and artifact capture. 160 Python checks passed after initializing pinned NextLib. K0 Android baseline and K1–K7 work remain open.
