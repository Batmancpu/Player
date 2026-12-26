# Third-party notices

The cinema detail header fade and rise adapt brrMusic’s CoverTransition.kt and DetailScreen.kt, and season controls follow ReplayPeriodDropdown.kt. The reference is [brrMusic 20be225](https://github.com/Batmancpu/brrMusic/tree/20be225bed5f188312915fe7a1449d3312e8b338) under GPL-3.0.

This file records code and assets shipped with brrPlayer. Each imported component retains its upstream license, copyright, and modification notes. The repository is distributed under GPL-3.0 because the integrated brrMusic Glass glue and collapse motion are GPL-3.0; see `LICENSE` and the packaged `app/src/main/assets/licenses/GPL-3.0.txt`.

## brrMusic Glass integration and collapsing dock
- Artwork pull and spring derive from the GPL-3.0 brrMusic port of [Convx IosOverscroll](https://github.com/cosmictaserdev-creator/Convx). Player adapts the vertical overscroll to zoom cinema artwork.
- Source application: https://github.com/Batmancpu/brrMusic
- Pinned source commit reviewed: `654aecdb7b2777363db3585d1f59f3952aabb603`; the library-dock settle additionally adapts the documented `LiquidBounds` spring constants from `869add8bb411b605ddbe9c0a41460cae0b4b5689` without importing the music UI.
- License: GPL-3.0. Adapted Glass integration, floating dock collapse/expand behavior, and selection-pill interaction are used as an Android movie-library navigation control.
- Scope: engine and generic navigation/collapse behavior only. No music-library screens, songs, mini-player, playback UI, or music branding were copied. Keyboard-app reference is limited to broad icon identity inspiration; no keyboard code/assets are included.
- Original reusable floating tab bar: `elyesmansour/compose-floating-tab-bar` v1.0.1, Apache-2.0; its upstream notice is retained in the source header. brrMusic's inline/expanded animation modifications are GPL-3.0.
- Selected pill motion port: `liquid_glass_easy` 4.3.4, MIT, Copyright (c) 2025 Ahmed Gamil. Notice packaged as `app/src/main/assets/licenses/MIT_LIQUID_GLASS_EASY.txt`.

## Backdrop renderer
- Project: https://github.com/Kyant0/backdrop
- Version: 2.0.0 (`io.github.kyant0:backdrop`)
- Copyright 2025 Kyant0; Apache License 2.0.
- Vendored Android Kotlin renderer in `app/src/main/java/com/mangoloads/player/ui/glass/backdrop/`. Per-file attribution is retained. Local changes: package rename, Android-only source consolidation, bounded resolution scaling, and one-pass recording/composition. Full Apache text is packaged as `APACHE_2_0.txt`.

## Other bundled components
- AndroidX/Jetpack, Kotlin/kotlinx.coroutines and Media3 1.11.1: Apache-2.0; full text in `APACHE_2_0.txt`.
- NextLib `media3ext` v1.11.1-0.19.0, upstream tag commit `539411ccb4740251252a2cc8896c6579d0c43c3d`: GPL-3.0-only ([source](https://github.com/anilbeesetti/nextlib/tree/v1.11.1-0.19.0)). brrPlayer builds the pinned `media3ext` source module and does not include Next Player screens, branding, or UI. It supplies Media3 FFmpeg/dav1d decoder extensions, native ASS/SSA and supported embedded bitmap subtitles, and renderer-level subtitle timing. The pinned upstream setup script is patched through Gradle in a generated copy: FFmpeg 9.0.1→9.0.3, all network protocols disabled, only `file` and `pipe` re-enabled, unused mbedTLS download/build removed, and `video/mp4v-es` mapped to its bundled `mpeg4` decoder. The upstream submodule remains pristine. Remaining native sources: dav1d 1.5.4, libass 0.17.5, FreeType 2.14.1, FriBidi 1.0.16, HarfBuzz 14.4.0, Fontconfig 2.16.0, Expat 2.8.4 and libunibreak 7.0. The source build copies seven libass/font dependency notices into `assets/native-dependencies/`; brrPlayer separately packages `DAV1D-COPYING.txt`, `FFMPEG-LGPL-2.1.txt`, `APACHE_2_0.txt` and `GPL-3.0.txt`. CI must verify notices in the final APK. The repository's GPL-3.0 license is compatible with NextLib.
- The FFmpeg build policy disables network protocols and permits only local file/pipe protocols. brrPlayer passes validated selected-tree `content://` items through Media3 `ContentDataSource`; it does not construct FFmpeg URLs or an HTTP source, and the merged manifest must remain without `INTERNET`. Software decoding may consume more CPU, battery and heat than hardware MediaCodec.
- Coil Compose and coil-network-okhttp 3.6.3 use the Apache-2.0 license. Coil and OkHttp load matched MetaHub artwork.
- AndroidX Macrobenchmark 1.5.0 and AndroidX ProfileInstaller 1.4.1 are included only in the non-release benchmark/test variant and benchmark test APK; both are Apache-2.0. They are not application runtime dependencies in the signed user Release APK.
- Lucide vectors: ISC/MIT-derived notices in `LUCIDE_ICONS_LICENSE.md`.
- Material `closed_caption` vector: Apache-2.0.

No Apple SF Symbols, SF fonts, Apple logos, or proprietary artwork are bundled. README concept artwork and launcher identity artwork are original generated assets.


## TVmaze series credits

- Source: https://www.tvmaze.com/api
- Metadata license: Creative Commons Attribution-ShareAlike 4.0, https://creativecommons.org/licenses/by-sa/4.0/
- Player reformats public cast and crew fields for the detail page and attributes TVmaze there. Portrait URLs refer to provider media and are loaded as available.

## Kyant renderer and Wikimedia portrait update

- The vendored renderer includes the AndroidLiquidGlass 2.0.2 rounded-rectangle shader coordinate update under Apache 2.0. The project retains Player's Android-specific capture optimizations.
- Wikidata structured film credits are CC0. Wikimedia Commons portraits retain their own file license. brrPlayer provides the creator credit and source file link in the credit list for loaded Commons portraits.

### Published Backdrop renderer

The live optical renderer is Kyant AndroidLiquidGlass 2.0.2 (`io.github.kyant0:backdrop-android`), Apache License 2.0. Player retains its adapted capture sources and brrMusic gesture motion. The older vendored optical shader and effect implementations were removed from the app.

- AndroidX Media3 Inspector and Inspector Frame 1.11.1 ([Apache-2.0](https://github.com/androidx/media/blob/1.11.1/LICENSE)): local-only resume-frame extraction through an explicit content data source.

### Round 4 dock (historical; superseded by Water/Glasmio integration below)

The earlier dock motion and optical capture implementation was adapted from
[Batmancpu/brrMusic](https://github.com/Batmancpu/brrMusic/tree/869add8bb411b605ddbe9c0a41460cae0b4b5689/app/src/main/java/com/music/zenith/ui/components)
under GPL-3.0. `vendor/mango-glass`, the standalone `io.github.kyant0:backdrop-android:2.0.2`
app dependency, and the copied `ui/glass/backdrop/`, `ui/glass/donor/`, `ui/glass/floatingtabbar/`,
and `ui/water/` layers have been removed from `main`.

## Batmancpu/Water (Glasmio) UI and glass modules

- Source repository: https://github.com/Batmancpu/Water
- Pinned submodule commit (`vendor/water`): `ca4c25c71a9ffeb26a7802e04e6b4fc27c3e4b78` (release `v0.2.140`).
- Consumed modules via Gradle composite build: `:glasmio-core`, `:glasmio-icons`, `:glasmio-glass`, `:glasmio-ui`, `:glasmio-preference`, `:glasmio-scaffold`.
- License: Apache-2.0 (`app/src/main/assets/licenses/APACHE_2_0.txt`). Transitive dependencies inside Water include `io.github.kyant0:capsule:2.1.3` and `io.github.kyant0:shapes:1.2.1` (Apache-2.0), plus adapted refraction math/utilities noted in `vendor/water/THIRD_PARTY_NOTICES.md`.
- Note on `glasmio-icons` and `glasmio-ui` bundled assets: static SFCompose symbol geometry/metadata packaged by `:glasmio-icons` originate from Apple CoreGlyphs (subsetted via `glasmio.sfcompose.keep`), and Water's `glasmio-icons` / `glasmio-ui` modules include resource assets documented in `vendor/water/THIRD_PARTY_NOTICES.md` that remain subject to their original terms (not covered by Apache-2.0). No Apple SF Pro font files are bundled in Player.
- Native library built by `:glasmio-glass`: `libglasmio_liquid_menu_sdf.so` (16 KiB page aligned via `-Wl,-z,max-page-size=16384`).

