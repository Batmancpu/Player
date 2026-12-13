# Additional Batch E — verification checkpoints

Batch D [v0.1.756](ADDITIONAL_BATCH_D_CLOSEOUT.md) is delivered. Batch E is in progress, not a release candidate. [Authoritative scope](ADDITIONAL_PROGRAMME_C_I_SPEC.md#e--content-enrichment-and-playback-management).

## 2026-12-13 — Navigate the actual series card before sampling its episode row

Exact [ordinary CI 49074189713](https://github.com/Batmancpu/Player/actions/runs/49074189713) passed at `2a5e2d5078fb6f8078eb9d0f014a98988ddc6f6a`. Exact [Android 15 run 49074593837](https://github.com/Batmancpu/Player/actions/runs/49074593837) failed its one focused test. Opened the screenshot in digest-verified ZIP 16660220012, SHA-256 `54fb44877d25ff81256c81658505464e38c07bc4fafc87c76017912dbb548134`, job 150955798178. The screenshot is still on Home with the fixture's hero, not the Details episode row. This test did not exercise the episode fallback; do not claim a failure or pass of actual episode rendering yet.

Use the established Shows dock and exact owned title card, detect entry into Details, and scroll short distances to bring the episode row into view. Sample several pixels within the visible thumbnail rather than guessing a device density, and preserve the missing-image failure, actual read-only grant, accessible episode action, exact playback/transition and archived-scope assertions. New failure output distinguishes navigation, row visibility and sampled art. No application change, signing or release in this test-repair checkpoint. The local logo work remains unpushed.

## 2026-12-13 — Close E01 and start exact episode artwork fallback

Exact [ordinary CI 49073279901](https://github.com/Batmancpu/Player/actions/runs/49073279901) and [Android 15 run 49073665673](https://github.com/Batmancpu/Player/actions/runs/49073665673) passed at `4e786207e6ba14865f1f81f30fe03c009d4dec44`; job 150952915393, digest-verified artifact 16659521206, SHA-256 `f4534e613c32a127cfec2ed3778800f4754db1f29e8104be4b2e42906048df4e`. Four distinct tests passed without skips including designated, incomplete and restricted Commons credit and the existing partial refresh/role cases. [Provider boundaries](UPSTREAM_AND_PRIVACY.md#active-metadata-provider-boundaries-additional-e01) record retained provider access, constraints, credits and fallback; no new provider, live lookups, signing or release.

Start E02 with a concrete Details issue: a non-empty image that fails to load no longer blocks the matching local episode's still. Keep successful cached/network stills, use existing private read-only SAF thumbnail fallback for only the exact local episode, and reset the asynchronous state on tree, episode or revision changes. Playback still opens that local document and can use the resolved local frame for the transition. An owned synthetic Android journey makes Coil try a missing app-private image, checks the rendered red still and accessible row action from a genuinely selected folder, then verifies exact local playback and archived scope. Compile and Android screenshot review pending. E02's remaining artwork roles still need verification; no APK.

## 2026-12-13 — Require complete Commons portrait attribution

Exact [ordinary CI 49071837052](https://github.com/Batmancpu/Player/actions/runs/49071837052) and [Android 15 run 49072199654](https://github.com/Batmancpu/Player/actions/runs/49072199654) passed at `3bf9cc9aa4d417ce4f0598f224bce5f4dc7a1d0c`. Verified 25 distinct library tests with no failures or skips from job 150948352377, ZIP 16659185195, SHA-256 `541c75e51eaed4efbe81a43374ff05607ee792ff9da5c7e0ffc93cf8a6420d97`. Legacy artwork alone makes no provider request or saved change; an explicit cache ID makes one verified refresh while keeping the earlier poster. No signing or publication.

[CommonsMetadata](https://www.mediawiki.org/wiki/Extension:CommonsMetadata/en) specifies that a designated attribution replaces Artist plus Credit and documents file-specific reuse restrictions. Newly resolved portraits require an explicitly supported CC/public-domain license, no reported reuse restrictions, and complete bounded readable attribution when required. Incomplete or unsupported results do not supply a new portrait; names, roles, accepted cached data and source-page links stay intact. Synthetic Android tests cover custom and standard credit, unsupported licenses, explicit restrictions, malformed or missing/oversized required credit and public-domain handling. No live provider call or APK. Ordinary and focused Android verification pending.

## 2026-12-13 — Keep old artwork without inventing a public title identity

Exact [ordinary CI 49071248900](https://github.com/Batmancpu/Player/actions/runs/49071248900) passed at `9f5f138f99d11789e543de1ab34d131b220f29f2`, job 150945275896. The logs show the Kotlin unit-test compilation and the actual `:app:testDebugUnitTest` task succeeded, not a skipped task, together with offline native policy/source tests and Room schema checks. Individual XML was not published. No live TVmaze probe, Android run, unsigned APK, signing or release for this pacing checkpoint.

Automatic refresh no longer infers a public IMDb ID from an older row's poster/backdrop URL. Keep those older rows and display fields as-is until an explicit cached ID or the existing verified sidecar route can support refresh; the new seam defaults to the existing production fetch and enables owned synthetic verification. Tests check that an unrelated ID inside a legacy poster causes zero requests or writes, and that a directly saved valid ID still makes exactly one confirmed refresh while preserving the prior poster. No extra providers, data migration, permissions or APK. Exact ordinary and focused Android gates pending.

## 2026-12-13 — Verify Cast motion and pace TVmaze credit requests

[Exact push 49070170039](https://github.com/Batmancpu/Player/actions/runs/49070170039) and [Android 15 run 49070563581](https://github.com/Batmancpu/Player/actions/runs/49070563581) passed at `4e6164cc980d89207dd8e8529fb28c81cf30f022`. Verified XML 1/1, job 150943155394, ZIP 16657912876 (SHA-256 `7435da0b39185805a72efc47d77cd011cc8eae1df99527772f9e5ef69cf0a226`). Opened the final actor and returned roster PNGs and all 28 decoded recording frames through both directions. The text panes remain separate and the TVmaze source action stays legible. The recording has sparse, duplicate timestamps; it verifies drawn states, not timing precision or handset frame rate. No browser tap or live provider request.

[TVmaze's public API](https://www.tvmaze.com/api) describes its shared-IP request threshold and handling of HTTP 429. Serialize physical credit API requests within this app process with 650 ms minimum between starts, including the one already supported same-host lookup redirect. Existing credit cache, source link, per-title cooldown and public-ID restrictions remain. A 429 stops subsequent credit requests process-wide through its Retry-After window (seconds or HTTP date, with conservative fallback); never auto-retry or keep queued work sleeping through server cooldown. Suspended spacing does not block playback or main-thread input. No claims about other apps on the IP; no new request paths, credentials, uploads or costs. Authored five fake-clock JVM tests for spacing, slow responses, cooldown, cancellation and parsing. Exact compile/JVM CI pending; no APK.

## 2026-12-13 — Keep only the active Cast pane visible and accessible

Exact push [49069155609](https://github.com/Batmancpu/Player/actions/runs/49069155609) and focused Android 15 [49069499037](https://github.com/Batmancpu/Player/actions/runs/49069499037) passed at `3f23fe82e079e72027ebefc6f4477922bac3b124`. Job 150939751834 and digest-verified artifact 16657368781 show 1/1 real Cast test passed, including the explicit TVmaze source action and no false labeling for local, unknown or Wikidata credits. Opened early, settled and returned Android captures. The action is legible and accessible; no live browser or provider request was made.

The 1.60-second Android recording exposed one short frame with both text panes on entry and a similar reversal frame. This is visible despite the prior immediate exit specification when the sheet height changes. Explicitly allow drawing and exposing accessibility content only for the selected pane. Keep the incoming animation, existing sheet geometry and roster scroll ownership; do not replay a second pane's drawing. Run the same actual Cast test and inspect the new intermediate frames before accepting this visual change. No other player behavior, new provider or APK release.

## 2026-12-13 — Link only confirmed TVmaze credit attribution

Exact push [49068298064](https://github.com/Batmancpu/Player/actions/runs/49068298064) and focused Android 15 [49068640986](https://github.com/Batmancpu/Player/actions/runs/49068640986) passed at `a2543496f2da8c42fa5b0309feae9c3b1acb96cc`. All 24 distinct `OfflineLibraryAndroidTest` cases passed without skips, including wrong-scope preview rejection and the accented same-title ambiguity: one catalogue request, no detail fetch and no change to the saved match. Digest-verified artifact 16656787943, job 150937010025, SHA-256 `6828307ebaf78b1750eaf9eceb5f2cf7c8e1132ecbcb2c2be0d1bf8a8c55c695`. No release.

The [official TVmaze API](https://www.tvmaze.com/api) documents attribution by linking to TVmaze. Attribute only non-empty rows expressly recorded as TVmaze, and expose its fixed official source as a normal, named action on Details and the actor panel. Unknown, local and Wikidata credit rows are preserved without invented TVmaze provenance; existing Wikimedia source/photographer actions remain unchanged. The source opens only on an explicit tap, no URI extra or library identifier is sent, and this code adds no background provider requests, cache rewrite or permissions. The Android Cast fixture checks both absence of attribution for unconfirmed sources and actual enabled link semantics on the app pane without launching a browser. Review actual rendered evidence from exact CI; no runtime claim for this change yet.

## 2026-12-13 — Keep catalogue previews scoped and reject ambiguous matches

Exact push [49067372756](https://github.com/Batmancpu/Player/actions/runs/49067372756) and focused Android 15 [49067709608](https://github.com/Batmancpu/Player/actions/runs/49067709608) passed at `9131076a1151175efaaa7f289584689e00c36529`. All **23/23** distinct library tests passed in SHA-256-verified artifact 16656836448 (job 150934044036), including preserving existing generated and manual metadata byte-for-byte for missing, wrong-scope or internally conflicting details. Known movie/episode and Room/provider lifecycle regressions also passed. No signing or release.

Apply the official [Meta Preview Object](https://stremio.github.io/stremio-addon-sdk/api/responses/meta.html#meta-preview-object) identity requirements before displaying choices. Reject missing/incorrect scope, missing required IMDb ID, conflicting aliases and bad rows. Keep valid explicit options; the one-step lookup now declines ambiguous matching titles instead of saving the first result, without fetching details, and explains that saved details stay unchanged. Own the regression inputs (same-name accented remakes, malformed and wrong-scope rows). Ordinary and focused Android verification pending on this new source. No new service, credentials, data migration, private filename exposure or APK. Removes the spent dispatcher and replaces it with the same existing narrow Android verification pattern.

## Remaining E scope

| Requirement | Continuation |
|---|---|
| E01 Stable provider identity | Verified scoped identity and ambiguity, legacy identity, attributed credit and pacing; see the provider boundaries for constraints and optional exclusions. |
| E02 Artwork roles | In progress: exact local episode fallback in CI. Verify textless portrait/independent logo, alternative artwork, dimensions, and each role. |
| E03 Manual correction | Pending full journeys. Preserve manual locks and exact identity through refresh; no migration in the current checkpoint. |
| E04 Subtitle queue | Pending. No provider enabled here; legal credentials, limit and licensing constraints remain binding. |
| E05–E08 Playback scopes, watched, editions, seek | Pending. Preserve existing history, settings, local-only playback and user data. |

The last public signed APK is Batch D v0.1.756. Do not publish E until all approved E gates are met.
