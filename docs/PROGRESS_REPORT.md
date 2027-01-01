# TYPO·LOCK — Development Progress Report

**Report date:** 1 January 2027  
**Branch:** `chore/android-repo-cleanup`  
**Pull request:** [#18](https://github.com/P4rnt/Typo.Lock/pull/18)  
**Approved specification:** [PRODUCT_DESIGN_SPEC.md](PRODUCT_DESIGN_SPEC.md)  
**Screen audit:** [SCREEN_IMPLEMENTATION_AUDIT.md](SCREEN_IMPLEMENTATION_AUDIT.md)

## Executive status

The approved product and screen specification is committed. The baseline repository cleanup and CI repair are complete. The screen-by-screen source audit is committed. Work is now moving from baseline verification into reliability and feature-completion phases. This is not a production release yet.

## Work completed

| Item | Status | Evidence |
|---|---|---|
| Product and screen specification | Complete | `docs/PRODUCT_DESIGN_SPEC.md` |
| Repository baseline cleanup | Committed | PR #18 |
| Architecture documentation | Committed | `docs/ARCHITECTURE.md` |
| Screen-to-source audit S00–S29 | Complete at source-audit level | `docs/SCREEN_IMPLEMENTATION_AUDIT.md` |
| Route serialization test correction | Validated | CI #214 and #215 pass |
| Debug APK CI build | Pass | CI #214 and #215 |
| Android lint | Pass | CI #214 and #215 |
| Unit tests | Pass | CI #214 and #215 |
| Unsigned release/R8 build | Pass | CI #214 and #215 |
| Physical-device QA | Not started / not evidenced | Requires real-device installation and test |
| Signed production APK/AAB | Not completed | Signing and release validation pending |

## Latest CI evidence

Both runs below completed successfully for commit `41ca7590007b8d68dfea28e7ab67072e9cac39c1`:

- [CI run #214](https://github.com/P4rnt/Typo.Lock/actions/runs/53115215574) — push.
- [CI run #215](https://github.com/P4rnt/Typo.Lock/actions/runs/53115219974) — pull request.

Successful steps: Gradle wrapper validation, debug APK build, lint, unit tests, unsigned release APK/R8 build, and debug artifact upload.

The uploaded debug artifact is attached to run #215 under the artifact name `typolock-debug`. It is a CI debug build, not a signed production release.

## Permission skip/reopen audit

Source inspection confirms that:
- Skip and “Continue without permissions” both persist `onboardingCompleted = true`.
- MainActivity observes the DataStore-backed settings Flow and switches to the main navigation shell after completion.
- Usage Access is not required for blocking; Accessibility is the actual blocker gate.
- Permission status refreshes when returning from Android Settings.
- SplashActivity has a fallback to open MainActivity if the reveal animation fails.

No source-level evidence currently proves that skipping a permission should prevent app entry. However, full lifecycle/UI instrumentation and physical-device tests have not been run. The asynchronous DataStore completion path has no explicit in-flight/error UI, so it remains a reliability test priority. If a real device still exits, a crash stack trace is required to distinguish an onboarding state issue from an unrelated startup crash.

## Additional implementation completed

- Connected the Focus Home Tower action to the existing Profile & Tower destination; it was previously a no-op callback. Commit: `b533d2c3a5b8b4098f552f5fda17b455a04a6df8`.
- Corrected the permission-page documentation to reflect the actual permission contract: Accessibility is required for blocking; Usage Access is optional for stats; notifications and exact alarms are optional.

CI for the Tower navigation change is running as [run #224](https://github.com/P4rnt/Typo.Lock/actions/runs/53134650244) and [run #225](https://github.com/P4rnt/Typo.Lock/actions/runs/53134653893). These runs have not yet completed at the time of this report update.

## Session lifecycle reliability change

A duplicate-finalization risk was identified: completion callbacks could race and award more than one Tower floor for a single session. `SessionManager.finalizeSession` now serializes finalization with a coroutine `Mutex`, requires the persisted Room row to still be `RUNNING`, and refuses to clear the active-session store when the corresponding Room row is missing. This makes repeated finalization calls idempotent within the active process and protects the completion side-effects from duplicate execution. Commit: `d10e5c9ec757a4235eebf948600b770a7aa4e73b`. CI run [#230](https://github.com/P4rnt/Typo.Lock/actions/runs/53137529165) is queued; compile, lint and tests are not yet verified for this change.

This guard does not yet prove crash-atomicity across Room and SharedPreferences, and it does not enforce the monthly Parachute quota. Those remain explicit follow-up work items.

## Latest reliability change

A source-level UX defect was found in the permission setup action: the “Enable permissions for app blocking” button previously sent users to Usage Access first, even though Usage Access is optional and Accessibility is the actual blocker gate. The action now opens the Accessibility disclosure/settings first, and the section label no longer implies Usage Access is required. Commit: `846cf394a5ca48483106ee2a47045a88f5e15dc6`.

CI for this code change passed in [run #220](https://github.com/P4rnt/Typo.Lock/actions/runs/53133404379) and [run #221](https://github.com/P4rnt/Typo.Lock/actions/runs/53133409701).

## Screen audit findings

The detailed S00–S29 matrix is in `docs/SCREEN_IMPLEMENTATION_AUDIT.md`. Key findings:
- Most major feature areas already have source implementations.
- Several specification screens are sheets/dialogs rather than distinct navigation routes.
- The inspected route graph does not contain a dedicated Habit Detail, Permission Health Centre or Privacy Centre route.
- Focus's Tower callback is currently a no-op placeholder.
- Notes autosave, Parachute quota, allowlist cap, planner overlap/consent, emergency exclusions and OEM permission return behavior still require targeted tests.

Source presence is not treated as proof of completion.

## Architecture and safeguards

- Preserve the current Kotlin + Jetpack Compose + multi-module architecture.
- Preserve Room schema/migrations and existing local user data.
- No Flutter/React Native rewrite.
- No cloud sync, ads, social feed or AI chatbot in the launch scope.
- minSdk 26 remains an approved direction, but the current baseline minSdk is 21; compatibility impact must be assessed before changing it.
- Permission denial must not block timer, notes, habits, planner or app launch.
- Strict Lock is a commitment/friction tool, not a tamper-proof security boundary.
- Do not claim device QA without physical-device evidence.

## Next implementation sequence

1. Add/strengthen onboarding state and relaunch lifecycle tests.
2. Verify independent permission denial and return paths.
3. Audit/fix blocker safety, session recovery and enforce the monthly Parachute quota.
4. Complete Focus mode editing, app selection limits and timer-only/blocker-active status.
5. Verify notes autosave error/process-death behavior and backup import rollback.
6. Complete habit/planner rules and navigation gaps.
7. Finish Tower, insights, privacy and settings states.
8. Run accessibility, reduced-motion, performance and real-device QA.
9. Validate signed APK/AAB, store policy disclosures and release workflow.

## Current overall progress

- Product specification: complete.
- Repository baseline and CI: green.
- Source-level screen audit: complete.
- Permission skip/reopen: source path looks correct; end-to-end verification pending.
- Feature completion: in progress; multiple screens remain partial or unverified.
- Physical-device QA: pending.
- Signed production release: pending.

This report distinguishes verified CI results from source inspection and device-only work.
