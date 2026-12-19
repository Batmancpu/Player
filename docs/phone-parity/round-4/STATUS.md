# Round 4 execution ledger

18 December 2026. Base 3279b4c / production v0.1.1348.

| Checkpoint | State | Evidence and limits |
|---|---|---|
| F0 | Verified on emulator | Synthetic visual fixtures and paired routes reviewed. Physical appearance remains unverified. |
| F1 | Implemented | Private bounded IMDb import, exact identity binding, settings and Android persistence test. Official personal-use terms reviewed. |
| F2 | Implemented | Episode sizing, facts and rendered tests passed. |
| F3 | Implemented | Pinned brrMusic dock port, geometry and gesture tests passed. Runtime fallback bounds sustained severe stalls. |
| F4 | Implemented | Underlap and layered runout changes tested with synthetic color fixtures. |
| F5 | Implemented | Identity-bound artwork/title presentation and details tested with synthetic artwork. |
| F6 | Partially complete | Local and explicit external previews available. Online autoplay remains contained pending provider rights and safe advancing playback. Historical native crash remains unattributed. See [investigation](PREVIEW_INVESTIGATION.md). |
| F7 | Verified with limitation | Full Android and offline playback passed. Software-emulator paired p95 remains 8.12% higher and p99 7.71% higher. Adaptive budget and harness overhead were investigated and repaired, then rerun. Physical GPU and thermal behavior remain unknown. |
| F8 | Released | [v0.1.1422](https://github.com/Batmancpu/Player/releases/tag/v0.1.1422) published and independently verified by the release workflow. |

## Final integrated evidence

- Source `c3928f73201b2c330a81094ca11656b5abcaae11`.
- [Ordinary CI](https://github.com/Batmancpu/Player/actions/runs/50449298032) and [optimized unsigned validation](https://github.com/Batmancpu/Player/actions/runs/50449307491) passed.
- [Full Android and offline playback](https://github.com/Batmancpu/Player/actions/runs/50449309558) passed. [Focused episode](https://github.com/Batmancpu/Player/actions/runs/50449311622) and [dock](https://github.com/Batmancpu/Player/actions/runs/50449313508) passed.
- [Matched comparison](https://github.com/Batmancpu/Player/actions/runs/50449315518) passed on attempt 2, job 155672787855, 06:04–06:42 UTC. Attempt 1 failed during adb transfer after successful candidate tests. Reviewed Home and Details captures and earlier held-dock frames.
- Three paired trials measured p95 2966.26 to 3207.19 ms and p99 3069.40 to 3306.06 ms. Both builds missed deadlines on the software emulator. Median PSS before was 123400 to 88888 KiB. These values do not establish phone frame performance.
- IMDb personal-use conditions and dataset format were checked at https://developer.imdb.com/non-commercial-datasets/ and https://help.imdb.com/article/imdb/general-information/can-i-use-imdb-data-in-my-software/G5JTRESSHJBBHTGX . No IMDb records are bundled.

Release verification completed. See the delivery record below.

## Repair checkpoint

[CI 1349](https://github.com/Batmancpu/Player/actions/runs/50318464640) on
7f5703c failed at compileDebugKotlin. The port removed the shared
dockPillBounds helper. Restored it with matching rounded placement and added
geometry tests. Replaced obsolete optical tests with donor geometry checks.
Host contracts passed 160 tests.

Added a deterministic synthetic artwork generator, a rendered episode/hero
test, capsule foreground masking and explicit manual online preview consent.
See [preview investigation](PREVIEW_INVESTIGATION.md). The first build has
not verified these repairs. The guarded one-time dispatcher runs optimized,
full-device and focused checks on the repair commit. Next inspect its dispatch
and each job, then inspect the rendered captures. Remove the dispatcher after
validation. No release published.

## Second repair

[CI 1350](https://github.com/Batmancpu/Player/actions/runs/50319999137)
failed the obsolete host prohibition on any online panel.
[Full device 1352](https://github.com/Batmancpu/Player/actions/runs/50320033130)
failed compilation because PlayerGlassDock lacked Compose state imports.
The missing imports are restored and the host contract now verifies
explicit consent and protection. Added the donor surface factory and
identity-bound partial episode fact retention. The previous runs do not
verify these changes. Re-run all gates on the next SHA.

## Device verification repair

[Ordinary 1354 revision](https://github.com/Batmancpu/Player/actions/runs/50322407096) passed on 4891e49b7464a57dbaf392e13a58a9eadbbc09da, including optimized unsigned packaging. The guarded dispatch completed. Focused episode and dock checks passed. [Full suite](https://github.com/Batmancpu/Player/actions/runs/50322447443) failed two shards while offline playback passed. Logs show episode identity expectations missing the new fact ID, catalogue fixtures missing channel evidence, and dock pixel checks detecting absent resting tint and insufficient white-background contrast. [Matched comparison](https://github.com/Batmancpu/Player/actions/runs/50322463103) timed out inside waitForIdleSync during continuous animation.

Updated fixtures to supply verified IDs and explicit missing-channel rejection, corrected flat-state tint and dark-surface contrast, and replaced unbounded idle waits with bounded settling. These changes require fresh device verification and rendered inspection. The new guarded dispatch repeats all gates. No signed release published.

## Rendered review and device repair

[Matched comparison](https://github.com/Batmancpu/Player/actions/runs/50349910485) passed on 0bd0d5b. Inspected the Home, Details and held dock PNGs. The candidate removes visible duplicate printed lettering in the synthetic fixture. The dock retained four destinations and resting geometry. The comparison reported p95 1755.55 to 2670.76 ms across three trials, with substantial emulator variability. These measurements include screenshot and automation overhead, so they cannot establish a device frame budget. Further phase-separated profiling is needed. Physical GPU and thermal behavior remain unverified.

[Full suite](https://github.com/Batmancpu/Player/actions/runs/50349897828) failed dock pixel tests and a Settings scroll timeout. Focused tests, optimized build and offline playback passed. Restored the donor's translucent tint after a dark contrast adjustment obscured warm page color. Replaced old opaque-material assumptions with a real-frame attachment check, set touchscreen source for drag injection and bounded spring settling, and increased Settings scroll distance. Full and focused gates must reverify these changes. No release published.

The comparison now separates the visual warmup from the 30 navigation cycles and 20 scrubs. Frame deadlines and phase-specific distributions are recorded to investigate the observed regression without screenshot capture inside timed frames. A fresh matched run is required.

The one-time dispatcher on f8b8a35 was skipped because its parent guard still referenced the preceding commit. Corrected the guard in the next CI-only commit. Ordinary CI passed on f8b8a35.

## Pointer and preview repair

[CI on 6bf91ca](https://github.com/Batmancpu/Player/actions/runs/50389645471) passed offline playback and three device shards. The remaining shard caught a stationary Home tint during a drag and a preview touch failure. Focused and optimized checks passed. The comparison passed after a transient checkout SSL timeout was retried. Phase-separated measurements still show a consistent emulator regression, with all measured frames missing deadlines. Physical GPU performance remains unknown.

The glass row now owns pointer input even without a collapse adapter. The preview has a separately named, directly tappable play row and image. Its device test targets the actual play control. Fresh full, focused and matched checks are required. No release published.

## Rendering cost and input repair

[Full suite](https://github.com/Batmancpu/Player/actions/runs/50418871168) passed offline playback and three shards' unaffected checks. Shard 1 missed a bitmap subtitle cue and failed the dock tint test. Shard 2 missed a local trailer frame. Focused, ordinary and optimized gates passed. The local executor failed to reconnect, so subsequent changes use the GitHub connector and Actions.

The previous matched runs showed consistent software-emulator frame regressions and missed deadlines on every frame on both builds. The dock's blurred surface and flat indicator now sample at 70% resolution, with effect radii scaled consistently. The moving foreground mask now also follows direct gestures on the solid fallback and reduced-motion paths. The drag test no longer pauses for a screenshot mid-gesture. The subtitle test seeks back into its owned fixture at most twice if sampling misses the cue. The next matched run and full suite must verify these changes. No release published.

## Rating integration and Home test repair

[Full suite](https://github.com/Batmancpu/Player/actions/runs/50424298140) failed the Home activation test after a fixed delay while the synthetic scroll was still settling. The test now observes stable scroll samples before asserting the same exact position invariant. Added an isolated Android ratings import, identity matching, persistence and corrupt-input test. Fresh gates are required for these changes. No release published.

[Matched comparison](https://github.com/Batmancpu/Player/actions/runs/50424305971) passed on c41caf9. Reviewed synthetic Home, Details and held dock frames. Three paired trials still report p95 1769.21 to 2612.66 ms (+47.67%), p99 1833.28 to 2870.32 ms (+56.57%), and median PSS after 139754 to 94808 KiB. Software rendering and automation limit interpretation. The active lens now uses reduced-resolution optical sampling with scaled refraction, matching the existing resting indicator optimization. Fresh paired measurements and rendered inspection are required.

## Adaptive glass repair

[Full Android suite](https://github.com/Batmancpu/Player/actions/runs/50429839118), offline playback, optimized build and both focused runs passed on 372bf7b. [Matched comparison](https://github.com/Batmancpu/Player/actions/runs/50429846006) passed its functional checks. Reviewed Home, Details and held dock captures. Three trials still measured p95 1752.03 to 2611.13 ms (+49.03%) and p99 1828.43 to 2821.13 ms (+54.29%). Median PSS after was 147397 to 99252 KiB. Both builds missed every measured deadline on the software emulator.

The adaptive budget discarded durations over one second and dropped reports, preventing recovery under severe load. It now handles bounded long frames and dropped reports. The indicator honors the resulting blur and depth budget. Unit coverage exercises severe frames. Re-run all gates and inspect the new comparison. No release published.

[Full suite](https://github.com/Batmancpu/Player/actions/runs/50434688353) passed offline playback and three shards. Shard 0 failed one owned-hero red-frame observation. The one-shot clip can finish before a slow emulator screenshot observes both colors. The hero-only synthetic fixture now repeats its original encoded samples twelve times with continuous timestamps, retaining the actual pixel and teardown assertions. Reverify the full suite and compare the adaptive budget before release.

[Adaptive comparison](https://github.com/Batmancpu/Player/actions/runs/50434693558) passed visually but retained a +49.27% emulator p95 regression. Four consecutive one-second frames now engage the existing readable solid fallback until the runtime budget recovers. This bounds prolonged stalls while preserving the full donor renderer under normal budgets. The next validation must check both fallback and full glass. The test-only hero fixture extension preserves actual rendered-frame checks.

[Full suite](https://github.com/Batmancpu/Player/actions/runs/50439184852) had one backup UI test failure at the preview action immediately after setting the password. The test now resolves an enabled action and retries rejected accessibility clicks. The production backup behavior and consent assertions are unchanged. Reverify after the current matched comparison completes.

[Latest matched run](https://github.com/Batmancpu/Player/actions/runs/50439190897) passed. Inspected captures and found the candidate Home sometimes showed a loading monogram. The comparison now waits for actual synthetic artwork pixels before capture and timing. The adaptive fallback reduced the observed p95 difference to +41.64% (2203.29 to 3120.69 ms), still above the review threshold. Performance remains open pending the corrected matched capture. The backup accessibility retry and extended hero fixture also need full-suite verification.

[Latest full suite](https://github.com/Batmancpu/Player/actions/runs/50443924325), optimized build and focused tests passed. The [matched comparison](https://github.com/Batmancpu/Player/actions/runs/50443929654) timed out while repeatedly traversing the accessibility tree during navigation. The harness now caches and validates the node path for repeated routes, with a larger bounded timeout. Both sides retain the same three trials and navigation assertions. Re-run comparison and inspect the actual artwork captures.

[Full suite](https://github.com/Batmancpu/Player/actions/runs/50447451728) failed because the paired comparison also ran in the ordinary suite and its accessibility tree changed during traversal. The benchmark now requires an explicit comparison side, and transient child-index races are handled during lookup. Focused paired execution remains mandatory. The other full shards, focused tests and optimized build passed.

### 2026-12-19 — Round 4 signed release verified

[v0.1.1422](https://github.com/Batmancpu/Player/releases/tag/v0.1.1422) is public and stable at `582a5863e5c836ddb19ed0c47840a2894802e4f4`. [APK](https://github.com/Batmancpu/Player/releases/download/v0.1.1422/brrPlayer-release-1422.apk) is 22,354,977 bytes, package `com.mangoloads.player`, versionCode 1422, ARM64 only. APK SHA-256 `df7838f77decaabbf50642d1da219d9c1263cb45fd45f7abfe473b160eaf26ea`. Permanent certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`. The [release workflow](https://github.com/Batmancpu/Player/actions/runs/50456077920) passed R8, native alignment, license and manifest checks, signed with the pinned certificate, downloaded the public asset and compared its bytes and hash. The stable tag resolves to the release commit. No owner-device installation was performed.

Remaining work is explicit. Online autoplay is contained pending safe provider verification. The historical native crash remains unattributed. Software-emulator p95 and p99 remained 8.12% and 7.71% above baseline after repairs. Physical GPU and thermal performance remain unknown. Preserve the released artifact and resume investigation from PREVIEW_INVESTIGATION.md and the paired evidence when prerequisites become available.
