# TYPO·LOCK — Screen Implementation Audit

**Date:** 1 January 2027  
**Branch:** `chore/android-repo-cleanup`  
**Baseline:** `41ca7590007b8d68dfea28e7ab67072e9cac39c1`  
**Specification:** [PRODUCT_DESIGN_SPEC.md](PRODUCT_DESIGN_SPEC.md)

This is a source-level audit. A screen is not marked fully verified merely because a Kotlin file exists. Runtime, device, permission, accessibility and persistence checks remain separate.

## Status legend

- **Present / partial:** source exists, but the full approved interaction/state/visual criteria are not yet proven.
- **Missing route:** no distinct destination or complete navigation path found in the inspected route graph.
- **Needs verification:** source-level implementation exists; automated/device evidence is still required.

## S00–S29 matrix

| ID | Screen | Source / route evidence | Audit status |
|---|---|---|---|
| S00 | Splash and Cinematic Reveal | `SplashActivity.kt`, `ui/splash/CinematicReveal` | Present; fallback exists; cold/warm launch and reduced-motion QA pending |
| S01 | Onboarding Goal | `GoalPage.kt`, hosted by `OnboardingScreen.kt` | Present; visual/selection QA pending |
| S02 | Onboarding Default Session | `SessionPage.kt`, hosted by `OnboardingScreen.kt` | Present; boundary validation pending |
| S03 | Onboarding Permission Choice | `PermissionsPage.kt` | Present; optional continuation source path exists; device QA pending |
| S04 | Focus Home | `FocusScreen.kt`, `AppRoute.Focus` | Present; timer-only vs blocker-active status needs end-to-end verification |
| S05 | Suitcase / Allowlist | `AppPickerSheet.kt`, `AllowlistRules.kt` | Partial; 5-app cap and persistence need tests |
| S06 | Blocklist Picker | `AppPickerSheet.kt` | Partial; distinct screen/flow not proven |
| S07 | Focus Mode Editor | `ModeSheets.kt` | Partial; all approved editing states need audit |
| S08 | Active Lock | `ActiveLockScreen.kt`, `LockActivity.kt` | Present; emergency/system exclusions and process recovery need device QA |
| S09 | Friction Pause | `FrictionPauseScreen.kt` | Present; configured package pass behavior needs tests |
| S10 | Parachute / Emergency Exit | `LockViewModel.kt`, lock screen | Partial; monthly quota atomicity and all-entry-point reachability need tests |
| S11 | Session Complete | `SessionCompleteScreen.kt` | Present; session/floor/habit side effects need tests |
| S12 | Habits Home | `HabitsScreen.kt`, `AppRoute.Habits` | Present; week-start and freeze rules need tests |
| S13 | Add/Edit Habit | `AddHabitSheet.kt` | Present; edit and validation states need audit |
| S14 | Habit Detail | `HabitDetailScreen.kt` | Present; navigation route not found in inspected `AppRoute`; wiring incomplete/unverified |
| S15 | Planner Day | `PlannerScreen.kt`, `AppRoute.Plan` | Present; day view and conflict behavior need audit |
| S16 | Planner Week | `PlannerScreen.kt` | Partial; separate week route/state not found |
| S17 | Planner Month | `PlannerScreen.kt` | Partial; month grid and navigation need audit |
| S18 | Planner Event Editor | `NewBlockSheet.kt` | Present; consent, overlap and edit states need tests |
| S19 | Notes Home | `NotesListScreen.kt`, `AppRoute.Write` | Present; search/filter/empty states need audit |
| S20 | Typewriter Editor | `TypewriterEditorScreen.kt`, `AppRoute.NoteEditor` | Present; autosave failure/process-death behavior needs tests |
| S21 | Profile / Tower | `ProfileScreen.kt`, `AppRoute.Profile` | Partial; Tower click in Focus currently has an empty callback |
| S22 | Insights | `InsightsScreen.kt` | Present; chart text alternatives and permission-denied states need audit |
| S23 | Settings | `SettingsScreen.kt`, `AppRoute.Settings` | Present; permission management exists; full interaction QA pending |
| S24 | Permission Health Centre | permission dialog in Settings + `Permissions.kt` | Partial; standalone health-centre destination not found |
| S25 | Battery & Autostart Guide | `BatteryGuideScreen.kt` | Present; OEM-specific steps require device verification |
| S26 | Backup / Import / Export | Settings + profile ViewModel | Present; malformed import, rollback and migration safety need tests |
| S27 | Privacy Centre / Delete Data | Settings delete flow | Partial; standalone privacy centre route not found; deletion semantics need audit |
| S28 | Widgets | widget receivers/provider files and widget data package | Present; real launcher/device refresh QA pending |
| S29 | System States and Dialogs | distributed across features | Partial; needs a consolidated state/error/accessibility audit |

## Permission skip/reopen source audit

### Verified from source

1. `MainActivity` observes `SettingsRepository.settings` with `collectAsStateWithLifecycle`.
2. While `onboardingCompleted == false`, the onboarding flow is displayed. Once it becomes true, the composition switches to `TypoLockNavHost`.
3. `OnboardingViewModel.finishSkipping()` persists `onboardingCompleted = true` using the settings repository.
4. `PermissionsPage` exposes **Continue without permissions** when Accessibility is not enabled and calls `onNotNow`; the onboarding shell maps this to `finish()`.
5. `PermissionChecker.checkAll` catches permission-check failures and returns safe false values.
6. `PermissionStatus.hasBlockingPermissions` is based on Accessibility only. Usage Access is optional for blocking, matching the documented product rule.
7. Returning from Android Settings refreshes permission status on lifecycle `ON_RESUME`.
8. `SplashActivity` has a four-second fallback to MainActivity if the cinematic reveal does not finish.

### Risk / unresolved

- `finish()` and `finishSkipping()` launch asynchronous DataStore writes. The UI remains on onboarding until the settings Flow emits the persisted value. This is normally correct, but there is no explicit in-flight/duplicate-submit guard or visible persistence failure state.
- Source inspection cannot prove OEM Settings return behavior, process recreation, corrupted DataStore recovery, or installation-specific crash behavior.
- The repository's existing test covers `finishSkipping()` persistence, but not the complete Compose navigation transition, relaunch after denial, or lifecycle return from Settings.
- No source-level evidence found that permission denial itself should block app entry. If the reported device still closes after relaunch, collect the crash stack trace / Logcat and test the actual APK; do not infer that permission skip is the only cause.

### Next reliability work

1. Add a deterministic onboarding state transition test covering skip and normal finish.
2. Add UI/instrumentation coverage for skip → Focus Home → force-stop → relaunch.
3. Test Accessibility denied, Usage Access denied, notifications denied, and exact alarm denied independently.
4. Verify Android Settings return and OEM fallback on a physical device.
5. Add persistence failure/loading feedback only if repository behavior or tests demonstrate a real failure mode.

## Navigation findings

The inspected type-safe route graph currently declares Focus, Habits, Plan, Write, Profile, Settings and NoteEditor. The screen specification includes more granular destinations (Habit Detail, Focus Mode Editor, Planner views, Permission Health Centre, Privacy Centre, etc.). Some are implemented as sheets/dialogs; separate route coverage is not established. Focus's Tower callback is currently a no-op placeholder.

## Build evidence

GitHub Actions run [#214](https://github.com/P4rnt/Typo.Lock/actions/runs/53115215574) and PR run [#215](https://github.com/P4rnt/Typo.Lock/actions/runs/53115219974) completed successfully at baseline SHA `41ca7590007b8d68dfea28e7ab67072e9cac39c1`. Debug build, lint, unit tests and unsigned release/R8 check all passed. This does not establish signed release readiness or physical-device QA.

## Priority order

1. Permission/onboarding lifecycle and launch reliability.
2. Blocker safety, session recovery and Parachute invariants.
3. Focus selection/mode editing and timer-only status.
4. Notes autosave durability and backup/import rollback.
5. Habit/planner business rules and missing navigation.
6. Tower/Insights/Settings/Privacy states.
7. Widgets, accessibility, reduced motion, performance and Play release.
