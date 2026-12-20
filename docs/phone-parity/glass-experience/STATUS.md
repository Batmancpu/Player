# Paired implementation ledger

20 December 2026 · Planning complete. No implementation, builds or publication by the planner. Baseline Player 042d19d, Mango 422f361. [Sequence](05-WORK.md) · [Engine ledger](https://github.com/Batmancpu/expmango/blob/main/docs/engine-implementation/STATUS.md)

| Batch | Player tasks | Mango | Status | Required artifact |
|---|---|---|---|---|
| B1 | W10–15 | E0 | Pending | Signed launch/seek build + lab |
| B2 | W20–23 | E1–E2 | Pending | Signed menu build + lab |
| B3 | W30–33 | E3 | Pending | Signed dock/Search build + lab |
| B4 | W40–43 | E4 | Pending | Signed sheets/navigation build + lab |
| B5 | W50–53 | E5 | Pending | Signed metadata build + lab |
| B6 | W60–63 | E6 | Pending | Signed video build + lab |
| B7 | W70–73 | E7 | Pending | Signed optimized build + lab + reusable artifact |

After GO start W10. Fetch both main heads, compare with the ledger and verify active jobs before edits. Run python -m unittest discover -s scripts -p 'test_*.py' from Player.

For each W append date, exact SHA and engine pin, observed mode, commands, jobs/attempts, artifact links, observed differences, negative control, fixes, unresolved limits and first next command. Keep implemented, rendered, inspected, verified and released independent. Record version, public download URL, SHA-256, signer and upgrade. Outstanding at planning: exact phone performance, true HDR/DV and device failures, movie portrait failure stage, actual seek trace, rights for branded assets and visual calibration.

## 2026-12-20 · GO, W10–15 implementation checkpoint
Player baseline 0ba6548976c97372e7acaf31de405548cd09647e; latest public release 1580.
Mango baseline 55041a6d04ea87430e9b5a9b68a5ffa98a74408d. Initial recent run lists showed no active jobs. Restored the pinned NextLib submodule; the full host suite passed 161 tests after initialization.
Mango E0 lab is implemented independently. Its exact-head Actions verification and rendered capture are pending. Player has no Mango dependency in B1.
Local B1 work adds a launch cover over the prepared catalogue, waits for loaded resume and local watch state, and gives optional artwork a bounded 700 ms grace. Relative seeks accumulate accepted intent during a 1.5 s burst; absolute seeks and release clear it. Playback opening waits for picture geometry, and caption sizing uses the short viewport dimension. Added stale-snapshot, bounds, lifecycle and viewport tests and a synthetic decoder burst exercise.
Android compilation, actual launch/seek frames, negative controls, paired performance, signed publication and upgrade remain pending. Next: run exact-head Android CI, full device and optimized gates. Preserve rollback to baseline and do not publish until all gates pass.

The first exact-head Android run 50605921235 stopped at two stale Python source assertions after the seek and viewport changes. Updated the assertions to check the new controller and viewport gates. All 161 host tests pass locally. Rerun full and optimized checks on the corrected source.

Corrected source c92e4e7 passed ordinary Android CI 50606326767. Full device and optimized gates remain in progress. Added a paired synthetic decoder test comparing the previous direct-seek path with the coordinator, with three trials per path and bounded timing logs. Added public signed APK install/upgrade verification after publication. Re-run the exact-head gates after this test and workflow change. Mango device run 50606414375 passed PreviewHostTest; capture failed after the test runner removed the app. Mango d9c3d91 reinstalls it before capture.
