# Upstream reuse and privacy boundaries

2026-12-06 — Playback allows an individually selected local subtitle document in addition to its library tree. Import copies the validated subtitle to private app storage, and an internal content provider exposes only that app-owned directory to its decoder. The explicit Download action opens an external subtitle website in the system browser. Player sends no media identity or data for that action.

2026-12-06 — The user confirmed folder selection must be the entire setup: title and series metadata/artwork resolve automatically without an account, API key, provider configuration or normal manual match step. Parsed titles go to keyless Cinemeta/MetaHub; confirmed IMDb series IDs go to TVmaze for cast/crew and paired person/character data; confirmed movie IMDb IDs go to Wikidata and appropriately licensed Wikimedia Commons images. Cache successful matches, retain source/attribution, and do not guess portraits from name-only image searches. The only remote payloads are public title/identity identifiers and image URLs. Media bytes, folder paths and subtitle contents stay local. A user-selected subtitle Download action opens a public provider in the system browser; brrPlayer does not submit media identity or fetch subtitles itself.

2026-12-01 — Title details first added a manual Cinemeta lookup. The December 3 user request superseded that interaction with automatic lookup for parsed catalogue titles. Cinemeta receives the title and media type; Coil loads matched images from MetaHub. Video bytes, subtitles, document IDs and folder paths stay on device. See the current provider contract above.

The December 1 decision limits networking to title lookup and artwork. The December 3 request authorizes automatic Cinemeta lookup for parsed catalogue titles. Cinemeta receives the title and media type. Coil loads matched images from MetaHub. Video, subtitles, document IDs and folder paths stay on device.

## Offline legacy-container fallback (2026-11-29)

The pinned, GPL-3.0 NextLib `media3ext` source also provides `FfmpegMediaSourceFactory` for AVI/ASF/FLV-style demuxing. brrPlayer may route explicitly classified legacy local MIME types through that factory, but it must pass the same SAF-only `ContentDataSource.Factory` used by the Media3 source path. This is not a network fallback: the generated FFmpeg build enables only `file` and `pipe`, and the app rejects arbitrary storage/providers. Normal supported containers remain on Media3. Broader software decoding can increase CPU, heat and battery use; format claims need fixture and actual-device evidence. Preserve GPL/FFmpeg/native notices and record the final APK size.

## Data rules

- Folder discovery and media reads stay within the one tree URI the user selected and its descendants. Persist only the read grant and document identity required to use that folder.
- Do not request broad storage/media permissions, enumerate outside the selected tree, modify original files, upload media/subtitles, or run a server/account/cloud library.
- `allowBackup=false`; app state is not transferred through app backup. No telemetry, ads, analytics, crash reporting or remote AI.
- Parse display titles/years/episodes from local filenames. Find optional art and subtitle sidecars locally with bounded, same-tree matching. Missing, unsupported or ambiguous art uses local placeholders; do not invent remote facts or ratings.
- If a title has no matching adjacent image, brrPlayer may decode one scaled frame from its video through the existing selected-tree read grant. The generated preview stays in a bounded app-private cache with opaque tree/document-derived names. It is never written back beside the media; folder switch/Forget deletes only the retired tree's generated preview entries.
- Release verification permits INTERNET for catalogue enrichment and checks for disabled backup, broad storage permissions and synthetic providers.

## Current cleanup batch — 2026-11-28

Historical source added TMDB clients, screens, settings, local credentials, artwork cache and two Room tables. Those integrations were disconnected from the manifest/network permission after D-039 but left dead source and private residue. Main commit `bd6b193` removes that source and generated resource/logo; Room v5 drops only `manual_tmdb_matches` and `cached_tmdb_metadata`, retaining every `indexed_media` row. Startup cleanup deletes only the old app-private settings ciphertext/AtomicFile sidecars, TMDB artwork cache directory and the exact metadata AndroidKeyStore alias, with a retryable completion marker and symlink escape protection. It must not delete source media, local artwork, playback checkpoints or unrelated app data. CI #294 (`46187829152`, `25e50ae`) passed 36/36 Android 15 tests, including both migration fixtures, cleanup safety tests and the exact checked-in Room v5 snapshot, plus JVM/debug, Room v1–v5 and offline privacy gates. These are synthetic emulator results; actual handset private-data cleanup and Reno10 behavior have not been measured.

## Reviewed reusable components

- **AndroidX Media3 (Apache-2.0):** local playback from SAF content URIs, supported track enumeration and standard Android decoder integration. Preserve the no-network `DataSource` boundary and report unsupported device formats honestly; do not claim every container/codec works.
- **NextLib `media3ext` 1.11.1-0.19.0 (GPL-3.0-only):** pinned from upstream tag commit `539411ccb4740251252a2cc8896c6579d0c43c3d` as renderer/extractor support for Media3, not as a replacement app. `DecoderManager` prefers platform MediaCodec before FFmpeg/dav1d fallback. The generated decoder allowlist covers common modern/audio codecs plus MPEG-1/2/4, Microsoft MPEG-4, VC-1/WMV, MJPEG, H.263/FLV, Cinepak and DV; unsupported profiles still depend on the device/engine. A synthetic Xvid AVI test forces software decode from a local content URI. CI exposed an upstream renderer-map omission for the native extractor's `video/mp4v-es` format; Gradle adds the exact `video/mp4v-es` → `mpeg4` mapping to the content-addressed build copy, and CI verifies it. The submodule checkout remains unchanged. Its subtitle extractor adds ASS/SSA and supported embedded bitmap tracks; standard text formats remain on Media3. The video and sidecar subtitle sources share a `ContentDataSource.Factory`; the app excludes NextLib's separate `mediainfo` module. Gradle builds a generated copy of the pinned source with FFmpeg 9.0.3, network protocols disabled, `file`/`pipe` only, and the unused mbedTLS dependency removed. No NextLib metadata network source is built into the app. The source build carries seven libass/font notices; brrPlayer also packages the FFmpeg LGPL and dav1d BSD texts. `scripts/verify_native_license_assets.py` checks all license assets in release-like and signed APKs. CI #335 reported a 71,148,087-byte all-ABI benchmark APK; the pending D-046 packaging change restricts Release to arm64 and the profiling target to arm64+x86_64. New CI will report actual ABI payload sizes. Software-decoding heat/battery still require CPH2531 measurement.
- **Coil Compose (Apache-2.0):** decodes local images and uses its OkHttp network module for matched artwork.
- **brrMusic (GPL-3.0):** user-authorized reference for the Liquid Glass renderer integration and generic dock collapse/expand motion only. Pinned source and notices are recorded in `GLASS_ENGINE_REVIEW.md`; no music screens or controls are reused.
- **Kyant0/backdrop and adapted floating dock components:** pinned versions and Apache/MIT/GPL notices are recorded in `THIRD_PARTY_NOTICES.md` and the Glass review.
- **brrrBoard:** broad icon identity inspiration only; no keyboard source, artwork or UI is copied.

Review dependency licences, permissions, update activity and APK/thermal costs before adding a library. Do not copy whole upstream applications or import unreviewed source. Apple documentation is design guidance only; no proprietary Apple source, fonts, icons or assets are bundled.

## Historical provider work (superseded)

Earlier experiments researched and implemented optional TMDB search, cached artwork, encrypted consent/credentials and attribution. TMDB credentials are not part of the current product and must not be requested or bundled. The keyless Wikidata/Commons approach was initially deferred under D-039, then specifically authorized for confirmed movie credits on 2026-12-04; TVmaze was likewise authorized for confirmed series credits. Retained v1–v4 Room snapshots and 1→2→3→4 migration code exist solely so the v5 migration can safely upgrade installed databases; obsolete provider tables are removed in v5. Earlier official TMDB authentication/FAQ links are research history, not permission for TMDB credential integration.

## Device evidence

CI emulator results establish compilation, synthetic SAF behavior and automated UI coverage only. They do not establish actual OPPO Reno10 frame timing, visual Glass quality, video codec breadth, battery drain, temperature or acceptance. Follow the actual handset checklist and measured protocol; do not claim device results without evidence from CPH2531.

## CI signing and credential handling

Both source-checkout jobs use `actions/checkout@v6` with `persist-credentials: false`. The source verification job has `contents: read`, receives no signing secrets, and never writes them to `GITHUB_ENV`. The isolated signing job does not check out source or run Gradle; only its signing shell step receives the existing JKS/password values, verifies the exact JKS digest, signs the already-verified unsigned APK, and confirms the permanent certificate fingerprint. The publication job alone receives `contents: write`, and only for `gh release create`. Static tests enforce these boundaries. End-to-end release verification is pending the release-triggered CI run.

Source: [actions/checkout v6 credential persistence](https://github.com/actions/checkout/blob/v6/README.md#persist-credentials); Android [zipalign](https://developer.android.com/tools/zipalign) and [apksigner](https://developer.android.com/tools/apksigner) documentation.



## 2026-12-04 · Keyless series credits

The user explicitly authorized TVmaze for automatic cast, crew and portraits. The app sends only the confirmed public IMDb series ID to the lookup endpoint, then queries public show cast/crew IDs. The portrait request goes to the documented static TVmaze image host. TVmaze metadata is CC BY-SA. Credit the source on the detail page and preserve the license for redistributed metadata. Portraits are linked provider media. Folder paths, video files, subtitles, audio facts and profile photos stay local. Cinemeta/MetaHub remain responsible for artwork and movie identification. Movie credits use verified names where available. Setup consists of selecting a folder.

[TVmaze API and licensing](https://www.tvmaze.com/api#licensing)

## 2026-12-04 · Keyless movie credit portraits

Movie details request a film claim from Wikidata using the confirmed public IMDb ID. A unique exact claim is required. Actor and crew lookups use the film's exact Wikidata person IDs. A batched Wikimedia Commons image-info request obtains smaller portraits plus individual attribution details. Commons can serve thumbnails from either `upload.wikimedia.org` or `thumb.wikimedia.org`. The app accepts only HTTPS thumbnails from those hosts and drops referral query parameters before image loading. Accept recognized permissive licenses and public domain images. Display credit text and link to the source file in Cast & Crew. Requests use only public IDs or Commons filenames, and the app retains Cinemeta names when additional credits are unavailable. Lookup is automatic when opening a matched movie, with cached results and an attempt cooldown.

[Wikidata data access](https://www.wikidata.org/wiki/Help:Linked_Data_Interface) · [Commons image information](https://www.mediawiki.org/wiki/API:Imageinfo)


## 2026-12-11 — playback diagnostics and future source boundary
Additional B Video menu reports render path, texture/patch readiness, MIME/transfer and NextLib decoder locally only, with no media identifiers or telemetry. Preserve SAF-only local source factory and HDR/software direct safeguards. Future authorized direct trailers require source authorization and a separate backend; official platform embeds must retain mandated controls, attribution and unobscured surface; no extraction or new network permission in B. Owner screenshots remain private. See ADDITIONAL_BATCH_B_CLOSEOUT.md.


### 2026-12-11 — Owner consolidated post-B programme (documentation only)
Read [authoritative C–I programme](/docs/ADDITIONAL_PROGRAMME_C_I.md), [detailed specification](/docs/ADDITIONAL_PROGRAMME_C_I_SPEC.md) and [visual contract](/docs/ADDITIONAL_PROGRAMME_VISUAL_CONTRACT.md). Batch B signed v0.1.534 delivered; C technical foundation next on explicit authorization, D visual restoration, E content/playback management, F authorized cinematic trailers, G episode intelligence, H adaptive playback/efficiency, I Replay and final acceptance. Earlier C trailer-only plan superseded; retain original historical records. All scopes planned, not implemented. Read-only default, optional deletion only after confirmed design and explicit separate write grant, E authorized provider/subtitle integration subject to terms and rate limits, F authorized direct trailer sources separate from local offline decoder, G approved segment metadata. No media upload or telemetry; encrypted history local. No runtime code or workflow changes in this documentation checkpoint.


### Explicit media volume adjustment (C05)
The normal MODIFY_AUDIO_SETTINGS permission is limited in application code to a foreground playback gesture that changes Android STREAM_MUSIC. There is no recording, background adjustment, notification-policy access, safe-volume override, or playback gain change. Android still controls focus, routing, and volume restrictions. Release permission verifier continues to reject unrelated capabilities.
