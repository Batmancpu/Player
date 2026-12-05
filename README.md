# brrPlayer

<p align="center">
  <img src="app/src/main/res/drawable-nodpi/brrplayer_brand_mark.webp" width="144" height="144" alt="brrPlayer amber glass clapperboard app icon">
</p>



<p align="center">
  <img src="docs/images/brrplayer-visual-concept.webp" alt="Original concept art for brrPlayer: luminous blue film frames and a translucent control floating above a dark cinematic surface" width="100%">
</p>

<p align="center"><strong>Your films. Your space.</strong><br>A private, local-first Android movie and television library with an integrated player.</p>

<p align="center">
  <a href="https://github.com/Batmancpu/Player/actions/workflows/ci.yml"><img alt="Android CI" src="https://github.com/Batmancpu/Player/actions/workflows/ci.yml/badge.svg?branch=main"></a>
  <img alt="Android 10 and newer" src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Local first" src="https://img.shields.io/badge/library-local--first-3978FF">
  <img alt="GPL-3.0 license" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

<p align="center"><sub>The banner is original generated concept art, not an app screenshot. It is a visual direction, not a claim that every illustrated finish is already implemented.</sub></p>

## A considered home for your collection

brrPlayer turns one folder you select into a searchable movie and TV library. Titles, posters and playback stay attached to the files you already have. Browse offline, then play a local video without sending it to a server.

- **One folder, by choice.** Android’s Storage Access Framework gives read-only access to the selected folder and its descendants. There is no all-files permission.
- **Automatic artwork and details.** After loading or scanning your library, brrPlayer uses parsed movie and show names to look up Cinemeta matches. Use **Find artwork and details** to correct a match. Open a title to see a local video preview when the device can decode one. Browsing and playback work offline.
- **A library you can curate safely.** Hide movies or shows from brrPlayer and restore them later from Manage; original videos, subtitles and resume positions remain untouched.
- **A player built into the library.** Media3 plays local documents, offers audio and subtitle track selection, and keeps sidecar captions independent from video zoom.
- **A distinct glass direction.** The intended interface pairs cinematic media shelves with restrained, interactive Liquid Glass controls. The music app is consulted only for its glass engine and dock-collapse motion; its music interface is not being reused.

## Privacy is part of the design

- Video and subtitle files are never uploaded, changed, moved or deleted.
- The library reads only inside the single folder you selected.
- App backup is disabled; there is no account, cloud library, advertising, telemetry or media server.
- Automatic lookup sends the parsed title and media type to Cinemeta. Matched artwork loads from MetaHub.

See [storage and privacy rules](docs/UPSTREAM_AND_PRIVACY.md) and [architecture](docs/ARCHITECTURE.md).

## Identity migration and release status

The requested identity is **brrPlayer**, package `com.mangoloads.player`. The older signed Player app used `com.batmancpu.player`; Android treats these as separate apps. A brrPlayer release therefore installs alongside the legacy app and cannot automatically inherit its saved folder grant or library database. The existing release signing certificate is preserved.

The first signed brrPlayer identity APK was v0.1.262. The latest signed build is v0.1.409, versionCode 409. CI #409 passed 61 Android 15 tests, optimized launch, JVM and Python checks, Room v1–v6 verification, and the release packaging and signing checks. [GitHub Releases](https://github.com/Batmancpu/Player/releases/latest)

The signed `arm64-v8a` v0.1.409 APK is 21,001,405 bytes. Its SHA-256 is `28bbb8eab2370019bf52994651ce836dd5d5cb1352143eb99f855b93d886846f`. It targets 64-bit ARM phones, including the OPPO Reno10 5G. [Signed APK](https://github.com/Batmancpu/Player/releases/download/v0.1.409/brrPlayer-release-409.apk)

The user reported that v0.1.79 found four local videos, displayed their names and years, retained the library after an airplane-mode restart and switched folders correctly. Later catalogue, Media3 playback and caption work has emulator/CI coverage; it still needs real-device checks on the OPPO Reno10 5G. No FPS, heat or battery target is claimed without measurements on that handset.

## Development APKs

Run [Fast ARM64 device APK](https://github.com/Batmancpu/Player/actions/workflows/device-apk.yml) with **Sign the separate development app for phone installation** enabled for a phone-test build. The signed artifact installs as **brrPlayer Dev** alongside the production release. [Android CI](https://github.com/Batmancpu/Player/actions/workflows/ci.yml) runs the full verification suite and handles production signing when explicitly requested. See [build timings and cache details](docs/CI_BUILD_PERFORMANCE.md).

## Project checkpoints

Work is grouped into five substantial engineering batches. Signed production releases are published after an integrated batch passes its checks. The six-phase roadmap and physical OPPO acceptance continue.

1. **Identity foundation** — brrPlayer name and package migration, original launcher mark, concept-art README and corrected installation expectations.
2. **Library and playback** — remaining folder recovery, scan cancellation and bounds, local playback, captions and persistence edge cases.
3. **Glass and catalogue experience** — use only the inspected music app’s licensed Glass engine and collapse motion; adapt them to an original film and series interface with accessible opaque/reduced-motion fallbacks. v0.1.354 includes the dock; actual OPPO visual acceptance is pending.
4. **Integrated release readiness** — regression coverage, licensing/privacy/permissions audit, size and efficiency review, signer continuity, and one final signed APK after batches 1–4 are integrated.
5. **Measured polish and acceptance** — use the final APK for actual Reno10 frame timing, memory, thermal and battery investigation; tune only from recorded evidence and report the user's phone-test results without inventing acceptance.

Implementation continues between checkpoints. A phone acceptance report is still needed for final phase acceptance, and it will not be invented from emulator results.

## Project records

- [Current handoff](docs/WORK_HANDOFF.md)
- [Product roadmap](docs/ROADMAP.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Design and device-performance requirements](docs/DESIGN_SYSTEM_AND_PERFORMANCE.md)
- [Apple TV visual and interaction reference audit](docs/APPLE_TV_REFERENCE_AUDIT.md)
- [Storage, network and privacy rules](docs/UPSTREAM_AND_PRIVACY.md)
- [Glass engine review](docs/GLASS_ENGINE_REVIEW.md)
- [Phone-test checklist](docs/PHASE1_PHONE_TEST.md)
- [Development log](DEVELOPMENT_LOG.md)
- [Known issues and fixes](ISSUES_AND_FIXES.md)
- [Third-party notices](THIRD_PARTY_NOTICES.md)
- [AI-agent operating rules](AGENTS.md)

## Design references

- [Apple Human Interface Guidelines — Materials](https://developer.apple.com/design/human-interface-guidelines/materials)
- [Apple TV iPhone interaction reference](https://support.apple.com/guide/iphone/iph1120cb3aa/ios)
- [brrMusic](https://github.com/Batmancpu/brrMusic) — source for the adapted Liquid Glass renderer integration and collapsing dock only; GPL-3.0 notices are retained. Its music screens are not reused.
- brrrBoard is consulted only for broad launcher-icon identity inspiration; no keyboard-app code or artwork is included.
- [brrrBoard](https://github.com/Batmancpu/brrrBoard) — icon-design inspiration only; no keyboard UI, artwork or code is included.

The amber glass launcher mark and banner are original generated assets. The launcher mark also appears on startup; simplified editable vector alternatives and archived artwork are documented in [brand assets](docs/branding/README.md). No Apple logo, SF Symbols artwork, Apple font or recognizable film poster is bundled.
