# brrPlayer — Binding Agent Rules

> Start every session with [docs/START_HERE.md](docs/START_HERE.md) and [docs/LEARNINGS_AND_VISION.md](docs/LEARNINGS_AND_VISION.md).
> Historical ledger (2026-11 → 2026-12) preserved verbatim in [docs/archive/AGENTS_LEDGER_ARCHIVE.md](docs/archive/AGENTS_LEDGER_ARCHIVE.md).

## 1. Owner Communication (CEO-to-Investor)
- Plain English, concise (5–8 lines max per status update), zero unnecessary code/file/class jargon unless asked.
- Report only: (a) what user-facing problem was fixed, (b) how the app behaves better now, (c) any blocker/risk, and (d) whether a permanently signed ARM64 APK is live on GitHub Releases.
- Never ask the owner technical implementation questions — decide engineering details yourself; ask only plain-English visual/UX/product choices.

## 2. Product Vision & Target Hardware
- **Vision:** Apple TV-caliber local-first Android media library + capable local video player + authentic **Water Liquid Glass** chrome (translucent refraction, rubbery spring flex, morph-from-anchor menus, sleek half-sheets, iPad Apple TV episode cards, zero cluttered text).
- **Primary device:** OPPO Reno10 5G (`CPH2531`), Android 15 (API 35), Dimensity 7050 / **Mali-G68 MC4**, 8 GB RAM, 2412×1080 AMOLED, 60–120 Hz, `480 dpi`, `1.15x` font scale (baseline 60 Hz / `16.67 ms`, stretch 120 Hz / `8.33 ms`). Never claim constant FPS without real device measurements.

## 3. Hard Boundaries (Never Break)
- **Identity & stack:** `brrPlayer` (`com.mangoloads.player`), `minSdk = 31`, Java 21, AGP `9.4.1`, Kotlin + Jetpack Compose. Never use `tools:overrideLibrary`.
- **Never edit:** `vendor/nextlib`, `vendor/water` (`io.github.neoruaa.glasmio.*`), Room schemas (`app/schemas/`), SAF read-only tree handling, Media3 playback backend, or signing configs / Obtainium asset naming.
- **Privacy & offline-first:** Single read-only local SAF tree. Never upload/stream/proxy video files, subtitles, or paths. No analytics, ads, telemetry, accounts, or backup (`allowBackup=false`). Approved enrichment uses only documented public/opt-in providers.
- **Diagnostics privacy:** Zero filenames, folder paths, URLs, API keys, raw exception messages, device serials, or personal data in copied reports.
- **Attribution:** Keep TVmaze (CC BY-SA 4.0) & Wikimedia notices intact in **Settings → About & Third-Party Notices** and `THIRD_PARTY_NOTICES.md`.

## 4. Critical Rendering, Glass & Gotcha Invariants
1. **Prevent `libhwui.so` SIGSEGV recursion:** Every `layerBackdrop(backdrop, reuseContent = true)` MUST wrap its recorded content in `GlasmioBackdropProvider(emptyBackdrop())`.
2. **Cross-window real blur:** Every `layerBackdrop` feeding `GlasmioMenu` or `GlasmioBottomSheet` MUST attach `.trackBackdropPosition(backdrop)` (and mount sheets outside `emptyBackdrop()`).
3. **Video surface isolation:** `SurfaceView` / `LiveVideoGlassView` stay strictly outside Compose `layerBackdrop` capture.
4. **Search IME:** Use `adjustNothing` so `WindowInsets.ime` is never double-counted; keep Search bottom-docked with explicit `searchActive` state.
5. **Menu/sheet ergonomics:** `GlasmioSheetState.skipPartiallyExpanded` is immutable (`fitContent` is ignored when `false`). Use `GlasmioButtonSize.Large` (`50.dp`) for modal CTAs; always attach `.verticalScroll(...)` to scrollable sheet columns; use `MenuScrollGuard` against passive-popup drift during close animations.
6. **Images & JSON:** Never enable Coil `allowRgb565(true)` globally (destroys PNG clearlogo alpha & bands dark gradients). Use explicit `.size(wPx, hPx)`. Never use raw `org.json.JSONObject.optString` without filtering literal `"null"`. Reuse `LocalWatchMarkStore` for watched/unwatched marks.
7. **Test-referenced symbols:** Keep `PlayerSpeedButton`, `PlayerFullscreenButton`, `PlayerResizeButton` (`PreviewUiAndroidTest.kt`), exact `PlaybackChromeHost(` count == `2`, and zero Android/Glass imports in `CinemaMetadataPolicy.kt`.

## 5. Git, Verification & Release Rules
- Commit directly to `main` in small, tested batches (no extra branches or force-pushes).
- A batch is **complete** ONLY once its permanently signed ARM64 APK is live on GitHub Releases (`publish_release=true`), verified by SHA-256 + certificate + emulator upgrade smoke.
- After every milestone commit, update the 5-line tracker at the top of `docs/WORK_HANDOFF.md` and `docs/START_HERE.md`. Keep this file under ~18 KB.

## Recent agent changes
- 2026-12-29 · Phase 5 (`5A–5F`): pooled bounded `SharedMetadataHttp` across all 12 metadata clients, `AddonTitleEnricher` thumb/TV-Fanart/RT-dedup/TTL/offline/coalescing/LRU fixes, `LocalVideoArtworkCache` lock-free cache hits, `EpisodeDurationProbeQueue` & `ArtworkPrefetchQueue`, `StoreListing` `optNonNullString`/runtime fixes, `graphicsLayer` overscroll, smoothstep hero crossfade, `adjustNothing` IME & merged search dock default, `MenuScrollGuard`, `Edit Profile` scroll fix, iPad Apple TV `EpisodeCard` + `EpisodeDetailsSheet`, `WaterPlayerFlex`, `DiagnosticCollectorsV8`, and slimmed `AGENTS.md` (archived full ledger verbatim).
- 2026-12-29 · Published signed ARM64 release `v0.1.1965` (`a946866`, CI `52483047417`).
