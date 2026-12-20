# Execution sequence for both repositories

One delivery batch = one verified stable signed Player APK, plus the independently downloadable Mango demo artifact once created. Internal tasks and E steps are checkpoints. Follow [Mango delivery](https://github.com/Batmancpu/expmango/blob/main/docs/engine-implementation/03-DELIVERY.md). Use [verification](06-VERIFICATION.md) every time. Never run a consumer migration against unverified moving engine main. Work on independent tasks during CI. Respect existing branch activity and preserve prior work. Go straight to the next batch after recording release proof.

## B1 · Immediate reliability and independent lab — E0 → V01,V02,V09,V10

- W10 Fetch heads, compare with baselines, locate latest signed artifact and read both ledgers. Record commands, pending runs and pre-existing failures. Reproduce P05 launch and seek on generated library before changing behavior.
- W11 Build E0 lab and collect shader versus fallback evidence. Publish only a debug lab artifact via future approved test workflow. Player still uses existing renderer for this batch.
- W12 Implement I01 in Cinema.kt, LibraryLaunchPresentation.kt and CinemaPresentation.kt. Separate restored data from frame readiness. Test slow storage, corrupt art, populated resume and offline restart. No blocking on external data.
- W13 Add bounded seek tracing before scheduling changes. Build fake backend with delayed snapshots, 1000 ms buffering, out-of-order events and lost command availability. Test fixed and configurable taps. Find any input restart and remove only the invalid condition.
- W14 Implement SeekIntentCoordinator from 04. Route buttons, double tap and holds. Add supersession, final correction and lifecycle tests. Compare exact seeking and intermediate sync-only strategy. Keep default exact if no measured improvement. Publish burst traces.
- W15 Fix portrait size and opening frame handoff now. Cover stable transition into playback, paused and playing rotate. E6 later handles dynamic chrome. Recheck saved settings. Run release protocol.

## B2 · Shared renderer and menu pilot — E1 → E2 → V03,V10,V11

- W20 Build and test scene ownership, frame clocks, contour, leases and controller before new UI. Run E1 mapping and pause tests. Capture one moving grid in both renderers.
- W21 Complete E2 and pilot M in demo, including broken variants. Inspect labels and frame joins. Record pin, license manifest, mode and measured cost.
- W22 Integrate verified pin via clean-build consumer. Map existing appearance caps and defaults. Replace ProfileButton and ProfileMenuHost paths. Restore diagnostics access in settings. Test clipping, stationary lift, stretch, scroll boundary, outside and handoff.
- W23 Migrate title, episode and utility overflow to same menu primitive. Test ordinary anchor and button group. Preserve real commands including poster override, hide and edition actions. No dead click after close. Compare before/after. Release.

## B3 · Scroll, dock and Search — E3 → V04,V05,V10,V11

- W30 Record list fling, dock drag and GPU stage baselines with current pin. Compare unmodified, effects-off and frozen-geometry controls. Identify repeated work and remove layout/decoder churn before changing friction.
- W31 Finish E3 lab proofs. Move CinemaDock, PlayerGlassDock and donor selection to new pin behind one scene flag. Preserve route order, geometry and real gap. Test rapid reversal at .25/.50/.75 and tab changes while collapsing.
- W32 Integrate consumed-scroll edge, headings, cutout and overscroll on every vertically scrolling route. Verify gradient on dark and bright art. Avoid duplicate status veil. Compare inertial variants and keep fastest stable faithful behavior.
- W33 Integrate expanded Search, IME and stable results. Test typing prefixes retaining one match, unmatched/empty, return and fast Back. Run regression and release.

## B4 · Sheets, navigation and settings — E4 → V03,V06,V10,V11

- W40 Complete E4 demo, pin and independently open each existing settings route. Record option and persisted-key inventory before editing.
- W41 Replace settings shell, header, grouping, feedback and nested pages. Preserve import/export, privacy and backup. Test exit and return with open keyboard, 2× font and canceled drag.
- W42 Unify synopsis, editions, cast and secondary sheet controls. Test handoff into scrollable lists and person page. Keep Back away from text and remove duplicate title.
- W43 Implement one shared poster/hero transition across shelves, collections, Search, related and return. Retain crop and scroll. Improve equal-height episode rail with real summaries. Test missing fields, multiple seasons, next episode and overlay actions. Release.

## B5 · Movie information and assets — E5 → V07,V10,V11

- W50 Finish E5 asset-change stress. Build Player repository facade around existing metadata and cache epochs. Inventory source, permissions, owner consent and allowed hosts per fact. No new network service in Mango.
- W51 Implement ratings presentation and genre, clean title variants, hide removed preview rows. Test no-footer gaps, accurate source, no external intents and preserved risk protection.
- W52 Trace film and series separately down to rendered bitmap. Fix first failing step, retest subsequent stages. Implement attribution and cache invalidation, retries and controls. Verify accepted images render in list and detail. Include denied/unavailable paths.
- W53 Implement artwork quality and local edition facts. Cold-start and resume test offline, inspect all editions, rotate, rematch title, clear cache and revoke folder. Preserve local overrides and user-saved subtitle settings. Release.

## B6 · Fullscreen integration — E6 → V02,V03,V08,V09,V10,V11

- W60 Complete E6 conformance and pin. Trace render timing in current player, including paused external texture. Migrate one lens first. Confirm optical grid and idle before expanding.
- W61 Move transport, volume, brightness, scrubber, lock, Close and secondary controls to same pose. Preserve direction, speed, repeat, pause and timeline. Test playing, paused, buffer, error and direct. Remove old effects only after visual pass.
- W62 Use I02 for full trailing group and nested menus. Fail if any original sibling or label outside mask appears in even one sampled intermediate frame. Test long translated rows, subtitles and focus.
- W63 Integrate stable caption lanes, action regions and synchronized movement. Validate center and cue bounds with real synthetic video. Repeat B1 burst and current Round 5 regressions, then release.

## B7 · Optimized durable integration — E7 → V01–V12

- W70 Complete fresh consumer sample, documented pin/update and rollbacks. Check no retired identity or product dependencies. Repeat all modes and adversarial visuals.
- W71 Profile residual CPU, draw, swap, GPU, memory and battery work. Optimize measured bottlenecks, repeat paired runs after each change. Record quality tradeoffs. Remove disused duplicate renderers after verified migration, retain explicit low-cost path.
- W72 Finalize adaptive policy and recovery, verify upgrade from 1580 and preceding batch, clear/reset, signing and privacy. Release a genuine optimized build. Never issue an empty version bump solely to meet a count. If final changes were already delivered, document exact equivalent signed artifact and remaining scope rather than fabricating changes.
- W73 Reconcile both ledgers and cross-links. Report APK links for every batch, release evidence, engine pin and lab artifact, paired metrics and unresolved limitations.

## Backout

Use one temporary independent selector for each migrated family. Keep existing behavior until parity tests pass. If failed, isolate using the old adapter or preceding immutable pin, keep format-compatible settings and caches, preserve user overrides and resume, fix and rerun. No destructive migration, reverting unrelated files, forced push, signing substitution, phone downgrade or silent reduction of checks. If published defect is critical prioritize a forward fix with higher versionCode. Keep a permanent safe non-glass route even after migration.
