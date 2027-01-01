# TYPO·LOCK

Take back your brain. Type. Plan. Focus.

4-in-1 Android Native app — **Focus/Blocker, Habits, Planner and Typewriter Notes** in one calm, tactile instrument. Kotlin + Jetpack Compose, offline-first.

 > Full build plan (14 phases, cinematic reveal spec, missing-gaps checklist): [`PLAN.md`](PLAN.md) · [Android module architecture](docs/ARCHITECTURE.md)

## Status

- **Phase 0 — Setup & Foundation:** ✅ project skeleton, multi-module layout, version catalog, CI, adaptive launcher icon, edge-to-edge dark entry screen.
- **Phase 1 — Design System & Assets:** ✅ 4 bundled fonts (Space Grotesk, Plus Jakarta Sans, JetBrains Mono, Courier Prime), 67 Lucide icons as Compose ImageVectors, brand tokens (colors/typography/dimens), components (keycap button, chips, bento card, checkbox/switch, pills, heatmap cell, empty state, rotary dial + snap unit tests), 4 original sound effects.
- **Phase 2 — Navigation Shell + Cinematic Reveal:** ✅ `SplashActivity` (Android 12+ SplashScreen API) + full/quick cinematic reveal with tap-to-skip and reduced-motion fallback, type-safe Navigation Compose shell (4 tabs + Profile detail, fade-through transitions), AppTopBar/BottomNavBar patterns, `UiState` pattern in `:core:common`.
- **Phase 3 — Data Layer:** ✅ Room database (12 entities incl. FTS4 notes index + `Mode` table the blueprint missed, 10 DAOs, schema export ON, strict migrations), DataStore settings (theme/sound/haptics/strict/language/goals), seed data (Study/Work/Sleep modes + default Suitcase apps), transactional JSON export/import with DTO round-trip tests.
- **Phase 4 — Onboarding + Permissions Trust Flow:** ✅ 3-step pager (Goal quiz with typewriter headline, default session + sound demo, permissions page), progress dots + Skip, prominent-disclosure dialog before Accessibility settings, live permission status with ON_RESUME refresh, Not-now timer-only path, DataStore persistence with ViewModel unit tests.
- **Phase 5 — Focus Home + Dial + Suitcase + Modes:** ✅ Real Focus Home (mode chips, live rotary dial with snap haptics, computed "Ends · N apps blocked" header), shared app-picker bottom sheet (Suitcase max 5 with shake + REJECT haptic, uncapped Blocklist), Mode CRUD (add/edit/delete, per-mode strict + friction type, DB migration v1→v2), `FocusRepository` with seed + mode-scoped data, AllowlistRules unit tests.
- **Phase 6 — Blocker Engine:** ✅ AccessibilityService (window-state only, `canRetrieveWindowContent=false`, 800ms debounce), pure `BlockerPolicy` decision logic with unit tests, crash-safe session store + `SessionManager` (Room record, tower floor, auto-habit tick), specialUse foreground service, Active Lock (AMOLED ring timer, suitcase dock, 3-sec Parachute hold, 2/month cap), Friction Pause (breathing circle / math puzzle, 5-min open passes), Session Complete screen, BOOT_COMPLETED recovery.
- **Phase 7 — Habits + Heatmap + Streak:** ✅ Domain `Habit`/`HabitLog` + pure `StreakCalculator` (ISO-week, Monday start, pending-today + freeze rules, unit-tested), DB v3 `streak_freezes` (1 freeze/habit/week), `HabitRepository` + WorkManager daily reminders, S09 Habits screen (12-week tappable heatmap, swipe-to-check, long-press reorder), S10 Add/Edit sheet (icon/repeat/target/reminder/focus-link), Habit Detail (streak, today stepper, 30-day history, freeze, delete).
- **Phase 8 — Planner + Auto-Block:** ✅ day timeline, custom-sheet block editor, exact-alarm scheduling + WorkManager fallback, 2-min heads-up, boot reschedule.
- **Phase 9 — Typewriter Notes:** ✅ Room+FTS notes, S13 list (search/tags/pin), S14 editor (sound packs, haptics, PDF/MD export).
- **Phase 10 — Profile/Tower/Settings:** ✅ tower of floors, levels, stats, share card, JSON backup, full settings (theme now app-wide).
- **Phase 11 — Home-screen Widgets:** ✅ 4 Glance widgets (Focus one-tap start, Habits tick-from-widget, Streak, Quote→note), Paper/Carbon/Orange styles.
- **Phase 12 — Polish + Sound/Haptic System:** ✅ cross-pillar wiring (incl. brain-dump deep link), gated haptics/sounds with silent-mode mute, Motion timing tokens.
- **Phase 13 — QA + Play Launch prep:** ✅ in-app OEM battery guide, expanded never-block emergency policy, dial perf + TalkBack, colour-blind heatmap, 48dp targets, API 36, R8 release CI + signed-AAB workflow, full Play listing/Data Safety/privacy docs in `docs/play-store/`. User-side remaining: keystore+secrets, screenshots/video, 20+ closed testers.
- **Phase 14 — Offline slices:** ✅ exam presets (JEE/NEET/UPSC/Night), on-device Insights screen, planner now-line, backup import UI, EN/Hinglish/Hindi setting + per-language widget quotes. The Android app remains offline-first; unfinished cloud/auth/sync scaffolding is not shipped.

## Build

```bash
# Android Studio Hedgehog+ with JDK 17, or from CLI:
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew testDebugUnitTest
```

App ID: `com.typolock.app` · minSdk 21 · targetSdk 36 (API 36 since Phase 13).

## Project structure

The repository contains the Android application and its build, test, signing, and Play Store release documentation. There is no separate website or web-app source in this repository.

| Path | Responsibility |
|---|---|
| `:app` | Android application entry point, manifest, navigation and launcher resources |
| `:core:common` | Shared state and constants |
| `:core:designsystem` | Compose theme, typography, icons and reusable UI components |
| `:core:database` | Room entities, DAOs, schema and migrations |
| `:domain` | Platform-independent models, rules and repository contracts |
| `:data` | Offline repositories, DataStore, export/import, reminders and widgets |
| `:core:platform` | Android permissions, AccessibilityService, foreground service, haptics and installed-app integration |
| `:feature:onboarding`, `:feature:focus`, `:feature:blocker`, `:feature:habits`, `:feature:planner`, `:feature:notes`, `:feature:profile` | User-facing Compose feature modules |

## Notes

- The private Play Store release keystore is read from git-ignored `local.properties` or GitHub secrets and is never committed. The separate public demo key is committed only to keep sideload-test APK signatures stable.
- CI (`.github/workflows/ci.yml`) builds the debug APK, runs lint and unit tests on every push/PR.
- `.github/workflows/apk.yml` builds a consistently demo-signed APK for sideload testing.
- `.github/workflows/release.yml` builds Play Store APK/AAB outputs when the private release-signing secrets are configured.
- `docs/play-store/` contains the release, privacy, QA and store-listing material.
