# Round 3 execution ledger

[Directive](README.md) · 2026-12-18

Baseline main 066c8725312c70848d833c30dec696bb7401c586, production 1264. See dated evidence below for committed source and Actions runs. Partial rendered inspection only. No phone acceptance or release claimed.

| ID | State | Evidence and remaining |
|---|---|---|
| R3.0 | Partial | Existing synthetic fixtures retained. Need baseline/candidate rendered comparisons and device matrix. |
| R3.1 | Partial | Explicit launch state, deadline, dark launch background and bounded report v4 timeline. JVM tests added. Native exit trace parsing, full metrics and device races remain. |
| R3.2 | Partial | Retained Search projection, stale selection guard and item animation. JVM tests added. Device typing and artwork retention checks remain. |
| R3.3 | Partial | Independent dock and panel finishes with legacy decode and role tokens. JVM tests added. Visual and migration tests remain. |
| R3.4 | Partial | Shared capsule foreground lift and revised lift geometry. Real gesture and optical verification remain. |
| R3.5 | Pending | Existing profile host retained. Inventory and migrate other callers, then inspect reversal captures. |
| R3.6 | Partial | Shared edge contrast fallback, info vector and full-height synopsis sheet. Device timing and accessibility checks remain. |
| R3.7 | Pending | Hero and poster continuity require further work and rendered checks. |
| R3.8 | Partial | Explicit local IMDb NFO score bound to matching identity. Further detail and episode rail work remains. Remote score rights unverified. |
| R3.9 | Partial | Single local preview lease, full-bounds crop and stall fade. Online embed remains contained, unverified and outstanding. Real moving-frame checks remain. |
| R3.10 | Pending | 161 Python tests passed locally. Android, optimized, full device, visual and release gates remain. |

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
