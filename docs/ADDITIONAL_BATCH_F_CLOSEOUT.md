# Additional Batch F — cinematic trailers and live extension

Exact acceptance source: `4c8a5f78ad5a2b1c4fb3da20c2344d5d4218e0ca`. The production request changes only this record and the handoff documents and deletes the spent private verification guard; it does not change app code or playback configuration. Signed publication and actual public asset identity/signature/readback are tracked separately and are not claimed here.

## Requirement evidence

- **F01: Trailer source boundaries.** Only user-initiated public links with a syntactically valid catalogue YouTube hint or confirmed public IMDb ID. No private media identity leaves the library, no unverified official claim, no embed/automatic YouTube playback or alternate byte stream. The verified local companion route requires its exact current file and a shared parent with the feature. Provider terms were reviewed in the [F checkpoint](ADDITIONAL_BATCH_F_CHECKPOINT.md); no live network-provider match was asserted.
- **F02: Isolated explicit local playback.** Android 15 [49301703945](https://github.com/Batmancpu/Player/actions/runs/49301703945) opened the exact owned clip from Details More after real read-only SAF, rejected a stale revision, decoded red then blue without seeking, returned to Details and left feature/trailer resume and source data unchanged. The production dialog uses its own controller and Android audio focus. The focused moving fixture is silent; no specific audio route is certified by it.
- **F03: Bounded Home and Details motion.** [Details Android 49304564185](https://github.com/Batmancpu/Player/actions/runs/49304564185) passed actual color transition and offscreen stop; [Home Android 49310415193](https://github.com/Batmancpu/Player/actions/runs/49310415193) passed actual changing frames and Home artwork touch into Details rather than starting the movie. One muted source-only lane, foreground/route/scroll/edition gated, poster until actual playback, bounded middle segment; safe fallback for unsupported clips, no movie renderer or quality change.
- **F04: Source-only live lower extension.** [Android 49315922928](https://github.com/Batmancpu/Player/actions/runs/49315922928) validated two changing decoder frames in the sharp upper and below the fitted landscape source, plus offscreen stop. Home and Details share the same source-only shader. This is permission-scoped optical behavior, not a comparison to private Apple algorithms or proof of vendor-specific frame timing.
- **Manual-match regression.** The first full suite stopped on the existing metadata reset fixture. [Focused Android 49326809987](https://github.com/Batmancpu/Player/actions/runs/49326809987) then verified that Cancel is non-mutating, stale same-ID confirmation cannot remove newer data, and stable manual confirmation resets only the selected lock and retry marker; the updated full suite below is the required combined gate.
- **F05: Battery Saver and release protection.** [Android 49318656616](https://github.com/Batmancpu/Player/actions/runs/49318656616) verified a real Android Saver toggle returns the hero to the local poster, recovers decoded motion afterward, and retains appearance and movie resume. Source only with synthetic media; no personal filenames/bytes, no identity egress, no permission change. Independent visual review of latest archived frames, exact phone GPU/HDR/thermal/audio, and handset acceptance remain unverified; these functional checks do not assert visual parity or all physical device modes.

- **Movie Saver baseline.** After an intermittent full-suite initial live-frame failure, [focused Android 49335353255](https://github.com/Batmancpu/Player/actions/runs/49335353255) passed the unchanged strict movie live/direct/live decoded-frame and settings checks. Only diagnostics were added; no renderer behavior changed. A passing combined gate is still required.

## Integrated gates

[Ordinary CI 49337133250](https://github.com/Batmancpu/Player/actions/runs/49337133250) passed. [Private optimized CI 49338141149](https://github.com/Batmancpu/Player/actions/runs/49338141149), job 151826270568, built and validated the 21888105-byte optimized unsigned ARM64 APK inside the runner. R8, APK identity/privacy manifest, ABI, licensing and 16 KiB gates passed. No signed APK or public binary from the check.

[Full Android/offline CI 49339982622](https://github.com/Batmancpu/Player/actions/runs/49339982622) passed four exact Android 15 shards and isolated offline playback (job 151832991305). Offline artifact 16784417015 reports SHA-256 `1f21fd8f3e33142266420aa0435f461ae1fc12f49bad4ae14dd1d264bcba2042`. Android optimized-app install/launch also passed. 200 executed shard tests reported by hosted logs; the following hashes are GitHub job/catalog receipts, not independent ZIP inspection.

| Shard | Job | Executed | Artifact | Reported SHA-256 |
|---|---:|---:|---:|---|
| 0 | 151832991370 | 76 | 16784967365 | `5bc82ac18cdaadd6157358bdb188498bb2220ab3b3afb8dc6dd64f3e291187c1` |
| 1 | 151832991290 | 57 | 16785640052 | `cb50b9757bd1890b12aa9005dddb5e68ac9d7e75afeef93270a63357e09f97e5` |
| 2 | 151832991367 | 66 | 16784347829 | `b3a548d82cbcaaf27443cc6538946c998843ea06a443a29cd3ab2138a9685ca6` |
| 3 | 151832991366 | 1 | 16782717820 | `d12640e7b83924b78d9e4f7a550a3a7d8fb39a8853a338c6c8120ce6ba420eda` |

Known limitations: current iPhone visual provenance remains documented where verified; Android emulator tests do not imply OPPO handset FPS, HDR, decoder routing, speaker or color-calibration acceptance. Do not reroute third-party trailer frames into the native shader or add private credentials to enable previews. Batch G starts only after the one signed public Batch F release is verified.
