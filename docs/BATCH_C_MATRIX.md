# Additional Batch C engineering and evidence
Authority: [programme](ADDITIONAL_PROGRAMME_C_I.md), [requirements](ADDITIONAL_PROGRAMME_C_I_SPEC.md), and [visual contract](ADDITIONAL_PROGRAMME_VISUAL_CONTRACT.md). Baseline: verified production v0.1.534. No Batch C production release is claimed.

| ID | Implementation | Evidence and remaining gap |
|---|---|---|
| C01 | Pending | Hook observed playback, layout, index and cache metrics into bounded privacy-safe report; verify redaction. |
| C02 | Partial implementation | Explicit scans now publish the committed, stable visible Room projection; absent video IDs retain scoped hide preferences. Added JVM and Android regressions for order, absence and reclassification. [Projection CI 48856879017](https://github.com/Batmancpu/Player/actions/runs/48856879017) passed JVM/Room; emulator pending. Cold startup now shows cache before silent refresh (visible initial progress without cache), with distinct failure state and manual supersession. [Cold refresh CI 48863969976](https://github.com/Batmancpu/Player/actions/runs/48863969976) passed JVM/Room. Complete scans now write only changed rows and delete absent IDs in chunks; duplicate-ID snapshots are rejected. New exact CI and emulator verification pending. Provider probe still precedes cache load; SAF size/mtime revisions and foreground coalescing remain. |
| C03 | Pending | Audit persistent store boundaries and disk budget, then prove cache limits and offline reload independently of permanent history. |
| C04 | Pending | Preserve artwork fallback. A requested decoder seek time is not an observed frame timestamp; verify safe capture/actual PTS and offline restart. |
| C05 | Implemented; JVM CI verified | Right gesture controls system media indices, shows platform readback and leaves renderer gain/audio focus alone; Local source contracts: 145 passed after initializing pinned NextLib. [Exact-commit Android CI](https://github.com/Batmancpu/Player/actions/runs/48850615980) passed native, JVM and Room validation; instrumented runtime and signing did not run. Reno10 hardware parity and safe-volume policy remain physical-device checks. |
| C06 | Pending | Add independent Keystore-backed history recorder with monotonic elapsed play accounting; synthetic restart/duplicate tests. |
| C07 | Pending | Add bounded authenticated portable backup and transactional preview/apply. No Android cloud backup or media bytes. |
| C08 | Blocked by design | Ordinary folder selection remains read-only. Do not implement write grants or destructive actions without specific approval of the design. |

Advance to D only after scoped C acceptance, required CI, signer/hash/upgrade/publish verification, and an Obtainium-visible production release. Leave C08 explicitly excluded. Record emulator and target-hardware evidence separately.

## Verified source seams for the next slices

- C02: Cold restore now uses the same committed projection as explicit scans with separate refresh state. Preserve the serialized generation and failed/partial scan protections while adding foreground coalescing and exposing nullable size/mtime through the row-level diff. Preserve independent history once introduced. Add nullable size/mtime revisions only with generated Room migration evidence.
- C03: `StoreListing` mixes user overrides and regenerable remote/sidecar data in a per-tree store. Keep overrides durable. Invalidate only affected parent/document revisions; do not treat partial `LocalArtworkResolver` cursors as absent sidecars or rerun provider lookups on an unchanged scan. Build on the existing bounded `LocalVideoArtworkCache`.
- C04/C06/C07: Preserve the read-only SAF and playback lifecycle. `LibraryViewModel.checkpoint` serves existing resume state; real elapsed playback and persistent session deduplication must be independent of position changes, and archive state must survive folder forgetting. Do not infer rendered timestamp from an extractor request. Portable backups need authenticated format bounds, a separate password-derived key, allowlisted fields and transactional/recoverable restore.
