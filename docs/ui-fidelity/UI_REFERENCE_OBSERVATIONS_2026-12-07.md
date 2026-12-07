# Direct recording observations — 2026-12-07

This note records only the four original recordings available in this Work session. The other Apple reference file (`ScreenRecording_12-07-2026 13-39-20_1.mp4`) and historical brrPlayer file (`9181608851565208147.mp4`) were not uploaded. The source recordings remain private and are not copied into the repository.

## Apple reference — dock gesture

**File:** `ScreenRecording_12-07-2026 12-26-03_1.mov`  
**Container/video:** 13.315 s, 378×754, nominal 60 fps (`r_frame_rate=60/1`, average 56.78 fps). Samples were extracted at 1 fps for broad state coverage and 4 fps from 0–13 s for the dock interaction. The visible Apple window border/traffic lights are excluded from product comparison.

- 00:00–00:01.5: resting bottom capsule over poster artwork. The base bar remains dark and legible; selected Home is cyan and visibly magnified inside a small rounded lens. Neighbor glyphs stay neutral.
- 00:01.75–00:02.5: the Home contact engages and the lens becomes much larger, taller, clearer and more illuminated before a long horizontal travel. The underlying poster and part of the dock are visibly enlarged/curved within the material; edge reflection and chromatic fringe remain separate from the cyan icon/label.
- 00:02.75–00:03.5: the moving lens overlaps Home and Apple TV. Cyan tint crosses the icon and label under the lens while the committed Home glyph remains white outside it. This is a transient visual preview, not simultaneous committed selection.
- 00:04–00:07.75: the lens returns to the selected Home area and settles; the long base bar and every label remain in their original alignment. Contact/edge color appears only where the moving material passes.
- 00:08–00:09: the lens again travels across the center tabs; the underlying bar edge and art bend inside the oval/capsule. The search control remains at the far right.
- 00:11.75–00:13: the wide dock is shown at rest over changing category artwork. The optical effect is content-dependent; it is not a fixed stripe or opaque overlay.

## Apple reference — Home/content movement

**File:** `ScreenRecording_12-07-2026 12-36-09_1.mp4`  
**Container/video:** 7.0 s, 512×1036, 30 fps. Samples were extracted at 1 fps and 4 fps across the full clip. Exclude the window frame and traffic-light buttons; compare the application viewport only.

- The Home title, mute control and circular `LN` avatar appear fixed at the top while hero and shelf content changes beneath them. The mute/account controls are reference-only; do not invent corresponding streaming/account features in brrPlayer.
- 00:00–00:03.25 shows the expanded five-destination bar at the lower edge. The top header remains legible over a dark, content-dependent fade.
- 00:03.5–00:05.5 shows the wide center bar receding while Home and Search remain as separate edge controls. By 00:05.75–00:06.75 the expanded dock is visible again. The available clip suggests collapse/rejoin coupled to vertical content movement; verify the exact direction/idle trigger before changing behavior. Record this as G28 and compare the intermediate geometry, not only the endpoints.
- Several frames around 00:05.25–00:06 show a black/blank hero region. This is treated as reference loading/network behavior, not a target; brrPlayer should retain cached artwork or a stable local fallback.

## Historical brrPlayer comparisons

**`8741724766055549546.mp4`:** 5.1 s, 512×1140, 30 fps. Four-fps frame samples show Home with local `Aashiqui 2` artwork, a Continue Watching card and Movies shelf. The header and dock remain visible while the page changes vertical position; in motion the lower dock contracts to Home/Search endpoints, then returns to the four-tab bar. This supports checking the same motion path against G28 but does not establish latest-source behavior.

**`7851671217218722673.mp4`:** 17.713 s, 512×1140, 30 fps. Four-fps samples were taken from the visible dock band. The capture has large black gutters, only a narrow content band, and an older magenta/red selection treatment. It is not a valid full-viewport geometry/color target. Treat it only as historical gesture evidence; do not copy its tint or infer the latest APK from it.

## Newly surfaced check and limits

G28 captures the center-dock-to-edge-controls transformation observed in both an Apple reference and the older local-app footage. Production source already contains an animated dock/edge-control bridge in `CinemaDock`; source presence does not prove timing, proportions or interruption behavior. Instrumented screenshot and Reno10 frame comparisons are still required. No exact cross-device pixel dimensions are inferred from the iPad-window capture. The two unavailable originals remain an evidence gap.
