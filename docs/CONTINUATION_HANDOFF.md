# brrPlayer continuation handoff

## Current published checkpoint — 2026-12-07

CI [432](https://github.com/Batmancpu/Player/actions/runs/47797952212) published [v0.1.432](https://github.com/Batmancpu/Player/releases/tag/v0.1.432) from `18b43d3`. All 63 integration tests passed across three shards after the retry of a disconnected emulator. Isolated offline H.264 playback, JVM, Room, optimized launch, package checks and permanent signing passed. The Android 15 x86_64 emulator used ARM64 translation and selected `arm64-v8a` for both real signed APKs. It clean-installed v0.1.423, installed v0.1.432 over it and opened the folder chooser on both versions. The public download was verified as `com.mangoloads.player`, versionCode 432, ARM64 only. APK SHA-256 `af6be3944b3e65e72313453edcd0b9ba633d496331d7bf3787400cb8738efa5e`. The permanent signing certificate SHA-256 is `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.

Physical Reno10 CPH2531 install, optics, frame pacing, codecs, thermal and battery checks remain pending. Static screenshots covered representative routes and controls. A full accessibility and motion sweep, recordings at a measured refresh rate, and a spatial Play/Resume expansion remain open.

## December 7 implementation and verification

The changes on main include source-backed center control tuning, a local preview overlay that exits when playback renders, shared title artwork bounds, draggable catalogue and appearance panels, and nested person details. Credit refresh uses the confirmed public title ID, deduplicates concurrent requests, and retains good rows through partial results. TVmaze verification matched Alan Ritchson to Jack Reacher. Wikidata confirmed Blade Runner as Q184843 and Commons supplied an attributed CC BY 4.0 thumbnail for Ridley Scott.


**Updated:** 2026-12-07 UTC  
**Checkpoint:** `main` at `2482a6f` (`fix: improve glass and credit recovery`).  
**State:** Implementation in progress. The user authorized the work and expects the agent to continue through completion.

## Workspace recovery


### Latest environment startup failure — 2026-12-07

A subsequent task could not start its selected Cloud environment: shell access returned “Selected environment … is unavailable,” and its configured proxy was unreachable. This did not remove or roll back the repository work. The current handoff was verified through GitHub’s repository API on the default branch and is directly readable at `https://github.com/Batmancpu/Player/blob/main/docs/CONTINUATION_HANDOFF.md`; the latest prior documentation commits are `f613312` and `ce5a11d`. If an agent cannot get a shell, it should first read this handoff and `AGENTS.md` from GitHub. Do not depend on `/workspace/shared`, a particular Cloud environment, or a workflow to retain source and progress. Implementation/build verification still requires a functioning checkout and shell; continue when one is available, without repeating work already documented here. No agent invitation or workflow is required to access this repository.


The previous agent received a fresh `/workspace` without `/workspace/Player` or `/workspace/shared`. This is an environment reset, not a missing repository. The public source repository is `https://github.com/Batmancpu/Player.git`. If `/workspace/Player` is absent, clone it. The commit at this handoff was confirmed as the remote main HEAD when this note was written. Shared handoff files may be absent from a newly allocated environment, so use this tracked document and the project records below as the durable source of truth.


### Repository and GitHub-first continuation

The user has confirmed the repository identity: `Batmancpu/Player`. It is public, with `main` as the default branch. Do not ask which repository they mean or make progress depend on a Cloud workspace, workflow run, or ephemeral shared directory. Treat GitHub as the durable source of code and project state. When a shell checkout is unavailable, use the connected GitHub tools to read this repository and make any safe, reviewable file changes directly in GitHub, following `AGENTS.md` and updating project records. For changes that require Gradle, Android emulator, APK signing or device validation, record precisely which check cannot run; never claim it passed. Resume the pending work listed below as soon as a suitable build environment is available, without asking the user to restore `/workspace/Player`.

## Product goal

Finish the brrPlayer redesign with stronger live Liquid Glass, continuous poster-to-detail and detail-to-player transitions, robust automatic cast portraits, stable Cast & Crew layout, and Apple TV-like detail sheets. Folder selection remains the only setup. Playback and media access stay local and read-only. Preserve package `com.mangoloads.player`, permanent signing identity, increasing versionCode, current media architecture, accessibility and reduced-motion behavior. Reuse licensed brrMusic components where appropriate and record attribution for any source port.

## Current implementation and verification

Commit `2482a6f` currently contains:

- A softer pale tint on the center Play/Pause source-backed glass control.
- A fixed-height cast tile and explicit initials fallback on portrait request failure.
- A draggable Material sheet for Cast & Crew and full subtitle track lists.
- Film portrait completion is only cached when a portrait URL is available. Film and series portrait gaps can retry after ten minutes.
- Required repo records were updated with the partial implementation.

Local verification on that commit passed:

- `bash /tmp/brr-tools/compile.sh -PplayerNativeAbis=arm64-v8a :app:compileDebugKotlin :app:testDebugUnitTest -x :nextlib-patched:ffmpegSetup`
- `python3 -m unittest discover -s scripts -p 'test_*.py'` — 79/79.
- `git diff --check`.

These checks do not establish visual quality. No Android instrumentation run, screenshot review, physical Reno10 check, full signed workflow, or new APK has been completed for `2482a6f`.

Latest signed release remains v0.1.423/versionCode 423, workflow `47752871626`, commit `fd20e09`. APK SHA-256 is `21abb031c879735426c43cf139d4d44f6a224c4f3ef8cf46654410937537163d`. The permanent certificate SHA-256 is `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.

The next glass batch raises blur, lens strength and tint only on the center playback control. Python checks passed (79/79). Baseline [Android CI run 47775609968](https://github.com/Batmancpu/Player/actions/runs/47775609968) was dispatched with publication disabled. Capture comparable moving-video frames before assessing the new optics.

## Work still required

1. Capture synthetic baseline and post-change screenshots/recording for bright and dark video, letterbox, center control, menus, poster tap/back, Play/Resume, cast names and settings. Identify exact emulator/device and refresh rate.
2. Calibrate glass roles across the app. The center playback button should have the strongest milky blur, white lift, curved refraction and localized highlight. Secondary controls and wide timeline/menu surfaces should use lighter optical strength. Keep glyphs sharp and ensure the effect updates with moving video. Verify the user blur/tint/lens/rim controls, reduced blur, fallbacks, letterboxing and GPU cost.
3. Implement a true shared poster transition from the tapped source card into the title hero and reverse on Back. Cover Home, Movies, Shows, Search, Recently Searched, Related and Files. Preserve source instance identity, scroll/query/focus and reduced-motion behavior.
4. Animate Play/Resume and the local preview into the actual player surface. Transition to the first decoded frame, handle slow/error/offline startup, retain a single playback engine, and preserve position, tracks, playback state, episode selection and rotation.
5. Test and harden portrait enrichment. Cover empty/partial results, temporary provider errors and recovery, image decode failure, verified no-photo records, cache/offline display, stale completion after rematch, duplicate names, attribution, per-title deduplication and retry throttling. Preserve verified names/roles and initials fallback. Verify an identified series cast/character pairing and confirmed film QID/Commons attribution. Do not guess faces.
6. Finish Cast & Crew layout. Keep the rail steady with long names and roles, support accessibility font scaling and RTL, expose full names to assistive technology, and add an animated person detail surface with verified portrait/initials, role, attribution and only reliable local filmography.
7. Replace remaining abrupt/native information and confirmation overlays with consistent anchored or draggable panels where appropriate. Support nested routes, Back, drag dismissal, large text, landscape, keyboard and system insets. Keep the Android folder picker as system UI.
8. Walk all routes and empty/loading/error/settings states for motion and glass consistency. Use synthetic media and test Reduce Motion, fast taps, rotation, slow frame start and offline behavior.
9. Run the full production verification, including main Android UI tests, isolated offline playback test, signed ARM64 clean install and actual update, signing, publication, APK download and package/version/hash/certificate checks. Report emulator results separately from physical Reno10 CPH2531 checks. If the phone is unavailable, explicitly leave phone optics, frame pacing, codec, thermal, battery and actual install behavior as pending.

## Useful source locations

- Player glass: `app/src/main/java/com/mangoloads/player/ui/glass/PlayerLiquidGlass.kt`, `PlayerAppearance.kt`, `PlayerGlassSliderThumb.kt`, `app/src/main/java/com/mangoloads/player/ui/player/LiveVideoGlass.kt`, `LocalPlayerScreen.kt`.
- Player catalogue and transitions: `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt`, `CinemaDock.kt`, `CinemaGlass.kt`.
- Credits: `app/src/main/java/com/mangoloads/player/ui/library/StoreListing.kt`, `SeriesCredits.kt`, `WikiFilmCredits.kt`.
- Activity/player boundary: `app/src/main/java/com/mangoloads/player/MainActivity.kt`.
- brrMusic reference checkout when available: `/workspace/brrMusic`, pinned observed commit `20be225`. Relevant files include `sharedUi/src/jvmSharedMain/kotlin/com/music/zenith/ui/components/CoverTransition.kt`, `app/src/main/java/com/music/zenith/ui/components/floatingtabbar/`, `GlassJelly.kt`, `IosMenuTouch.kt`, `LiquidGlass.kt`, and `ui/screens/SettingsSheet.kt`. Recheck source/license and record attribution before porting.

## Release workflow state

`.github/workflows/ci.yml` does not trigger on push. It requires manual `workflow_dispatch` on `main` with `publish_release=true`. At the last attempt the GitHub Actions page was signed out, `gh auth status` had no usable Actions login, and the GitHub connector exposed run inspection/retry but no dispatch tool. The code push itself succeeded. A user-controlled GitHub sign-in in the connected browser was previously required before dispatch. Check whether current environment has valid dispatch access. Continue independent work and tests while access is unavailable. Never claim a new APK until the workflow passes publication and the downloaded artifact is verified.

Two previous runs, `47755661168` and `47756953898`, passed release preparation and offline H.264 playback, then lost the x86_64 integration emulator during the same UI search test at 37/61. No app crash/OOM was captured. SwiftShader logged invalid color-buffer errors, but their causal relationship is unknown. Commit `897ea78` isolated the airplane-mode test in its own emulator job. That separation still needs a successful CI run.

## Exact first steps for the next agent

```sh
if [ ! -d /workspace/Player/.git ]; then
  git clone https://github.com/Batmancpu/Player.git /workspace/Player
fi
cd /workspace/Player
git status --short
git log -5 --oneline
git ls-remote origin refs/heads/main
```

Then read `AGENTS.md` and its mandatory context files in order before editing. Reconcile local and remote main without discarding work. Continue with baseline capture, glass calibration, and the poster transition. Use small tested commits on `main`; update `AGENTS.md`, `DEVELOPMENT_LOG.md`, `PROJECT_CONTEXT.md`, `CHAT_HISTORY.md`, `ISSUES_AND_FIXES.md` and `docs/WORK_HANDOFF.md` as applicable.

## Prompt to resume

> Continue implementing brrPlayer from `docs/CONTINUATION_HANDOFF.md` in the current repository. If `/workspace/Player` does not exist, clone `https://github.com/Batmancpu/Player.git` there first. Read `AGENTS.md` and the required project context, verify the current branch and remote main, preserve newer work, and continue all remaining tasks listed in this handoff. The user has authorized implementation and release work. Work in small tested commits on main, keep the project records current, and proceed through instrumentation, signed workflow, actual ARM64 upgrade, APK publication and download verification. The last verified commit for this handoff is `2482a6f`. The work is incomplete. Do not stop at a plan or progress summary. If workflow dispatch authentication is unavailable, finish independent implementation and tests, then state the precise sign-in step required to complete the release.
