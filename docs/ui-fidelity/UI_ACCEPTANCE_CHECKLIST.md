# UI acceptance checklist — all batches

Use each ID as a work item. Status is initially **UNVERIFIED against latest main**; historical evidence does not prove present state. Add rows/IDs for new observations; don't delete or conflate items. Each result requires commit/APK, relevant video+time/crop or source, test/trace and actual disposition. See archive for exact times and original claims. Gate each batch, then re-run integrated tests.

| ID | Acceptance requirement |
|---|---|
| P01 | Read current AGENTS/decisions/handoff/source; reconcile other agent, baseline SHA and release; no overwrite/rewrite. |
| P02 | Reopen six videos; map normalized viewports and states, exclude iPad chrome, extract frames at source cadence. |
| P03 | Inventory all actual components, source files, renderer dependencies, API paths, privacy/licensing, tests; log newly discovered mismatches. |
| G01 | Upper lens preserves lower dock blur/tint/shape/edge lighting and bends/squeezes dock boundaries. |
| G02 | No raw scene replacement, fake stripe, double blur/refraction, self-capture, ghost edge, stale sample or seam. |
| G03 | Overhang across top/bottom/end and inside/outside mask continuous; nonuniform curvature and optical compression. |
| G04 | Restrained specular/dispersion, material thickness, locally varying live tint, no hard white streak/dark contour or face swirl. |
| G05 | Touch-following white haze independently moves/falls off, hold stable, release/cancel decay, no stuck light. |
| G06 | Resting/held optical contrast appropriate on flat black, white, bright, dark and busy artwork. |
| G07 | Icon AND label enlarge/brighten at hold, baseline/center stable, no double scale, legibility. |
| G08 | Tint/mask follows moving lens with partial glyph/label coverage; prior item neutral; no double selected appearance. CI #461 (`48015749474`) passed the moving-tint test in the production PlayerGlassDock with rendered-region stabilization; all 18 tests on shard 1 passed. Screenshot artifact `16147713813` was inspected: Movies is transiently tinted while Home remains semantically committed. Pixel-level partial glyph clipping, artwork-matched comparison, bright/dark fixture coverage and Reno10 check remain pending. |
| G09 | Committed navigation vs visual preview separate, correct single commit/cancel, one accessibility selection. |
| G10 | Immediate down feedback and stationary engaged geometry/lift without drag slop; stable held state. |
| G11 | Horizontal drag low latency, shape evolves with displacement/velocity. |
| G12 | Upward/vertical/diagonal rubbery deformation; independent width/height/curvature, realistic edge resistance. |
| G13 | Slow/fast reversals, release/damped recovery, cancel, interrupt/re-enter preserving velocity. |
| G14 | Stable hitboxes, multi-touch/back/cancel, no gesture conflicts or unintended page/shelf actions. |
| G15 | Continuous collapse geometry, intermediate icon/label translation/scale/opacity; correct compact controls. |
| G16 | Search separation and rejoin; reverse collapse/expansion from intermediate state, no pop/ghost/threshold chatter. |
| G17 | Bottom safe area/clearance, visibility and usable hit targets over contrasting content, all selected destinations. |
| G18 | Progressive top-edge live blur under Android system status icons; smooth falloff and chroma, no hard band. New and legacy-missing appearance defaults enable it; an explicit saved opt-out remains respected. Runtime comparison/profile still required. |
| G19 | Cutout/insets/system glyph contrast, rotation/keyboard, no fake status bar or iPad chrome. |
| G20 | Top blur separate from localized lens; crisp foreground, no overlapping title/section text, Home header/avatar coordinated. |
| G21 | Search charcoal rest → vertically floating content-reactive lens; crisp text/icons, spatial tint/refraction, avatar coordination, reverse scroll/query/keyboard/insets. IN PROGRESS. Root cause of repeated `148→148` test failures is established: CI #445/#446/#449/#455 launched legacy `LocalLibraryContent`, whose field is a fixed `Column` sibling above its results `LazyColumn`; the test did not reach production `Cinema`'s floating overlay. CI #455 artifact `16142627193` confirms the fixed field while cards move. Its missing `G21 trace` is explained by the wrong route. The test is redirected to production `Cinema` with a synthetic seeded `LibraryViewModel` and MainActivity-like edge-to-edge insets; awaiting CI. Do not infer a production geometry defect from prior bounds. CI #461 reached Cinema and recorded the resting anchor (`itemOffset=98`, `baseline=98`, `restRootY=122`, `anchorRootY=122`, `statusInset=24`), but failed to discover the queried result card because its poster had no accessible label. The poster semantics/readiness fix is pending CI; do not infer a floating-field geometry defect until results are found and actual scrolled coordinates are recorded. Original footage and Reno10 comparison unavailable/pending. |
| G22 | No iPad-driven horizontal narrowing; reverse, focus/keyboard/query/history/empty, preserve local state. |
| G23 | Header/back/share/ellipsis/other functional glass controls adapt to local content, consistent icon weights, press states. |
| G24 | Menu surface readable over cast/artwork, foreground isolation, accessible hit targets and appropriate z-order. |
| G25 | Supported Android API, opaque/disabled glass/reduced-motion, accessibility and live backdrop test fixtures. |
| G26 | Bounded GPU work, no excessive allocations/recomposition, cold/warm first touch and combined optics/scroll verified. |
| G27 | Source audit gap: the baseline tab-row drag recognizer only exposed horizontal motion, and the lens had no pointer-positioned diffuse light. Verify two-axis pointer-following shape/light, release and cancellation on bright/dark fixtures, while preserving one committed tab and shelf gesture behavior. |
| G28 | Added from direct clip review: during vertical content movement, verify the center dock contracts continuously while Home and Search resolve to separate edge controls, then rejoin the bar smoothly on the observed reverse/return path. Distinguish direction-driven expansion from idle restoration; compare the exact transition and endpoint geometry on Android. |
| N01 | Selected poster expands to detail with source crop/geometry/rounded surface, coordinated dock. IN PROGRESS: Android coverage now captures the source poster, a 90 ms transition frame, and the detail hero; it asserts portrait-to-wide endpoint geometry. CI screenshot inspection pending; source-crop continuity, corners and dock coordination remain visually unverified. |
| N02 | Reverse to original poster/shelf; preserve vertical/horizontal position, offscreen/missing source fallback. IN PROGRESS: Android regression captures source, 90 ms expansion/return, wide hero, and parent bounds. CI #455 (`48002617843`) ran the old `LocalLibraryContent` fixture and shard 0 failed before finding Film 9. Source audit found this was not production Cinema; the test now uses the shared seeded Cinema fixture and retains the transition/bounds assertions. New Android CI is pending. Integer-range compile repair is present. Offscreen/missing fallback and visual transition remain unverified. |
| N03 | No abrupt hard cut, blank hero, stale request, late content reflow; cached poster/fallback and stable reserved bounds. IN PROGRESS: `CinemaArtwork` now keeps an original-letter fallback painted beneath an async local poster/video frame and clears placeholder semantics to avoid duplicate announcements. Python source contract added; CI/runtime screenshot review pending. Slow-load, stale-request cancellation and real cold/warm artwork checks remain open. |
| N04 | Cold/warm/offline/error artwork and metadata/preview arrival graceful, truthful, canceled when stale. |
| N05 | Nested local collections/cast push/pop and source-linked portrait return where relevant; parent position retained. |
| N06 | Info sheets rise/reverse with scrim, rounded top, centered title/close, independent text scroll, dock hidden/covered. |
| N07 | Anchored overflow entry/exit, outside/back dismiss, no underlay accidental action, appropriate native share if available. |
| N08 | Rapid tap, interrupt, back stack, orientation/lifecycle, native back and keyboard/insets safe. |
| N09 | Horizontal/vertical scrolling momentum, retained position and coordinated header/dock, no accidental navigation. |
| N10 | Playback/seek/track controls unaffected, overlays and subtitles stable, reduced-motion alternatives. |
| V01 | Full type inventory: family/size/weight/tracking/line-height/baseline/contrast/truncation and text scaling measured; lawful assets. |
| V02 | Icon inventory: generic matching silhouettes, stroke/negative-space/filled selection, size, optical center, gap, states and license. |
| V03 | Component-specific padding/margins/gaps/shape, responsive density/insets, accessible touch targets; original amber identity. |
| V04 | Home top title and legitimate local profile/settings action, no iPad traffic lights or unnecessary mute/mic. |
| V05 | Hero focal crop, artwork/title sizing, seamless gradient, verified metadata, clear high-contrast Play/Resume, meaningful info. |
| V06 | Carousel indicators accurate count, elongated active/smaller inactive, consistent spacing/motion; no fake page count. IN PROGRESS: the six local spotlight dots now animate width/opacity with Reduce Motion support and expose truthful `Spotlight page X of 6` semantics. Android swipe coverage with eight local titles checks page 1→2; CI/screenshots pending. Reference tapered-end detail remains unverified. |
| V07 | Continue Watching thumbnails/progress/title, local resume truth, card tap/scroll states. |
| V08 | Movie/show shelves headings/chevrons only meaningful, aspect/corners/gap/partial card/title/year/genre, local featured content. |
| V09 | Movie/series detail hero, title/logo fallback, layout/metadata/primary and legitimate secondary actions. |
| V10 | Synopsis MORE when needed, About cards, description sheet, truthful technical information/languages/unknown values. |
| V11 | Local preview, episodes/extras only when available; no misleading Watch Trailer/remote playback; preserve local function. |
| V12 | Related locally available posters, cast circular actual licensed portraits from approved source, stable initials fallback, names/roles/credit and verified local navigation. |
| V13 | Search history/Clear/recent row, results, genre tile layout/labels/contrast/rounded corners/real local categories, no commercial categories. |
| V14 | Overflow actions Find artwork/details, reversible Hide; no action regression; menus/sheets typography, icons, padding, close. |
| V15 | Settings/manage/folder/hidden titles/scanning/loading/error/empty, actual existing screens polished and tested, no fake functionality. |
| V16 | Actual playback interface portrait/landscape, seek, play/pause, skip, audio/subtitle, local import, zoom/rotation, existing controls and accessibility preserved. No unsupported claim of Apple playback match. |
| V17 | Check every screen/state including unrecorded ones against existing design or additional lawfully sourced reference, label evidence vs inference. |
| F01 | One read-only SAF tree, approved subtitle import, offline local playback, correct metadata provider boundary, no media upload/streaming, no broad permissions/backup/ads/account/cloud. |
| F02 | Preserve package/signer/version, schema/data/credentials, licence notices/attribution, no proprietary Apple bundled assets. |
| F03 | JVM/Python/instrumentation/optimized startup/Room/manifest/native licence/privacy/regression and current CI gates; exact results. |
| F04 | Actual Reno10 60 Hz frame timing: P95 overrun <=0 ms target, P99/missed deadlines, pointer latency, cold/warm, glass on/off, 100/500/1000 fixture if feasible. |
| F05 | Combined scrolling/search/dock/lens/top blur/transitions/playback/seek/track load, memory/GPU/CPU, thermal/battery long session, fallback, optional 120Hz stretch. |
| F06 | Final reference-vs-current evidence and residual mismatch list, all IDs disposition, no fabricated FPS or exact match. |
| F07 | Verified integrated candidate artifact, commit/version/tests/hash/signer if applicable, safe release gates; physical-device acceptance explicitly pending if inaccessible. |
| F08 | Durable progress log, AGENTS/DEVELOPMENT_LOG/handoff updated each commit as required, issue linked, remaining actions exact. |

## Progress format
ID | status (UNVERIFIED/IN PROGRESS/PASS/ALREADY PASS/FAIL/BLOCKED/N/A) | source/video timestamp | current evidence and test | commit/artifact | next action. Use status N/A only with explained functional/platform distinction, not as a shortcut. Failures and external blockers do not count as passed. No claim of perfect replication if evidence missing. 


## Batch 1 / G21 — CI #466 compilation correction (unverified)

2026-12-08 — Batch 1 stabilization: CI #466 (`48025003381`, `7ebd2b5870dc17cecf354632e0d4c1d69be91750`) passed native and app/JVM/Room verification but all three instrumentation shards and isolated offline playback failed at `:app:compileDebugAndroidTestKotlin` with `PreviewUiAndroidTest.kt:1735:55 Unresolved reference 'windowToken'` on `AccessibilityNodeInfo`. All four job logs confirm the same source compilation defect; no runtime verdict. The G21 test now uses the activity-owned AndroidX window insets controller on the UI thread, waits for actual IME inset invisibility and checks initial focus and retained Search selection before measuring scrolling. Updated the production Cinema source contract that previously required the invalid API. No production renderer or playback change. Android compile and full runtime verification pending on this correction; no signed APK or physical-device claim. Next: poll push-triggered Android CI for the correction, inspect any failed jobs, then complete all Batch 1 gates before requesting the signed development APK.


## Batch 1 / CI #467 evidence (historical, not acceptance of subsequent commit)

2026-12-08 — Batch 1: CI #467 (`48066225086`, source `c1ac7bcdd8dafc90ea9f4ada79472b2ea1a89e40`) reached terminal failure, but all app/androidTest Kotlin compile steps, 93/93 Python checks, JVM/Room/NextLib policy, native payload and isolated offline playback (1/1) passed. Instrumentation 66/69 passed (shard 0: 29/30, shard 1: 18/18, shard 2: 19/21); XML/screens/trace from artifacts `16171690409`, `16170558665`, `16170876669` inspected. V06 pagination, G08 vertical pull/cancel, transient tint, H.264 rendered frame and production destination navigation passed in this run. Three failures: series test line 1351 requested Episode 2 below the viewport; now reveal both Season 1 episodes via scoped accessibility scrolling, reverse to picker, select and assert Season 2 before checking exact local document. N02 now reached Film 9 details, but the production tall hero lacked the requested artwork description; expose its real artwork bounds and require expansion in both dimensions, preserving reverse/position assertions (no transition redesign). G21 initial focus and hidden IME inset passed; dock/selected assertion failed before scroll; collapsed CinemaDock endpoints lacked selected semantics, now expose actual committed selection and record failed-state screenshot/summary. No G21 scroll verdict yet. CI #466 also proved the isolated offline job booted before test compilation; it now compiles both sources and generates fixture first, waits for Package Manager as the main shards do; source contracts updated. No changes to playback, signing, privacy, geometry or production release. All new corrections are unverified until next full push CI. Next poll the new source commit, inspect exact failed jobs/artifacts, then complete optimized packaging and signed development APK gates; no Batch 2 authorization or APK acceptance.


## Batch 1 / CI #468 evidence (historical, not acceptance of subsequent commit)

2026-12-08 — Batch 1: CI #468 (run 48069074358, source dc77f62402a6641fe1d7d80dbf16720c34e57546) completed FAILURE. Native payload, 95/95 Python checks, JVM/Room schema/NextLib policy verification, all four app/test compilation gates, offline playback, shards 0 and 1, R8 optimized launch, ABI/16 KiB alignment/licence/privacy checks passed. Shard 2 job 147487235527 passed 19/21; overall main instrumentation 67/69. Series season/episode and N01/N02 poster navigation/return now passed; the outstanding failures are productionCinemaNavigationUsesVisibleDestinationsAndKeepsSelectionState (Movies selection, after correct route filtering) and searchFieldFloatsOverResultsAndReturnsWithReverseScroll (dock selection after IME dismissal). Shard 2 artifact 16172375897 includes search-ime-dismissal-failed.png showing Search visibly selected in expanded dock, keyboard hidden, Film query and results retained; accessibility dump showed independently animated glyph/label nodes without selected state. Previous collapsed-only semantics correction did not address expanded rail. Updated the actual expanded selectable control with Role.Tab, selected state, localized stateDescription and stable accessibility resource ID; equivalent IDs/state on collapsed endpoints; production tests use fresh visible clickable tagged controls and require exactly one committed selection. Navigation checks wait for selection and dismiss the IME before checking the intentionally hidden dock. Preserve image sampling and all scrolling/reverse/query assertions; G21 movement remains unverified until execution reaches it. No geometry/optics changes. Re-run full push CI, inspect exact failures and artifacts; no signed APK or Batch 2 authorization yet. Shared APK artifact refactor deferred: #467 shard compilation 90–120s each, existing native cache works, avoid changing multiple infrastructure variables during runtime stabilization.
