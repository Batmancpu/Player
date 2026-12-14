# Batch G — episode intelligence and release verification

## Public production release verified (2026-12-14 23:52 UTC)

- [brrPlayer v0.1.1025](https://github.com/Batmancpu/Player/releases/tag/v0.1.1025), versionCode 1025, package `com.mangoloads.player`, exact tag commit `a0c0a8000657a8e3c8106a816199859257fdca3b`.
- [Signed ARM64 APK](https://github.com/Batmancpu/Player/releases/download/v0.1.1025/brrPlayer-release-1025.apk), 21,977,528 bytes. Signing runner and public asset agree on SHA-256 `2ef74eb2733b0729607e0ddfee7bc6d30ecd755e54577ecce144d4111a89fa6c`; signing verifies v3, one permanent certificate `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`, and 16 KiB alignment.
- [Production CI 49422508763](https://github.com/Batmancpu/Player/actions/runs/49422508763): verify 152126818205, sign 152130123668, publish 152130308303 all passed. The Android emulator evidence below is from the exact app source before the docs-only production request, not from the signing run. The public listing and checksum were read back, not independently downloaded and re-signed.

## Production request (historical)

Exact acceptance source: `54ce230fef72c77f48c18c83f55545463c3fe63c`. This release-request commit changes only documentation and removes the spent one-shot verifier. No source/test/configuration changes are included. The existing Android CI builds and verifies the optimized package, signs it once using the established permanent certificate, and publishes one ARM64 Obtainium APK. Do not mark public availability, tag, version/signature or checksum verified until independently reading the actual GitHub release and signing output.

- [Ordinary CI 49418144628](https://github.com/Batmancpu/Player/actions/runs/49418144628) passed on acceptance source.
- [Private optimized CI 49418961881](https://github.com/Batmancpu/Player/actions/runs/49418961881), job 152114518365, passed without publishing, signing or uploading the intermediate APK.
- [Full Android and offline CI 49420133440](https://github.com/Batmancpu/Player/actions/runs/49420133440): 205 Android 15 integration tests passed (78 + 58 + 68 + 1 across four shards), plus the isolated airplane-mode H.264 playback test. R8 optimized install/launch reached the first-run folder screen. The private runner-only unsigned ARM64 candidate was 21,956,133 bytes and passed R8, native ABI, 16 KiB ZIP alignment, manifest/privacy and license checks before the full run. Exact artifacts: shard 0 16825228040, shard 1 16824727220, shard 2 16825336863, shard 3 16824496916, offline 16822932700.

## Delivered scope

| Requirement | Verified scope | Limitation |
| --- | --- | --- |
| G01 source qualification | Strict identity, exact current local revision and runtime, interval and post-credits independent proof; reject uncertain/shifted/wrong-edition matches. | No optional online source activated: public demo endpoints could not be verified from available research tools, and runtime matching cannot establish the exact cut or protect post-credits alone. |
| G02 local fallback | Foreground idle-only, bounded read-only SAF/audio analysis, real native three-episode recurrence, no matching on filenames alone or storage of audio/reusable marks. Exact opaque revision-bound cache, tested no late write after permit withdrawal. | Inferred outros/credits not exposed: recurring sound is not proof that post-credits can safely be skipped. No decoder work during feature playback. |
| G03 contextual action | Real Android 15 portrait and landscape, explicit touchscreen/accessibility activation, changed-cut rejection and exact end seek, caption/timeline/insets clearance, late edition readiness covered by updated full-suite test. | No automatic skip, no visual archive inspection or handset acceptance inferred. |
| G04 embedded chapters | Real Nero MP4 marks fed through Media3 and tapped to the authored 11 s, chapterless clip has no menu. Only typed and usable current metadata shown. | Do not infer unsupported container or alternative rendering support when engine supplies no chapters. |
| G05 next episode | Conservative exact same-season contiguous verified next file, only after actual continuous natural ending, manual by default; optional six-second opted-in countdown correctly cancels, does not re-arm, or plays only the verified next. | No pre-end action without verified credits/post-credit proof, cross-season or missing episodes not guessed. Native test injects confirmed fixture scope, not live provider/handset evidence. |

Final full matrix also verified the archive tail clamp and negative forward-seek path, and the reachable real poster reset through its scrollable footer. Earlier failed runs remain recorded in the [G checkpoint](ADDITIONAL_BATCH_G_CHECKPOINT.md). No extra permissions, external account requirement, write access to originals or automatic quality downgrade added. Physical Reno10 testing remains separate and pending.

After public readback, start H01 with the pinned Media3/NextLib actual output audit, before advertising any offset on a codec or route. Continue from the [programme](ADDITIONAL_PROGRAMME_C_I_SPEC.md#h--playback-quality-efficiency-and-compatibility).
