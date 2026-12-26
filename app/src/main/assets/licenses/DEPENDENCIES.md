# brrPlayer dependency attribution

brrPlayer is distributed under GPL-3.0; the complete license is in `GPL-3.0.txt`. This app adapts the brrMusic Glass renderer integration and reusable collapsing navigation behavior at the pinned commit listed in the root `THIRD_PARTY_NOTICES.md`. It does not include brrMusic screens or music features.

- Batmancpu/Water (Glasmio) modules (`glasmio-core`, `glasmio-icons`, `glasmio-glass`, `glasmio-ui`, `glasmio-preference`, `glasmio-scaffold`), pinned at `ca4c25c71a9ffeb26a7802e04e6b4fc27c3e4b78` (`v0.2.140`): Apache-2.0 (`APACHE_2_0.txt`). Replaces `vendor/mango-glass`, direct `io.github.kyant0:backdrop-android`, and copied local glass/UI layers. Water uses `io.github.kyant0:capsule:2.1.3` and `io.github.kyant0:shapes:1.2.1` (Apache-2.0) and builds `libglasmio_liquid_menu_sdf.so`. Static SFCompose icons in `glasmio-icons` originate from CoreGlyphs and retain their upstream terms; see `vendor/water/THIRD_PARTY_NOTICES.md`. No SF Pro fonts are bundled.
- Original floating tab-bar history / `liquid_glass_easy` MIT notice retained in `MIT_LIQUID_GLASS_EASY.txt`.
- AndroidX/Jetpack, Media3, Kotlin and kotlinx.coroutines: Apache-2.0.
- NextLib `media3ext` 1.11.1-0.19.0: GPL-3.0-only, source commit `539411ccb4740251252a2cc8896c6579d0c43c3d`; built from the pinned source submodule with a generated local patch to FFmpeg 9.0.3, network protocols disabled, and only `file`/`pipe` protocols enabled. It adds hardware-first Media3 FFmpeg/dav1d decoding plus native ASS/SSA and supported embedded bitmap subtitles. Video and sidecar subtitle sources use only selected-tree `ContentDataSource`. Source-build libass/font notices are under `assets/native-dependencies/`; brrPlayer also packages `DAV1D-COPYING.txt`, `FFMPEG-LGPL-2.1.txt`, `APACHE_2_0.txt` and `GPL-3.0.txt`. Verify all license assets survive final APK merge. NextLib's separate media-info module and Next Player app code are not included.
- Coil Compose and coil-network-okhttp 3.6.3 use the Apache-2.0 license. Coil and OkHttp load matched MetaHub artwork.
- Lucide adapted vectors: ISC/MIT notices in `LUCIDE_ICONS_LICENSE.md`.

Full asset attribution and the app's changes are in the repository root `THIRD_PARTY_NOTICES.md`. No Apple SF Pro fonts are bundled.
