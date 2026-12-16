# brrPlayer post-release runtime audit — 2026-12-16

## Result at a glance

I ran brrPlayer on Android 15. Fresh offline playback and the release-like optimized launch passed. Baseline Android XML recorded 222 passes, three deliberate live-provider skips and one Home repeated-swipe failure. I repaired a separately reproduced experimental trailer pause bug and tightened the Home gesture fixture without changing the production dock. The exact code passed all 159 host contract checks, JVM/build validation and the focused real Home gesture rerun. No new production APK was published.

## Request, baseline and release boundary

- The owner requested a new run of the player after Batch I, investigation and repair of reproducible issues, and a detailed GitHub record of both the work and evidence. This was a post-release audit, not a new feature batch.
- Published baseline: [v0.1.1148](https://github.com/Batmancpu/Player/releases/tag/v0.1.1148), application ID `com.mangoloads.player`, versionCode 1148, exact [release source](https://github.com/Batmancpu/Player/tree/9e342154562da2ab80a254632a1516250ca733a2). Initial main `79780c5096b9f3a34e2ffc8514654d27e0575e89` was the documentation-only closeout. Audit invocation `c4dc67665a66242b24d2c59d84c9e1e5d45b7f35` added workflow/documents only; no app/test source changed.
- GitHub release readback identified ARM64 APK asset 887199181, 22,116,904 bytes, state uploaded and SHA-256 `6c196e8def96ebdf3c48a245837af347cf41074fd8f77f28bc34dab1bc7c8eb5`. [Batch I closeout](ADDITIONAL_BATCH_I_CLOSEOUT.md) holds the previous byte/signature verification. Rehashed the APK bytes from the retained production signing artifact in this audit: the digest, byte length, ZIP integrity and sole native ABI matched the public asset record. The fresh browser-download URL did not return bytes within the bounded CLI request, so this was an independent artifact-byte check against public metadata, not a fresh install or signature validation.
- No production marker, permanent-signing run or new release was requested. The after-fix emulator uses source-built debug/optimized-benchmark variants, not the permanently signed ARM64 APK installed on a device.

## How the app was run

The cloud work computer did not have Android tools/a configured SDK or KVM. I used the repository's existing [Android CI](../.github/workflows/ci.yml), which provisions an API 35 Google APIs x86_64 emulator and validates its launcher before tests start. I first read the canonical instructions, Batch I closeout, handset evidence and existing runner setup. No credentials, signing material, personal media or owner folder paths were used. GitHub staged its own three fixed and checksummed synthetic media fixtures.

The temporary, exact-parent dispatcher invoked `ci.yml` on the checked main revision with `publish_release=false`, `run_device_tests=true` and no class selector. The app actually installs and runs on CI: Android instrumentation uses package code and fixture documents, a separate low-level Android playback journey renders local H.264 in airplane mode, and shard 0 builds and launches a release-like R8 benchmark package. Ordinary push validation covers host contracts, Gradle, app tests and release boundaries. The exact dispatch receipt, instrumentation artifacts and ordinary checks are separate pieces of evidence.

| Stage | Revision and job | Result |
| --- | --- | --- |
| First ordinary push | [49728424618](https://github.com/Batmancpu/Player/actions/runs/49728424618), job 153188814604, baseline `c4dc676` | Passed. 158 Python checks; Gradle JVM and Room v1–v7 schema validation passed. |
| First full Android suite | [49728440903](https://github.com/Batmancpu/Player/actions/runs/49728440903), baseline `c4dc676` | Whole workflow red because Home dock shard 3 failed. The other three shards completed successfully. |
| Offline H.264 playback | [49728440903/job/153188857746](https://github.com/Batmancpu/Player/actions/runs/49728440903/job/153188857746), baseline `c4dc676` | 1 pass, no skip (3.292 s). Enabled and read back airplane mode, observed first rendered frame, required at least 250 ms of progress, then restored the previous connectivity state. |
| Optimized first-run launch | [49728440903/job/153188857809](https://github.com/Batmancpu/Player/actions/runs/49728440903/job/153188857809), baseline `c4dc676` | R8 release-like benchmark installed and reached “Choose library folder.” The 41,933,633-byte benchmark passed ABI/16 KiB alignment and packaged privacy checks (5 app notices and 7 NextLib notices). This is not the signed production APK. |
| Exact post-fix ordinary push | [49729719069](https://github.com/Batmancpu/Player/actions/runs/49729719069), job 153193007848, fix `5d52bc5366f0a96f1e179538cf3a95a85a583732` | 159 Python checks, no skips including the new Node wrapper regression; source compilation, Gradle JVM tests, pinned native policy and Room checks passed. Signing and publishing were skipped. |
| Exact post-fix Home gesture | [49729737896](https://github.com/Batmancpu/Player/actions/runs/49729737896), fix `5d52bc5366f0a96f1e179538cf3a95a85a583732` | Passed, job 153194968717. One actual case (23.918 s), no failures or skips. The artifact and rendered states are detailed below. |

The [baseline dispatcher](https://github.com/Batmancpu/Player/actions/runs/49728424603) and [fix dispatcher](https://github.com/Batmancpu/Player/actions/runs/49729719124) had the exact repository, parent, message and main head guards. They checked there was no duplicate dispatch, then called the unchanged CI. The focused request used only `com.mangoloads.player.ui.library.PreviewUiAndroidTest#productionDockHomeExpandsOnlyAtActualTop`. It queued behind the first device suite in the existing CI concurrency group; no baseline job was canceled and there were no concurrent changes to the tested revision. The dispatcher's guards are removed at closeout.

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

### Baseline Android XML accounting

| Android shard | Passed / skipped / failed | Checksum-verified result archive |
| --- | --- | --- |
| 0 | 82 / 2 / 0 | [16967762675](https://github.com/Batmancpu/Player/actions/runs/49728440903/artifacts/16967762675) — `bf0aa543ffd53c7b692450a4fd6fe5822413a5159c5429adc608cf573e104009` |
| 1 | 64 / 0 / 0 | [16968056840](https://github.com/Batmancpu/Player/actions/runs/49728440903/artifacts/16968056840) — `8bc776ee03517da4bf8121b9e8563ad9664a23ca9d7b08b3e15fdc28b38cf511` |
| 2 | 75 / 1 / 0 | [16967792091](https://github.com/Batmancpu/Player/actions/runs/49728440903/artifacts/16967792091) — `b7edaa61c7ae681409f1ba20fa937a935c6248fe0505ca0f56e9854035eea861` |
| 3 | 0 / 0 / 1 | [16966673212](https://github.com/Batmancpu/Player/actions/runs/49728440903/artifacts/16966673212) — `acf2fab996fc65ee63719cd4a7f790fa8b2847133473670fccb76cad28f08945` |
| Separate offline | 1 / 0 / 0 | [16966323816](https://github.com/Batmancpu/Player/actions/runs/49728440903/artifacts/16966323816) — `8dd3ee3dd901cf97aa3cb50ffc5b4d51a26807863abcddb3724a3db437f67355` |

**222 passed, three deliberately skipped live public-provider probes, one failed Home test** across the fresh baseline XML reports (226 cases). The optimized startup is a separate CI step. A later targeted recheck does not change the baseline accounting and is not an entire second full suite.

### What the fresh app runs exercised

| Area | Observed evidence and scope |
| --- | --- |
| Launch, library and upgrades | Actual launcher Activity and owner retained across Activity recreation, read-only SAF fixtures, persisted selection and scoped resume assertions, plus historical Room v1–v7 generation/validation. It does not establish an installed signed-device upgrade. |
| Video and original playback state | Rendered local H.264 offline; seek and exact embedded chapter navigation; verified file framing preference; saved decoder recovery did not restart healthy playback; first-frame and direct-surface preservation exercised with Battery Saver and simulated thermal protection. |
| Audio, captions and gestures | Observed stereo PCM output; compatible audio selection preserved video position/captions; English main audio won over commentary while explicit choice retained precedence; English full dialogue and explicit Off preserved without replacing video; 2× cancellation restored pitch/rate; actual Android media volume readback and opposite-side landscape cancellation passed. No physical codec/route breadth claim. |
| Catalogue, motion and dock | Distinct Home/Details artwork roles; Continue Watching swipe retained the fixture marker's aspect; real poster handoff and reverse frames captured; Movies, Shows and Search dock top-boundary cases passed. Home's original repeated reverse failure is documented separately. |
| Data, Replay and privacy | Real library Profile → Replay period → story passed. Interrupted encrypted restores were handled by scoped fixture journals and the reset regression left source media untouched. Production-like manifest/native-notice check passed; this isn't a full security or independent provider audit. |
| Trailers | Owned local clip rendered and returned without changing the movie resume; actual paused/ended lifecycle policy reproduced and fixed against the embedded wrapper with controlled provider responses. Live provider probes intentionally skipped; no claim of valid live playback. |

### Rendered evidence actually opened

- **Independent artwork roles**, baseline shard 1: `handset-artwork-roles-home.png` and `handset-artwork-roles-details.png`. The same Sunset Fixture identity, title and Play action display against visibly different two-color owned hero art (green/purple on Home; pink/green on Details). In both, the calibration dot remains round, and the darkening behind the action gives the text a visible edge. This confirms separated fixture artwork roles; it does not judge a real studio poster, the title logo, HDR or iOS parity.
- **Continue Watching**, baseline shard 2: `handset-resume-held-intermediate.png` and `handset-resume-after.png`. The blue Marigold calibration dot remains round while that tile moves horizontally. The red Lagoon neighbor is distinct; normal off-edge clipping is visible without evidence of distortion in the inspected marker. The fixture does not claim every thumbnail is already decoded or every motion frame is free of jank.
- **Replay**, baseline shard 2: `i03-replay-summary.png`. The actual route shows an All time Replay card with 12 min of seeded watched time, 1 film, zero series/episodes and an visible Open your story action. The Android emulator journey is independently evidenced by the exact passing real Profile-to-Replay case, not inferred from this image alone.
- **Local trailer**, baseline shard 2: `f02-owned-trailer-red.png`. The actual Trailer view shows the red synthetic decoded frame, pause affordance and 14-second local fixture timeline. The local test checks frame progression and preserves movie resume state; this screen does not say whether a live online trailer or physical speaker would work.
- GitHub Actions artifacts are retention-limited. The file names, SHA-256 digests, synthetic fixture assumptions, test names and exact CI URLs are recorded here so a later audit can reproduce the evidence without relying on a permanent screenshot download.
- **Poster motion**, baseline shard 0: opened the grid source, forward 197 ms/581 ms, settled Details, reverse 181 ms/408 ms and returned frame. The Film 9 tile starts in the lower-right grid slot and visibly expands before the Details title settles; back returns to the same grid positions. Placeholder imagery limits this to geometry, layer continuity and readable settled controls, not photographic quality or a formal OS design comparison.
- **Playback controls**, baseline shard 0: `side-slider-volume-left.png` and `side-slider-brightness-right.png` show the two opposite-edge indicators separately. Fresh instrumental passes establish Android media-stream change/readback and reversal/cancellation in landscape. Still frames do not establish touch latency or handset GPU behavior.


### Exact post-fix Home evidence

[Artifact 16968675373](https://github.com/Batmancpu/Player/actions/runs/49729737896/artifacts/16968675373) SHA-256 `d4a85a82f426097937dbe8a365860c795e15c9ca52f42e16dfbc9f1d00ed5c13`. I independently downloaded, hashed and opened the XML and the new repeated-reverse and expanded screenshots. The second contact started on the requested gutter at `x=12` and went from `(1,36)` to `(0,435)`; the screenshot at that stage has the two-button compact dock and the scrolled Movies header/artwork. The short reverse fling then stayed compact at `(0,480)`; navigation restored that exact non-top position. The last screenshot shows the four-destination dock only after reaching actual `(0,0)`. This is a positive rerun of the unchanged dock's behavior with a better-controlled fixture; it does not establish that a genuine on-card gesture can never be lost. A reproducible on-card loss on a real device would be separate evidence, not a reason to modify the passing fixture result.

## Known limits and next handoff

- Experimental online trailers remain off by default. The deterministic regression proves only the app's wrapper policy. It establishes neither provider authorization/availability for every title nor moving live YouTube frames, real audio/mute, buffering recovery or autoplay on this emulator or a real phone. Batch I's [native provider results](ADDITIONAL_I_HANDSET_CORRECTIONS.md#final-live-embed-verification-boundary-for-this-candidate) document the actual earlier cue/provider declines. The explicit external YouTube action and local companion paths remain separate. Do not reinterpret offline fixtures as evidence of live online playback.
- The Android emulator does not prove OPPO Reno10 thermals, refresh rate, physical HDR/Dolby Vision output, HDMI/Bluetooth routing or decoding performance, display/AMOLED optics, or exact timing/latency with the owner's collection. No performance assertions are made for the handset. No on-device upgrade of the permanent-signer production APK was performed.
- No pending run or publication request is part of this audit. The follow-up commit changes documentation and removes the used one-shot dispatcher only; the tested application and test sources remain exactly those in `5d52bc5366f0a96f1e179538cf3a95a85a583732`. Obtainium remains on the verified v0.1.1148 release. The application source fix is queued for the next separately authorized production release, not presented as part of that already-published APK.

## Archived Home dock screenshots

These three unchanged synthetic Android 15 emulator stills preserve the reviewed evidence after the original Actions archives expire. The baseline still is not the moment of failure. The two rerun stills illustrate compact versus expanded state; the movement and return coordinates come from the CI logs, not the stills. No production or physical-device acceptance is implied.

| State | Evidence | PNG SHA-256 |
| --- | --- | --- |
| [baseline-compact](audit-evidence/2026-12-16-home-dock/baseline-compact.png) | Baseline `c4dc676`, captured at `(1, 36)` before the repeated-gesture failure. The scrolled Home dock shows only Home and Search. | `f785928b037a4a49d5611d918002e0e78c99cb24b361ef4e54a79f1be735c0ee` |
| [focused-repeated-reverse](audit-evidence/2026-12-16-home-dock/focused-repeated-reverse.png) | Focused rerun `5d52bc5`, after the real gutter gesture moved to `(0, 435)`. The dock stays compact away from the top. | `2db62bcd22a2c55fbb50aae93ca995b202680987c7216861d062bfe85654cad2` |
| [focused-expanded](audit-evidence/2026-12-16-home-dock/focused-expanded.png) | Focused rerun `5d52bc5`, after Home returned to `(0, 0)`. All four destinations are visible. | `a00d86c826f08f54bd8d421fbedd22b64eb7a8ee2a0abe6a3a1df3f1372e9063` |
