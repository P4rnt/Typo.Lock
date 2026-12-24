# Release & signing (Phase 13)

## Version scheme

- `versionName`: `MAJOR.MINOR.PATCH` (e.g. `1.0.0`, `1.0.1`, `1.1.0`).
- `versionCode`: `MAJOR*10000 + MINOR*100 + PATCH` (e.g. `1.2.3` → `10203`).
  Always increasing — never reuse a code.
- Overrides: `-PversionName=… -PversionCode=…` or env `VERSION_NAME` /
  `VERSION_CODE`. Defaults in `app/build.gradle.kts` are `1.0.0` / `1`.

## Signing

Release signing reads, in order: env `RELEASE_STORE_FILE`,
`RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`,
then `local.properties` keys `keystore.path`, `keystore.password`,
`keystore.alias`, `keystore.alias.password` (see `local.properties.example`).

Create the upload keystore **once**:

```bash
./scripts/create-release-keystore.sh ~/typolock-release.keystore typolock
```

**Backup the .jks and passwords OFFLINE** (password manager + encrypted
USB/second location). Losing the upload key = you can never ship an
update to the same Play listing again (Google can reset it for Play App
Signing, but only with identity verification and downtime). The keystore
is git-ignored — never commit it, never paste passwords in chat/PRs.

Note: with Play App Signing enabled, Google holds the final app-signing
key; your upload key above signs the AAB you upload. Keep R8 mapping
files (`app/build/outputs/mapping/release/mapping.txt`) per release if
you want readable crash stacks later.

## Builds

| Build | Command | Notes |
|---|---|---|
| Debug APK | `./gradlew :app:assembleDebug` | CI every push |
| Unsigned release APK (R8 proof) | `./gradlew :app:assembleRelease` | CI every push — catches shrinking breakage early |
| Signed AAB (local) | `./gradlew :app:bundleRelease` | Needs keystore configured |
| Signed AAB (CI) | push tag `v1.2.3` or manual `release.yml` run | Needs the 4 `RELEASE_*` repo secrets (keystore as base64) |

Secrets setup (GitHub repo → Settings → Secrets → Actions):

```bash
base64 -w0 ~/typolock-release.keystore   # → RELEASE_KEYSTORE_BASE64
# plus RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS, RELEASE_KEY_PASSWORD
```

## Release flow

1. Bump: tag `v1.0.1` (versionCode 10001 is derived automatically).
2. `release.yml` runs tests + `lintRelease`, builds the signed AAB and
   uploads it (plus `mapping.txt`) as a workflow artifact.
3. Download the AAB artifact → Play Console → Testing → Closed testing →
   create release → upload → add release notes → roll out to testers.
4. After the closed-track soak (see `qa.md`), promote the same release
   to Production.

## compile/target SDK

Phase 13 bumped `compileSdk`/`targetSdk` to 36 (Android 16) in
`gradle/libs.versions.toml`. If a future bump breaks CI (missing SDK on
the runner), install via `android-actions/setup-android` in the
workflow before building.
