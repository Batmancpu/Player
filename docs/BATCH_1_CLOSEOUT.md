# Batch 1 closeout — engineering stabilization

Date: 2026-12-09

**Engineering stabilization: VERIFIED. Signed development checkpoint: PENDING manual dispatch.** This is the first of the newer five-batch programme, not a declaration that G01–G28 in the earlier three-batch visual-fidelity plan have all been accepted. Existing UI acceptance requirements remain binding.

## Verified baseline and evidence

- Tested source: `80e605c17a462942cc12964d8f78b077fc64c72d` (main before this documentation-only commit).
- [Android CI #476](https://github.com/Batmancpu/Player/actions/runs/48247669360): terminal success, attempt 1, push validation; 06:55:46–07:13:19 UTC.
- Latest public production release at closeout: [v0.1.432](https://github.com/Batmancpu/Player/releases/tag/v0.1.432), unchanged.
- No branch rewrite, credential change, new production dependency, test suppression, or release publication.

| Verification gate | Result | Evidence |
|---|---|---|
| Native payload | PASS | [Job](https://github.com/Batmancpu/Player/actions/runs/48247669360/job/148112833111) |
| Repository-owned synthetic media, manifest and artifact | PASS, 3/3 hashes | [Job](https://github.com/Batmancpu/Player/actions/runs/48247669360/job/148112833655), [artifact](https://github.com/Batmancpu/Player/actions/runs/48247669360/artifacts/16257452231) |
| Source contracts, JVM, Room and NextLib policy | PASS, 103 Python tests; JVM and Room v1–v6 | [Job](https://github.com/Batmancpu/Player/actions/runs/48247669360/job/148113272966), [Room artifact](https://github.com/Batmancpu/Player/actions/runs/48247669360/artifacts/16257073881) |
| Shard 0 | PASS, 30/30; R8 launch, ABI, 16 KiB, notices, benchmark privacy | [Job](https://github.com/Batmancpu/Player/actions/runs/48247669360/job/148113272924), [artifact](https://github.com/Batmancpu/Player/actions/runs/48247669360/artifacts/16257268710) |
| Shard 1 | PASS, 18/18; Home collapse and appearance journey | [Job](https://github.com/Batmancpu/Player/actions/runs/48247669360/job/148113272956), [artifact](https://github.com/Batmancpu/Player/actions/runs/48247669360/artifacts/16257317895) |
| Shard 2 | PASS, 21/21; G21 root/window Y=122→24→122 | [Job](https://github.com/Batmancpu/Player/actions/runs/48247669360/job/148113272963), [artifact](https://github.com/Batmancpu/Player/actions/runs/48247669360/artifacts/16257218325) |
| Isolated local playback | PASS, 1/1 with airplane mode | [Job](https://github.com/Batmancpu/Player/actions/runs/48247669360/job/148113272779), [artifact](https://github.com/Batmancpu/Player/actions/runs/48247669360/artifacts/16258435484) |
| Production unsigned release build, signing, ARM64 upgrade, publication | NOT RUN (intentional push-validation policy) | Explicitly manual release workflow only |
| Separate signed development APK | PENDING | Manual Fast ARM64 device APK workflow |

Total Android instrumentation: 70/70, including the isolated test. All four compile-before-emulator steps passed. The release-like dual-ABI benchmark APK measured 40,866,771 bytes; this is not the size of the signed ARM64 development APK. Evidence above is from completed job logs and artifact inventory; no new pixel-by-pixel screenshot comparison or handset measurement is claimed.

## Recurring failure mechanisms addressed

| Failure | Corrective disposition |
|---|---|
| Workflow matrix planning / stale source contracts | Focused/full matrix selection, complete credential audit, regression contracts; CI #476 verifies normal three-shard path. |
| Kotlin production/test compilation regressions | Earlier callback, nullable snapshot and API binding corrections retained; all four compile gates pass. |
| Wrong legacy route, asynchronous SAF restoration, stale accessibility state | Production Cinema fixture, Activity-scoped model, catalogue-readiness gate, real IDs, separate selection/action predicates; integrated route regressions pass. |
| Search G21 stationary field in earlier test | Correct production route, actual tagged viewport, position/result/query/reverse assertions; actual trace 122→24→122. Optical fidelity not established. |
| Player speed/transport timing and live frame tests | Existing refreshed action/visibility/rendering assertions pass in full CI. |
| FFmpeg dependency mirror failure | [f3259da](https://github.com/Batmancpu/Player/commit/f3259da6fb983006d6654286ba5238228636e63c): checked-in owned media archive, verified exact inventory and hashes, no routine host encoder download. |
| Retry misclassification, unbounded ADB, missing offline diagnostics | [fb22fe2](https://github.com/Batmancpu/Player/commit/fb22fe26fe3409e5328203b573e6238a0192c29a): dependency-only retry, six controlled scenarios, bounded boot/diagnostics and retained failure evidence. |
| Home scroll helper chose unsuitable nested viewport / possible unsettled artwork pull | [80e605c](https://github.com/Batmancpu/Player/commit/80e605c17a462942cc12964d8f78b077fc64c72d): tagged Home viewport, actual dock bounds, settled geometry, content movement and no-rescan assertions. Previous #474 failed that journey, #475 failed shard 1 and lost ADB; #476 passes it. |

Future external emulator or dependency outages cannot be ruled out. Do not retry deterministic assertion/compiler failures; classify evidence, fix narrowly, and rerun full validation.

## Required final action before marking all Batch 1 deliverables complete

Open [Fast ARM64 device APK](https://github.com/Batmancpu/Player/actions/workflows/device-apk.yml). Select **Run workflow**, branch **main**, cold **false**, sign_device **true**. The GitHub CLI equivalent, for an authorized operator, is:

```sh
gh workflow run device-apk.yml --repo Batmancpu/Player --ref main -f cold=false -f sign_device=true
```

The connector available during this closeout cannot invoke workflow_dispatch. Do not change the manual-only trigger, expose signing secrets or use an older/debug-signed APK to bypass this gate. The main head after this documentation-only commit will differ from the tested SHA; verify the diff is documentation-only before dispatch. Confirm that the workflow's optimized ARM64 build and isolated permanent-certificate signing both succeed, then record exact source commit, run, signed artifact URL, SHA-256, certificate fingerprint, package, versionCode, size, ABI and alignment/manifest/license results. Never publish a production release as a substitute. No signed artifact exists for this checkpoint as of this record.

## Remaining programme work

- Preserve the earlier UI acceptance IDs and residual reference gaps. Automated tests do not establish full visual fidelity, all state/lifecycle cases, or Reno10 performance. The four previously inspected videos and two unavailable recordings remain as recorded in the reference audit; do not invent missing comparisons.
- Physical OPPO Reno10 acceptance, 60/120 Hz frame timing, GPU/memory/thermal/battery measurements and production release upgrade are not proven by this CI.
- Once the signed development checkpoint is verified and documented, close Batch 1 and continue the separately scoped Batch 2 from the green source. Do not reopen the stabilization work absent a new regression.


## 2026-12-09 — Owner-authorized production release request

2026-12-09 — Owner explicitly requested an Obtainium-visible production Release, not a separate development APK, and asked the agent to initiate it. For this authorized checkpoint only, add a one-shot push-triggered dispatcher with exact main predecessor and commit message, current-head verification and duplicate-dispatch check. Its isolated job gets only actions:write and contents:read, uses the runner's ephemeral GitHub token, has no checkout or signing secrets, and requests existing Android CI workflow_dispatch with publish_release=true and an empty instrumentation selector. Existing ci.yml, device-apk.yml, permanent signing, app identity, complete test/ARM64 upgrade and publication gates unchanged. Local YAML/shell validation and three mock CLI cases passed (dispatch, duplicate no-op, head mismatch fail closed). A production release is not yet claimed; inspect dispatcher and actual full release run, fix only evidenced failures, confirm release tag/hash/signer, then remove the inert one-shot workflow. No automatic release for future source pushes.
