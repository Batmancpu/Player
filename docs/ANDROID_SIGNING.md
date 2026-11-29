# Android release signing and Obtainium updates

## Current brrPlayer release identity

- brrPlayer application ID: `com.mangoloads.player`; latest signed release is [v0.1.354](https://github.com/Batmancpu/Player/releases/tag/v0.1.354), versionCode 354. Asset: `brrPlayer-release-354.apk` (20,697,682 bytes; SHA-256 `0647e783c72fd8d4d5a843bfcd3b568f8814bd9983bf9f1297265b9cdaf02e06`).
- Former `com.batmancpu.player` is a separate Android app. brrPlayer installs alongside it and does not inherit its SAF grant or private database.
- Preserve the existing permanent brrPlayer certificate. SHA-256: `4D:2F:17:89:ED:27:D3:96:13:35:FE:36:45:64:55:BD:9A:31:0B:0D:CD:F4:1E:8C:CC:92:53:98:33:9E:80:BF`. CI checks this exact fingerprint; never rotate the key.
- Releases keep monotonically increasing `versionCode` from the GitHub Actions run number and use `brrPlayer-release-<run number>.apk` for Obtainium continuity.

## Release workflow

1. **Verify:** read-only source permission and no signing secrets. Run Python/JVM tests, Android 15 instrumentation, R8 launch, Room v1–v6 schema checks, NextLib offline-policy checks, and APK manifest/backup/privacy/license/ABI/size/alignment validation. Build an unsigned arm64 APK only after these gates pass.
2. **Sign:** no source checkout or Gradle. Download only the verified unsigned artifact; pass the existing JKS/passwords only to the signing step; verify the JKS digest, APK signature and permanent certificate.
3. **Publish:** no signing secrets or checkout. Grant contents-write only to this job and only for GitHub Release creation; pass `--repo "$GITHUB_REPOSITORY"` explicitly so GitHub CLI does not depend on a local Git remote.

A `release(test):` commit on `main` triggers the complete pipeline. A workflow-dispatch release checkbox is also available. If any verification or signing check fails, publication does not run. CI-only debug/benchmark APKs are never Releases.

The previous workflow exposed signing secrets to project-controlled Gradle through `GITHUB_ENV`; no disclosure is evidenced. The new isolation is checked by static regression tests and remains pending end-to-end verification in the release-triggered run.

## User installation

Install the signed APK attached to the newest successful GitHub Release or add the repository to Obtainium. Later brrPlayer releases update in place when package ID, certificate and versionCode progression match. A user still on legacy `com.batmancpu.player` must install brrPlayer separately and select the local folder once; no original media is moved or deleted.

The app remains offline: no Internet permission, metadata provider, API key, broad storage, backup, telemetry or media upload. Release notes include APK SHA-256 and the short phone checklist.

## Historical signing records

The user confirmed an Obtainium in-place update for the legacy Player chain from v0.1.51 to v0.1.53. That history does not make brrPlayer an in-place update to the legacy package. Preserve the permanent brrPlayer certificate for all later releases.

Android reference: https://developer.android.com/studio/publish/app-signing
