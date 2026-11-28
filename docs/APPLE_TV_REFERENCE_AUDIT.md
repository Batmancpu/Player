# Apple TV design reference audit for brrPlayer

**Reviewed 2026-11-22.** This is the working visual/interaction checklist for the next catalogue and player polish batch. It records public references and implementation decisions; it does not claim brrPlayer can reproduce Apple's proprietary renderer or assets. The product remains an original Android app, offline-first, with local title data and local artwork only.

## Sources reviewed

### Primary Apple sources

- [Apple TV app on iPhone: find shows, movies, and more](https://support.apple.com/pt-br/guide/iphone/iph1120cb3aa/ios) — current iPhone Home screenshot and tab navigation.
- [Start watching and control playback in Apple TV on iPhone](https://support.apple.com/en-eg/guide/iphone/iphaec9fc22f/ios) — featured content, continue-watching placement and playback entry points.
- [Navigate the Apple TV app](https://support.apple.com/guide/tvapp/navigate-the-apple-tv-app-atvb5e608b5e/1.0/web/1.0) — iPhone's Home, Apple TV, Store, Library and Search tabs.
- [Apple's TV redesign announcement](https://www.apple.com/newsroom/2025/06/apple-tv-brings-a-beautiful-redesign-and-enhanced-home-entertainment-experience/) — theatrical posters, Liquid Glass, content-first video controls, real-time optical appearance and profile/watchlist flows. This describes the 2025 tvOS 26 redesign; it is not evidence of every iOS 27 screen.
- [Human Interface Guidelines: Materials](https://developer.apple.com/design/human-interface-guidelines/materials), [Playing video](https://developer.apple.com/design/human-interface-guidelines/playing-video), [Focus and selection](https://developer.apple.com/design/human-interface-guidelines/focus-and-selection), [Color](https://developer.apple.com/design/human-interface-guidelines/color), [Layout](https://developer.apple.com/design/human-interface-guidelines/layout), and [Designing for iOS](https://developer.apple.com/design/human-interface-guidelines/designing-for-ios).
- [WWDC25: Meet Liquid Glass](https://developer.apple.com/videos/play/wwdc2025/219/) — the material's dynamics, optical lensing, adaptive response, interaction and motion principles.

### Current-version notes and community feedback

- iOS 27.3's new Apple TV clip collections were reported by [9to5Mac](https://9to5mac.com/2026/11/16/ios-27-3-brings-vertical-video-and-video-podcasts-to-apple-tv-app/). This is a separate short-form discovery mode, not a requirement for a local movie library. The [iOS 27 Remote app report](https://www.macrumors.com/2026/09/10/hidden-ios-27-features-iphone-apple-tv-remote-app/) describes an app launcher and a drag-down Top Shelf reveal; those are remote-control interactions, not brrPlayer navigation requirements.
- Reddit is treated as anecdotal usability evidence, not a representative survey or official design guidance. Relevant threads: [episode titles clipped in the iOS 27 TV app](https://www.reddit.com/r/iphone/comments/1wpdtnp/apple_tv_app_ui_went_from_bad_to_worse/), [Plex users object to large focus-driven shifts, unstable button widths, hidden controls and truncated subtitle names](https://www.reddit.com/r/PleX/comments/1woljhw/how_do_i_get_the_old_apple_tv_ui_back/), [reduced contrast with Liquid Glass](https://www.reddit.com/r/ios/comments/1qwj1uq/ios_26_and_liquid_glass/), and [a tvOS 26 owner reporting posters that fail to load in a large library](https://www.reddit.com/r/appletv/comments/1lc2x6j/apple_tv_app_on_tvos_26/).
- These discussions contain conflicting opinions. For example, some people like the poster-led redesign while others dislike glass controls or focus movement. We use recurring failure reports to create regressions to avoid; we do not copy Reddit preferences as universal truth.

## Observed design and behavior principles

### Catalogue and discovery

1. **Let the title artwork lead.** The Home screen opens with a large featured image/title treatment, followed by clearly named shelves and vertical movie/series posters. Posters carry more visual weight than decorative card borders.
2. **Show useful local content immediately.** brrPlayer's first screen prioritizes the selected folder's library, recent/resume items where reliable, Movies, and Shows. No service promos, ads, paid catalogues, live feeds, or invented recommendations.
3. **Make the collection browsable in more than one way.** Home shelves support quick scanning; Movies, Shows and Search provide direct catalogue access. Search and filtering must not hide the complete library behind a carousel.
4. **Cards open information before playback.** Tapping artwork opens an explicit details view with Play, year or episode count and the available local files. Play is a distinct action; tapping the card must not unexpectedly start a long video.
5. **Use poster and landscape art for their intended shape.** Portrait posters belong in shelves. The wide feature area uses explicitly named local backdrop/fanart/background art where available; don't crop a portrait poster into a false cinematic still when the user has no backdrop.
6. **Keep the no-artwork state designed.** A stable, restrained title-based gradient, readable title and small media-type cue are better than a broken image, random generic poster or spinning placeholder. The layout must not jump when artwork is missing or late.
7. **Avoid over-compression.** Titles, years, episode numbering, season labels and subtitle track names stay readable. Provide detail/expand access for long strings; don't let short poster shelves become a narrow column of clipped names.
8. **Don't promise false metadata.** Only display title/year/episode facts parsed locally or verified from local files. No online lookup is used; no external provider calls or metadata opt-in are part of brrPlayer.

### Navigation, layering and Glass

1. **Separate content from functional chrome.** Artwork, titles, lists and playback video remain crisp content. Bounded glass is limited to navigation and transient controls; avoid glass on every card, broad frosted panels and full-screen haze.
2. **Keep the dock a single floating control group.** Its silhouette should be compact, visibly above Android system navigation, labelled and easy to tap. Library content can pass under/behind it and scroll clear of it. Do not stack multiple blurred layers.
3. **Use clear selected and unselected states.** Selection movement is immediate and legible; icons and labels stay aligned; controls do not change width as focus/selection moves. Scroll-collapse responds to actual scroll direction and restores on reverse scroll without losing selection or navigation state.
4. **Glass is an optical interaction layer, not blur alone.** The Apple reference combines translucency with edge definition, light/lensing, adaptive contrast and responsive movement. The brrMusic renderer is the licensed/source-backed reference implementation for brrPlayer's dock; do not describe it as Apple's engine or claim identical optics.
5. **Adapt to what is behind the material.** Preserve label contrast over bright or busy artwork. Use tint/scrim/edge/shadow and an opaque fallback when needed; keep a persistent setting and respect system reduced motion/transparency where possible.
6. **Animate for continuity, not spectacle.** The selected pill follows a touch with a damped spring and restrained stretch; dock collapse/expand is tied to scroll and uses the existing brrMusic behavior. Avoid aggressive full-screen parallax, large item growth, repeated blur captures or motions that shift the whole catalogue.
7. **Player chrome stays subordinate to the video.** Controls appear as bounded overlays, remain stable in size, and retreat when idle. Captions never move, crop or scale with the video surface. Keep transport readable over light and dark frames.

### Motion and interaction checklist

- Touch down gives immediate press feedback; release settles without a long overshoot. Selected-state transitions remain spatially connected to the item that changed.
- Scrolling shelves is independent and horizontal; vertical screen scroll collapses the dock only after a meaningful gesture. Reversing direction restores it. No surprise page jumps or autoplay.
- Details enter from the selected title with a stable sheet/page transition. Dismissal restores the same scroll position and selected tab.
- Player controls reveal on tap; scrub previews/seek do not steal responsiveness from playback. Seeking uses one continuous value and commits appropriately; repeated track/seek actions don't rebuild the player.
- Subtitle menus and detail sheets open near their source action, have a clear dismissal path, and keep primary controls visible with the keyboard, larger text and compact display sizes.
- Reduced-motion mode removes spring overshoot and large movement while preserving selection, pressed feedback and function.
- Avoid big focus zoom/parallax on touch devices. tvOS's remote focus expansion is platform-specific; on a phone use subtle press/selection feedback and stable geometry.

### Accessibility and reliability rules informed by reported failures

- Test long movie/episode names, long subtitle filenames, large text and compact screens. Never make the only way to identify a title opening a separate description because the row clipped it.
- Keep button widths stable and labels clear when selected. Keep selected tab state exposed to TalkBack, and maintain at least 48dp tap targets.
- Support high contrast, opaque Glass fallback, TalkBack, keyboard/focus navigation and reduced motion. Contrast remains a first-class requirement; transparency is optional decoration.
- Use lazy loading and bounded caches. If local artwork is unreadable or absent, show a deterministic placeholder and continue browsing. A failed poster cannot block the title list or playback.
- Keep details/episode identity directly reachable, not hidden in autoplay or a deep secondary sheet. Keep subtitles independently selectable and their full labels available in details.
- Verify artwork cards do not inherit another title's image when several movies/shows share a directory. Use exact normalized local names and conservative sidecar rules only.
- No image, title, path, SAF URI or media content leaves the phone. The design must remain complete with airplane mode on.

## brrPlayer implementation mapping for the next visual batch

| Reference observation | brrPlayer work | Acceptance evidence |
|---|---|---|
| iPhone Apple TV screen pairs a feature with poster shelves and clear tabs | Keep the local hero + Movies/Shows shelves; make hero imagery landscape-aware; preserve visible search/type destinations | Android screenshot assertions on synthetic folder with landscape backdrop, portrait poster and no-art fallback; TalkBack labels |
| Glass is a distinct functional layer | Keep Glass on the existing brrMusic dock/transport only; artwork stays sharp; solid fallback remains | glass on/off screenshots, no internet/network manifest, bounds and semantics test |
| Content stays central during playback | Keep transport compact and transient; subtitles are outside video scaling | player synthetic screenshot and zoom/fit subtitle-bound regression |
| Reddit reports clipping, shifting controls and missing posters | Test long titles/subtitle names, stable buttons, deterministic loading and local cache misses; no large touch-focus zoom | long-string accessibility tests; artwork missing/invalid/shared-folder matcher tests |
| Android target must remain performant | Keep source-backed capture bounded to dock/control geometry, avoid per-poster blur and per-frame heavy work | CI correctness plus later real CPH2531 Macrobenchmark/Perfetto; never claim 60/120 Hz from emulator screenshots |

## Scope limits

This audit is a source-grounded design plan, not a claim that the current APK already matches it. Reddit examples are anecdotal and may refer to different app builds. Apple's screenshots and videos are research references only: brrPlayer must use its own identity, typography, icons, assets and Compose implementation. The actual OPPO appearance, frame pacing, battery and thermal response remain unmeasured until a real CPH2531 test.
