# brrPlayer — Start Here (Single Canonical AI & Owner Handoff)

> Read this one file first when starting any new session on `Batmancpu/Player`. All older historical docs remain intact for traceability; this page reflects the **live state of `main`**.

## Current Status
- **App identity:** `brrPlayer` (`com.mangoloads.player`), `minSdk = 31` (Android 12+), Java 21, AGP `9.4.1`, Kotlin + Compose.
- **UI & glass engine:** Real `Batmancpu/Water` Glasmio modules via `vendor/water` composite build (`ca4c25c71a9ffeb26a7802e04e6b4fc27c3e4b78`, `v0.2.140`). Zero vendored `mango-glass`, zero direct `kyant0:backdrop-android`.
- **Live signed APK:** **`v0.1.1965`** (`brrPlayer-release-1965.apk`, 26,214,213 bytes, SHA-256 `66eb08efa2a223aaadca342e6be23a7b5cf098d2db04d32d79c1466e11928af0`, commit `a946866`, CI `52483047417` green incl. emulator in-place upgrade).
- **Phase 4 (shipped in `v0.1.1965`):** fixes cross-window Liquid Glass menus/sheets (`trackBackdropPosition` + hoisted `RatingsDetailSheet`), expandable Synopsis half-sheet, Home overscroll dock shift, Player exit flash, `SustainedGlassBudget` 25ms false drops, smooth Home hero swipe + stretchy `i` button, Wikimedia cast portrait `User-Agent`, Fanart.tv/MDBList/OMDb IMDb-ID enrichment + compact rating pills, MetaHub `/poster/large/` + remote transparent logos, Player full-track `PlayerScrubBar` + sleek single-icon `PlaybackVolumeControl` + translucent morphing `PlayerMenuPanel` + `liquidPressBounce` buttons, `Merge Search into dock` toggle, IME-docked glass Search bar, and cleaned-up Diagnostics UI (`Copy Full` + red `Delete Diagnostic History`).

## Hard Rules (Never Break)
1. **Owner communication:** CEO-to-investor style — plain English, brief (5–8 lines), zero code/file/class jargon unless asked.
2. **Never edit:** `vendor/nextlib`, `vendor/water` (`io.github.neoruaa.glasmio.*`), Room schemas (`app/schemas/`), SAF read-only handling, Media3 playback backend, or offline/privacy rules. Never use `tools:overrideLibrary`.
3. **Backdrop isolation:** Video surfaces (`SurfaceView` / `LiveVideoGlassView`) stay strictly outside Compose `layerBackdrop` capture. Every `layerBackdrop(backdrop, reuseContent = true)` MUST:
   - attach `.trackBackdropPosition(backdrop)` so separate-window `GlasmioMenu` and `GlasmioBottomSheet` render real glass, AND
   - wrap its recorded content in `GlasmioBackdropProvider(emptyBackdrop())` so nothing inside self-samples its ancestor `RenderNode` (prevents `libhwui.so` SIGSEGV recursion).
4. **Diagnostics privacy:** Zero filenames, folder paths, URLs, API keys, raw exception messages, device serials, or personal data.
5. **Release pipeline:** Commit directly to `main` (no task branches). Never break signing configs or Obtainium asset naming. A batch is only **done** once its permanently signed ARM64 APK is live in GitHub Releases and verified.

## Key Documents (Where to Look Only If Needed)
- Binding rules & recent ledger: [`../AGENTS.md`](../AGENTS.md)
- Live 5-line tracker: [`WORK_HANDOFF.md`](WORK_HANDOFF.md)
- Detailed commit history: [`../DEVELOPMENT_LOG.md`](../DEVELOPMENT_LOG.md)
- Defect history & fixes: [`../ISSUES_AND_FIXES.md`](../ISSUES_AND_FIXES.md)
- Design & privacy specs: [`DESIGN_SYSTEM_AND_PERFORMANCE.md`](DESIGN_SYSTEM_AND_PERFORMANCE.md), [`UPSTREAM_AND_PRIVACY.md`](UPSTREAM_AND_PRIVACY.md), [`ANDROID_SIGNING.md`](ANDROID_SIGNING.md)

## Exact Verification & Release Commands
1. Host contracts: `python3 -m unittest discover -s scripts -p "test_*.py"` (expect 160/163 locally; 3 `test_nextlib_build_policy` checks run in CI after submodule checkout).
2. Push to `main`: triggers `Android CI` (`push` event, ~5 min — native libs, Room v1–v7, JVM unit tests, NextLib policy).
3. Publish signed ARM64 APK: `gh workflow run ci.yml --ref main -f publish_release=true -f run_device_tests=false -f instrumentation_test=""` (~16 min — R8, 16 KiB align, ABI/manifest/license checks, permanent-cert signing, GitHub Release publish, Android emulator in-place upgrade smoke).
4. Verify live release with `gh release view`, update release notes via `gh release edit`, and refresh the 5-line tracker in `docs/WORK_HANDOFF.md` and `AGENTS.md`.
