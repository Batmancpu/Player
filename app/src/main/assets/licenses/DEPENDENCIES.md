# brrPlayer dependency attribution

brrPlayer is distributed under GPL-3.0; the complete license is in `GPL-3.0.txt`. This app adapts the brrMusic Glass renderer integration and reusable collapsing navigation behavior at the pinned commit listed in the root `THIRD_PARTY_NOTICES.md`. It does not include brrMusic screens or music features.

- Kyant0/backdrop 2.0.0: Apache-2.0; vendored Android renderer with per-file notices. Full license: `APACHE_2_0.txt`.
- Original floating tab-bar base: `elyesmansour/compose-floating-tab-bar` v1.0.1, Apache-2.0; modifications inherited from brrMusic are GPL-3.0.
- `liquid_glass_easy` 4.3.4 selected-pill motion port: MIT; copyright Ahmed Gamil 2025; see `MIT_LIQUID_GLASS_EASY.txt`.
- AndroidX/Jetpack, Media3, Kotlin and kotlinx.coroutines: Apache-2.0.
- NextLib `media3ext` 1.11.1-0.19.0: GPL-3.0-only, source commit `539411ccb4740251252a2cc8896c6579d0c43c3d`; built from the pinned source submodule with a generated local patch to FFmpeg 9.0.3, network protocols disabled, and only `file`/`pipe` protocols enabled. It adds hardware-first Media3 FFmpeg/dav1d decoding plus native ASS/SSA and supported embedded bitmap subtitles. Video and sidecar subtitle sources use only selected-tree `ContentDataSource`. Source-build libass/font notices are under `assets/native-dependencies/`; brrPlayer also packages `DAV1D-COPYING.txt`, `FFMPEG-LGPL-2.1.txt`, `APACHE_2_0.txt` and `GPL-3.0.txt`. Verify all license assets survive final APK merge. NextLib's separate media-info module and Next Player app code are not included.
- Coil Compose and coil-network-okhttp 3.6.3 use the Apache-2.0 license. Coil and OkHttp load matched MetaHub artwork.
- Lucide adapted vectors: ISC/MIT notices in `LUCIDE_ICONS_LICENSE.md`.

Full asset attribution and the app's changes are in the repository root `THIRD_PARTY_NOTICES.md`. No Apple proprietary fonts or symbols are bundled.
