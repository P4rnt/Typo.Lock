# Data Safety form — TYPO·LOCK (Phase 13)

Answers for Play Console → Policy → Data safety. TYPO·LOCK has **no
backend, no analytics, no ads** — all processing is on-device.

## Summary answers

| Question | Answer |
|---|---|
| Does your app collect or share any user data? | **No data collected, no data shared** (developer-collected = none; see nuances below) |
| Is data encrypted in transit? | Not applicable — app makes zero network calls |
| Can users request data deletion? | Yes — in-app: Settings → Delete everything (wipes local DB + settings and reseeds) |

## Data types handled on-device (not collected by developer)

| Data type (Play category) | Why the app touches it | Leaves device? |
|---|---|---|
| Foreground app package name (AccessibilityService, window-state events only) | Decide whether a blocked app is open during a session | Never read for content, never stored remotely, never transmitted |
| Installed app list (package name + label) | User picks allowlist/blocklist ("Suitcase") | No |
| App usage access (UsageStats permission) | Permission status checks + focus insights on-device | No |
| Notes, habits, planner events, focus sessions, settings (incl. display name) | Core local features (Room + DataStore) | No — only if the *user* taps Export/Share, via Android share sheet under their control |
| Notifications content (own app only) | Session/Auto-Block reminders | No |

## Declarations

- **Ads**: none. No ad SDKs.
- **Analytics/crash reporting**: none in MVP (no Firebase/Crashlytics).
- **Accounts**: none — no sign-in, no account data.
- **Location**: not accessed.
- **Accessibility API**: used for `typeWindowStateChanged` only; config sets
  `canRetrieveWindowContent=false`, `canPerformGestures=false`. Prominent
  disclosure shown in onboarding (before the system settings intent) and in
  Settings → Permissions; mirrored in the store listing.
- **Foreground service**: `specialUse` (`focus_session_timer`) — keeps the
  session timer/notification alive during a lock; declared so in manifest
  with the `android.app.special_use_fgs_type` property.
- **Exact alarms**: `SCHEDULE_EXACT_ALARM` for Auto-Block start times, with
  WorkManager fallback when not granted.
- **Backup**: `allowBackup` rules exclude all databases/files from cloud
  backup and device transfer (`data_extraction_rules.xml`) — user data is
  device-local by default; export is explicit and user-initiated.
- **Children**: target audience 13+ (productivity tool); content rating
  questionnaire answers in `listing.md`.

## Reviewer notes (paste into Play Console "notes for review")

> TYPO·LOCK is an offline focus/habit app. The AccessibilityService is
> essential to its core purpose (pausing blocked apps during focus
> sessions). It observes window-state changes only and reads the foreground
> package name; `canRetrieveWindowContent` and `canPerformGestures` are
> false. A prominent disclosure dialog explains this in-app before the
> system Accessibility settings are opened (Onboarding → Permissions page,
> and Settings → Permissions). No data is collected or shared; there are
> no accounts, ads, or analytics SDKs. To test: complete onboarding
> (3 pages), enable Usage Access + Accessibility when prompted, set a
> 5-minute Study session with any app blocklisted, open that app.
