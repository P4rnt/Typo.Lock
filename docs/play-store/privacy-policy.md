# TYPO·LOCK Privacy Policy

_Effective date: 23 December 2026_
_Last updated: 23 December 2026_

TYPO·LOCK ("the app") is developed by _TODO: developer/owner name_.
This policy explains, plainly, what the app does with information.
Short version: **TYPO·LOCK works 100% on your phone. We collect nothing,
share nothing, and have no servers.**

## What the app stores (only on your device)

- Your focus modes, allowlist/blocklist choices, sessions and tower floors
- Your habits, habit logs, streaks and freezes
- Your planner events and Auto-Block schedules
- Your notes, tags and word counts
- Your settings (theme, sounds, haptics, name for your profile card)

This data is stored locally (Room database + DataStore) and is excluded
from cloud backup and device-transfer by the app's backup rules.

## What the app can see (only while you use blocking)

- **Foreground app package name.** To pause blocked apps during a focus
  session, TYPO·LOCK uses an Android AccessibilityService that observes
  window-change events and reads only the package name of the app that
  just came to the foreground.
- The service **never** reads screen content, text, messages, photos,
  passwords or notifications from other apps
  (`canRetrieveWindowContent` is disabled in the service configuration).
- Package names are processed on-device to make the block/allow decision
  and are not transmitted anywhere.

## Permissions and why

| Permission | Purpose |
|---|---|
| Usage access | Check blocking-permission status and on-device focus insights |
| Accessibility service | Detect when a blocked app is opened during a session |
| Notifications | Session timer, Auto-Block heads-up and reminder notifications |
| Exact alarms | Start Auto-Block sessions at the scheduled time (WorkManager fallback if not granted) |
| Foreground service | Keep the session timer alive while the phone is locked |
| Vibrate | Haptic feedback you can switch off in Settings |

You can revoke any permission at any time in Android Settings →
TYPO·LOCK. The app degrades gracefully: sessions still run as timers
without blocking.

## Sharing and export

Nothing is shared automatically. The only way data leaves the app is when
**you** explicitly tap Export/Share (JSON backup, tower share image, note
PDF/Markdown). Files you share go through the Android share sheet to the
app *you* choose.

## Data collection by the developer

None. TYPO·LOCK has no accounts, no analytics, no advertising SDKs, no
crash-reporting SDKs and makes no network requests. We cannot see, sell
or disclose your data because we never receive it.

## Deleting your data

Settings → Privacy & Data → **Delete everything** permanently wipes the
local database and=settings and reseeds the app to its first-run state.
Uninstalling the app removes all remaining app data.

## Children

TYPO·LOCK is a general productivity tool aimed at users aged 13 and
over. It is not directed at children and does not knowingly collect data
from anyone (it collects no data at all).

## Changes to this policy

If we ever add accounts, sync or analytics, this policy will be updated
and the effective date above will change *before* the new version ships.

## Contact

Questions: _TODO: support email_ · _TODO: website URL_

---

_Hosting note (remove before publishing): publish this file at a public
URL (e.g. GitHub Pages) and paste that URL into Play Console → App
content → Privacy policy. The URL must match the policy served to users._
