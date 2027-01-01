# TYPO·LOCK — Development Progress Report

**Report date:** 1 January 2027  
**Branch:** `chore/android-repo-cleanup`  
**Pull request:** [#18](https://github.com/P4rnt/Typo.Lock/pull/18)  
**Approved specification:** [PRODUCT_DESIGN_SPEC.md](PRODUCT_DESIGN_SPEC.md)

## Executive status

Development has started with **Phase A — Repository Baseline Audit**. The approved screen and implementation specification is committed. No broad feature rewrite has been started; the current priority is to stabilise the existing baseline and prevent regressions.

## Work completed in this pass

| Item | Status | Evidence |
|---|---|---|
| Product and screen specification | Complete | `docs/PRODUCT_DESIGN_SPEC.md` |
| PR #18 branch and merge state checked | Complete | PR is open and unmerged |
| Repository tree inventory | Complete | 312 tracked blobs inspected |
| Existing feature source inventory | Complete | Main feature modules and screen files enumerated |
| CI failure isolated | Complete | Debug build and lint pass; unit-test task fails |
| Route serialization test correction | Committed; CI pending | `RouteSerializationTest.kt` now calls generated serializers explicitly |
| Physical-device QA | Not started | Requires installation and testing on a real Android device |
| Production release build | Not verified | Must wait for CI R8 result and signing validation |

## Current code inventory

Existing source files already cover much of the approved screen scope:

- Onboarding: `GoalPage.kt`, `SessionPage.kt`, `PermissionsPage.kt`, `OnboardingScreen.kt`.
- Focus and app selection: `FocusScreen.kt`, `AppPickerSheet.kt`, `ModeSheets.kt`, `AllowlistRules.kt`.
- Blocker: `ActiveLockScreen.kt`, `FrictionPauseScreen.kt`, `SessionCompleteScreen.kt`, `TimerSessionScreen.kt`, `LockActivity.kt`.
- Habits: `HabitsScreen.kt`, `AddHabitSheet.kt`, `HabitDetailScreen.kt`.
- Planner: `PlannerScreen.kt`, `NewBlockSheet.kt`.
- Notes: `NotesListScreen.kt`, `TypewriterEditorScreen.kt`, `EditorViewModel.kt`.
- Profile/settings: `ProfileScreen.kt`, `InsightsScreen.kt`, `SettingsScreen.kt`, `BatteryGuideScreen.kt`.

Source presence does not prove full functional or visual completion. Remaining audit work is to map all routes, inspect each state and interaction, compare actual implementation with S00–S29, and record missing/partial/verified status.

## CI baseline and correction

The latest completed CI before the test correction had:
- Gradle wrapper validation: passed.
- Debug APK build: passed.
- Android lint: passed.
- Unit tests: failed.
- Unsigned release/R8 build: skipped because the test step failed.

The failure was in `app/src/test/java/com/typolock/app/RouteSerializationTest.kt`: generic `Json.encodeToString(...)` calls did not resolve the intended route serializer overloads. The test was changed to use `AppRoute.Focus.serializer()` and `AppRoute.NoteEditor.serializer()` explicitly.

**Validation after the correction:** GitHub Actions run [#212](https://github.com/P4rnt/Typo.Lock/actions/runs/53115157385) was queued/running at the time this report was written. Its final result must be checked before claiming the correction passed. Do not merge PR #18 until debug build, lint, unit tests and R8 release build all pass.

## Decisions and safeguards

- Existing multi-module Kotlin/Compose architecture remains in place.
- No Flutter/React Native migration or wholesale rewrite.
- Existing Room schema, migrations, local data, services and features must be preserved.
- minSdk 26 is approved as the target direction, but the current repository is minSdk 21. Before changing it, assess compatibility and installed-user impact; do not silently break upgrades.
- No production APK/AAB claim until release validation and signing are complete.
- No physical-device verification claim until actual device testing is recorded.

## Next execution order

1. Confirm CI run #212 and fix any remaining test/build failures.
2. Get debug, lint, unit tests and R8 release build green.
3. Audit route graph and map every actual route/file to S00–S29.
4. Create a verified screen status matrix: implemented, partial, missing, or needs redesign.
5. Test permission denial/skip/re-entry paths and blocker recovery before UI expansion.
6. Implement the highest-risk reliability fixes in small, isolated commits.
7. Continue screen-by-screen against the approved checklist.
8. Run automated and physical-device QA before release packaging.

## Current overall progress

The specification and baseline diagnosis are complete; baseline stabilisation is in progress. Feature implementation and physical-device verification are not yet complete. This report intentionally distinguishes committed work, source-level observations, CI-pending work and device-only validation.
