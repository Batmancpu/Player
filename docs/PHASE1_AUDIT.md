# Phase 1 audit — 2026-11-29

## Current source and verification status

This is the current summary; the dated audit notes below are historical unless explicitly stated otherwise. Latest committed `main` is `43037cf` (`com.mangoloads.player`); current uncommitted changes are recorded in `docs/WORK_HANDOFF.md`. Latest signed Release is [brrPlayer v0.1.272](https://github.com/Batmancpu/Player/releases/tag/v0.1.272). CI #335 (`46235650745`) fully passed Android 15 instrumentation, including Xvid AVI first-frame and selected same-tree SRT cue, R8 launch/screenshots, unit/app/benchmark assembly, offline source policy, privacy, native notices and Room v1–v5 export/validation. No signed APK was generated. The release-like all-ABI APK was 71,148,087 bytes; the current change narrows Release to arm64 and adds per-ABI size checks, awaiting fresh CI. No emulator run establishes Reno10 provider/accessibility, visual quality or performance.

Current source implements a single persisted read-only external-storage SAF tree; grant/root recovery; serialized scan and folder operations with stale-result protection; bounded, cancellation-aware depth/row/directory traversal; provider-error rejection before Room reconciliation; transactional complete-scan reconciliation/tree isolation; filename-based movie/episode grouping; offline search/details; local artwork/sidecars and private bounded frame fallback; and Media3 local playback with resume/track/caption controls. The current automated suite includes fake-provider cursor-close/cancellation tests, grant/root/release-failure cases, scan ordering and bound cases, successful-empty/rollback/tree-isolation/reopen database tests, migrations v1–v5, privacy manifest checks and Android UI journeys. See `app/src/test`, `app/src/androidTest`, `docs/ROADMAP.md` and `docs/WORK_HANDOFF.md` for live coverage.

**Remaining Phase 1 evidence:** verify dual-ABI benchmark packaging and refreshed Glass screenshots in full CI; complete the integrated privacy/security/license/size/efficiency review; build and verify the arm64 Release only at the final one-APK release gate; then test brrPlayer on the actual OPPO CPH2531 for folder grant/recovery, rescans/cancellation/folder switching, offline restart, source-file immutability and usability. The user's v0.1.79 report belongs to legacy `com.batmancpu.player`, not this new package. No current brrPlayer phone acceptance, FPS, thermal or battery evidence exists.

## Historical audit baseline — 2026-11-14

Baseline at that time: main `acb9829daf4720b6a81adaeef7f75def3aad8f00`; [CI passed](https://github.com/Batmancpu/Player/actions/runs/43588156049). Latest published test release was [v0.1.53](https://github.com/Batmancpu/Player/releases/tag/v0.1.53). User confirmed Obtainium update from 51 to 53; offline-library acceptance and all handset performance remained pending.

## Implementation order

1. **Current slice: prevent incomplete provider scans from replacing cached data.** Propagate cursor loading/error status, fail malformed mandatory rows, test rejection after earlier valid results and genuine empty success. No Room schema change.
2. **Lifecycle and one-grant ownership.** Move selection/scan state out of composable-local jobs into a lifecycle owner. Serialize cancel/join, selection, load and save; prevent old loads/scans publishing into a newly selected folder. Test rapid A→B→A, rescan during cached load, rotation, background and production navigation while a scan is active.
3. **Provider safety and cancellation.** Add cancellation signals for blocking queries, cancellation checks inside cursor iteration, bounded directory/entry budgets; test cycles, deep trees, huge directories, containment failures, null cursors and provider death. Revalidate actual root access, not merely a persisted grant record. Reconcile/release stale grants on startup and selection; verify no persisted write grant remains. Default-deny OEM authorities until evidence.
4. **Persistence and parsing.** Add Room integration tests for atomic successful/empty reconciliation, rollback on failure/cancellation, tree isolation, reopen and update continuity. Export v1 schema before future migrations (currently exportSchema=false). Test Unicode, title-leading years, multi-episode ambiguity, noise and season grouping. Cache size/date and scan status are roadmap gaps.
5. **Useful offline UI and release gate.** Distinguish never-scanned/loading/empty/success/cancelled/revoked/provider-error states; restore permission with actionable reconnect. Implement real series grouping, avoid repeated parsing/filtering on composition, verify TalkBack/large text/insets. Run full CI and merged-manifest audit; publish one signed Phase 1 APK with checklist; wait for OPPO acceptance.

## Historical source findings and missing tests — superseded by current coverage summary above

- **H-008 (first fix):** adapter ignored EXTRA_LOADING/EXTRA_ERROR and skipped malformed rows; partial results could reach removeStale. New TreeListing status fails before reconciliation. JVM regression coverage is not Android cursor/Room integration coverage.
- **H-009 (open, source-confirmed race):** FolderSetupScreen independently loads cached rows and launches scans. A slow load can overwrite newer scan results. Folder changes cancel without joining; old job finalizers share isScanning and old work can race switching. Not reproduced on OPPO. Add deterministic lifecycle tests before fixing; no real media required.
- **H-010 (open, source-confirmed gap):** restoring a grant checks permission records, not root availability; resolving a name swallows errors. Revocation while active becomes generic scan error. Releasing the prior grant ignores failures; process death between acquisition and preference update can leave additional persisted grants. Test with a fake grant store/provider.
- **H-011 (open, source-confirmed gap):** scanner queue is iterative/cycle-deduplicated but unbounded; list materializes a full cursor and blocking query has no cancellation signal. Existing cancellation test covers a cooperative suspend callback only.
- Parser has only a small corpus; multi-episode files may be mislabeled or only partially interpreted. Movies/episodes are divided into headings, not grouped under series/seasons.
- No androidTest sources, Room reconciliation tests, migration fixtures, provider cursor tests, UI lifecycle tests, merged-manifest CI assertion or real-device scan evidence. Empty successful scans show no explicit completion state.
- Privacy source inspection: manifest has no INTERNET/broad media/storage permission and allowBackup=false; only read grants are requested, no source-write API or video-byte reads in scanner. Merged manifest, device network observations and actual source immutability still require verification.
- CI currently runs unit tests/debug build, then signed release build on main. Release minification is off; do not treat those builds as measured optimized performance. Signing setup and application identity must stay unchanged.

All issue IDs above use synthetic scenarios; no user media identifiers/logs are recorded.

## Online research and later-phase backlog

Read on 2026-11-14; findings are design inputs, not newly approved dependencies or copied source.

- [Apple HIG materials](https://developer.apple.com/design/human-interface-guidelines/materials.md): distinguish content from functional chrome; use effects sparingly and preserve contrast/accessibility. Translate into original Compose surfaces with stable hit targets and opaque equivalents.
- [Apple Liquid Glass overview](https://developer.apple.com/documentation/technologyoverviews/liquid-glass.md) and [WWDC interface examples](https://developer.apple.com/videos/play/wwdc2025/219/): retain edge-to-edge artwork and purposeful controls. Do not redistribute examples, SF fonts or glyphs. Production implementation stays in Phase 6.
- [DocumentsContract](https://developer.android.com/reference/android/provider/DocumentsContract): EXTRA_LOADING signals unfinished directory results; EXTRA_ERROR signals provider failure. This directly motivates H-008. Retry is explicit; no automatic busy polling.
- [Now in Android](https://github.com/android/nowinandroid): architecture/lifecycle reference. [Media3](https://github.com/androidx/media): first local-playback candidate. [Coil](https://github.com/coil-kt/coil): artwork candidate. [Haze](https://github.com/chrisbanes/haze): existing pinned 2.1.0 lab/rendering candidate. Preliminary repository review only; exact revision/license/NOTICE/dependency/security/activity/permission/APK audit must be recorded before adopting or adapting any new code. No upstream code copied in this slice.
- Prefer Room/Flow, standard Compose controls and Android SAF for Phase 1. Do not add a parser/network SDK merely to normalize names. Later TMDB DTOs must receive normalized fields only.
- Later benchmarks: profileable optimized build, Macrobenchmark/Perfetto 60-Hz baseline and Glass on/off, optional 120-Hz, 100/500/1000 synthetic entries, memory/thermal and ten-minute playback/slider sessions. No handset benchmark has run.

## Next command and limits

PR gate: `gradle --no-daemon --stacktrace :app:testDebugUnitTest :app:assembleDebug` on GitHub Actions; local cloud workspace lacks Gradle/Android SDK. Inspect logs on any failure, merge only green changes. Then implement item 2 with deterministic coroutine tests. Do not ask user to configure signing again or install a debug build.

## Candidate provenance checked during the audit

| Repository | Inspected revision | Latest default-branch commit date | Root license |
|---|---|---|---|
| android/nowinandroid | [2982e63c](https://github.com/android/nowinandroid/commit/2982e63cb691ad49cd009aab43dc206fee6699c2) | 2026-10-20 | [Apache-2.0](https://github.com/android/nowinandroid/blob/2982e63cb691ad49cd009aab43dc206fee6699c2/LICENSE) |
| androidx/media | [8c6678b6](https://github.com/androidx/media/commit/8c6678b657ede1e7883fc164ef73ed483c7796c3) | 2026-09-08 | [Apache-2.0](https://github.com/androidx/media/blob/8c6678b657ede1e7883fc164ef73ed483c7796c3/LICENSE) |
| coil-kt/coil | [a6cc8e3e](https://github.com/coil-kt/coil/commit/a6cc8e3e96ec79f71cea1b34c52df140126e067f) | 2026-11-14 | [Apache-2.0](https://github.com/coil-kt/coil/blob/a6cc8e3e96ec79f71cea1b34c52df140126e067f/LICENSE.txt) |
| chrisbanes/haze | [7b8d8310](https://github.com/chrisbanes/haze/commit/7b8d8310aed65339a43222244afcb60213cd1559) | 2026-11-14 | [Apache-2.0](https://github.com/chrisbanes/haze/blob/7b8d8310aed65339a43222244afcb60213cd1559/LICENSE) |

All four repositories were non-archived at inspection. Dates establish recent default-branch activity, not a security endorsement or release compatibility. Preserve license/attribution and applicable NOTICE on any eventual redistribution; inspect per-file licenses and transitive dependencies first. No candidate was newly integrated. Existing Haze 2.1.0 adoption predates this audit. Module-specific network/permission/security, APK-size and handset performance audits remain required before further adoption; especially do not import upstream apps' networking/configuration wholesale.



## First slice verification

[PR #1](https://github.com/Batmancpu/Player/pull/1) passed unit/debug CI 43612121975 and merged as 79ee09d. [Main CI #61](https://github.com/Batmancpu/Player/actions/runs/43612318514) also passed unit/debug, signed release assembly and permanent certificate validation. No new Release was published; OPPO cursor/Room behavior and performance remain unverified. Next coding task is H-009 lifecycle ordering.

## H-009 slice — 2026-11-14
Retained LibraryViewModel now owns a pure serialized LibrarySession with stale-operation guards. Scan waits for restoration; changing trees clears visible rows immediately and waits for obsolete work before activating the new Room tree. Picker-local cache deletion was removed to avoid A→B→A deletion races. Six JVM cases cover ordering/cancellation/error/scope ownership. PR CI pending at authoring; actual Android recreation/Room/grant behavior remains unverified. Next: H-010 root/grant recovery.

H-009 verification completed: [PR #2](https://github.com/Batmancpu/Player/pull/2) merged as 10dab08 after unit/debug CI 43613459732. [Main CI #65](https://github.com/Batmancpu/Player/actions/runs/43613651152) passed tests/build/signing/certificate pin. Android lifecycle/Room/provider behavior remains unverified. Next: H-010.

## Published candidate and current workflow — 2026-11-14
Candidate v0.1.79 (f1d7f27) published after CI 43618442469 passed unit, nine Android 15 integration tests, release-checker regressions, actual APK privacy/identity and permanent certificate gates. Actual OPPO/provider acceptance and frame measurements remain unverified. Main-only development now supersedes the task-PR exception; all old task heads are fully merged and are being safely retired. Next: phone report and Phase 1 defect triage.

## 2026-11-15 — H-014 background data work
Found caller-thread traversal and index mapping/parsing despite per-query/DAO dispatch. Unreleased main 57e4539 dispatches the complete data entry points and checks per-row cancellation. CI 43667022100 passed 10 Android integration cases (including 1,000→100 main-caller reconciliation), unit/build/signing/privacy. Source boundaries and functional behavior verified; no actual OPPO FPS claim. v0.1.79 stays the phone candidate; next real-device report/defect triage.
