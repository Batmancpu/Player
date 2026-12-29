# brrPlayer — Learnings & Product Vision

> Living repo memory preserved cleanly outside the 24 KB always-on `AGENTS.md` rule cap.

## 1. Product North Star
- **Vision:** Apple TV-caliber local-first Android media library + capable local video player + authentic **Water Liquid Glass** chrome (translucent refraction, rubbery spring flex, morph-from-anchor menus, sleek half-sheets, iPad Apple TV episode cards).
- **Target hardware:** OPPO Reno10 5G (`CPH2531`), Android 15 (API 35), Dimensity 7050 / **Mali-G68 MC4**, 8 GB RAM, 2412×1080 AMOLED, 60–120 Hz, `480 dpi`, `1.15x` font scale.

## 2. Key Lessons (What Worked, What Broke, Never Repeat)
| Area | Lesson |
|---|---|
| `libhwui.so` SIGSEGV | Every `layerBackdrop(backdrop, reuseContent = true)` MUST wrap its inner content in `GlasmioBackdropProvider(emptyBackdrop())` and attach `.trackBackdropPosition(backdrop)` for cross-window menus/sheets. |
| Video surface isolation | `SurfaceView` / `LiveVideoGlassView` stay strictly outside Compose `layerBackdrop` capture. |
| Search IME | Use `android:windowSoftInputMode="adjustNothing"` so Compose `WindowInsets.ime` is never double-counted. |
| Coil memory & alpha | Never enable `allowRgb565(true)` globally (destroys PNG clearlogo alpha & bands dark gradients). Use explicit `.size(wPx, hPx)` instead. |
| JSON parsing | `org.json.JSONObject.optString` returns literal `"null"` for JSON nulls — always use `optNonNullString`. |
| `vendor/water` sheets | `GlasmioSheetState.skipPartiallyExpanded` is an immutable `val`; `fitContent` is ignored when `false`. |
| `AGENTS.md` cap | Keep `AGENTS.md` under 18 KB (Antigravity hard-caps rule files at 24 KB). Archive verbatim history to `docs/archive/AGENTS_LEDGER_ARCHIVE.md`. |
