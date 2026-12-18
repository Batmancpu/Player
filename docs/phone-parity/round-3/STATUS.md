# Round 3 execution ledger

### 2026-12-18 · Motion inspection

Reviewed high-rate synthetic navigation frames and the menu handoff. The Search result uses a placeholder, so those frames cannot establish artwork continuity. Retrieve the real read-only SAF portrait and independent artwork-role captures from the full-device artifacts. Product sources remain unchanged. [Timestamped video](https://github.com/Batmancpu/Player/actions/runs/50304243487) was reviewed. Next inspect the owned artwork captures, then publish.

### 2026-12-18 · Motion review

Reviewed the timestamped synthetic recording at one-second intervals. Home, profile, settings, Search, Details and anchored menu render; the transition occurs between samples. Extract higher-rate motion sheets around the observed routes for closer review. Product code unchanged. [Recording extraction](https://github.com/Batmancpu/Player/actions/runs/50303804535) succeeded.

### 2026-12-18 · Video review tooling

The recording archive contains the validated synthetic video and no individual frame files. The first contact-sheet attempt lacked ffmpeg on the runner. Install the same video tooling used by the capture job, then inspect timestamped motion sheets. Product sources unchanged. [Extraction failure](https://github.com/Batmancpu/Player/actions/runs/50303559695) was caused by the missing executable.

### 2026-12-18 · Recording review recovery

Focused dock passed with measured hues +78 and -84. The uploaded artifact did not contain the individual compositor files, so review the verified synthetic screen recording as timestamped contact sheets. Product sources remain unchanged. Publication awaits this review. The first extraction [failed](https://github.com/Batmancpu/Player/actions/runs/50303155001) because the individual frames were absent from the artifact. The archive digest matched the GitHub artifact metadata. Read the screen recording from that same archive instead.

### 2026-12-18 · Integrated candidate 75e8268

Round 3 integrated source 75e8268 passed ordinary 1337, optimized 1338, full Android and offline 1339, four-profile visual and matched comparison 1340, Home dock 1341 and compound dock 1342. Reviewed Home, Details, navigation, and actual held dock captures. The dock crossing measured red-minus-blue +78 / -84 across the artwork boundary. Retrieve the recorded synthetic transition frames for final visual inspection. No release yet. Online autoplay remains contained and physical-phone behavior unverified.

[Ordinary](https://github.com/Batmancpu/Player/actions/runs/50298093010) · [Optimized](https://github.com/Batmancpu/Player/actions/runs/50298117643) · [Full Android and offline](https://github.com/Batmancpu/Player/actions/runs/50298121859) · [Visual matrix and comparison](https://github.com/Batmancpu/Player/actions/runs/50298125248) · [Home dock](https://github.com/Batmancpu/Player/actions/runs/50298128586) · [Compound dock](https://github.com/Batmancpu/Player/actions/runs/50298131925). The comparison used synthetic titles and absent artwork. Emulator frame timing is noisy and does not establish phone performance. Next inspect recorded transition frames and publish with the permanent signer after removing the one-time workflow.

[Directive](README.md) · 2026-12-18

Baseline main 066c8725312c70848d833c30dec696bb7401c586, production 1264. See dated evidence below for committed source and Actions runs. Partial rendered inspection only. No phone acceptance or release claimed.

| ID | State | Implementation and evidence |
|---|---|---|
| R3.0 | Partial | Four visual profiles and a matched baseline/candidate route harness now await CI. Baseline 066c872, same emulator and synthetic titles. |
| R3.1 | Partial | Explicit launch state, monotonic 5 s deadline, report v4, bounded native trace parser. Device race and physical crash attribution remain open. |
| R3.2 | Partial | Retained Search projection, stale-selection guard, document-stamp image keys. Search scroll and IME tests updated. |
| R3.3 | Partial | Independent dock/panel finishes, migration and role tokens. Device finish persistence and fallback checks remain part of integrated CI. |
| R3.4 | Partial | Shared mask, bounded API 33 foreground shader and fallback. Focused gesture tests passed on source 50f95a2. Inspect new rendered profiles. |
| R3.5 | Partial | AnchoredLiquidMenu and migrated callers. Profile and detail frames reviewed; season selector journey needs rerun after using its actual clickable owner. |
| R3.6 | Partial | Shared edge contrast, info vector and full-height synopsis sheet. Accessibility and visual profiles await integrated evidence. |
| R3.7 | Partial | Per-title branding/crop and two-entry decoded painter handoff. New rendered handoff test and matched route capture pending. |
| R3.8 | Partial | Identity-bound local IMDb score, episode rail, local frame fallback after image error. Full-device episode playback passed on 50f95a2. Remote score rights remain unverified. |
| R3.9 | Partial | Lease-checked local preview state and decoder disposal, full-bounds playback and fallback. Offline playback passed. Online autoplay remains contained and unverified. |
| R3.10 | Pending | Host tests pass locally. Exact-source optimized, full-device, visual profiles, matched baseline metrics and signed publication remain pending. |

Next verify the exact source SHA in Actions, repair failures, finish pending contracts and inspect rendered artifacts. Preserve the existing signer and package identity. No publication before integrated gates.

### Artwork and episode checkpoint

[Source ee7cfcf](https://github.com/Batmancpu/Player/commit/ee7cfcfcd76a444030d3359d957e1cf0351a4083) passed [ordinary CI 1265](https://github.com/Batmancpu/Player/actions/runs/50253569202), including Android compilation and JVM tests. Follow-up changes add document-stamp artwork keys, full-bounds hero crop and a horizontal episode rail with the complete file list behind an explicit action. Remaining standard dropdowns use the shared menu renderer. Episode interaction tests were updated. The exact follow-up SHA needs optimized, full-device and focused visual evidence. Online autoplay and physical-device acceptance remain unverified. No release published.


### 2026-12-18 · Round 3 anchored menu checkpoint

Source c80c94b passed ordinary CI [1266](https://github.com/Batmancpu/Player/actions/runs/50254817146) and focused Android [1269](https://github.com/Batmancpu/Player/actions/runs/50254845137). Reviewed the focused artifact's Home, Details, Search, profile and settings images and opening frames. Synthetic artwork was absent, so this does not establish artwork fidelity. Full-device [1268](https://github.com/Batmancpu/Player/actions/runs/50254840825) and optimized [1267](https://github.com/Batmancpu/Player/actions/runs/50254836981) were still running when this checkpoint was prepared.

Replace the scaled detached menu with a window-coordinate surface and a single source owner. Migrate detail, search, episode, season, settings, player, replay and file actions. Add a detail menu capture and improve episode card sizing and saved progress. Verify the new exact SHA on Android and optimized CI. Remove the one-time dispatcher after use. No release published.

R3.5 remains unverified until the new anchored surface is rendered and inspected. R3.8 has no verified per-episode synopsis from the current catalogue schema, and no season-specific poster field. Use neutral series art instead of an episode still as a season poster. Live online autoplay, physical-device checks and complete artwork transition evidence remain outstanding. No release gate has been waived.


### 2026-12-18 · Round 3 rendered and device findings

Source ae73e59 passed [ordinary CI 1270](https://github.com/Batmancpu/Player/actions/runs/50256490114) and [focused Android 1273](https://github.com/Batmancpu/Player/actions/runs/50256517823). Reviewed actual detail menu frames. Delay row visibility until the animated surface fits the rows. The earlier full-device run [1268](https://github.com/Batmancpu/Player/actions/runs/50254840825) failed on artwork/title visibility, episode navigation and a report version assertion. Restore a bounded title fallback, explicitly open the full episode file list in tests and update the report assertion. Add a bounded, allowlisted Android native tombstone summary and parser tests, with no raw trace export. The historical crash remains unattributed.

The exact new SHA requires ordinary, optimized, full-device and focused checks. No release has been published. Remove the one-time dispatcher after verification.


### 2026-12-18 · Round 3 diagnostics and presentation checkpoint

Source 0ad6736 passed [ordinary CI 1275](https://github.com/Batmancpu/Player/actions/runs/50258026600) and [focused Android 1278](https://github.com/Batmancpu/Player/actions/runs/50258048272). The [optimized](https://github.com/Batmancpu/Player/actions/runs/50258040809) and [full-device](https://github.com/Batmancpu/Player/actions/runs/50258044819) runs were in progress at this checkpoint.

Add bounded frame deadline percentiles from Android frame metrics, distinguish native and JVM heap observations, and retain sanitized matched exit measurements. Add per-title local branding and crop overrides shared by Home and Details. Native trace parsing follows the Android debuggerd tombstone schema and retains only allowlisted module names, build IDs and relative offsets. See https://android.googlesource.com/platform/system/core/+/6a0266583890fe46838b5e7df4c62cb2fcf3630e/debuggerd/proto/tombstone.proto . No raw trace or source paths are exported.

The host suite passed 161 tests. Verify this exact SHA in ordinary, optimized, full-device and focused CI. The visual and live-provider limitations in STATUS remain open. No release published.


### 2026-12-18 · Round 3 foreground lens and device journey checkpoint

Source [8b94fef](https://github.com/Batmancpu/Player/commit/8b94fef15ce3a32c24bc745f268a4d0252f6009c) passed [ordinary 1278](https://github.com/Batmancpu/Player/actions/runs/50259711692), [optimized 1279](https://github.com/Batmancpu/Player/actions/runs/50259739468), and [focused 1281](https://github.com/Batmancpu/Player/actions/runs/50259746387). [Full 1280](https://github.com/Batmancpu/Player/actions/runs/50259742610) passed offline playback and shard 3 but failed shards 0, 1, 2. XML showed stale episode navigation and image lookup, obsolete appearance preset labels and a Search field accessibility assertion. Fix the actual card/still semantics and season journey, assert independent finish persistence, and check the visible result and selected dock after IME dismissal.

Reviewed opening, closing, return, profile and settings frames from the focused artifact. Menu labels remained legible in these synthetic frames. The placeholder-only fixture cannot establish real artwork quality. The new bounded Android 33 foreground shader samples the recorded glyph layer inside the moving capsule, with a vector fallback on older devices. Shader compilation and visual displacement require device verification. The next exact SHA needs ordinary, optimized, full-device and focused checks. No release published.

### 2026-12-18 · Episode fallback and preview ownership

Source [dde672e](https://github.com/Batmancpu/Player/commit/dde672ea55cd94417f93a10c257ec967f57ee280) passed [ordinary 1282](https://github.com/Batmancpu/Player/actions/runs/50266529558), [optimized 1283](https://github.com/Batmancpu/Player/actions/runs/50266546209), and [focused navigation 1285](https://github.com/Batmancpu/Player/actions/runs/50266553750). [Full 1284](https://github.com/Batmancpu/Player/actions/runs/50266550085) passed offline playback and shards 1 and 3. Shard 2 failed Search reverse-scroll query text semantics and the real local episode frame after a failed catalogue image. Review shard 0 on completion. The failed image now triggers local frame resolution. Search verifies retained results and selected navigation through visible semantics.

The local preview coordinator now checks state transitions against the current lease and releases the decoder after the poster fade. Unit tests cover invalid transitions and stale callbacks. Next verify all exact-source gates and inspect dock motion captures. Live online playback remains unverified and contained. Provider requirements reviewed at https://developers.google.com/youtube/terms/required-minimum-functionality and https://developers.google.com/youtube/iframe_api_reference . No release published.


### 2026-12-18 · Matched visual and lifecycle verification

Source [50f95a2](https://github.com/Batmancpu/Player/commit/50f95a2f6a33cc0a9eb14ede93ba93434d775085) passed [focused navigation 1289](https://github.com/Batmancpu/Player/actions/runs/50269885032), [focused dock 1290](https://github.com/Batmancpu/Player/actions/runs/50269889051), offline playback and full-device shards 0, 1 and 3. [Full 1288](https://github.com/Batmancpu/Player/actions/runs/50269881059) failed the season test after a physical tap missed the menu. Use the actual clickable owner for the season selector and menu item. Ordinary 1286 and optimized 1287 failed one stale source assertion after the mute variable changed. Update that contract while preserving the audio and ownership boundary.

Reviewed actual navigation, menu and profile frames from 1289. The synthetic missing-art fixture cannot prove artwork continuity. The new test checks the actual decoded painter across an unresolved destination. The new visual profiles cover 320 dp RTL/1.3 font scale, 360 dp/1.0, 412 dp/2.0, and 760 dp landscape/1.3 with reduced system animation. A matched baseline/candidate harness records the same routes, 30 navigation cycles, 20 dock scrubs, frame percentiles and before/after memory on the same emulator. These new checks are pending. No release published.

### 2026-12-18 · Compiler correction

[8260eec](https://github.com/Batmancpu/Player/commit/8260eec1224a827df4a381a6de321075852fe02b) failed [ordinary 1291](https://github.com/Batmancpu/Player/actions/runs/50272796391), [optimized 1292](https://github.com/Batmancpu/Player/actions/runs/50272814458) and device compilation. Kotlin reported an unresolved acceptedModel reference in the hero placeholder condition. Replace it with acceptedPainter. No visual profiles, baseline comparison or release were verified on that SHA. Retry all exact-source gates.

### 2026-12-18 · Verification dispatch correction

Source a82ada3 corrected the compiler error. Its one-time dispatcher [skipped](https://github.com/Batmancpu/Player/actions/runs/50279005372) because the predecessor guard still referred to the previous commit. Correct the guard for the next exact head without changing product code. Ordinary [1296](https://github.com/Batmancpu/Player/actions/runs/50279005318) is in progress. All other gates remain pending.

### 2026-12-18 · Handoff test compilation

Source 0f06db6 dispatched the intended checks. Device test compilation failed because CinemaHeroArtwork requires onResolved. Correct the test invocation and retry exact-head verification. Visual gates and release remain pending.

### 2026-12-18 · Visual matrix correction

Source 4b26bdf passed [ordinary](https://github.com/Batmancpu/Player/actions/runs/50280754169) and [optimized](https://github.com/Batmancpu/Player/actions/runs/50280769221); [full device](https://github.com/Batmancpu/Player/actions/runs/50280773347) offline playback passed. [Visual profile run](https://github.com/Batmancpu/Player/actions/runs/50280777409) found the forced RTL configuration ineffective and a landscape list result missed by the grid-only test selector. One shard lost its emulator connection. Correct the profile locale and selector, then retry. Matched visual comparison and release remain unverified.

### 2026-12-18 · Search snapshot correction

[3f5b02d](https://github.com/Batmancpu/Player/commit/3f5b02dd8387fd86911cbd0181d65b71d70bf950) passed [ordinary](https://github.com/Batmancpu/Player/actions/runs/50282954711) and [optimized](https://github.com/Batmancpu/Player/actions/runs/50282973796). [Visual profiles](https://github.com/Batmancpu/Player/actions/runs/50282981051) reached Search but navigation remained blocked on all profiles. [Full device](https://github.com/Batmancpu/Player/actions/runs/50282977416) passed offline playback and exposed the same Search failure. Compose effect keys use value equality while the projection used reference equality. Align them and add a regression test. Named synthetic captures will be available for direct review on the next run. No release.

### 2026-12-18 · Search navigation still open

Source 318fcdf passed ordinary CI. All four [visual profiles](https://github.com/Batmancpu/Player/actions/runs/50286380845) still failed to reach Details after a real tap. The [full device run](https://github.com/Batmancpu/Player/actions/runs/50286377650) also failed the same test and passed offline playback. The equality correction alone is insufficient. Add debug-only numeric readiness and tap-bound evidence plus failure captures to determine the remaining cause. No release.

### 2026-12-18 · Visual selector correction

[Run 1320](https://github.com/Batmancpu/Player/actions/runs/50288163397) supplied the actual synthetic Search screenshot and touch bounds. The test tapped a 48 dp autocomplete suggestion, changing input length from 11 to 13, and never opened a result. The row has a caption-bearing accessibility description. Correct the selector and remove temporary debug logs. The Home and Search captures were inspected directly. Full-device and optimized verification must be current before release.

### 2026-12-18 · Rendered review and evidence retention

[Source bbebbf7](https://github.com/Batmancpu/Player/commit/bbebbf765f541b8bd3a646d4a55b95020792c1be) passed ordinary and optimized CI. [Visual run 1324](https://github.com/Batmancpu/Player/actions/runs/50289991837) passed portrait navigation and captured Home, Details, menu and Settings. Inspecting these images confirmed the synthetic layout and menu placement. Landscape results were below the fold. The matched comparison ran but its app-scoped files were missing after instrumentation cleanup. Scroll to the result and copy synthetic files to shared Download before cleanup. [Full device](https://github.com/Batmancpu/Player/actions/runs/50289988383) passed offline playback. Remaining gates and comparison review are pending.

### 2026-12-18 · Baseline comparison and integration findings

[Source f79d349](https://github.com/Batmancpu/Player/commit/f79d349daf94e98a71274de4981bc64c7ba01ff6) passed ordinary and optimized builds. The [visual run](https://github.com/Batmancpu/Player/actions/runs/50292961225) captured 30 navigation cycles and 20 dock scrubs on both sides at 360×760. Baseline p95 520.6 ms and candidate 565.6 ms on the emulator, with PSS after 116849 and 116553 KiB respectively. These high emulator measurements include capture work and need repeat comparison. Candidate native heap after 23477680 bytes versus baseline 24570144. The baseline export failed because the script path was relative to the baseline checkout. Review the images on retry. Landscape swipes started on the dock. The [full suite](https://github.com/Batmancpu/Player/actions/runs/50292957799) passed offline playback but the episode grouping test did not expand the new file list. Correct the harness and rerun. No release.

### 2026-12-18 · Integrated dock evidence

[Source 7ee7837](https://github.com/Batmancpu/Player/commit/7ee783748334ce7888e85d82afb9906a767e8adf) corrected the landscape and episode list test. [Visual run](https://github.com/Batmancpu/Player/actions/runs/50295946433) passed the landscape and portrait navigation checks. A separate shard lost its emulator during output collection. [Full run](https://github.com/Batmancpu/Player/actions/runs/50295942347) passed offline playback and failed the held dock hue assertion. Require a rendered change before sampling and export the dock captures for direct review. No release.
