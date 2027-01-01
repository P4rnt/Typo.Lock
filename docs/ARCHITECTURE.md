# Android repository architecture

TYPO·LOCK is a single native Android application. The repository is intentionally offline-first and uses Kotlin, Jetpack Compose, Room and DataStore.

## Build graph

```text
:app
├── :core:common
├── :core:designsystem
├── :core:database
├── :core:platform
├── :domain
├── :data
└── :feature/*
    ├── onboarding
    ├── focus
    ├── blocker
    ├── habits
    ├── planner
    ├── notes
    └── profile
```

## Module ownership

- **:app** — Android manifest, application class, launcher/splash activities, navigation host and app-level dependency wiring.
- **:core:common** — small shared primitives that do not belong to a feature.
- **:core:designsystem** — Compose theme, typography, icons, sound assets and reusable UI components.
- **:core:database** — Room database, entities, DAOs, schema snapshots and migrations. Never delete a schema or migration just because it is not referenced by a screen; installed users may depend on it.
- **:core:platform** — Android-specific integrations: permissions, AccessibilityService, foreground service, app discovery, haptics and sound playback.
- **:domain** — app models, repository contracts and deterministic business rules.
- **:data** — repository implementations, DataStore, local export/import, reminders, planner scheduling and home-screen widgets.
- **:feature/*** — user-facing Compose screens and ViewModels. Each feature depends on domain contracts and shared modules, not on another feature's UI internals.

## App functionality kept in this repository

1. Focus timer, modes, app allowlist and blocker engine.
2. Permission onboarding with a skip/timer-only path.
3. Habits, reminders, streaks and home-screen widgets.
4. Planner and scheduled auto-block.
5. Typewriter notes, search, tags and export.
6. Profile, settings, insights and local backup/restore.
7. Launcher, splash, accessibility service, foreground session service and boot recovery.

## Build and verification

Run from the repository root with JDK 17:

```bash
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew testDebugUnitTest
./gradlew :app:assembleRelease
```

The CI workflow runs all four checks. The debug APK uses the stable demo signing key so test builds can update an existing demo install. The Play release workflow requires a separate private release keystore; never replace the demo key with a Play signing key or commit private signing credentials.

## Cleanup policy

- Keep every Gradle module included by `settings.gradle.kts` unless its complete dependency and runtime use has been proven absent.
- Keep Room schema history and migration code.
- Keep the debug APK workflow, CI workflow, release workflow, and release documentation.
- Remove web-only deployment files and incomplete cloud scaffolding that has no user-facing auth or sync flow.
- Do not remove Compose icon definitions or resources based only on a filename guess; verify references and build after each cleanup.
