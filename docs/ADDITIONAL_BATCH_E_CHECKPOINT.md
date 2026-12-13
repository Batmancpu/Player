# Additional Batch E — verification checkpoints

Batch D [v0.1.756](ADDITIONAL_BATCH_D_CLOSEOUT.md) is delivered. Batch E is in progress, not a release candidate. [Authoritative scope](ADDITIONAL_PROGRAMME_C_I_SPEC.md#e--content-enrichment-and-playback-management).

## 2026-12-13 — Keep catalogue previews scoped and reject ambiguous matches

Exact push [49067372756](https://github.com/Batmancpu/Player/actions/runs/49067372756) and focused Android 15 [49067709608](https://github.com/Batmancpu/Player/actions/runs/49067709608) passed at `9131076a1151175efaaa7f289584689e00c36529`. All **23/23** distinct library tests passed in SHA-256-verified artifact 16656836448 (job 150934044036), including preserving existing generated and manual metadata byte-for-byte for missing, wrong-scope or internally conflicting details. Known movie/episode and Room/provider lifecycle regressions also passed. No signing or release.

Apply the official [Meta Preview Object](https://stremio.github.io/stremio-addon-sdk/api/responses/meta.html#meta-preview-object) identity requirements before displaying choices. Reject missing/incorrect scope, missing required IMDb ID, conflicting aliases and bad rows. Keep valid explicit options; the one-step lookup now declines ambiguous matching titles instead of saving the first result, without fetching details, and explains that saved details stay unchanged. Own the regression inputs (same-name accented remakes, malformed and wrong-scope rows). Ordinary and focused Android verification pending on this new source. No new service, credentials, data migration, private filename exposure or APK. Removes the spent dispatcher and replaces it with the same existing narrow Android verification pattern.

## Remaining E scope

| Requirement | Continuation |
|---|---|
| E01 Stable provider identity | Detail validation verified; this preview and ambiguity change pending. Verify provenance, bounded pacing and approved-provider constraints separately. |
| E02 Artwork roles | Pending. Preserve local artwork preference and independently verify portrait, backdrop, logo and episode roles. |
| E03 Manual correction | Pending full journeys. Preserve manual locks and exact identity through refresh; no migration in the current checkpoint. |
| E04 Subtitle queue | Pending. No provider enabled here; legal credentials, limit and licensing constraints remain binding. |
| E05–E08 Playback scopes, watched, editions, seek | Pending. Preserve existing history, settings, local-only playback and user data. |

The last public signed APK is Batch D v0.1.756. Do not publish E until all approved E gates are met.
