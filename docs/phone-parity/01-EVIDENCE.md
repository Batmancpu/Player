# 01 · Recording evidence and baseline

[Execution order](README.md) · 16 December 2026 · Planning evidence only

## What the next engineer can rely on

A is the owner's Apple TV window on iPad, blue wallpaper at launch, 512 × 1116, 180.27 seconds. B is the owner's Android recording, 512 × 1142, 183.37 seconds. Both files report 30 fps. Times below are elapsed seconds from each recording, independently. This compares equivalent interactions, not synchronized clocks. The Apple capture is the owner's current reference for iOS 27 design. Its exact build is not independently legible. Never infer iPhone points, OS internals, device refresh, input delay or audio state from these encoded frames. Muted refers to the visual glyph. Verify audio independently.

The private originals stay out of Git, Actions, fixtures and issue comments. No personal labels, account photos, paths or media identifiers are necessary. A future chat can work from these descriptions, coordinates and fixtures even without the uploads. Reinspect the indicated intervals privately if available. Never ask for a public upload.

| Evidence | Conclusion |
|---|---|
| B 74.6, installed updates label and owner v2 report | Production 1148. Source [9e34215](https://github.com/Batmancpu/Player/tree/9e342154562da2ab80a254632a1516250ca733a2). Reproduce this and current main separately. |
| B 53.7–55.0 | App disappears, launcher, then Android explicitly says “brrPlayer keeps stopping”. This is direct failure evidence. It does not identify a throwing thread, signal or component. |
| [Main reviewed](https://github.com/Batmancpu/Player/tree/c34a39697bf4fcff9516f6413ee61485e1458f87) | Production source diff from 1148 at review time is confined to OnlineTrailerPanel.kt. [5d52bc5](https://github.com/Batmancpu/Player/commit/5d52bc5366f0a96f1e179538cf3a95a85a583732) preserves provider pause/end on focus return. Keep it. That update was absent on the phone. |
| [Runtime audit](../POST_RELEASE_RUNTIME_AUDIT_2026-12-16.md), [I closeout](../ADDITIONAL_BATCH_I_CLOSEOUT.md), [handset work](../ADDITIONAL_I_HANDSET_CORRECTIONS.md) | Previous emulator launch and offline playback worked. The JS fake and focused dock rerun do not demonstrate live YouTube on CPH2531. Three public checks skipped in the baseline suite. Prior restricted or cued probes are open evidence. |
| v2 captured after reopening | API 35, 1080 × 2412 at 480 dpi = 360 × 804 dp, top inset 107 px ≈ 35.67 dp. Reported other insets zero. 60 Hz mode, 1× motion, reduced motion off, no thermal or saver signal at copy. Current JVM 13/384 MiB. No prior process trace. |
| Same snapshot | IDLE at copy, one successful background scan in 403 ms with 11 visible entries. 8 artwork files / 151807 bytes, no resume frames, 7 metadata records / 45466 bytes. These are disk estimates. They say nothing decisive about GPU, renderer, codecs, native memory, prior heap peak, title matching or whether a video frame was shown. |

## Black panel timeline

To reproduce the measurement privately, resample B at 30 Hz to 128 × 286 grayscale. For each frame flag more than 99% of the interior x=[10,118), y=[29,94) below 8/255 while over 30% of the lower strip y=[98,135) exceeds 30/255. Group consecutive frames, reject runs under three frames. Compare with the original frame and navigation context. This conservative proxy excludes some all-black surrounding art. It is neither a player-state detector nor a production algorithm.

| B interval | Approximate duration | What changes next |
|---|---:|---|
| 5.27–13.00 | 7.73 s | Leaves the top area on scroll. The panel can persist far longer than the later exits. |
| 35.67–37.60 | 1.93 s | Launcher visible at 38. Empty-library prompt at 40, library visible again at 41. |
| 42.30–49.07 | 6.77 s | Shows tab at 50. A tab switch is not a crash. |
| 51.87–53.67 | 1.80 s | Launcher at 54, OS crash dialog at 55, app launch at 56. |
| 58.73–62.47 | 3.74 s | Catalogue scroll at 63. |
| 83.17–84.80 | 1.63 s | Launcher at 85, launch sequence, empty prompt at 89, populated Home at 90. |
| 177.63–183.37 | ≥5.74 s | Recording stops during this run. No inference about the ending. |

B 10 in a 166 × 370 rendition shows black from approximately x10–156, y33–125. That is closer to **1.58:1** than 16:9. Source confirms a 344 dp maximum container less 14 dp on each side and a fixed 200 dp high view, giving 316 × 200 dp on this phone. Credit sits below it. At 42, 65 and 83 there are also frames with black extending across much of the hero behind surviving logo and controls. Investigate both the embedded rectangle and poster continuity. A recording can omit a protected surface. Confirm physical visibility, provider progress and compositor evidence separately. The owner's direct observation supports a visible defect. No accessible sample establishes successful online motion.

## Interaction atlas

| Ref | Apple capture A | Android capture B | Required disposition |
|---|---|---|---|
| H1 | 0–5 launch, dark canvas then art, centered mark, two short lines, white capsule with adjacent info circle, progress rail, first shelf already readable | 0–5 launcher, brief startup, hero. 40 and 89 show an empty action before content recovers | Render from a known index or neutral reserved loading surface. No false call to scan. |
| H2 | 5–12 still becomes moving imagery. Speaker appears beside avatar. 36–64 frames show different scenes with stable controls and occasional small captions above the logo | 5–13 and subsequent runs show a hard inset with credit. Logo and CTA survive but no visible working speaker in these runs | Separate local artwork composition from official embed. Keep the same controls anchored through source changes. |
| H3 | 14–26 strong shelf hierarchy, about three and a fraction posters per row, chevrons near actionable headings, bottom circles, content softened near upper edge. 29 shows stretched artwork with readable controls | 20 persistent Home header, sparse black space. 29.98, 31.46 and 32.94 show displaced or clipped lower controls and a separated shelf during pulls | Independent art overscan and reserved control area. Test vertical pull separately from owner-reported lateral smear. |
| P1 | 63.90–64.40 avatar brightens and expands into a translucent upper trailing menu, checkmark, two actions, inset divider. Background keeps changing through 68 | 64–66 avatar pressed, direct jump to Library Settings | Introduce real anchored menu. Map only real local actions. |
| P2 | 68.15–69 menu folds away and dark sheet rises. 71–77 header and close stay while groups scroll. 78–79 back to the same Home | 66–81 flat route with Back to library, profile editing, cache sizes, policy text and many versions in one list | Modal root with nested settings destinations, compact groups and persistent dismissal. |
| S1 | 84–93 quiet header without a second large Search heading. Horizontal recents with small portrait, Clear, rich labeled three-column genre art. 94–98 strip moves | 94–103 tall title and gap, field, several near-empty dark tiles, two bottom layers competing for attention | Tighten top rhythm, keep local-only recents, provide intentional genre fallback artwork. Empty history alone is valid. |
| S2 | 101 field floats over content, corner circles. 105–109 field rises, keyboard takes bottom, clear circle. 120–128 suggestions and compact poster rows with trailing actions | 112–121 typed query keeps large heading and a sparse poster grid. Clear is text | Use single field and suggestion/result rows. Android owns the keyboard. |
| D1 | 128.7–130 search recedes, detail scaffold, hero fades in, small top title, white primary and circular secondary, inline MORE, one fact strip then Related | 129.9–130.3 shared image over dim layout with keyboard still leaving. 162 and 166 tall gap, separate More about this title and large still preview before Related | Keep continuity on warm art. Compress hierarchy and coordinate IME dismissal. Do not copy the cold data delay. |
| D2 | 135–145 Related, service section, cast rail, About cards, Information, Languages, Accessibility, crisp pinned top title | 139 dense facts, unavailable values, 148 first shelf, initials and attribution, 160 large preview and trailer link | Substitute local actions, preserve source credits, show verified facts, reflow long tracks. |
| C1 | 148.15–148.55 full page enters from right. 150–155 rows with portrait or graduated monogram, name, role and hairline. 156–159 return | 148–156 roster in a partial bottom sheet with grabber and wide row gaps | Dedicated roster destination. Keep one-person context separate. |
| D3 | 161.7, 162.7, 165, 166.7, 167.7 rounded detail surface follows displacement exposing search underneath, sometimes returns fully open by 170 | 158–175 scrolling and pulls do not establish the same linked dismissal | Distinguish list overscroll from actual back gestures. Require cancellation and commit recordings. |
| N1 | 172–180 Home again, still art then motion. Expanded dock reads as a single transmitted surface over artwork | 175–end Home returns to same black panel | Reconcile route, owner, index, player and focus before starting a new preview. |

Many-subtitle expansion is an explicit owner requirement. The sampled Apple language page at 137–143 shows a short list. Do not describe the overflow sheet as measured. Likewise no evidence here establishes exact hold spring constants, a full Apple in-player HUD, online audio success or the stock iPhone safe area.

## Measured reference anchors

Use approximate positions in a 202 × 440 scaled rendition of A, tolerance about 2–3 sample pixels. Multiply x by W/202, compare vertical fraction to H/440 and then resolve real Android safe areas. Ratios are comparison guides. Use the layout rules in [04](04-MOTION.md) to implement.

| Frame | Observations in sample pixels |
|---|---|
| 63 | Avatar and sound centers about (185,29) and (154,29), diameter 23. Logo center y260, summary y285–298, CTA y310–336, indicator y350, hero bottom y366, heading baseline near y383. Expanded bar roughly x6–196, y400–434. |
| 65 | Menu x53–196, y18–118. Text starts x88. Row centers y36,65,100. Thin rule around y82. Check center x177. |
| 69 | Sheet starts y41 with corners about 19. Close center (185,58), first profile card x9–193, y94–141. Standard row pitch about 28. |
| 130 | Back adjacent to window buttons. Shift to leading safe position. Title mark centered y248, metadata y275, actions centered y302, synopsis starts y322, fact strip y352, Related heading y381. |
| 135,150 | Shelf x11, poster roughly 51 × 76, cast circle about 50. Roster circle about 36, row pitch 40–42, text starts x53. |
| 165,166.7 | Moving surface occupies ~94% then ~85% of width in separate gestures. Top corners visibly round. Underlying query stays placed. |

Decoded RGB median checks at original scale give a starting palette. A140 x320–436 y352–655 canvas **#19181B**, A69 x320–398 y582–624 rows **#262528**, A85 x92–316 y143–147 field **#434247**, A150 x56–72 y337–369 initials area **#474058**. Saturated blue sample near compact Search A140 ≈ **#2DA5EF** using 60 pixels with largest blue-minus-red inside x437–485 y1033–1081. B20 empty area and B10 inset sample black. These are compressed sRGB estimates affected by composition, not official color tokens. Test against the same backdrop before tuning.

[Continue to failure containment](02-RECOVERY.md)
