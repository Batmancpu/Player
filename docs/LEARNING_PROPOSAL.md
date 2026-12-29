# Learning Proposal — Preserving brrPlayer Knowledge & Fixing Agent Memory

> **Why this matters:** Today, `AGENTS.md` is **307,237 bytes** — Antigravity hard-caps every rule file at **24,000 bytes**, silently truncating **92% of `AGENTS.md`** on every single session! Total repo markdown has ballooned to **2.6 MB** across 70+ files with zero `.agents/` structure. Future AI agents waste context or miss critical rules, crash lessons, and owner aspirations.

This proposal fixes that cleanly **without deleting a single line of historical record** — organizing knowledge by Antigravity's exact Rules (always-on, `< 24 KB`) vs Skills (progressive disclosure, loaded only when needed) vs Archives (preserved forever, read only on demand).

---

## 1. Classification Summary

| Target | Type | Size Budget | Purpose |
|---|---|---|---|
| `AGENTS.md` | **Always-on Rule** (slimmed) | **~7 KB** (well under 24 KB cap — 100% loaded!) | Binding communication style, hard invariants, device profile, anti-crash/glass rules, pointers to docs & skills |
| `docs/archive/AGENTS_LEDGER_ARCHIVE.md` | **Archive** (lossless move) | ~299 KB | Every historical line currently in `AGENTS.md` preserved verbatim (zero history lost!) |
| `docs/LEARNINGS_AND_VISION.md` | **Living Repo Memory** | ~12 KB | Owner aspirations, Apple TV + Water Liquid Glass North Star, full OPPO Reno10 profile, chronological table of **what worked / what failed / root causes / never repeat** across Phases 1–5 (incl. Pass-2 blind spots!) |
| `.agents/skills/brrplayer-release-ci/SKILL.md` | **Repo Skill** (on-demand) | ~3 KB | Exact local Python contract check, push CI (~5 min), `workflow_dispatch` release publish (~16 min), monitoring cadence, SHA-256/cert/emulator verification, `gh release edit`, tracker refresh |
| `.agents/skills/brrplayer-water-glass/SKILL.md` | **Repo Skill** (on-demand) | ~4 KB | `vendor/water` module map, `trackBackdropPosition` + `emptyBackdrop()` anti-SIGSEGV rule, `VideoSurface`/`LiveVideoGlass` isolation, `GlasmioSheetState.skipPartiallyExpanded` immutable `val` rule, `MenuScrollGuard`, `adjustNothing` Search rule, `GlasmioButtonSize` guide, `GlassTelemetry` `@RestrictTo` note |
| `.agents/skills/brrplayer-diagnostics-perf/SKILL.md` | **Repo Skill** (on-demand) | ~3 KB | Reading v7/v8 diagnostic reports (frame stages, ART GC churn, PSS, Coil, Glass gates, MediaCodec), strict privacy allowlists, Mali-G68 optimization playbook, `RGB_565` vs `ARGB_8888` warning |
| `docs/START_HERE.md` | **Updated Hub** | ~4 KB | Links directly to `LEARNINGS_AND_VISION.md`, live release, and the 3 `.agents/skills/` runbooks |
| `.github/workflows/ci.yml` (+ `test_workflow_reliability.py`) | **CI Hygiene** | +1 line | Add `'.agents/**'` to `paths-ignore` so editing docs/skills never triggers pointless Android CI runs |

---

## 2. Exact Proposed `AGENTS.md` (~7 KB — 100% Loaded Every Session)

```markdown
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

## 4. Critical Rendering, Glass & Gotcha Invariants (Learned from Real Crashes & Audits)
1. **Prevent `libhwui.so` SIGSEGV recursion:** Every `layerBackdrop(backdrop, reuseContent = true)` MUST wrap its recorded content in `GlasmioBackdropProvider(emptyBackdrop())`.
2. **Cross-window real blur:** Every `layerBackdrop` feeding `GlasmioMenu` or `GlasmioBottomSheet` MUST attach `.trackBackdropPosition(backdrop)` (and mount sheets outside `emptyBackdrop()`).
3. **Video surface isolation:** `SurfaceView` / `LiveVideoGlassView` stay strictly outside Compose `layerBackdrop` capture.
4. **Search IME:** Use `adjustNothing` so `WindowInsets.ime` is never double-counted; keep Search bottom-docked with explicit `searchActive` state.
5. **Menu/sheet ergonomics:** `GlasmioSheetState.skipPartiallyExpanded` is immutable (`fitContent` is ignored when `false`). Use `GlasmioButtonSize.Large` (`50.dp`) for modal CTAs; always attach `.verticalScroll(...)` to scrollable sheet columns; guard scrolling parents against `IosMenus.kt` passive-popup drift during close animations.
6. **Images & JSON:** Never enable Coil `allowRgb565(true)` globally (destroys PNG clearlogo alpha & bands dark gradients). Use explicit `.size(wPx, hPx)`. Never use raw `org.json.JSONObject.optString` without filtering literal `"null"`. Reuse `LocalWatchMarkStore` for watched/unwatched marks (no Room change).
7. **Test-referenced symbols:** Check `app/src/androidTest/` & `scripts/test_*.py` before deleting UI helpers (e.g., `PlayerSpeedButton`, `PlayerFullscreenButton`, `PlayerResizeButton` are referenced by `PreviewUiAndroidTest.kt`).
8. **Skills for details:** Load `.agents/skills/brrplayer-water-glass/`, `.agents/skills/brrplayer-release-ci/`, and `.agents/skills/brrplayer-diagnostics-perf/` when working in those areas.

## 5. Git, Verification & Release Rules
- Commit directly to `main` in small, tested batches (no extra branches or force-pushes).
- A batch is **complete** ONLY once its permanently signed ARM64 APK is live on GitHub Releases (`publish_release=true`), verified by SHA-256 + certificate + emulator upgrade smoke.
- After every milestone commit, update the 5-line tracker at the top of `docs/WORK_HANDOFF.md` and `docs/START_HERE.md`. Append concise dated entries below; archive older lines once this file exceeds ~18 KB!

## Recent agent changes
*(Keep under 10 entries; archive older lines to `docs/archive/AGENTS_LEDGER_ARCHIVE.md`.)*
- 2026-12-29 · Slimmed `AGENTS.md` (was 307 KB, truncated at 24 KB), archived full ledger verbatim, added `docs/LEARNINGS_AND_VISION.md` and 3 `.agents/skills/` runbooks.
- 2026-12-29 · Published signed ARM64 release `v0.1.1965` (`a946866`, CI `52483047417`).
```

---

## 3. Additional Pass-2 Lessons Saved Into `docs/LEARNINGS_AND_VISION.md`

Along with everything from Phases 1–4 and Pass 1:
- **Test traps:** `PreviewUiAndroidTest.kt` depends on `PlayerSpeedButton`/`PlayerFullscreenButton`/`PlayerResizeButton`; `GlassTelemetry` requires `@SuppressLint("RestrictedApi")`; `test_additional_b_shared_player.py` enforces exact `PlaybackChromeHost(` count == `2`; `test_player_quality_boundaries.py` forbids Android/Compose/Glass imports in `CinemaMetadataPolicy.kt`.
- **Silent bugs caught by Pass 2:**
  - `ProfileMenu.kt` `editScroll` never attached via `.verticalScroll(editScroll)` (no header blur + clipped content).
  - `AddonTitleEnricher` duplicate RT pills (`"RT"` vs `"Rotten Tomatoes"`), 24h TTL expiry wiping cached ratings to `[]`, zero offline connectivity check causing 30 s stalls.
  - `StoreListing.kt` `org.json` literal `"null"` string trap defeating `.ifBlank`.
  - `Cinema.kt` `Season 0` (Specials) picked as default season; duplicate episode files hiding metadata & play button; `PlayerAppearance.decode()` falling back to `CYAN` instead of `BLUE`.
  - `LocalVideoArtworkCache` single `decodeGate` blocking even cache hits behind `MediaMetadataRetriever`.
  - `LocalPlayerScreen` missing `systemGestureExclusion` on side sliders, `PlayerScrubBar` committing seeks on cancelled drags, duplicate `OnFrameMetricsAvailableListener`.
- **Repo-memory lesson:** Keeping `AGENTS.md` under 18 KB (hard cap 24 KB) prevents silent truncation!

---

## 4. Proposed `.agents/skills/` Runbooks (3 Focused Skills)

1. `.agents/skills/brrplayer-release-ci/SKILL.md` — Python contracts (`160/163` local expectation), push CI (~5 min), `workflow_dispatch` release (`publish_release=true`, ~16 min), SHA-256/cert/emulator verification, `gh release edit`, tracker updates, common CI error fixes.
2. `.agents/skills/brrplayer-water-glass/SKILL.md` — 6 `vendor/water` modules, anti-SIGSEGV `emptyBackdrop()` wrapper, `.trackBackdropPosition`, `LiveVideoGlass` isolation, immutable `GlasmioSheetState.skipPartiallyExpanded`, `MenuScrollGuard`, `adjustNothing` Search, `GlasmioButtonSize.Large`, `GlassTelemetry` `@SuppressLint("RestrictedApi")`.
3. `.agents/skills/brrplayer-diagnostics-perf/SKILL.md` — Reading v7/v8 reports (`Layout`/`Draw`/`Sync`/`Command/GPU`/`SwapBuffers`, ART GC churn, PSS, Coil, Glass gates, MediaCodec), privacy allowlist, Mali-G68 playbook, `ARGB_8888` vs `RGB_565`, pooled OkHttp byte caps, single-queue probing.

---

## 5. Modified Only When Executed (Batch 5F or Separate Docs Commit)
1. Create `docs/archive/AGENTS_LEDGER_ARCHIVE.md` (verbatim copy of existing `AGENTS.md`).
2. Replace `AGENTS.md` with slim ~7 KB version.
3. Create `docs/LEARNINGS_AND_VISION.md`.
4. Create the 3 `SKILL.md` files under `.agents/skills/`.
5. Refresh `docs/START_HERE.md`.
6. Add `'.agents/**'` to `.github/workflows/ci.yml` `paths-ignore` (+ `scripts/test_workflow_reliability.py`).
