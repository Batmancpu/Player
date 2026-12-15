# Batch H — playback quality and efficiency

## 2026-12-15 — Merge the temporary boost pause callback

[Ordinary 49485328178](https://github.com/Batmancpu/Player/actions/runs/49485328178), job 152338930486, did not compile: two overrides of `onPlayWhenReadyChanged` were defined in the same listener. Move the boost restore check into the existing callback that persists play intent; keep all one-shot focus, lifecycle and error behavior. Exact ordinary/focused retry pending. No test, assertion or gate change.

## 2026-12-15 — Actual PCM output verified; temporary boost follow-up

On exact `d3acfe88700e04114f4f80d636dc6f6d10843b62`, [ordinary CI 49483552639](https://github.com/Batmancpu/Player/actions/runs/49483552639) passed. [Focused Android 15 49484170322](https://github.com/Batmancpu/Player/actions/runs/49484170322), job 152335179538, ran and passed one identified foreground test. Its synthetic PCM advances while playing, initializes 48 kHz stereo PCM16 with neither tunneling nor offload, and clears the observation when the engine is released. No production audio-policy change, no signing, no APK publication. Diagnostic artifact 16852288732 SHA-256 `49a132a9b78a0d04a75f38aa4f0542b41847499438db87a3b5f11d5902818c93` was recorded by CI; this is not a physical audio-chain or gapless proof.

Temporary 2× playback no longer marks a lasting manual selection or overwrites the original speed/pitch on a second press. A verified edition preference arriving mid-hold can take effect after release; explicit session selections still win. Transient buffering is not itself a release, but a real pause, focus suppression, error, EOF, idle, gesture cancellation and leaving the screen terminate the boost. Playback uses the existing engine and unmodified PCM/video pipeline. A focused Android touchscreen test verifies late matching, repeated hold/release and cancel, current player, position and pitch. CI pending; no rate ramp or acoustic timing claim.

## 2026-12-15 — Exercise real foreground audio focus

[Focused Android 49428124270](https://github.com/Batmancpu/Player/actions/runs/49428124270), job 152146265400, compiled and ran the test on API 35. The sink was initialized but the playhead did not reach 350 ms without an Activity; the channel/rate/encoding assertions were therefore not reached. On Android 15, an app targeting API 35+ must be the top app or run a foreground service to request audio focus ([Android audio focus documentation](https://developer.android.com/media/optimize/audio-focus)). The focused launcher and activity-less fixture make focus denial a plausible explanation, not a confirmed player defect. Wait for a real foreground PreviewTestActivity before playing and report state, suppression and progress if it cannot play. Keep all output, advance and release checks. No production focus, routing, permission, or decoder changes. Exact retest pending.

## 2026-12-15 — Focused test runner repair

Ordinary source CI [49424770618](https://github.com/Batmancpu/Player/actions/runs/49424770618) and [49425677219](https://github.com/Batmancpu/Player/actions/runs/49425677219) passed. Focused Android [49426448618](https://github.com/Batmancpu/Player/actions/runs/49426448618), job 152140384597, stopped before emulator startup because the test imported unavailable `androidx.test.ext.junit.runners.AndroidJUnit4`. Use the project's configured `androidx.test.runner.AndroidJUnitRunner` with the ordinary JUnit4 `@Test`, as the existing native suites do. No new dependency, production change or assertion removal. A new one-shot verifies only this exact repaired test, no signing or publication.

## H01 baseline: measure actual initialized output without changing it

The app's pinned NextLib renderer factory shares the Media3 sink with the platform and FFmpeg renderers. The pinned [Media3 AnalyticsListener](https://raw.githubusercontent.com/androidx/media/1.11.1/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/analytics/AnalyticsListener.java) reports actual sink initialization. Capture only output encoding, sample rate, channel mask, tunneling and offload in the local engine's memory; no names, routes, IDs, file metadata, logs, storage or uploads. Snapshot is historical and cleared on engine release. Media3's release callback is asynchronous and reports a format, not a unique track; an equal-format old release must not erase evidence of a newer initialization.

Playback negotiation, routing, decoder choice, focus, safe volume, picture/audio processing and subtitle timing are unchanged. A configured sink is not proof of digital passthrough, Dolby/DTS certification, effective hardware mixing or physical speaker output. The Android test creates a four-second owned synthetic stereo PCM WAV and asserts actual playback advances with the observed 48 kHz, 16-bit stereo sink, then verifies the observation is erased on engine release. Ordinary and focused Android evidence pending.

Next: run the exact focused Android test; then verify A/V phase and track-change continuity with owned fixtures before enabling any signed delay. Do not fake an offset through an analytics clock, stream timestamp remap or slider-only UI. Keep explicit unsupported paths at original quality. H02–H08 follow the programme spec and preserve exact release and visual gates.
