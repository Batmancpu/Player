# brrPlayer Phase 5 — Gemini Helium (Low Thinking) Execution Blueprint

> **Mode:** Plan only (do not edit repo files from this planning session). Execute in a fresh **Gemini Helium (Low)** chat using the paste-ready prompt given in chat.
> **Baseline:** `Batmancpu/Player` `main` commit `73031e1` (live signed release: **`v0.1.1965`**, commit `a946866`, `minSdk = 31`, Java 21, AGP `9.4.1`, `vendor/water` pinned at `ca4c25c71a9ffeb26a7802e04e6b4fc27c3e4b78`).
> **Goal:** Execute Batches `5A` → `5F` directly on `main`, fix every screenshot bug + v7 diagnostic bottleneck + second-pass blind spot, pass all Python/JVM/CI/R8/signing/upgrade gates, and publish one permanently signed ARM64 APK on GitHub Releases.

---

## 0. Gemini Helium (Low) Execution Protocol

Why this blueprint is written this way: Gemini Helium `Low` is fastest and most reliable when **scope, exact line numbers, negative constraints, API signatures, code snippets, and runnable checks are explicit**. Follow these rules strictly on every batch:

1. **Read narrow, edit small:** Open only the line ranges named for the current step. Do not rewrite whole 3,000-line files.
2. **One batch = one tested commit on `main`.** Run the batch's `Verify` command before committing and moving on.
3. **Zero guessing:** If a line number drifted slightly, `rg -n` for the named symbol first. If a compile/test error persists after **2 minimal fixes**, STOP and report the exact failing line and compiler message instead of hacking around it.
4. **Never touch forbidden paths:** `vendor/nextlib/**`, `vendor/water/**` (`io.github.neoruaa.glasmio.*`), `app/schemas/**`, SAF read-only tree rules, Media3 decoder backend, signing config, or Obtainium asset naming. Never add `tools:overrideLibrary`.
5. **Hard rendering invariants (never break):**
   - Every `layerBackdrop(backdrop, reuseContent = true)` MUST have `.trackBackdropPosition(backdrop)` AND wrap its inner recorded content in `GlasmioBackdropProvider(emptyBackdrop())` (prevents `libhwui.so` SIGSEGV recursion).
   - Video surfaces (`SurfaceView` / `LiveVideoGlassView`) MUST stay strictly outside Compose `layerBackdrop` capture.
   - Do **NOT** enable `allowRgb565(true)` globally in Coil (breaks PNG clearlogo alpha and bands dark cinema gradients). Use explicit `.size(wPx, hPx)` instead.
   - Do **NOT** add filenames, folder paths, URLs, API keys, raw exception messages, device serials, or personal data to diagnostics.
6. **Optional `/learn` repo cleanup:** Apply `learning_proposal.md` (slim `AGENTS.md`, archive verbatim ledger, create `docs/LEARNINGS_AND_VISION.md` + `.agents/skills/`, add `'.agents/**'` to `ci.yml` `paths-ignore`) inside **Batch 5F** (or skip if owner wants code-only first).

---

## 1. Pre-Flight Trap Shield (DO NOT Break These!)

### Symbols you must NOT delete (referenced by tests!)
- `LocalPlayerScreen.kt`:
  - `PlayerSpeedButton` (`:3073-3119`) — used by `PreviewUiAndroidTest.kt:51, 2119`
  - `PlayerFullscreenButton` (`:2923-2928`) — used by `PreviewUiAndroidTest.kt:49, 2076`
  - `PlayerResizeButton` (`:2938-2950`) — used by `PreviewUiAndroidTest.kt:50, 2096`
- **Actually dead (safe to delete):** `PlaybackTimelineTrack` (`:2874-2891`), `PlaybackTimelineThumb` (`:2894-2910`), `seekInteractionSource` (`:2718-2726`).
- **Already exists (REUSE — do NOT reinvent):** `ui/library/LocalWatchMarkStore.kt` (`watched-editions-v1`, `unwatched-editions-v1`, `hidden-continue-editions-v1`, wired via `LibraryViewModel.kt:149,152,169-204`).

### Exact `vendor/water` Constraints
- **`GlasmioSheetState.skipPartiallyExpanded` is an immutable `val`** (`GlasmioSheetState.kt:66`), with `init` requiring `!skipPartiallyExpanded || initialValue != GlasmioSheetValue.Medium` (`:80-82`).
- **`fitContent` is IGNORED when `skipPartiallyExpanded = false`** (`IosSheets.kt:510`). Therefore every draggable half-sheet uses:
  ```kotlin
  val sheetState = rememberGlasmioSheetState(
      skipPartiallyExpanded = false,
      initialValue = GlasmioSheetValue.Medium,
  )
  GlasmioBottomSheet(
      onDismissRequest = onDismiss,
      sheetState = sheetState,
      skipPartiallyExpanded = false,
      fitContent = false,
      ...
  )
  ```
- **`GlassTelemetry` is `@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)`** (`GlassTelemetry.kt:7, 108`). Annotate your diagnostic collector helper with `@SuppressLint("RestrictedApi")`.
- **`GlasmioSlider` with `emptyBackdrop()` is crash-safe** (`ControlLensBackground.kt:127-143`), keeps press/lift spring animations and ticks/haptics, and has `swipeBackExcluded(enabled)` built in (`GlasmioSlider.kt:322`). Over `LiveVideoGlassView`, never pass video as `backdrop`.
- **`PassivePopupProperties` is `internal`** inside Water — do not reference it directly.

### Python Contract Assertions to Preserve (in `scripts/test_*.py`)
| Test File | Hard Assertion You Must Keep (or update test deliberately in same commit) |
|---|---|
| `test_additional_a_hero_contract.py` | `upgradeMetaHubPosterUrl(` in Home & Detail; `CinemaHeroBackground(` appears before `cinemaArtworkRunout(` |
| `test_additional_b_optics.py:59` | `LocalPlayerScreen.kt` keeps `accessibleSolid -> Color(0xD91C1C22)`, `else -> Color(0xB31C1C22)`, `.videoControlGlass(patches, prominent = true)`, `(4f + 10f * appearance.blurScale)`, `videoFrameAvailable == true`, `activeVideoMode`, `player.seekTo(recovery.first)`, `listener.onTracksChanged(player.currentTracks)` |
| `test_additional_b_shared_player.py:28` | Exact count `PlaybackChromeHost(` == **2** across `LocalPlayerScreen.kt` & `LocalTrailerDialog.kt`; keep `PlaybackTransportCluster(`, `transport.toggle()`, `transport.seekTo(finalPosition)` |
| `test_batch8_presentation_contract.py:26-40` | `CinemaMetadataPolicy.kt` keeps `usefulFact(listing?.summary)`; `CinemaSynopsisSheet.kt` keeps `GlasmioBottomSheet(`, `skipPartiallyExpanded = false`, `GlasmioSheetValue.Medium`, `verticalScroll(scroll)`, NO `heightIn(max = 560.dp)`; `LocalPlayerScreen.kt` keeps `PlayerMenuPanel(menuAnchor` |
| `test_glass_integration.py:57,131-192` | `THIRD_PARTY_NOTICES.md` keeps `ca4c25c71a9ffeb26a7802e04e6b4fc27c3e4b78`; `CinemaDock.kt` keeps `detachTrailingItem = !mergeSearchIntoDock`; `LocalPlayerScreen.kt` keeps `slideInVertically`/`slideOutVertically`, `PlayerMenuPage.AUDIO, PlayerMenuPage.SUBTITLES -> PlayerTrackSelectionSheet(`, `PlayerScrubBar(`, `PlaybackVolumeControl(`, `videoControlGlass(patches` |
| `test_local_artwork.py:45-68` | `LocalVideoArtworkCache.kt` keeps `MAX_FRAME_WIDTH_PX = 480`, `MAX_FRAME_HEIGHT_PX = 720`, `MAX_CACHE_BYTES = 48L * 1024L * 1024L`, `MAX_CACHE_ENTRIES = 512`, `openAssetFileDescriptor(source, "r")`, `getScaledFrameAtTime`, `isCacheTemporary`, `clearCacheEntriesForTree`, `it.isDirectory && it.canonicalFile == it`, `scopedCacheEntries` |
| `test_offline_ui_boundary.py:90-96` | `StoreListing.kt` keeps `catch (_: java.io.IOException)` |
| `test_player_controls.py:16` | `LocalPlayerScreen.kt` keeps `LaunchedEffect(controlsVisible)`, `!playerMenuExpanded`, `menu = null; onToggleFullScreen(); chromeInteractionEpoch++` |
| `test_player_quality_boundaries.py:7` | `CinemaMetadataPolicy.kt` has ZERO `android.`, `androidx.`, `mango`, `glasmio`, `backdrop`, `water` imports |
| `test_player_side_adjustment.py:9` | `LocalPlayerScreen.kt` keeps `AbsoluteAlignment.CenterLeft/Right`, `detectVerticalDragGestures` before `PlaybackSideSlider(`, `videoControlGlass(controlPatches`, `rawEpoch != sideDirectEpoch || sideDirectTouch`, no `player.volume`, no `readPixels`; `PlaybackSideSlider.kt` keeps `pointerInput` before `.graphicsLayer {`, `ProgressBarRangeInfo`, `setProgress { next ->`, `testTagsAsResourceId = true`, no `mergeDescendants = true` |
| `test_production_cinema_contract.py:101` | `CinemaDock.kt` keeps `detachTrailingItem = !mergeSearchIntoDock` |
| `test_subtitle_timing.py:11-21` | `LocalPlayerScreen.kt` keeps `subtitleDelayMilliseconds`, `MIN=-10_000`, `MAX=10_000`, `STEP=100`, `SLIDER_STEPS`, `NumberFormat.getNumberInstance`, `contentDescription = delayLabel`, `setProgress { requested` |
| `test_workflow_reliability.py:19` | `.github/workflows/ci.yml` keeps `AGENTS.md`, `CHAT_HISTORY.md`, `DEVELOPMENT_LOG.md`, `ISSUES_AND_FIXES.md`, `PROJECT_CONTEXT.md`, `'docs/**'` in `paths-ignore` |
| `test_app_identity.py` / `test_release_workflow_isolation.py` | Keep `v7` Room schema gate & `AndroidManifest.xml` identity intact |

---

## 2. Locked Owner Design Decisions (from `/grill-me`)

1. **Episode card layout:** Exact iPad Apple TV ref (`IMG_0464.jpg`) — episode length bottom-left, subtle grey `…` button bottom-right.
2. **Episode summary reading:** Tap summary text OR `…` → `Episode details` to open a draggable half-sheet (cards stay uniform height).
3. **Episode `…` menu (4 items):** `Play from start`, `Episode details`, `Mark watched / unwatched`, `Show all episode files`.
4. **Episode progress bar:** Sleek rounded thin bar inset cleanly at bottom of card text area (no hard white line cutting across photo).
5. **Video Player Speed slider:** Smooth `GlasmioSlider` (`0.5×`–`2.0×`) with gentle snaps at `0.5 / 0.75 / 1.0 / 1.25 / 1.5 / 2.0×` + compact row below (`Default for all` / `Save for this file` / `Reset`).
6. **Portrait vs Landscape Player bar:** Portrait uncluttered (`X` + compact Volume top, Lock bottom-left, `1×` + `…` bottom-right with Audio/Subtitles inside `…`); Landscape (`>= 480 dp`) adds dedicated `CC` and `Audio` pills.
7. **Split `About` + `Ratings` cards:** Horizontal snap row — `About` card (`~84%` width) on left with peeking edge of `Ratings & Insights` on right (tapping opens full `RatingsDetailSheet` half-sheet).
8. **Idle Search behavior:** Always keep sleek `44.dp` bottom-docked `[Search bar] [×]` capsule even after closing keyboard; `×` collapses back into the merged 4-tab dock. `mergeSearchIntoDock` defaults to `true`.
9. **TVmaze attribution:** Remove from all 3 Cast & Crew / title page spots; place one quiet credit line inside **Settings → About & Third-Party Notices**.
10. **Home hero swipe:** Fast, silky slide + crossfade with zero dark dividing seam.
11. **Sheet sizing:** Short sheets (`Synopsis`, `Episode details`, single actor bio, `Choose local poster`, `Ratings`, `Edit Profile`) = draggable half-sheets (`Medium`, `skipPartiallyExpanded = false`); long forms (`Settings`, `Add-ons & APIs`) = taller full sheets.
12. **Repo learning (`/learn`):** Slim `AGENTS.md` (307 KB → `< 8 KB`!), archive full history verbatim, add `docs/LEARNINGS_AND_VISION.md` + 3 `.agents/skills/` runbooks.

---

## 3. Complete Blind-Spot Triage (Pass 1 + Pass 2)

| # | Blind Spot Found | Status | Batch |
|---|---|---|---|
| B1 | **`Edit Profile` sheet missing `.verticalScroll(editScroll)`** (`ProfileMenu.kt:94-129`) — blur never activates & clips with keyboard / `1.15x` font! | **Fix in Phase 5** | `5C` |
| B2 | **Duplicate Rotten Tomatoes pills** (`AddonTitleEnricher.kt:130-133` vs `212-215`: `"RT"` vs `"Rotten Tomatoes"`) | **Fix in Phase 5** | `5A` |
| B3 | **24h TTL expiry wipes cached ratings to `[]`** (`AddonTitleEnricher.kt:103-107`) | **Fix in Phase 5** | `5A` |
| B4 | **Offline/airplane mode stalls up to 3×10s per title** (no `ConnectivityManager` check in `AddonTitleEnricher`) | **Fix in Phase 5** | `5A` |
| B5 | **`org.json` `"null"` string trap** (`StoreListing.kt:602,622-624,642-644,654`) | **Fix in Phase 5** | `5A` |
| B6 | **`Season 0` (Specials) opens by default** (`Cinema.kt:2219` uses `minOfOrNull`) | **Fix in Phase 5** | `5D` |
| B7 | **Duplicate local episode files null out ALL episode metadata & play button** (`Cinema.kt:2481-2504`) | **Fix in Phase 5** | `5D` |
| B8 | **`Awards` hidden when ratings are empty** (`Cinema.kt:2630,2639`) + `rtCriticsState` (Certified Fresh) dropped | **Fix in Phase 5** | `5A` / `5D` |
| B9 | **`PlayerAppearance.decode()` falls back to `CYAN` instead of constructor default `BLUE`** (`PlayerAppearance.kt:107`) | **Fix in Phase 5** | `5C` |
| B10 | **Search lacks `BackHandler` clear + `ImeAction.Search` + `SoftwareKeyboardController.hide()`** (`Cinema.kt:916,1504,1713`) | **Fix in Phase 5** | `5C` |
| B11 | **Font scale `1.15x` clipping** in `CinemaSearchField`, recents card (`92.dp`), `EpisodeCard` exact `height(...)`, `RatingBadges` (`22.dp`) | **Fix in Phase 5** | `5C` / `5D` |
| B12 | **Touch target `< 48.dp`** on `SeasonEpisodeRatingStrip` chips (`AdaptiveRatingsBento.kt:134-141`) & missing `Role.RadioButton` on `HeroPresentationSheet` rows (`Cinema.kt:3067,3075`) | **Fix in Phase 5** | `5C` / `5D` |
| B13 | **`Diagnostics & Privacy` renders blank if `onCopyDiagnostics == null`** (`Cinema.kt:3499`) | **Fix in Phase 5** | `5C` |
| B14 | **Dead `if (showCredits)` branch inside `showLanguages`** (`Cinema.kt:2948-3050`) | **Fix in Phase 5** | `5C` |
| B15 | **`LocalVideoArtworkCache.kt` single `decodeGate` blocks cache hits & `usageForTree`** + orphan `.bak` files | **Fix in Phase 5** | `5A` |
| B16 | **All 12 `data/metadata/*` HTTP clients lack byte caps, pooled OkHttp, and `followRedirects = false`**; `OmdbDetails` retains `rawJson` | **Fix in Phase 5** | `5A` |
| B17 | **Redirect gap in `PlayerApplication.kt:46`** (`assets.fanart.tv`/`image.tmdb.org` allow 10 arbitrary redirects) | **Fix in Phase 5** | `5A` |
| B18 | **Player side sliders fight Android back gesture** (zero `systemGestureExclusion`) | **Fix in Phase 5** | `5E` |
| B19 | **Player `PlayerScrubBar` commits seek on cancelled gesture (`finally`) + lacks `setProgress` semantics & haptics** | **Fix in Phase 5** | `5E` |
| B20 | **Player `keepScreenOn = isPlaying` dims screen while paused/buffering/menu open** | **Fix in Phase 5** | `5E` |
| B21 | **Player Subtitle delay lacks `±100 ms` fine stepper buttons** on narrow menu panel | **Fix in Phase 5** | `5E` |
| B22 | **Player `Rotate` button doesn't indicate Locked vs Auto state** | **Fix in Phase 5** | `5E` |
| B23 | **Duplicate `OnFrameMetricsAvailableListener`** (main looper + `playback-frame-metrics` `HandlerThread`!) | **Fix in Phase 5** | `5B` / `5E` |
| B24 | **`CinemaScrollEdge.kt:79-93` missing API-level check inside `cinemaArtworkRunout`** (`minSdk=31` safe for S, keep guard explicit) | **Fix in Phase 5** | `5B` |
| B25 | **AMOLED pure black inconsistency** (`Panel #2B2B2D` & `Ink` hardcoded even when `amoledBackgrounds = true`) | **Fix in Phase 5** | `5C` |
| B26 | **TVmaze/Wikimedia notices UI missing** (`strings.xml` + `About & Updates` only has `"Updates"`) | **Fix in Phase 5** | `5C` |
| B27 | **Picture-in-Picture (PiP)**, deleting unused `LocalLibraryScreen.kt` / `FolderSetupScreen.kt`, replacing remaining Material `AlertDialog`s in rare settings sub-dialogs (`ImdbRatingsSettings`, `SubDlSettings`, `PortableBackupSettings`) | *Deferred (Phase 6 optional)* | — |
| B28 | **Unify `AGENTS.md` (307 KB → `< 8 KB`!), `docs/LEARNINGS_AND_VISION.md`, `.agents/skills/`** | **Include in `5F`** | `5F` |

---

## 4. Detailed Atomic Implementation Batches

### Batch 5A — Metadata Reliability, Artwork Caching, Episode Durations & Coil Hygiene

**Files:**
- `[NEW]` `app/src/main/java/com/mangoloads/player/network/SharedMetadataHttp.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/network/ArtworkNetworkPolicy.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/PlayerApplication.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/AddonTitleEnricher.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/data/metadata/{FanartApiClient,MdblistApiClient,OmdbApiClient,AppleItunesApiClient,CinemetaApiClient,ImdbSuggestApiClient,IntroDbApiClient,SubdlApiClient,TmdbApiClient,TraktApiClient,TvmazeApiClient,WikipediaApiClient}.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/library/StoreListing.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/library/LocalVideoArtworkCache.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` (`rememberCinemaArtwork`, `CreditImage`, `DetailHeader`, `resumeFrame` decode)
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt` (`CinemaTitleMark`)
- `[NEW]` `app/src/main/java/com/mangoloads/player/ui/cinema/EpisodeDurationProbeQueue.kt`
- `[NEW]` `app/src/main/java/com/mangoloads/player/ui/cinema/ArtworkPrefetchQueue.kt`
- `[NEW]` `app/src/test/java/com/mangoloads/player/ui/cinema/Phase5MetadataTest.kt`

**Exact Micro-Steps:**
1. **Create `SharedMetadataHttp.kt`:**
   - Single pooled `OkHttpClient` (`connectTimeout = 6 s`, `readTimeout = 8 s`, `followRedirects(false)`, `retryOnConnectionFailure(true)`).
   - Provide `fun readBoundedUtf8(stream: InputStream, maxBytes: Int): String` (reads in 8 KiB chunks, throws `IOException("Response exceeded cap")` if `total > maxBytes`).
   - Provide `fun isOnline(context: Context): Boolean` using `ConnectivityManager.getNetworkCapabilities(activeNetwork)?.hasCapability(NET_CAPABILITY_INTERNET) == true`.
   - Maintain thread-safe **privacy-safe** per-provider metrics map (`ConcurrentHashMap<String, ProviderNetStats>`) with fixed enum keys: `cinemeta`, `tvmaze`, `wiki`, `tmdb`, `fanart`, `mdblist`, `trakt`, `omdb`, `subdl`. Counters: `requests`, `memHits`, `diskHits`, `coalesced`, `http2xx`, `http4xx`, `http5xx`, `timeouts`, `ioErrors`, `parseErrors`, `lastStatus`, `bytesRead`, `totalLatencyMs`. (NO URLs, titles, or keys stored!)
2. **Update all 12 `data/metadata/*.kt` clients** (replace raw `HttpURLConnection` + unbounded `.readText()` / `.readBytes()` lines listed below with `SharedMetadataHttp.getBounded` / `postJsonBounded`, `maxBytes = 2_097_152` for metadata JSON, `4_194_304` for SubDL ZIP/SRT):
   - `AppleItunesApiClient.kt:33`, `CinemetaApiClient.kt:42`, `FanartApiClient.kt:82`, `ImdbSuggestApiClient.kt:35`, `IntroDbApiClient.kt:92`, `MdblistApiClient.kt:116`, `OmdbApiClient.kt:37`, `SubdlApiClient.kt:113`, `TmdbApiClient.kt:143`, `TraktApiClient.kt:31`, `TvmazeApiClient.kt:47`, `WikipediaApiClient.kt:128`.
   - In `OmdbApiClient.kt:69`: change `rawJson = body` to `rawJson = ""` (stops retaining raw JSON in memory). Also preserve `boxOffice` / `imdbVotes` cleanly in `AddonTitleEnricher` if present.
   - In `MdblistApiClient.kt`: preserve `rtCriticsState` (Certified Fresh / Fresh / Rotten) inside `AddonRatingEntry.note`.
3. **Fix `AddonTitleEnricher.kt`:**
   - Add `val thumbUrl: String? = null` to `AddonTitleMetadata` (`:34-53`). At `:115`, store `FanartApiClient.pickBestThumb(...)` into **`thumbUrl`**, NOT `posterUrl`! (Stops 16:9 `moviethumb` from shadowing portrait `listing?.poster`!)
   - Enable Fanart.tv for TV shows (`!isSeries` guard at `:110`): when `isSeries && wantFanart`, look up `tvdbId` via `TvmazeApiClient.lookupByImdb` (cached) and call `FanartApiClient.fetchTv(tvdbId, ...)`, picking `hdtvlogo`/`clearlogo` and `showbackground` using `FanartApiClient.previewUrl()` for compact high-quality sizes where appropriate!
   - Deduplicate Rotten Tomatoes (`:130-133` vs `:212-215`): normalize `"RT"` → `"Rotten Tomatoes"` in `parseMdblistRatings` AND dedupe case-insensitively in `Cinema.kt:2128`!
   - Fix TTL expiry wiping ratings (`:103-107`): seed `ratings` from `cached?.ratings` instead of empty `LinkedHashMap()`, and only replace a source's entry when a fresh non-empty response arrives.
   - Add `if (!SharedMetadataHttp.isOnline(context)) return cached` right after disk load (eliminates 30 s offline stalls!).
   - Add `inFlight = ConcurrentHashMap<String, CompletableDeferred<AddonTitleMetadata?>>()` coalescing so concurrent callers (`FeaturedPager` + `TitlePage`) share **one** network fetch.
   - Add global `fetchGate = Semaphore(1)` (or `Mutex`) serializing network enrichment one-by-one.
   - Guard `saveDiskCache()` (`:275-306`) with `diskMutex = Mutex()`, write to `File("$CACHE_FILE.tmp")` then `renameTo(target)`, skip writing if unchanged, and keep LRU eviction (use `LinkedHashMap` ordered by `fetchedAtMs`, NOT arbitrary `ConcurrentHashMap.entries.take(200)`).
   - Warm `ensureDiskLoaded(context)` lazily inside `peek(imdbId, context)` on IO if not yet loaded, and add `config.fanartProjectKey` to `rememberAddonTitleMetadata` `produceState` keys (`:317`).
4. **Fix *Bugonia* 4–5 s reload + redirect policy + Coil metrics (`PlayerApplication.kt`, `ArtworkNetworkPolicy.kt`, `CinemaMetadataPolicy.kt`):**
   - **DO NOT weaken `ArtworkNetworkPolicy.kt`** for unreviewed hosts; instead, extend `rejectAddonRedirect(finalHost)` to restrict `assets.fanart.tv` and `image.tmdb.org` to their own allowlisted hosts (no arbitrary 10-hop redirects!), AND keep `ArtworkNetworkPolicyTest` passing verbatim!
   - Add a tiny session-scoped `FailedArtworkUrls` (`Collections.newSetFromMap(ConcurrentHashMap())`, max 256 entries) in `Cinema.kt`: if `upgradeMetaHubPosterUrl(...)` (`/poster/large/`) fails to load, record it as failed and **immediately** try `/poster/medium/` → `/poster/small/` fallback URLs (so *Bugonia* never stalls 4–5 s on repeat opens!).
   - Raise `HeroArtworkContinuity` cache (`Cinema.kt:1818-1828`) from `2` → `8` titles.
   - In `PlayerApplication.kt:57-72`: attach `OkHttpClient` timeouts (`6 s` connect, `8 s` read) and a zero-PII Coil `EventListener` incrementing integer counters (`hits`, `misses`, `evictions`, `decodeCount`, `totalDecodeMs`, `maxDecodeMs`, `rgb565Count`, `argb8888Count`, `oversizedCount`). Keep `allowRgb565` default `false` (logos & cinema gradients stay clean ARGB_8888!).
   - Add explicit `.size(widthPx, heightPx)` on `AsyncImage` requests in `CreditImage` (`88.dp`), `EpisodeCard` (`width × imageHeight`), shelf posters, and `DetailHeader` (kills huge 24 MiB decodes!).
   - In `Cinema.kt:1883-1885`: decode Continue Watching `resumeFrame` JPEG with `BitmapFactory.Options` two-pass `inSampleSize` matching card pixel size.
   - In `Cinema.kt:3241-3242`: build hero candidate list with `listing?.poster` **kept as fallback** after any verified portrait `addonMeta?.posterUrl` (never drop `listing?.poster`!).
   - Fix *Raaz* / logo gating (`Cinema.kt:1927-1947, 3232-3283`): keep transparent logo allowed once decoded and passing `isTitleLogoArtwork`, even when hero falls back to landscape art (apply subtle bottom-left scrim in `CinemaTitleMark` for legibility).
   - **Canonical actor portrait dedup (`Cinema.kt:3186-3203`):** add `ActorPortraitRegistry` (`ConcurrentHashMap<String, String>` keyed by normalized lowercase actor name, preferring `original`/higher-width URLs over `medium`/240px thumbnails) so the same actor across multiple titles reuses **one** Coil cache key/URL!
5. **Fix `StoreListing.kt` parsing bugs (keep `catch (_: java.io.IOException)`!):**
   - Replace `video.optString("overview")` etc. (`:602, 622-624, 642-644, 654`) with helper `fun JSONObject.optNonNullString(key: String): String? = if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }`.
   - Widen `episodeRuntimeMinutes(raw: String)` (`:1185-1188`) to handle `"59"`, `59`, `"59m"`, `"59 min."`, `"1h 02m"`, and `"59 min"`!
   - Widen `strictEpisodeNumber` (`:243-247`) to parse numeric string `"1"` safely as integer `1` (still rejecting non-integer floats/text).
   - Deduplicate `(season, number)` inside Cinemeta `videos` parsing (`:594-631`) keeping the entry with richest metadata (synopsis + runtime + image).
   - Allow `archiveSeries` backfill of missing `factsVideoId`/`synopsis`/`durationMinutes` for existing cached v3 rows on explicit refresh.
6. **Create `EpisodeDurationProbeQueue.kt` & `ArtworkPrefetchQueue.kt`:**
   - `EpisodeDurationProbeQueue`: single-threaded FIFO (`Channel<ProbeItem>(UNLIMITED)`, 1 coroutine on `Dispatchers.IO`). Probes unplayed local episode files via `readLocalTrackFacts` (`LocalTrackFacts.kt:45-152`) one-by-one, saves `durationMs` in `SharedPreferences("episode_duration_cache")` keyed by `SHA-256(tree + "\u0000" + documentId + "\u0000" + modifiedMs + "\u0000" + sizeBytes)` (ZERO Room schema changes!). Exposes `StateFlow<Map<String, Long>>` so `EpisodeCard` displays `59 min` on **every** episode once probed.
   - `ArtworkPrefetchQueue`: single low-priority FIFO queue calling `context.imageLoader.enqueue(ImageRequest...)` (with explicit `.size(...)`) for upcoming episode stills, cast portraits, and hero posters one at a time.
7. **Fix `LocalVideoArtworkCache.kt`:**
   - Keep ALL constants/tokens required by `test_local_artwork.py`!
   - Move cache-hit file lookup (`:41-44`) **outside** `decodeGate.withLock` so hits return immediately without waiting for slow `MediaMetadataRetriever` decodes!
   - Add `Files.isSymbolicLink(file.toPath())` guard on `getOrCreate`, and include `.bak` cleanup inside `trimCache` (without altering `scopedCacheEntries` regex if tests expect it).
8. **Add `Phase5MetadataTest.kt`:** unit tests for `episodeRuntimeMinutes` (`"59"`, `"59m"`, `"1h 02m"`, `"59 min."`), `optNonNullString("null")`, RT dedup (`"RT"` vs `"Rotten Tomatoes"`), `thumbUrl != posterUrl`, MetaHub fallback URL builder, and actor canonical key dedup.

**Verify Batch 5A:**
```bash
python3 -m unittest discover -s scripts -p "test_*.py"
```
Commit: `fix(metadata,artwork): serialize enrichment, fix Bugonia reload & logos, probe episode durations, tune Coil`

---

### Batch 5B — GPU, Frame-Rate, Bidirectional Overscroll, Hero Crossfade & Zero-Alloc Draw

**Files:**
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/ArtworkOverscroll.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaScrollEdge.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt` (`FeaturedPager`, dots)
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` (`GlasmioOverscrollHost`, `OwnedTrailerHero` backdrop isolation, `remember(...)` hoisting, background `catalogueCounts`)
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/glass/AndroidGlassFrameBudget.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/player/PlaybackTransportMotion.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/player/PlaybackSideSlider.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/player/LiveVideoGlass.kt`

**Exact Micro-Steps:**
1. **`ArtworkOverscroll.kt`:**
   - Replace `Modifier.reserveArtworkPull(pull)` layout-time `minHeight` remeasure (`:108-113`) with a **pure `graphicsLayer`** modifier (scale slightly from `TransformOrigin(0.5f, 0f)` + subtle `translationY` when pulled down — **zero relayouts per frame!**).
   - Remove unused dead code `zoomArtworkOnPull` only after checking zero callers remain (or fold the `graphicsLayer` zoom directly into it!).
   - Stop clamping negative bottom overscroll to `0f` (`:56`), OR delegate both top & bottom elastic bounce cleanly to Water's **`GlasmioOverscrollHost`** wrapping Home (`Cinema.kt:1147`) and Details (`Cinema.kt:2311`) so `rememberGlasmioFlingBehavior()` actually activates!
2. **`CinemaScrollEdge.kt`:**
   - Keep `CinemaHeroBackground(` BEFORE `cinemaArtworkRunout(` (`test_additional_a_hero_contract.py:40`).
   - Add explicit `if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S)` guard inside `cinemaArtworkRunout` (`:79-93`).
   - **Massive GPU win:** Instead of recording **3 full-size `GraphicsLayer`s + 2 blur `RenderEffect`s + 2 `saveLayer`s** on EVERY mounted `FeaturedPager` page (`beyondViewportPageCount = 1` = up to 3 hero pages!), render the feather using a **single cached vertical gradient scrim** (zero `saveLayer`, zero blur pass on off-screen pager pages!), applying blur ONLY when `enabled` on the **settled active page** if `LocalGlassBudget` is `FULL` — and hoist `Brush.verticalGradient` via `remember(base, extent)` (`:56, 72`) so draw emits zero allocations!
3. **`CinemaPresentation.kt` (`FeaturedPager`, `:334, 381-392, 481-498`):**
   - Kill the sharp dividing seam on swipe! Remove `scaleX = 1f - absOffset * 0.14f` and `.clipToBounds()` shrinkage. Instead keep full width (`scaleX = 1f`), apply smooth overlapping parallax `translationX = pageOffset * size.width * 0.22f`, and fast clean dissolve:
     ```kotlin
     val t = absOffset.coerceIn(0f, 1f)
     alpha = 1f - (t * t * (3f - 2f * t)) // smoothstep 1 -> 0 with zero hard cliff
     zIndex(1f - t)
     ```
   - Hoist pager dot animations cleanly without allocating lambdas per frame.
4. **`Cinema.kt` (`OwnedTrailerHero` backdrop isolation & recomposition hygiene):**
   - Stop `OwnedTrailerHero` `TextureView` frames from re-blurring the entire outer `layerBackdrop` 30×/sec! When `trailerPlaying == true`, either keep `TitlePage` / `Home` outer `layerBackdrop` frozen on the crisp cached hero poster frame (preferred: zero Mali-G68 GPU spike, dock & chrome keep gorgeous colored glass!) while `OwnedTrailerHero` plays cleanly on top as a sibling layer outside `layerBackdrop`!
   - Wrap `visibleKeys`, `movies`, `shows` (`Cinema.kt:1330-1340`) in `remember(titles, tab, query, genre, hidden) { ... }`.
   - Cache `sharedPoster` lambda (`:1006-1018`) via `remember(...)`.
   - Pre-parse `MediaNameParser.parse(...)` once per catalogue entry outside `Poster` composition (`:1783-1789`).
   - Move `catalogueCounts` computation (`:487-494`) onto `Dispatchers.IO` inside the diagnostics copy coroutine.
   - Fix double `FIRST_DRAW_FRAME` metric read in `AndroidGlassFrameBudget.kt:45, 60`.
   - Note: avoid calling `rememberGlasmioMenuAnchorState()` shader prewarm inside every item of `LazyRow` (`Cinema.kt:1298, 1370`); keep prewarm light or screen-scoped.
5. **Zero-alloc draw loops in Player graphics:**
   - `PlaybackTransportMotion.kt:178, 348, 365-389`: cache `val skipPath = remember { Path() }`, `val polyPath = remember { Path() }`, and reusable `FloatArray` vertices instead of allocating `Path()`/`listOf()`/`zip()` every animation frame!
   - `PlaybackSideSlider.kt:144-152`: hoist `val speakerPath = remember { Path() }`.
   - `LiveVideoGlass.kt:51-54, 197`: track a `dirty` boolean and reuse a mutable `ArrayList<VideoGlassRegion>` snapshot instead of allocating `.values.toList()` + `.map { it.copy(...) }` on every frame!

**Verify Batch 5B:**
```bash
python3 -m unittest discover -s scripts -p "test_*.py"
```
Commit: `perf(cinema,player): add bidirectional overscroll, smooth hero crossfade, cut GPU blur & draw allocations`

---

### Batch 5C — Search Overhaul, Top Buttons, Popup Scroll Guard, Sheets, TVmaze & AMOLED

**Files:**
- `[MODIFY]` `app/src/main/AndroidManifest.xml`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/glass/PlayerAppearance.kt`
- `[NEW]` `app/src/main/java/com/mangoloads/player/ui/cinema/MenuScrollGuard.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt` (`ProfileButton`)
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/ProfileMenu.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/RatingsDetailSheet.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/AddonsSettingsScreen.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaConfirmEpisodeVersions.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaEditionPicker.kt`
- `[MODIFY]` `app/src/main/res/values/strings.xml`

**Exact Micro-Steps:**
1. **Fix Search Bar completely (`AndroidManifest.xml`, `PlayerAppearance.kt`, `Cinema.kt`):**
   - In `AndroidManifest.xml:32-35`, add `android:windowSoftInputMode="adjustNothing"` on `.MainActivity`. (Stops double-counting IME height — Search immediately hugs the top edge of the blurred keyboard with zero mid-screen floating!)
   - In `PlayerAppearance.kt:32` and `:116`: flip `mergeSearchIntoDock` default `false` → **`true`**, AND fix line `:107` accent decode fallback `AppearanceAccent.CYAN` → **`AppearanceAccent.BLUE`**!
   - Keep `detachTrailingItem = !mergeSearchIntoDock` unchanged in `CinemaDock.kt` (satisfies contract tests!).
   - In `Cinema.kt`:
     - Add explicit `var searchActive by rememberSaveable { mutableStateOf(false) }` (true when user taps Search tab/field; cleared ONLY when user taps `×` or presses Back!).
     - **Single unified bottom-docked Search capsule** (NO separate `if (ime)` top/bottom remount branches!): when `searchActive == true`, hide `CinemaDock` and display a sleek **`44.dp`** (`heightIn(min = 44.dp)`, NOT fixed `56.dp` — prevents `1.15x` font clipping!) Liquid Glass `[Search field] [×]` capsule docked at `Alignment.BottomCenter` with `.padding(bottom = if (ime) imeBottomDp + 8.dp else navBarBottomDp + 12.dp)` (animated smoothly with `animateDpAsState`!).
     - Behind the blurred keyboard: do NOT add any extra opaque scrim/box over the bottom half of the screen when `ime == true`! Keep `MainActivity` background neutral/transparent where keyboard samples so ColorOS blurred keyboard looks crystal clean.
     - Add `KeyboardActions(onSearch = { keyboardController?.hide() })` inside `CinemaSearchField` (`:1713`).
     - On `×` click (`:1504`): call `onChange("")`, `focusManager.clearFocus(force = true)`, `keyboardController?.hide()`, `searchActive = false` (smoothly morphs back into the merged 4-tab dock!).
     - Update `BackHandler` (`:916-924`): while `searchActive`, Back clears active keyboard/search cleanly before leaving the Search tab to Home!
     - Remove old `SearchFieldAnchor` top-of-`LazyColumn` slot on Search tab (fixes jumping to top when keyboard closes!).
2. **Fix Artwork Lookup Search Bar in Details (`Cinema.kt:2341-2359`):**
   - Stop passing `emptyBackdrop()`! Wrap Details' underlying content in a non-recursive sibling capture (strictly **outside** the lookup row itself — never self-sample!) and pass that real `backdrop` into `CinemaSearchField` AND `"Search Cinemeta"` `GlasmioButton` (`sampleBackdrop = true`). Change `"Search Cinemeta"` button to `GlasmioButtonSize.Large`.
3. **Create `MenuScrollGuard.kt` (fixes Season / popup menus scrolling away while dismissing!):**
   ```kotlin
   @Stable
   internal class MenuScrollGuard {
       private var blockUntilMs = 0L
       var anyMenuExpanded by mutableStateOf(false)
       fun notifyClosing(durationMs: Long = 320L) {
           blockUntilMs = android.os.SystemClock.uptimeMillis() + durationMs
       }
       val nestedScrollConnection = object : NestedScrollConnection {
           override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
               if (source != NestedScrollSource.UserInput) return Offset.Zero
               val now = android.os.SystemClock.uptimeMillis()
               return if (anyMenuExpanded || now < blockUntilMs) available else Offset.Zero
           }
       }
   }
   ```
   Attach `.nestedScroll(menuScrollGuard.nestedScrollConnection)` to the Home `LazyColumn`, Details `LazyColumn`, and Episode `LazyRow`; call `menuScrollGuard.notifyClosing()` in `onExpandedChange(false)` on `SeasonSelector`, `EpisodeCard`, Continue Watching, and Details `More`! (Zero edits to `vendor/water`!)
4. **Top Chrome & Action Buttons Water Flex + Proper Heights:**
   - `ProfileButton` (`CinemaPresentation.kt:172-226`): add `.clip(CircleShape)` on outer clickable box (both fallback & main branch — kills squarish highlight!) and wrap with `GlasmioIconButton(nativeNavigationFlex = true, size = 48.dp, backdrop = ...)`!
   - Details `Back` (`Cinema.kt:2701-2708`) & `More` (`:2733-2745`): replace M3 `IconButton` with `GlasmioIconButton(nativeNavigationFlex = true, size = 48.dp, backdrop = backdrop)` (preserving `contentDescription = "Back to library"` and `"More"` + `.glasmioMenuAnchor`).
   - Continue Watching `...` (`Cinema.kt:1299-1318`): replace M3 `IconButton` with `GlasmioIconButton(nativeNavigationFlex = true, size = 40.dp)` (keep `48.dp` min touch target!), shrink **`menuWidth = 264.dp` → `156.dp`**, and set **`destructive = true`** on `GlasmioMenuItem(removeLabel, ...)` (renders red!).
   - Slim Buttons → **`GlasmioButtonSize.Large` (`50.dp`)**:
     - `ProfileMenu.kt:131-136` (`Edit Profile` **`Done`**)
     - `Cinema.kt:3525` (`Copy Full`), `Cinema.kt:3539` (`Delete Diagnostic History`)
     - `Cinema.kt:2348` (`Search Cinemeta`), `Cinema.kt:3657-3658` (`Confirmation` Cancel/Confirm)
     - `AddonsSettingsScreen.kt:309, 316` (`Export/Import JSON`), `CinemaConfirmEpisodeVersions.kt:119`, `CinemaEditionPicker.kt:174`
5. **Fix `Edit Profile` bug + Universal Draggable Half-Sheets:**
   - **`ProfileMenu.kt:94-129`:** Attach **`.verticalScroll(editScroll)`** to the `Column` inside `Edit Profile` (fixes dead top-bar blur & keyboard/`1.15x` font clipping!).
   - Convert **`Edit Profile`**, **`RatingsDetailSheet`**, **`showCredits` single-person view** (`Cinema.kt:2924-2945`), and **`CinemaPosterActionSheet`** (`Cinema.kt:3681-3706`) to draggable half-sheets using `rememberGlasmioSheetState(skipPartiallyExpanded = false, initialValue = GlasmioSheetValue.Medium)` with `fitContent = false`. Keep `Settings` and `Add-ons & APIs` tall/full.
   - Delete dead duplicated `if (showCredits)` branch inside `if (showLanguages)` (`Cinema.kt:2948-3050`).
6. **TVmaze Attribution Relocation + Settings/Diagnostics/AMOLED/A11y Polish:**
   - Remove `TvMazeCreditSource(...)` calls at `Cinema.kt:2627, 2896, 2999`.
   - In `strings.xml`: add `about_credits_heading` (`"Third-Party Notices & Credits"`), `about_tvmaze_credit` (`"Series cast and crew credits are provided by TVmaze (CC BY-SA 4.0)."`), `about_wikimedia_credit` (`"Film portraits are sourced from Wikimedia Commons under their respective open licenses; metadata via Wikidata (CC0)."`), and change `diagnostics_section_title` (`:21`) from `"Diagnostics"` → `"Diagnostics & Privacy"` so header matches the row!
   - Render those quiet notice links inside **Settings → About & Updates** (`Cinema.kt:3567-3575`, explicit tap opens `https://www.tvmaze.com/api`).
   - Fix `Cinema.kt:3499` so `Delete Diagnostic History` stays visible even if `onCopyDiagnostics == null`.
   - Consolidate stray `"Copy Diagnostic Report"` lines so they only appear inside `Diagnostics & Privacy` (except crash-recovery overlay when `protection.suspended`).
   - Replace hardcoded `Ink` / `Panel` surface colors inside `Cinema.kt` cards/recents/lookup/hidden/credits and `EpisodeCard.kt` with `pageInk` / `cinemaPanelColor(appearance.amoledBackgrounds)` (`#121214` on AMOLED, `#2B2B2D` otherwise).
   - Add `Role.RadioButton` + `selectable` to `HeroPresentationSheet` rows (`Cinema.kt:3067, 3075`); change recents card `height(92.dp)` (`:1190`) to `heightIn(min = 92.dp)`.

**Verify Batch 5C:**
```bash
python3 -m unittest discover -s scripts -p "test_*.py"
```
Commit: `fix(ui,search,sheets): dock search at bottom with adjustNothing, Water flex chrome, half-sheets, scroll guard & TVmaze notices`

---

### Batch 5D — Exact iPad Apple TV Episode Cards, EpisodeDetailsSheet & Split About/Ratings

**Files:**
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/EpisodeCard.kt`
- `[NEW]` `app/src/main/java/com/mangoloads/player/ui/cinema/EpisodeDetailsSheet.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` (`SeasonSelector`, default season selection, duplicate episode handling, `EpisodeCard` callsite, split `About`/`Ratings` snap row)
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/AdaptiveRatingsBento.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/cinema/RatingBadges.kt`

**Exact Micro-Steps:**
1. **Redesign `EpisodeCard.kt` to match iPad Apple TV (`IMG_0464.jpg` & `IMG_0465.jpg`):**
   - **REMOVE** the `-24.dp` M3 `LinearProgressIndicator` (`:61-63`)! (Kills the hard white horizontal line!)
   - Seamless gradient from 16:9 still straight into dark card body (`0f to Transparent, 0.58f to Transparent, 1f to cardColor`).
   - Change fixed `height(...)` slots (`:44-47, 67, 93, 97, 101`) to `heightIn(min = ...)` so `1.15x` font scale never clips!
   - Exact card order inside padded dark body:
     1. `EPISODE $number` uppercase subtle label (`Muted`, `labelSmall`, letterSpacing `0.6.sp`)
     2. Title (`titleMedium`, `maxLines = 2`, ellipsis)
     3. Synopsis (`bodySmall`, `Muted`, `maxLines = 2`–`3`, **tappable → calls `onDetails()`**!)
     4. Bottom row (`verticalAlignment = Alignment.CenterVertically`):
        - **Bottom-left:** episode length (`"$it min"`, from `durationMs` or `EpisodeDurationProbeQueue` or `episode?.durationMinutes`, subtle `Muted`) + tiny `"Watched"` check pill if marked watched!
        - **Bottom-right:** subtle grey **`…`** `GlasmioIconButton(nativeNavigationFlex = true, size = 36.dp)` with `48.dp` min tap area, anchoring a compact **`GlasmioMenu`** (`menuWidth = 216.dp`, `menuBackdrop = menuBackdrop`, `menuScrollGuard`):
          1. **`Play from start`** (`onPlayFromStart`)
          2. **`Episode details`** (`onDetails`)
          3. **`Mark watched` / `Mark unwatched`** (`onToggleWatched` — reuses existing `LocalWatchMarkStore` via `LibraryViewModel`!)
          4. **`Show all episode files`** (`onFiles`)
     5. If `progress != null && progress in 0.01f..0.98f`: sleek **3.dp rounded progress pill** inset cleanly inside the bottom of the text column (horizontal padding, `RoundedCornerShape(50)`, `Color.White.copy(alpha = 0.85f)` on `Color.White.copy(alpha = 0.16f)` track — ZERO line across the photo!).
2. **Create `EpisodeDetailsSheet.kt`:**
   - Draggable half-sheet (`rememberGlasmioSheetState(skipPartiallyExpanded = false, initialValue = GlasmioSheetValue.Medium)`, `fitContent = false`, `PlayerSheetGlassColors`).
   - Shows 16:9 episode still banner (with gradient fade), `Season S · Episode E`, title, runtime + watched badge, full scrollable synopsis, and Water `GlasmioButtonSize.Large` CTA row: `Play` / `Play from start` + `Mark watched / unwatched` + `Show files`.
3. **Fix Season / Episode blind spots in `Cinema.kt`:**
   - **Season 0 default bug (`:2219`):** change `localEpisodes.keys.minOfOrNull { it.first }` to `localEpisodes.keys.map { it.first }.filter { it > 0 }.minOrNull() ?: localEpisodes.keys.minOfOrNull { it.first }` (opens Season 1 instead of Specials!).
   - **Duplicate files hiding metadata (`:2481-2504`):** even when multiple local files exist for `(season, episode)`, **always keep `episode` metadata** (title/synopsis/still/duration) visible and tapping Play opens the existing edition picker instead of rendering a blank card!
   - **`SeasonSelector` (`:3316-3358`):** remove duplicated show poster icons on every season row; use clean season labels + active checkmark + `.cinemaGlass(menuBackdrop, useGlass)` pill anchor (with `GlasmioIconButton`/flex feel).
4. **Split `About` + `Ratings & Insights` horizontal snap row (`Cinema.kt:2630-2657`, `AdaptiveRatingsBento.kt`, `RatingBadges.kt`):**
   - Replace the single stacked `About` card with `LazyRow(flingBehavior = rememberSnapFlingBehavior(snapState), contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp))`:
     - **Card 1 (`width = (screenWidth - 52.dp).coerceAtMost(380.dp)` — ~84% viewport width):** `About` (title, genre tags, compact gold IMDb badge, expandable synopsis tapping into `CinemaSynopsisSheet`).
     - **Card 2 (same width — peeking cleanly on right edge!):** `Ratings & Insights` — bold gold IMDb badge + vote count, all active add-on ratings (deduplicated RT / Metacritic / TMDB / Letterboxd / Trakt) with sleek **mini horizontal score bars**, Certified Fresh/Rotten note if present, awards banner (even if ratings list is empty! Fixes Blind Spot B8!), and `"Tap for full breakdown"` footer opening `RatingsDetailSheet` half-sheet!
   - `AdaptiveRatingsBento.kt:134-141`: ensure `SeasonEpisodeRatingStrip` chips have `heightIn(min = 48.dp)` and `Role.Button`.
   - `RatingBadges.kt:99, 134, 153`: change fixed `height(22.dp)` to `heightIn(min = 22.dp)`.

**Verify Batch 5D:**
```bash
python3 -m unittest discover -s scripts -p "test_*.py"
```
Commit: `feat(episodes,details): iPad Apple TV episode cards, details half-sheet, watch toggle & split About/Ratings`

---

### Batch 5E — Full Video Player Water Flex Remake, Morphing Anchored Menus & Speed Slider

**Files:**
- `[NEW]` `app/src/main/java/com/mangoloads/player/ui/player/WaterPlayerFlex.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/player/LocalPlayerScreen.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/player/PlaybackTransportMotion.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/player/PlaybackSideSlider.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/player/PlayerCaptionSettingsSheet.kt`

**Exact Micro-Steps (guard EVERY contract test in Section 1!):**
1. **Create `WaterPlayerFlex.kt`:**
   - Replicates Water's `nativeNavigationFlex = true` feel over `LiveVideoGlass` without capturing video in `layerBackdrop`:
     - Press spring: `dampingRatio = 0.625f, stiffness = 560f` (subtle directional squash/stretch + scale `0.94f`, soft moving radial specular highlight anchored at press point + subtle rim boost).
     - Release spring: `dampingRatio = 0.42f, stiffness = 340f` (authentic rubbery Water overshoot!).
     - Respects `reduceMotion`.
     - Fires subtle `HapticFeedbackType.TextHandleMove` / `VIRTUAL_KEY` on tap/toggle!
2. **Apply `waterPlayerFlex` to EVERY Player control:**
   - `X` Close (`:2953-2963`), `Lock` (`:2615-2620`), **`Unlock`** (`:2567-2572` — previously zero animation!), `CC` (`:2623-2628`), `Audio` (`:2629-2634`), `1×` Speed (`:2641-2646`), `…` Options (`:2647-2651`), `Skip Intro` (`:1635-1683`), `Next Episode` (`:1684-1714`), `PlayerTransportCluster` (`-10s`, `Play/Pause`, `+10s`), and mute icon in `PlaybackVolumeControl`.
   - Give `gestureLabel` pill (`:1715-1719`) crisp translucent glass styling + directional seek icon (`« 10s` / `10s »`).
   - **Keep `PlaybackChromeHost(` call count EXACTLY 2** (`test_additional_b_shared_player.py:28`)!
   - **Do NOT delete `PlayerSpeedButton`, `PlayerFullscreenButton`, `PlayerResizeButton`** (used by `PreviewUiAndroidTest.kt`).
3. **Separate Anchors + True Morph-From-Button `PlayerMenuPanel`:**
   - Add `speedAnchor = remember { PlayerMenuAnchor() }` and `moreAnchor = remember { PlayerMenuAnchor() }`; attach `.capturePlayerMenuAnchor(speedAnchor)` specifically to the **`1×`** button and `.capturePlayerMenuAnchor(moreAnchor)` specifically to **`…`** (pass `activeAnchor = if (menu == PlayerMenuPage.SPEED) speedAnchor else moreAnchor` to `PlayerMenuPanel(menuAnchor = activeAnchor, ...)` — preserves `PlayerMenuPanel(menuAnchor` contract check in `test_batch8_presentation_contract.py:40`!).
   - Replace `tween(300)` scale/offset animation inside `PlayerMenuPanel` (`:3162-3250`) with Water-parity morph spring (`spring(dampingRatio = 0.80f, stiffness = 438f, visibilityThreshold = 0.001f)`), interpolating **exact window rect + corner radius** smoothly from `activeAnchor.bounds` → compact anchored target panel **directly above the tapped button** (NOT floating mid-screen!). Every animated frame automatically keeps `LiveVideoGlassView`'s frosted OES patch rect synced!
   - Keep `PlayerMenuPage.AUDIO, PlayerMenuPage.SUBTITLES -> PlayerTrackSelectionSheet(` intact (`test_glass_integration.py:151`) and `slideInVertically`/`slideOutVertically` intact (`test_glass_integration.py:131-132`).
4. **Replace tall `PlayerMenuPage.SPEED` list (`:2099-2215`) with Sleek Liquid Glass Speed Slider:**
   - Compact `264.dp` wide glass capsule directly above the `1×` button:
     - Top readout row: `"Speed"` label + bold live tabular value (`"1.25×"`).
     - **Water `GlasmioSlider`:**
       ```kotlin
       val stops = remember { listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f) }
       val ticks = remember {
           stops.map { GlasmioSliderTrackConfiguration.Tick((it - 0.5f) / 1.5f) }
       }
       GlasmioSlider(
           value = sliderSpeed,
           onValueChange = { raw ->
               val snapped = stops.firstOrNull { kotlin.math.abs(it - raw) <= 0.045f } ?: ((raw * 20f).roundToInt() / 20f)
               if (snapped != sliderSpeed) {
                   sliderSpeed = snapped
                   if (snapped in stops) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                   transport.setSpeed(snapped)
               }
           },
           valueRange = 0.5f..2.0f,
           backdrop = emptyBackdrop(), // Safe: never capture VideoSurface in layerBackdrop!
           trackConfiguration = GlasmioSliderTrackConfiguration(
               ticks = ticks,
               allowsTickValuesOnly = false,
               neutralValue = (1.0f - 0.5f) / 1.5f,
           ),
           modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
       )
       ```
     - Compact bottom chip row: `All videos` (set default) · `This file` (save edition) · `Reset` (only enabled when non-default).
5. **Enhance `PlayerScrubBar` (`:2771-2871`) + remove dead code (`:2718-2726, 2874-2910`):**
   - Add rubber-band endpoint stretch (`overscroll`), translucent glass lens thumb rim/specular highlight, haptic tick at 0% / 100% / chapter marks, and full `ProgressBarRangeInfo` + `setProgress` Accessibility action.
   - **Fix cancellation bug (`:2833-2836`):** track `var cancelled = false`; only commit `latestFinish(lastTarget)` if `!cancelled`!
   - Keep `PlaybackSideSlider` (`pointerInput` before `.graphicsLayer {`, `test_player_side_adjustment.py:9`) and add `Modifier.systemGestureExclusion()` on side volume/brightness drag strips (prevents fighting Android back gesture!).
6. **Remaining Player Blind-Spot Polish:**
   - **Subtitle delay stepper:** add compact `−100 ms` / `+100 ms` glass buttons flanking the delay slider (preserve all `test_subtitle_timing.py` tokens!).
   - **Rotate lock indicator:** label `"Rotation: Auto"` vs `"Rotation: Locked"` inside `PlayerMenuPage.MORE`.
   - **`keepScreenOn`:** keep screen on while `isPlaying || isBuffering || menu != null`.
   - **Single `HandlerThread` reuse:** reuse `playback-frame-metrics` or remove duplicate listener (read metrics from `AndroidGlassFrameBudget` during playback so only **one** `OnFrameMetricsAvailableListener` runs per frame!).
   - **Guard `PlayerView.update` (`:1393-1476`):** skip `SubtitleView` padding/style/size writes when inputs didn't change!

**Verify Batch 5E:**
```bash
python3 -m unittest discover -s scripts -p "test_*.py"
```
Commit: `feat(player): Water flex controls, anchored morph menus, Speed slider & gesture/a11y polish`

---

### Batch 5F — Diagnostics v8, Repo Learning (`learning_proposal.md`), Tests & Signed Release

**Files:**
- `[MODIFY]` `app/build.gradle.kts` (inject `WATER_PIN_LABEL` via `buildConfigField`)
- `[NEW]` `app/src/main/java/com/mangoloads/player/ui/library/DiagnosticCollectorsV8.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/library/{AndroidAppAtoZDiagnostic,AppAtoZDiagnostic,ScanDiagnostics,DiagnosticTimeline,FrameDeadlineSamples}.kt`
- `[MODIFY]` `app/src/main/java/com/mangoloads/player/ui/glass/AndroidGlassFrameBudget.kt`
- `[NEW]` `app/src/test/java/com/mangoloads/player/ui/library/DiagnosticV8PrivacyTest.kt`
- `[MODIFY]` `.github/workflows/ci.yml` + `scripts/test_workflow_reliability.py` (add `'.agents/**'` to `paths-ignore`)
- `[APPLY]` Approved `learning_proposal.md` files (`AGENTS.md` slimmed, `docs/archive/AGENTS_LEDGER_ARCHIVE.md`, `docs/LEARNINGS_AND_VISION.md`, `.agents/skills/*/SKILL.md`, `docs/START_HERE.md`)

**Exact Micro-Steps:**
1. **Inject `WATER_PIN_LABEL` from `app/build.gradle.kts`:** read `vendor/water` submodule commit (or pinned constant `"v0.2.140 (ca4c25c)"` verified against `git -C ../vendor/water rev-parse --short=7 HEAD` with fallback).
2. **Create `DiagnosticCollectorsV8.kt` (annotated `@SuppressLint("RestrictedApi")` for `GlassTelemetry`):**
   - `captureGlassTelemetrySummary()`: reads `GlassTelemetry.snapshot()` (shader compiles/ms, RenderEffects, blur/chain effects, SDF builds native/fallback/ns, field bitmaps/bytes, morph draw/peak ns, live nodes/layers).
   - `captureThreadBuckets()`: classifies `Thread.getAllStackTraces().keys` strictly into fixed prefix buckets (`main`, `RenderThread`, `hwui`, `DefaultDispatcher`, `OkHttp`, `ExoPlayer`, `MediaCodec`, `GLThread`, `Binder`, `playback-metrics`, `other`) — discards raw names immediately!
   - `captureFdBuckets()`: inspects `Os.readlink("/proc/self/fd/$fd")` strictly in-memory to increment fixed enum buckets (`socket`, `pipe`, `eventfd`, `dmabuf_sync`, `ashmem`, `jar_apk_so`, `db_sqlite`, `saf_or_media`, `other`) — discards raw path string immediately!
   - `captureCoilStats()` + `captureAddonNetStats()` (from Batch 5A counters).
   - `captureRouteFrameBuckets()`: small ring buffers per route (`HOME`, `MOVIES`, `SHOWS`, `SEARCH`, `DETAILS`, `PLAYER_LIVE`, `PLAYER_DIRECT`) + separate `droppedReports` counter alongside worst ms (fixing `FrameDeadlineSamples.kt:18, 71` hiding dropped spikes!).
   - Add `GC delta` / `alloc rate MiB/s` and `Process.getStartElapsedRealtime()` startup milestone offsets (`appOnCreate`, `activityOnCreate`, `firstFrame`, `indexLoaded`, `heroReady`, `firstPlayerOpen`, `firstVideoFrame`) + `onTrimMemory` count/last level (override `onTrimMemory` in `PlayerApplication.kt`!) + `LiveVideoGlass` / `OwnedTrailerHero` / `cinemaArtworkRunout` active counts.
3. **Bump `ScanDiagnostics.kt:38` header to `"brrPlayer diagnostic report v8"`** and enforce strict regex allowlists in `AppAtoZDiagnostic.kt` for every new field.
4. **Add `DiagnosticV8PrivacyTest.kt`:** assert zero filenames/paths/URLs/API keys/raw exception messages pass allowlist validation, and test `GlassTelemetry` formatting + bucket regexes.
5. **Apply `learning_proposal.md`** (slim `AGENTS.md` to `< 8 KB`, archive full 307 KB ledger verbatim into `docs/archive/AGENTS_LEDGER_ARCHIVE.md`, add `docs/LEARNINGS_AND_VISION.md` + 3 `.agents/skills/` runbooks, update `docs/START_HERE.md`, add `'.agents/**'` to `ci.yml` `paths-ignore` + `test_workflow_reliability.py`).
6. **Final Verification & Signed Production Release:**
   ```bash
   # 1. Local contract tests
   python3 -m unittest discover -s scripts -p "test_*.py"

   # 2. Push directly to main & watch Android CI (~5 min)
   git push origin main
   gh run list --limit 3
   gh run watch <PUSH_RUN_ID> --interval 30

   # 3. Publish permanently signed ARM64 APK (~16 min)
   gh workflow run ci.yml --ref main -f publish_release=true -f run_device_tests=false -f instrumentation_test=""
   gh run list --workflow=ci.yml --limit 3
   gh run watch <RELEASE_RUN_ID> --interval 45

   # 4. Verify live release & update notes + 5-line tracker
   gh release view --json tagName,assets,publishedAt,url
   gh release edit <TAG> --notes "<plain-English investor summary>"
   ```
   Confirm SHA-256 + certificate + Obtainium asset name + emulator upgrade smoke passed before reporting done!

---

## 5. Risks & Mitigations

- **Compile drift on long files (`Cinema.kt`, `LocalPlayerScreen.kt`):** Edit in small contiguous chunks using `rg -n` anchor verification; push after each milestone or every 2 batches if you want quick CI checks.
- **Contract tests catching intentional improvements:** Only update the specific assertion in `scripts/test_*.py` inside the *same* commit when a change is intentionally superior (never delete safety/privacy/offline/NextLib assertions!).
- **Helium Low stalling on a subtle shader/API error:** If any single step fails twice, pause that step cleanly and share the exact compiler error line — do not loop blindly or modify `vendor/water`.
