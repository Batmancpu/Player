# Round 3 execution ledger

[Directive](README.md) · 2026-12-18

## Integrated candidate

Product source [75e8268](https://github.com/Batmancpu/Player/commit/75e826851af3c77740b948c241ea6ba8e1af9c00). Subsequent changes through d2332b7 only collected evidence and updated documentation and temporary review tooling. The publishing commit removes that tooling and adds public release verification. No product code changed after the tested source.

| ID | State and evidence | Remaining limits |
|---|---|---|
| R3.0 | Implemented and tested. Four Android 15 profiles, synthetic route recording, real SAF portrait captures, matched baseline 066c872 and candidate route metrics. [Visual matrix](https://github.com/Batmancpu/Player/actions/runs/50298125248) | Emulator timing is noisy. No physical reference-width or thermal measurement. |
| R3.1 | Implemented and tested. Explicit restore states, monotonic diagnostic deadline, bounded report v4 and sanitized native trace parser. Android restoration and host privacy tests in [full gate](https://github.com/Batmancpu/Player/actions/runs/50298121859). | Historical crash has no matched native trace. |
| R3.2 | Implemented and tested. Retained scoped Search projection, stale selection protection and artwork revision keys. Search input, IME, scroll and navigation exercised in [visual matrix](https://github.com/Batmancpu/Player/actions/runs/50298125248). | Real user-library artwork coverage varies. |
| R3.3 | Implemented and tested. Independent dock and panel finishes, migration and accessibility fallbacks. Settings and rendered surfaces reviewed in [visual evidence](https://github.com/Batmancpu/Player/actions/runs/50298125248). | Physical GPU behavior remains unmeasured. |
| R3.4 | Implemented and tested. Shared lens geometry and foreground mask, bounded shader and fallback, committed navigation and cancellation. [Home dock](https://github.com/Batmancpu/Player/actions/runs/50298128586) and [compound dock](https://github.com/Batmancpu/Player/actions/runs/50298131925) passed. Reviewed crossing and rest; measured red-minus-blue +78 and -84 on opposite sides. | Handset feel and reference geometry remain unverified. |
| R3.5 | Implemented and tested. Shared anchored menus with route and focus restoration. Profile, detail menu and dismissal rendered in [navigation recording](https://github.com/Batmancpu/Player/actions/runs/50304243487). | Long-copy and physical touch appearance depend on device. |
| R3.6 | Implemented and tested. Shared edge contrast, optical info glyph, reading sheet and motion handling. Settings and menu journeys in [full Android](https://github.com/Batmancpu/Player/actions/runs/50298121859). | Physical accessibility service experience remains unverified. |
| R3.7 | Implemented and tested. Role-aware art, stable decoded handoff, crop and poster navigation. [Real SAF artwork inspection](https://github.com/Batmancpu/Player/actions/runs/50305166742) shows independent Home and Details portraits. [Full Android](https://github.com/Batmancpu/Player/actions/runs/50298121859) includes local art and return journeys. | The navigation video used placeholder art; full-resolution motion with real artwork and handset fidelity remain unverified. |
| R3.8 | Implemented and tested. Typed identity-bound local audience score, facts and episode rail with full list access. Episode and metadata tests in [full Android](https://github.com/Batmancpu/Player/actions/runs/50298121859). | Remote IMDb score rights and coverage were not established, so no unverified remote score is consumed. |
| R3.9 | Safe local preview path implemented and tested. Lease-checked ownership, muted first frame, release and fallback. [Offline playback](https://github.com/Batmancpu/Player/actions/runs/50298121859) passed. | Online autoplay remains outstanding and contained. External opening is explicit. No live online playback or historical crash resolution claimed. |
| R3.10 | [Ordinary](https://github.com/Batmancpu/Player/actions/runs/50298093010), [optimized](https://github.com/Batmancpu/Player/actions/runs/50298117643), [full Android and offline](https://github.com/Batmancpu/Player/actions/runs/50298121859), [visual](https://github.com/Batmancpu/Player/actions/runs/50298125248) passed. Benchmark APK 42,103,670 bytes. | Public signed release verified in [run 1348](https://github.com/Batmancpu/Player/actions/runs/50305789459). |

## Observed performance

Matched emulator comparison at 360 × 760 reported baseline p95 264.49 ms and candidate p95 276.17 ms, p99 312.10 ms and 330.50 ms. PSS after the run was 124,994 and 124,470 KiB respectively. These are emulator observations with instrumentation overhead and do not establish physical FPS. Investigate on hardware when available.

## Published release

Published [brrPlayer v0.1.1348](https://github.com/Batmancpu/Player/releases/tag/v0.1.1348) from 5458a91. [Release CI](https://github.com/Batmancpu/Player/actions/runs/50305789459) verified optimized ARM64, manifest, alignment, notices, permanent certificate and public APK download. SHA-256 4df9e845f8998f0971df86e114bff49a0132efe045ae9b2b150ca0e1b84ab763. Online autoplay remains contained and unverified; physical-phone fidelity and performance remain unverified.

- [Production APK](https://github.com/Batmancpu/Player/releases/download/v0.1.1348/brrPlayer-release-1348.apk) · 22,289,441 bytes.
- Publishing commit [5458a9149b6be5b24dd1e5ad19691bfba3dcee71](https://github.com/Batmancpu/Player/commit/5458a9149b6be5b24dd1e5ad19691bfba3dcee71), versionCode 1348, applicationId `com.mangoloads.player`, ARM64 only.
- [Signing job](https://github.com/Batmancpu/Player/actions/runs/50305789459/job/155179469716) verified certificate SHA-256 `4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf`.
- [Publication job](https://github.com/Batmancpu/Player/actions/runs/50305789459/job/155179652883) verified non-draft, non-prerelease tag target, one APK asset, anonymous download and byte equality.
- Recovery if needed preserves the existing tag and signing identity. Inspect the published asset before retrying. No scheduled monitor or temporary dispatcher remains.
