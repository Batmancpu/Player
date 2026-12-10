# Batch 3 closeout — continuous dock collapse, expansion and compact navigation

Status: implementation verified; production release requested, **not yet delivered**. Batch 4 must not begin until this file records the actual production publication.

## Starting point

Owner-authorized starting main e11ab466b09ba2f797a5ae0a57d13ca9af200ae8; baseline production 8e63e435b4965b0e8f7aa409710811216eb3fee9, v0.1.492, CI 48505714572. Cleanup of inert Batch 2 dispatcher 4cc5c01a30e9d0fd626ea1f81e3aeea6926a8afe, CI #493 successful.

## A — geometry and optics

Implementation e9022dfd9b111297c5b3bb7e430e11e06525d08f, shared measured main/Search geometry, no rail fade/replacement, foreground moves and fades independently, one lower-material capture and existing compound selection lens, accessible compact destination identities. New deterministic JVM and Android fixtures. Local Kotlin sampled 32,032 frames. #494 (48515036138) failed two stale Python source-location assertions (job 149043377416) and a test-only first-frame PixelCopy blue-content check (job 149043377575). Corrected e22ad1cbffa63c33734c993c618eb12282738a6c: guards follow shared actual renderer and unchanged pixel acceptance uses bounded content synchronization, not a longer blind sleep. #495 (48516869177) terminal success, 107 Python checks, 76 Android tests plus isolated offline one. Actual screenshots retrieved and inspected; forward/reverse samples byte-identical at matching progress 0/8, 2/7, 4/6. Main-body material width 280 px expanded, aggregate material width 247 px at 35% collapse, 96 px compact at 320 px viewport; compact bodies each 48 px. Early overlap rim remains a visual limitation.

## B — consumed scroll, selection and insets

Implementation f1f9cc2fb028a3bf8a5d03734e59e3668a0dc459; passive nested post-scroll consumes no gestures, tracks actual vertical consumed pixels including flings, preserves 28/36dp thresholds, ignores unconsumed overscroll/X, resets direction state on route/selection and preserves top restoration. Bottom clearance accounts for nav inset; Back uses existing navigation action. Local Kotlin direction exercise passed 2,000 transitions. New production Movies/Shows/Search test passed slow and fast scrolling and repeated reverse, retained correct destination and produced six screenshots (artifact 16394283716). Existing production Home artwork pull and all earlier optical tests retained. No redesign of Search field, top blur, details, posters or playback.

## C — integrated verification and production delivery



## 2026-12-10 — Batch 3 integrated implementation accepted for production release request

CI #496 [48524835724](https://github.com/Batmancpu/Player/actions/runs/48524835724), exact source f1f9cc2fb028a3bf8a5d03734e59e3668a0dc459, terminal success: all seven integrated jobs, Python 107/107, Android shards 35+20+22=77/77, isolated offline playback 1/1, JVM/Room schemas 1–6, native/fixture preparation, optimized R8 startup. New production catalogue dock fixture passed (14.561s); retrieved and inspected six Movies/Shows/Search screenshots in artifact 16394283716. All retain correct compact/expanded destination and localized stable IDs; Home artwork-pull journey passed. Deterministic geometry and prior first-frame regression passed on shard 2 (artifact 16395870843); earlier #495 glass frames 0/8, 2/7, 4/6 byte-identical during reversal (artifact 16390357034). Current implementation fulfills assigned engineering path G15–17/G28 and applicable G25/G26 to verified emulator extent; reference videos unavailable and early overlap rim, exact Apple parity, real Reno10 FPS, alternate navigation modes and rotation remain physical/visual acceptance limitations. No Batch 4 work. Owner explicitly requires production GitHub Release for Obtainium. Add one-shot .github/workflows/batch-3-release-request.yml, exact predecessor and commit-message guarded, current-head and duplicate checks, actions:write/contents:read, ephemeral token, no checkout/signing secrets. Existing ci.yml is unchanged; ordinary push does not publish. Poll both dispatcher and actual production workflow through terminal result; verify release asset metadata and signing/upgrade logs before closeout, then remove inert dispatcher. Latest release remains v0.1.492 until actual publication. This entry supersedes earlier pending checkpoint B/A statements.


## Remaining limitations / Batch 4 handoff

Original Apple/historical videos not present in this runtime; archived observations, not new frame-level Apple comparisons, informed implementation. Emulator screenshot inspection confirms functional intermediate geometry but not exact visual parity or physical GPU/60 FPS. Physical Reno10, alternate Android nav modes, rotation, and individual touch interaction through all intermediate phases remain to be checked. Keep all existing local-first SAF/privacy/storage boundaries and release safeguards. After actual production release and cleanup, start Batch 4 only on explicit owner instruction from verified live main; use the existing floating Search field and top-edge blur evidence and preserve this dock implementation, then follow master nine-batch scope. No Batch 4 changes made.
