# Master Architecture & Implementation Plan — Player UI Corrections & Water Integration

> **Role:** Principal UI & Android Architect blueprint for **Gemini Helium Low** to execute mechanically, one small task at a time.
>
> **Status:** Planning only. **Zero application code modified by this commit.**
>
> **Date:** 2026-12-24 · **Player `main` HEAD inspected:** `e3af3d8` · **Water `main` HEAD inspected:** `f636f72`
>
> **Hard rule:** Do **NOT** integrate Water's `glasmio-glass/` rendering engine (C++ SDF, AGSL refraction shaders, backdrop mip pyramids, union morphs) at this stage. Get geometry, proportions, icons, artwork, ratings, blur compositing, layering, and non-glass animations **100% right first**.

---

## 1. Screenshot-by-Screenshot Forensic Audit

All 6 owner-supplied screenshots were inspected against live Player source (`e3af3d8`) and Water source (`f636f72`).

| Screenshot | Screen & State | Explicitly Reported Defects | Additional Verified Blind Spots Found |
| --- | --- | --- | --- |
| `camera-photo-1.jpg` | Home Hero (`True Detective`), **expanded dock** | (1) `IMDb 8.8` badge text eaten/clipped at bottom & unreadable white-on-yellow. (2) Info `(i)` button looks flat greyish instead of reflecting bluish hero behind it. (3) Expanded dock proportions/indicator wrong (solid dark-red pill on `Home`, 4 items packed together). | (a) Hero uses vertical poster with baked-in `"NIGHT COUNTRY"` cropped to `"IGHT COUNTR"` instead of textless 4K landscape backdrop + transparent logo. (b) Giant muddy charcoal `#19181B` scrim (`cleanFooter = true`) covers bottom 36–60% of hero. |
| `camera-photo-2.jpg` | TitlePage (`True Detective`), scrolled to Cast & Crew / About / Information | (1) Top bar (`< True Detective ...`) has flat grey slab washing out cast portraits behind it. (2) Duplicate IMDb in About (`IMDB 8.8` tile **and** `IMDb 8.8` yellow pill). (3) Needs **Ratings** heading, multi-source ratings, interactive click-to-open detail view, and About order `1. Name → 2. Genre → 3. Ratings`. | (a) `<` and `...` buttons look like holes punched into the flat grey header slab because `detailHeaderScrimAlpha` paints an opaque 96%→88% `pageInk` gradient **on top of** `CinemaScrollEdge` blur. |
| `camera-photo-3.jpg` | Home scrolled down, **collapsed dock** | (1) `Home` icon renders inside an **elongated horizontal oval pill** (`112.dp × 50.dp`) distorting `Raaz`'s face. (2) Search circle detached on right. (3) Info `(i)` button filled with flat grey-blue instead of live bluish backdrop. (4) `IMDb 8.8` clipped at bottom & white on yellow. | (a) `MangoCinemaDock` height is `56.dp` (Water is `58.dp` portrait / `44.dp` compact circle). (b) Dock shows `Raaz` magnified inside `Home` pill because `MangoCinemaDock` uses `compact = rect(0f, px(112))` — a **2.24:1** oval instead of Water's **1:1 `44.dp` circle**. |
| `camera-photo-4.jpg` | Home at top, **transitioning/semi-collapsed dock** | (1) Dock shows `Home / Movies / Shows` pill + detached `Search` circle; `Home` circle clips/warps over `Raaz` face. (2) Cropped hero text (`"IIGHT COUNTR"`). | (a) Bottom half of hero is buried under flat `#19181B` `cleanFooter` gradient. (b) Search pill detachment is running inside `MangoCinemaDock`, whereas `PlayerGlassDock` uses a different 4-tab layout — **two divergent dock implementations** exist in parallel! |
| `camera-photo-5.jpg` | TitlePage (`Raaz`), scrolled to local still frame / `Related` | (1) **Greyish slab around `Raaz` title** (`< Raaz ...`). (2) `<` and `...` buttons appear as bright circular holes cut into a grey strip, showing red/orange artwork behind them while the middle strip around `Raaz` is flat grey. | (a) Local video still thumbnail below `Raaz` displays heavy baked-in **black letterbox bars** inside the rounded container. |
| `camera-photo-6.jpg` | TitlePage (`Raaz`), scrolled to `Related` / `Trailers` / `Cast & Crew` / `About` | (1) Unwanted **`Trailers`** section below `Related`: `"Play online preview"` and `"Online previews are paused after a previous incident."` | (a) Scrolled text `"ame from your local video"` **collides directly underneath `Raaz` title text** in the header because top blur is smothered by flat scrim without proper alpha/fade separation. (b) `MB` / `MS` / `GD` cast placeholders are plain flat purple circles (no portraits or muted cinematic fallback). |

---

## 2. Verified Root Causes (Source Evidence)

### 2.1 IMDb Logo Clipped / Eaten at Bottom & Rating Colour
- **File:** `app/src/main/java/com/mangoloads/player/ui/cinema/RatingBadges.kt` lines 34–65.
- **Root cause:**
  1. `Row` enforces a **fixed `.height(22.dp)`** with `.padding(vertical = 2.dp)`, leaving only **`18.dp`** of vertical space.
  2. Both `Text("IMDb")` and `Text(score)` use `fontSize = 13.sp` with **default `includeFontPadding = true`** and default Android SansSerif `lineHeight` (~18–20.sp). With system font scaling or bold glyph descent, the bottom of `IMDb` **overflows `18.dp`** and is **hard-clipped by `.clip(BadgeSquircle)`**.
  3. `CinemaPresentation.kt` line 561:
     ```kotlin
     internal fun ImdbRatingBadge(value: Double, textColor: Color = Color.White, modifier: Modifier = Modifier) {
         ImdbSquircleBadge(rating = value.toFloat(), modifier = modifier)
     }
     ```
     **`textColor` is silently ignored!** And `RatingBadges.kt` hardcodes `Color.White` with a muddy shadow (`Color.Black @ 0.22f`) directly on `#F5C518` yellow.
- **Owner's exact rating colour rule (for web series ratings):**
  - `rating > 8.5` (strictly greater than 8.5: e.g. `8.6`, `8.7`, `9.0`): display numerical rating in **green** (`Color(0xFF34C759)` / accessible dark-mode green `Color(0xFF30D158)` on dark surfaces; on bright yellow badge background use dark readable green `Color(0xFF0A6E2A)` — see Task 1.2 for exact contrast rule!).
  - `rating < 7.5`: retain existing **normal white** colour (Wait: on bright `#F5C518` yellow badge vs dark tile — preserve white on dark rating tiles/cards, and keep exact readable treatment on yellow badge!).
  - `7.5 <= rating <= 8.5`: preserve existing presentation unchanged.
  - **Scope guard:** Apply ONLY to web series ratings (`title.isSeries == true` / `mediaType == "tv"`), never alter unrelated text or movie ratings.

### 2.2 Elongated `Home` Pill, Wrong Dock Geometry & Eye/Info `(i)` Button
- **Note on speech-to-text:** "eye button next to Resume" refers to the circular **`(i)` Info button** (`PlayerGlyph.INFO`) next to `Resume` in `CinemaPresentation.kt` lines 436–439 (`camera-photo-1/3/4.jpg`).
- **Root cause A — Elongated `Home` pill:**
  - `app/src/main/java/com/mangoloads/player/ui/cinema/MangoCinemaDock.kt` line 72:
    ```kotlin
    val compact = rect(0f, px(112).coerceAtMost(railWidth))
    ```
    Height is `56.dp - 2*3.dp = 50.dp`; width is **`112.dp`** → **2.24:1 stretched oval**!
  - **Water reference (`GlassBottomBar.kt` lines 476–496):**
    - Expanded portrait bar height: **`58.dp`** (`NavigationBarSurfaceHeight`).
    - Collapsed active icon endpoint: **`44.dp × 44.dp` PERFECT 1:1 CIRCLE** (`CompactBottomControlSize`).
    - Vertical inset when collapsed: `(58.dp - 44.dp) / 2 = 7.dp`.
    - Adjacent Search circle: **`44.dp × 44.dp`** (`CompactBottomControlSize`), icon **`28.dp`** (`CompactBottomControlIconSize`).
    - Portrait side margin: **`20.dp`** (`PortraitLayoutSideMargin`).
    - Horizontal landscape bar height: **`44.dp`**, side margin **`36.dp`**, icon **`24.dp`**.
- **Root cause B — Two divergent docks in parallel:**
  - `CinemaDock.kt` routes to `MangoCinemaDock` when `LocalConsumerGlass.current.enabled && glass` (photos 3–4), else `PlayerGlassDock` (photo 1).
  - Neither uses the Water skeleton `WaterTabBar.kt` (`app/src/main/java/com/mangoloads/player/ui/water/ui/WaterTabBar.kt`) created in commit `3dea2f2`!
- **Root cause C — Greyish Info `(i)` button over bluish hero:**
  - `CinemaHeroBackground.kt` lines 36–39 paints **opaque `#19181B` charcoal** over the entire bottom 36% (`0.64f..1.0f`) whenever `cleanFooter = true` (which is **ALWAYS true** when no local textless logo is present!).
  - `CinemaGlass.kt` line 25 falls back to solid flat **`Color(0xFF29292C)`** when glass is disabled/unsupported/reduced.
  - When glass IS enabled, `cinemaGlass` uses `tint = Color.White.copy(alpha = .12f)` + `foregroundContrast = .65f` (heavy dark contrast overlay that desaturates sampled blue into muddy grey).
  - **Exact fix:** Do NOT force broken Liquid Glass now. Sample/position cleanly above the bottom fade (soften `cleanFooter` so hero artwork actually reaches behind the controls), remove the hard opaque `#19181B` wall, and render the `(i)` button through a consistent translucent dark-tinted circular surface with crisp hairline stroke (and plug in Water's glass renderer later).

### 2.3 Unwanted `Trailers` / `Play online preview` / `"paused after a previous incident"`
- **Exact source locations:**
  1. `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` **lines 2460–2485**: `item(key = "trailers")` immediately below `item(key = "related")` (line 2459).
  2. `app/src/main/java/com/mangoloads/player/ui/cinema/OnlinePreviewAction.kt` lines 45–46 (`"Play online preview"`, `"Online previews are paused after a previous incident."`).
  3. **Python contract tests that MUST be updated in the same commit:**
     - `scripts/test_online_trailer_lifecycle.py` line 131 (`self.assertIn("OnlinePreviewAction(it, title.isSeries", cinema)`).
     - `scripts/test_batch8_presentation_contract.py` line 12 (`self.assertIn("OnlinePreviewAction(it, title.isSeries", c)`).
  4. **Check secondary path (keep untouched unless owner asks):** `Cinema.kt` line 2606 has a menu item `"Watch local trailer"` inside `More` dropdown (ONLY for user-owned local trailer files), and lines 3244/3276 have a `"Trailers"` section inside `Settings` (privacy toggle). Do NOT break local trailer playback from `More` unless requested; remove the entire `item(key = "trailers")` block from `TitlePage`.

### 2.4 Duplicate IMDb in About & Non-Interactive Ratings
- **Exact source location:** `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 2505–2528.
- **What it currently renders (visible in `camera-photo-2.jpg`):**
  1. Heading: `"About"`
  2. `AdaptiveRatingsBento` showing **hardcoded single `IMDb` tile (`8.8`)** — **Duplicate #1**!
  3. Card containing: `title.title` → `metadata.genres` → **`ImdbRatingBadge(it.value)`** (**Duplicate #2**!) → `ExpandableSynopsis`.
- **Available existing data (do NOT invent unavailable ratings!):**
  - Legacy snapshot (`ImdbRatings.kt` / `ImdbRatingsSettings.kt` lines 98–118):
    - `score.value` (`Double`, e.g. `8.8`)
    - `score.source` (`"IMDb personal dataset"` / `"Local IMDb rating"`)
    - `snapshot.importedAt` (`Date`)
    - `rating.votes` (`Long`, formatted integer vote count)
  - Rich metadata entity (`RichMetadataEntities.kt` lines 110–120 — already in repo, needs wiring!):
    - `imdbRating`, `imdbVotes`
    - `rtCriticsScore`, `rtCriticsState`, `rtAudienceScore`
    - `metacriticScore`
    - `letterboxdRating`
    - `traktScore`
    - `tmdbRating`
    - `awardsText`
- **Owner's required structure:**
  - Rename the ratings section heading to **`Ratings`** (not `IMDb Rating`).
  - Display **all available ratings** (not just IMDb; hide any source whose value is `null`).
  - **Clickable `Ratings` section:** Tapping opens a dedicated `RatingsDetailSheet` / view showing each available rating + brief details from existing data (`Snapshot: <date>`, `<N> votes`, source label, awards if present).
  - **`About` section exact order:**
    1. **Name** (`title.title`)
    2. **Genre** (`metadata.genres.joinToString(" · ")`)
    3. **Ratings** (compact single row/bento of all available ratings — clickable to open `RatingsDetailSheet`, followed by synopsis if present).
  - **Zero duplicate IMDb** anywhere in `About` or `Information`! (Keep the `"Correct title match"` fallback action in `Information` only when `listing?.id` is missing.)

### 2.5 Missing Transparent Logos & 4K Backdrops
- **4 verified root causes:**
  1. **`RichMetadataDatabase` / `MetadataEnrichmentCoordinator` is 100% disconnected from UI.** `rg` confirms **0 references** to `RichMetadataDatabase`, `MetadataEnrichmentCoordinator`, `imdbVotes`, or `rtCriticsScore` anywhere inside `app/src/main/java/com/mangoloads/player/ui/`!
  2. **`Cinema.kt` line 1847 forces `logoAllowed = false` for ALL remote backdrops:**
     ```kotlin
     is HeroLandscapeArtwork -> CinemaArtworkChoice(it.model, LocalArtworkRole.BACKDROP, false)
     ```
     And `rememberHeroArtwork` line 1829 sets `logoAllowed = true` **only** for local files marked `candidate.textless`! So transparent remote clearlogos (`FanartApiClient` / `TmdbApiClient` / `listing?.logo`) are **suppressed from ever replacing the plain system title text**.
  3. **`Cinema.kt` line 1857 passes `portraitOnly = true`** into `CinemaArtwork(...)`, forcing vertical posters (like `TRUE DETECTIVE / NIGHT COUNTRY` cropped horizontally to `"IGHT COUNTR"`) instead of landscape 4K backdrops!
  4. **`TmdbApiClient.kt` line 18 caps backdrops at `w1280` (720p)** instead of `original` (4K), and `pickBestLogo` line 98 ignores language-neutral (`null`/blank) clearlogos.
- **Note on Fanart.tv 4K:** `FanartApiClient.kt` line 30 already prefers `show4kbackground` / `movie4kbackground` and `hdtvlogo` / `hdmovielogo` / `clearlogo`, but only runs if `config.hasTmdb && config.hasFanart`.

### 2.6 Greyish Top Blur Slab on `Raaz` Header & "Hole-Cutout" Back / Three-Dot Buttons
- **Exact root cause (`Cinema.kt` lines 2564–2579):**
  ```kotlin
  if (!detailIme) CinemaScrollEdge(backdrop, edgeEnabled, detailEdgeProgress, pageInk,
      Modifier.align(Alignment.TopCenter), fixedExtentDp = 80f, ...)
  val detailHeaderScrimAlpha = detailEdgeProgress()
  if (detailHeaderScrimAlpha > 0.01f) {
      val statusTop = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
      Box(
          Modifier.align(Alignment.TopCenter).fillMaxWidth().height(statusTop + 72.dp)
              .background(
                  Brush.verticalGradient(
                      0f to pageInk.copy(alpha = 0.96f * detailHeaderScrimAlpha),
                      0.72f to pageInk.copy(alpha = 0.88f * detailHeaderScrimAlpha),
                      1f to Color.Transparent,
                  ),
              ),
      )
  }
  ```
- **Why it looks awful (matches `camera-photo-5.jpg` & `camera-photo-6.jpg` pixel-for-pixel):**
  1. The **opaque 96%→88% `pageInk` slab** completely smothers `CinemaScrollEdge`'s soft progressive blur (`11.dp * strength` with `EaseInOut` `DstIn` falloff).
  2. `<` and `...` buttons sit in a `Row` **above** that slab and sample the **raw un-smothered `backdrop`** — so they literally appear as bright circular holes showing red/orange artwork punched through a muddy grey bar!
  3. Because the slab ends abruptly at `statusTop + 72.dp`, scrolling text (`"ame from your local video"`) collides with `Raaz` right inside the header.
- **Exact fix:**
  - **REMOVE** lines 2566–2579 (`detailHeaderScrimAlpha` opaque box) entirely!
  - Let `CinemaScrollEdge` use its smooth `EaseInOut` progressive blur (`extentFraction = 0.5f`, or `fixedExtentDp = statusTopDp + 88f`) with **minimal contrast tint (`<= 0.18f` alpha max)** matching Apple's iOS 26/27 soft scroll edge effect (no grey slab!).
  - Fade the header title `alpha` smoothly with `detailEdgeProgress()` (0 at top over artwork, 1 once scrolled) with soft vertical gradient fade — never hard-cut below title text!
  - Ensure `<` and `...` buttons share the **same continuous underlying `backdrop`** and consistent `44.dp` visual diameter (`48.dp` accessible touch target) using Water's back chevron (`ic_water_chevron_back`) and ellipsis icons.

---

## 3. Water vs Player Architecture Comparison (Exact Reuse Matrix)

| Capability | Water Reference (`f636f72`) | Current Player (`e3af3d8`) | Decision |
| --- | --- | --- | --- |
| **Liquid Glass Engine** | `glasmio-glass/` (C++ SDF, AGSL, mip pyramid, lens) | `mango-glass/` (frozen) | **EXCLUDE** Water engine for now. Keep `LocalWaterSurfaceRenderer` seam! |
| **Floating Bottom Dock** | `GlassBottomBar.kt`: `58.dp` tall portrait, `44.dp` horizontal, **collapses to `44.dp × 44.dp` circle**, adjacent `44.dp` Search circle, `28.dp` icons, `20.dp` margin | Two divergent docks: `MangoCinemaDock` (`112.dp × 50.dp` stretched oval!) + `PlayerGlassDock` (all 4 tabs, red pill) | **ADOPT Water geometry** in ONE unified dock built on `WaterTabBar` + Search Pill |
| **Tab Switch Animation** | `GlassBottomBar.kt:558`: `spring(1f, 300f, 0.5f)` | `MangoCinemaDock` / `FloatingTabBar` | **ADOPT** critical spring (`snap()` when `LocalReduceMotion`) |
| **Scroll Collapse Motion** | `lerp(fullWidth, 44.dp, p)` × `lerp(58.dp, 44.dp, p)`, inset `7.dp * p` | `compact = rect(0f, px(112))` (wrong!) | **FIX** to `44.dp × 44.dp` circle! |
| **Back / Overflow Icons** | `SfSymbol.ChevronBack` (`chevron.left`, autoMirrored), `SfSymbol.Ellipsis` (`ellipsis`), toolbar size `17/24` ratio (`Medium`) | `CHEVRON_RIGHT` rotated `180°`! | **REPLACE** with `WaterIcon(WaterSymbol.ChevronBack)` (`ic_water_chevron_back`) & `WaterSymbol.Ellipsis` |
| **Navigation Transitions** | `IosNavigationMotion.kt`: `350ms` critical spring (`omega = 2π/0.3`), `0.3f` parallax, `0.1f` dim, corner clip | Ad-hoc Compose transitions | **ADOPT** `IosNavigationMotion` math (pure Kotlin, zero glass dependency!) |
| **Search Pill Integration** | `GlasmioFloatingSearch.kt` + `GlassSearchBar.kt`: `44.dp` circle adjacent to dock, expands into `44.dp` floating capsule search bar on tap, `300ms FastOutSlowInEasing`, `SearchTopPadding = 65.dp` | Separate Search tab screen / `MangoSearchField` | **PLAN** as dedicated Phase 6 (single unified `Dock + Search` pill container!) |
| **Settings / Sheets** | `GlasmioPreferenceEntry` (`52.dp`/`68.dp` rows, `26.dp` radius), `IosSheets` (`38.dp` top corners, `rootWindowInsets` Dialog fallback) | Custom `CinemaSettingsControls` | **REUSE** existing `ui/water/preference/` & `ui/water/ui/WaterSheets.kt` |
| **Top Scroll Edge Effect** | Apple iOS 26/27 soft progressive edge fade + subtle blur (never opaque grey wall) | `CinemaScrollEdge` smothered by `0.96f` `pageInk` slab! | **FIX** layering — remove opaque slab! |

---

## 4. Modern Apple iOS 26/27 Design Guidance (Verified Online)

From Apple's published Human Interface Guidelines (*Tab bars*, *Toolbars*, *Scroll views*, *Adopting Liquid Glass*):
1. **Tab bar minimization:** Float above content inset ~20–21 pt from left/right/bottom; minimize cleanly to a **compact circular pill** (1:1 aspect ratio) when scrolling down, expand fluidly when scrolling back up.
2. **Separate Search button:** Place Search as an adjacent circular glass button beside the tab bar pill — keeps primary navigation clean (Home / Movies / Shows) while making Search always one thumb-tap away.
3. **Scroll Edge Effect:** Use a **soft progressive blur + subtle fade band** where content meets floating bars. Never place an opaque grey strip on top of a blur layer — it kills both depth and readability.
4. **Toolbar button grouping:** Keep `Back` (`44.dp` circle) and `More` (`44.dp` circle) crisp, concentric, monochrome/white over media, and separated from scrolling content behind them.
5. **Regular vs Clear:** Use subtle translucent fills (never heavy opaque charcoal/grey) over colorful media, with adaptive luminance contrast and optional ~35% local dimming **only** behind white text when needed.

---

## 5. Phased, Mechanical Implementation Plan for Gemini Helium Low

> **Execution rule:** Complete **one task at a time**, in order. Verify before starting the next task. Commit directly to `main` in small batches. Keep Mango engine (`mango-glass/`, `mango-glass-compose/`) and signing/release config untouched.

---

### PHASE 1 — IMDb Logo Clipping Fix & Series Rating Colour Rules

#### Task 1.1 — Fix `ImdbSquircleBadge` vertical clipping & contrast
1. **Objective:** Stop `IMDb` text from being clipped/eaten at the bottom and make the badge readable.
2. **Current implementation:** `app/src/main/java/com/mangoloads/player/ui/cinema/RatingBadges.kt` lines 30–66 (`ImdbSquircleBadge`).
3. **Root cause:** Fixed `.height(22.dp)` + `.padding(vertical = 2.dp)` leaves `18.dp`, while `13.sp` SansSerif with `includeFontPadding = true` overflows and gets clipped by `.clip(BadgeSquircle)`. `CinemaPresentation.kt:561` also ignores `textColor` and hardcodes `Color.White` on `#F5C518` yellow.
4. **Reference implementation:** Standard iOS pill badge with proportional padding and `PlatformTextStyle(includeFontPadding = false)` + `LineHeightStyle(Alignment.Center, Trim.Both)`.
5. **Exact source locations:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/RatingBadges.kt` (`ImdbSquircleBadge`)
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt` line 561 (`ImdbRatingBadge`)
6. **Required changes:**
   - Replace `.height(22.dp)` with `.heightIn(min = 24.dp)` and `.padding(horizontal = 8.dp, vertical = 3.dp)`.
   - On BOTH `Text("IMDb")` and `Text(score)`: set `maxLines = 1`, `softWrap = false`, `lineHeight = 14.sp`, `style = TextStyle(..., platformStyle = PlatformTextStyle(includeFontPadding = false), lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both))`.
   - Use crisp `Color(0xFF111111)` (near-black) for `"IMDb"` and allow passing `scoreColor: Color` (default `Color(0xFF111111)` on yellow badge for WCAG AAA readability; remove muddy drop shadow).
   - Update `ImdbRatingBadge(value: Double, textColor: Color = ..., isSeries: Boolean = false, modifier: Modifier = Modifier)` so `textColor` is **no longer ignored**.
7. **Sequence:** Edit `RatingBadges.kt` → Edit `CinemaPresentation.kt:561`.
8. **Dependencies:** None.
9. **Edge cases:** Android fontScale `1.3x` / `1.5x` — `.heightIn(min = 24.dp)` grows smoothly without clipping!
10. **Verification:** Render check at `1.0x` and `1.3x` fontScale; run `python3 -m unittest discover -s scripts -p 'test_*.py'`.
11. **Acceptance criteria:** Zero bottom clipping on `"IMDb"`, crisp alignment vertically, no muddy shadow, builds clean.

#### Task 1.2 — Apply web-series rating colour rules (`> 8.5` green, `< 7.5` white)
1. **Objective:** Colour web series rating numbers green when strictly `> 8.5`, keep normal white when `< 7.5`, leave `7.5..8.5` unchanged.
2. **Current implementation:** `RatingBadges.kt` hardcodes `Color.White`; `AdaptiveRatingsBento.kt:128` hardcodes `Color.White` for all `scoreText`.
3. **Root cause:** No shared helper checks `isSeries` + rating threshold.
4. **Reference implementation:** Pure helper function.
5. **Exact source locations:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/RatingBadges.kt`
   - `app/src/main/java/com/mangoloads/player/ui/cinema/AdaptiveRatingsBento.kt`
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt:415` (pass `isSeries = title.isSeries`)
6. **Required changes:**
   - Add pure helper in `RatingBadges.kt`:
     ```kotlin
     internal fun seriesRatingScoreColor(rating: Double, isSeries: Boolean, onYellowBadge: Boolean = false, defaultColor: Color = Color.White): Color =
         when {
             !isSeries -> defaultColor
             rating > 8.5 -> if (onYellowBadge) Color(0xFF0A6E2A) else Color(0xFF30D158)
             rating < 7.5 -> Color.White
             else -> defaultColor
         }
     ```
     *(If owner prefers bright green even on yellow, verify contrast; dark forest green `#0A6E2A` passes contrast on `#F5C518` yellow while `#30D158` shines on dark bento tiles!)*
   - Wire `isSeries` from `title.isSeries` into `ImdbRatingBadge(...)` and `RatingCardItem` (add optional `val scoreColor: Color = Color.White` to `RatingCardItem`).
   - Add a JVM unit test covering `8.6 -> green`, `8.5 -> default`, `7.5 -> default`, `7.4 -> white`, and `isSeries = false, 9.2 -> default`.
7. **Sequence:** Helper → Unit test → Wire into `ImdbSquircleBadge`, `RatingBentoTile`, `CinemaPresentation`.
8. **Dependencies:** Task 1.1.
9. **Edge cases:** Boundary values `8.5` (NOT `> 8.5`) and `7.5` (NOT `< 7.5`). Movies must NOT turn green.
10. **Verification:** JVM unit test passes + visual check on `True Detective` (`8.8`, series → green) vs a movie.
11. **Acceptance criteria:** Exact boundary rules pass; unrelated text and movie ratings unchanged.

---

### PHASE 2 — Remove Unwanted `Trailers` / Online Preview Section

#### Task 2.1 — Remove `item(key = "trailers")` from `TitlePage`
1. **Objective:** Permanently remove `Trailers`, `Play online preview`, and `"Online previews are paused after a previous incident."` from appearing below `Related`.
2. **Current implementation:** `Cinema.kt` lines 2460–2485 (`item(key = "trailers")` calling `OnlinePreviewAction`).
3. **Root cause:** Legacy preview UI block rendered unconditionally whenever `ownedTrailer != null || listing?.id?.startsWith("tt") == true`.
4. **Reference implementation:** N/A (removal).
5. **Exact source locations:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 2460–2485.
   - `scripts/test_online_trailer_lifecycle.py` line 131.
   - `scripts/test_batch8_presentation_contract.py` line 12.
6. **Required changes:**
   - Delete lines 2460–2485 (`item(key = "trailers") { ... }`) in `Cinema.kt`.
   - Keep `requestLocalTrailer()` only if still referenced by the `More` menu item at line 2606 (`ownedTrailer != null`).
   - Update `scripts/test_online_trailer_lifecycle.py` and `scripts/test_batch8_presentation_contract.py` to assert `OnlinePreviewAction` is **not** rendered below `Related` on `TitlePage` (do NOT delete the test files!).
   - Verify via `rg -n "OnlinePreviewAction|Online previews are paused" app/src/main/java/com/mangoloads/player/ui/cinema/` that zero calls remain in `TitlePage`.
7. **Sequence:** Delete block in `Cinema.kt` → Update both Python contracts → Run `rg` audit → Run Python test suite.
8. **Dependencies:** None.
9. **Edge cases:** Check no other composable renders `"Trailers"` or `"Play online preview"` conditionally on `TitlePage`. Check `Settings -> Trailers` (line 3244/3276) separately — leave intact unless owner requests removing the settings privacy toggle too.
10. **Verification:** `python3 -m unittest scripts/test_online_trailer_lifecycle.py scripts/test_batch8_presentation_contract.py` passes + visual scroll below `Related` goes directly to `Cast & Crew`.
11. **Acceptance criteria:** Zero `"Trailers"` / `"Play online preview"` / `"paused after a previous incident"` UI below `Related`.

---

### PHASE 3 — Redesign `Ratings` & Deduplicate `About`

#### Task 3.1 — Build unified `TitleRatingEntry` model & collector (zero invented ratings)
1. **Objective:** Collect all **genuinely available** ratings from both `StoreListing`/`RatingsSnapshot` AND `RichMetadataEntity` (when present) into one clean list.
2. **Current implementation:** `Cinema.kt` lines 2508–2518 manually builds a 1-item `listOf(RatingCardItem("IMDb", ...))`.
3. **Root cause:** Ignores `RichMetadataEntity` (`imdbVotes`, `rtCriticsScore`, `rtAudienceScore`, `metacriticScore`, `letterboxdRating`, `traktScore`, `tmdbRating`, `awardsText`) and ignores legacy `RatingsSnapshot` (`importedAt`, `votes`).
4. **Reference implementation:** Extend `RatingCardItem` in `AdaptiveRatingsBento.kt`.
5. **Exact source locations:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/AdaptiveRatingsBento.kt`
   - `app/src/main/java/com/mangoloads/player/ui/library/ImdbRatingsSettings.kt` (read `snapshot.importedAt` and `snapshot.ratings[id]?.votes`)
6. **Required changes:**
   - Extend `RatingCardItem` with optional detail fields:
     ```kotlin
     internal data class RatingCardItem(
         val source: String,
         val scoreText: String,
         val subtitle: String? = null,
         val accentColor: Color = Color(0xFFF5C518),
         val scoreColor: Color = Color.White,
         val voteCount: Long? = null,
         val snapshotDate: String? = null,
         val detailNote: String? = null,
     )
     ```
   - Create helper `collectAvailableRatings(listing, snapshot, richMetadata, isSeries)` that adds ONLY non-null ratings (`IMDb`, `Rotten Tomatoes Critics`, `Rotten Tomatoes Audience`, `Metacritic`, `Letterboxd`, `Trakt`, `TMDB`) with real vote counts / snapshot dates. Never fabricate values!
7. **Sequence:** Extend data class → Add helper → Add unit test for null-filtering and IMDb snapshot binding.
8. **Dependencies:** Task 1.2.
9. **Edge cases:** Title with zero ratings → returns `emptyList()`, section hides cleanly.
10. **Verification:** Unit tests for 0, 1, 3, and 6 rating sources.
11. **Acceptance criteria:** Only real non-null ratings appear; vote count & snapshot date match `ImdbDetailFact`.

#### Task 3.2 — Create interactive `RatingsDetailSheet` (opens on tap)
1. **Objective:** Clicking the `Ratings` section opens a clean dedicated sheet displaying all available ratings + brief details (rating snapshot date, vote count, source, awards if present).
2. **Current implementation:** No interactive ratings sheet exists; `ImdbDetailFact` dumps text inside `Information`.
3. **Root cause:** Missing click handler and modal view.
4. **Reference implementation:** Use `WaterSheets` (`38.dp` top corners, `(-5).dp` toolbar offset) or Player's existing `CinemaActionSheet` + `WaterIcon(WaterSymbol.Close)`.
5. **Exact source locations:**
   - New file: `app/src/main/java/com/mangoloads/player/ui/cinema/RatingsDetailSheet.kt`
   - Wire state `var showRatingsSheet by remember(title.key) { mutableStateOf(false) }` in `Cinema.kt` `TitlePage`.
6. **Required changes:**
   - Render heading `"Ratings"` + close button.
   - For each `RatingCardItem`: show source name (accent), score (`scoreColor`), brief subtitle (`"<N> votes · Snapshot: <date>"` or source label).
   - If `awardsText != null`, show awards callout below.
   - Dismiss on back gesture, close icon, or scrim tap.
7. **Sequence:** Create `RatingsDetailSheet.kt` → Wire state in `Cinema.kt`.
8. **Dependencies:** Task 3.1.
9. **Edge cases:** Reset `showRatingsSheet = false` on title change (`remember(title.key)`). Android 15 Dialog cutout insets safe.
10. **Verification:** Tap `Ratings` in `About` → sheet opens showing all available ratings, snapshot date, and vote count; back dismisses cleanly.
11. **Acceptance criteria:** Zero duplicate ratings, clean sheet dismissal, zero fabricated data.

#### Task 3.3 — Deduplicate `About` and enforce exact order `1. Name → 2. Genre → 3. Ratings`
1. **Objective:** Remove duplicate IMDb from `About` and enforce exact order: `1. Name`, `2. Genre`, `3. Ratings` (clickable).
2. **Current implementation:** `Cinema.kt` lines 2505–2528 shows `AdaptiveRatingsBento` above card, then `Name`, `Genre`, **`ImdbRatingBadge`** again, then synopsis.
3. **Root cause:** `e3af3d8` added `AdaptiveRatingsBento` without removing the old `ImdbRatingBadge` inside the `About` card.
4. **Exact source locations:** `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 2505–2528 and `2537` (`ImdbDetailFact`).
5. **Required changes:**
   - Inside `item(key = "about")`:
     - Remove the standalone `AdaptiveRatingsBento` rendered **above** the card.
     - Remove `ImdbRatingBadge(...)` from **inside** the card.
     - Order inside the `About` card:
       1. `Name`: `Text(title.title, style = MaterialTheme.typography.titleMedium)`
       2. `Genre`: `metadata.genres.takeIf { it.isNotEmpty() }?.let { Text(it.joinToString(" · "), color = Muted) }`
       3. `Ratings` (renamed from `"IMDb Rating"`): clickable `Column` (`.clickable { showRatingsSheet = true }` + chevron-right cue) titled `"Ratings"` containing `AdaptiveRatingsBento(availableRatings, awardsText)`.
       4. Optional `ExpandableSynopsis` below.
   - In `Information` section (line 2537): **remove the duplicate rating display** from `ImdbDetailFact` when `score != null` (keep ONLY the `"Correct title match"` button when `listing == null || !listing.id.startsWith("tt")`).
6. **Sequence:** Edit `Cinema.kt:2505–2528` → Update `ImdbDetailFact` in `ImdbRatingsSettings.kt`.
7. **Dependencies:** Tasks 3.1, 3.2.
8. **Edge cases:** Title with synopsis only, genre only, or ratings only still renders cleanly without blank gaps.
9. **Verification:** Inspect `True Detective` `About` section: `IMDb` appears **once** (under `Ratings`), exact order `Name → Genre → Ratings`.
10. **Acceptance criteria:** Zero duplicate IMDb in `About` or `Information`; clicking `Ratings` opens `RatingsDetailSheet`.

---

### PHASE 4 — Fix Top Blur Slab & Button Cutout Compositing (`Raaz` Header)

#### Task 4.1 — Remove opaque grey `detailHeaderScrimAlpha` slab & fix `<` / `...` icons
1. **Objective:** Eliminate the muddy grey slab around `Raaz` and make `<` and `...` buttons blend naturally over the soft progressive blur instead of looking like holes cut into a grey strip.
2. **Current implementation:** `Cinema.kt` lines 2564–2598.
3. **Root cause:** Lines 2566–2579 draw a `0.96f → 0.88f` opaque `pageInk` vertical gradient **on top of** `CinemaScrollEdge`. Lines 2585–2587 also use rotated `CHEVRON_RIGHT` instead of `WaterSymbol.ChevronBack`.
4. **Reference implementation:** Water `GlasmioToolbarDefaults` (`44.dp` circle buttons, `16.dp` outer margin) + iOS 26/27 soft progressive scroll edge.
5. **Exact source locations:** `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 2564–2598; `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaScrollEdge.kt` lines 44–80.
6. **Required changes:**
   - **DELETE** lines 2566–2579 (`val detailHeaderScrimAlpha = ... if (detailHeaderScrimAlpha > 0.01f) { ... }`) in `Cinema.kt`!
   - Replace `fixedExtentDp = 80f` on `CinemaScrollEdge` with `fixedExtentDp = (statusTopDp + 88f)` so the blur extends smoothly past the header row and never clips sharply below the title text.
   - In `CinemaScrollEdge.kt` line 75: keep contrast wash subtle (`0.18f` max at `0f`, `0.06f` at `0.55f`, `0f` at `1f` — never `0.96f`!).
   - In `Cinema.kt` line 2589 (`Text(title.title, ...)`): fade title opacity with `.graphicsLayer { alpha = detailEdgeProgress() }` so it stays clean at the top and never collides sharply with unblurred content while scrolling.
   - Replace `PlayerGlyphIcon(PlayerGlyph.CHEVRON_RIGHT, ... rotationZ = 180f)` with `WaterIcon(WaterSymbol.ChevronBack, "Back to library", size = 20.dp, tint = Color.White, mirrored = true)` (visual circle `44.dp`, outer hit target `48.dp`, horizontal margin `16.dp`).
   - Replace `PlayerGlyphIcon(PlayerGlyph.MORE, ...)` with `WaterIcon(WaterSymbol.Ellipsis, null, size = 20.dp, tint = Color.White)`.
7. **Sequence:** Delete opaque slab → Tune `CinemaScrollEdge` falloff → Fade title alpha → Swap Back & More icons.
8. **Dependencies:** None.
9. **Edge cases:** Check `detailIme == true`, RTL layout (chevron auto-mirrors), and API < 33 fallback (subtle `0.18f` scrim keeps text readable without grey slab).
10. **Verification:** Scroll `Raaz` (`camera-photo-5` & `camera-photo-6` scenario) — cast portraits / local frame blur smoothly behind `<`, `Raaz`, and `...` with NO grey strip and NO sharp text collision.
11. **Acceptance criteria:** No opaque grey slab, no hole-cutout contrast jump between buttons and header strip, clean `ChevronBack` and `Ellipsis` icons.

#### Task 4.2 — Soften Hero `cleanFooter` scrim & fix Info `(i)` button surface
1. **Objective:** Stop the hero Info `(i)` button from looking like a dead grey circle over a bluish backdrop.
2. **Current implementation:** `CinemaHeroBackground.kt` lines 36–39 (`cleanFooter = true` paints solid `#19181B` over bottom 36%–60%); `CinemaGlass.kt` line 25 falls back to solid `#29292C`; `CinemaPresentation.kt` line 438 uses `PlayerGlyph.INFO`.
3. **Root cause:** Opaque `#19181B` gradient wall covers the bluish artwork before the user's eye even reaches `(i)`, and `CinemaGlass` uses a high `foregroundContrast = .65f` + `Color.White @ .12f` wash / solid `#29292C` fallback.
4. **Exact source locations:**
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaHeroBackground.kt` lines 36–47
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaGlass.kt` lines 18–28
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt` lines 436–439
5. **Required changes:**
   - In `CinemaHeroBackground.kt`: soften `cleanFooter` gradient so it starts lower and stays translucent behind the Play/Info row:
     - `0f..0.55f`: `Transparent`
     - `0.78f`: `canvas.copy(alpha = 0.25f)`
     - `0.94f`: `canvas.copy(alpha = 0.72f)`
     - `1f`: `canvas`
   - In `CinemaGlass.kt`: lower `foregroundContrast` on round control from `.65f` to `.22f` and tint to `Color.White.copy(alpha = 0.10f)`; for non-glass fallback use `Color.White.copy(alpha = 0.14f)` translucent surface with `0.5.dp` `Color.White.copy(alpha = 0.24f)` border (NOT opaque flat `#29292C` grey!).
   - In `CinemaPresentation.kt`: keep visual circle `44.dp` (`48.dp` touch target wrapper), use `WaterIcon(WaterSymbol.InfoCircle, "Title information", size = 22.dp, tint = Color.White)`.
6. **Sequence:** Soften `CinemaHeroBackground` → Tune `CinemaGlass` → Update `(i)` button icon & size.
7. **Dependencies:** None.
8. **Edge cases:** Verify white text legibility on bright hero artwork (use `cinemaHeroForegroundStyle` shadow which is already applied).
9. **Verification:** Inspect `True Detective` hero: bluish background shows cleanly behind `(i)` button instead of flat grey wall.
10. **Acceptance criteria:** `(i)` button no longer looks flat grey over bluish hero; text stays legible.

---

### PHASE 5 — Transparent Logos, 4K Artwork & Metadata Pipeline Wiring

#### Task 5.1 — Upgrade `TmdbApiClient` to request 4K/original backdrops & neutral logos
1. **Objective:** Request full-resolution 4K backdrops and language-neutral clearlogos when available.
2. **Current implementation:** `TmdbApiClient.kt` line 18 uses `w1280` (720p); line 98 checks only `iso_639_1 == "en"`.
3. **Exact source locations:** `app/src/main/java/com/mangoloads/player/data/metadata/TmdbApiClient.kt` lines 17–26, 93–103.
4. **Required changes:**
   - Change `IMG_BACKDROP` from `w1280` to `original` (or keep `w1280` helper for thumbnails and add `heroBackdropUrl(path)` using `IMG_ORIGINAL`).
   - In `pickBestLogo`: accept `iso_639_1 == "en"` first, fall back to `isNull("iso_639_1") || optString("iso_639_1").isBlank()`, prefer `.png` over `.svg`/`.jpg`, then highest `vote_average`.
5. **Sequence:** Edit `TmdbApiClient.kt`.
6. **Dependencies:** None.
7. **Edge cases:** Guard huge images inside Coil with sensible display sizing / disk caching (`ArtworkDiskCache`) so memory doesn't spike on 8 GB phones.
8. **Verification:** Unit test `pickBestLogo` with `en`, `null`, and `png` candidates.
9. **Acceptance criteria:** `heroBackdropUrl` returns `/t/p/original/...`; neutral logos accepted.

#### Task 5.2 — Allow transparent remote logos & textless backdrops on Hero (`Cinema.kt`)
1. **Objective:** Stop forcing `logoAllowed = false` for remote backdrops and stop forcing vertical cropped posters (`portraitOnly = true`) when a clean textless landscape backdrop + clearlogo exists.
2. **Current implementation:** `Cinema.kt` lines 1826–1833, 1847, 1857.
3. **Root cause:** `HeroLandscapeArtwork` hardcodes `logoAllowed = false` (line 1847), and `CinemaArtwork` hardcodes `portraitOnly = true` (line 1857).
4. **Exact source locations:** `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt` lines 1811–1860.
5. **Required changes:**
   - Change `HeroLandscapeArtwork` to carry `val logoAllowed: Boolean = true` when sourced from a verified textless/Fanart/TMDB backdrop.
   - Pass `logoAllowed = it.logoAllowed` at line 1847 instead of hardcoded `false`.
   - When `hasSeparateLogo == true` AND a landscape backdrop is present, prefer it with `portraitOnly = false` (using `ContentScale.Crop` centered/top-weighted) so `NIGHT COUNTRY` vertical poster text is NOT cropped horizontally into `"IGHT COUNTR"`.
   - Keep `portraitOnly = true` ONLY when no textless backdrop exists and fallback is a poster.
6. **Sequence:** Update `HeroLandscapeArtwork` → Update `CinemaHeroArtwork` → Update `rememberHeroArtwork` order.
7. **Dependencies:** Task 5.1.
8. **Edge cases:** Posters with baked-in text must STILL keep `logoAllowed = false` so we don't stack two logos on top of each other.
9. **Verification:** Verify `True Detective` displays transparent clearlogo (or clean textless backdrop) with zero cropped `"IGHT COUNTR"` lettering.
10. **Acceptance criteria:** Transparent logos render cleanly when available; baked-in poster text never double-stacks with a logo.

#### Task 5.3 — Wire `RichMetadataDatabase` to UI & `TitlePage`
1. **Objective:** Connect the already-built `RichMetadataEntity` (4K backdrop, clearlogo, multi-source ratings, `imdbVotes`, awards) into `CinemaPresentation` and `TitlePage`.
2. **Current implementation:** `RichMetadataDatabase` has **0 references** in `ui/`!
3. **Exact source locations:**
   - `app/src/main/java/com/mangoloads/player/data/metadata/RichMetadataEntities.kt`
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaPresentation.kt`
   - `app/src/main/java/com/mangoloads/player/ui/cinema/Cinema.kt`
4. **Required changes:**
   - Create a small composable helper `rememberRichMetadata(title: LocalTitle): RichMetadataEntity?` backed by `RichMetadataDatabase.get(context).dao()` queried on `Dispatchers.IO`.
   - Feed `selectedBackdropLocalPath ?: selectedBackdropUrl` → `remoteBackdrop`, `selectedClearLogoLocalPath ?: selectedClearLogoUrl` → `remoteLogo` (falling back seamlessly to `listing?.backdrop` / `listing?.logo` when `null`).
   - Feed `richMetadata` into `collectAvailableRatings(...)` from Task 3.1.
5. **Sequence:** Create `rememberRichMetadata` → Wire into `FeaturedPager` & `TitlePage`.
6. **Dependencies:** Tasks 3.1, 5.2.
7. **Edge cases:** Offline/unconfigured TMDB key → returns `null` immediately with zero network call or crash. Never run DB queries on Main thread!
8. **Verification:** Works offline (`null` fallback) AND surfaces rich 4K/logo/ratings when populated.
9. **Acceptance criteria:** Zero Main-thread Room queries; offline mode unchanged; rich metadata appears automatically when present.

---

### PHASE 6 — Unified Water Dock Geometry, Collapsed 1:1 Circle & Search Pill Plan

> **Architecture rule:** Do **NOT** copy Water's `glasmio-glass` rendering engine here. Reuse Water's **exact geometry, proportions, spacing, collapse math, and spring physics** via `WaterTabBar` / `WaterSearchBar` backed by `LocalWaterSurfaceRenderer` (so glass drops in later with zero refactor!).

#### Task 6.1 — Fix `MangoCinemaDock` elongated `112.dp` pill → `44.dp × 44.dp` circle (immediate hotfix)
1. **Objective:** Fix the stretched `Home` oval in `camera-photo-3.jpg` and align dock height/margins with Water.
2. **Current implementation:** `app/src/main/java/com/mangoloads/player/ui/cinema/MangoCinemaDock.kt` lines 57, 64–65, 72.
3. **Root cause:** `compact = rect(0f, px(112).coerceAtMost(railWidth))` draws a `112.dp × 50.dp` oval! Height is `56.dp` instead of Water's `58.dp`.
4. **Reference implementation:** Water `GlassBottomBar.kt` lines 143–149, 476–496.
5. **Exact source locations:** `app/src/main/java/com/mangoloads/player/ui/cinema/MangoCinemaDock.kt` (ONLY adjust geometry constants — do NOT modify `mango-glass/`!).
6. **Required changes:**
   - Bar height: **`58.dp`** (was `56.dp`).
   - Collapsed `compact` width: **`px(44)`** (centered square `44.dp × 44.dp` with `top = b.top + px(7)`, `bottom = b.bottom - px(7)` — matching Water's `(58 - 44)/2 = 7.dp` vertical inset!).
   - Detached Search button width: **`px(44)`** (was `px(52)`) — matching `CompactBottomControlSize`.
   - Gap between collapsed pill and Search circle: **`px(10)`**.
   - Icon size: **`26.dp`–`28.dp`** (`CompactBottomControlIconSize = 28.dp`) on compact/portrait.
   - Selected color: **monochrome crisp white** (`Color.White` active, `Color.White @ 0.70f` inactive) with subtle `White @ 0.14f` capsule indicator — **remove harsh solid red pill** unless owner explicitly enables accent tint!
7. **Sequence:** Edit `MangoCinemaDock.kt` lines 57–104.
8. **Dependencies:** None.
9. **Edge cases:** Check RTL (`rtl` branch of `rect(...)`) and verify `player-dock-tab-0..3` semantics test tags stay intact!
10. **Verification:** Expand & collapse dock on Home scroll: collapsed `Home` is a **1:1 circle**, never a stretched oval!
11. **Acceptance criteria:** `Home` collapsed aspect ratio = `1:1` (`44.dp × 44.dp`), Search circle = `44.dp × 44.dp`, tabs stay tappable in both states.

#### Task 6.2 — Consolidate into single Water Dock + Floating Search Pill architecture (Next Update Blueprint)
1. **Objective:** Unify `PlayerGlassDock` and `WaterTabBar` into **one reusable floating dock + adjacent Search pill** matching Water's `GlasmioFloatingSearch.kt` + `GlassBottomBar.kt`.
2. **Design architecture (no glass engine yet):**
   - **Expanded state (`collapse == 0f`):**
     - Left pill (`weight(1f)`, height `58.dp`, `Capsule()`): **3 primary tabs** (`Home`, `Movies`, `Shows`).
     - Gap: `8.dp`–`10.dp`.
     - Right circle (`44.dp` or `58.dp` matching bar visually, icon `28.dp`): **Search button** (`WaterSymbol.Search`).
   - **Collapsed state (`collapse == 1f`, scrolled down):**
     - Left pill morphs horizontally & vertically to a **`44.dp × 44.dp` 1:1 circle** showing ONLY the **active tab icon** (e.g. `Home` icon).
     - Right **Search circle** stays pinned at trailing edge (`44.dp × 44.dp`).
     - Tap collapsed pill → springs back to expanded (`collapse = 0f`).
   - **Search Active state (when user taps Search pill):**
     - Floating Search pill expands smoothly across the full bottom width (`margin = 20.dp` horizontal, height `44.dp`–`50.dp`, `300ms FastOutSlowInEasing`, `imePadding()` aware!).
     - Left 3-tab pill compresses/fades cleanly (`alpha = 1f - searchProgress`, scale `0.9f`) out of the way.
     - Trailing `44.dp` circular `X` close button appears on the right to dismiss search and restore dock!
     - Back press closes search first (before popping route) when IME is hidden.
   - **Exact Motion Specs (from Water source):**
     - Tab selection indicator slide: `spring(dampingRatio = 1f, stiffness = 300f, visibilityThreshold = 0.5f)`.
     - Dock collapse/expand: `spring(dampingRatio = 0.85f, stiffness = 320f)` (`snap()` if `LocalReduceMotion`).
     - Search expand/collapse: `tween(durationMillis = 300, easing = FastOutSlowInEasing)`.
     - Push/pop route navigation: Water `IosNavigationMotion` (`350ms` critical spring, `0.3f` parallax, `0.1f` dim overlay, corner clip).
3. **Exact files to update:**
   - `app/src/main/java/com/mangoloads/player/ui/water/ui/WaterTabBar.kt` (add `collapseProgress: () -> Float`, `searchActive: Boolean`, `onSearchClick: () -> Unit` parameters)
   - `app/src/main/java/com/mangoloads/player/ui/water/ui/WaterSearchBar.kt` (connect inline expand/dismiss)
   - New helper: `app/src/main/java/com/mangoloads/player/ui/water/navigation/WaterNavMotion.kt` (port pure-Kotlin `IosNavigationMotion.kt` spring math — ZERO `glasmio-glass` import!)
   - `app/src/main/java/com/mangoloads/player/ui/cinema/CinemaDock.kt` (wire non-Mango path to unified `WaterTabBar + Search Pill`)
4. **Dependencies:** Task 6.1.
5. **Edge cases:**
   - Keyboard (`IME`) opens while searching → bar rides above keyboard via `imePadding()` with zero overlap.
   - Small screens / fontScale `1.3x` → labels truncate cleanly (`maxLines = 1, TextOverflow.Clip`).
   - Portrait vs short landscape (`height < 600.dp`) → switch to `Horizontal` (`44.dp` tall, side-by-side icon + label).
   - Keep `LocalWaterSurfaceRenderer` as the ONLY surface seam so Water's Liquid Glass engine drops in later cleanly!
6. **Verification:** Expand → scroll down (1:1 circle) → scroll up (expands) → tap Search (dock merges/expands into search bar) → type → tap X (restores dock) → switch tabs (smooth spring) → press Back (collapses search before exiting).
7. **Acceptance criteria:** Single unified geometry, zero stretched pills, smooth 60/120 Hz transitions, `LocalReduceMotion` respected, zero glass-engine imports.

---

### PHASE 7 — Additional Polish & Blind-Spot Fixes

#### Task 7.1 — Fix `Raaz` local still frame black letterbox bars
- **Location:** `Cinema.kt` around line 2318 (`"Still frame from your local video"`).
- **Fix:** Use `ContentScale.Crop` instead of `ContentScale.Fit` on the rounded still frame container (when a real video frame is shown) so baked-in black bars don't show inside the card.

#### Task 7.2 — Soften Cast & Crew placeholder avatars (`MB / MS / GD`)
- **Location:** `CinemaPresentation.kt` (`ProfileAvatar` / `CreditPortrait`).
- **Fix:** Replace bright saturated purple circles with muted cinematic slate/neutral gradient tones (`#2C313A` → `#1E2128` etc.) matching dark cinema theme, so missing portraits don't visually scream over the artwork.

#### Task 7.3 — Keep `Settings` transitions & icons consistent with Water
- **Location:** `Cinema.kt` lines 1500–1570 (`Settings` sheet header), `CinemaSettingsControls.kt`.
- **Fix:** Replace rotated `CHEVRON_RIGHT` back arrow with `WaterIcon(WaterSymbol.ChevronBack, mirrored = true)`, `PROFILE_SETTINGS` with `WaterSymbol.Gearshape`, and `CLOSE` with `WaterSymbol.Close`. Keep row heights `52.dp` / `68.dp` and card corner radius `26.dp`.

---

## 6. Verification Checklist (After Every Phase)

1. **Python source contracts:**
   ```bash
   python3 -m unittest discover -s scripts -p 'test_*.py'
   ```
   *(Note: `test_nextlib_build_policy.py` requires initialized `vendor/nextlib` submodule; all other 163+ tests must pass 100%.)*
2. **Compilation & JVM unit tests:**
   ```bash
   ./gradlew :app:compileDebugKotlin :app:testDebugUnitTest
   ```
3. **Never touch:**
   - `mango-glass/`, `mango-glass-compose/` (frozen)
   - `app/build.gradle.kts` `signingConfigs`, `applicationId`, `versionCode`, `buildTypes`
   - `.github/workflows/`
   - `app/src/main/res/xml/backup_rules.xml`
   - Room database schemas & `Media3PlaybackBackend.kt`
4. **Release rule (from `AGENTS.md`):** A batch is only **complete** once its permanently signed ARM64 APK is published and live in GitHub Releases (`com.mangoloads.player`). Do not claim physical OPPO Reno10 5G CPH2531 verification from CI alone.

---

## 7. Quick-Start Copy-Paste Prompt for Gemini Helium Low

```text
You are executing Task <TASK_ID> (e.g., 1.1) from docs/MASTER_UI_CORRECTIONS_AND_WATER_PLAN.md in Batmancpu/Player on branch main.

Strict instructions:
1. Read ONLY docs/MASTER_UI_CORRECTIONS_AND_WATER_PLAN.md (Section 5, Task <TASK_ID>) and the exact files listed for that task.
2. Follow every exact requirement, line number, dp/sp value, colour hex, and icon symbol specified. Do NOT redesign or improvise.
3. Do NOT integrate Water's glasmio-glass rendering engine (no C++, AGSL, shaders, backdrop mip pyramids, or blob morphs).
4. Do NOT touch mango-glass/, mango-glass-compose/, signingConfigs, applicationId, versionCode, .github/workflows/, backup_rules.xml, Room schemas, or Media3PlaybackBackend.kt.
5. After making ONLY Task <TASK_ID>'s edits, run:
   python3 -m unittest discover -s scripts -p 'test_*.py'
   (plus Gradle unit tests if available) and fix only failures caused by your task.
6. Commit directly to main with a focused conventional commit message and add a 2-line dated entry to AGENTS.md and DEVELOPMENT_LOG.md.
7. Report briefly in plain English what changed, what was verified, and whether any blocker remains.
```
