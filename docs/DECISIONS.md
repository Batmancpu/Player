# Architecture and product decisions

2026-12-06 — Subtitle import uses one individually selected local document and app-private storage. The explicit Download action opens the provider in the system browser, with the title and media path kept local. No subtitle service credentials are required by brrPlayer.

2026-12-01 — Title details now offer an explicit Cinemeta lookup. The parsed title and media type enter search. Matched listings add a synopsis, genres, poster and backdrop. Local artwork takes priority and playback remains local. The featured hero is taller and uses the existing Glass material on Details. This supersedes D-039 for title lookup and artwork only. All 71 Python contracts passed. Next verify the Android build and the OPPO handset experience.

Statuses: Accepted, Proposed, Open, Rejected. Change decisions only with evidence and a development-log entry.

## Accepted

### D-001 — Keep AfuseKt release repository untouched
Batmancpu/InfuseKt-release is a release-only fork. New source lives in Batmancpu/Player. The release fork contains no application source.

### D-002 — One selected local folder
One SAF folder tree is the only source. Recursive scanning is limited to its descendants.

### D-003 — No backend or media upload
No Player server, proxy, account, streaming, cloud integration or video upload. Metadata and artwork come from the device and the selected SAF tree. D-039 rejects remote metadata and requires no production network permission.

### D-004 — Offline-first library
Persist indexed files, matches, metadata and artwork locally. Previously indexed content remains browsable offline.

### D-005 — Apple-inspired, content-first visual language
Apple TV cinematic media presentation; iOS 27-inspired Liquid Glass for functional controls only. Do not apply Glass indiscriminately to posters.

### D-006 — Do not transplant FC Zenith's Glass implementation wholesale (superseded by D-038)
Historical decision. Its application-specific code required adaptation; the later explicit user instruction authorizes the selected brrMusic Glass renderer and generic collapse behavior, integrated as brrPlayer components with provenance and license compliance.

### D-007 — Haze 2.1.0 was the first Glass proof-of-concept candidate (superseded by D-038)
Historical experiment; Haze is not an app dependency after the brrMusic renderer integration.

### D-008 — No custom native UI/rendering path in v1
Do not add custom C/C++, NDK, JNI, native shader libraries, experimental native window-backdrop or custom RenderEffect rendering for the UI. The user's CurrentLens history includes an OPPO CPH2531 Android 15 native SIGSEGV, although the exact root cause is unverified. This decision does not automatically prohibit a third-party native media decoder; that requires the separate playback-engine and licensing review in O-006.

### D-009 — Native Android, not KMP, for v1
Prefer one Android app module using Kotlin and Jetpack Compose. Reuse libraries and patterns, not unnecessary multiplatform complexity.

### D-010 — Playback deferred (original decision; superseded by D-017)
At the original project definition, the first release was a catalogue/scraper rather than a player. On 2026-11-14 the user explicitly expanded the product scope to include local playback, audio/subtitle track selection, on-demand external subtitle retrieval and subtitle-delay controls. D-017 is now authoritative; this entry is retained only to explain the historical roadmap.

### D-011 — Small commits and main-only workflow
One main branch, focused commits, CI gate after meaningful changes, corrective commits for failures, durable records.

### D-012 — CI is not device validation
CI build/test success and OPPO handset validation must be reported separately.

## Open decisions
- **O-001 TMDB credential UX — rejected by D-039:** no credential or remote metadata feature is permitted under the current product decision. Do not ask for credentials or wire a provider.
- **O-002 Local provider support:** initially support Android external-storage DocumentsProvider; add OPPO/OEM authorities only after testing; unknown providers default-deny.
- **O-003 SDK floor:** choose minSdk/targetSdk after the project skeleton and SAF capability check; do not inherit Flux's values blindly.
- **O-004 Brand/package/signing:** Player is temporary. Do not change package identity or signing after release without a migration plan.
- **O-005 Glass engine:** resolved by D-038. Integrate the inspected brrMusic renderer; OPPO performance and visual acceptance remain open device checks.
- **O-006 Playback engine:** implementation candidate resolved by D-042: retain Media3 as the player/UI/hardware-first base and add pinned NextLib software decoders and native subtitle renderers behind Media3 factories. Still open: synthetic codec/surface/subtitle results, measured signed APK size, actual CPH2531 codec/thermal behavior, and whether the extra binary footprint is acceptable. Never promise universal codec support.
- **O-007 Subtitle search/download provider — deferred:** only embedded tracks and local sidecar subtitles are in current scope. No external subtitle request can be added while the app remains network-free; a future change would require a new explicit user decision and privacy/license review.

## Rejected
- Implementing inside the release-only InfuseKt-release repository.
- Custom cloud/media server or proxy.
- Uploading media files/content to TMDB or another provider.
- MANAGE_EXTERNAL_STORAGE when one SAF tree grant is sufficient.
- Glass on every poster/list item.
- Starting with NDK/native rendering.
- Treating green CI as proof of device stability.
- Giant mixed-purpose commits or continuing while main is failing.

### D-013 — Do not bundle Apple SF Symbols glyph artwork in Android
**Status:** Accepted  
**Decision:** Do not ship SF Symbols glyph assets in the Android APK unless explicit licensing permission for this use is established. Use a coherent permissively licensed or original vector icon family, tuned for Apple-like optical sizing, stroke, spacing and motion.  
**Reason:** FC Zenith's icon library code is MIT, but its own README states the glyph artwork remains Apple-owned and directs users to Apple's SF Symbols license, which restricts use to Apple platforms. Design inspiration does not grant glyph redistribution rights.


### D-014 — Use selected Lucide vectors for Player's initial symbol system
**Status:** Accepted  
**Decision:** Use a small set of adapted Lucide outline vector assets behind a single PlayerGlyph registry. Preserve the upstream ISC/MIT license text. Add new icons only when product screens need them.  
**Reason:** Lucide is a consistent, permissively licensed line-icon family; selective vectors reduce the asset footprint and avoid bundling the full library or Apple-owned SF glyph artwork.


### D-015 — Haze source-backed rendering (historical; superseded by D-038)
The previous Haze experiment was source-backed and did not use Android 17 native window backdrop. Haze was removed when the user directed reuse of brrMusic Glass. The platform-native backdrop remains out of scope.

 
### D-016 — First Glass screen was a source-backed Haze laboratory (historical; superseded by D-038)
The lab is now intended to exercise the same brrMusic-backed renderer and dock as the library using generated local artwork only.

### D-017 — Local playback and subtitle controls are approved product scope
**Status:** Accepted (user instruction, 2026-11-14); online subtitle search/download clauses superseded by D-039.
**Decision:** Tapping a movie or episode in the catalogue opens a built-in player for the local media document. Aim for broad practical format compatibility, but never promise literal “every format”: container support, codecs, decoder availability and hardware capability all matter. Include basic playback, embedded audio/subtitle track selection, same-tree or explicitly chosen local external subtitle loading, and adjustable subtitle delay. Never modify source media. The player UI must remain minimal and uncluttered. Audio/subtitle sheets and delay controls may use restrained iOS-inspired Liquid Glass after the functional player is stable.
**Boundaries:** No media upload, remote playback, streaming service, server, account system or transmission of local file identifiers/content. Online subtitle search/download and any provider request are out of scope under D-039.
**Reason:** The user explicitly expanded the original catalogue-only scope. This entry supersedes D-010 and the earlier playback-deferred roadmap.

### D-018 — Functional catalogue precedes production Glass integration
**Status:** Historical sequencing decision; production implementation superseded by D-038/D-039.
**Decision:** Build a stable local catalogue and player before applying Liquid Glass. This sequencing remains valid; the original standalone Glass Lab was a fake navigation demo and is no longer part of the product flow. Keep the functional brrMusic-derived dock on the real library and player, with crisp content and readable effects-off fallback. Current metadata/artwork policy is local-only under D-039.
**Reason:** The user prioritised a useful working product over visual experiments. Later production work integrated the selected Glass renderer; the laboratory mock no longer represents or validates that experience.


**Implementation status (2026-11-21):** The functional navigation baseline and player speed control passed CI #203. Following the user’s direction to continue toward the full app, the shared Haze dock is now integrated as the first bounded production Glass surface; library Manage has a persistent off switch and solid fallback, and disabled mode detaches the source. This does not mark the broader Glass phase accepted; CI #205 caught a missing Compose semantics import and was corrected; rerun and Reno10 frame/thermal measurements are pending.

### D-019 — Stable self-managed Android release signing
**Status:** Accepted  
**Decision:** Use one long-lived RSA 2048 Android release keystore with a validity of 10,000 days and alias player-release. Generate it locally on the user's Android device; keep a separate offline backup. Never commit the private keystore or passwords. Store the base64 keystore and passwords only in GitHub Actions repository secrets. CI signs a release APK with the same key on every main-branch build and verifies its certificate; debug APKs are labelled CI-only. Use the monotonically increasing GitHub Actions run number as versionCode.  
**Historical identity constraint (superseded by D-038):** Keep applicationId=com.batmancpu.player unchanged after the first signed install. The visible app label/brand can be renamed without changing application identity.
**Reason:** Android checks the signing certificate when installing an update; the stable certificate and a higher versionCode avoid the repeated uninstall/reinstall cycle.
### D-020 — Pre-release signing key reset explicitly approved by user (2026-11-14)
**Status:** Accepted. The user directly requested a completely NEW signing key because no signed Player release existed. This supersedes D-019's previously generated key identity and all older “never rotate” directions that referred to that old key. The new key was generated and validated in the current ChatGPT session, and private files were delivered through that conversation only. Current certificate SHA-256: `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`; alias `player-release`; JKS/RSA-3072. The repo CI certificate verification and `docs/ANDROID_SIGNING.md` now use this public fingerprint. No secret/password/Base64 was committed. DO NOT regenerate again after the first signed APK installation, because update continuity then matters.

### D-021 — Original premium design with verified OPPO frame deadlines (2026-11-14)
**Accepted:** Apple public Liquid Glass HIG is design inspiration for **original** Compose UI, not a licence for proprietary Apple code, SF icons, fonts or assets. Functional floating chrome only; crisp poster/video content. Existing Haze 2.1.0 source-backed prototype can be promoted after on-handset checks. Target 60-Hz (~16.67ms) frame smoothness on Reno10 5G CPH2531/Mali-G68 MC4, 120 Hz as stretch, never guarantee without Macrobenchmark/Perfetto evidence. `docs/DESIGN_SYSTEM_AND_PERFORMANCE.md` is binding.

### D-022 — Research public GitHub upstream and reuse licensed libraries safely (2026-11-14)
**Accepted:** Codex may browse official docs and GitHub when enabled. Prefer pinned maintained libraries to blind copy; audit licence/NOTICE, source provenance, transitive permissions/network, security, thermal and APK impacts. Do not copy unlicensed material; retain attribution and document exact adapted code. `docs/UPSTREAM_AND_PRIVACY.md` is binding and preserves the one-local-SAF-tree/no-telemetry rule.

### D-023 — Per-change AGENTS context, Codex short-lived PR exception (2026-11-14)
**Accepted:** Every code/test/docs/config/dependency/workflow change, no matter its size, must add/refresh a dated concise `AGENTS.md` Recent agent changes entry, with full description in `DEVELOPMENT_LOG.md`. Main remains one release branch; Codex Cloud may create short-lived isolated task PRs for safe test/review but not long-lived branches or force pushes.


### D-024 — Main-only development and merged-branch cleanup (2026-11-14)
**Accepted by latest user instruction:** work directly on main in small tested commits; do not create task branches/PRs. Maximum one additional backup branch only if genuinely needed, not routine task isolation. This supersedes D-023’s task-PR exception while retaining mandatory AGENTS/development logging. All eight previous task branches were fully merged with zero branch-only commits; delete those refs safely, preserving main/history/releases. Temporary cleanup automation must be removed after verification.

D-024 execution verified: cleanup CI 43642157896 deleted all eight fully merged task refs; only main remains. Temporary workflow removed after verification. No optional backup branch was needed.

### D-025 — Larger useful offline preview after actual phone report (2026-11-15)
Latest user requests substantial usable progress and permits further independent upgrades rather than idle gating. Proceed with searchable real local catalogue/details and foreground local playback plus production Glass/navigation fixes. Keep six-phase acceptance records explicit: this does not certify missing physical tests, all codecs, premium Glass or later completed phases. Phase 1 remains offline/read-only; no network permission or metadata calls. brrMusic is the selected Glass renderer reference; GPL integration code is licensed and attributed. Media3 Apache-2.0 remains the primary local-playback engine, with content-only data sources and no extra permissions.

### D-026 — Continue next-phase implementation while user is unavailable (2026-11-15)
**Accepted by the user's 2026-11-15 instructions:** continue useful implementation and tests into next-phase work without pausing for routine APK-install checks. This supersedes interpreting phase phone gates as a ban on later independent implementation. The separately scheduled automation was later canceled at the user's request; the current direct instruction to “Continue” resumes this work, but does not authorize new scheduled tasks. Preserve unresolved device acceptance as evidence gaps; never fabricate phase completion/FPS or enable online integrations without the documented opt-in/credential/destination design. First publish the larger offline preview, then next-phase storage/schema/metadata contracts and feature slices. No new task branches, signing changes, original writes or background uploads. For the user's later no-per-user TMDB preference see D-037 (supersedes the older credential preference).


### D-027 — Preserve Room schema snapshots before migrations (2026-11-15)
**Engineering choice:** use Room KSP `room.schemaLocation` supplied by a Gradle `CommandLineArgumentProvider`, validate the exported baseline in CI, review and commit that exact generated JSON, and preserve all future version snapshots. Do not manually fabricate Room schema JSON or add metadata columns until version1 is captured.
**Reason/evidence:** Room migration tooling depends on historical schema definitions. The provider exposes the schema directory as a Gradle input for incremental/cached correctness. Official guidance: https://developer.android.com/training/data-storage/room/migrating-db-versions.html . No app runtime permissions, network dependency or user-data behavior changes. CI #92 attempt 2 (43728517965) passed both test/build jobs; its generated schema artifact was reviewed and committed verbatim at `app/schemas/com.batmancpu.player.ui.library.PlayerLibraryDatabase/1.json` (SHA-256 `820f2e814c9fcc3780be7c4bf6a1cbcb2498d52d1f92a0439b58aef11c9d6d04`).


### D-028 — Make metadata queries explicit, normalized and network-free by default (2026-11-15)
**Accepted for the current foundation slice:** build query terms only from recognized parsed movie/show titles, with optional valid year and typed media kind; default consent is disabled. Do not include season/episode numbers for series search. Reject path/URI-like values, file suffixes, controls, empty values and oversized titles. Keep the data model free of folder/file identities and media contents.
**Scope boundary:** this is a pure in-memory contract, not persisted user consent and not an HTTP/API integration. User-managed encrypted credential storage, precise destination allowlisting, settings UI, INTERNET permission, TMDB attribution/logo and online request tests are later prerequisites; none is added yet.
**Official sources:** movie search https://developer.themoviedb.org/reference/search-movie ; TV search https://developer.themoviedb.org/reference/search-tv ; FAQ/attribution https://developer.themoviedb.org/docs/faq . The official FAQ requires the notice “This product uses the TMDB API but is not endorsed or certified by TMDB.” and an approved logo in About/Credits before API/data use. CI #94 / 43731972463 passed the seven JVM query-contract tests, 15 Android 15 integration tests and signing/privacy gates. Offline query verification is complete; credential and destination review is next.


### D-029 — Store manual matches separately with an explicit Room migration (2026-11-15)
**Engineering choice:** keep user-confirmed TMDB overrides in a separate table keyed by `(treeUri, documentId)`, storing only TMDB ID, media type and local confirmation time. Preserve the v1 `indexed_media` schema. Add an explicit v1→v2 migration and test that old library rows survive.
**Cleanup:** update overrides only inside Room transactions that follow successful scan reconciliation, selected-tree activation or explicit tree forgetting. Do not rely on a cascading foreign key: the current index uses `INSERT OR REPLACE`, which could otherwise erase overrides for unchanged files during rescans.
**Scope:** offline storage foundation only. No TMDB HTTP request, user matching UI, settings, new permission, source-media write or destructive migration. Official migration testing guide: https://developer.android.com/training/data-storage/room/migrating-db-versions.html .

**Test harness/export verification:** CI #95 showed Room's MigrationTestHelper crashing during schema deserialization before SQL. The replacement instrumentation test constructs a v1 SQLite database from the exact committed Room JSON and opens it with the production migration. CI #97 / 43737778787 passed 17 Android 15 tests, including preserved v1 row and v2 DAO operations; forced KSP execution produced both schemas and the validator passed. v1 remains byte-identical; generated v2 SHA-256 is `6d2a1dd422834f5cadf3e6c4292aed393bf2a784adc3cef1108ba9975c0bd4fe` and is preserved in the repository. No runtime networking or permissions were added.


### D-030 — Explicitly exclude app data from configured Android backup modes (2026-11-15)
**Accepted:** Keep `android:allowBackup="false"`; also attach `fullBackupContent` rules excluding all nine supported app-data domains on Android 11 and lower, and `dataExtractionRules` excluding those domains from both cloud backup and device-to-device transfer on Android 12+. Test the source XML, manifest wiring and packaged APK attributes. Do not add `include` rules.
**Reason:** Android's official Auto Backup documentation warns that some Android 12+ OEMs may honor `allowBackup=false` for cloud only, not device transfer, and an omitted data-extraction mode defaults to including app data. Reference: https://developer.android.com/identity/data/autobackup .
**Limit:** Android 16 QPR2/API 36.1 cross-platform transfer requires a real iOS counterpart and its bundle ID, Team ID and content version. Player has no such app; do not invent identifiers or claim this mode is excluded. Revisit if a real iOS target is approved. CI #99 / 43740997631 passed Android 15 17/17, source/XML regressions, compiled-manifest references, signed identity/privacy and permanent-certificate checks. The signed versionCode99 artifact is CI-only and was not released. Runtime backup behavior remains untested on an OEM handset; no credential/network work is authorized by this decision.


### D-031 — One integrated user test APK, not intermediate releases (2026-11-21)
**Accepted:** Continue the six engineering phases with automated CI, without routine user phone-install gates. Do not upload intermediate debug APK artifacts or sign a candidate for ordinary commits. When the complete integrated app is ready, create one signed GitHub Release APK and provide a full test checklist. A final verified candidate may then receive higher-version fixes from the user's report.
**Reason:** User wants to conserve testing effort and install only after the whole polished app is ready. CI may still compile internal debug/test APKs to execute Android instrumentation; these are not distributed as user test builds.
**Constraints:** Preserve the existing app ID, permanent certificate, strictly increasing versionCode, one-folder SAF/privacy behavior and all design/performance acceptance rules. Never state phone performance/acceptance without OPPO evidence.


### D-032 — Keep provider metadata separate from local document identity (Accepted)
Provider metadata is cached by TMDB ID/media type and joined to validated SAF document IDs. Explicit user confirmation remains required for uncertain matches; the later D-037 strict unique-exact automatic path is permitted only after local opt-in. Existing bindings are not overwritten by automatic lookup. Full successful rescans clean stale document bindings and unreferenced provider rows transactionally. The physical `manual_tmdb_matches` table name is retained for schema compatibility although it now stores validated automatic as well as manually confirmed associations. A local `(tmdbId=0, mediaType=NONE)` sentinel preserves explicit lookup removal and is never joined to provider metadata.


### D-033 — Forgetting a library never deletes source media (Accepted)
“Remove folder from Player” clears Player's app-private index and resume checkpoints and revokes its persisted SAF permission only after explicit confirmation. It must not delete, rename or modify source videos/subtitles. Retry is available if app-private cleanup or grant reconciliation fails. Grant cleanup continues if the UI lifecycle is cancelled.


### D-034 — Store TMDB credentials locally, keep request permission separate (2026-11-21)
**Engineering choice:** an optional user-owned TMDB API Read Access Token is AES-GCM encrypted using an Android Keystore key and stored only under app noBackupFilesDir. Persisted consent defaults off; a setting or saved token alone never initiates a request. Clear/disable revoke in-process use, and clear is non-cancellable once explicitly invoked. No token is included in Activity saved state or UI state.

**Evidence:** Android 15 instrumentation tests cover fresh default-off state/key absence, encryption/reopen, opt-in, cross-instance disable/clear, tampered ciphertext/key loss, malformed/oversized tokens, nonce uniqueness and concurrent revocation. CI #108 / 44893247270 passed 30/30 Android instrumentation plus unit/build/schema/privacy checks. This legacy user-token storage is preserved for existing installs; current settings UI no longer requests a per-user token. New app credentials use release BuildConfig, and consent-only v2 storage does not copy that app credential to disk.

**Next gate:** finish the automatic exact-match metadata/artwork flow, test the release-only key path and missing-key/no-network fallback, then verify the full suite and signed release. Preserve offline playback/library when metadata is off.


### D-035 — Show official TMDB credit before using provider data (2026-11-21)
**Engineering choice:** provide a dedicated About/Credits page before the first TMDB request. Use an official approved TMDB asset without changing aspect ratio/color and include the exact non-endorsement notice. Keep Player's identity more prominent. External navigation is user-tapped only.

**Evidence:** official TMDB FAQ requires an approved logo, source notice and placement in About/Credits: https://developer.themoviedb.org/docs/faq. The official blue gradient logo linked from TMDB branding was retrieved; SVG SHA-256 d537fb228cf3ded904ef09b136fe3fec72548ebc1fea3fbbd1ad9e36364db38b, PNG conversion SHA-256 80ed9c889db93fdb384b3cc208d59e5697b2a5015a95ff7416e191c83248094b. UI tests added; CI #110 pending. No metadata fetch or INTERNET permission is enabled by this decision.


### D-035 implementation verification addendum — 2026-11-21
The first Credits UI build failed in CI #110 on a Kotlin string-escaping typo and wrong foundation import; both are corrected on main, with CI #111/#112 pending. No app permission/network behavior changed and no installable APK was created.


## D-2026-11-21 — Player's Zenith inspiration boundary
Use the user's FCZenith/brrMusic project and immediate rezapranata089-bit/Zenith upstream to study interaction and visual hierarchy only. Both public LICENSE files are GPL-3.0, and Player currently has no LICENSE file; no source code/assets are imported. Original Compose implementations must use separate code and assets. Design reference does not authorize copying upstream code or transitive upstream material.


## DEC-021 — Keep Media3 primary; evaluate LibVLC against a local corpus first (2026-11-21)

**Decision:** Keep AndroidX Media3 1.11.1 as Player's primary local engine. Do not add LibVLC until a representative OPPO/local-file corpus demonstrates material decoder gaps that Media3 cannot cover acceptably.

**Reasoning:** Media3's official format guide lists direct support for common progressive containers including MP4, Matroska, WebM, MPEG-TS, MPEG-PS and FLV, but explicitly says sample decoding depends on Android platform decoders and each device. VLC for Android's official README describes broad LibVLC format/codec support; it identifies the Android LibVLC engine as LGPLv2, while the VLC Android application itself is GPLv2-or-later (de facto GPLv3). Adding the engine requires ABI/APK-size, licensing-notice/replacement, hardware-decoder, startup-memory, battery and thermal checks. Broad codec claims cannot be inferred from the library README alone.

**Plan:** Test user-owned local media examples with codec/container diagnostics on target hardware. For failures, record decoder errors and compare a pinned current LibVLC Android artifact in an isolated benchmark build. Restrict all playback input to the selected persisted SAF tree and verify that no remote URI or network source can be opened. Compare release APK size, memory, battery/thermal behavior, subtitle track controls and SRT/ASS placement before deciding whether to ship. Keep Media3 when its platform-decoder path covers the real corpus.

**Sources:** [Media3 supported formats](https://developer.android.com/media/media3/exoplayer/supported-formats); [VideoLAN VLC for Android README and license](https://github.com/videolan/vlc-android/blob/master/README.md).


### DEC-021 research addendum — LibVLC footprint (2026-11-21)
The official VideoLAN `libvlc-all` Maven package is available for Android; current 3.7.6 all-ABI AAR listings are approximately 88.6 MB before final APK packaging. LibVLC is LGPL 2.1, distinct from the GPL-licensed VLC Android application. This confirms a potentially large size/compliance tradeoff, not that the final APK grows by 88.6 MB. Keep Media3 as the current engine; if the target-device corpus shows material gaps, prototype a pinned arm64-only or split build and measure final APK size, supported formats, replacement/source obligations, startup memory, subtitle positioning and thermal behavior before deciding.


### D-036 — Finish one installable APK per substantial batch, then continue (2026-11-22)
**User direction:** group related work into no more than five substantial batches; run/fix automated issues inside a batch; create at most one signed installable Release APK at its completed boundary, then continue to the next batch without waiting for routine phone checks. Do not make a Release APK for small commits. GitHub's ordinary push CI still builds debug/test APKs needed by instrumentation; those are unpublished CI outputs, not Obtainium Releases. Preserve the user's explicit later handset-acceptance gate and never claim an unmeasured phase/FPS.


### D-037 — Automatic title-only metadata is desired, but TMDB app authentication/licence is required (2026-11-22)
**User request:** remove per-user TMDB setup and automatically retrieve titles/posters; the only application-level media information sent should be a normalized title, with year/type only where needed. Never send paths, complete filenames, SAF URIs, folder identity, subtitles or media bytes. Retain direct HTTPS from device to approved TMDB hosts; no Player backend.

**Official constraint:** TMDB application authentication requires either an API key or API Read Access Token; its public API is not anonymous. The official FAQ states free API access is for non-commercial use and requires attribution/approved branding; commercial projects should contact TMDB for a licence. Sources: https://developer.themoviedb.org/docs/authentication-application and https://developer.themoviedb.org/docs/faq. A Player-wide application key can remove per-user connection setup, but the identifier is present in the APK and can be extracted; it must not be represented as a secret. No such app-owned credential or commercial licence is present in the repository.

**User clarification (2026-11-22):** the project is currently non-commercial, and the user wants the best private automatic method without each viewer configuring a personal connection. Proceed with one Player-wide application credential injected at release build time, not a user's own token. Do not include the value in source or logs; it will still be recoverable from the APK and must be treated as a public client identifier. The user has not supplied a TMDB API key and none is in repository configuration, so automatic live queries cannot be operational until an app-owned key is available.

**Implementation boundary:** implement the app-key path and automatic title/year/type lookups with strict local cache, deduplication/rate limits, title-match confidence and an off switch. Do not use a proxy/backend or a new third-party provider. A release build with no key must preserve offline use and avoid network calls. Keep only normalized title/year/type in request fields; omit locale/profile/local IDs. Standard transport necessarily exposes the network endpoint's IP address. The app-wide API credential is a one-time publisher prerequisite, not a per-user setting.

**Implementation progress (2026-11-22):** release Gradle config accepts `PLAYER_TMDB_READ_ACCESS_TOKEN` from the CI environment; the workflow passes the repository secret only to release assembly. Debug CI remains keyless. The settings UI exposes local consent without a token-entry flow, and the encrypted settings format can save consent without copying the app credential. The controller automatically looks up while a title detail is open, accepts only a unique exact normalized match, and caches/fetches artwork privately. This source slice is unrun/unpushed because the current workspace lacks Gradle/Android SDK and cannot reach the GitHub proxy. No publisher credential has been configured, so current releases remain fail-closed/offline for TMDB.

#### D-037 implementation follow-up — 2026-11-22
The source now includes opt-in enrichment of currently composed foreground Home/grid cards, capped at 12, serialized at 800 ms, with cancellation and app-private offline image rendering. CI #255 compiled and ran 58 Android 15 tests; the automatic match/cache and atomic suppression tests passed. Two unrelated Compose accessibility timing/viewport test helpers failed and are fixed locally. A cancellation/re-entry race correction plus test awaits CI. No APK or live request is available: the publisher credential remains unconfigured. TMDB still receives the public app auth credential and connection IP; no paths/media/subtitles are in request fields.

#### D-037 UI clarification — publisher setup versus viewer consent (2026-11-22)
A missing app-level credential is a release-publisher condition, not a user setup step. Details must not present it as a personal “connection” action. Once the public shared credential is present, the user gets a separate default-off local consent switch with network/IP/key disclosure. This clarification is implemented locally; CI #256 does not include it, and verification remains pending.


### D-038 — brrPlayer identity migration and reference separation (2026-11-22)
**Status:** Accepted by explicit user instruction.
**Decision:** Change the visible product name to brrPlayer and applicationId to `com.mangoloads.player`, keeping the existing long-lived release signing certificate and monotonically increasing CI run-number versionCode. The published `com.batmancpu.player` release remains a separate legacy app; no in-place update, data, Room database or SAF grant transfer is possible. Consult the user's music repository only for the Liquid Glass engine and collapsing dock interaction. Consult the keyboard repository only for original icon-design inspiration; do not copy its artwork/code or any keyboard UI.
**Reason:** The user requested a complete identity change and explicitly clarified the two source repositories' separate roles.

### D-039 — No online metadata or network capability in brrPlayer (2026-11-22)
**Status:** Accepted at the user's latest direction; supersedes D-037 and all publisher-key/Wikidata proposals.
**Decision:** brrPlayer is local-only. Do not send titles to TMDB, Wikidata, Commons, or another remote provider; do not ask for address or credentials; do not inject API keys. Remove Android INTERNET permission from the app and fail the production APK verifier if any network permission is merged. Keep selected-folder scanning/playback and local metadata/artwork. Existing migration-era provider/cache source must not be able to make requests; future removal can reduce dead code without changing this invariant.
**Reason:** The user says remote listings/details are misleading and could create fees; online metadata must not be opted in.
**Verification:** the current removal batch preserves the no-INTERNET boundary, deletes dormant provider source/credential paths, and migrates Room v4 provider tables out while retaining indexed media. CI #292 (`46185956662`) compiled production but failed Android-test compilation because the new migration helper called a suspend DAO outside a coroutine. Its `runBlocking` fix is local; Room/runtime verification and generated v5 schema remain pending. No actual-device packet capture has been performed.

### D-040 — Keep release delivery to integrated batches (2026-11-28)
**Status:** Accepted by the user's latest instruction.
**Decision:** CI may build its unpublished debug/test artifacts on each push, but do not request or publish a signed installable APK at every edit or intermediate feature batch. Finish the intended integrated app scope, resolve its automated/screenshot findings, complete the final efficiency/privacy/signing checks, and then produce one higher-version signed GitHub Release APK for the user's broad test. Continue implementation without pausing for routine phone verification; real-device acceptance and device-only performance evidence remain unclaimed until the user provides them.
**Reason:** Repeated intermediate APKs consume time and user quota. The user wants one coherent app candidate after integration and final checks.


### D-041 — Keep performance measurement builds isolated and device-backed (2026-11-28)
**Status:** Accepted engineering policy under D-031/D-040.
**Decision:** Use a separate AndroidX `com.android.test` Macrobenchmark module and a release-like, non-debuggable app `benchmark` build type. Add `<profileable>` and ProfileInstaller only in that variant. CI compiles the benchmark target/tests but never reports its emulator timings. Report CPH2531 performance only from physical-device Macrobenchmark JSON and Perfetto traces with device/build/thermal/refresh context.
**Reason:** Production should not carry benchmark-only profileability or dependencies, and emulator frame timings are not evidence for the user's Mali-G68 device. Official Android setup and run steps: [Macrobenchmark guide](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview); repository instructions: `docs/MACROBENCHMARK_GUIDE.md`.
**Verification:** Harness compile is pending its first CI run; no performance measurements exist.


### D-042 — Use a Media3-integrated software-decoder fallback (2026-11-29)
**Status:** Pinned source integration and the generated-copy `video/mp4v-es` → `mpeg4` patch are on `main`. CI #335 passed Android 15 instrumentation including Xvid first-frame and local SRT cue; R8 launch and synthetic screenshot collection passed; unit/build, offline policy, privacy, license, size and Room schema v1-v5 export/validation all passed. The four-ABI release-like APK measured 71,148,087 bytes; arm64-only Release packaging is under verification.
**Decision:** Keep AndroidX Media3, its controls/tracks, and one SAF-only `ContentDataSource.Factory` for video and subtitle sources. Use pinned NextLib `media3ext` 1.11.1-0.19.0 at commit `539411ccb4740251252a2cc8896c6579d0c43c3d`. Platform MediaCodec remains first, with FFmpeg/dav1d fallback. Do not claim universal format support.
**Reason and constraints:** Software decoding may increase CPU, battery and heat. NextLib is built from reviewed pinned source; the generated FFmpeg 9.0.3 build disables network protocols and enables only local `file`/`pipe`. GPL-3.0 and native third-party notices must remain packaged. Measure and verify the final native arm64 APK size. No Android Internet permission is allowed.

**CI #331 finding:** The pinned native AVI extractor emits `video/mp4v-es` for `AV_CODEC_ID_MPEG4`, but upstream `FfmpegLibrary.getCodecName()` did not map it, so the forced FFmpeg renderer rejected the otherwise enabled MPEG-4 decoder. Keep the source submodule pinned/pristine; Gradle applies the exact mapping to the content-addressed generated copy. Android first-frame/SRT regression passed in CI #335; its verification job passed offline policy, privacy, license and size checks; Room export remains active. Upstream report: https://github.com/anilbeesetti/nextlib/issues/110.

### D-043 — Route legacy local containers through the local FFmpeg extractor (2026-11-29)
**Decision:** Keep Media3's standard source factory for ordinary containers. Select NextLib `FfmpegMediaSourceFactory` only for SAF items explicitly labeled AVI/DIVX/ASF/WMV/FLV by MIME; pass it the same `ContentDataSource.Factory`. Never provide a network-capable data source.
**Reason:** CI #327 proved the compiled MPEG-4 Part 2/Xvid decoder was not sufficient: Media3's default extractor did not parse the AVI fixture, so no video track/first frame arrived. The pinned NextLib extractor handles the legacy demuxing and can merge validated same-tree sidecar captions. Narrow MIME routing limits impact on well-supported files and keeps the source URI boundary.
**Verification:** CI #335 (`46235650745`) verified the Xvid/AVI first frame and selected same-tree local SRT cue on Android 15. This is synthetic emulator coverage, not CPH2531 codec, size, battery or thermal evidence.

### D-044 — Do not persist checkout credentials while running build code (2026-11-29)
**Decision:** CI checkout steps disable credential persistence. Checkout still uses the workflow token to fetch source; source builds and tests execute project-controlled Gradle code and do not need that credential configured in the working tree. The explicit release step sets `GH_TOKEN` for publishing; signing secrets remain scoped to a requested main-branch release.
**Reason:** Reduce the chance that build scripts or dependencies can read and reuse checkout credentials. GitHub's [actions/checkout v6](https://github.com/actions/checkout/blob/v6/README.md#persist-credentials) documents `persist-credentials: false` as the opt-out.
**Verification:** Both checkout steps set the option and a static regression guard checks the workflow. Local Python checks pass; the fresh workflow containing this change is pending. This is risk reduction, not a claim of prior credential exposure.


### D-045 — Keep resting Glass navigation selection visually distinct (2026-11-29)
**Decision:** The production dock's resting selected-tab fill uses 28% white over the layered Glass source, with the existing 20% solid fallback only when Glass is disabled or unsupported.
**Reason:** The baseline CI #335 screenshot showed the selected tab was perceptually weaker through the backdrop than in the opaque fallback. Keep navigation selection clear while retaining the licensed lifted lens motion.
**Verification:** The baseline screenshot supports the change and the source contract passes locally; refreshed Android screenshot and target-device appearance remain unverified.

### D-046 — Package one arm64 Release APK; retain x86_64 for CI Macrobenchmark (2026-11-29)
**Decision:** The Obtainium Release APK targets `arm64-v8a`, matching the user's OPPO Reno10 and avoiding unused x86, x86_64 and 32-bit ARM native decoder payloads. The separate release-like benchmark target includes `arm64-v8a` and `x86_64` so real-device profiling and Android 15 emulator smoke both remain available; debug instrumentation keeps its current emulator support.
**Reason:** CI #335 measured a 71,148,087-byte all-ABI release-like APK. Android's [NDK ABI guidance](https://developer.android.com/ndk/guides/abis) recommends limiting or splitting ABI-native payloads. A single arm64 APK is practical for this user's specified 64-bit ARM device and avoids ambiguous multiple release assets.
**Trade-off:** 32-bit ARM and x86 devices cannot install the single Release APK. State the architecture in README and release notes; do not generalize device compatibility. This choice keeps the requested single APK/update path.
**Verification:** AGP per-build-type ABI filters and ZIP-based ABI/size checks are added. Routine CI verifies benchmark packaging; the exact Release APK is built and checked only in the final signed-release run. No signed APK or Reno10 benchmark has been produced from this change.


### D-047 — Index only media formats with an end-to-end local path (2026-11-29)
**Decision:** Keep one shared video extension list for scanning, title parsing, local-artwork detection and subtitle matching; centralize legacy container MIME routing and one subtitle extension→MIME map for indexing, pairing and Media3 configuration. Supported sidecars are SRT, WebVTT, ASS, SSA and TTML. Do not index `.sub` or `.idx` until the app can validate a VobSub pair or distinguish MicroDVD text from binary payload through the selected SAF tree.
**Reason:** A file should not appear as playable metadata when the resolver cannot construct the matching source. `.idx`/`.sub` VobSub is a paired format, while standalone `.sub` may contain unrelated text/binary formats; current playback attaches one sidecar URI.
**Verification:** Source adds scanner/parser/matcher/playback and unit-test coverage. Python 63/63/XML 22/22 pass locally; Kotlin/Android verification is pending CI #337. References: [FFmpeg formats](https://www.ffmpeg.org/general.html), [Media3 subtitle configuration](https://developer.android.com/media/media3/exoplayer/media-items), and the pinned [NextLib README](https://github.com/anilbeesetti/nextlib/blob/539411ccb4740251252a2cc8896c6579d0c43c3d/README.md).


### D-048 — Make catalogue removal reversible and source-safe (2026-11-29)
**Decision:** “Remove title” means hide a movie/show inside brrPlayer and expose a restore action in Manage. Persist only tree/document identities in Room; keep source files and resume positions unchanged. Prune hidden records only after a completed scan proves the video is gone or no longer playable.
**Reason:** The user reported needing a title removal option, while the product permits exactly one read-only SAF grant and never modifies original media. This gives useful library control without destructive file operations or an additional metadata store.
**Verification:** Implementation commit `534eedfdbb3c09e6882319da3db0290f6a1db7c4`; local Python 64/64, XML 22/22, workflow YAML, SQLite query simulation and diff checks pass. Android/Kotlin integration, migration and Room v6 schema verification are pending CI. No APK.


### D-049 — Isolate release signing from source-controlled build scripts (2026-11-29)
**Decision:** Build and validate an unsigned Release APK in a contents-read job without signing secrets. Download only that verified artifact into a separate signer job; confine the permanent JKS/passwords to the signing step, with no checkout or Gradle there. Publish only the signed APK from a separate job with contents-write permission.
**Reason:** H-082 identified an unnecessary path that exposed signing secrets to project-controlled Gradle scripts. No key disclosure is evidenced. Least privilege reduces the blast radius while preserving the existing certificate and Obtainium continuity.
**Verification:** Static policy regression is added; the release-triggered pipeline must pass before this is marked end-to-end verified.

### D-050 — Verify 16 KiB native library alignment before signing (2026-11-29)
**Decision:** Verify 16 KiB shared-library alignment for the benchmark APK and unsigned arm64 Release APK with Android `zipalign -c -P 16 -v 4` before signing; do not modify the APK after signing.
**Reason:** The native playback fallback packages shared libraries; alignment validation is a release-readiness check for devices using 16 KiB memory pages.
**Verification:** Added to CI and guarded by a static regression. The release-triggered pipeline must pass before publication.


## 2026-12-10 — Owner requires production GitHub Releases at every completed batch

Owner's standing delivery rule (2026-12-10): every completed engineering batch must deliver a publicly visible GitHub Release containing the permanently signed production ARM64 APK for `com.mangoloads.player`, with a monotonically increasing versionCode, the existing permanent certificate, and Obtainium-compatible asset naming. A `.dev` APK or Actions artifact alone does not satisfy delivery. This authorizes production publication at completed batch checkpoints, not every edit or failed/unverified run. Preserve all existing integrated verification, signature, upgrade and publication gates. Use existing `ci.yml` with `publish_release=true` and empty instrumentation selector; when direct dispatch is unavailable, use the prior narrow owner-authorized one-shot dispatcher pattern and remove it after completion. Verify actual release/tag, APK identity/hash/certificate and asset link before marking delivery complete. No routine manual owner dispatch request when the existing one-shot method works.

Batch 2 correction: previous development APK #39 is optional only and does not meet this requirement. Latest public release v0.1.478; CI #488 and #489 both terminal success, #490 cleanup CI active at latest poll. Main application unchanged. Request the established one-shot release dispatcher on exact parent 87f4da3b36c5d02abaa2889fb1f41f9d58c1bf4a; dispatch existing ci.yml, no changes to production code/tests/signing or publish conditions. Poll dispatcher and release CI, verify release asset, remove inert dispatcher and record final results. Batch 3 remains preparation only.


## 2026-12-10 — Batch 4 checkpoint A: true-top dock restoration (implementation, verification pending)

Owner revised G15–G17/G28: after the normal consumed 28dp downward collapse, retain compact geometry during stationary state, every reversal and fling until the active page reaches its actual leading boundary. Returning to a saved non-top destination must remain compact. No reverse-distance threshold, idle timer or guessed Apple physics. Apply this to Home, Movies, Shows, Search and the detail LazyColumn where the dock also exists. Preserve Batch 3 renderer, selected semantics, Search anchor, IME synchronization and independent artwork pull.

Live starting main `f72aa5b5dcf3076ed4e0f961036b493131ab0dac`; cleanup CI #501 ([48590105359](https://github.com/Batmancpu/Player/actions/runs/48590105359)) terminal success, seven applicable jobs passed, production jobs correctly skipped on ordinary push. GitHub latest release v0.1.500, asset digest SHA-256 9ff4fea5fea7ec4187c5e5d071218d6c1b9f27b5c9faf346845333e574d41157, 21,050,894 bytes. Root causes verified in source: CinemaDockDirection accumulated 36dp reverse distance; chooseTab unconditionally expanded; detail bypassed the catalogue observer and used generic nested scroll. Replace reversal target with true LazyListState index zero, offset zero and no backward scroll; passive post-consumed observation plus boundary snapshot stream; reconcile initial route position including non-top restoration and layout clamp; use active-only observer for details as well. Shared morph and glass code unchanged. Debug-only viewport stateDescription supports measured position assertions. JVM tests cover repeated reversal, no consumed input, exact top and threshold; production fixture revised to all four destinations, actual offsets, partial reverse and reselect identity, captures compact/partial/top screenshots. New Python source guard. No local Android compilation or test execution yet; CI is mandatory and this is not checkpoint A acceptance. Additional fast short-of-top fling, inter-route retained-state, horizontal shelf, overscroll/reduced-motion, all-screen scroll physics audit and physical timing evidence still needed. No change to blur or playback: source inspection confirms PlayerAppearance default and missing JSON preference are already true, opt-out verification remains. Next obtain exact push CI for this commit; fix any compilation or fixture failures and inspect screenshots before further implementation. Then complete A and proceed B/C/D/E in order. No new release; no Batch 5 work. Original reference and Reno10 not available in current execution.


## 2026-12-10 — Batch 4 checkpoint A follow-up (in progress)

- Scroll boundary source commit `243a0b61be12a02146082d7846250f11c251073d`; CI #502 run `48592784305` attempt 1 terminal failure. Python 108/108, JVM, Room, native, four app/test compilation gates, offline playback and R8 startup passed. Integration shards: 0 = 35/35, 2 = 22/22, 1 = 18 passed, 1 interrupted, 1 not completed of 20 scheduled. Artifact 16426643721 XML failure record for `productionCatalogueDockReversesAndKeepsMovieShowSearchIdentity` has no assertion or error text; ADB device disappeared, empty crash/ANR/host dmesg, exact job 149317756906. Cause of host/device loss remains unknown. Targeted rerun accepted, attempt 2 job 149324410627; do not duplicate it. At this record the retry is active. Artifacts 16426967775 and 16427104474 were downloaded; existing Search rest/floating/restored, dock intermediate geometry and player screenshots inspected, not new optical acceptance. The 100,012 standalone boundary checks passed; no physical FPS claim.
- Scroll audit: Home, Movies, Shows, Search/genres, details/episodes/cast, file manager, settings/appearance, sheets and playback selection panels use native LazyColumn/LazyRow/verticalScroll and existing Compose flings. Featured artwork HorizontalPager intentionally snaps by page. Preserve these efficient primitives; no guessed Apple friction constants. ArtworkOverscroll had a demonstrable reversal dead travel: 140 px raw pull renders 70 px with max 140, yet it repaid 140 px. The new pure ArtworkPullResistance repays the displayed distance, inverts the existing resistance curve, passes leftover movement to native scroll immediately, retains forward resistance and spring constants. Standalone Kotlin harness passed 200,003 checks; new JVM tests and Android CI pending. Actual handset touch and frame timing remain unmeasured.
- Macrobenchmark audit found obsolete legacy labels (Manage, Details, Close, Liquid Glass effects). Target actual Cinema Home resource tag, profile/featured/details descriptions, Play or Resume and current on/off switch; bring scrolling profile into view, verify preference changes/restoration. Added source contract. Actual release-like physical benchmark and expanded route coverage remain pending.
- Next: finish CI #502 retry, verify new source checkpoint through its own push CI, inspect four-destination screenshots/assertions, address any failure without weakening tests. Add remaining true-top navigation/short fling, horizontal/reduced-motion regressions, then continue B/C/D/E. No new production APK, no Batch 5 work. 


## 2026-12-10 — Batch 4 checkpoint A verification failure isolation

- CI #502 (48592784305) attempt 2 terminal failure at the same long combined production dock journey; job 149324410627, artifact 16429637432 inspected. 18/20 shard-1 tests passed before ADB disappeared; the failed XML case again has no assertion message, crash/ANR/host dmesg empty. Device-loss cause not established; do not classify as a verified app assertion or rerun unchanged again.
- Found a concrete test-contract defect independently of the device loss: the combined journey tried to click its already selected compact Role.Tab via clickDockTab, while Compose deliberately removes ACTION_CLICK from selected tabs (helper and permanent Batch 3 source contract document this). Replace this with actual navigation to a different destination at its top and back to the saved non-top destination; preserve selected identity, query, exact scroll position and compact state. Do not change production accessibility semantics for a test.
- Split the single long fixture into four independently named Home/Movies/Shows/Search production tests, same real scroll displacement/partial reverse/repeated reversal/top/selection assertions, added stationary state, stable-offset short return fling, actual route restoration, horizontal spotlight pager displacement, per-route diagnostics and retained screenshots. New test source contracts updated; no production UI behavior changed by this commit. Existing reduced-motion/overscroll coverage remains; additional route-specific coverage and physical measurements still needed. CI #503 (48596235922) source fbc9dbbf68589dc7d45cfddd9c15eec12825ef75 verifies overscroll and benchmark repair but contains the superseded combined test. Let it finish for source/compile evidence; no duplicate unchanged retry. Next monitor push CI for this test correction, inspect all four routes/actual screenshots; fix any demonstrated defect before B. No release, Batch 4 incomplete, Batch 5 not started.


2026-12-10 — Batch 4 continuation record: see [docs/BATCH_4_CHECKPOINT_A.md](/docs/BATCH_4_CHECKPOINT_A.md). Exact source commits 243a0b61, fbc9dbbf, 0cdde7d2. CI #502 attempt 2 terminal failure on reproducible emulator disconnection; #503 source checks and app/test compilation passed, runtime active; #504 pending at retrieval. No new production release. Finish checkpoint A verification and remaining coverage before B/C/D/E; no Batch 5 implementation.


### 2026-12-11 — Owner consolidated post-B programme (documentation only)
Batch B delivered v0.1.534, CI #534 (48844154873), source cd713d543d9373406713a198494c400f729aa36e; live release verified. Owner requests durable context for any AI agent. Read [authoritative C–I programme](/docs/ADDITIONAL_PROGRAMME_C_I.md), [detailed batch specification](/docs/ADDITIONAL_PROGRAMME_C_I_SPEC.md) and [visual contract](/docs/ADDITIONAL_PROGRAMME_VISUAL_CONTRACT.md). C diagnostics/volume/silent scans/cache/resume frames/backup/encrypted history recorder; D latest compatible brrMusic material and owner defaults, existing collapse with subtle elastic overshoot, reference icon/accent/Google Sans/profile rim/AMOLED/hero corrections and deliberate iOS-like motion; E artwork, paced two-English-subtitle downloads, scoped preferences, watched/recent/editions/metadata locks/seek; F authorized trailers/live blurred extension; G intro/outro tap-only Skip/chapter/next; H audio delay/crop/refresh/quality/system battery saver (not independent 21%)/thermal/3s playing 5s paused; I brrMusic-derived Replay, archive independent of removed media. No PiP/sleep timer/AI subtitle generation/timeline previews, speech sync deferred. Read-only default, optional file deletion only after explicit write grant and confirmed design; no media upload or unauthorized platform extraction. Original history retained; old C trailer scope moves to F. Docs-only, no app/workflow/signing changes or new APK; physical acceptance outstanding. Next: verify live state and start C only on explicit implementation instruction; follow standing delivery/polling protocol.


## 2026-12-12 — C06 observed movie and episode completion

Record automatic completion at most once per verified logical playback session when observed distinct media coverage reaches at least 90% of the known edition duration and eligible contiguous playback reaches the natural end. The last observed sample may be off by at most 1% of duration, capped at 500 ms. No inference from the scrubber position, manual watched state, trailers, a seek to the ending, a clock gap or prior unrecorded viewing. Repeated spans do not increase distinct coverage; wall-clock watch time remains separate and is never multiplied by speed. A future rewatch needs a separate qualifying session. Store manual watched marks separately. This commit defines/tests the policy only; live completion storage and restart proof remain pending.


## 2026-12-21 · Player quality and Water separation

Owner paused the Mango sequence. Keep current rendering frozen. The next explicit Player quality GO starts Q0.00, never automatic B5 publication or B6/B7. Water owns future controls, motion, glass and scroll behavior. Integration requires measured handset readiness and separate approval. See [ownership and compatibility](player-quality/WATER.md).
