# Offline library and playback test

This file supersedes the earlier preview checklist. Online TMDB setup and the standalone Glass Lab are no longer part of brrPlayer. The app remains offline: no provider connection, API key, Internet permission, remote poster request, telemetry, ads or backend.

Use the newest signed brrPlayer APK from [GitHub Releases](https://github.com/Batmancpu/Player/releases/latest). Release notes identify the package, versionCode, APK SHA-256 and certificate. brrPlayer (`com.mangoloads.player`) installs separately from legacy Player (`com.batmancpu.player`) and needs its own folder selection.

## Short check

1. Select one local media folder and confirm nested video titles and episodes appear.
2. Browse Home, Movies, Shows and local Search; open a title's Details view.
3. Play a local video; pause, seek, return to the library and reopen to check private resume.
4. In airplane mode, restart brrPlayer and confirm the library remains.
5. If an adjacent local poster or subtitle exists, confirm it appears. Otherwise use the local fallback; no remote artwork is fetched.
6. Test the floating navigation dock and collapse/expand behavior; turn Glass effects off and confirm the solid fallback is usable.
7. Hide a title inside brrPlayer and restore it from Manage. Do not delete or move source media.
8. Switch folders and confirm results do not mix.

## Automated evidence and limits

CI #349 passed all 47 Android 15 integration tests and the R8 first-launch smoke. It also passed JVM/source-policy, Room v1–v6 schema, offline manifest, native-license and ABI checks. The benchmark package size is a packaging measurement only; it is not frame-rate or handset evidence. These results do not establish OPPO Reno10 visual quality, decoder coverage, 60/120-Hz frame timing, battery, thermals or phone acceptance.
