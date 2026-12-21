# Verification protocol | Q0 baseline through Q5 delivery

**No results are implied by this document.** Build a repeatable suite that operates without repetitive owner taps. Reuse macrobenchmark/LibraryMacrobenchmark.kt, docs/MACROBENCHMARK_GUIDE.md, GlassSeekPerformanceAndroidTest, existing diagnostics, CI sharding and scripts. Preserve existing Glass-on/off baselines. Changing glass to make a result pass is prohibited.

## Build the harness early

- [ ] V01 Inventory installed Gradle, JDK, Android SDK, ABI and pinned NextLib submodule against .github/workflows/ci.yml. Initialize the pinned revision. Player uses scripts/ci_gradle.sh. Reproduce the workflow environment or use the existing remote gate. Never substitute an unrelated Gradle wrapper or mark missing dependencies passed.
- [ ] V02 Run the following from Player. Also execute the current Node, native, migration, privacy, lint and release policy steps from CI. If names changed, record equivalent commands in STATUS.

~~~sh
git submodule update --init --recursive
python -m unittest discover -s scripts -p 'test_*.py'
bash scripts/ci_gradle.sh --max-workers=4 --stacktrace -PplayerNativeAbis=arm64-v8a,x86_64 :app:testDebugUnitTest
bash scripts/ci_gradle.sh --max-workers=4 --stacktrace -PplayerNativeAbis=arm64-v8a,x86_64 :app:compileDebugKotlin :app:compileDebugAndroidTestKotlin :app:assembleDebug :app:assembleDebugAndroidTest
~~~

- [ ] V03 Extend scripts/stage_ci_fixtures.py and existing synthetic assets. Use a deterministic seed, generated names, generated gzip rows, colored images and timed SDR clips with frame numbers, known keyframe periods, audio cues and captions. Produce a manifest with seed, counts, hashes and expected identities. No commercial media, live IMDb data or personal library in CI.
- [ ] V04 Separate tiny functional set (12 films, 3 shows, 2 cuts, 1 special), medium (500 entries), large (10,000 metadata rows, 2 million generated score rows) and real media matrix. Reuse a small set of local clips. Include H.264/AAC MP4, supported MKV, HEVC and device-supported HDR, VFR, alternate audio, subtitles, long GOP and corrupt sample. Record unsupported capabilities explicitly.
- [ ] V05 Add a test-only fixture provider with delay, permission denial, partial enumeration, short reads and changed bytes. Add deterministic clock, storage fault and provider response fakes. Never run force-stop, destructive clear, crash injection or restore against the owner's production installation. Use isolated test package/device and test-owned tree. Check final manifest and release bytecode exclude test entry points.
- [ ] V06 Provide one repeatable runner command in MACROBENCHMARK_GUIDE for smoke, full and soak, with fixture seeding, foreground check, timeout, screenshot on failure, cleanup and exit status. Use UI Automator or Compose semantics for real screen flows. Avoid blind coordinates and passing on absent elements. Existing benchmark methods require saved library and can toggle Glass. Isolate settings and restore in finally.
- [ ] V07 Trace first useful shelf, first valid score, art commit, scan complete, decoder ready, rendered frame, seek accepted, correct frame and resource disposal. Use monotonic timestamps and FrameTimingMetric where supported. See [Android metrics](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-metrics). Track CPU, PSS, native heap, open descriptors, GC, jank, missed deadlines, dropped frames, rebuffer time, bytes and counts by category. No per-frame disk writes.
- [ ] V08 Maintain a journey inventory mapping each existing destination and action to a test or a reason it requires hardware. Include settings subpages, poster selection/reset, credits, episode picker, audio, captions, Back, accessibility actions and inert cancellation of external or destructive actions. Exercise controls as a user without changing their appearance or implementation.

## Required runs

| Job | Load and fault | Assertion |
|---|---|---|
| Smoke per group | First open, saved open, search, Details, play, seek, Back, restart offline | Correct IDs, title, score and resume, no provider call |
| Index | 10 process restarts, 100 route entries, 100 unrelated writes, refresh and clear, 2M rows | Healthy reopens never scan gzip, previous generation survives failed replacement |
| Art | 500 fast binds, 100 title switches with delayed decodes, eviction and pressure | Zero wrong-title frames, owner pins intact, bounded pending work |
| Preview | 100 transitions, 20 rapid foreground changes, stalled provider and dead renderer | One lease, no leaked audio, guarded retry |
| Player | 200 mixed taps, 50 scrub reversals, 30 track swaps, 20 interruptions | Correct final frame and selected tracks, no lost confirmed progress |
| Library | 10 large rescans, 50 overlapping refresh requests, revoke, replace and regrant | No destructive prune, orphan jobs or cross-tree metadata |
| Recovery | Kill before and after each persistence boundary, disk full, damaged cache, restore old state | Consistent old or new state, never a hybrid |
| Accessibility | Font 1.0/1.3/2.0, RTL, narrow/landscape, reduced motion/blur, TalkBack checks | Reachable actions, single spoken title and score, no clipped essential information |
| Soak | 30 min deterministic loop of mixed journeys, sampled every minute, 3 min idle afterward | No crash, ANR, leaked decoder, sustained resource growth or idle work after settling |

- [ ] V09 Run cheap suites per change and full matrix at batch candidate. Bound per-case timeouts. Split soak from timed benchmarks. Shard only on isolated emulators with distinct fixture roots. Preserve logs on failure. Add a manual CI input only if existing selectors cannot exercise a needed suite. Do not weaken existing checks, mutate secrets or add scheduled runs.
- [ ] V10 Benchmark baseline and candidate in alternating order, same device, renderer, fixture, build type, compilation mode, power, refresh and thermal conditions. Use profileable optimized builds. Two warm-ups, at least 10 measured samples per condition, three paired rounds. For tail claims collect ≥100 individual events or label tail exploratory. Include raw counts, median, p95, p99 where supported, worst and missing observations. Do not pool emulator and OPPO.
- [ ] V11 Proposed regression rule: investigate >10% and >20 ms slower median startup/seek or >10% higher steady PSS in two of three paired rounds. Compare p95 frame overrun and stalls independently. Investigate rising descriptor/heap trend across final three equal windows after warm-up. Block unexplained repeatable regressions. Hard failures include incorrect binding, privacy breach, crash, ANR, data loss, duplicate playback and missing mandatory tests. Use exact thresholds already stricter in repo.
- [ ] V12 Produce one bounded machine-readable summary with SHA, fixture hash, build, environment class, conditions, metric, unit, samples, baseline, candidate, outcome and evidence link. Suppress user paths, names, URLs, search terms, IDs, transcripts, tokens and raw device logs. Store synthetic CI captures only. Real handset reports stay local unless explicitly shared. Unsupported, skipped and failed are distinct.
- [ ] V13 Inspect actual screenshots and time-ordered frames for startup, corrected match, poster reset, missing logo, episode metadata, preview transition, subtitle overlay and seek. Semantics alone cannot prove pixels. Record which captures were reviewed and any blanks. Fix the earliest failing cause, add a regression, run focused then complete affected gates again.

## Q5 | One delivery after a future explicit GO

- [ ] 01 Reconcile all checkboxes with STATUS and actual CI. Review changed paths for accidental renderer, permission, package, signing, dependency, workflow or API drift. Verify migration from the latest published build including legacy gzip. Run baseline and candidate upgrade with synthetic data. No production handset resets.
- [ ] 02 Use existing ci.yml ordinary, focused, full Android 15 shards, offline playback and private optimized verification on exact candidate. Private optimized uses publish_release=false, run_device_tests=false, empty instrumentation_test. Inspect R8 launch, native notices, ABI and alignment, backup policy and merged manifest. Check actual executed tests per shard and artifact availability.
- [ ] 03 Monitor all started runs to conclusion. Check exact SHA after every push. Inspect failing job/step and logs before retry. Distinguish infrastructure outage, flaky synchronization and code failures. Do not use successful dispatch or a different commit as evidence. Record unavoidable handset/provider gaps separately. Water readiness is independent of this release.
- [ ] 04 On passing the authorized batch use existing permanent signing publication with publish_release=true and empty selector. Verify actual public tag and asset, ARM64 com.mangoloads.player, increasing versionCode, SHA-256, certificate 4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf and Obtainium-style in-place upgrade from previous public release. No debug substitutes.
- [ ] 05 Reopen upgraded synthetic data offline. Check selected tree, ratings, art pins, settings, tracks and progress. Record public URL and hashes in STATUS and normal project records. On failure halt further publication, preserve data, repair forward with higher version and repeat gates. Do not retag or replace signing identity.
