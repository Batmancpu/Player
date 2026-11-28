# Player — Visual design, Glass and performance contract
**2026-11-14 | Binding design direction; not a claim of implemented effects/performance.** Read alongside AGENTS.md, docs/ROADMAP.md, docs/DEVICE_TESTING.md.

## Target device and frame deadlines
Primary validation phone: **OPPO Reno10 5G CPH2531**, Android 15, MediaTek Dimensity 7050 (octa-core), ARM **Mali-G68 MC4**, 8 GB RAM, 2412 × 1080 AMOLED, maximum **120 Hz** (not a promise it always uses 120 Hz). Official: https://www.oppo.com/in/smartphones/series-reno/reno10/specs/
- **Baseline: smooth 60 Hz, approximately 16.67 ms/frame** for scrolling, interaction, navigation, scrubbing. At a forced 60-Hz refresh, aim for `FrameTimingMetric.frameOverrunMs` P95 ≤ 0 ms on real CPH2531 and inspect P99 spikes. Do not assert "constant 60 FPS" based on compilation or visual guesswork. Record missed targets and tradeoffs honestly.
- **Stretch: 120 Hz, approximately 8.33 ms/frame** only where display/thermal mode permits. Respect vsync and refresh-rate state. Media content may independently play at native 24/25/30/60 FPS.
- Measure optimized release-like/profileable builds with AndroidX **Macrobenchmark FrameTimingMetric**, Perfetto traces, startup timing, memory/thermal observations; not debug mode as proof. Compare Glass on/off and 60/120-Hz screen settings. Keep benchmark datasets reproducible with 100/500/1000 synthetic library entries, cold/warm start, repeated scroll, search, details transition, player seeking, subtitle sheets, 10-minute warm usage, rotation and background/foreground.
- Report benchmark setup, APK version, Git SHA, handset firmware, battery saver, thermal state, screen refresh, P50/P90/P95/P99 frame duration and overrun; no claims of phone results from CI/emulators. Diagnose UI thread, RenderThread, GPU, frame hitch on initial Glass attachment and overdraw separately.
- Optimize with lazy Compose lists, stable item keys, immutable UI state, limited recomposition, background database/SAF/decode, bounded and correctly sized artwork caches, no per-frame polling or allocations. Evaluate Baseline Profiles and R8 on release builds, verify results rather than trusting a library label.
Sources: https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview ; https://developer.android.com/topic/performance/benchmarking/macrobenchmark-metrics ; https://developer.android.com/develop/ui/compose/performance ; https://developer.android.com/develop/ui/compose/performance/baseline-profiles

The release-like startup and Glass-on/off scroll harness is documented in [`docs/MACROBENCHMARK_GUIDE.md`](MACROBENCHMARK_GUIDE.md). This is not a performance result: CI only compiles it. Run on the physical CPH2531 and review JSON/Perfetto traces before reporting measurements.

## Premium original visual language
Use Apple's public Liquid Glass Human Interface Guidelines as design **research**, not a licence to ship Apple code, fonts, SF Symbols, logos or copyrighted assets. Original Jetpack Compose implementation. Content-first movie-theater aesthetic: crisp artwork, dark cinematic hero gradients, purposeful typography/whitespace, precise icons, quiet motion and clear visual hierarchy. Create and maintain reusable design tokens for colors, type scales, optical spacing, corner radii, scrims, elevation, motion and shapes. Avoid random Material styling or full-screen frosted haze. Support long text, loading, empty/error, offline, permission revoked, no posters, locally unmatched titles, accessibility, dark/contrast modes, landscape and system insets. Provide at least ~48dp functional tap targets, TalkBack semantics, focus/keyboard controls, scalable text, reduced-motion and reduced-transparency fallback.
Apple: https://developer.apple.com/documentation/technologyoverviews/liquid-glass ; https://developer.apple.com/documentation/TechnologyOverviews/adopting-liquid-glass ; https://developer.apple.com/design/human-interface-guidelines/materials ; https://developer.apple.com/videos/play/wwdc2025/219/
The current screen-by-screen Apple TV reference audit (including the iOS 27 screen/motion notes, Reddit feedback risks, source URLs and next-batch acceptance mapping) is in [`docs/APPLE_TV_REFERENCE_AUDIT.md`](APPLE_TV_REFERENCE_AUDIT.md). It supersedes generic Apple-style assumptions: use the actual Apple TV app's content hierarchy and motion as reference, while avoiding reported clipping, unstable controls, failed artwork and low-contrast glass.
**Core principle:** Liquid Glass belongs to a floating **functional chrome** layer—navigation, controls, active sliders, menus—not posters, titles, image grids or full-screen content.

## Where Glass goes (by planned phase)
| Surface | Intended treatment | Functional requirement / fallback | Phase |
|---|---|---|---|
| Hero and movie/TV poster shelves | **No Glass** over poster/backdrop images; crisp artwork and restrained gradient | Stable lazy scrolling; image quality and text contrast | 3 |
| Floating bottom navigation | Small bounded source-backed Glass groups with selected state | Press, focus, active indicator, possible hide-on-scroll only if performant; opaque fallback | 3 plain → 6 Glass |
| Search pill / sort / filter | One compact Glass functional bar/sheet | Real accessible editing, keyboard and IME-safe layout; no blur on results | 3 plain → 6 Glass |
| Movie/show details | Glass Play, More, season/filter controls only | Non-glass artwork; accessibility; no stacked glass layers | 3 plain → 6 Glass |
| Mini-player and transport chrome | Glass only on bounded toolbar/controls if video composition supports it | Auto-hide, captions remain readable, solid fallback over `SurfaceView` | 4 plain → 6 Glass |
| Seek slider | Refined track and buffered progress, **Glass thumb only when pressed/focused/dragged** | Real continuous value, times, thumbnail only if feasible, exact seek release, large drag target, TalkBack; fallback opaque | 4 plain → 6 Glass |
| Volume and subtitle delay slider | Same interactive thumb material, crisp track | Fine control, reset/default, numeric/accessible values | 5 plain → 6 Glass |
| Audio/subtitle sheets and transient menus | Bounded floating Glass surface | Readable scrim, no nested glass-on-glass; clear close and action semantics | 5 plain → 6 Glass |
| Settings toggles and segments | Selective transient interaction Glass | No idle rendering cost when equivalent static surface suffices | 6 |
| Folder setup, scan errors and permissions | **Plain, polished, solid Compose** | Must work without Glass or network | 1 |

## Subtitle viewport and controls
- Keep Media3 `SubtitleView` as a sibling of `AspectRatioFrameLayout`, so Fit/Fill/Zoom changes only the video. Caption size and vertical placement adjust the independent subtitle viewport; never transform captions together with the video crop.
- The current caption batch uses bounded fractional text-size/bottom-spacing sliders with local persistence, a reset action and accessible range/set-progress semantics. Keep the controls in a transient, vertically scrollable, fully expanded sheet with navigation insets so Reset remains reachable on compact displays; preserve behavior with Glass disabled and pause player chrome auto-hide while editing. CI #247 passed 55/55 Android 15 tests and its 320×640 capture shows both sliders and Reset within the safe viewport. This is synthetic UI verification only. No target-device legibility or performance claim until tested on CPH2531.

## Implementation: brrMusic renderer and render rules
- Haze is no longer part of the production Glass implementation. The brrMusic source pin, licence review and adapted dock implementation are recorded in `docs/GLASS_ENGINE_REVIEW.md`.
- Use the renderer only on bounded functional chrome (currently navigation dock; player controls are separately gated). Keep posters, title cards and video crisp. Do not claim Apple's proprietary renderer or identical optical effects.
- Preserve the app's effects-off/opaque fallback and system reduced-motion behavior. Do not add experimental native Android 17 backdrop APIs to the Android 15 target.
- Any seek/volume/subtitle slider remains a real accessible Compose control. Keep the interaction quick; expensive seeking happens at suitable gesture boundaries. Glass emphasis is restricted to the active thumb/control.
- Player video may use `SurfaceView`, which is not necessarily sampled for backdrop rendering. Never promise a video-backed optical effect unless a trace and handset result confirm it. Keep controls legible without obstructing subtitles or decoding.
- Profile first appearance, background changes, dock collapse/expand, slider drag and repeated sheets separately. Limit backdrop capture bounds and allocations. Preserve opaque, reduced-motion and reduced-transparency fallbacks.
Apple materials guidance: https://developer.apple.com/design/human-interface-guidelines/materials . Compose performance guidance: https://developer.android.com/develop/ui/compose/performance

## Acceptance
Every UI slice: design tokens/screen states, screenshot or reproducible description, automated tests, optimized build + measured performance where possible, accessibility/fallback checks and actual CPH2531 test report. Zero device evidence = unverified. **Phase 1 must remain functional with Glass disabled. A bounded production navigation dock has started; full screen-by-screen Glass and performance acceptance remain in Phase 6.**

## Historical 2026-11-21 — Navigation implementation status (superseded)
The local catalogue now has real Home/Movies/Shows/Search destinations backed by the selected folder's local index. Home displays the movie/series shelves, Movies and Shows filter results, and Search opens the local title field. At that time, the production library was being migrated from Haze to the brrMusic-backed source renderer. This snapshot is superseded by the integration status below.


**Historical production Glass check (2026-11-21; superseded 2026-11-22):** The bounded Haze dock and persisted effects-off fallback were integrated. CI #206/#207 exposed remaining accessibility semantics and Manage-sheet scroll discoverability regressions. CI #208/#209 stopped before tests because localized string lookups were placed inside non-composable semantics lambdas for dock and poster descriptions. Both labels are now resolved in composable scope; CI #210 will verify them, sheet scrolling and portrait offline-art bounds. Reno10 appearance/performance remains unmeasured.

**Glass Lab evidence (2026-11-22):** CI #258's synthetic 320×640 Android 15 screenshots show the preview dock as one bounded floating control group, with system gesture navigation below it; artwork is intentionally demonstrated behind the translucent group and the scroll test verifies all artwork can be brought above the dock. The preview tabs explicitly say they demonstrate selection motion and do not navigate the library. This does not validate the user's older v0.1.79 report on the latest build, nor does it establish target-phone visual quality, 60/120-Hz smoothness, battery use or thermal behavior. That historical source used Apache-2.0 Haze 2.1.0 and a regular material; it was an original Compose approximation, not Apple's Liquid Glass engine. Haze has since been removed; see the 2026-11-22 brrMusic migration below. Reno10 measurements remain required before tuning or claiming premium smoothness.


## 2026-11-28 — brrMusic renderer integration status
The user authorized reuse of their Music app's Glass engine and dock collapse behavior, clarified that the keyboard app is icon inspiration only, and excluded Music UI. brrPlayer uses the pinned brrMusic-derived renderer with its Apache/MIT/GPL notices, adapts the generic dock to film/series navigation, removes Haze, and observes Android's animator scale for reduced motion. CI #300 passed all 59 Android 15 cases, including Glass/navigation journeys. CI screenshots are synthetic only; physical-device appearance and performance remain unmeasured. Earlier Haze screenshots are historical and do not represent the current implementation.
