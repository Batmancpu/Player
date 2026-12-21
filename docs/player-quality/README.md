# Player quality programme | 21 December 2026

**Planned only. Wait for an explicit Player quality GO.** This is the current owner direction. It supersedes instructions to resume Glass Experience B5 publication, B6, B7 or Mango development. Keep existing code, tests, pins and history. No standalone B5 release. Carry the unshipped changes through the new baseline checks. Water optimization remains independent.

## Read and execute

1. Read [repository guidance](../../AGENTS.md), its context list and the pause at the end of [Glass STATUS](../phone-parity/glass-experience/STATUS.md). Follow this programme where old work orders conflict. Recheck the live branches and active work.
2. Read [the shared contract](WATER.md) and [Water's copy](https://github.com/Batmancpu/Water/blob/main/docs/PLAYER_INTEGRATION.md). Only the Player preparation column is active on a quality GO. No Water checkout is required to build or test Player.
3. Execute [foundation and ratings](01-RATINGS.md), [catalogue and previews](02-CONTENT.md), [playback and library](03-PLAYBACK.md) in order. Apply [verification](04-VERIFY.md) starting at Q0. Update [the ledger](STATUS.md) throughout.
4. Each numbered item is a separately verifiable step. Locate files by exact basename under app/src/main/java/com/mangoloads/player, mirror their package in test or androidTest. Names labelled new are proposed. Reuse equivalent code found at a newer head. Mark already-working behavior proven only with a passing behavioral test and evidence. Keep commits small and independently buildable. Group related steps for review. Never push a deliberately failing test.
5. Q0 through Q5 form **one delivery batch**. On the explicit GO below, publish one signed production release only after all mandatory checks. No release per step. Keep running independent steps if one is blocked. Record a reproducible blocker, do not silently waive it. No implementation, workflow dispatch or release from this planning commit.

## What changes for the owner

| Priority | Experience | Technical decision |
|---|---|---|
| First | A saved film or show has its rating offline when reopened | One local index per import, small keyed reads, no recurring prompt |
| First | Right title, poster, transparent logo, hero and episode with no spoiler or wrong edition | Proven identity, deterministic role selection, verified cache, last good image until replacement |
| First | Home and Details preview smoothly or keep a usable poster | One preview owner, local first, explicit online consent, independent real playback |
| First | Repeated seeks, resume, audio and captions work reliably | Test existing policies before repairing individual failures |
| Next | Find a title quickly, keep place, continue the correct episode, recover from storage loss | Stable IDs and private durable state, safe repair paths |
| Throughout | Detect stutter, crashes, leaks, unexpected network or repeated work | Synthetic automated journeys, process deaths, fault injection, timed trials and bounded soak |
| Later | Water supplies the full interaction system | No parallel recreation of glass, animation, controls or scrolling in Player |

Apple TV is the reference for useful information and continuity. Preserve local ownership. No streaming service, accounts, cloud recommendations, tracking, new provider, downloaded movie, paid key, new permission, source-file writes, invented rating, or aesthetic rebuild. Do not revive historical excluded features.

## Starting evidence

Inspected Player 456483baeb0bad560a0de7b5eddf7fe1da0b7a6e, last code 040e2f876151de70cc3ef1be7e586c971696665b, Water da623a0fc95e80f5a6fac2386bbb9d8e991df8b3. B4 v0.1.1861 is the last published checkpoint in the pause record. B5 includes facts, artwork validation, edition labels, preview consent and a poster footer correction. B6 drafts are outside scope. Do not cherry-pick them. Check newer commits before adopting these observations.

## Copy to start the later worker

> GO — Player quality only. Read Batmancpu/Player main AGENTS.md, docs/player-quality/README.md and every linked programme file. Implement Q0–Q5 through verification and one permanently signed ARM64 release using the existing gates. Maintain STATUS, fix failures, use fast-forward main only. Keep Mango frozen and Water read-only. No visual engine work or integration. Report evidence, APK and pending real-device checks. Continue through routine decisions.
