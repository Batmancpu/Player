# Batch 2 — optical checkpoint, NOT accepted

2026-12-09. Baseline: 2360a552eeddee8c61f1b304a3145ecfe755112a, [CI #478](https://github.com/Batmancpu/Player/actions/runs/48251842342) terminal success, production v0.1.478. New source checkpoint: actual lower-dock material recorded as a bounded sibling, replaces unwired export and artificial rim/halo. White-fixture instrumentation and Python source regression added. No new APK, Android compilation, runtime or visual acceptance claimed until the push workflow completes. Completed one-shot Batch 1 release dispatcher removed. No new production authorization.

## Open gates

- G01–G03/G06: verify captured material, edge bending, continuity and white fixture output; add contrast/stripe/artwork comparison. G04–G05/G07–G14/G27: pointer, foreground masking/lift, deformation and interruption refinement. G15–G17/G28: continuous collapse/rejoin and all committed destinations. G25–G26: verify fallback and actual Reno10 profile. G18–G24 not in this batch.
- Full Android CI on integrated source, including compile-before-emulator, existing tests and new fixture. Poll exact run, diagnose failure with job logs, bounded retries only for demonstrated infrastructure issues.
- Original recordings not present in current file search; archived timestamped observations used. No handset access or actual FPS measurement. No proprietary Apple source or assets.
- Signed development artifact only after green integrated source; manual workflow dispatch if connector cannot dispatch. No automatic release. See docs/WORK_HANDOFF.md and UI acceptance ledger.


### 2026-12-09 — Batch 2 checkpoint 1 runtime correction
CI #479 (`48257560970`, `fa153192b4f86ae38ed8ffba710cb272e98a7d9c`) passed 104 Python checks, JVM/Room verification, native preparation, media preparation and airplane-mode SAF playback. Shards 0 and 2 failed with the same production crash: `Constraints.fixed` received negative height after adding capture gutter to the intrinsic Infinity sentinel (`recordDockMaterial`, FloatingTabBar.kt:162). Shard 1 was still in progress at diagnosis. Fix: bypass overscan during unbounded intrinsic queries and return the natural measurement; retain 12 dp overscan for finite capture measurements. Added source guard regression; existing real-dock instrumentation remains unchanged. No visual acceptance or new signed APK. Next: inspect terminal #479 and full new CI for this correction, then remaining Batch 2 optical/gesture/collapse gates. Issue #9 checkpoint comment 7544719414.
