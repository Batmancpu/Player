# Android build pipeline and timing

Use [Fast ARM64 device APK](https://github.com/Batmancpu/Player/actions/workflows/device-apk.yml) for routine OPPO/Reno10 builds. The workflow runs on relevant main pushes and can be dispatched manually. Select its default signing input on manual main dispatch to get `brrPlayer-signed-device-arm64`, an optimized ARM64 APK and SHA-256 file. Android installs **brrPlayer Dev** under `com.mangoloads.player.dev` alongside the production app. Its Android signature uses the existing permanent certificate, so subsequent signed development builds can update it. Push artifacts use ephemeral debug keys and are for CI. Production releases retain their separate package and version sequence.

Use [Android CI](https://github.com/Batmancpu/Player/actions/workflows/ci.yml) for full validation. A dispatch with publication disabled exercises validation without issuing an update. Publication is an explicit main dispatch. Pull requests retain comprehensive checks and receive read-only access to existing caches.

## Baseline

Timings come from GitHub Actions job and step timestamps. Rows report successful signed runs on the old graph. Artifacts and setup overhead are included in total wall time.

| Run | Wall time | Android instrumented suite/build step | Verify job's multi-APK/test step | Forced Room step | ARM64 release assembly |
| --- | ---: | ---: | ---: | ---: | ---: |
| [397](https://github.com/Batmancpu/Player/actions/runs/47348701081) | 40m 35s | 10m 32s | 12m 36s | 8m 42s | 2m 37s |
| [402](https://github.com/Batmancpu/Player/actions/runs/47482665625) | 48m 14s | 10m 59s | 15m 58s | 11m 17s | 3m 26s |
| [404](https://github.com/Batmancpu/Player/actions/runs/47508189782) | 52m 45s | 15m 35s | 15m 20s | 10m 57s | 3m 16s |

The verifier waited for the emulator job. Both compiled the four-ABI FFmpeg and subtitle dependency stack independently. The dependency was a Gradle Exec task whose outputs lived under the generated included build on each ephemeral runner. Run 404's verifier restored 823 MiB of Gradle data and still ran `ffmpegSetup` at 10:36:11 and 10:50:58 UTC. The Room command force-ran its dependencies, including the second native invocation. The verifier also rebuilt APK variants already built by instrumentation. ARM64 release assembly and signing were smaller pieces of the critical path. The historical workflow had no ARM64-only native-cache-hit mode.

## Current graph

- Device APKs build the optimized development variant for ARM64. This path omits the emulator, benchmark packaging, full test suite and publication. ABI, 16 KiB ZIP alignment, packaged licenses, manifest privacy, APK signature and checksum are checked.
- The native producer fingerprint covers the pinned NextLib gitlink, offline patch and validator, versions in pinned source/build policy, workflow tool setup, runner family and ABI set. The exact cache stores only completed libraries, headers and notices. Consumers verify file inventory, ELF machine, source fingerprint and SHA-256 before installation. Only main writes the shared native cache. There are no prefix restores for native binaries.
- Full CI shares the same ARM64 + x86_64 native payload across JVM/release verification and Android instrumentation, which can run concurrently. JNI glue still builds against those pinned outputs. FFmpeg codec flags, offline protocols and license packaging use the same reviewed source.
- The Room source check performs a direct uncached KSP task before app compilation on a fresh runner, verifies checked-in snapshots and keeps its outputs for the subsequent JVM invocation. It no longer force-runs the complete task graph. The emulator job owns benchmark build, optimized launch, ABI/alignment, license and privacy checks.
- Gradle reuses its daemon, dependencies and eligible task outputs. Dependency, transform and output caches are scoped by workflow and job. A shared cache initially restored a native-job entry without app dependencies, then Maven Central responded with HTTP 429. The separate cache keys and bounded repository retries address those two conditions. Gradle has a four-worker ceiling for non-emulator jobs and three alongside the emulator. Parallel project execution retains serialized Room writers. Native tooling uses the runner's available CPUs. Job isolation keeps APK build scripts away from permanent signing credentials and repository write tokens.
- Signing waits for successful candidate verification and emulator instrumentation. The isolated signer and publisher keep their existing candidate linkage, permission constraints and checks.
- The separately dispatched device signer verifies the exact build artifact hash, development package, active build number and 16 KiB alignment in a checkout-free job. It keeps the permanent signing secrets away from Gradle and does not publish a release.

## Benchmark protocol

Run the same commit using a manual `cold=true` device build, then a normal build to measure the exact native hit. A second ordinary build measures reuse after the Gradle workflow has populated its job-specific caches. Use run start-to-finish and job start-to-finish separately. Compare the native compile or restore step and APK Gradle step. Cold mode bypasses both native restore and the Gradle cache. A cold build on main may populate a missing native cache, and the hosted image may still supply preinstalled SDK packages. Warm runs increment the version code, so APK assembly and signing still execute. Changes to the native fingerprint require a new compile.

## Optimization measurements

| Run | Mode | Wall time | Job time | Gradle APK step |
| --- | --- | ---: | ---: | ---: |
| [Device 1](https://github.com/Batmancpu/Player/actions/runs/47513027340) | ARM64, both caches disabled | 9m 16s | 9m 11s | 4m 23s |
| [Device 2](https://github.com/Batmancpu/Player/actions/runs/47513561666) | ARM64, native cache restored | 5m 19s | 5m 15s | 4m 33s |
| [Device 4](https://github.com/Batmancpu/Player/actions/runs/47514516708) | ARM64, native hit and fresh job-specific Gradle cache | 5m 01s | 4m 56s | 4m 05s |
| [Device 5](https://github.com/Batmancpu/Player/actions/runs/47514708644) | ARM64, both caches disabled | 5m 58s | 5m 53s | 2m 42s |
| [Device 6](https://github.com/Batmancpu/Player/actions/runs/47514968299) | ARM64, exact native and Gradle cache hits | 3m 28s | 3m 24s | 2m 38s |
| [Device 7](https://github.com/Batmancpu/Player/actions/runs/47515533333) | Cached ARM64 build and permanent signing | 3m 57s | Two jobs | See workflow |
| [Device 8](https://github.com/Batmancpu/Player/actions/runs/47543044080) | Cached ARM64 build and permanent signing after app source changes | 5m 36s | Two jobs | 4m 07s |

On the first cold device build, preparing and compiling the native payload took 4m 04s. Device 5 took 2m 32s for that stage. Device 6 restored it in about one second and restored 30 of 88 Gradle task outputs. Device 5 and 6 use the same source commit, `7691d59`, and run on separate GitHub-hosted machines. The downloaded Device 6 APK passed checksum, ABI, alignment, manifest, license and signature verification. All eight packaged ARM64 libraries in that artifact matched the signed v0.1.404 libraries byte for byte.

[Full CI 405](https://github.com/Batmancpu/Player/actions/runs/47513029349) passed in 18m 24s with a cold shared dual-ABI native build. It ran 60 Android 15 tests, the optimized startup smoke test, JVM and source tests, and schema and packaging checks. Fresh Room generation fell from 10m 57s in CI 404 to 1m 14s in CI 405. This first validation-only run exercised the release-like benchmark APK. The final validation-only configuration also assembles and inspects the unsigned production candidate.

[Full CI 406](https://github.com/Batmancpu/Player/actions/runs/47514518673) passed in 12m 13s with a cached shared dual-ABI native build. The verifier and emulator ran concurrently. The unsigned optimized production APK passed ABI, privacy and license checks. The emulator passed all 60 tests, optimized launch and benchmark packaging checks. Publication was disabled for these two timing runs.

[Full CI 409](https://github.com/Batmancpu/Player/actions/runs/47543021408) took 9m 53s including 61 Android 15 tests, JVM tests, optimized launch, independent permanent signing, and publication of the v0.1.409 production APK. The downloaded release retained the permanent signer and all eight ARM64 native libraries matched v0.1.404 byte for byte.

Device 7 ran on commit `9636ee4`. The downloadable artifact was checked against its published checksum, expected `com.mangoloads.player.dev` package and version code 7, ARM64 ABI, 16 KiB ZIP alignment, native notices and permanent release certificate. [Signed development artifact](https://github.com/Batmancpu/Player/actions/runs/47515533333/artifacts/15930054344)
