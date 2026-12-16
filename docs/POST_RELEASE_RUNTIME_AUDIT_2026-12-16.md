# brrPlayer post-release runtime audit — 2026-12-16

## Result at a glance

The audit ran on Android 15. Local offline playback passed; the first Home dock reversal fixture reported an intermittent failure. One experimental online-trailer lifecycle defect was reproduced and repaired in source. This source snapshot is pending exact post-change CI verification.

## Request, baseline and release boundary

- The owner requested a new run of the player after Batch I, investigation and repair of reproducible issues, and a detailed GitHub record of both the work and evidence. This was a post-release audit, not a new feature batch.
- Published baseline: [v0.1.1148](https://github.com/Batmancpu/Player/releases/tag/v0.1.1148), application ID `com.mangoloads.player`, versionCode 1148, exact [release source](https://github.com/Batmancpu/Player/tree/9e342154562da2ab80a254632a1516250ca733a2). Initial main `79780c5096b9f3a34e2ffc8514654d27e0575e89` was the documentation-only closeout. Audit invocation `c4dc67665a66242b24d2c59d84c9e1e5d45b7f35` added workflow/documents only; no app/test source changed.
- GitHub release readback identified ARM64 APK asset 887199181, 22,116,904 bytes, state uploaded and SHA-256 `6c196e8def96ebdf3c48a245837af347cf41074fd8f77f28bc34dab1bc7c8eb5`. [Batch I closeout](ADDITIONAL_BATCH_I_CLOSEOUT.md) holds the previous byte/signature verification. Rehashed the APK bytes from the retained production signing artifact in this audit: the digest, byte length, ZIP integrity and sole native ABI matched the public asset record. The fresh browser-download URL did not return bytes within the bounded CLI request, so this was an independent artifact-byte check against public metadata, not a fresh install or signature validation.
- No production marker, permanent-signing run or new release was requested. The after-fix emulator uses source-built debug/optimized-benchmark variants, not the permanently signed ARM64 APK installed on a device.

## How the app was run

The cloud work computer did not have Android tools/a configured SDK or KVM. I used the repository's existing [Android CI](../.github/workflows/ci.yml), which provisions an API 35 Google APIs x86_64 emulator and validates its launcher before tests start. I first read the canonical instructions, Batch I closeout, handset evidence and existing runner setup. No credentials, signing material, personal media or owner folder paths were used. GitHub staged its own three fixed and checksummed synthetic media fixtures.

The temporary, exact-parent dispatcher invoked `ci.yml` on the checked main revision with `publish_release=false`, `run_device_tests=true` and no class selector. The app actually installs and runs on CI: Android instrumentation uses package code and fixture documents, a separate low-level Android playback journey renders local H.264 in airplane mode, and shard 0 builds and launches a release-like R8 benchmark package. Ordinary push validation covers host contracts, Gradle, app tests and release boundaries. The exact dispatch receipt, instrumentation artifacts and ordinary checks are separate pieces of evidence.

- [Ordinary baseline 49728424618](https://github.com/Batmancpu/Player/actions/runs/49728424618) passed Python (158), JVM, and schema validation. [Android baseline 49728440903](https://github.com/Batmancpu/Player/actions/runs/49728440903) ran the four-part Android suite and the separate offline check. [Offline 153188857746](https://github.com/Batmancpu/Player/actions/runs/49728440903/job/153188857746) rendered a first H.264 frame and verified actual position advance while airplane mode was enabled. XML in artifact 16966323816 recorded one test, no skips, 3.292 s (digest in final evidence).

## Reproduced issue: embedded trailer ignored a pause when the window regained focus

**Scope:** only the experimental, default-off official YouTube IFrame path on Home/Details, for the same mounted panel. Local feature playback and local trailer companions do not share this state machine.

**User outcome:** if the trailer had been intentionally paused or reached its natural end, temporarily losing visibility/focus could make the app request Play again when the panel resumed. The preceding visibility loss mutes playback, but restarting at all overrides the native player control. This was reproduced against the actual production wrapper JavaScript under a controlled provider stub, not against live production YouTube.

**Reproduction:** load the wrapper's cue-ready player, allow one visible muted start, enter the documented paused state (2), deliver two suspension notifications, then restore eligibility. Published wrapper result: two calls to the provider's `playVideo()` instead of one. The previous code reset its only start latch on *any* pause, without looking at whether that pause was already in progress before the app suspended it. A prior natural finish (0) should be treated as stopped too, not a reason to replay. [Official IFrame API](https://developers.google.com/youtube/iframe_api_reference#Playback_controls) documents the playback states and that `pauseVideo()` does not change an ended state.

**Repair:**

1. Immediately before suspending an active visible lease, snapshot whether the official player is already PAUSED or ENDED. Preserve that stop across duplicate notifications. Keep cutting audio and canceling the pending cue timer on suspension.
2. Suppress automatic starts on return only for the retained stop, not for a trailer that was playing/buffering when the app suspended it. A still-playing trailer may resume once, muted, after it is eligible.
3. A native Play event during an eligible lease clears the preserved stop. The Kotlin host reads the extra stop flag independently of mute, so its startup watchdog doesn't remove a deliberately paused/ended player. The retained state applies only to the same mounted WebView, not to all future trailers, titles or app restarts.
4. Do not change provider discovery, candidate limits, use of the official player, autoplay eligibility, full-feature playback, system volume, media files, saved movie preferences, permissions or default-off consent. Explicit provider denials remain final.

**Test method and red/green evidence:** `scripts/test_online_trailer_lifecycle.py` extracts the actual inline wrapper from `OnlineTrailerPanel.kt` and runs it in Node with a deterministic fake implementing the documented IFrame control interface. This test makes no network calls. Node 24.24.0 first returned `manual pause must not restart on return; 2 !== 1` against the baseline. After the code change the same test passed. The fixture checks retained pause/end, duplicate lifecycle notifications, native Play after a preserved stop, muted single resume for prior playing/buffering, cancellation of a delayed cue during invisibility, and no start after provider autoplay refusal. The return flag is also checked separately from mute.

```sh
PYTHONDONTWRITEBYTECODE=1 python3 -m unittest discover -s scripts -p 'test_online_trailer_lifecycle.py'
```

**Desktop contract check:** building a GitHub source archive alone does not fetch pinned submodules. The initial local Python suite ran 158 cases and hit three errors looking for the missing NextLib checkout. Running the complete locally available set after the fix passed 156 cases; three checkout-dependent cases were not executed by that local command. This is an environment distinction, not a weakened repository test; the ordinary GitHub job performs the recursive checkout and runs the unfiltered suite.

## Runtime finding: one Home dock regression case failed in the first run

[Baseline Android shard 3](https://github.com/Batmancpu/Player/actions/runs/49728440903/job/153188857807) booted to a ready launcher and ran the actual `productionDockHomeExpandsOnlyAtActualTop` case. It failed at the second partial reverse-gesture position assertion, not deployment or an emulator disconnect. The trace recorded Home expanded at `(0,0)`, horizontal hero swipe still at `(0,0)`, scrolled compact `(1,36)`, and the first reverse moved back to `(0,424)` while staying compact. The second reverse started from `(1,36)`; the old assertion did not print the final position, so it did not distinguish an unchanged sample from unexpectedly reaching the top. No user-visible early expansion was proven by that failure.

I downloaded and verified [shard 3 artifact 16966673212](https://github.com/Batmancpu/Player/actions/runs/49728440903/artifacts/16966673212), SHA-256 `acf2fab996fc65ee63719cd4a7f790fa8b2847133473670fccb76cad28f08945`, and opened `production-dock-HOME-compact.png` and `production-dock-HOME-partial-reverse.png`. The captures show the first reversal unclips the Movies heading and shifts the film artwork down. The two-button compact dock is still visible in both. The first tested gesture began over card content; the screenshot and the earlier successful reversal do not establish why the later motion assertion failed.

**Test-only correction:** keep the first real card-column reversal, and exercise the second same-direction, same-distance and same-duration partial reverse from the outer Home list gutter where it will not begin on a clickable poster. Wait for evidence that the actual tagged list moved before measuring its settled position; check Android input's output, record the true before/after positions, and capture a failure image if either does not meet the invariant. A successful second reversal still must move, settle at a different non-top position and leave the compact dock intact. The independent fast-fling, route-return and genuine-top expansion requirements remain in the original case. No production dock code or timeout/gate was loosened, and the first-run failure is retained. Whether the new fixture eliminated this intermittency is decided by the rerun, not by the change alone.

## Runtime and rendered checks

See the baseline findings above. Post-fix focused Android and ordinary gates are still pending. No live provider pass is claimed.

## Known limits and next handoff

- Experimental online trailers remain off by default. The deterministic regression proves only the app's wrapper policy. It establishes neither provider authorization/availability for every title nor moving live YouTube frames, real audio/mute, buffering recovery or autoplay on this emulator or a real phone. Batch I's [native provider results](ADDITIONAL_I_HANDSET_CORRECTIONS.md#final-live-embed-verification-boundary-for-this-candidate) document the actual earlier cue/provider declines. The explicit external YouTube action and local companion paths remain separate. Do not reinterpret offline fixtures as evidence of live online playback.
- The Android emulator does not prove OPPO Reno10 thermals, refresh rate, physical HDR/Dolby Vision output, HDMI/Bluetooth routing or decoding performance, display/AMOLED optics, or exact timing/latency with the owner's collection. No performance assertions are made for the handset. No on-device upgrade of the permanent-signer production APK was performed.
- Collect and confirm exact post-fix ordinary and focused jobs; complete this report with their final outcomes; remove the exact-parent dispatcher.
