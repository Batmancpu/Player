# Batch 4 closeout — engineering verified and production published

Date: 2026-12-11. Supersedes the incomplete status in BATCH_4_CHECKPOINT_A.md; preserve that record as historical evidence.


## 2026-12-11 — Batch 4 production closeout and Batch 5 authorized preparation

Production [v0.1.512](https://github.com/Batmancpu/Player/releases/tag/v0.1.512) is published at 07:25:15 UTC; source `10b6d62202fe20a07f75135b842e850afa4a4f99`, CI #512 [48733000959](https://github.com/Batmancpu/Player/actions/runs/48733000959), all 11 jobs succeeded. APK 21,050,894 bytes, GitHub asset SHA-256 549f54c06a754219960cf098445a0bfe2705eb13694374ff5d3d7051bb5c8547, permanent signer SHA-256 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf confirmed in signing job 149815808932. Signed installation/upgrade job 149815930394 passed, artifact 16497615111; publication job 149816963541 passed. Asset digest and signing logs verified remotely; no independent local APK inspection. #511 job 149806848181 logs show two Search IME-settling assertions and two optical zero-change assertions (0 > 0 > 0 and changed=0); underlying cause remains unresolved despite #512 success. Remove completed one-shot dispatcher; no application or release gate changes. See docs/BATCH_4_CLOSEOUT.md and docs/BATCH_5_PREPARATION.md. Owner reports current Liquid Glass looks and behaves worse than earlier brrMusic-derived implementation with preferred defaults; engineering success is not visual acceptance. Defer broad renderer restoration/redesign. Batch 5 N01–N04 and offline Settings Updates history are authorized, not yet implemented. Cleanup CI pending. Next: obtain exact cleanup push run, require terminal success, then inspect Cinema shared-transition and artwork lifecycle for checkpoint A; do not publish until full Batch 5 verification. Local checkout unavailable (GitHub DNS failure), no local Gradle/ADB or physical handset/reference recording available in this execution.

## Dispositions
- G15–G17/G28: true-top-only dock expansion and retained destination/scroll state verified in production fixtures. No reverse-distance expansion or idle expansion.
- G18–G24: floating Search, keyboard synchronization, retained query, localized material and floating controls integrated; default progressive blur remains on, explicit opt-out preserved. CI #510 (48731386091, fec33f57a8c505c48c890b847f01caa6fa60f3e9) measured top bands 58→29px and changed rows 54→27px, artifact 16495405983. Source/return Rect(166,283–302,524), parent 7:243. Playback live patch dark tint correction integrated. #510 passed 112 Python checks and 83 Android tests including isolated offline playback, four mandatory instrumentation shards, JVM/Room/native and R8 startup.
- G25/G26 and all optical fidelity: tested automated extent only. Owner dissatisfaction with current Liquid Glass remains open, explicitly deferred. Physical Reno10 frame timing, rotation/cutout and exact Apple visual parity not established.
- N01–N04: Batch 5 scope, not accepted by Batch 4 geometry regression.

## Published delivery
- Release: https://github.com/Batmancpu/Player/releases/tag/v0.1.512
- APK: https://github.com/Batmancpu/Player/releases/download/v0.1.512/brrPlayer-release-512.apk
- Package com.mangoloads.player; version 0.1.512, versionCode 512, ARM64. Signing and upgrade results are workflow evidence, not independent local APK verification.

## Next action
Monitor cleanup push CI to terminal result; preserve four-shard and offline gates; then begin Batch 5 checkpoint A. No repeat Batch 4 release.
