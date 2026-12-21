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

Individual checklist items remain open until their full acceptance evidence is available. See the programme files for requirements. No handset measurement is inferred from host tests.
