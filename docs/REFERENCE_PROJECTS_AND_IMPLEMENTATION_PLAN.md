# brrPlayer reference projects and implementation plan

## December 4 playback engine review

LibVLC is the strongest general-purpose open-source candidate for a local-format fallback behind brrPlayer's own UI. VideoLAN explicitly supports embedding the Android library and keeping the app's own view and controls. The VLC Android app and the LibVLC engine have separate license terms. The stable LibVLC 3.7.8 all-ABI AAR is 92,582,960 bytes on Maven Central, which describes the dependency archive size rather than the arm64 APK impact. The listed 4.0.0 line is early access.

Media3 with the pinned NextLib source build is the preferred shipping engine for this app's current feature set. It already connects to the app's SAF validation, hardware-first decoding, native caption timing and track UI. mpv-android demonstrates libmpv on Android, but porting surface, lifecycle and SAF integration would require a separate comparison and license review. If actual playback failures justify a LibVLC prototype, bind it to the same SAF boundary and measure first frame, seek latency, SRT and ASS timing, track changes, peak memory, APK size and Reno10 thermal behavior.

- [VideoLAN LibVLC Android guide](https://github.com/videolan/vlc-android#libvlc)
- [LibVLC 3.7.8 on Maven Central](https://central.sonatype.com/artifact/org.videolan.android/libvlc-all/3.7.8)
- [mpv-android](https://github.com/mpv-android/mpv-android)
- [Media3 supported formats](https://developer.android.com/media/media3/exoplayer/supported-formats)

**Research reviewed 2026-11-29.** GitHub availability is not permission to copy source or assets. Verify exact revisions and transitive licenses before adoption. This project is GPL-3.0 because the user explicitly authorized use of the brrMusic Glass integration; retain all individual third-party notices.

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
| [AndroidX Media3](https://github.com/androidx/media) | Native playback, tracks, subtitle config, lifecycle, hardware decoder path | Device codecs determine actual support. | Keep as primary player/UI and the SAF-only `ContentDataSource` path. |
| [VLC Android / LibVLC](https://github.com/videolan/vlc-android) | Broad format/codec compatibility and mature subtitle behavior | VLC app is GPL-2.0-or-later and Android dependencies make it effectively GPL-3.0; LibVLC is LGPL-2.1. Native multi-ABI binaries affect size, provenance, battery, heat and release complexity. | Do not replace Media3 based on “plays everything” claims. Consider only after a reproducible format fails, then compare exact test corpus, size, first frame, seek, captions, SAF, battery and thermal behavior. Never promise every format. |
| [Next Player](https://github.com/anilbeesetti/nextplayer) and [NextLib](https://github.com/anilbeesetti/nextlib/tree/v1.11.1-0.19.0) | Media3-integrated FFmpeg/dav1d fallback and native styled/bitmap subtitle rendering | GPL-3.0-only; the upstream build includes four native ABIs; software decode can increase package size, CPU, battery and heat. The prebuilt tag AAR enables network protocols and pins FFmpeg 9.0.1. | Build only pinned NextLib `media3ext` source v1.11.1-0.19.0 as renderer/extractor support; a generated source copy uses FFmpeg 9.0.3 with network disabled and local file/pipe protocols only. The local explicit decoder set includes Xvid/DivX-family MPEG-4, WMV/VC-1, MJPEG and other common older files; Android CI #335 verified Xvid AVI first-frame decode. Keep Media3 controls/SAF/lifecycle; copy no Next Player app screens/code. The planned single APK is arm64-only; profiling build retains arm64+x86_64. CI now inspects actual ZIP ABI contents and size. Keep checking decoder transition, subtitle rendering, merged permissions, notices, exact release size and target-device CPU/thermal behavior. |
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
**Exit:** synthetic local tests for frame/start, pause/seek/resume, SRT and native ASS/bitmap paths, tracks, independent caption viewport, decoder fallback/retry, hide/show, orientation/lifecycle. Verify OSS notices and package footprint. No codec completeness claim.

### 4 — Original premium visual/motion finish
Dark cinematic canvas, restrained wide hero, poster-led local shelves, stable geometry, short connected spring transitions, meaningful scroll-driven dock collapse, details connected to selected title, glass contrast through tint/edge/shadow. No blur behind every card or video. Test empty/single/large library, missing/corrupt art, long names, bright/dark frames, reduced transparency/motion. At least 48dp interactive targets and semantic labels.
**Exit:** inspect synthetic CI screenshots and semantics; no overlap with system bars, no clipped primary actions. Reno10 appearance remains pending device testing.

### 5 — Efficiency and one integrated release
Audit network reachability, permissions, backup, SAF boundaries, notices, logs and source writes. On the CPH2531 use release-like Macrobenchmark/Perfetto for scroll, dock motion, seeking, playback and Glass on/off; report frame-time distributions, memory, thermal/battery and APK size. Optimize measured hotspots only: repeated backdrop capture, excessive recomposition, eager directory listings, unbounded cache, decoder recreation, frequent persistence. Full CI, inspect artifacts, verify package/signer/version/hash/privacy; publish one higher-version signed APK and provide a brief test checklist.
**Exit:** CI + signer continuity + manifest privacy. Performance claims only after real traces; phone acceptance remains the user’s report.

## Current state and next action

CI #325 (`46225675237`, source `b40bcd6`) passed native and production Kotlin compilation but failed Android-test compilation because the decoder-switch test omitted the `MediaItem` import. Commit `70a7f11` fixes it and adds a regression; Python 54/54 and static checks pass. CI #326 is running; instrumentation, optimized launch, Room, privacy, notices and size remain pending. Latest signed APK is v0.1.272. Next: inspect full CI/screenshots and repair failures, then continue final integration and privacy/license/size/efficiency review. No OPPO performance or acceptance evidence.
## Sources

- [AndroidX Media3](https://github.com/androidx/media)
- [VLC Android license and LibVLC notes](https://github.com/videolan/vlc-android/blob/master/README.md)
- [Next Player](https://github.com/anilbeesetti/nextplayer) and [NextLib](https://github.com/anilbeesetti/nextlib)
- [Coil](https://github.com/coil-kt/coil)
- [Findroid](https://github.com/jarnedemeulemeester/findroid) and [Jellyfin Android](https://github.com/jellyfin/jellyfin-android)
- [brrMusic](https://github.com/Batmancpu/brrMusic) and [local third-party notices](../THIRD_PARTY_NOTICES.md)
- [Apple TV iPhone guide](https://support.apple.com/en-ph/guide/iphone/iph1120cb3aa/ios), [Apple HIG Materials](https://developer.apple.com/design/human-interface-guidelines/materials), [WWDC Liquid Glass](https://developer.apple.com/videos/play/wwdc2025/219/)
- [Android Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview), [FrameTimingMetric](https://developer.android.com/reference/androidx/benchmark/macro/FrameTimingMetric), [AndroidX Benchmark release notes](https://developer.android.com/jetpack/androidx/releases/benchmark)

