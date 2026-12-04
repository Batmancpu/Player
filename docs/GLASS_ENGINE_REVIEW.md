# brrPlayer Glass engine review — updated 2026-11-29

## December 3 candidate for the next visual pass

**Preferred candidate: Kyant0 AndroidLiquidGlass (Backdrop) 2.0.2, Apache-2.0.** It is the maintained upstream for the renderer already used in brrPlayer. Its Compose APIs offer sampled backgrounds, blur and refraction, with upstream examples for buttons, toggles, sliders and bottom tabs. brrPlayer can reuse the same material across library and playback controls while it keeps playback decoding in Media3 and NextLib.

Haze is also maintained and Apache-2.0. Its documented focus is background blur. Backdrop is the closer fit for refractive edges and provides a lower-risk upgrade path for our current Compose integration. Before switching the dependency, compare the pinned renderer and 2.0.2 on the Reno10 at 60 Hz with a scrolling library and playback chrome. Compare frame timing, visual consistency and behavior with Glass disabled. The automatic artwork batch does not change the renderer.

- [AndroidLiquidGlass 2.0.2](https://github.com/Kyant0/AndroidLiquidGlass/releases/tag/2.0.2)
- [Backdrop component examples](https://github.com/Kyant0/AndroidLiquidGlass)
- [Haze](https://github.com/chrisbanes/haze)

## Current verification update — 2026-11-29

CI #349 (`46259917351`) passed all 47 Android 15 tests, optimized launch smoke and synthetic screenshot collection. Its verifier passed offline manifest/native-license and Room v1–v6 checks. This confirms CI coverage of the current brrMusic-derived dock; the screenshots are not CPH2531 evidence. Glass appearance, frame timing, battery, memory and thermals on Reno10 remain unmeasured.

## Current implementation state

The user clarified that the brrMusic repository is the only reference for the Liquid Glass engine and collapsing dock; the keyboard app is used only for launcher-icon identity inspiration. No keyboard-app code or artwork is copied. No music screens or music interaction patterns beyond the reusable glass/dock behavior are in scope.

A source audit pinned brrMusic at `654aecdb7b2777363db3585d1f59f3952aabb603`. Its Glass integration uses Kyant0/backdrop v2.0.0 (Apache-2.0) and GPL-3.0 integration code. The generic FloatingTabBar derives from `elyesmansour/compose-floating-tab-bar` v1.0.1 (Apache-2.0), with GPL-3.0 inline/expanded motion changes. The selected-pill motion port has an MIT notice for `liquid_glass_easy` 4.3.4 (Ahmed Gamil, 2025). Exact notices are in `THIRD_PARTY_NOTICES.md`, per-file source headers and packaged `app/src/main/assets/licenses/` documents. The app repository is therefore GPL-3.0; this copyleft obligation is deliberate and documented.

Current source imports the Backdrop renderer and reusable FloatingTabBar, removes the Haze dependencies, adapts menu/music-only callbacks out, and provides brrPlayer-owned composition settings. `PlayerGlassDock` maps the same collapse/expand dock to Home, Movies, Shows and Search. The production library and player use bounded source-backed surfaces; the nonfunctional Glass Lab route was removed in commit `fcf1587`. Android's animator-scale setting is observed for reduced-motion behavior. Blur work is limited to the dock/selection treatment and uses a 0.55 resolution scale; posters and the video surface are not blurred. Glass disable and API<31 paths stay available. Lens rendering is API 33+; API 31/32 retain source blur/rim/tint without refraction.

Current production navigation passed CI #315 Android 15 instrumentation, including touch-driven dock collapse and reverse-swipe expansion. CI #315 also installed/launched the R8-optimized package, passed unit/build/benchmark assembly, verified Room v1–v5 and passed privacy checks. The release-like Macrobenchmark harness is implemented and compiles in CI, but has not been run on the CPH2531. The synthetic emulator and earlier Haze screenshots do not prove device appearance, frame rate, battery use, memory or thermal behavior; do not claim Reno10 results until traces are collected on the physical device.

## Design and performance principles

Apple's public HIG describes Liquid Glass as a distinct functional layer for navigation/controls and recommends sparing custom use, clear content/control hierarchy and adaptable contrast/transparency. brrPlayer translates those principles into an original Android implementation; it does not ship Apple code/assets. Compose guidance emphasizes separating composition/layout/drawing work and measuring real devices rather than inferring performance from emulator traces.

- [Apple HIG: Materials](https://developer.apple.com/design/human-interface-guidelines/materials)
- [Apple: Adopting Liquid Glass](https://developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass)
- [Android: Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Kyant0/backdrop 2.0.0](https://github.com/Kyant0/backdrop/tree/2.0.0)
- [Batmancpu/brrMusic](https://github.com/Batmancpu/brrMusic)

The dock should remain legible over busy artwork with an opaque contrast backing, user-controlled Glass off state and reduced-motion behavior. Do not extend live blur to every poster, full-screen surfaces or video. Test click, accessibility, scroll-collapse, reverse-scroll expansion, Glass off, API fallbacks, nav insets, narrow screens and TalkBack. Profile the actual Reno10 at 60 Hz first, with enabled/disabled comparisons; investigate 120 Hz only if the phone actually exposes it for the app.

## Earlier experiments

Haze 2.1.0 was previously used for a dock/lab proof of concept. Its emulator screenshots and tests established only bounds/fallback behavior, not visual quality. The Haze dependencies and implementation are removed by the current Glass batch; historical CI notes in `DEVELOPMENT_LOG.md` remain as historical evidence, not current implementation claims.

## CI and privacy status — 2026-11-22
Glass compile fixes cleared CI #269 (`44999320588`): Android 15 instrumentation and normal unit/build/schema/privacy checks passed. CI #269 did not sign or publish an APK and its source predates the final no-network permission change. The latest `main` commit `180d193` removes INTERNET permission and release credential injection per the user's explicit offline-only direction; CI #270 is still verifying the merged manifest. Do not call this a phone-accepted or performance-verified engine. Next release candidate should be one signed batch APK only after #270 and release signature/privacy gates pass. The phone user has not inspected this Glass version yet; synthetic emulator screenshots do not measure CPH2531 appearance, frame time, thermal load or battery.

CI #271 (`45001123629`, commit `0ef027a`) passed Android 15 instrumentation, app compile, unit/build/schema checks and the merged no-INTERNET permission assertion. This confirms code/test behavior in the synthetic CI environment only. It did not create a Release APK. Next: one permanent-certificate signed candidate and APK privacy/hash verification; handset appearance and measured performance remain unverified.

### Signed integration release — v0.1.272
Published after CI #272 passed the full Android and release pipeline. The APK contains the brrMusic-derived generic collapsing dock and selected-pill/backdrop engine, adapted to Home/Movies/Shows/Search. The release has no Internet permission and no API key. This is verified compilation/test/signature/privacy evidence, not a CPH2531 visual acceptance or frame-time result. Use `docs/PHASE1_PHONE_TEST.md` for the compact handset checklist.


## Current continuation note — 2026-11-29

Commit `a55036d` adds the playback-speed popup as a small rounded Glass surface with a high-contrast solid fallback, selected-rate semantics and a synthetic screenshot. CI #316 compiled it and rendered all five speed options; the selected-state assertion was corrected in #317. CI #317 then stopped at Android-test compilation because an optional callback changed a trailing-lambda test call; its parameter order was fixed. CI #318–#320 repeatedly showed the playback chrome/popup could disappear after idle. A live Compose state guard alone did not fix it; the local repair derives visible chrome from `controlsVisible || speedMenuExpanded` and resets the hide grace period when the menu closes. A fresh CI run must validate this. Glass remains bounded to dock/player chrome and transient sheets; it is not Apple's proprietary renderer, and CPH2531 appearance/performance remain unverified.

## 2026-12-04 · Refraction and dock polish

Compared Kyant AndroidLiquidGlass 2.0.2 and Haze for the reference's refracting raised tab. Kyant's AGSL lens provides the required edge displacement. Its published 2.0.2 Android artifact requires compile SDK 37.2 and pulls Compose Foundation/UI 1.13.0, which require SDK 37.1. Build verification rejected these dependencies against the project's 37.0 toolchain. Ported the upstream centered-coordinate correction in its refraction and highlight shaders into the Android source renderer. Kept the app's half-resolution control captures, single-record page layer, and event-driven video snapshot path. The active dock keeps a resting lens with vertical highlights. Collapsed Home and Search are independent masked glass circles. Handset frame timing remains pending.

[AndroidLiquidGlass releases](https://github.com/Kyant0/AndroidLiquidGlass/releases) · [Haze](https://github.com/chrisbanes/haze)

## 2026-12-04 · Published engine replaces the vendored optics

The app and benchmark compile against Android SDK 37.2 for the published Apache-2.0 AndroidLiquidGlass Backdrop 2.0.2 artifact. The app resolves Compose UI/Foundation 1.13.0 as required by the renderer. AGP 9.3.1 emits a compile-SDK support warning. Android 15 instrumentation and the release build verify this particular combination.

Backdrop now renders the selected tab lens, floating controls, menu surfaces, sheets and active scrub thumb. Player retains its single-record capture layer and brrMusic's gesture springs. The material uses a 2.5 dp center blur, stronger edge displacement and a top/bottom highlight. Inset controls with no separate backdrop get the matching edge treatment. Video glass uses one bounded local PixelCopy frame with the SurfaceView's real screen bounds. No per-frame native surface reads. Insets, scaling, captions, reduced motion and the disabled-glass fallback continue through the same control semantics.
