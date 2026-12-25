# Master Architecture & Implementation Plan — Player UI Corrections & Water Integration

> **Revision:** 2 (Architectural Review & Hardening — 2026-12-24)
>
> **Role:** Principal UI & Android Architect blueprint for **Gemini Helium Low** to execute mechanically, one small task at a time.
>
> **Status:** Planning only. **Zero application code modified.** No APK published.
>
> **Source HEADs verified:** `Batmancpu/Player` `main` @ `c4a5ec0` (code inspected @ `e3af3d8`) · `Batmancpu/Water` `main` @ `f636f72`.
>
> **Hard rule:** Do **NOT** integrate Water's `glasmio-glass/` rendering engine (no C++ SDF, no AGSL refraction shaders, no mip pyramids, no union morphs) at this stage.

---

## 0. Architectural Decisions Resolved in Revision 2

1. **No Disposable Dock Work:** `MangoCinemaDock` (`112.dp` stretched oval) is **not** patched twice. Since the owner runs the Mango path on-device (`LocalConsumerGlass` enabled when `mangoMenus == true`), **one surgical geometry fix (`112.dp → 44.dp` circle)** is scheduled as an **isolated immediate hotfix ONLY if the owner ships before the unified Water dock**, OR skipped straight to the unified dock decision in **Phase 6** (Section 5.6 explicitly separates **Immediate Hotfix** vs **Future Unified Dock & Search Update** — never implemented twice!).
2. **Exact Owner Rating Colour Rule Preserved:**
   - **Web series (`isSeries == true`):**
     - `rating > 8.5` (strictly greater: `8.6`, `8.7`, `9.0`, etc.) → **green** (`Color(0xFF34C759)` / `#30D158`).
     - `rating < 7.5` (strictly less: `7.4`, `7.0`, etc.) → **normal white** (`Color.White`).
     - `7.5 <= rating <= 8.5` → **preserve existing presentation**.
   - **Distinct roles:** `"IMDb"` **logo lettering** stays **black (`Color(0xFF000000)`)** on `#F5C518` yellow; **numerical rating text** follows the colour rule above. **Flagged contrast note:** bright green (`#34C759`) on `#F5C518` yellow has low luminance contrast — the owner explicitly required green `> 8.5` and white `< 7.5`, so do **NOT** silently substitute a different colour. If legibility on the yellow pill needs adjustment later, ask the owner before altering it.
3. **True Blurred Backdrop for Info `(i)` & Header Buttons (NO Water Liquid Glass Engine):**
   - Player **already** depends on `io.github.kyant0:backdrop-android:2.0.2` (`app/build.gradle.kts:150`) and uses `com.kyant.backdrop.drawBackdrop` + `com.kyant.backdrop.effects.blur` inside `CinemaScrollEdge.kt:30–31, 58–64`.
   - Use **that existing `drawBackdrop` blur** (zero Water `glasmio-glass` import!) directly on `heroBackdrop` (for Hero `(i)`) and `backdrop` (for `<` / `...` on `TitlePage`).
   - **Fallback (API 29–30, `LocalReduceDynamicBlur.current`, or disabled blur):** translucent dark neutral `Color(0xB314161B)` + `0.5.dp` `Color.White @ 0.18f` hairline border.
4. **Proper Metadata & Room Integration (NO Raw Room Queries in Composables):**
   - `RichMetadataDao` (`RichMetadataEntities.kt:195–244`) currently has `getMetadata(tmdbId: Int, mediaType: String)` and **NO query by `imdbId` or `fileFingerprint`!**
   - Do **NOT** query Room directly from a composable! Add a single `suspend fun getMetadataByImdbId(imdbId: String)` query to `RichMetadataDao`, expose it through a thin repository/helper in `data/metadata/` (or `CinemaMetadataRepository`), call it once on `Dispatchers.IO`, and pass the resulting immutable UI fields down into `FeaturedPager` and `TitlePage`.
5. **Artwork Resolution, Transparent Logos & Memory Budget:**
   - TMDB `original` is **NOT** guaranteed to be 4K (it is simply the largest uploaded resolution, which could be 720p, 1080p, 4K, or an oversized 8K PNG).
   - Fanart.tv explicitly distinguishes `show4kbackground`/`movie4kbackground` (3840×2160) from `showbackground`/`moviebackground` (1920×1080).
   - Specify Coil decoding caps (`size(widthPx, heightPx)` matched to viewport) + `ArtworkDiskCache` persistence so oversized originals never spike RAM on 8 GB phones. Preserve all existing local/remote poster fallbacks.
6. **Letterbox Bars Root Cause Verified (`Cinema.kt:2313–2316`):**
   - Container is hardcoded `Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)...background(Color.Black))` with `AsyncImage(..., contentScale = ContentScale.Fit)`!
   - Bars can be **container-introduced** (e.g. 2.39:1 scope or 4:3 frame inside a black 16:9 box) **AND/OR baked into the decoded video frame**. Do **NOT** blindly switch to `ContentScale.Crop` universally — measure decoded aspect ratio from Coil's `onSuccess` state, clamp safely (`1.33f..2.39f`), and size the container to match!
7. **Unified Dock & Search State Model:** Defined explicitly in **Section 4** (single source of truth, active tab, collapse progress, search expansion, back stack, interruption, restoration).
8. **Clear Immediate vs Future Separation:**
   - **Phases 1–5 & 7** = **Immediate Executable Implementation Tasks** (independent, verified, non-disposable).
   - **Section 4 & Phase 6 (Task 6.2)** = **Next-Update Architecture Blueprint** (explicitly separated; do **NOT** execute as part of the immediate bugfix batch!).
9. **100% Verified Symbol Names & APIs:** Corrected previous typos against live source:
   - `WaterSymbol.ChevronLeft` (NOT `ChevronBack`) — `WaterSymbol.kt:16`
   - `WaterSymbol.Gear` (NOT `Gearshape`) — `WaterSymbol.kt:22`
   - `WaterIcon(symbol, contentDescription, modifier, size, tint)` — **NO `mirrored` parameter!** Auto-mirrors internally via `symbol.autoMirrored && isRtl` (`WaterIcons.kt:73`).

---

## 1. Screenshot-by-Screenshot Forensic Audit

All 6 owner screenshots verified against live Player source (`e3af3d8`) and Water source (`f636f72`).

| Screenshot | Screen & State | Reported Defects | Verified Source Blind Spots |
| --- | --- | --- | --- |
| `camera-photo-1.jpg` | Home Hero (`True Detective`), expanded dock (`PlayerGlassDock` build) | (1) `IMDb 8.8` clipped at bottom; poor readability. (2) Info `(i)` button looks flat grey instead of reflecting bluish hero. (3) Dock proportions/red pill wrong. | Cropped vertical poster text (`"IGHT COUNTR"`); opaque `#19181B` `cleanFooter` scrim covers bottom 36–60% of hero. |
| `camera-photo-2.jpg` | TitlePage (`True Detective`), scrolled to Cast / About / Information | (1) Flat grey header slab over cast portraits. (2) Duplicate IMDb in About (`IMDB 8.8` tile + yellow `IMDb 8.8` pill). (3) Needs **Ratings** heading, all available ratings, interactive detail view, and About order `1. Name → 2. Genre → 3. Ratings`. | `detailHeaderScrimAlpha` (`0.96f → 0.88f`) paints flat opaque charcoal **on top of** `CinemaScrollEdge` blur. |
| `camera-photo-3.jpg` | Home scrolled down, **collapsed dock** (`MangoCinemaDock` active) | (1) `Home` is an **elongated oval pill** (`112.dp × 50.dp`). (2) Search circle detached right. (3) Info `(i)` looks grey over bluish hero. (4) `IMDb 8.8` clipped at bottom. | `MangoCinemaDock.kt:72` hardcodes `compact = rect(0f, px(112))` — 2.24:1 oval instead of Water's 1:1 `44.dp` circle. Height `56.dp` vs Water `58.dp`. |
| `camera-photo-4.jpg` | Home at top, transitioning dock | `Home / Movies / Shows` + detached `Search`; `Home` pill distorts `Raaz` face. Cropped `"IIGHT COUNTR"`. | Two divergent dock implementations exist (`MangoCinemaDock` vs `PlayerGlassDock`). |
| `camera-photo-5.jpg` | TitlePage (`Raaz`), scrolled to local still / `Related` | Greyish slab around `Raaz`; `<` and `...` look like holes cut into a grey strip. | Black letterbox bars inside rounded 16:9 `Color.Black` container (`Cinema.kt:2313–2316`). |
| `camera-photo-6.jpg` | TitlePage (`Raaz`), scrolled to `Related` / `Trailers` / `Cast` / `About` | Unwanted `Trailers`, `Play online preview`, and `"Online previews are paused after a previous incident."` below `Related`. | `"ame from your local video"` peeks/collides under `Raaz` title text. `MB / MS / GD` cast placeholders are bright flat purple circles. |

---

## 2. Verified API & Asset Reference (Checked Against Live Repos)

| Item | Exact Verified Path & Symbol | Notes |
| --- | --- | --- |
| Back icon | `WaterSymbol.ChevronLeft` (`WaterSymbol.kt:16`, `R.drawable.ic_water_chevron_back`, `autoMirrored = true`) | Pass to `WaterIcon(WaterSymbol.ChevronLeft, "Back to library", size = 20.dp, tint = Color.White)`. **No `mirrored` arg!** |
| Overflow icon | `WaterSymbol.Ellipsis` (`WaterSymbol.kt:23`, `R.drawable.ic_player_more`) | `WaterIcon(WaterSymbol.Ellipsis, null, size = 20.dp, tint = Color.White)` |
| Info icon | `WaterSymbol.InfoCircle` (`WaterSymbol.kt:19`, `R.drawable.ic_player_info`) | `WaterIcon(WaterSymbol.InfoCircle, "Title information", size = 22.dp, tint = Color.White)` |
| Settings icon | `WaterSymbol.Gear` (`WaterSymbol.kt:22`, `R.drawable.ic_player_profile_settings`) | Existing vector |
| Close icon | `WaterSymbol.Close` (`WaterSymbol.kt:18`, `R.drawable.ic_player_close`) | Existing vector |
| Dock icons | `WaterSymbol.HomeDock`, `MoviesDock`, `ShowsDock`, `SearchDock` (`WaterSymbol.kt:25,27,29,31`) | Existing vectors |
| Existing blur library | `io.github.kyant0:backdrop-android:2.0.2` (`app/build.gradle.kts:150`) | Imports: `com.kyant.backdrop.drawBackdrop`, `com.kyant.backdrop.effects.blur` |
| Existing Water tab bar | `com.mangoloads.player.ui.water.ui.WaterTabBar` (`WaterTabBar.kt:110`) | Already ported in `3dea2f2` (`Portrait = 58.dp`, `Horizontal = 44.dp`, `TopTabs = 44.dp`, `ContentInset = 4.dp`) |
| Existing Water search bar | `com.mangoloads.player.ui.water.ui.WaterSearchBar` (`WaterSearchBar.kt:39`) | Already ported in `3dea2f2` (`controlHeight = 48.dp`, `300ms FastOutSlowInEasing`, `Search` icon `16.dp`) |
| Existing Water surface seam | `LocalWaterSurfaceRenderer` (`SkeletonSurface.kt`) | Single plug-in point for Water's future glass engine |
| Rich metadata DB | `RichMetadataDatabase.get(context).dao()` (`RichMetadataEntities.kt:265`) | Currently only has `getMetadata(tmdbId, mediaType)` — needs `getMetadataByImdbId(imdbId)` added |
| Legacy IMDb snapshot | `RatingsSnapshot` / `ImdbRating(tenths, votes)` (`ImdbRatings.kt:17–21`) | `LocalImdbSnapshot.current` provides `importedAt` & `ratings[id]?.votes` |
| Affected Python contracts | `scripts/test_online_trailer_lifecycle.py:131`, `scripts/test_batch8_presentation_contract.py:12` | Both assert `OnlinePreviewAction(it, title.isSeries` in `Cinema.kt` |

---

## 3. Artwork, Logo, Decoding & Memory Architecture

- **Do NOT equate TMDB `original` with 4K.** TMDB `/t/p/original` serves whatever the largest uploaded file is (could be 720p, 1080p, 3840×2160, or huge >5000px PNG).
- **Resolution preference order (deterministic, preserves fallbacks):**
  1. **Hero Backdrop (landscape):** Fanart.tv `show4kbackground`/`movie4kbackground` → Fanart.tv `showbackground`/`moviebackground` → TMDB verified textless landscape backdrop (`original` if `width <= 3840`, else `w1280`) → local textless hero poster → local poster → remote poster (`w780`).
  2. **Transparent Clearlogo:** Local hero logo → Fanart.tv `hdtvlogo`/`hdmovielogo`/`clearlogo` (`.png` preferred) → TMDB `logos` (`en` first, then language-neutral `null`/blank, `.png` preferred) → system title text fallback.
  3. **Memory & decoding safety (8 GB phone):**
     - Pass explicit Coil `size(...)` matched to the rendered hero box / screen width in px (`Size(screenWidthPx, heroHeightPx)`) so Coil **downsamples oversized images at decode time** instead of keeping a 33 MB raw 4K ARGB_8888 bitmap in RAM.
     - Keep `ArtworkDiskCache` atomic temp-file writes (`tmp.renameTo(target)`) in `context.filesDir/artwork/`.
     - Allow `logoAllowed = true` **ONLY** when the artwork source is verified textless/Fanart backdrop/TMDB `iso_639_1 == null` backdrop. Keep `logoAllowed = false` on generic posters so logos never double-stack on baked-in poster titles.

---

## 4. Unified Dock & Search State Model (Next-Update Blueprint — NOT Immediate Batch)

To prevent the two-dock divergence (`MangoCinemaDock` vs `PlayerGlassDock`), the future unified Water-based dock + Search pill owns **one single immutable state model** hosted at `Cinema` level:

```kotlin
internal enum class DockSearchState { Collapsed, Expanding, Expanded, Collapsing }

internal data class UnifiedDockState(
    val activeTab: CinemaTab,                 // HOME, MOVIES, SHOWS (never SEARCH as a separate dead-end tab)
    val collapseProgress: Float,              // 0f = expanded 58.dp pill, 1f = collapsed 44.dp x 44.dp circle
    val searchState: DockSearchState,         // Drives Search pill expansion across full dock width
    val searchQuery: String,
    val returnTab: CinemaTab,                 // Restored when Search closes
)
```

- **State ownership & transitions:**
  1. **Active tab switch (`Home` / `Movies` / `Shows`):** Updates `activeTab`, preserves each tab's independent scroll state, slides capsule indicator via `spring(dampingRatio = 1f, stiffness = 300f, visibilityThreshold = 0.5f)` (instant `snap()` when `LocalReduceMotion.current`).
  2. **Scroll down / up (`collapseProgress`):** Driven by active tab's scroll delta (`0f` expanded `58.dp` pill → `1f` **`44.dp × 44.dp` 1:1 circle** showing only `activeTab`'s icon, inset `7.dp` vertically to center). Tapping the collapsed circle resets `collapseProgress` to `0f`.
  3. **Search open (tap trailing `44.dp` Search circle):** Saves `returnTab = activeTab`, sets `searchState = Expanding → Expanded`, animates `WaterSearchBar` to full dock width (`20.dp` side margin, `300ms FastOutSlowInEasing`), fades left tab pill out (`alpha = 1f - p`, `scale = 0.9f`), attaches `imePadding()`, requests focus at `p >= 0.85f`.
  4. **Back handling precedence (strict order):**
     1. If IME visible → hide keyboard first (system default).
     2. Else if `searchState == Expanded/Expanding` → clear query, set `searchState = Collapsing → Collapsed`, restore `activeTab = returnTab`.
     3. Else if `title != null` / sheet open → pop detail/sheet.
     4. Else if `activeTab != CinemaTab.HOME` → return to `HOME`.
     5. Else → exit app.
  5. **Animation interruption:** All springs/tweens use cancellable Compose `Animatable` / `animateFloatAsState` so rapidly scrolling up/down or pressing Back mid-expansion reverses smoothly from current progress with zero snap-glitch.
  6. **Process death / rotation restoration:** Persist `activeTab`, `returnTab`, `searchQuery`, and `searchActive` (`Boolean`) via `rememberSaveable`.
  7. **Consistent collapsed/expanded geometry:** In **both** states, trailing Search circle is `44.dp × 44.dp` at `20.dp` trailing margin (`36.dp` in short landscape), gap between dock pill and Search circle is `10.dp`, icon size `28.dp` (portrait) / `24.dp` (horizontal).

---

## 5. Immediate Executable Implementation Tasks (For Gemini Helium Low)

> **Execution order:** Complete **Phases 1 → 2 → 3 → 4 → 5 → 7** sequentially. Each task is small, independent, and leaves `main` green. **Do NOT implement Section 4 / Task 6.2 (Future Unified Dock + Search Update) in this batch.**

---

### PHASE 1 — IMDb Badge Clipping Fix & Exact Rating Colour Rules

#### Task 1.1 — Fix `ImdbSquircleBadge` bottom clipping & separate logo from score colour
1. **Objective:** Eliminate bottom clipping of `"IMDb"` and stop ignoring `textColor`.
2. **Current implementation:** `RatingBadges.kt:30–66` (`height(22.dp)`, `vertical = 2.dp`, default `includeFontPadding = true`); `CinemaPresentation.kt:561` drops `textColor`.
3. **Root cause:** `18.dp` inner height is shorter than `13.sp` SansSerif line metrics; `.clip(BadgeSquircle)` slices off the bottom of `"IMDb"`.
4. **Reference implementation:** Intrinsic-safe pill with `heightIn(min = 24.dp)` and trimmed font padding.
5. **Exact files:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/RatingBadges.kt`
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt` line 561
6. **Required changes:**
   - Change `.height(22.dp)` to `.heightIn(min = 24.dp)` and `.padding(horizontal = 8.dp, vertical = 3.dp)`.
   - On BOTH `Text("IMDb")` and `Text(score)`: set `maxLines = 1`, `softWrap = false`, `lineHeight = 14.sp`, `platformStyle = PlatformTextStyle(includeFontPadding = false)`, `lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)`.
   - Keep `"IMDb"` logo lettering strictly `Color(0xFF000000)` (black).
   - Remove the muddy black drop shadow on the score text.
   - Add parameter `scoreColor: Color = Color.White` to `ImdbSquircleBadge` and forward `textColor` from `ImdbRatingBadge(value, textColor, modifier)`.
7. **Sequence:** Edit `RatingBadges.kt` → Edit `CinemaPresentation.kt:561`.
8. **Dependencies:** None.
9. **Edge cases:** `fontScale` `1.3x` / `1.5x` expands badge vertically without clipping.
10. **Verification:** Build + Python suite + inspect `True Detective` badge at `1.0x` and `1.3x` font scale.
11. **Acceptance criteria:** Zero clipping at bottom of `"IMDb"`, crisp vertical centering, `textColor` respected.

#### Task 1.2 — Apply exact web-series rating colour rules (`> 8.5` green, `< 7.5` white)
1. **Objective:** Enforce owner's exact rating colour rule for web series numerical ratings only.
2. **Current implementation:** `RatingBadges.kt` and `AdaptiveRatingsBento.kt:128` hardcode `Color.White`.
3. **Root cause:** Missing shared threshold helper.
4. **Reference implementation:** Pure Kotlin helper in `RatingBadges.kt`.
5. **Exact files:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/RatingBadges.kt`
   - `app/src/main/java/com/mangoloads/player/ui/cinema/AdaptiveRatingsBento.kt`
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt:415`
   - New JVM test: `app/src/test/java/com/mangoloads/player/ui/cinema/RatingColorRuleTest.kt`
6. **Required changes:**
   - Add:
     ```kotlin
     internal fun seriesRatingScoreColor(
         rating: Double,
         isSeries: Boolean,
         defaultColor: Color = Color.White,
     ): Color = when {
         !isSeries -> defaultColor
         rating > 8.5 -> Color(0xFF34C759)
         rating < 7.5 -> Color.White
         else -> defaultColor
     }
     ```
   - Add `val scoreColor: Color = Color.White` to `RatingCardItem` in `AdaptiveRatingsBento.kt` and use it at line 128 (`color = item.scoreColor`).
   - Pass `textColor = seriesRatingScoreColor(it.value, title.isSeries)` at `CinemaPresentation.kt:415`.
   - **Do NOT** change `"IMDb"` logo lettering colour (stays black on yellow) or any movie rating (`isSeries == false`) or unrelated text.
   - *(Owner verification note: `#34C759` green directly on `#F5C518` yellow follows the owner's exact rule; verify visual legibility on phone — do not silently darken without approval.)*
7. **Sequence:** Helper → Unit test → Wire into `AdaptiveRatingsBento` & `CinemaPresentation`.
8. **Dependencies:** Task 1.1.
9. **Edge cases:** `8.5` stays default (NOT green); `8.6` turns green; `7.5` stays default; `7.4` stays white; movie `9.1` stays default.
10. **Verification:** `./gradlew :app:testDebugUnitTest --tests "*RatingColorRuleTest"` + `python3 -m unittest discover -s scripts -p 'test_*.py'`.
11. **Acceptance criteria:** All 5 boundary cases pass; unrelated text and movie ratings unchanged.

---

### PHASE 2 — Remove Unwanted `Trailers` / Online Preview Below `Related`

#### Task 2.1 — Delete `item(key = "trailers")` from `TitlePage` & update contracts
1. **Objective:** Remove `Trailers`, `Play online preview`, and `"Online previews are paused after a previous incident."` below `Related`.
2. **Current implementation:** `Cinema.kt:2460–2485` renders `item(key = "trailers")` immediately after `item(key = "related")`.
3. **Root cause:** Legacy `OnlinePreviewAction` section left on `TitlePage`.
4. **Reference implementation:** N/A (removal).
5. **Exact files:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 2460–2485
   - `scripts/test_online_trailer_lifecycle.py` line 131
   - `scripts/test_batch8_presentation_contract.py` line 12
6. **Required changes:**
   - Delete lines 2460–2485 in `Cinema.kt`.
   - Leave `More` menu `"Watch local trailer"` (`Cinema.kt:2606`) untouched for user-owned local trailers.
   - Update both Python contract tests to verify `OnlinePreviewAction` is **NOT** called inside `TitlePage` (keep test files intact).
7. **Sequence:** Delete block → Update 2 contract tests → Run `rg` audit on `Cinema.kt`.
8. **Dependencies:** None.
9. **Edge cases:** Confirm `requestLocalTrailer()` is still used by line 2606 (no unused-symbol compile error). Check no duplicate `Trailers` heading exists elsewhere on `TitlePage`.
10. **Verification:** `python3 -m unittest scripts/test_online_trailer_lifecycle.py scripts/test_batch8_presentation_contract.py`.
11. **Acceptance criteria:** Scroll below `Related` goes directly to `Cast & Crew`; zero online preview text on `TitlePage`.

---

### PHASE 3 — Repository-Backed Ratings, Interactive `RatingsDetailSheet` & Deduplicated `About`

#### Task 3.1 — Add `getMetadataByImdbId` to `RichMetadataDao` (proper data layer)
1. **Objective:** Enable looking up already-enriched `RichMetadataEntity` using Player's existing `StoreListing.id` (`tt...`) without raw Room queries in composables.
2. **Current implementation:** `RichMetadataDao` (`RichMetadataEntities.kt:215`) only has `getMetadata(tmdbId: Int, mediaType: String)`.
3. **Root cause:** Missing indexed/key lookup by `imdbId`.
4. **Reference implementation:** Existing `RichMetadataDao` suspend pattern.
5. **Exact files:**
   - `app/src/main/java/com/mangoloads/player/data/metadata/RichMetadataEntities.kt`
   - `app/src/main/java/com/mangoloads/player/ui/library/CinemaMetadataRepository.kt` (or thin `RichMetadataLookup.kt` helper inside `data/metadata/`)
6. **Required changes:**
   - Add to `RichMetadataDao`:
     ```kotlin
     @Query("SELECT * FROM rich_metadata WHERE imdbId = :imdbId LIMIT 1")
     suspend fun getMetadataByImdbId(imdbId: String): RichMetadataEntity?
     ```
   - Expose a single `suspend fun findByImdbId(context: Context, imdbId: String?): RichMetadataEntity?` running on `Dispatchers.IO`, returning `null` if `imdbId.isNullOrBlank()` or DB has no row (zero network calls!).
   - Keep `exportSchema = false` and do NOT change Room database `version = 1` or existing table columns (no migration risk!).
7. **Sequence:** Edit `RichMetadataDao` → Add IO-safe lookup helper.
8. **Dependencies:** None.
9. **Edge cases:** Offline / empty DB returns `null` in <1ms without exception.
10. **Verification:** Compile clean + verify zero Room calls on Main thread.
11. **Acceptance criteria:** Non-null `RichMetadataEntity` returned when cached; `null` safely offline; DB schema version unchanged.

#### Task 3.2 — Build `collectAvailableRatings` helper & `RatingsDetailSheet`
1. **Objective:** Display **all** genuinely available ratings under **Ratings** and open a dedicated brief details sheet on click (including snapshot date & vote count from existing data).
2. **Current implementation:** `Cinema.kt:2508–2518` hardcodes 1 `IMDb` tile; `ImdbDetailFact` (`ImdbRatingsSettings.kt:98–118`) holds snapshot date & votes inside `Information`.
3. **Root cause:** No unified collector and no interactive ratings sheet.
4. **Reference implementation:** `AdaptiveRatingsBento.kt` + `WaterSheets` (`38.dp` top corners, `WaterSymbol.Close`).
5. **Exact files:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/AdaptiveRatingsBento.kt`
   - New file: `app/src/main/java/com/mangoloads/player/ui/cinema/RatingsDetailSheet.kt`
   - New JVM test: `app/src/test/java/com/mangoloads/player/ui/cinema/RatingsCollectorTest.kt`
6. **Required changes:**
   - Extend `RatingCardItem` with `voteCount: Long? = null`, `snapshotDate: String? = null`, `detailNote: String? = null`.
   - Implement `collectAvailableRatings(listing, snapshot, richMetadata, isSeries): List<RatingCardItem>` collecting only non-null scores from: `IMDb` (binding `snapshot.importedAt` and `snapshot.ratings[id]?.votes` OR `richMetadata.imdbVotes`), `Rotten Tomatoes` critics/audience, `Metacritic`, `Letterboxd`, `Trakt`, `TMDB`. Apply `seriesRatingScoreColor` to `scoreColor`.
   - Create `RatingsDetailSheet(ratings, awardsText, onDismiss)` showing title `"Ratings"`, close button (`WaterIcon(WaterSymbol.Close, "Close ratings", ...)`), each rating with score (`scoreColor`), vote count, snapshot date, source label, and `awardsText` if present.
7. **Sequence:** Extend `RatingCardItem` → Add collector + JVM test → Create `RatingsDetailSheet.kt`.
8. **Dependencies:** Tasks 1.2, 3.1.
9. **Edge cases:** 0 ratings → returns empty list (hide section); missing vote count/date → omit gracefully, never show `"null"` or `"0 votes"`.
10. **Verification:** Unit tests pass for 0, 1, 3, and 6 rating sources.
11. **Acceptance criteria:** Only real non-null ratings appear; snapshot date & vote count preserved verbatim.

#### Task 3.3 — Deduplicate `About` (`1. Name → 2. Genre → 3. Ratings`) & wire click to `RatingsDetailSheet`
1. **Objective:** Remove duplicate IMDb from `About` and `Information`, rename section to `Ratings`, enforce exact order.
2. **Current implementation:** `Cinema.kt:2505–2528` renders `AdaptiveRatingsBento` above the card AND `ImdbRatingBadge` inside the card, plus `ImdbDetailFact` inside `Information`.
3. **Root cause:** Duplicate UI added in `e3af3d8` without removing old badge.
4. **Exact files:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 2505–2538
   - `app/src/main/java/com/mangoloads/player/ui/cinema/ImdbRatingsSettings.kt` lines 98–118
5. **Required changes:**
   - Inside `item(key = "about")`: remove standalone `AdaptiveRatingsBento` above the card and remove `ImdbRatingBadge` inside the card.
   - Render inside `About` card in this **exact order**:
     1. **Name:** `Text(title.title, style = MaterialTheme.typography.titleMedium)`
     2. **Genre:** `metadata.genres.takeIf { it.isNotEmpty() }?.let { Text(it.joinToString(" · "), color = Muted) }`
     3. **Ratings:** Clickable `Column` (`.clickable(role = Role.Button) { showRatingsSheet = true }`) with heading `"Ratings"` + `WaterIcon(WaterSymbol.ChevronRight, null, size = 16.dp, tint = Muted)` + `AdaptiveRatingsBento(availableRatings, rich?.awardsText)`.
     4. Optional `ExpandableSynopsis` below.
   - Add `var showRatingsSheet by remember(title.key) { mutableStateOf(false) }` to open `RatingsDetailSheet`.
   - In `ImdbDetailFact`: remove duplicate score/votes display when `score != null` (retain ONLY `"Correct title match"` when `listing == null || !listing.id.startsWith("tt")`).
6. **Sequence:** Edit `Cinema.kt` → Edit `ImdbRatingsSettings.kt`.
7. **Dependencies:** Tasks 3.1, 3.2.
8. **Edge cases:** Switching titles resets `showRatingsSheet = false`.
9. **Verification:** `True Detective` shows IMDb **once** under `Ratings`; exact order `Name → Genre → Ratings`; tap opens `RatingsDetailSheet`.
10. **Acceptance criteria:** Zero duplicate IMDb in `About` or `Information`.

---

### PHASE 4 — True Blurred Top Header & Info `(i)` Button (No Water Glass Engine)

#### Task 4.1 — Remove grey `detailHeaderScrimAlpha` slab & fix `<` / `...` buttons
1. **Objective:** Fix the muddy grey strip around `Raaz` (`camera-photo-5/6.jpg`) so `<`, `Raaz`, and `...` sit cleanly over the real blurred backdrop without hole-cutout contrast jumps.
2. **Current implementation:** `Cinema.kt:2564–2598` paints an opaque `0.96f → 0.88f` `pageInk` slab directly **over** `CinemaScrollEdge`.
3. **Root cause:** Opaque scrim smothers `CinemaScrollEdge`'s `drawBackdrop` blur, while `<` and `...` sample raw `backdrop` above it.
4. **Exact files:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 2564–2598
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaScrollEdge.kt` lines 44–80
5. **Required changes:**
   - **Delete** lines 2566–2579 (`detailHeaderScrimAlpha` opaque gradient `Box`) in `Cinema.kt`.
   - Extend `CinemaScrollEdge` `fixedExtentDp` to `statusTopDp + 88f` so blur fades smoothly past the title baseline.
   - Keep `CinemaScrollEdge.kt` fallback contrast tint subtle (`0.18f` at `0f`, `0.06f` at `0.55f`, `0f` at `1f`).
   - Fade `Text(title.title)` opacity smoothly with `.graphicsLayer { alpha = detailEdgeProgress() }` so scrolled body text does not collide with `Raaz`.
   - Replace rotated `CHEVRON_RIGHT` with `WaterIcon(WaterSymbol.ChevronLeft, "Back to library", size = 20.dp, tint = Color.White)` inside a `44.dp` visual circle (`48.dp` touch target, `16.dp` horizontal margin).
   - Replace `MORE` with `WaterIcon(WaterSymbol.Ellipsis, null, size = 20.dp, tint = Color.White)`.
6. **Sequence:** Delete opaque slab → Adjust `CinemaScrollEdge` → Fade title → Swap icons.
7. **Dependencies:** None.
8. **Edge cases:** Verify API 29–30 fallback (`!enabled || strength == 0f`) uses translucent dark tint, not opaque grey wall. Verify RTL auto-mirroring of `WaterSymbol.ChevronLeft`.
9. **Verification:** Scroll `Raaz` past still frame & `Related` — continuous soft blur behind `<`, `Raaz`, and `...`, zero hole-cutout jump, zero text collision.
10. **Acceptance criteria:** Grey slab completely gone; real artwork blurs smoothly behind header and buttons.

#### Task 4.2 — Restore true blurred backdrop behind Hero Info `(i)` button
1. **Objective:** Make `(i)` next to `Resume` reflect the actual blurred bluish hero artwork instead of flat grey.
2. **Current implementation:** `CinemaHeroBackground.kt:36–39` covers bottom 36–60% with solid `#19181B` when `cleanFooter = true`; `CinemaGlass.kt:25` falls back to opaque `#29292C`; `CinemaGlass.kt:27` uses heavy `foregroundContrast = .65f`.
3. **Root cause:** Opaque `cleanFooter` wall hides blue artwork AND heavy `foregroundContrast` / `#29292C` fallback turns `(i)` flat grey.
4. **Exact files:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaHeroBackground.kt` lines 36–47
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaGlass.kt` lines 18–28
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt` lines 436–439
5. **Required changes:**
   - Soften `cleanFooter` gradient: `0f..0.55f → Transparent`, `0.78f → canvas @ 0.25f`, `0.94f → canvas @ 0.72f`, `1f → canvas`.
   - Keep `heroBackdrop` recorded on the artwork **before** `runoutFade` (already true at `CinemaPresentation.kt:388`).
   - In `CinemaGlass.kt`:
     - When blur is supported (`isGlassSupported() && !LocalReduceDynamicBlur.current`): use existing `com.kyant.backdrop.drawBackdrop(backdrop = source, shape = { shape }, effects = { blur(14.dp.toPx()) })` (already in `app/build.gradle.kts:150`, NO Water glass engine!) with light neutral tint `Color.White.copy(alpha = 0.08f)` and `0.5.dp` `Color.White.copy(alpha = 0.22f)` hairline border (or lower `foregroundContrast` to `.20f`).
     - Fallback (API 29–30 / reduced blur / disabled glass): translucent dark neutral `Color(0xB314161B)` + `0.5.dp` `Color.White.copy(alpha = 0.18f)` border (never flat opaque `#29292C`).
   - Update `(i)` icon to `WaterIcon(WaterSymbol.InfoCircle, "Title information", size = 22.dp, tint = Color.White)` with `44.dp` visual circle / `48.dp` accessible hit box.
6. **Sequence:** Soften `CinemaHeroBackground` → Update `CinemaGlass` → Update `(i)` button.
7. **Dependencies:** None.
8. **Edge cases:** Verify white text legibility on bright heroes (keep `cinemaHeroForegroundStyle` shadow) and verify no `RenderNode` self-recording cycle.
9. **Verification:** Inspect `True Detective` hero on API 35 (blurred blue reflects through `(i)`) and with reduced blur enabled (clean translucent fallback).
10. **Acceptance criteria:** `(i)` shows actual blurred bluish hero behind it on supported devices and crisp translucent fallback otherwise.

---

### PHASE 5 — Artwork Resolution, Transparent Logos & Memory Safety

#### Task 5.1 — Improve `TmdbApiClient` backdrop & neutral logo selection (with size guard)
1. **Objective:** Request higher-resolution textless backdrops (preferring up to 4K, without blindly assuming `original` = 4K) and accept language-neutral clearlogos.
2. **Current implementation:** `TmdbApiClient.kt:18` hardcodes `w1280`; line 98 ignores `iso_639_1 == null`.
3. **Exact files:** `app/src/main/java/com/mangoloads/player/data/metadata/TmdbApiClient.kt` lines 17–26, 79–103.
4. **Required changes:**
   - Keep `backdropUrl` using `w1280` for grid/cards.
   - In `pickBestTextlessBackdrop`: pick `original` only when reported `width in 1920..3840`; otherwise pick `w1280`. Prefer `iso_639_1 == null` / blank (textless) first, then highest `vote_average`, then largest `width`.
   - In `pickBestLogo`: prefer `iso_639_1 == "en"` first, fall back to `iso_639_1 == null`/blank, prefer `.png` over other formats, then highest `vote_average`.
5. **Sequence:** Edit `TmdbApiClient.kt` → Add JVM unit test for selection logic.
6. **Dependencies:** None.
7. **Edge cases:** Missing `width` field defaults to `w1280`. Huge `>3840px` images avoid wasting bandwidth & decode RAM.
8. **Verification:** Unit test passes with `en`, `null`, `png`, `1280`, `3840`, and `6000` width fixtures.
9. **Acceptance criteria:** Correct URL tier picked deterministically; existing fallbacks preserved.

#### Task 5.2 — Allow transparent remote clearlogos on verified textless backdrops + Coil size cap
1. **Objective:** Stop suppressing transparent remote logos (`logoAllowed = false`) and stop forcing vertical cropped posters (`portraitOnly = true`) when a clean textless landscape backdrop exists.
2. **Current implementation:** `Cinema.kt:1847` hardcodes `logoAllowed = false`; `Cinema.kt:1857` hardcodes `portraitOnly = true`.
3. **Exact files:** `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 1796–1860; `CinemaPresentation.kt` lines 350–392.
4. **Required changes:**
   - Add `val logoAllowed: Boolean = false` to `HeroLandscapeArtwork` and forward it at line 1847 (only set `true` when source is verified textless/Fanart/TMDB `null`-lang backdrop).
   - When `hasSeparateLogo && landscapeBackdrop != null`, pass `portraitOnly = false` to `CinemaArtwork` so `True Detective` does NOT fall back to the cropped vertical `NIGHT COUNTRY` poster.
   - Pass explicit viewport `size(widthPx, heightPx)` on Coil `ImageRequest` for hero backdrops so oversized 4K/original images decode at screen resolution instead of bloating RAM.
   - Wire `findByImdbId` (from Task 3.1) inside `FeaturedPager` & `TitlePage` metadata loader so Fanart.tv 4K backdrop & clearlogo take priority when present, falling back to `listing?.backdrop` / `listing?.logo` / local posters.
5. **Sequence:** Update `HeroLandscapeArtwork` → Update `CinemaHeroArtwork` → Wire `findByImdbId` → Verify Coil `size` cap.
6. **Dependencies:** Tasks 3.1, 5.1.
7. **Edge cases:** Posters with baked-in text keep `logoAllowed = false` (no double-stacked titles!). Offline mode skips rich metadata seamlessly.
8. **Verification:** Inspect `True Detective`: clean backdrop + transparent logo (if cached/configured) with zero cropped `"IGHT COUNTR"`.
9. **Acceptance criteria:** Transparent logos display cleanly; poster fallbacks preserved; RAM stays bounded.

---

### PHASE 6 — Dock Geometry Fix (Immediate Option vs Future Unified Update)

> **Clear separation (no double work!):**
> - **Task 6.1 (Optional Immediate 1-Commit Hotfix — ONLY if shipping before unified dock):** Change **3 numeric constants** in `MangoCinemaDock.kt` (`height 56 → 58.dp`, `compact width 112 → 44.dp`, `searchWidth 52 → 44.dp`, `gap 8 → 10.dp`) so the stretched oval on the owner's phone is fixed immediately in ~5 lines of diff. Do **NOT** refactor `MangoCinemaDock` or touch `mango-glass/`.
> - **Future Update (NOT this batch):** Implement the **Unified Water Dock + Floating Search Pill** specified in **Section 4** (replacing both `MangoCinemaDock` and `PlayerGlassDock` with one shared `WaterTabBar` + `WaterSearchBar` host driven by `UnifiedDockState`). Wait for owner GO before starting that update!

---

### PHASE 7 — Additional Verified Defect Fixes

#### Task 7.1 — Fix `Raaz` local video still black letterbox bars (aspect-aware, NOT blind `Crop`)
1. **Objective:** Eliminate unnecessary black letterbox bars inside the rounded thumbnail container without slicing off faces/text on 4:3 or vertical frames.
2. **Current implementation:** `Cinema.kt:2313–2316`: `Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)...background(Color.Black))` with `AsyncImage(..., contentScale = ContentScale.Fit)`.
3. **Root cause:** Black bars come from **mismatched aspect ratio** inside a fixed `16:9` `Color.Black` box (e.g. 2.39:1 scope `Raaz` or 4:3 clip), and possibly baked-in bars in the video frame itself.
4. **Exact file:** `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 2313–2317.
5. **Required changes:**
   - Capture decoded frame aspect ratio in `var frameRatio by remember(playFile.documentId) { mutableStateOf(16f / 9f) }` via Coil `onSuccess { val img = it.result.image; if (img.height > 0) frameRatio = (img.width.toFloat() / img.height).coerceIn(1.33f, 2.39f) }`.
   - Apply `.aspectRatio(frameRatio)` on the rounded `Box` (instead of hardcoded `16f / 9f`) and keep `ContentScale.Fit` only if `frameRatio` equals decoded ratio; use `ContentScale.Crop` **only** when the frame is already widescreen (`width/height in 1.6f..2.4f`) to trim tiny rounding seams without cropping 4:3 or vertical content.
6. **Dependencies:** None.
7. **Verification:** Test on a 2.39:1 scope movie (`Raaz`), a 16:9 show, and a 4:3 clip.
8. **Acceptance criteria:** Zero excess black container bars on `Raaz`; 4:3 clips not aggressively cropped.

#### Task 7.2 — Muted cinematic Cast & Crew placeholder avatars (`MB / MS / GD`)
1. **Objective:** Replace bright flat purple circles with muted cinematic dark neutral tones matching the dark UI.
2. **Exact file:** `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt` (`ProfileAvatar` / `CreditPortrait` colour palette).
3. **Required changes:** Update fallback circle background colours to muted dark slate/charcoal palette (`#2C313A`, `#333742`, `#2A2F36`, `#38343E`, `#2D3534`) with crisp `#E8EBF1` initials.
4. **Dependencies:** None.
5. **Acceptance criteria:** Missing cast portraits blend tastefully into dark `TitlePage`.

#### Task 7.3 — Align `Settings` sheet header icons with verified `WaterSymbol` names
1. **Objective:** Replace rotated `CHEVRON_RIGHT` and legacy icons in `Settings` header with verified `WaterSymbol` entries.
2. **Exact file:** `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 1500–1570.
3. **Required changes:** Use `WaterIcon(WaterSymbol.ChevronLeft, "Back to settings", size = 20.dp)`, `WaterIcon(WaterSymbol.Gear, null, size = 20.dp)`, and `WaterIcon(WaterSymbol.Close, "Close settings", size = 20.dp)`.
4. **Dependencies:** None.
5. **Acceptance criteria:** Consistent icon weight and automatic RTL mirroring.

---

## 6. Explicit Regression Checklist (Mandatory Before Calling Any Batch Complete)

After completing the batch, verify ALL of the following remain healthy:
1. **Library browsing:** Home, Movies, Shows shelves render, scroll smoothly, and open `TitlePage` cleanly.
2. **Local playback:** Play/Resume launches `Media3PlaybackBackend`, seek works, audio/subtitle tracks switch, local trailer still opens from `More` menu when present.
3. **Metadata loading:** Offline-first start works with zero crashes or main-thread DB stalls; legacy `RatingsSnapshot` loads vote count & date; rich metadata enriches cleanly when keys exist.
4. **Navigation:** Back button from `TitlePage`, `RatingsDetailSheet`, `Settings`, and Search returns to the exact prior screen/tab.
5. **Search:** Query filtering, empty-state message, and Back/Clear behavior work cleanly.
6. **Settings:** Appearance, Add-ons & APIs, Playback, Audio & Subtitles, and IMDb ratings settings open and persist.
7. **Accessibility:** All icon buttons keep `>= 48.dp` clickable hit targets, TalkBack content descriptions intact, `fontScale = 1.3x` causes zero clipping on `IMDb` badge or headings.
8. **Reduced motion:** With `LocalReduceMotion.current == true`, transitions snap cleanly without hanging.
9. **Offline mode:** Disabling network keeps cached library, posters, ratings, and playback 100% functional.
10. **Automated checks:**
    - `python3 -m unittest discover -s scripts -p 'test_*.py'` (163+ pass; note `test_nextlib_build_policy.py` requires initialized `vendor/nextlib` submodule in fresh clones).
    - `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest`.
11. **Release safety:** Never modify `mango-glass/`, `mango-glass-compose/`, `signingConfigs`, `applicationId`, `versionCode`, `.github/workflows/`, `backup_rules.xml`, Room DB version, or `Media3PlaybackBackend.kt`.

---

## 7. Quick-Start Copy-Paste Prompt for Gemini Helium Low

```text
You are executing Task <TASK_ID> from docs/MASTER_UI_CORRECTIONS_AND_WATER_PLAN.md in Batmancpu/Player on branch main.

Strict rules:
1. Read ONLY Section 5, Task <TASK_ID> (plus Section 2 if needed) of docs/MASTER_UI_CORRECTIONS_AND_WATER_PLAN.md and the exact files listed for that task.
2. Do NOT execute Section 4 / Task 6.2 (Future Unified Dock + Search Update) unless explicitly instructed.
3. Use ONLY verified WaterSymbol names from Section 2 (ChevronLeft, Gear, Ellipsis, InfoCircle, Close — NO mirrored parameter on WaterIcon).
4. Do NOT integrate Water's glasmio-glass rendering engine. Do NOT touch mango-glass/, mango-glass-compose/, signingConfigs, applicationId, versionCode, .github/workflows/, backup_rules.xml, Room DB version, or Media3PlaybackBackend.kt.
5. After making ONLY Task <TASK_ID>'s edits, run:
   python3 -m unittest discover -s scripts -p 'test_*.py'
   and relevant Gradle unit tests. Fix only failures caused by your task.
6. Commit directly to main with a focused conventional commit message and add a 2-line dated entry to AGENTS.md and DEVELOPMENT_LOG.md.
7. Report briefly in plain English what changed, what was verified, and any remaining blocker.
```
