# Additional Batch C — verification and release handoff

This handoff covers the technical foundation only. The permanently signed release is pending verification on its publication run; no tag or APK is asserted here. Application ID remains `com.mangoloads.player`. Batch D design work and physical-device results are separate.

## Integrated verification

- Source `44fbeb029f1840c4d6d1beaa7b37417aa35fa38c`, [push CI 49032519088](https://github.com/Batmancpu/Player/actions/runs/49032519088), and [integrated Android CI 49032943988](https://github.com/Batmancpu/Player/actions/runs/49032943988). Exact-digest XML: shard 0 artifact 16641773646, shard 1 16641568790, shard 2 16642335617, isolated Home 16642250739, isolated offline playback 16641524803. 132 Android tests passed; no failures or skips. Shard 0 launched the minified Android 15 build and verified the 41,314,229-byte release-like benchmark APK's two ABIs, 16 KiB alignment, manifest, and notices. The private production-shape optimised ARM64 gate [49029850600](https://github.com/Batmancpu/Player/actions/runs/49029850600) passed R8, manifest, licenses and alignment, without publishing or uploading its APK.
- Actual emulator images separately verified: the two clipped optical-test panels preserve upper stripes and the lower right is softened while the foreground marker stays sharp; encrypted-restore review starts unselected with Apply disabled, the three independent opt-ins enable Apply, and confirmation remains readable. The read-only resume frame and seek/reopen and cached-unavailable-root journeys are scope-specific, not general fidelity claims.

## Scope, durable evidence, and limits

| Requirement | Verified scope | Explicit limits / next ownership |
|---|---|---|
| C01 | Private on-demand Settings/player clipboard. Actual renderer choice, submitted GL sample, bounded typed render/scan state, cache size estimates, device/Media3 facts, sensitive preview, no media IDs. | Not continuous profiling. Inactive dock/hero geometry is not inferred, cache hit/miss and actual UI FPS are not measured. D/H add their phase-specific visual/performance diagnostics. |
| C02 | Selected read-only SAF and Room v7 incremental snapshot; quiet restore, foreground refresh, stable unchanged rows and cached-library retention when the synthetic root disappears. | Only available safe revisions are used; a failed/partial provider listing never authorizes deletion. |
| C03 | Bounded, revision-aware generated metadata and artwork caches. Scoped count/size and independent clear controls preserve archive/manual state. | Estimates exclude storage overhead; future provider data belongs to its own approved batch. |
| C04 | Actual SDR decoder timestamp and colour for an edition-bound nearby checkpoint frame; rendered Continue Watching, seek, Back, reopen and missing-media fallback. | Not raw exact-frame readback or forced OS process-death evidence. HDR/protected/unsupported paths retain safe artwork fallback. |
| C05 | Real Android system-media steps and readback, left-side brightness isolation, and injected Android volume key on the same stream. | OPPO hardware-key behaviour and the opposite-side interactive elastic sliders remain separate. No gain, safe-volume or brightness policy bypass. |
| C06 | Independent authenticated app-private history. Real played time and completion/seek policy, verified episode identity, first/last indexed observations, retained archive after indexed folder removal. | No synthetic historical events, chapters not available before the approved G integration, and Replay itself is I. |
| C07 | Authenticated bounded SAF transfer, read-only preview, independently selected captions/Glass/public match suggestions, recoverable merge and selected-folder safety. | User-matched suggestions stay unbound until confirmed. New D appearance presets and I history management remain separate. No signed upgrade install claim. |
| C08 | Excluded; media grant remains read-only. | No destructive action or separate write grant. |

Physical OPPO performance, colour/thermal measurements and handset acceptance remain unverified, not implied by the SDK 35 emulator. See [the full evidence history](BATCH_C_MATRIX.md). Remove the completed temporary dispatcher, preserve exactly the tested product source, and verify public APK bytes, signer, version and Git tag before announcing the release.
