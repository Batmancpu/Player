# brrPlayer — OPPO Reno10 phone-test checklist

Current test build: brrPlayer v0.1.354/versionCode 354. Use the newest signed APK from [GitHub Releases](https://github.com/Batmancpu/Player/releases/latest). Verify the release tag and APK SHA-256. brrPlayer uses package `com.mangoloads.player` and installs separately from legacy `com.batmancpu.player`; select the folder once for brrPlayer. Do not uninstall the legacy app to test brrPlayer.

## Offline library and playback

1. In airplane mode, select your local media folder. Confirm the nested movies and shows appear with locally parsed names/years. The app must not ask for TMDB, credentials or an online connection.
2. Open a title's Details, play the local video, pause, seek, and return to the library. Reopen it to check private resume. Test audio/subtitle tracks and a local sidecar caption if present. Captions should remain independent when the video is zoomed.
3. Force-stop and reopen brrPlayer in airplane mode. Confirm the selected library persists.
4. Start a scan, then cancel it. Confirm the previous complete library remains and cancellation feedback appears. A canceled scan must not replace the catalogue with a partial result.
5. Switch to another local folder and back. Confirm results never mix between folder trees.
6. Scroll the catalogue and check that the floating dock collapses/expands, stays above system navigation, and remains usable with Glass effects turned off and larger text.
7. Hide one title from brrPlayer, then restore it from Manage. This changes only brrPlayer's private catalogue. Do not delete, rename or move any original video or subtitle file.
8. If practical, revoke the folder grant in Android settings and reopen brrPlayer. It should explain how to choose the folder again instead of crashing.

No metadata service, remote posters, subtitle downloads or API keys are used. Poster images come from local sidecars or safe local frame previews; missing art uses an offline fallback.

## Record actual device evidence

Record the release tag, Android/ColorOS build, scenario pass/fail and sanitized screenshots or crash details. Never post private media names, folder paths, subtitles, tokens or media content.

Release v0.1.354 (versionCode 354) passed CI #354: 47/47 Android 15 tests, R8 launch, 71 Python contracts, JVM/build, offline/privacy/license/ABI/alignment and Room v1–v6 checks; the permanent certificate was verified. This does not establish CPH2531 visuals, codec breadth, 60/120-Hz frame pacing, memory, thermals, battery use or phase acceptance. Do not claim an FPS target without actual handset traces.