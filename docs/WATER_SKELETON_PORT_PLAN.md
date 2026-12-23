# Water → Player Non-Glass UI Skeleton Implementation Plan

> **Purpose:** Port **everything except the Liquid Glass engine** (no `glasmio-glass`, no C++ SDF, no AGSL shaders, no backdrop capture, no refraction, no liquid blob/union morphs) from `Batmancpu/Water` (`main`) into `Batmancpu/Player` (`main`) as a **clean, working, compile-tested UI skeleton**.
>
> When Water's Liquid Glass engine is perfected, it will plug into **one single seam** (`LocalSkeletonSurfaceRenderer`) without refactoring screen layouts, spacing, typography, icons, or navigation.
>
> **Prepared:** 2026-12-22 · **Source reference:** `Batmancpu/Water` (`glasmio-core`, `glasmio-icons`, `glasmio-preference`, `glasmio-scaffold`, `glasmio-ui`) · **Target:** `Batmancpu/Player` (`com.mangoloads.player`).

---

## 0. Hard Boundaries (DO NOT VIOLATE)

1. **EXCLUDE all Liquid Glass engine code from Water:**
   - Do **NOT** port anything from `glasmio-glass/` (including `src/main/cpp/`, `render/`, `NavigationGlass*`, `LiquidMenu*`, `NativeControl*`, `Detached*`, `ProgressiveBackdropBlur.kt`, `GlassMorphRenderer.kt`, `GlassDiffusion.kt`, `GlassConvexity.kt`, `InteractiveHighlight.kt`, `DampedDragAnimation.kt`).
   - Do **NOT** port liquid blob indicator morphing, refraction, chromatic aberration, or real-time backdrop sampling.
2. **KEEP Player's frozen Mango glass and release pipelines untouched:**
   - Do **NOT** modify `mango-glass/`, `mango-glass-compose/`, `app/build.gradle.kts` `signingConfigs`/`applicationId`/`versionCode`/`buildTypes`, `.github/workflows/`, `app/src/main/res/xml/backup_rules.xml`, Room schemas, SAF logic, or playback decoders (`Media3PlaybackBackend.kt`, `nextlib-media3ext`).
   - Do **NOT** remove existing identifiers/files checked by `scripts/test_*.py`.
3. **ZERO Apple copyrighted binaries/assets:**
   - Do **NOT** copy SF Pro font files (`.ttf`/`.otf`).
   - Do **NOT** copy `sfcompose` / CoreGlyphs symbol geometry assets or `glasmio_tapback_*.webp` or `glasmio_listening_*.png` or `ios27_wallpaper_*.png`.
   - Use host `FontFamily.Default` / `SansSerif` for text and Player's own Apache/original vector drawables (plus clean new vector drawables where missing) behind the Water-style semantic icon API.
4. **Main-branch, small-batch discipline:**
   - Commit directly to `main` in small, single-purpose commits.
   - After every batch, run:
     ```bash
     python3 -m unittest discover -s scripts -p 'test_*.py'
     ```
     and Gradle compilation/tests via `./scripts/ci_gradle.sh` (or `./gradlew :app:testDebugUnitTest :app:compileDebugKotlin` where available).
5. **Do not claim phone/GPU acceptance from CI.** Physical OPPO Reno10 5G CPH2531 verification remains separate.

---

## 1. Architecture: Module-to-Module Mapping

| Water Module | Port? | Target Package in Player | What Gets Ported | What Gets Stubbed / Excluded |
| --- | --- | --- | --- | --- |
| `glasmio-core` | **YES** | `com.mangoloads.player.ui.water.core` | `GlasmioTypography.kt` (all 11 styles + 12 Dynamic Type sizes), `GlasmioTheme.kt` (shapes, spacing, motion, color scheme builder), `GlassTokens.kt` (`GlassColors`, `GlassDimensions`, `IosPageHorizontalPadding`, `IosCardGroupSpacing`, `IosTypography`), `GlasmioSafeArea.kt`, `GlasmioDisplayCutoutFix.kt`, `SwipeBackExclusion.kt` | `supportsLiquidGlassShaders()` / `usesRefraction` become read-only compatibility flags returning `false` in skeleton mode; `LocalGlassAppearance` keeps `reduceTransparency` & `liquidGlassEnabled` |
| `glasmio-glass` | **NO** | `com.mangoloads.player.ui.water.surface` (**NEW tiny seam file**) | Only the **enum/data types** needed by UI signatures: `GlassEmphasis` (`Regular`, `Prominent`), `GlassSurfaceStyle` (`Regular`, `Navigation`, `Clear`), `GlasmioToolbarActionStyle` (`Merged`, `Separated`), and `LocalSkeletonSurfaceRenderer` | **Entire rendering engine excluded.** Default renderer draws flat/translucent solid surface + `0.5.dp` hairline border (no blur, no shader, no backdrop, no C++, no blob) |
| `glasmio-icons` | **PARTIAL** | `com.mangoloads.player.ui.water.icons` | `GlasmioIcon`, `GlasmioIconProvider`, `GlasmioIconResolver`, `LocalGlasmioIconResolver`, `LocalGlasmioIconTint`, `LocalSfToolbarSymbols`, `SfSymbol` semantic enum, `SfLeadingCheckmark`, optical toolbar sizing (`17f / 24f`), ink-start alignment, RTL mirroring | **Exclude** `SfComposeIcon.kt`, `GlasmioSfComposeAssets.kt`, `SfSymbolCatalog.kt` font-codepoint bundle, and `glasmio_listening_*.png`. Replace with `PlayerVectorIconResolver` backed by `res/drawable/ic_player_*.xml` |
| `glasmio-preference` | **YES** | `com.mangoloads.player.ui.water.preference` | `GlasmioPreferenceEntry`, `GlasmioListPreference`, `GlasmioEnumListPreference`, `PreferenceListDialog` layout & spacing | Keep Player's existing settings persistence & state callbacks untouched |
| `glasmio-scaffold` | **YES (layout)** | `com.mangoloads.player.ui.water.scaffold` | `GlasmioNavigationScaffold` layout math, `GlasmioHeaderSpec`, `GlasmioHeaderGroup`, `GlasmioHeaderAction`, `GlasmioPageTitle`, `GlasmioPageSafeArea.kt` inset logic, `GlasmioAdaptiveNavigationDefaults`, `GlasmioContentUnavailableView`, `GlasmioVerticalScrollBar`, `GlasmioHeaderSearch` layout, `GlasmioPullToRefreshBox`, `AppBar.kt` scroll behavior | Strip `LayerBackdrop`, `progressiveBlurBackdrop`, `conditionalLayerBackdrop`, `trackBackdropPosition`, and `RenderEffect` blur-on-collapse (replace with clean alpha/scale fade!) |
| `glasmio-ui` | **YES (layout)** | `com.mangoloads.player.ui.water.ui` | `GlasmioTabBarDefaults`, `GlassBottomBar` layout geometry (`Portrait` + `Horizontal`), `GlasmioButton` / `GlasmioButtonDefaults`, `GlasmioIconButton`, `GlasmioToolbarDefaults`, `GlasmioTopBar` (all 5 styles), `GlasmioToolbarTitle` (marquee + edge fade), `GlasmioSheetTopToolbar`, `GlasmioSearchBar` + `GlasmioSearchToken`, `GlasmioOptionRow`, `GlasmioSectionIndex`, `GlasmioBadge` / `GlasmioBadgedBox`, `GlasmioSwitch` track/thumb resting geometry, `GlasmioSlider` resting geometry, `GlasmioActivityIndicator`, `GlasmioProgressView`, `GlasmioPageControl`, `IosSheets` layout/insets, `IosAlerts`, `IosMenus` / `IosCascadingMenu` layout | **Exclude** `NativeControlLens*`, `ControlLens*`, `LiquidTab*` blob morph, `DampedDragAnimation`, `InteractiveHighlight`, `MessageBubble*`, `TapbackArtwork`, `IosColorPicker`, `IosCalendarView`, `IosDatePicker`, `IosMagnifier`, `IosTextEditing` (unused in media player!) |

---

## 2. The Pluggable Glass Seam (Single Drop-In Point)

Create `app/src/main/java/com/mangoloads/player/ui/water/surface/SkeletonSurface.kt`:

```kotlin
enum class WaterSurfaceStyle { Regular, Navigation, Clear }
enum class WaterEmphasis { Regular, Prominent }
enum class WaterToolbarActionStyle { Merged, Separated }

@Immutable
data class WaterSurfaceSpec(
    val shape: Shape,
    val style: WaterSurfaceStyle = WaterSurfaceStyle.Regular,
    val emphasis: WaterEmphasis = WaterEmphasis.Regular,
    val enabled: Boolean = true,
    val overrideContainerColor: Color? = null,
    val alphaMultiplier: Float = 1f,
)

fun interface WaterSurfaceRenderer {
    @Composable
    fun Render(
        spec: WaterSurfaceSpec,
        modifier: Modifier,
        onClick: (() -> Unit)?,
        onLongClick: (() -> Unit)?,
        content: @Composable BoxScope.() -> Unit,
    )
}

val LocalWaterSurfaceRenderer = staticCompositionLocalOf<WaterSurfaceRenderer> {
    SolidSkeletonSurfaceRenderer
}
```

**Default `SolidSkeletonSurfaceRenderer` rules (zero glass, zero blob):**
- `Prominent`: `colors.prominentContainer.copy(alpha = 1f)` (or Player accent when in dark cinema mode).
- `Navigation`: `colors.elevatedBackground.copy(alpha = 0.92f)` + `0.5.dp` `colors.subtleStroke` hairline border.
- `Regular`: `colors.elevatedBackground.copy(alpha = 0.96f)` + `0.5.dp` `colors.separator` border.
- `Clear`: `Color.Transparent` + subtle `0.5.dp` `colors.subtleStroke` only if clickable.
- `enabled == false`: apply `alpha = 0.45f`, disable click/longClick.
- **Press feedback (non-glass):** crisp `scale = 0.97f` or subtle alpha dip (`0.88f`) when `LocalReduceMotion` is `false`; instant when `true`. No jelly/refraction/lens.
- **Future plug-in:** Once `Batmancpu/Water`'s `glasmio-glass` is ready, wrap Player's root with:
  ```kotlin
  CompositionLocalProvider(LocalWaterSurfaceRenderer provides WaterLiquidGlassRenderer) { ... }
  ```
  Zero changes to any screen, toolbar, dock, sheet, or button!

---

## 3. Exact Design Tokens (1:1 From Water Source)

### 3.1 Colors (`WaterColors`)
Default **Dark Cinema** (Player's primary mode — note Player currently uses `#08090B` background; keep Player's cinema background overrideable while exposing exact Water semantic tokens):

| Token | Water Dark | Water Light | Player Cinema Mapping |
| --- | --- | --- | --- |
| `accent` | `#0091FF` (theme) / `#FF4245` (default glass) | `#0088FF` / `#FF3B30` | Keep Player accent `#E8EBF1` on hero/buttons, or configurable `accent` param |
| `content` | `#FFFFFF` | `#000000` | `PlayerPalette.textPrimary` (`#F5F6F8`) |
| `secondaryContent` | `#B2EBEBF5` | `Black @ 58%` | `PlayerPalette.textSecondary` (`#B6BBC5`) |
| `tertiaryContent` | `#4DEBEBF5` | `#4D3C3C43` | `PlayerPalette.textTertiary` (`#7F8794`) |
| `container` | `#1C1C1E @ 54%` | `#F8F8FA @ 64%` | In skeleton mode render solid `#1C1C1E @ 92%` |
| `prominentContainer` | `accent @ 76%` | `accent @ 84%` | Solid `accent` in skeleton mode |
| `subtleStroke` | `#2BFFFFFF` | `White @ 64%` | `PlayerPalette.outline` (`#24FFFFFF`) |
| `groupedBackground` | `#000000` | `#F2F2F6` | `PlayerPalette.background` (`#08090B`) |
| `elevatedBackground` | `#1C1C1E` | `#FFFFFF` | `PlayerPalette.surfaceElevated` (`#1B1F27`) |
| `separator` | `#2BFFFFFF` | `#E6E6E6` | `#24FFFFFF` |
| `destructive` | `#FF4245` | `#FF383C` | `#FF4245` |
| `segmentedControlBackground` | `White @ 12%` | `#1F767680` | `White @ 12%` |
| `systemGray4` | `#3A3A3C` | `#D1D1D6` | `#3A3A3C` |
| `systemGray5` | `#2C2C2E` | `#E5E5EA` | `#2C2C2E` |
| `switchOn` | `#30D158` | `#34C759` | `#30D158` |
| `switchTrackOff` | `#59595E` | `#C5C5C7` | `#59595E` |
| `disabledContent` | `#404040` | `#BFBFBF` | `#404040` |

### 3.2 Spacing & Dimensions (`WaterDimensions` / `WaterSpacing`)
- `IosPageHorizontalPadding = 16.dp` (NOTE: Player currently uses `24.dp` in `PlayerSpacing.screenHorizontal` — update skeleton screens to `16.dp` to match Water 1:1!)
- `IosCardGroupSpacing = 20.dp`
- `compact = 8.dp`, `regular = 16.dp`, `section = 32.dp`
- `compactCornerRadius = 16.dp`, `regularCornerRadius = 26.dp`, `sheetCornerRadius = 38.dp`
- `controlHeight = 48.dp`, `iconButtonSize = 44.dp`, `bottomBarHeight = 64.dp`

### 3.3 Shapes (`WaterShapes` — Continuous Curvature)
Use `io.github.kyant0:capsule:2.1.3` (`ContinuousRoundedRectangle` and `Capsule`):
- `extraSmall = ContinuousRoundedRectangle(8.dp)`
- `small = ContinuousRoundedRectangle(16.dp)`
- `medium = ContinuousRoundedRectangle(26.dp)` (grouped list cards!)
- `large = ContinuousRoundedRectangle(38.dp)` (sheets!)
- `extraLarge = ContinuousRoundedRectangle(44.dp)`
- Pill/controls: `Capsule()`

> **Fallback if dependency cannot be added immediately:** `RoundedCornerShape(8/16/26/38/44.dp)` and `RoundedCornerShape(percent = 50)`. Isolate behind `WaterShapes` so switching to `ContinuousRoundedRectangle` is a 5-line edit.

### 3.4 Typography (`WaterTypography` — Exact iOS 27 Scale, No Bundled Apple Fonts)
**Tracking (in sp/pt):**
- `LargeTitle`: `+0.40f` · `Title1`: `+0.38f` · `Title2`: `-0.26f` · `Title3`: `-0.45f`
- `Headline`: `-0.43f` · `Body`: `-0.43f` · `Callout`: `-0.31f` · `Subheadline`: `-0.23f`
- `Footnote`: `-0.08f` · `Caption1`: `0f` · `Caption2`: `+0.06f`

**Weights:**
- Regular: `FontWeight(400)`
- Emphasized (LargeTitle, Title1, Title2): `FontWeight(700)`
- Emphasized (Title3, Callout, Subheadline, Footnote, Caption1, Caption2, Body) & `Headline`: `FontWeight(590)`
- Emphasized Italic: `FontWeight(591)` + `FontStyle.Italic`
- Button text (`GlasmioButton`): `FontWeight(510)`

**LineHeightStyle (ALL styles):**
```kotlin
LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Proportional,
    trim = LineHeightStyle.Trim.None,
    mode = LineHeightStyle.Mode.Fixed,
)
```
*(Never trim first/last line bounds — prevents clipping accents/descenders on Android fallback fonts!)*

**Default `Large` Category (size / lineHeight in `sp`):**
| Role | Size | LineHeight | Material Mapping |
| --- | --- | --- | --- |
| `LargeTitle` | `34` | `41` | `displayLarge`, `headlineLarge` |
| `Title1` | `28` | `34` | `displayMedium`, `headlineMedium` |
| `Title2` | `22` | `28` | `displaySmall`, `headlineSmall` |
| `Title3` | `20` | `25` | `titleLarge` |
| `Headline` | `17` | `22` | `titleMedium` |
| `Body` | `17` | `22` | `bodyLarge`, `labelLarge` |
| `Callout` | `16` | `21` | `LocalWaterTextStyles.current.callout` |
| `Subheadline` | `15` | `20` | `titleSmall`, `bodyMedium` |
| `Footnote` | `13` | `18` | `bodySmall` |
| `Caption1` | `12` | `16` | `labelMedium` |
| `Caption2` | `11` | `13` | `labelSmall` |

**Full Dynamic Type Table (xSmall → AX5):** Copy verbatim from Water's `GlasmioTypography.kt` lines 232–245! Note: when `dynamicTypeSize != null`, invert Android's `fontScale` once using `with(density) { dp.toSp() }`.

---

## 4. Exact UI Placement & Geometry Spec (Every Control!)

### 4.1 Top Header, Back Button & Title Spacing (`GlasmioToolbarDefaults` / `GlasmioNavigationScaffold`)
- **Total toolbar row height:** `62.dp` (`GlasmioToolbarDefaults.Height`).
- **Inner action button height:** `44.dp` (`GlasmioToolbarDefaults.ControlHeight`), `VerticalPadding = 9.dp`.
- **Inner `GlasmioTopBar` row height:** `54.dp`.
- **Horizontal outer margin:**
  - Portrait: `16.dp` (`IosPageHorizontalPadding`).
  - Short landscape horizontal bar (`width > height && height < 600`): `36.dp` (`HorizontalLayoutSideMargin`).
- **Gap between button group and title:** `8.dp` (`IosTopToolbarActionGap`).
- **Body content top padding (under fixed overlay header):**
  ```kotlin
  top = statusBarsTop + 72.dp
  ```
  (`headerTop = WindowInsets.glasmioPageHeaderInsets.asPaddingValues().calculateTopPadding()`, `start = 16.dp`, `end = 16.dp`.)
- **Search morph top offset:** `SearchTopPadding = 65.dp`.
- **Five header styles:**
  1. `LargeTitle`: Column with `horizontal = 16.dp, vertical = 10.dp`; top `54.dp` row (leading left, trailing right); heading Column shifted by `offset(y = (-10).dp)` using `IosTypography.largeTitle` (`34.sp` Bold) + optional `subtitle` (`15.sp`).
  2. `CompactLargeTitle`: Single `54.dp` Row; leading-aligned `largeTitle` + trailing actions.
  3. `Default` (pushed page with back button): `54.dp` `BoxWithConstraints`; leading back button (`44.dp` circle, chevron-left, auto-mirrored) pinned `CenterStart`; trailing actions pinned `CenterEnd`; **title centered in full width** if `fitsCentered(titleWidth)` passes (`left >= safeStart && left + width <= safeEnd`), **otherwise** padded between `safeStart`/`safeEnd` and aligned `End`!
  4. `TwoLine`: same as `Default`, title uses `subheadline` SemiBold + subtitle uses `caption`.
  5. `TwoLineLeading`: title & subtitle start immediately after `leadingPad`, aligned `Start`.
- **Overflow rule:** if a header side has `> 3` actions and contains a `Merged` group, fold merged actions into a single `44.dp` ellipsis button (`More Actions`).
- **Long title handling (`GlasmioToolbarTitle`):** measure natural width; if overflowing, apply `14.dp` horizontal fade mask (`BlendMode.DstIn`) + `basicMarquee(iterations = MAX_VALUE, repeatDelayMillis = 1800, initialDelayMillis = 650)`.
- **Collapse transition (non-glass skeleton):** interpolate `alpha = progress`, `scale = 0.92f + 0.08f * progress`. Do **NOT** apply `RenderEffect` blur in skeleton mode.
- **Hidden status bar in short landscape:** `HiddenStatusBarToolbarTopMargin = 12.dp`.

### 4.2 Floating Bottom Navigation Bar (NO Glass, NO Blob!)
- **Layout switching rule (`adaptiveNavigationLayout`):**
  - `widthDp > heightDp && heightDp in 1 until 600` → `BottomBar` with `Horizontal` style (icon + label side-by-side).
  - `widthDp > heightDp && heightDp >= 600` → `TopTabs` style (centered top capsule tab bar).
  - Otherwise → `BottomBar` with `Portrait` style (icon stacked over label).
- **Bottom safe margin:**
  - `glasmioBottomControlInsets = navigationBars ∪ displayCutout (Bottom) ∪ 20.dp` (`PortraitLayoutSideMargin`).
- **Resting dimensions:**
  - Portrait bar height: **`58.dp`** (`NavigationBarSurfaceHeight`).
  - Horizontal bar height: **`44.dp`** (`GlasmioTabBarDefaults.Height`).
  - Side margin: **`20.dp`** portrait / **`36.dp`** horizontal.
  - Inner content inset: **`4.dp`** (`NavigationBarContentInset`).
  - Icon size: **`28.dp`** portrait (`CompactBottomControlIconSize`) / **`24.dp`** horizontal (`MenuItemIconSize`).
  - Separate search circle / compact control: **`44.dp`** (`CompactBottomControlSize`).
  - Horizontal item padding: `gap = 6.dp`, `start = 8.dp`, `end = 12.dp`, label style = `IosTypography.footnote` (`13.sp`) `Normal`.
  - Expanded item min width: **`75.dp`**.
  - Short-tab width formula (4–5 items): `inset = if (count == 4) 24f else 15f`; if `(platterWidth - 2*inset - count*54f) / (count-1) < 14f` → `(platterWidth - 28f) / count + 20f`.
- **Skeleton selected indicator (NO blob, NO liquid stretch, NO refraction):**
  - Simple `Capsule()` pill drawn behind the active tab using `colors.content.copy(alpha = 0.14f)` (dark mode) or `colors.accent.copy(alpha = 0.12f)`.
  - Smooth horizontal slide using standard `animateDpAsState` / `spring(dampingRatio = 0.85f, stiffness = 420f)` — **instant `snap()` when `LocalReduceMotion` is true**.
  - Keep the pill slot isolated inside `WaterTabIndicatorSlot` so Water's liquid lens swaps in later!
- **Top Tab Bar (`GlasmioTabBarDefaults` for wide tablets/landscape):**
  - Height `44.dp`, ContentPadding `4.dp`, IndicatorHeight `36.dp`, ActionWidth `54.dp`, label padding `+32.dp`, SemiBold unselected / Bold selected.

### 4.3 Buttons & Icon Buttons
- **Text buttons (`GlasmioButtonDefaults`):**
  - `Small`: height `28.dp`, hPad `10.dp`, font `15.sp` / `18.sp` line, weight `510`.
  - `Medium`: height `34.dp`, hPad `12.dp`, font `17.sp` / `18.sp` line, weight `510`.
  - `Large`: height `50.dp`, hPad `20.dp`, font `17.sp` / `18.sp` line, weight `510`.
  - Default (`null`): height `48.dp`, hPad `16.dp`.
  - Icon-to-text gap inside button: `4.dp`.
  - Shape: `Capsule()`.
- **Icon buttons (`GlasmioIconButton`):**
  - Visual circle: **`44.dp`** (`CircleShape`).
  - **Accessibility blind spot fix:** Wrap with `Modifier.minimumInteractiveComponentSize()` or `48.dp` touch target box so Android TalkBack/a11y passes `48.dp` while preserving Water's exact `44.dp` visual diameter!

### 4.4 Grouped Lists & Settings Rows (`IosLists.kt` & `Preference.kt`)
- Group card radius: **`26.dp`** (`ContinuousRoundedRectangle(26.dp)`).
- Row min height: **`52.dp`** (no subtitle) / **`68.dp`** (with description or supporting content).
- Row outer horizontal padding: **`20.dp`**.
- Optional leading slot → `8.dp` gap.
- Optional icon slot: **`24.dp`** width centered → **`16.dp`** gap to label.
- Trailing content gap: **`12.dp`**. `LocalOptionTrailingIconInset = 2.dp`.
- Separator drawn at top of rows where `showTopSeparator == true`, **indented to align with the label text start** (after icon + gap!).
- Label style: `IosTypography.body` (`17.sp`); description: `IosTypography.subheadline` (`15.sp`, `secondaryContent`).
- Checkmark in pickers: `17.dp`, `colors.accent`, ink-start aligned.
- Section index strip (optional): width `15.dp`, pitch `14.dp`, font `11.sp` Bold `accent`.

### 4.5 Search Bar & Tokens (`GlassSearchBar.kt`)
- Height: **`44.dp`** (`controlHeight`), `Capsule()`.
- Search icon size: **`16.dp`**.
- Inactive background: `colors.segmentedControlBackground`.
- Active background (skeleton): `WaterSurfaceStyle.Navigation` solid surface.
- Transition duration: **`300ms`**, `FastOutSlowInEasing`.
- Token chip: `colors.accent.copy(alpha = 0.14f)`, `Capsule()`, hPad `9.dp`, vPad `4.dp`, max label width `120.dp`, `footnote` (`13.sp`), `5.dp` gap, `xmark` `10.dp`.

### 4.6 Switches, Badges, Empty States & Sheets
- **Switch (`GlasmioSwitch` skeleton):** track `63.dp × 28.dp`, resting thumb `37.dp × 24.dp`, travel `22.dp`, on `#30D158`, off `#59595E`. Simple sliding capsule (no elastic liquid blob).
- **Badge (`GlasmioBadge`):** dot `8.dp`; text pill `minWidth = 17.dp`, `maxWidth = 56.dp`, hPad `4.dp`, `11.sp / 13.sp` SemiBold.
- **Empty/Loading/Error (`GlasmioContentUnavailableView`):** max width `440.dp`, padding `24.dp` all sides, spacing `12.dp`, icon `42.dp`, heading `title2` (`22.sp` Bold + `semantics { heading() }`), body `subheadline` (`15.sp`).
- **Bottom Sheet (`IosSheets`):** top corner radius **`38.dp`**, `GlasmioSheetTopToolbar` shifted `offset(y = (-5).dp)`. Use `rootWindowInsets` fallback for horizontal cutouts on Android 15 Dialog windows!

---

## 5. Complete Icon Inventory & Mapping Table

**Rule:** Every icon goes through `WaterIcon(systemName = ..., ...)` or `WaterIcon(symbol = WaterSymbol.X, ...)`. Zero bundled Apple SF Symbols assets. Backed by Player's existing `res/drawable/ic_player_*.xml` + new Apache-2.0/original vector drawables ONLY for missing icons (do NOT pull in `material-icons-extended`, which bloats APK size!).

| Semantic Name (`SfSymbol` / Water) | Player `PlayerGlyph` / Drawable | Used In | Status |
| --- | --- | --- | --- |
| `chevron.left` (autoMirrored) | `ic_player_arrow_back` / **NEW** `ic_water_chevron_back.xml` | Back button in headers, TitlePage, Cast, Settings | Upgrade chevron vector for crisp thin iOS stroke |
| `chevron.right` (autoMirrored) | `ic_player_chevron_right` | Settings rows, Browse genre, View all cast | EXISTS |
| `xmark` | `ic_player_close` | Close sheet, Clear search, Clear genre filter, Dismiss | EXISTS |
| `info.circle` | `ic_player_info` | Hero Info button, Title info | EXISTS |
| `eye` / `eye.slash` | **NEW** `ic_water_eye.xml` / `ic_water_eye_off.xml` | Watched/unwatched toggle, show/hide spoiler/controls | **MISSING — ADD VECTOR** |
| `gear` / `gearshape` | `ic_player_profile_settings` | Account/App Settings, Profile menu | EXISTS |
| `ellipsis` | `ic_player_more` | More actions, overflow menu, Episode card, Continue Watching | EXISTS |
| `house` / `house.fill` | `ic_player_home` / `ic_player_dock_home` | Home tab & dock | EXISTS |
| `film` / `movieclapper` | `ic_player_movies` / `ic_player_dock_movies` | Movies tab & dock | EXISTS |
| `tv` | `ic_player_shows` / `ic_player_dock_shows` | Shows tab & dock | EXISTS |
| `magnifyingglass` | `ic_player_search` / `ic_player_dock_search` | Search tab, dock search button, search bar | EXISTS |
| `play.fill` | `ic_player_play` | Play/Resume hero, Episode play, Player | EXISTS |
| `pause.fill` | `ic_player_pause` | Player pause | EXISTS |
| `backward.fill` | `ic_player_skip_previous` | Player previous | EXISTS |
| `forward.fill` | `ic_player_skip_next` | Player next | EXISTS |
| `arrow.counterclockwise` | `ic_player_replay` | Player replay / seek back | EXISTS |
| `checkmark` | `ic_player_profile_check` | Picker selection, current library | EXISTS |
| `pencil` | `ic_player_profile_edit` | Edit profile | EXISTS |
| `doc.on.doc` | `ic_player_profile_copy` | Copy diagnostic report | EXISTS |
| `captions.bubble` | `ic_player_captions` | Player subtitles | EXISTS |
| `waveform` / `music.note` | `ic_player_audio` | Player audio track | EXISTS |
| `speaker.wave.2` / `speaker.slash` | `ic_player_trailer_sound` / `ic_player_trailer_muted` | Trailer mute/unmute | EXISTS |
| `lock` / `lock.open` | `ic_player_lock` / `ic_player_unlock` | Player screen lock | EXISTS |
| `arrow.up.left.and.arrow.down.right` | `ic_player_fullscreen` / `ic_player_fullscreen_exit` | Player fullscreen | EXISTS |
| `aspectratio` | `ic_player_aspect_ratio` | Player aspect ratio | EXISTS |
| `folder` | **NEW** `ic_water_folder.xml` | SAF folder picker / File Manager | **MISSING — ADD VECTOR** |
| `arrow.clockwise` | **NEW** `ic_water_refresh.xml` | Rescan library / retry | **MISSING — ADD VECTOR** |
| `trash` | **NEW** `ic_water_trash.xml` | Clear cache / remove item | **MISSING — ADD VECTOR** |
| `exclamationmark.triangle` | **NEW** `ic_water_warning.xml` | Error / missing file / permission warning | **MISSING — ADD VECTOR** |
| `person.fill` | **NEW** `ic_water_person.xml` | Profile fallback icon | **MISSING — ADD VECTOR** |
| `star.fill` | **NEW** `ic_water_star.xml` | Ratings / IMDb accent | **MISSING — ADD VECTOR** |
| `plus` / `minus` | **NEW** `ic_water_plus.xml` / `ic_water_minus.xml` | Subtitle delay stepper, add profile | **MISSING — ADD VECTOR** |
| `slider.horizontal.3` | **NEW** `ic_water_sliders.xml` | Filter / playback adjustments | **MISSING — ADD VECTOR** |
| `clock` | **NEW** `ic_water_clock.xml` | Watch history / Replay / recently added | **MISSING — ADD VECTOR** |
| `checkmark.circle` | **NEW** `ic_water_check_circle.xml` | Completed / watched indicator | **MISSING — ADD VECTOR** |

*Optical sizing rule from Water `SfSymbol.kt`:*
- When `LocalSfToolbarSymbols.current == true`, scale glyph point size by `17f / 24f` and default weight to `Medium`.
- Otherwise default slot size `24.dp`, weight `Normal`.
- All directional icons (`chevron.left`, `chevron.right`, `arrow.backward`, `arrow.forward`) auto-mirror in RTL layouts.

---

## 6. Blind Spots & Gotchas Checklist (MUST Handle)

1. **166 Python Source Contracts:** Run `python3 -m unittest discover -s scripts -p 'test_*.py'` after EVERY batch! Tests like `test_production_cinema_contract.py`, `test_glass_integration.py`, `test_offline_ui_boundary.py`, `test_native_license_assets.py`, `test_batch8_presentation_contract.py` check exact symbols and strings in existing files. **Additive files under `ui/water/` won't break contracts; deleting/renaming existing functions in `Cinema.kt` or `PlayerGlyphs.kt` WILL break them.**
2. **APK Size Trap:** Do NOT add `androidx.compose.material:material-icons-extended`. It adds ~20 MB before shrinking. Use lightweight `res/drawable/*.xml` vectors (each ~0.4 KB!).
3. **Android 48dp Accessibility Touch Target vs 44dp Visual:** Water draws `44.dp` circles. Keep the visual circle `44.dp`, ensure the clickable hit box is `>= 48.dp` on interactive controls so accessibility checks pass.
4. **Dialog Window Zero Insets on Android 15:** Bottom sheets render in a separate `Dialog` window where Compose `safeDrawing` can report `0`. Always include the `view.rootWindowInsets` + `displayCutout` fallback from Water's `IosSheets.kt` lines 134–160.
5. **Double Font Scaling:** When supporting explicit `IosDynamicTypeSize`, invert Android's `density.fontScale` once (`dp.toSp()`); when `dynamicTypeSize == null`, use standard `sp` so system font scaling works normally.
6. **Subtitle / Media3 / Local Playback Safety:** Do NOT wrap the live video `SurfaceView` / `PlayerView` inside a Compose offscreen capture or `graphicsLayer` blur. Keep `LocalPlayerScreen.kt` video layer completely flat and un-obscured.
7. **Player-Unique Components NOT in Water:** Preserve Player's custom Hero Spotlight Carousel, dynamic IMDb yellow rating pill (`ImdbRatingBadge`), Episode Cards, Edition Picker, Synopsis Sheet, Replay Screen, Profile Menu, and SubDL Settings — restyle their typography/spacing/icons/buttons using `Water*` tokens without removing logic or state!
8. **RTL Layout Support:** Never hardcode `Left`/`Right` padding — use `start`/`end` everywhere, and test RTL mirroring of back chevrons and dock order.
9. **Reduced Motion:** Read `LocalReduceMotion.current` everywhere an indicator slides, a sheet animates, or a button scales; switch to `snap()` when enabled.
10. **Horizontal Safe Area Collapse:** In narrow split-screen windows (`< 280.dp` usable width), relax symmetric cutout padding using Water's `resolvePageHorizontalInsets` logic so content never gets squeezed to 0 px.
11. **Swipe-Back Exclusion:** Tag horizontal sliders, carousels, and the floating dock with a `swipeBackExcluded` modifier so edge gestures don't accidentally pop screens.
12. **Do Not Modify Frozen Mango Files:** Keep `MangoCinemaDock.kt`, `MangoScrollEdge.kt`, `MangoSearchField.kt`, `MangoSettingsSwitch.kt`, `mango-glass/`, and `mango-glass-compose/` completely untouched!

---

## 7. Phased Brick-by-Brick Execution Plan

Each phase is **one small, testable commit on `main`**:

| Phase | Files Created / Edited | Verification Gate |
| --- | --- | --- |
| **P1 — Core Tokens & Surface Seam** | Create `ui/water/core/{WaterTokens.kt, WaterTypography.kt, WaterTheme.kt, WaterSafeArea.kt}` and `ui/water/surface/SkeletonSurface.kt` (optional: add `io.github.kyant0:capsule:2.1.3` in an isolated commit first, or start with `RoundedCornerShape` fallback) | Python 166/166 + `:app:compileDebugKotlin` + unit test for Dynamic Type & colors |
| **P2 — Icon Layer & Missing Vectors** | Add missing vector XMLs (`ic_water_eye.xml`, `ic_water_eye_off.xml`, `ic_water_chevron_back.xml`, `ic_water_folder.xml`, `ic_water_refresh.xml`, `ic_water_trash.xml`, `ic_water_warning.xml`, `ic_water_person.xml`, `ic_water_star.xml`, `ic_water_plus.xml`, `ic_water_minus.xml`, `ic_water_sliders.xml`, `ic_water_clock.xml`, `ic_water_check_circle.xml`). Create `ui/water/icons/{WaterSymbol.kt, WaterIcons.kt}` mapping all `PlayerGlyph` + new icons | Python 166/166 + `:app:compileDebugKotlin` + `test_native_license_assets.py` |
| **P3 — Controls & Chrome Primitives** | Create `ui/water/ui/{WaterButtons.kt, WaterToolbars.kt, WaterSearchBar.kt, WaterLists.kt, WaterControls.kt, WaterBadge.kt, WaterContentUnavailableView.kt}` (all backed by `LocalWaterSurfaceRenderer`, zero glass/blob) | Python 166/166 + `:app:compileDebugKotlin` |
| **P4 — Floating Navigation Skeleton** | Create `ui/water/ui/WaterTabBar.kt` (Portrait `58.dp` + Horizontal `44.dp` + TopTabs `44.dp` with simple sliding `Capsule` indicator, no blob) & `ui/water/scaffold/WaterAdaptiveNavigation.kt` & `WaterPageSafeArea.kt` & `WaterNavigationScaffold.kt` | Python 166/166 + `:app:compileDebugKotlin` |
| **P5 — Preferences & Sheet Skeleton** | Create `ui/water/preference/WaterPreference.kt` & `ui/water/ui/WaterSheets.kt` (`38.dp` corners, `(-5).dp` toolbar offset, Dialog cutout inset fallback) | Python 166/166 + `:app:compileDebugKotlin` |
| **P6 — Wire Root Provider (Opt-in/Safe Cutover)** | Wrap `PlayerTheme` with `WaterTheme` + `WaterIconProvider` + `LocalWaterSurfaceRenderer provides SolidSkeletonSurfaceRenderer`. Gradually switch `CatalogueHeader`, `CinemaDock` (non-Mango path), Hero Play/Info buttons, `CinemaSettingsControls`, `CinemaSynopsisSheet`, and `ProfileMenu` to Water tokens/icons/spacing — keeping Mango path frozen | Python 166/166 + `:app:testDebugUnitTest` + CI ordinary build green |
| **P7 — Verification & Signed Release** | Run existing `ci.yml` optimized release check, publish permanently signed ARM64 APK only once the batch passes all mandatory gates | Live GitHub Release verified + OPPO Reno10 checklist logged |

---

## 8. Copy-Paste Prompt for a Lighter / Brick-Laying AI Agent

Copy the block below into the execution agent when ready to build **one phase at a time**:

> **Prompt:**
> You are implementing **Phase `<P1/P2/P3/P4/P5/P6>`** of `docs/WATER_SKELETON_PORT_PLAN.md` in `Batmancpu/Player` on branch `main`.
>
> **Rules you must strictly follow:**
> 1. Read `docs/WATER_SKELETON_PORT_PLAN.md` and `AGENTS.md` before editing anything.
> 2. Implement **ONLY** the exact files listed for Phase `<PX>` in Section 7. Do not refactor unrelated code.
> 3. **NO Liquid Glass engine:** Do NOT add blur, AGSL shaders, C++/JNI, RenderEffect, backdrop capture, refraction, or liquid blob morphs. Every surface must go through `LocalWaterSurfaceRenderer` (`SolidSkeletonSurfaceRenderer` default).
> 4. **NO Apple assets:** Do NOT copy SF Pro fonts, `sfcompose` / CoreGlyphs, Tapback WebPs, listening-mode PNGs, or iOS wallpapers. Do NOT add `material-icons-extended`.
> 5. **Do NOT touch:** `mango-glass/`, `mango-glass-compose/`, `MangoCinemaDock.kt`, `MangoScrollEdge.kt`, `MangoSearchField.kt`, `MangoSettingsSwitch.kt`, `.github/workflows/`, `app/build.gradle.kts` signing/identity/versionCode, `backup_rules.xml`, Room schemas, or `Media3PlaybackBackend.kt`.
> 6. Copy the exact `dp`, `sp`, `FontWeight`, tracking, line-height, and color hex values from Sections 3–5 of `docs/WATER_SKELETON_PORT_PLAN.md`.
> 7. After your edits, run:
>    - `python3 -m unittest discover -s scripts -p 'test_*.py'`
>    - Verify no errors and report the exact output.
> 8. If any test fails, STOP and fix only what your phase broke. Do not delete or weaken existing tests.
> 9. Commit directly to `main` with a clear conventional commit message (`feat(ui): ...`) and update `AGENTS.md` + `DEVELOPMENT_LOG.md` with a 2–3 line dated entry. Keep your reply to the owner brief and in plain English.
