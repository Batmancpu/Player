# brrPlayer reference projects and implementation plan

**Research reviewed 2026-11-28.** GitHub availability is not permission to copy source or assets. Verify exact revisions and transitive licenses before adoption. This project is GPL-3.0 because the user explicitly authorized use of the brrMusic Glass integration; retain all individual third-party notices.

## Product definition

An offline, single-folder Android movie and episodic-video library with reliable local playback, readable details, selectable audio/captions, an Apple TV-inspired cinematic catalogue, and restrained brrMusic-derived Liquid Glass on controls.

## Fixed boundaries

- One user-selected local SAF tree, persisted read-only grant, all document access within its descendants.
- No network permission, metadata service, remote poster lookup, provider credential, server, telemetry, ads, cloud sync or analytics. The user rejected online metadata because it may disclose viewing interest, mislead, or create fees.
- Artwork comes from user-provided local sidecars or safe local sources. Never modify originals.
- Backup disabled; no broad storage access.
- Preserve the new brrPlayer identity, applicationId com.mangoloads.player, release signer, and strictly increasing versionCode. This is separate from legacy com.batmancpu.player and cannot update it in place.
- Translate Apple’s broad design principles into original UI. Do not use Apple logos, icons, screenshots, posters, fonts or proprietary implementation.
- Automated CI may run on each change; create one installable APK after an integrated substantial batch, not per minor fix. Device performance claims need actual Reno10 evidence.

## Reference-project evaluation

| Project | Strength | License / caveat | Decision |
|---|---|---|---|
| [Batmancpu/brrMusic](https://github.com/Batmancpu/brrMusic) | User’s Glass renderer, selected pill and collapsing dock | GPL-3.0 integration; included Apache-2.0 backdrop/tab base and MIT motion port have separate notices. Pinned provenance and packaged notices are in THIRD_PARTY_NOTICES.md. | Already adapted only for brrPlayer navigation/bounded controls. No music screens or service clients. |
| [AndroidX Media3](https://github.com/androidx/media) | Native playback, tracks, subtitle config, lifecycle, hardware decoder path | Apache-2.0; device codecs determine actual support. | Keep as primary engine; it fits Compose and SAF and avoids unnecessary engine replacement. |
| [VLC Android / LibVLC](https://github.com/videolan/vlc-android) | Broad format/codec compatibility and mature subtitle behavior | VLC app is GPL-2.0-or-later and Android dependencies make it effectively GPL-3.0; LibVLC is LGPL-2.1. Native multi-ABI binaries affect size, provenance, battery, heat and release complexity. | Do not replace Media3 based on “plays everything” claims. Consider only after a reproducible format fails, then compare exact test corpus, size, first frame, seek, captions, SAF, battery and thermal behavior. Never promise every format. |
| [Next Player](https://github.com/anilbeesetti/nextplayer) and [NextLib](https://github.com/anilbeesetti/nextlib) | Local video player, Compose patterns, Media3 extensions, subtitle and format edge cases | GPL-3.0-only; each module and dependency still needs review. | Behavior/test reference, not a blind code merge. |
| [Coil](https://github.com/coil-kt/coil) | Compose image loading, downsampling, request cancellation and bounded caches | Apache-2.0. | Keep for local content URIs/cache. Ensure no network fetcher or INTERNET permission. |
| [Findroid](https://github.com/jarnedemeulemeester/findroid) and [Jellyfin Android](https://github.com/jellyfin/jellyfin-android) | Server-backed catalogue, detail and playback flows | GPL family; server/authenticated architecture. | Use UI flows as reference only. Their server poster/metadata requests violate brrPlayer’s single-folder offline design. |
| [Apple TV app reference](https://support.apple.com/en-ph/guide/iphone/iph1120cb3aa/ios), [Apple HIG Materials](https://developer.apple.com/design/human-interface-guidelines/materials) | Content-first hero/shelves, functional floating controls, contrast/accessibility principles | Research only; Apple assets/implementation are not reusable. | Translate principles into original Compose. Reddit issues are regression clues, not representative requirements. |

### Poster-source decision

Jellyfin/Findroid have recognizable posters because they identify the library through an account/server. That adds architecture and data flow outside this product’s privacy boundary. TMDB also requires credentials and sends request data. Therefore posters/backdrops come only from safe local sidecar art, lazy frame extraction from an authorized local video into a bounded private cache, or the designed fallback. The online-provider decision is closed under D-039; do not reopen or silently enable any external source.

## Existing work to preserve

- Offline catalogue, parser, one-tree SAF access and persisted local index.
- Media3 playback, resume checkpoint, audio/subtitle selection and local sidecar support.
- Bounded brrMusic-derived Glass dock/player controls with solid and reduced-motion fallbacks.
- Local artwork resolver with ancestry checks, bounded sibling listing and separate poster/backdrop matching.
- GPL-3.0 and packaged third-party notices.

Before edits, compare the correct brrPlayer source tree with live GitHub main and preserve remote-only changes.

## Five implementation batches and exit evidence

### 1 — Secure library and artwork correctness
Finish grant recovery/re-pick/revoke behavior; prove folder switch isolates index/cache/resume; ensure cancellations never publish partial results; bound deep/wide trees and surface provider errors. Test ambiguous movies/shows, mixed folders, unusual names/extensions, unreadable art, and portrait-versus-backdrop. Never invent provider facts.
**Exit:** JVM + Android SAF tests, privacy manifest checks, Room schema, synthetic local-poster/backdrop/no-art screenshots.

### 2 — Complete catalogue and navigation
Home: deterministic local feature, wide local art only, a resume/recent shelf only when checkpoint identity is safely enumerated, then Movies and Shows. Keep search and complete grids reachable. Details contain local parsed facts and playable files/episodes. Preserve dock behavior; test collapse/reverse-scroll, selected state, TalkBack, system insets, large text and contrast. No promo rails, autoplay or fake recommendations.
**Exit:** compact/large-text and long-name screenshots/tests; tab semantics; details return to same scroll position; Glass on/off and no-art tests.

### 3 — Player overlay and captions
Complete Media3 overlay: tap reveal/idle hide, play/pause, seek/time, ±10s, next/previous only with valid playlist context, audio and subtitle menus including Off/Auto, resize/fullscreen. Keep menus anchored/dismissible. Caption placement, size and delay stay outside the zoomable video surface. Glass only on compact controls/sheets. Cover rotation, lifecycle, audio focus, decoder errors, missing files, rapid seeks, scrubbing, process death, large text, TalkBack and reduced motion. Retain Media3 unless a measured compatibility gap justifies LibVLC.
**Exit:** synthetic local tests for frame/start, pause/seek/resume, SRT/VTT/ASS, tracks, independent caption scaling, hide/show, orientation/lifecycle. No codec completeness claim.

### 4 — Original premium visual/motion finish
Dark cinematic canvas, restrained wide hero, poster-led local shelves, stable geometry, short connected spring transitions, meaningful scroll-driven dock collapse, details connected to selected title, glass contrast through tint/edge/shadow. No blur behind every card or video. Test empty/single/large library, missing/corrupt art, long names, bright/dark frames, reduced transparency/motion. At least 48dp interactive targets and semantic labels.
**Exit:** inspect synthetic CI screenshots and semantics; no overlap with system bars, no clipped primary actions. Reno10 appearance remains pending device testing.

### 5 — Efficiency and one integrated release
Audit network reachability, permissions, backup, SAF boundaries, notices, logs and source writes. On the CPH2531 use release-like Macrobenchmark/Perfetto for scroll, dock motion, seeking, playback and Glass on/off; report frame-time distributions, memory, thermal/battery and APK size. Optimize measured hotspots only: repeated backdrop capture, excessive recomposition, eager directory listings, unbounded cache, decoder recreation, frequent persistence. Full CI, inspect artifacts, verify package/signer/version/hash/privacy; publish one higher-version signed APK and provide a brief test checklist.
**Exit:** CI + signer continuity + manifest privacy. Performance claims only after real traces; phone acceptance remains the user’s report.

## Current state and next action

Main is `975c831`. CI #310 (`46206128266`) fully passed Android 15 instrumentation 37/37, JVM/unit verification, CI-only app/Macrobenchmark assembly, exact Room v1–v5 schemas and offline/privacy gates. The H-060 repair replaces unsupported `UiObject2.bounds` with the official `getVisibleBounds()` API and has a source regression contract. H-060 now covers cold/warm startup, Glass-on/off library scroll and video-seek journeys with frame timing and peak process memory. CI compiles but does not run timings; no candidate APK was requested. Static checks pass 38 Python tests, 22 app XML parses and `git diff --check`. Continue the product/accessibility and offline SAF edge-case review, implement the next focused correction, then finish privacy/security/license/size/efficiency review before one integrated signed APK. The CPH2531 appearance, frame times, thermal/battery behavior and user acceptance remain unverified. The local next task enables AGP 9.3.1 R8/resource shrinking; compare the release-like benchmark APK size to the published 31,803,685-byte baseline, without treating that proxy as an exact signed APK measurement.
## Sources

- [AndroidX Media3](https://github.com/androidx/media)
- [VLC Android license and LibVLC notes](https://github.com/videolan/vlc-android/blob/master/README.md)
- [Next Player](https://github.com/anilbeesetti/nextplayer) and [NextLib](https://github.com/anilbeesetti/nextlib)
- [Coil](https://github.com/coil-kt/coil)
- [Findroid](https://github.com/jarnedemeulemeester/findroid) and [Jellyfin Android](https://github.com/jellyfin/jellyfin-android)
- [brrMusic](https://github.com/Batmancpu/brrMusic) and [local third-party notices](../THIRD_PARTY_NOTICES.md)
- [Apple TV iPhone guide](https://support.apple.com/en-ph/guide/iphone/iph1120cb3aa/ios), [Apple HIG Materials](https://developer.apple.com/design/human-interface-guidelines/materials), [WWDC Liquid Glass](https://developer.apple.com/videos/play/wwdc2025/219/)
- [Android Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview), [FrameTimingMetric](https://developer.android.com/reference/androidx/benchmark/macro/FrameTimingMetric), [AndroidX Benchmark release notes](https://developer.android.com/jetpack/androidx/releases/benchmark)

