# brrPlayer · Round 2 after the 1211 phone recording

16 December 2026 · Batmancpu/Player · main · Implementation directive for the next authorized work session. This commit is documentation only. The 1211 APK is unchanged.

**Owner verdict — visual acceptance reopened.** The app improved structure, recovery, roster presentation and grouped settings. The phone still exposes a reported native crash after preview startup, an inset player, a fixed dark Home toolbar, an almost opaque detached menu, thin navigation glyphs and an unconvincing touch lens. A compact Home activation has no dedicated expansion behavior. The next pass must change what is rendered and what happens on contact.

## Copy into the implementation chat

> GO — Implement K0–K7 on Batmancpu/Player main. Read AGENTS.md and https://github.com/Batmancpu/Player/blob/main/docs/phone-parity/round-2/README.md and all six chapters completely. Reconcile live main and any active work first. Follow the 1211 correction plan through implementation, measured visual review, regression checks, repair and one verified permanently signed ARM64 Obtainium release. Keep the native cause open unless proven. Preserve local playback, data, permissions, identity and signing. Inspect actual rendered motion and record R01–R26 evidence. Monitor each Actions run to completion and fix failures. Do not return another plan or pause between checkpoints. Report real external limits separately.

**K0 audit update** — Read the [1211 rendering and test findings](06-VERIFICATION.md#k0-follow-up-audit-of-1211-tests-and-rendering) before K1. Both the local image geometry and the separate web viewport need inspection.

## Order of work

| Stage | Required reading and change | Completion evidence |
|---|---|---|
| K0 | [01 · Recordings and differences](01-RECORDINGS.md) and [06 · Verification](06-VERIFICATION.md). Inventory real HEAD, current runs, settings and reproducible failures. | Baseline and fixture ledger before product edits. |
| K1 | [02 · Native crash and preview](02-CRASH-AND-PREVIEW.md). Remove the automatic inset WebView from both routes, preserve a safe trailer action, prove local cinematic motion, improve records. | R02–R06 and explicit statement of unresolved cause. |
| K2 | [03 · Home](03-HOME.md). Implement activation reducer, route ownership, true top and full refresh transaction. | R01 and R08–R14 with actual update of same-URI artwork. |
| K3 | [03 · Header](03-HOME.md#header-geometry). Remove pinned paint, match scroll-linked retreat and soft edge. | R07–R08 at sampled distances and reverse. |
| K4 | [04 · Dock](04-DOCK.md). Change production icon paths, bar and lens geometry, material, gesture paths, appearance preset and split/rejoin. | R15–R19 with recorded holds and split-color foreground plus Home reruns. |
| K5 | [05 · Profile and settings](05-PROFILE-AND-DETAILS.md). Replace detached dropdown, unify menu handoff, implement live sheet-header blur and reversible presentation. | R20–R22 including recovery shortcut and interrupted gestures. |
| K6 | [05 · Catalogue and details](05-PROFILE-AND-DETAILS.md#follow-through-outside-the-menu). Fix asset hierarchy, transitions, auxiliary routes, accessibility and metadata. | R23–R26 and relevant first-round coverage. |
| K7 | [06 · Verification and release](06-VERIFICATION.md). Review actual outputs, fix defects and recheck integrated optimized build. | Complete evidence ledger and one signed production release after authorization and gates. |

## Authority and continuity

Read [repository guidance](../../../AGENTS.md), [handoff](../../WORK_HANDOFF.md), [first-round chapters](../README.md) and [release ledger](../IMPLEMENTATION_LEDGER.md). The J0–J7 release is historical. Old resume instructions to rerun 1169 or complete 1211 are obsolete. Production baseline 83e48c76f23f434f8ed55d3e9de5d43115040b95, release record afb29b86b03c03ea67f79ca039e96e9ac313c41e. Inspect later commits before editing. Use one writer on main. Never overwrite a concurrent implementation or publish a duplicate package.

Round 2 controls conflicting behavior. Keep existing safeguards, test coverage, app identity, offline-only features, single selected read-only tree, accessibility, user settings, original licensed assets, metadata permission boundaries and permanent signing. No service features or iPad desktop chrome. The local player itself is regression scope. A full player redesign remains a separate future project.

### Decisions to make clear in the implementation report

- Removing automatic embedded YouTube sacrifices automatic motion on YouTube-only titles under the current sources. Preserve the requested full-size muted effect where the app can actually render video. No tiny player fallback. No claim of a native cure based on containment.
- Count expansion and return to top as separate steps. At an already expanded top a deliberate Home double activation triggers exactly one refresh. Full refresh includes selected-folder reconciliation, posters, backgrounds, logos and metadata with existing permissions. Never delete personal state to refresh.
- Apple motion observations are estimates from sampled video. Independent tuning values are explicit starting targets. An implementation without reviewer-inspected frames and motion is incomplete. Keep owner recordings and diagnostics private. Use only sanitized engineering deductions and original synthetic media in the repository.
