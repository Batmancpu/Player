# brrPlayer architecture — current local-only design

**Current source status (2026-11-29):** brrPlayer uses one persisted read-only SAF tree, a local Room index, Compose catalogue, Media3 playback, same-tree artwork/subtitles, local checkpoints and the functional brrMusic-derived Glass dock. It has no approved network/provider integration. Room v5 removes only obsolete provider tables and preserves indexed media. CI #315 (`46211522069`) passed Android 15 tests, R8-optimized first-run startup, JVM/unit checks, app/Macrobenchmark assembly, Room v1–v5 and privacy gates. The optimized `.benchmark` APK measured 4,699,404 bytes; this is a size proxy, not the signed release package. CI #319 (`46215777690`) ran 36 Android 15 tests; 35 passed. Its screenshot reproduces the player speed menu and title chrome disappearing after idle. The delay was reading captured rather than live Compose state; the current local fix uses `rememberUpdatedState` and awaits a fresh CI run. No new signed APK or physical-device result was produced.

## Boundaries

- Package: `com.mangoloads.player`; app name: brrPlayer. The legacy `com.batmancpu.player` app is separate and cannot transfer its app data or SAF grant.
- One user-selected local tree, persisted with read-only permission. Reject unsupported/nonlocal providers and keep scans, local artwork, playback and subtitle reads inside the selected tree.
- Never enumerate arbitrary shared storage, write/rename/delete selected media, upload media, or run a Player server.
- Keep `allowBackup=false`. The merged release manifest must not request `INTERNET` or broad media/all-files access. No analytics, telemetry, advertising, crash uploads or cloud data.
- User-facing titles, parsed years/episodes and associated images are derived locally. No title, file path, subtitle or media content is sent anywhere.

## Components and data flow

1. `FolderAccessManager` stores and revalidates the selected tree and read grant. Folder changes retire the former indexed tree; clearing the library clears Player-owned index and resume data, not original files.
2. `SafLocalMediaSource` walks child document IDs with bounded cursor reads and cancellation, and exposes local video/subtitle document references. It never opens video bytes during scanning.
3. `MediaNameParser` and `LocalCatalogue` produce deterministic movie/year/episode groupings from supported filename patterns; ambiguous names remain local and conservative.
4. `OfflineLibraryIndex` reconciles a complete scan transactionally in Room. A failed or cancelled scan cannot delete prior indexed rows. Only `indexed_media` is a current Room entity. `ResumePositions` stores selected-tree-scoped checkpoints in app-private preferences and the Home shelf reads only currently indexed video IDs.
5. `LocalArtworkResolver` checks bounded image names among safe descendants associated with each title's selected-tree parent. Matching sidecar images take precedence. If absent, `LocalVideoArtworkCache` lazily extracts one scaled frame through a read-only SAF descriptor and stores only an opaque, size/count-bounded JPEG in app-private cache. Cache entries are scoped to the hashed tree/document revision and purged on folder switch/Forget. Coil decodes both local content URIs and private `file://` thumbnails; no network module or image transport is packaged. Artwork failure retains the designed placeholder.
6. `LibraryViewModel` validates the selected grant and indexed document identity before opening playback. AndroidX Media3 reads the local document through the selected SAF URI. Unsupported/expired access fails visibly. Playback checkpoints and local episode-neighbor selection stay on-device.
7. Embedded audio/subtitle tracks are exposed in a Compose sheet. Sidecar subtitle documents are paired only within the same selected parent; the subtitle presentation is separate from the video resize/zoom surface. Subtitle timing wraps Media3 1.11.1 parsers, shifts cue timestamps only in memory, and stores a bounded preference in 100 ms steps. Adjustments reparse the same local item at its current position; negative offsets retain earlier seek-window cues that may remain active. Source subtitle files and bitmap/text track-selection policy are unaffected. Synthetic Android SRT playback and caption UI coverage is included in the green CI suites; independent caption placement is verified against video resize/zoom. Real-device subtitle timing and OEM track behavior remain unmeasured.
8. The functional Glass layer is limited to navigation and selected controls. The pinned, licensed brrMusic-derived renderer provides bounded backdrop composition and collapsing dock motion. Solid/reduced-motion fallbacks remain available. Glass does not cover posters or the video.

## Room migration contract

- v1 is the original `indexed_media` table. v2/v3 historically added provider matches and cached provider metadata; v4 added the opaque `parentDocumentId` needed for safe sibling subtitle/artwork lookup. The v1–v4 schema JSON snapshots are immutable migration history.
- Room v5 retains the v4 `indexed_media` columns exactly and removes `manual_tmdb_matches` plus `cached_tmdb_metadata` using an explicit 4→5 migration. v1→v5 and v4→v5 instrumentation must prove indexed files survive and provider tables disappear. Resume checkpoints live outside Room and must remain unaffected.
- A one-time startup cleanup removes only the old app-private `metadata-settings.bin` and AtomicFile sidecars, `tmdb-artwork/` cache and the exact AndroidKeyStore alias used by the discontinued provider code. The cleanup uses a private completion marker, retries after failures, and never visits the SAF tree or other app-private paths. The cleanup implementation and synthetic tests are committed in `bd6b193`; CI #293 passed both migration paths and private-data cleanup instrumentation after the test helper correction in `7f9f00d`. The checked-in v5 JSON is the exact KSP output from that run, not hand-authored.

## Privacy, build and evidence

Static Python checks, merged-manifest instrumentation and release APK verification reject Internet permission. Startup provider cleanup is asynchronous on `Dispatchers.IO` so launch rendering does not wait on disk/key-store work. The selected folder is read-only; the build cannot request network access for titles or images.

The isolated `:macrobenchmark` module compiles release-like, non-debuggable target and test APKs. `<profileable>` and ProfileInstaller apply only to the `benchmark` variant. CI assembles them but does not run emulator timing; see `docs/MACROBENCHMARK_GUIDE.md` for physical-device use.

GitHub CI runs JVM unit tests, debug assembly, Android 15 instrumentation and Room schema validation. These verify code and synthetic fixtures only. No claim about OPPO Reno10 appearance, codec breadth, smoothness, battery, thermal behavior or phase acceptance is made without real device evidence. Performance targets and profiling criteria are specified in `DESIGN_SYSTEM_AND_PERFORMANCE.md`; product acceptance gates are in `ROADMAP.md` and `PHASE1_PHONE_TEST.md`.
