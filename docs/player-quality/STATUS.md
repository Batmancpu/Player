# Execution ledger | 2026-12-21

Owner GO received for Q0–Q5. Mango remains frozen and Water read-only. B5 is unshipped. No standalone B5 release or Water integration is authorized.

| Date | Step | Source | Evidence | Outcome | Next |
|---|---|---|---|---|---|
| 2026-12-21 | Q0.00 | 48d3782d | main, release API, B4 record | v0.1.1861 latest public asset; main contains unshipped B5. Signer fingerprint recorded by prior public upgrade verification | Verify final signer at Q5 |
| 2026-12-21 | Q0.01 | 040e2f87 | [ordinary](https://github.com/Batmancpu/Player/actions/runs/50733618502), [poster](https://github.com/Batmancpu/Player/actions/runs/50733643714), [art](https://github.com/Batmancpu/Player/actions/runs/50733640385), [full](https://github.com/Batmancpu/Player/actions/runs/50733637587), [optimized](https://github.com/Batmancpu/Player/actions/runs/50733635002) | All completed successfully. Focused selectors were poster reset and film/series decode. Full ran four shards and offline playback. No publication | New candidate gates |
| 2026-12-21 | Q0.02–06 | 48d3782d | Host baseline 161 Python checks; source inventory in BOUNDARIES.md | Host passed. Full baseline device and timing comparison pending | Exercise candidate on isolated Android |
| 2026-12-21 | Q1 | Working tree | Streaming parser, private SQLite generations, atomic manifest, legacy migration, bounded fallback, binding-key listener and focused tests | Implementation in verification | Compile and run Android index tests |
| 2026-12-21 | Q2 | Working tree | Identity-bound catalogue art and normalized facts | Partial implementation | Verify image and episode journeys |
| 2026-12-21 | Q3–Q4 | Working tree | Shared preview lease, focus eligibility and seek interruption regression tests | Partial implementation | Run playback and lifecycle matrix |
| 2026-12-21 | V03–V04 | Working tree | Deterministic fixture generator and unit checks | Generated 10,000 titles and 2,000,000 fictional score rows on host. 10.86 s, peak child RSS 18,560 KiB, gzip and image manifest saved by generator. This measures fixture generation only | Run application benchmarks |
| 2026-12-21 | Q5 | Working tree | No release | Pending all mandatory gates | Reconcile remaining tasks and verify candidate |

| 2026-12-21 | Q3–Q4 repair | 6307d5ea | [ordinary](https://github.com/Batmancpu/Player/actions/runs/50774367920) failed at compileDebugUnitTestKotlin, missing sourceEligible | Corrected test construction. Added cancellable stable search ranking and unit tests | Rerun exact-head gates |

| 2026-12-21 | Q1–Q2 repair | b9d26b7e | [ordinary](https://github.com/Batmancpu/Player/actions/runs/50775649782) passed; [full](https://github.com/Batmancpu/Player/actions/runs/50777214639) failed one Settings journey on shard 1 | Fixed missing selected ID and rejected unbound artwork expectations. Corrected accessible episode action. Added generation-scoped miss cache and isolated 10,000-ID stress test. Full run passed shards 0, 2, 3 and offline playback | Re-run exact-head full suite and diagnose the Settings route failure |

| 2026-12-21 | Q1–Q4 local verification additions | Working tree after 9a6307bc | Host suite 166 tests passed; isolated native payload was verified against the exact CI fingerprint | Added query/first-frame/seek trace spans, year compatibility checks, rejected catalogue image redirects, repeatable smoke/full/soak runner, metric-summary tooling and host synthetic comparison | Kotlin, Android device and release gates pending |
| 2026-12-21 | V03–V04 host reference | Synthetic fixture SHA in evidence/host-ratings-reference.json | 3 alternating rounds, 30 samples per condition, 2M rows, 24 requested IDs | Host baseline gzip scan median 3.397 s and p95 10.663 s. Host indexed reference median 1.402 ms and p95 5.707 ms. Median ratio 2,424x and p95 ratio 1,869x. Index build 13.13 s, DB 50,589,696 bytes, process peak RSS 22,736 KiB | Host-only, not Android or OPPO. Run instrumentation and physical-device timings |

| 2026-12-21 | Q1–Q4 source and local gate repair | Working tree after 9a6307bc | Repaired settings-route test now waits for requested settings mode before tapping. Coil loader uses the available Coil 3.6 factory. Gradle debug unit tests, Android test compilation and benchmark-flavor compilation passed. Dedicated macrobenchmark APK assembly passed. Host suite passed 166 checks. Mango and NextLib submodule pins unchanged | Exact-head ordinary, full Android 15 and optimized CI pending. Macrobenchmark scenarios have compiled but no Android device run is claimed |

| 2026-12-21 | Checkpoint transport repair | c7eca7b4 | Restored six large records and the Android test file from verified local blob hashes after detecting a transport-size truncation in the preceding checkpoint. No source gate result from d6fb49a is treated as valid. | Re-run exact-head validation from the restored full source |

| 2026-12-21 | Exact-head gate pass before redirect-policy correction | 9609a7ed | [ordinary](https://github.com/Batmancpu/Player/actions/runs/50787085803) and [optimized](https://github.com/Batmancpu/Player/actions/runs/50787102445) passed. [Full Android 15 + offline](https://github.com/Batmancpu/Player/actions/runs/50787106189) passed. Shards 0–3 reported 87, 75, 78 and 1 tests, respectively, with 235 passes and 6 skips total. `glassB4SettingsRoutesAndReturn` passed in 48.256 s; `RatingsIndexStoreAndroidTest.migrationReopenReplacementAndClearKeepGenerationsConsistent` passed in 0.681 s. | Source review then found automatic HTTP redirect following violated the catalogue artwork redirect boundary. No release; fix and repeat exact-head gates |

| 2026-12-21 | Q2 redirect boundary correction | Working tree after 9609a7ed | OkHttp automatic redirects are disabled. The custom bounded redirect loop rejects any catalogue redirect before opening the destination and refuses non-HTTPS or credential-bearing targets. Local Gradle app unit tests, Android instrumentation compilation and debug/benchmark Kotlin compilation passed. Host suite remains 166/166 | Exact-head CI must repeat ordinary, optimized and Android 15 gates. Macrobenchmark has still not been executed |

Individual checklist items remain open until their full acceptance evidence is available. See the programme files for requirements. No handset measurement is inferred from host tests.


## Final exact-head verification and delivery

| 2026-12-21 | Gate | Exact source | Result |
|---|---|---|---|
| Q0–Q5 | Main commit | `400177ba3d5dd85f3186dd3d411f7412e0f01ed8` | Source implementation and verification workflow frozen for the release. Mango stayed pinned and untouched; Water stayed read-only. |
| Q0–Q5 | Ordinary CI | [push run 50820564867](https://github.com/Batmancpu/Player/actions/runs/50820564867), [dispatch run 50820591527](https://github.com/Batmancpu/Player/actions/runs/50820591527) | Both completed successfully. Python policy suite, schema export, JVM tests, NextLib/offline policy and optimized unsigned candidate checks passed. |
| Q0–Q5 | Android 15 + offline | [run 50820623388](https://github.com/Batmancpu/Player/actions/runs/50820623388) | Completed successfully. Offline SAF playback passed; all four isolated persistence/SAF shards passed, including ratings generation recovery after controller-process death. Matched-route, Round 4, Round 5, paired-playback and R8 APK checks completed. |
| Q5 | Signed release and upgrade | [run 50824869430](https://github.com/Batmancpu/Player/actions/runs/50824869430) | Completed successfully. Permanent signing identity, public asset and exact previous-release in-place upgrade were verified. |

Published **v0.1.1912**, versionCode **1912**, package `com.mangoloads.player`, ARM64 APK: [brrPlayer-release-1912.apk](https://github.com/Batmancpu/Player/releases/download/v0.1.1912/brrPlayer-release-1912.apk). APK size: 22,584,353 bytes. SHA-256: `c905bc3b2a56039117a559ebd8207e815b527d6dddb97079129b886f23b13ad7`. The signer SHA-256 matched the permanent certificate `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`; APK alignment and ARM64 native packaging passed. CI re-downloaded the public asset and byte-compared its hash. The previous public v0.1.1861 installed cleanly, then v0.1.1912 installed in place and launched.

### Benchmark comparison and limits

The latest host synthetic comparison (10,000 titles, 2,000,000 generated ratings, 24 requested IDs, 3 alternating rounds and 30 samples per condition) measured gzip scan median **1.891 s** / p95 **3.377 s** / p99 **3.715 s**, versus indexed-query median **0.411 ms** / p95 **2.904 ms** / p99 **4.910 ms**. Median ratio was approximately **4,600×** and p95 ratio approximately **1,163×**. Index build was 26.931 s; SQLite was 50,589,696 bytes; host process peak RSS was 22,612 KiB. These are host-only fixture measurements, not Android or handset timings.

On the Android 15 emulator, the release-like R8 benchmark APK was 42,399,530 bytes with `arm64-v8a,x86_64`; the workflow verified 16 KiB alignment, native notices, release manifest, and successful launch. Those checks establish packaging and launch correctness, not OPPO Reno 10 5G performance. Do not compare this emulator size with the published ARM64-only APK as a like-for-like device benchmark.

### Remaining physical-device evidence

No OPPO Reno 10 5G / ColorOS 15 was attached to the CI run. Physical GPU/render timing, device thermal and sustained-load behavior, OEM audio-focus/decoder behavior, HDR capability and online provider autoplay remain unverified. Emulator and synthetic results are not substitutes. These are confirmed hardware/provider evidence gaps; they do not establish completion of every programme checklist item.

The repository contains 86 checklist entries across Q0–Q5. They remain open in the programme files because this run did not reconcile every item-specific acceptance assertion. A green release gate does not establish completion of all 86 tasks. Do not mark a physical-device-only item complete from host or emulator data.
