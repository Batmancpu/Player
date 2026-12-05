# Android build pipeline and timing

Use [Fast ARM64 device APK](https://github.com/Batmancpu/Player/actions/workflows/device-apk.yml) for routine OPPO/Reno10 builds. The workflow runs on relevant main pushes and can be dispatched manually. Its artifact contains the optimized ARM64 APK and a SHA-256 file. It uses the normal release optimizer, source, media codecs and native notices. Android installs **brrPlayer Dev** under `com.mangoloads.player.dev` alongside the permanent-signed app. The runner debug certificate is specific to its ephemeral environment. Installing a new development build may require replacing the previous development install. Published builds retain the permanent package and certificate.

Use [Android CI](https://github.com/Batmancpu/Player/actions/workflows/ci.yml) for full validation. A dispatch with publication disabled exercises validation without issuing an update. Publication is an explicit main dispatch. Pull requests retain comprehensive checks and receive read-only access to existing caches.

## Baseline

Timings come from GitHub Actions job and step timestamps. Rows report successful signed runs on the old graph. Artifacts and setup overhead are included in total wall time.

| Run | Wall time | Android instrumented suite/build step | Verify job's multi-APK/test step | Forced Room step | ARM64 release assembly |
| --- | ---: | ---: | ---: | ---: | ---: |
| [397](https://github.com/Batmancpu/Player/actions/runs/47348701081) | 40m 35s | 10m 32s | 12m 36s | 8m 42s | 2m 37s |
| [402](https://github.com/Batmancpu/Player/actions/runs/47482665625) | 48m 14s | 10m 59s | 15m 58s | 11m 17s | 3m 26s |
| [404](https://github.com/Batmancpu/Player/actions/runs/47508189782) | 52m 45s | 15m 35s | 15m 20s | 10m 57s | 3m 16s |

The verifier waited for the emulator job. Both compiled the four-ABI FFmpeg and subtitle dependency stack independently. The dependency was a Gradle Exec task whose outputs lived under the generated included build on each ephemeral runner. Gradle home caching restored dependency/task data but did not preserve that native output. The Room command force-ran its dependencies too, including the same native task again. The verifier rebuilt several APKs already built by instrumentation. ARM64 release assembly and signing were smaller pieces of the critical path. The old pipeline did not offer a comparable native-cache-hit ARM64-only run.

## Current graph

- Device APKs build the optimized development variant for ARM64. This path omits the emulator, benchmark packaging, full test suite and publication. ABI, 16 KiB ZIP alignment, packaged licenses, manifest privacy, APK signature and checksum are checked.
- The native producer fingerprint covers the pinned NextLib gitlink, offline patch and validator, versions in pinned source/build policy, workflow tool setup, runner family and ABI set. The exact cache stores only completed libraries, headers and notices. Consumers verify file inventory, ELF machine, source fingerprint and SHA-256 before installation. Only main writes the shared native cache. There are no prefix restores for native binaries.
- Full CI shares the same ARM64 + x86_64 native payload across JVM/release verification and Android instrumentation, which can run concurrently. JNI glue still builds against those pinned outputs. FFmpeg codec flags, offline protocols and license packaging use the same reviewed source.
- The Room source check performs a direct uncached KSP task before app compilation on a fresh runner, verifies checked-in snapshots and keeps its outputs for the subsequent JVM invocation. It no longer force-runs the complete task graph. The emulator job owns benchmark build, optimized launch, ABI/alignment, license and privacy checks.
- Gradle reuses its daemon, dependencies and eligible task outputs. Gradle has a four-worker ceiling for non-emulator jobs and three alongside the emulator. Parallel project execution retains serialized Room writers. Native tooling uses the runner's available CPUs. Job isolation keeps APK build scripts away from permanent signing credentials and repository write tokens.
- Signing waits for successful candidate verification and emulator instrumentation. The isolated signer and publisher keep their existing candidate linkage, permission constraints and checks.

## Benchmark protocol

Run the same commit using a manual `cold=true` device build, then a normal build to measure the exact native hit. A second ordinary build measures reuse after the new Gradle workflow has populated its caches. Use run start-to-finish and job start-to-finish separately. Compare the native compile/restore and APK Gradle steps. Cold mode bypasses both native restore and Gradle cache. It may populate the exact native cache after compiling, and while preinstalled SDK packages can still exist on every hosted runner. Warm runs increment the version code, so APK assembly and signing still execute. Changes to the native fingerprint require a new compile.
