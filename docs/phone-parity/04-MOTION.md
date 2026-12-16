# 04 · Phone geometry, glass and interaction physics

[Execution order](README.md) · J3 · Coordinates from [01](01-EVIDENCE.md)

## Build a calibration surface before tuning

Use the production composables, not a separate design demo. Extend PreviewTestActivity with seeded scenes for sky, face over dark background, orange/blue boundary, fine checker/text, white, black, saturated stripes and moving SDR. Add test-only anchors for artwork, safe bounds, blur band, title mark, metadata baseline, CTA, indicator, header items, dock body, active lens, menu source and destination. Store logical and measured bounds in the artifact beside timestamped frames. Render once with current settings, once with clean defaults and once with the parity preset. The recording shows red selection and black canvas. PlayerAppearance defaults CYAN and amoledBackgrounds=false. Inspect saved/imported settings, active override and resolved values before diagnosing a tint bug.

Create one immutable set of layout, text, material and motion tokens near ui/cinema. Resolve on window, insets, font scale, layout direction and effective appearance. Keep opt-outs, custom presets, accent, quality cap, reduced blur and AMOLED preferences. Provide an explicit “Match reference appearance” preset in Appearance with preview, apply, cancel and undo. Preserve existing settings on upgrade. Use the new baseline for untouched equivalents only when provenance is reliable. Never silently overwrite a saved red accent or named preset.

### Initial phone calibration

W,H are full current window bounds in dp. L,T,R,B are live safe content insets excluding the IME. Use floating point through composition, round once at physical placement. Keep edge art full window. Controls use safe content. Do not reapply padding after a parent consumes it. Handle cutout, status, system bars and mandatory gestures independently. Recompute in multi-window, orientation and when IME changes without shrinking hero to keyboard height.

| Element | Proposed 360 × 804 dp at 1× font | Responsive rule |
|---|---|---|
| Header | Leading content 18–20, avatar center near (330,62), sound near (276,62), back near (30,62) | Top center T + 26. Use trailing 10–12 visual inset for circles and ≥48 dp nonoverlapping targets. Leading chevron replaces all desktop window controls. No offset reserved for traffic lights. |
| Home | Hero bottom ≈665–670, first shelf heading around 690 and first cards around 718 | Start 0.83H, bound by measured stack and visible shelf hint. No shelf heading obscured by opaque control. Allow a taller scrollable hero at large text. |
| Home content | Mark center ~470, summary center ~520, actions y565–613, dots center ~640 | Anchor group to bottom. Aim mark y=heroBottom−194, subtitle y=−145, CTA center y=−78, dots y=−26. Reserve enough measured mark height and two summary lines. Collapse unused slots smoothly without jumping on callbacks. |
| Details | Mark center ~450, metadata ~502, actions center ~552, synopsis ~590, facts ~640, Related near 692 | Start from A130 fractions. Prefer legible local facts to forced alignment. Bottom content separate from Home dots. |
| Expanded dock | x11–349, height ~60–62, bottom gap ~12+B | Gutter clamp(0.03W,10,20), usable width capped ~520, round ends. Last scrollable content clears dock + B + 16. Compact circles 46–48 visible with ≥48 hit. |
| Cards | Gutter 18–20, gaps 10–12, corner radius 9–12, portrait 90–94 × 135–141, resume ~194 × 109 | Use 2:3 or 16:9 per rail. Plan for 3 and a readable slice of a fourth in reference-style portrait rails. Maintain two-column long-title grid where appropriate. Avoid giant empty half-rows. |
| Search | Resting field x16–344, height 44–48, center around y105. Focused center T+26 | Remove the second giant heading. Keep one actual input. Compact layout independent of iPad window buttons. |
| Profile | 40–42 circle, menu ~254 wide, sheet top ~74 | Position from measured avatar, exact bounds and accessibility in 05. |

At 320 dp use 12–16 gutters, hide secondary copy before shrinking targets, wrap title, use two genre columns, bounded lists. At 412 dp scale space, not every font. In landscape or H < 520 use 44–58% width art paired with actions/facts or a shorter portrait stack, no forced autoplay when bounds fail. At ≥600 preserve existing adaptive columns, cap sheet/readable width and anchor to actual source. Scale 1.3, 1.5 and 2.0 tests must wrap, stack or scroll before truncating an action. Honor RTL logical start including gestures, directional glyphs and mirroring of anchor geometry only.

### Text and symbols

Use the installed licensed text family and existing original PlayerGlyphs. No proprietary Apple assets. Measure cap height, perceived weight, baseline and line spacing side by side. Initial sp size/line/weight targets (adjust after rendering)

| Use | Metrics |
|---|---|
| Home title | 31–33 / 37 / 700, slightly tightened, no faux bold |
| Section, card, inline title | 20–22 / 25 / 650–700, 16–17 / 21 / 600, 17 / 22 / 600 |
| Body, secondary, metadata | 16 / 21 / 400, 14 / 18 / 400, 13–14 / 18 / 500 |
| Primary action, menu, settings | 16–17 / 21 / 600, 16–17 / 22 / 450–500 |
| Dock label | 10–11 / 13 / 550–600. Keep visible at ordinary scale, use alternate accessible layout at extreme scale |
| Badge, caption | 11 / 14 / 600 and 14–16 / 20 / 500, genuine captions respect user preferences |

Calibrate primary near white, secondary near #A6A5AB against #19181B, card #262528, field #434247 and saturated selected blue near #2DA5EF. Verify real composite contrast ≥4.5:1 body and ≥3:1 large labels/essential icons. Never place grey-on-grey secondary text without testing. Align optically, use consistent rounded stroke terminals, a strong filled Home, readable original film and TV shapes, balanced magnifier, thin inward chevron, circular info, short ellipsis and muted slash. Preserve tab meanings. Remove doubled glyphs from TalkBack. Distinguish selected state by shape plus color.

## Material implementation

Trace PlayerGlassDock → FloatingTabBar / GlassSelectionPill / DockMorphLayout / DockOptics → PlayerLiquidGlass, LayerBackdrop and LayerRecorder. Also CinemaGlass, CinemaScrollEdge, CinemaHeroBackground, GlassJelly, PlayerAppearance and budget classes. Inspect [the existing optical specification](../ui-fidelity/LIQUID_GLASS_SPECIFICATION.md) and compare approved brrMusic engine version and notices before importing changes. Preserve compatible measured optics first. No second glass engine.

1. Record only eligible page content in root coordinates, with adequate sampling gutter for maximum displacement plus blur radius. Map destination local points back through actual transform, density, translation, inset, pull and scale. Recompute after layout changes. Invalidate on live art movement. Never capture the dock into its own input. Exclude web, protected, incompatible HDR and external surfaces. Maintain a stable backdrop when a transient overlay enters.
2. Draw primary capsule by sampling the underlying neighborhood. Use smooth shape-distance normals and bounded displacement increasing towards the curved edge. Maintain visible low-frequency transmitted hue and softened structure. Clamp to the padded valid source using a smooth falloff. Avoid a globally enlarged background. Different left/right source colors must refract differently. Prefer existing lens parameters to invented shader numbers.
3. Apply adaptive neutral tint only as needed for contrast. Add a hairline rim about 0.7–1.1 dp with stronger upper/lower and weaker side arcs and subtle under-shadow. No uniform white stroke around every surface. Keep body continuous through the compact split. Calibrate at black, white and saturated boundaries.
4. Active lens samples the composed glass body plus displaced local context. Render the raised lens as a different optical surface. Keep pill inset about 3–4 dp and a soft edge. Increase depth on contact, constrain highlight around actual touch position, fade directional velocity effect at rest but retain held lift and illumination. No permanent milky patch or baked light texture.
5. Compute selected color with actual pill coverage for both glyph and text. Keep a sharp base layer and identical accent layer clipped in the same root coordinates at subpixel intersection. Keep semantics only once. A lens bisecting a glyph recolors only the covered half. Inspect the existing coverage lambdas and split-mask path before adding a pass. Avoid whole-icon threshold flips and false background tint.
6. Draw header/status effects below text and system UI. CinemaEdgeGeometry currently returns max(inset,(inset+34)×.5), about 35.7 dp at this inset. Verify the separate toolbar region. Fade detail behind circles and the title over a measured band rather than drawing an opaque rectangle. For Home the current pinned drawRect reaches full canvas after 48 dp. Transition heading and controls out with scroll like A13.5–14, keeping a safe, discoverable route back to profile. Reappear on return to top. Never blur glyphs or duplicate the status bar.
7. Keep API 29–32, power, thermal, frame-budget and user compatibility paths. Fall back to restrained translucent or opaque readable controls when true sampling fails. Emit effective reason. Preserve animation, hit region and geometry independently of optical quality. No CPU bitmap readback on every frame, shader compilation in draw loops or per-frame full-window allocations.

## Motion and contact

These are engineering starting values. The 30 fps recording constrains envelopes, not exact spring constants. Separate press response from settling. Use current animated value and velocity for every reversal. No fixed waits before responding. One clock per transition, input active immediately, destination semantics at commit. Respect system animation scale, accessibility and app motion controls.

| Interaction | Start with | Check |
|---|---|---|
| Touch down, stationary hold | First changed frame by next render opportunity. Scale button toward .965, avatar rim flashes then expands near 1.04. Lens grows about 5–9% X and 8–14% Y in 100–160 ms | Hold 0.8 and 2 s. Lift persists until up/cancel with no forced navigation. |
| Drag across four tabs | Lens follows finger immediately. Use low-pass velocity only for deformation, cap translation normal to rail ~10 dp. Stretch leading axis, compress orthogonal by a smaller amount. Update actual contact light each frame | Reverse diagonally several times, stop near edge, hold still. No drift, label stretching or early commits. |
| Lift/cancel | Begin with existing GlassSpring .72/320, target 260–420 ms visible settle, one small rebound. Cancel springs to committed center | Commit one eligible nearest destination on release. No selection when canceled, disabled, displaced outside or secondary pointer takes over. |
| Dock split/rejoin | Retain CinemaDock .62/320 spring as first pass. Drive position, size, mask, labels and material from same continuous progress. Geometry clamps to [0,1]. Only material gets small overshoot | Main shrinks to selected non-Search destination, Search exits to trailing circle. Search-selected keeps Home at leading side. Reverse during separation without teleport. |
| Menu | A63.9 rest, 64.0 flash, 64.1 ~80% width, 64.2 slight overshoot, 64.3–.4 settle. Try ~300 ms, damping .78 | Morph avatar to menu from trailing corner. Row alpha follows shape, no whole-page fade. |
| Sheet | A68.15 retract, 68.25 top ~86% H, 68.35 ~35%, 68.45 ~16%, 68.55 ~11%, 68.65 ~9.5%. Use 380–450 ms ease-out | Sheet moves while background dims, responsive interactive reverse. Do not copy unloaded blank content delay. |
| Cast push | A148.15 source, .25 leading edge ~30% W, .35 ~6%, .45 ~1%. Try 320–390 ms with fast initial response | Keep parent for reverse, animate top title and chevron continuously. |
| Poster and back | 340–460 ms warm opening, 300–400 ms settle from interactive release. Fade supporting content 140–220 ms inside that motion | Art stays opaque during ownership swap. No two titles, blank gap or snap in last frame. |

Preserve CatalogueDockObserver, CinemaDockDirection and DockMorphGeometry top rules. True top requires actual list index/offset, never expansion after a small mid-list reversal. This existing owner rule takes precedence over incidental Apple mid-list behavior. A horizontal pager/shelf gesture cannot collapse the dock. Reconcile existing .55 input handoff with moving hit shapes, no dead interval, duplicate clicks or expanded invisible hit area. During compact mode the whole gap passes touches through. Check Search active, RTL, resize, interrupted return and repeated tap to return to top per existing behavior. Do not let the moving lens change committed routes early.

References for general behavior — [Apple materials](https://developer.apple.com/design/human-interface-guidelines/materials), [adopting Liquid Glass](https://developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass), [WWDC26 UIKit](https://developer.apple.com/videos/play/wwdc2026/278/), [iOS 27 TV guide](https://support.apple.com/en-in/guide/iphone/iphaec9fc22f/27/ios/27). Use A for visual comparison. Do not substitute an older tutorial or infer numeric tokens from a general design talk.
