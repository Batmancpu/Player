## 2026-12-14 — Read actual F02 progress from the accessible seek control

[Ordinary CI 49295721428](https://github.com/Batmancpu/Player/actions/runs/49295721428) passed on `b7fcd96`. [Focused Android 15 49296534493](https://github.com/Batmancpu/Player/actions/runs/49296534493), job 151677772971, opened the pinned More action and passed the actual decoded slate/letterbox samples. It stopped before closing because the fixture tried to find the standalone elapsed label as a stable accessible touch target. The opened, verified 320×640 screenshot showed the separate Trailer playing at 0:08 of 0:30 with its advancing fraction. Artifact 16756596190 SHA-256 `24726543045e64e71e40beb8c58efbd17982879ff59a9d8871bdadfd46368787`. This is not yet the end-to-end return or saved-state verdict.

Observe two real accessible seek slider range values without interacting, require forward movement against the known 30-second fixture, and preserve the existing decoded frame, close/return, strict read-only and persisted movie/trailer resume assertions. No production change or APK. Repeat the exact focused route before enabling the prepared F03 Details implementation.

## 2026-12-14 — Make the local trailer reachable from pinned Details actions

Exact [ordinary CI 49293144046](https://github.com/Batmancpu/Player/actions/runs/49293144046) at `447a775` passed. Focus [49294044322](https://github.com/Batmancpu/Player/actions/runs/49294044322), job 151669217600, remained on Details without a stable target for the lower row. The opened digest-verified failure frame (artifact 16755711526, SHA-256 `a966373b37077224eb966e2dfab7d5ad8c04d7401e8caee1d095a3e4c9ae126c`) shows the movie hero, pinned More and video preview, but not the trailer row. It is not a native decoder verdict.

Offer an exact eligible local trailer under pinned More as well as in Trailers, both using the same explicit source revalidation and isolated local player. This preserves a simple main Play control and avoids requiring a short-screen user to find a buried row. The Android test now opens the reachable real More action and retains its current frame, advancing clock, return, strict read-only source and original movie resume checks. Keep production signing off until F is completed.

## 2026-12-14 — Match F02 frame proof to the encoded owned fixture

Exact ordinary [CI 49290331424](https://github.com/Batmancpu/Player/actions/runs/49290331424) passed. Focus [49291291465](https://github.com/Batmancpu/Player/actions/runs/49291291465), job 151659713241 at `6e7f091`, successfully opened the isolated trailer but the test expected saturated blue. The reviewed `synthetic-video.mp4` generator uses slate blue `0x31415a`; the opened verified Android capture showed a moving trailer at 0:07 with black letterboxing and interior RGB (65, 80, 104). Archive 16753338676, SHA-256 `b130df9aa172c8ffbc1e2ae2a26ca4bf239ba07bd5a5d8ac7ec920083b13e642`. Its older assertion failed, so that run cannot verify closing and preserved movie state.

Assert the owned color signature with bounded conversion tolerance at four video positions plus black letterboxing and advancing playback controls. Keep actual native frame, exact read-only sources, unchanged resume and return assertions. This repairs the fixture only; no production change, publication or runtime acceptance claimed yet.

## 2026-12-14 — Focus the trailer fixture on the app after DocumentsUI

Ordinary [CI 49287938461](https://github.com/Batmancpu/Player/actions/runs/49287938461) on `f94a240` passed. Android [CI 49288784093](https://github.com/Batmancpu/Player/actions/runs/49288784093), job 151650985589, reached the fixture's real Details screen, but its next helper still limited the accessibility tree to the Android DocumentsUI package. Opened the failed screen from verified artifact 16752001792 (SHA-256 `5a8146d08db7082aa81fffeb3dc2455c719942e11451b51b0d445ab1b446fbda`): the selected movie's artwork and Play were on screen in the app, not in the system picker. The failing fixture had already opened the real folder, confirmed the scoped companion, and rejected its stale revision. It had not attempted trailer playback.

Use the owning app's active window for Details, trailer and return. Leave DocumentsUI verification on the original scoped grant. No product, signing or assertion changes. Fresh exact Android frame and state-isolation proof are still pending.

## 2026-12-14 — F02b explicit playback without using a movie session

The exact F02a admission code passed [ordinary CI 49285538919](https://github.com/Batmancpu/Player/actions/runs/49285538919). Details now offers **Watch local trailer** only for the bounded companion of the active edition in the selected tree. On the explicit tap it rechecks the actual SAF scope off the main thread. Changing the route, tree, or companion cancels stale results. The foreground dialog uses a separate Media3 session and the shared playback presentation, a content-only progressive source, system audio focus, and release on dismissal or loss of foreground. It cannot open URLs, upload/cache media, create a movie playback session or write movie resume, archive, or preferences. Unavailable, revoked or unsafe sources keep the existing trailer/poster fallback.

The added Android journey uses a genuine read-only DocumentsUI grant, distinct owned H.264 companion and main files, opens the visible button, checks an actually decoded trailer frame and return to the same Details, verifies the original resume, absence of a trailer resume and unchanged selected source records. Runtime proof is pending exact focused Android CI. Static scope tests passed. Temporary selector invokes only the existing no-sign/no-publication workflow after exact ordinary success and will be removed after verification. No APK, autoplay, unverified network provider, or optics claim.

## 2026-12-14 — F02a add a bounded owned trailer source

Recognize an explicit `<exact edition stem>.brr-trailer.mp4` sibling in the already selected, read-only local folder. This reserved suffix is not a film catalogue entry and does not create a title, playback preference, or history row. Normal films with “Trailer” in the name are unchanged. A single current movie and a single bounded MP4 must be in the same observed parent, with an exact stem and known trailer size and modification time. Refuse duplicates, ambiguous edition stems, moved or replaced files, invalid MIME types, provider partial listings and missing grants. Raw IDs remain local. Reuse the actual SAF child/parent checks and immediate directory revalidation rather than trusting a path or issuing network probes.

This slice prepares admission only; no new playback route, autoplay, provider or APK. The next slice will connect the validated clip to the separate playback controller and test actual Media3 rendering, teardown, and isolated history/resume. Confirmed online provider permission is still separate; a YouTube hint cannot enter the native trailer lane.

# Additional Batch F — cinematic trailers checkpoint

## 2026-12-14 — F01 separate catalogue hints from trailer authorization

Batch E [v0.1.928](https://github.com/Batmancpu/Player/releases/tag/v0.1.928) was signed and independently verified before starting F. Continue F01–F05 in the [approved order](ADDITIONAL_PROGRAMME_C_I_SPEC.md#f--cinematic-trailers-and-live-blurred-extension).

Cinemeta's current trailer hint contains a YouTube video ID, not uploader proof, embeddability, or rights to retrieve the bytes. The app now exposes only a user-initiated external action for an identified public title. A syntactically safe video ID opens the linked platform page with no official-source claim. A known title without a safe video hint can search only by its public IMDb ID; an unmatched local title forwards nothing. A filename, local title string, folder, playback history, captions, resume position and media bytes cannot enter these URLs. No network request runs when opening the Details screen for this trailer feature, and there is no new provider, permission, key, WebView, or automatic playback.

**Policy evidence:** [YouTube developer policies](https://developers.google.com/youtube/terms/developer-policies) distinguish platform playback from obtaining or altering its audio/video. [Required minimum functionality](https://developers.google.com/youtube/terms/required-minimum-functionality) requires the supported player and client identification for embeds. [Official video resource](https://developers.google.com/youtube/v3/docs/videos) exposes channel and embeddability separately; neither is a grant to download, sample or redraw a video. Use the poster when no independently authorized direct source exists. Do not turn catalogue hints or YouTube pixels into autoplay sources.

**Verification:** scoped platform-independent tests cover policy links, unknown titles and unsafe hints. Exact [ordinary CI 49284452627](https://github.com/Batmancpu/Player/actions/runs/49284452627) on `9b696dd` passed. No external app was launched for this policy check. No APK or live provider connection for this internal slice. Next: implement and test a separately authorized source contract and a bounded app-owned playback session using owned synthetic media before enabling any supported network source.
