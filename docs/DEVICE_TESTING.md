# Device validation and crash playbook

This file separates automated build evidence from real-device evidence.

**Current status (2026-11-29):** Latest signed Release remains v0.1.272. CI #336 (`46240237819`) passed 39 Android 15 tests, optimized launch/screenshots, app/unit/benchmark builds, offline/privacy/license/ABI and Room v1–v5. CI #337 (`46244244263`) Android 15 and R8 launch/screenshot passed; I reviewed its populated Glass-on catalogue capture. Its second verification job remains in progress. Commits `534eedf` and `40625a1` add Room v6 reversible title hide/restore; complete Android migration/UI/schema verification is queued in #339/#340. No feature APK was made. Local Python 64/64, 22 XML, workflow YAML and diff checks pass. The only handset report is legacy v0.1.79; it does not verify this brrPlayer identity. No CPH2531 visual/performance/acceptance claim.

## Target device
- OPPO Reno10 5G, model CPH2531.
- Android 15 / ColorOS 15.
- MediaTek Dimensity 7050.
- User priority: stable 60-Hz interaction. Visual polish must not create jank, overheating or instability.

Reconfirm device and OS before interpreting a later incident.

## Install and launch
- Install the exact APK from a named GitHub Actions run.
- Record app version, APK SHA-256, package ID, build variant and workflow URL.
- Test cold/warm launch and launch after device restart.
- No login, cloud setup, telemetry prompt or unnecessary permission.

## Folder boundary and persistence
- Select one local folder containing test movies and nested series.
- Confirm the selection persists after process death/reboot.
- Verify no item from sibling folders or other providers appears.
- Revoke the grant in Android settings; app must show recovery, not crash.
- Reselect and confirm no duplicates.
- Test empty folder, unsupported files, large folders and provider errors.
- Confirm source files are unchanged.

## Offline privacy and local artwork
- Verify the signed Release has no `INTERNET`, broad media/all-files permission, cloud backup, telemetry, advertising, crash upload or account flow.
- Test in airplane mode: local title/year parsing, adjacent artwork, generated frame thumbnails, catalogue search/details and playback work without provider setup or fees.
- Confirm every artwork/subtitle read stays under the single persisted SAF tree and generated artwork stays under app-private cache. Folder switch/Forget clears only Player-generated state, never source files.
- Check exact local poster/backdrop association, ambiguous shared folders, corrupt/oversized images, video-only folders and absent metadata. Confirm portrait posters are not stretched into landscape hero crops and fallback geometry stays stable.
- Verify no network request is attempted; never supply TMDB or other provider credentials for this app.

## Visual/performance
- Capture cold start, home, poster grid, detail, sheet and navigation.
- Scroll large library while images load; check layout shifts, blanks, stale blur and dropped frames.
- Test the production Glass dock over bright/dark artwork; toggle it in library settings and confirm the solid fallback stays readable and navigable.
- Scroll down/up to collapse and restore the dock, tap a collapsed tab, open the playback speed and track/caption sheets, then background/restore during a transition.
- Check Android animator-scale/reduced-motion behavior and the API-level fallback. The former Glass Lab demo was removed because its controls did not navigate; it is not a production test route.
- Measure frame timing, memory and thermal behaviour where possible. CI emulator tests do not replace handset tests. The release-like startup and Glass-on/off scroll Macrobenchmark runbook is `docs/MACROBENCHMARK_GUIDE.md`; performance claims require real-device JSON/Perfetto evidence.

## Playback format matrix and subtitle checks

Do not infer codec support from filename extension. For each local test asset record container, video codec/profile/level, audio codec, subtitle type, resolution, HDR mode, file size, engine version, decoder selected and pass/fail. Include common MP4/H.264/AAC and Matroska/MKV with H.264 or HEVC, WebM/VP9 and AV1 only where the target device reports support, and if available an AVI with Xvid/MPEG-4 Part 2 or a WMV file to exercise software fallback. Also test multiple audio streams, embedded subtitles and sidecar SRT/ASS/VTT/TTML. The current Android test uses a tiny generated Xvid-tagged AVI as synthetic coverage; this does not predict the CPH2531's playback or thermal behavior.

Exercise play/pause, seeking, progress, resume after process death, full-screen/orientation, audio selection, embedded subtitle selection, same-folder local sidecar subtitle selection, subtitle delay adjustment/reset, and unsupported-track recovery. Verify no crash on malformed/unsupported media, no write/move/delete of source media, and app-private subtitle cache behaviour. Capture device logs for native decoder failures; CI compilation is not proof of codec compatibility.

## CurrentLens historical incident

User-reported native SIGSEGV on CPH2531 / Android 15, package com.mangoloads.currentlens.stability, build 0.2.2-stability, after “BrrrNewsApp composition started”. Exact tombstone/root cause is not present in the repository audit. Do not attribute it to a particular file without evidence.

CurrentLens later added a local JVM crash report/recovery screen. That catches ordinary Java/Kotlin exceptions, not necessarily native SIGSEGV. Capture native tombstone/logcat evidence if available.

## Crash triage
1. Record exact app version, package ID, APK SHA, workflow, device/OS and reproduction steps.
2. Distinguish Kotlin exception, ANR, SIGSEGV, OOM, GPU failure, system process death and installer/signature failure.
3. Preserve complete stack/tombstone. Keep FATAL EXCEPTION, signal 11, backtrace, Abort message and native frames.
4. Compare against last known good APK/commit.
5. Disable only one suspect subsystem (Glass, lens, backdrop, poster animation, scanner); do not change unrelated systems simultaneously.
6. Reproduce with minimal screen/effect and plain Compose as control.
7. Fix root cause or keep unstable path disabled; add regression test where possible.
8. Record evidence/confidence in ISSUES_AND_FIXES.md and fix/verification in DEVELOPMENT_LOG.md.

Never claim fixed because the app launched once or CI is green. Sanitize user-supplied logs before committing; never include private media paths, tokens, emails or unrelated data.
## 2026-11-14 — Obtainium in-place update confirmed by user

- User reports Player v0.1.51 was installed with Obtainium and then updated successfully to v0.1.53 **over the existing app**, confirming the install/update pipeline in practice. This is user-reported physical-device verification; GitHub CI also verified both signed Releases and the same pinned certificate with increased versionCode (51 → 53).
- **Confirmed:** in-place update worked without an uninstall. **Not separately confirmed:** persistence of a previously scanned library across the update, fully unattended background installation, or acceptance of Phase 1 media-library features. Do not conflate Obtainium's ability to check for updates with silent unattended installation.
- User intends to hand repository implementation to **Codex** now that manual setup works. The project remains in this GitHub repository; Codex should read AGENTS.md, docs/WORK_HANDOFF.md, docs/ROADMAP.md, docs/ARCHITECTURE.md, docs/DECISIONS.md, docs/ANDROID_SIGNING.md and docs/PHASE1_PHONE_TEST.md first.
- **Next engineering task:** complete and verify Phase 1 only: single local SAF folder read-only; actual recursive folder discovery; filename parser, Room index and rescans; safe cancellation/permission recovery; automated tests. Produce a permanently signed APK to GitHub Releases, then request actual OPPO phone acceptance. Avoid premature TMDB/playback/Glass work.
- No additional manual GitHub secrets/signing setup should be requested. Preserve `com.batmancpu.player`, the current pinned certificate, and strictly increasing `versionCode`. No debug APKs in the Obtainium release channel.


## v0.1.79 candidate — automated evidence only, 2026-11-14
Published signed APK: https://github.com/Batmancpu/Player/releases/tag/v0.1.79 (source f1d7f27, versionCode 79, unchanged certificate). CI 43618442469 passed nine Android 15 emulator integration cases plus unit/build/privacy/signing gates. This is not an OPPO test, file-provider acceptance or GPU benchmark. Await user update without uninstalling, nested-folder scan, offline reopen, rescan/cancel/switch/reconnect results under docs/PHASE1_PHONE_TEST.md.

## 2026-11-15 — Unreleased H-014 automated evidence
CI 43667022100 at 57e4539 passed 10 Android 15 emulator integration cases, adding main-caller 1,000-item save/activation then 100-item rescan. Unit/build/privacy/signature gates passed. This is functional synthetic coverage, not handset frame timing, thermal/memory measurement or OPPO acceptance. Published v0.1.79 is unchanged and does not include H-014.

## 2026-11-15 — Actual user report, v0.1.79 / OPPO
Confirmed by user: folder selection, retained library after airplane-mode restart, folder switching works. User said audio files: exact media classification awaiting clarification. Cancel produced no obvious effect; Glass Lab bottom dock visually broken/floating. These are user reports, not agent measurements. Source deletion check not performed (user expected in-app delete); app intentionally has no source delete. No full Phase 1 acceptance, actual frame times, or Glass efficiency evidence yet.

### User clarification, 2026-11-15
Audio wording was a misinterpretation. User confirms all four movie videos are recognized correctly with names and bracketed years. Keep video/subtitle product scope. Combined with prior report, selection/offline restart/folder switching are physically confirmed. Glass dock defect remains valid; no original-file removal, permission-revocation, frame-time or full codec report inferred.


## 2026-11-15 — Signed v0.1.91 preview (automated only)

Release [v0.1.91](https://github.com/Batmancpu/Player/releases/tag/v0.1.91), versionCode 91, APK SHA-256 `7c9ff8287405be9b1f607259608d84a256e5aed1fcc4cea24e3f9b882dd05e17`, source `36e6c684f8191037c183603139de2e0891b832c8`, CI [#91](https://github.com/Batmancpu/Player/actions/runs/43726886945). CI passed 15/15 Android15 emulator tests, JVM/build, signed manifest/privacy/identity and pinned certificate. The user has not reported installing this build; v0.1.79 phone report remains the only current handset evidence. No frame-time, codec breadth, Glass quality or thermal data is available.

## 2026-11-22 — Signed v0.1.250 caption-controls preview (automated only)

Release [v0.1.250](https://github.com/Batmancpu/Player/releases/tag/v0.1.250), versionCode 250, package `com.batmancpu.player`, APK SHA-256 `445ef633f4ac0f09fb27dfd1affad43e5d250c73cd245b4a17ed266601b964b1`, source `df6aaa216774a9086d3d98382bf6c65657d25e3c`, CI [#250](https://github.com/Batmancpu/Player/actions/runs/44985028603). CI passed 55/55 Android 15 tests, JVM/build, Room schemas v1–v4, merged-manifest privacy, signature and permanent certificate. Synthetic 320×640 screenshot verifies caption size/position/reset visibility and accessibility. The user has not reported testing this release. v0.1.79 folder/offline report remains only physical evidence. No frame-time, codec breadth, actual Glass quality or thermal data is available.
