# TYPO·LOCK — Product, Screen Design & Implementation Specification

**Status:** Approved product defaults; design specification baseline  
**Version:** 1.0-draft for screen review  
**Repository:** `P4rnt/Typo.Lock`  
**Branch:** `chore/android-repo-cleanup`  
**Scope:** Documentation only. No application code is changed by this specification.

> This document is the single source of truth for product behaviour, screen composition, navigation, permission states, acceptance criteria and implementation order. Existing source code is not assumed to be correct merely because a feature is present; every item must pass the acceptance criteria and device QA.

---

## 0. Product contract

TYPO·LOCK is a native, offline-first Android focus instrument combining:
1. Focus timer and user-configured app blocking.
2. Habits and streak tracking.
3. Day/week/month planner with optional Auto-Block.
4. Typewriter-style notes and writing workspace.

The product should feel like a calm physical instrument: tactile, precise, private and quick. It must never shame the user or pretend that a timer is proof that apps were blocked.

### Non-negotiable behaviour
- Denying or skipping Usage Access or Accessibility permission must never prevent entry to the app.
- Notes, planner, habits, settings and timer-only focus sessions must remain usable without blocker permissions.
- Permission setup is optional, explicit and reversible. Permission status can be revisited from Settings.
- No permission onboarding loop, blank dead-end page, crash or launch lock after a user skips.
- AccessibilityService is used only for the user-configured app-blocking feature, with narrow deterministic package matching. It must not inspect window content.
- Emergency calling, system safety surfaces, dialer, alarms and essential system apps must never be blocked.
- Parachute remains visible and reachable during a lock. Strict Lock is a commitment/friction mode, not an unbreakable security boundary.
- User data is stored locally. No account, cloud sync, social feed, ads or AI chatbot in launch scope.
- A completed timer and an active blocker are reported as separate states.
- All critical data writes must be transactional or recoverable; notes autosave must not silently lose text.

## 1. Locked technology and platform decisions

| Area | Decision | Why |
|---|---|---|
| Language | Kotlin | First-class Android APIs, type safety, coroutines and Compose support |
| UI | Jetpack Compose + Material 3 components | Native UI, consistent adaptive layouts and accessible semantics |
| Architecture | Existing multi-module, feature-oriented Clean Architecture + MVVM/UDF | Keep domain rules testable and feature ownership clear |
| Persistence | Room | Structured local data, relations, migrations and searchable notes |
| Preferences | DataStore | Small durable settings and onboarding state |
| Async/state | Coroutines + Flow | Lifecycle-aware data streams and cancellation |
| Deferred work | WorkManager | Retryable reminders and maintenance; not a precise clock |
| Exact schedules | AlarmManager where justified | Planner events requiring precise start reminders |
| Blocking | AccessibilityService, package/window-state events only | Detect foreground package for explicit user-selected rules |
| Widgets | Jetpack Glance | Native Android home-screen widgets |
| Build | Gradle Kotlin DSL, version catalog, R8 | Reproducible builds and optimized release |
| CI | GitHub Actions | Build, lint, unit test and release validation |
| Dependency injection | Keep existing manual wiring for now | Avoid a migration without a demonstrated dependency-graph need |
| Backend | None in launch scope | Offline-first privacy and lower operational complexity |
| Minimum Android | **26 (Android 8.0) is the approved product target** | Reduce legacy compatibility burden; validate impact before changing Gradle |
| Target Android | API 36 or higher, following current Play requirements | Platform compatibility and Play submission |
| App ID | `com.typolock.app` | Preserve installed identity |

**Compatibility note:** The current repository README reports minSdk 21. Raising it to 26 is a product decision, not a performance optimisation by itself. Before changing it, audit installed-user impact, dependency requirements and whether an existing release has users on API 21–25. If compatibility would be broken, retain 21 for the next compatible release and revisit only with an explicit migration decision.

### Existing module ownership

- `:app`: manifest, application, activities, navigation, app-level dependency wiring.
- `:core:common`: shared state and primitives.
- `:core:designsystem`: theme, typography, icons, tokens and reusable components.
- `:core:database`: Room entities, DAOs, schema and migrations.
- `:domain`: models, repository contracts and pure business rules.
- `:data`: local repository implementations, DataStore, export/import, reminders and widgets.
- `:core:platform`: Android permission adapters, AccessibilityService, foreground service, app discovery and feedback.
- `:feature:onboarding`, `:feature:focus`, `:feature:blocker`, `:feature:habits`, `:feature:planner`, `:feature:notes`, `:feature:profile`: user-facing Compose screens and ViewModels.

Do not create a parallel architecture or duplicate repositories. Extend existing ownership only where the current code audit proves it is necessary.

---

## 2. Visual identity and design system

### 2.1 Design language: Analog Tactile Minimalism
Physical typewriter/keycap cues, precise instrument markings, generous negative space, restrained orange accents and clear hierarchy. The interface should look designed, not like a generic AI dashboard.

### 2.2 Colour tokens

| Token | Light / Warm Paper | Dark / Carbon Ink |
|---|---|---|
| Background | `#F4F3EE` | `#0E0E10` |
| Surface | `#FFFFFF` | `#1A1A1D` |
| Primary accent | `#FF4D00` | `#FF5E1A` |
| Main text | `#141414` | `#F5F5F7` |
| Secondary text | muted warm grey | cool muted grey |
| Border | `#E5E4DF` | dark neutral separator |
| Success | accessible green token | accessible green token |
| Warning/error | accessible semantic tokens | accessible semantic tokens |

Do not introduce arbitrary screen-specific accent colours. Semantic colours are reserved for success, warning, error and status.

### 2.3 Typography
- Space Grotesk: display and screen headings.
- Plus Jakarta Sans: body, labels and controls.
- JetBrains Mono: timer, numeric values and technical metadata.
- Courier Prime: typewriter editor and selected writing surfaces.
- Provide system fallback fonts and test Hindi/Devanagari glyph coverage before declaring language support complete.

### 2.4 Geometry and interaction
- 4dp base spacing grid.
- 20dp default horizontal screen inset; responsive on compact widths.
- 16dp standard card radius; use smaller radii for keycaps and chips.
- 48dp minimum interactive target, including icon-only actions.
- Primary CTA height 56dp unless constrained by widget or compact layout.
- Icon stroke approximately 2dp with consistent optical sizing.
- Use elevation sparingly; prefer surface contrast and hairline borders.
- Respect edge-to-edge insets, IME insets, display cutouts and gesture navigation.

### 2.5 Motion and feedback
- Button press: 120ms.
- Tab transition: 200ms fade-through.
- Detail transition: 300ms.
- Sheet transition: 290ms.
- Lock reveal: 350ms ease-out.
- Breathing animation: 4s inhale / 4s exhale, with reduced-motion static alternative.
- Sound and haptics default OFF or respect existing approved settings; always respect system silent/haptic settings.
- No animation may delay a critical permission, emergency or navigation action.

### 2.6 Logo and iconography
Keycap + open padlock + orange cursor. Maintain a vector master and derive adaptive launcher foreground, monochrome themed icon, splash mark and share-card watermark from the same geometry. Keep logo clear at small sizes; do not put fine text inside the mark.

---

## 3. Navigation and global shell

### Primary navigation
Bottom navigation has four destinations:
1. **Focus**
2. **Habits**
3. **Plan**
4. **Write**

Profile/settings is opened from the top-bar avatar or profile affordance. Detail screens use a standard top app bar with back navigation. Do not add a fifth bottom destination.

### Global shell rules
- Preserve scroll position and meaningful state when switching primary tabs.
- Back returns to the previous logical destination, not always to Focus.
- Sheets dismiss with Back and outside tap unless an unsaved destructive action is in progress.
- Deep links from widgets open the correct destination and item.
- If an active lock exists, normal app navigation must not accidentally end the session.
- Show one consistent permission-health banner when relevant; do not stack multiple permission warnings.
- Use snackbars for reversible confirmations, dialogs for destructive/irreversible actions, and sheets for short creation/edit forms.

---

## 4. Screen-by-screen specification

Each screen definition includes purpose, content, primary interactions, required states and acceptance criteria. Screen IDs are stable references for design, development and QA.

### S00 — Splash and Cinematic Reveal
**Purpose:** Establish brand and transition into the app without delaying use.

**Composition**
- Full-screen Carbon Ink background.
- Centered keycap-lock logo; orange cursor/key press is the signature motion.
- First launch: full reveal, target about 1.8s. Returning launch: quick reveal, target about 0.9s.
- Tap anywhere on the non-interactive reveal area to skip.
- Reduced-motion mode: short opacity transition/static mark.
- Status/navigation bars match theme; edge-to-edge safe areas.

**Logic**
- Determine first launch from durable onboarding completion state, not an in-memory flag.
- Never wait for Usage Access or Accessibility permission.
- Route completed users to last valid destination or Focus; route first-time users to S01.

**States:** first launch, returning launch, reduced motion, skip, process recreation.

**Acceptance**
- Cold start has no blank frame or crash.
- Skip works immediately.
- Returning launch does not replay full onboarding.
- Permission denial does not affect routing.

### S01 — Onboarding: Goal
**Purpose:** Capture intent and choose a useful starting preset.

**Composition**
- Editorial headline with typewriter reveal.
- Goal cards: Study, Work, Reduce Distraction, Build Routine, Custom.
- Single clear selection state; Continue and Skip.
- Calm explanatory copy; no guilt-based messaging.

**Interactions**
- Select one primary goal.
- Continue stores the goal and recommends a session preset.
- Skip stores a neutral default and proceeds.

**States:** unselected, selected, returning/re-entry, skip.

**Acceptance**
- Selection persists after process death.
- Skip always advances.
- Goal is not used for ads, profiling or remote analytics.

### S02 — Onboarding: Default Session
**Purpose:** Choose a safe first focus session.

**Composition**
- Preset duration choices (e.g. 25, 50, 90 minutes) and custom duration.
- Mode preview (Study/Work/Sleep/Custom where appropriate).
- Sound preview with explicit mute state.
- Short explanation that blocking requires optional permissions.

**Interactions**
- Choose duration and mode.
- Preview sound only after a deliberate tap.
- Continue or Skip.

**States:** default preset, custom invalid duration, sound disabled, skip.

**Acceptance**
- Invalid duration cannot start a session.
- Skip selects a safe default.
- No permission request is triggered from this screen.

### S03 — Onboarding: Permission Choice
**Purpose:** Explain optional capabilities and let user continue safely.

**Composition**
- Separate cards for Usage Access and Accessibility.
- Each card states what it enables, what data is observed, and why it is requested.
- Primary action: Enable (opens relevant Android Settings screen).
- Secondary action: Continue without permissions.
- “Set up later in Settings” helper text.

**Logic**
- Accessibility prominent disclosure must be shown before opening system settings, with affirmative consent.
- Usage Access and Accessibility are independent; never assume one grants the other.
- On return to app, refresh live permission state in ON_RESUME.
- If denied or skipped, route to timer-only Focus Home.
- Notifications/exact alarm prompts are deferred until the related feature is used.

**States:** both off, one granted, both granted, denied, settings unavailable, return from settings.

**Acceptance**
- Every path reaches S04 or Focus Home.
- No repeated forced prompt.
- No dead end when Android Settings cannot resolve an intent.
- User can change permission later from Settings.

### S04 — Focus Home
**Purpose:** Main launch surface and focus-session setup.

**Composition**
- Top bar: greeting/date and profile avatar.
- Mode selector chips.
- Large tactile rotary duration dial with numeric duration and snap markings.
- Preset duration chips as accessible alternative to dial.
- Primary Start Focus button.
- Compact status line: blocker ready / timer-only / permission attention.
- Active-session card if a session is already running.
- Optional compact today summary; avoid dashboard overload.

**Interactions**
- Rotate dial or select preset.
- Choose mode.
- Start session.
- Open app selection/mode editor from contextual actions.
- Resume active session.

**States:** ready with blocker, timer-only, no modes, active session, permission revoked, app list unavailable.

**Acceptance**
- Dial and preset chips produce the same duration state.
- TalkBack exposes adjustable range and value.
- Start confirms session summary if needed; it never falsely claims apps are blocked when permissions are absent.
- Session start is idempotent; double tap cannot create duplicate sessions.

### S05 — App Selection: Suitcase / Allowlist
**Purpose:** Define apps allowed during a focus session.

**Composition**
- Search field.
- Installed launchable apps with icon, app name and selected state.
- Selected count and limit indicator.
- Selected apps section.
- Clear explanation: these are allowed apps during lock, not the blocked list.
- Limit: maximum five apps (existing product rule).

**Interactions**
- Add/remove apps.
- Search and clear search.
- Save selection.
- Shake/feedback on attempt to exceed limit, with accessible text alternative.

**States:** loading, empty app list, no search results, at limit, selection saved, app no longer installed.

**Acceptance**
- System/essential apps are protected from unsafe selection.
- Selection survives app restart.
- App discovery uses Android package visibility rules.
- Limit feedback is not haptic-only.

### S06 — Blocklist Picker
**Purpose:** Choose apps to block during a session.

**Composition**
- Search and alphabetical app list.
- App icon/name and selected checkbox.
- Selected count.
- Clear note that system/emergency apps are excluded automatically.
- Empty default state; no app is silently blocklisted.

**Interactions**
- Add/remove apps.
- Select all only if safe and clearly scoped; never include protected system packages.
- Save.

**States:** loading, empty, no results, selected, removed/uninstalled package.

**Acceptance**
- User controls the list.
- Protected apps cannot be added.
- List is persisted and mode-scoped where configured.
- Blocking does not start merely because a list was edited.

### S07 — Focus Mode Editor (Create / Edit / Delete)
**Purpose:** Configure reusable focus profiles.

**Composition**
- Mode name and icon.
- Duration default.
- Strict Lock toggle.
- Friction style selector (breathing / puzzle / simple pause where supported).
- Allowed apps and blocked apps entry points.
- Save CTA and contextual delete action.

**Interactions**
- Create, edit, duplicate only if supported, delete with confirmation.
- Validate non-empty unique mode name.
- Preview mode summary.

**States:** create, edit, validation error, delete confirmation, default mode protected.

**Acceptance**
- Changes are transactionally persisted.
- Deleting a mode does not delete historical sessions.
- A currently active session keeps its captured configuration snapshot.

### S08 — Active Lock
**Purpose:** Show active focus commitment and blocker status.

**Composition**
- Large AMOLED-style countdown ring.
- Remaining time in JetBrains Mono.
- Mode name and session status.
- Allowed-app suitcase dock.
- Status label differentiates “Blocking active” from “Timer only”.
- Parachute control always visible and reachable.
- Small calm rotating quote, never guilt-based.

**Interactions**
- Open allowed app if permitted.
- Open Parachute flow.
- Pause/end only where current mode policy allows.
- Return to app without stopping session.

**States:** blocker active, timer-only, permission revoked mid-session, service unavailable, session recovery, session completed.

**Acceptance**
- Timer survives process death using persisted start/end timestamps.
- UI does not depend on a continuously running in-memory timer.
- Revoked permission changes state clearly and safely.
- Emergency/system apps remain exempt.
- Session status never reports blocker active unless service/permission health supports it.

### S09 — Friction Pause
**Purpose:** Add a short intentional pause before leaving a non-strict focus session.

**Composition**
- Calm breathing circle or simple math prompt.
- Clear explanation that this is a friction step, not a security wall.
- Continue focus / use allowed exit action.
- Accessible text alternative for animation.

**Logic**
- Non-strict mode may use friction.
- Strict mode uses its configured commitment behaviour; never claim it is impossible to exit.
- Avoid unbounded loops or inaccessible puzzle gates.

**States:** breathing, puzzle, reduced motion, app switch, interrupted.

**Acceptance**
- User can complete the defined friction action.
- No emergency or system function is blocked.
- Animation respects reduced-motion settings.

### S10 — Parachute / Emergency Exit
**Purpose:** Provide a reliable, explicit escape from a focus session.

**Composition**
- Always reachable from Active Lock.
- Press-and-hold interaction with visible progress ring and clear label.
- Explain remaining monthly uses and reset date.
- Confirm only when needed; do not hide the escape behind several nested screens.

**Logic**
- Approved default: two uses per calendar month.
- Reset at local calendar month boundary.
- Persist use atomically to prevent double-spend.
- Strict Lock does not remove Parachute.

**States:** available, holding, cancelled hold, completed, monthly limit reached, clock/timezone change.

**Acceptance**
- Hold can be cancelled.
- Completed exit reliably ends or safely releases blocker.
- Emergency system actions remain outside this quota.
- Counter cannot be bypassed by app process restart.

### S11 — Session Complete
**Purpose:** Close a session and reinforce useful progress.

**Composition**
- Completion mark, elapsed focus time and mode.
- Clear distinction between planned and actual duration.
- Habit completion prompt if a linked habit exists.
- “Write a quick note” / brain-dump shortcut.
- Return to Focus CTA.

**Interactions**
- Confirm linked habit tick.
- Open new note.
- Dismiss and return.

**States:** completed, ended early, interrupted/recovered, habit already logged.

**Acceptance**
- A session is finalized exactly once.
- Tower floor increments only once for a completed session, per approved rule.
- Hours focused use actual completed minutes.
- Brain-dump deep link opens the intended note/editor without duplicate records.

### S12 — Habits Home
**Purpose:** Daily habit overview and progress.

**Composition**
- Date and daily completion summary.
- Habit rows with icon, title, target and check/stepper.
- 12-week heatmap with legend.
- Streak summary.
- Add habit CTA.
- Empty-state guidance for first habit.

**Interactions**
- Check/uncheck.
- Stepper for count/duration targets.
- Swipe-to-check and long-press reorder only if discoverable and accessible.
- Tap row to S14 Habit Detail.

**States:** no habits, due today, completed, skipped, reminder disabled, loading/error.

**Acceptance**
- Every action has a visible and TalkBack-readable equivalent.
- Duplicate log writes are prevented.
- Heatmap includes numeric/label redundancy, not colour alone.

### S13 — Add / Edit Habit
**Purpose:** Define a habit and its completion rule.

**Composition**
- Name, icon and colour token.
- Repeat schedule (daily or selected weekdays).
- Target type: checkbox, count or duration.
- Optional reminder.
- Optional focus-session link.
- Save CTA.

**Interactions**
- Validate title and target.
- Select weekdays.
- Set reminder time; request notification permission only when needed.
- Edit or archive/delete with confirmation.

**States:** create, edit, validation, reminder permission denied, deleted.

**Acceptance**
- Target type has an explicit completion rule.
- Reminder scheduling survives reboot and timezone changes.
- Editing a habit does not corrupt prior logs.

### S14 — Habit Detail
**Purpose:** Understand one habit’s history and maintain it.

**Composition**
- Habit identity and current streak.
- Today progress stepper/check.
- 30-day history.
- 12-week heatmap or compact history.
- Freeze status and usage.
- Edit and delete/archive actions.

**Interactions**
- Update today progress.
- Use weekly freeze where eligible.
- Edit details.
- Delete/archive with confirmation.

**States:** new habit, no history, active streak, broken streak, freeze available/used.

**Acceptance**
- Streak calculations follow the approved Monday-start and timezone rules.
- One freeze per habit per ISO week.
- Freeze does not create a fake completion log.

### S15 — Planner: Day View
**Purpose:** Plan the current day and see scheduled blocks.

**Composition**
- Date navigation.
- Vertical timeline with current-time marker.
- Event cards with time, title and category.
- Auto-Block indicator for events that have consent.
- Add block CTA.

**Interactions**
- Previous/next day; tap date to date picker.
- Create/edit event.
- Toggle Auto-Block consent for a specific event.
- Tap event for details.

**States:** empty day, event list, overlapping event warning, missed event, exact-alarm permission unavailable.

**Acceptance**
- Overlap is surfaced before save.
- Approved overlap policy: warn and give the earlier-created event priority; do not silently create two simultaneous blocker sessions.
- Current-time marker refreshes without rebuilding the entire screen.
- Events remain visible when exact alarm permission is denied.

### S16 — Planner: Week View
**Purpose:** Compare workload and events across a week.

**Composition**
- Monday-first week strip.
- Day columns or responsive agenda list on compact screens.
- Event density and selected-day preview.
- Add block action.

**Interactions**
- Navigate week.
- Select day to open S15.
- Open/edit event.
- Change week range.

**States:** empty week, dense schedule, overlapping events, locale/timezone change.

**Acceptance**
- Week always begins Monday.
- Small screens fall back to readable agenda layout; no horizontal clipping.

### S17 — Planner: Month View
**Purpose:** High-level monthly planning.

**Composition**
- Month grid with accessible event dots/counts.
- Selected-day agenda preview.
- Previous/next month.
- Add event action.

**Interactions**
- Select date.
- Navigate month/year.
- Jump to today.

**States:** empty month, events on day, month boundary, leap year.

**Acceptance**
- Dates are correct across leap years and timezone changes.
- Event dots have spoken descriptions and are not colour-only.

### S18 — Planner Event Editor
**Purpose:** Create or update a scheduled block.

**Composition**
- Title, date, start/end time.
- Category.
- Optional repeat rule (only supported patterns exposed).
- Auto-Block toggle with explicit explanation and consent.
- Conflict warning area.
- Save/delete actions.

**Interactions**
- Validate end after start.
- Choose recurrence.
- Enable Auto-Block only after disclosure and explicit toggle.
- Delete with confirmation.

**States:** create, edit, overlap, exact-alarm permission off, recurrence, invalid time.

**Acceptance**
- Auto-Block never starts without stored user consent.
- Exact Alarm denial shows a truthful fallback; WorkManager is not presented as exact.
- Reboot reschedules eligible events.
- DST/timezone changes do not duplicate or lose events.

### S19 — Notes Home
**Purpose:** Writing workspace and note library.

**Composition**
- “Write” heading and New Note CTA.
- Search field.
- Pinned notes.
- Recent notes list with title, preview and modified time.
- Tag filters.
- Empty state with a single clear start-writing CTA.

**Interactions**
- Create/open note.
- Search full text.
- Pin/unpin.
- Filter tags.
- Export selected note or all notes.

**States:** empty, search no results, pinned, many notes, database error.

**Acceptance**
- Search uses local index and does not upload note text.
- List scrolling remains smooth for large collections.
- Deleting a note requires confirmation or an undo path.

### S20 — Typewriter Editor
**Purpose:** Signature writing experience.

**Composition**
- Warm paper page on light theme; dark paper surface on dark theme.
- Comfortable page margins and readable line length.
- Courier Prime writing surface with visible cursor.
- Minimal top bar: back, title, save state, overflow.
- Bottom/keyboard-aware toolbar: formatting actions only if genuinely implemented.
- Optional sound/haptic feedback controlled by settings.
- Tag entry in metadata/overflow, not permanently occupying editor space.

**Interactions**
- Edit title and body.
- Autosave with debounced writes and explicit saved/saving/error indicator.
- Undo/redo only if supported by a reliable edit history.
- Tag, pin, export to Markdown/PDF.
- Back navigation flushes pending save.

**States:** new note, existing note, saving, saved, save failure, keyboard open, large font, empty body, export.

**Acceptance**
- Process death during editing must not silently lose already acknowledged saved text.
- Save errors are visible with retry.
- IME insets keep the active line and controls reachable.
- Screen reader can enter, read and edit content.
- Do not advertise rich text, voice input or checklist formatting unless actually implemented.

### S21 — Profile / Tower
**Purpose:** Personal progress identity and summary.

**Composition**
- Tower/floor visual.
- Current level and floor count.
- Total actual focus minutes.
- Best day and recent activity.
- Share progress card.
- Entry to Insights, Settings and Privacy.

**Interactions**
- Open Insights.
- Share card through Android Sharesheet.
- Open settings.
- Edit profile identity only if a local profile name/avatar is implemented.

**States:** new user, progress, no share content, share failure.

**Acceptance**
- Stats are derived from completed session records.
- Share card contains only selected data and never includes private notes.
- Tower floor increments once per completed session.

### S22 — Insights
**Purpose:** Show understandable, local-only progress trends.

**Composition**
- Date range selector.
- Daily focus-minute chart.
- Session completion rate.
- Habit completion percentage.
- Best day/top mode.
- Parachute uses.
- Total words typed only if word count is measured reliably.

**Interactions**
- Switch 7-day / 28-day range.
- Tap chart points for accessible values.
- Navigate to related history.

**States:** no data, partial data, populated, corrupt/missing historical record.

**Acceptance**
- Every chart has a text summary/table alternative.
- No chart implies app blocking was active when it was not.
- Calculations use documented definitions and local timezone.

### S23 — Settings
**Purpose:** Control appearance, feedback, language and app behaviour.

**Sections**
1. Appearance: Warm Paper / Carbon Ink / System; dynamic colour optional and OFF by default.
2. Language: English / Hinglish / Hindi, with truthful coverage labels.
3. Sound and haptics: global switches, silent-mode behaviour.
4. Focus: default duration, default mode, strict/friction defaults.
5. Permissions & reliability: Usage Access, Accessibility, notifications, exact alarms, battery optimisation/autostart health.
6. Data & privacy: export, import, delete all local data, privacy policy.
7. About: version, licenses, support, acknowledgements.

**Acceptance**
- Each permission row shows current live state and a relevant Settings action.
- Denied permission never blocks unrelated features.
- Destructive data deletion requires explicit confirmation and explains irreversibility.
- Theme applies across all screens and widgets.

### S24 — Permission Health Centre
**Purpose:** One trustworthy place to understand why blocking or reminders may not work.

**Composition**
- Status rows: Usage Access, Accessibility, notification permission, exact alarms, battery restrictions/autostart.
- Status: enabled / not enabled / restricted / not required.
- “Why this is needed” explanation and “Open Settings” action.
- “Test blocker” action with safe test instructions.
- Clear timer-only fallback.

**Acceptance**
- State refreshes on resume and after relevant settings return.
- No permission is requested without a related user action.
- If permission is revoked during a session, UI reports the degraded capability and does not claim blocking continues.

### S25 — Battery & Autostart Guide
**Purpose:** Help users configure OEM battery behaviour without coercive permission prompts.

**Composition**
- Detect known manufacturer where possible.
- Show relevant Realme/ColorOS, Xiaomi/HyperOS, Vivo, Oppo and Samsung steps.
- Explain that menu names differ by OS version.
- Open app details or manufacturer settings only when supported.
- Always offer manual instructions.

**Acceptance**
- Guide never claims an OEM setting is guaranteed.
- Missing settings intent falls back to Android App Info.
- Battery optimisation exemption is optional and justified.

### S26 — Backup / Import / Export
**Purpose:** Protect user-owned local data.

**Composition**
- Export JSON backup.
- Import backup from system document picker.
- Explain included data and privacy.
- Destructive replace warning before import.
- Progress and result summary.

**Acceptance**
- Validate schema/version before mutation.
- Import is transactional or uses staging + rollback.
- Detect duplicates and rebuild FTS/search indexes.
- Reschedule reminders/Auto-Block and refresh widgets after successful import.
- Failed import leaves original database intact.
- Export is shareable only after user action.

### S27 — Privacy Centre / Delete Data
**Purpose:** Explain data use and provide user control.

**Composition**
- Plain-language local-data explanation.
- Permission usage summary.
- Privacy policy link.
- Export data action.
- Delete all local data action.

**Acceptance**
- No analytics/tracking claim unless verified against manifest, dependencies and runtime network traffic.
- Delete-all clears Room and relevant DataStore state, cancels scheduled work and refreshes widgets.
- Accessibility disclosure accurately describes package-level foreground app detection and no window-content retrieval.

### S28 — Widgets
**Purpose:** Useful actions without opening the app.

**Widget set**
- Focus 4×2: next session/mode and one-tap Start.
- Habits 2×2: today’s checkboxes with direct tick.
- Streak 2×2: current streak.
- Quote / Quick Note 4×1: quote and New Note deep link.

**Shared rules**
- Paper / Carbon / Orange styles.
- Clear empty states.
- Deep links open exact destination.
- Widget updates on Room changes and bounded periodic refresh.
- Widget controls use the same repository/business rules as the app.

**Acceptance**
- Habit tick from widget updates Room and heatmap.
- Focus widget cannot start duplicate sessions.
- Widget reflects active session and permission health honestly.
- Widget text remains legible at supported launcher sizes.

### S29 — System States and Dialogs
A complete screen spec must include these reusable states:
- Loading / skeleton.
- Empty / first-use.
- Search no results.
- Inline validation error.
- Recoverable database or save error.
- Offline (normal state; core app remains usable).
- Permission denied / revoked.
- Exact-alarm unavailable.
- App uninstalled / package missing.
- Destructive confirmation.
- Import/export progress and failure.
- Session interrupted / recovered.
- Reduced motion.
- TalkBack / large font / high contrast.

**Acceptance:** Every state has a defined message, next action and recovery path. No state ends in a dead end.

---

## 5. Product rules and data behaviour

### Focus session
- Persist start time, planned end time, mode snapshot, allowed/blocked app snapshot and blocker health.
- Derive remaining time from wall-clock timestamps, not a decrementing in-memory counter.
- Session completion is idempotent.
- A process restart or reboot must reconcile the persisted session before showing a new session.
- Permission revoked mid-session: downgrade to timer-only and show an explicit status.
- A user may have at most one active focus session.

### Blocking safety
- Match only configured package names and window-state events.
- Keep `canRetrieveWindowContent=false`.
- Debounce foreground app events.
- Maintain a tested NEVER_BLOCK policy for dialer, emergency, telecom, clock/alarm and essential system packages.
- Do not block app installation, system settings needed for recovery, accessibility settings or emergency interfaces.
- Never claim Strict Lock is tamper-proof.

### Habits
- Week starts Monday.
- Streak logic must be deterministic across timezone and DST boundaries.
- Freeze: one per habit per ISO week.
- Freeze preserves a streak according to documented rule; it must not create a completion log.
- Count/duration targets require explicit progress and completion thresholds.
- Manual uncheck must update logs idempotently.

### Planner
- Overlap: warn; earlier-created event gets priority.
- Auto-Block requires per-event explicit consent.
- AlarmManager is used for exact schedules only when access is granted.
- WorkManager fallback is best-effort, never described as exact.
- Reboot and timezone changes trigger schedule reconciliation.

### Tower and progress
- One completed session = one floor, independent of duration.
- Actual completed minutes determine total focus time.
- Levels: Novice 0, Focused 10, Monk 25, Zen Master 50 floors.
- Ended-early/interrupted sessions do not receive a completed floor unless product logic explicitly marks them completed.

### Parachute
- Two user exits per calendar month.
- Local calendar boundary reset.
- Emergency calls and system safety functions are never counted against the quota.

### Privacy
- Notes, habits, sessions and planner data stay on device.
- No cloud account or sync in launch scope.
- No advertising SDK or third-party analytics in launch scope.
- User-initiated export is the only default data-sharing path.
- Audit permissions, manifest, libraries and network behaviour before publishing privacy claims.

---

## 6. Accessibility, responsiveness and quality bar

Every screen must pass:
- TalkBack labels, role, state and action semantics.
- Minimum 48dp touch targets.
- 200% font scaling without clipped critical content.
- Colour-independent status and chart labels.
- Reduced-motion behaviour.
- Keyboard/IME and gesture navigation insets.
- Compact phone width and large-screen/foldable layout review.
- Light and dark theme contrast.
- Devanagari and Latin font fallback validation.
- No haptic-only or colour-only feedback.
- Content descriptions for meaningful icons; decorative icons excluded from accessibility tree.

---

## 7. Screen implementation checklist

### Foundation and design system
- [ ] Confirm final minSdk decision against existing installed-user compatibility.
- [ ] Audit current navigation graph and map every route to S00–S29.
- [ ] Create screen inventory with current file, ViewModel, repository and data dependencies.
- [ ] Lock colour, type, spacing, shape, elevation and motion tokens.
- [ ] Verify bundled font licences and Devanagari coverage.
- [ ] Produce vector logo master and launcher variants.
- [ ] Audit icon stroke, size and semantic meaning.
- [ ] Define reusable app bar, bottom bar, cards, chips, sheets, dialogs, empty/error states.
- [ ] Define responsive breakpoints and edge-to-edge rules.
- [ ] Define copy strings and language coverage.

### Navigation and onboarding
- [ ] Test first launch and returning launch routing.
- [ ] Test splash skip and reduced motion.
- [ ] Test Goal continue/skip persistence.
- [ ] Test Session preset/custom validation.
- [ ] Test permission disclosure and affirmative consent.
- [ ] Test both permissions denied, one granted and both granted.
- [ ] Test continue-without-permissions path.
- [ ] Test permission revocation and return from Android Settings.
- [ ] Verify onboarding completion survives process death.

### Focus and blocker
- [ ] Verify dial, presets and TalkBack adjustable semantics.
- [ ] Verify Suitcase max-five rule and app discovery.
- [ ] Verify Blocklist selection and protected system-app exclusions.
- [ ] Verify mode CRUD and active-mode snapshot.
- [ ] Verify timer-only session.
- [ ] Verify blocker-active session on supported Android versions.
- [ ] Verify friction pause and strict mode distinction.
- [ ] Verify Parachute hold, cancellation, quota and reset.
- [ ] Verify session complete, early end and duplicate-finalization prevention.
- [ ] Verify permission revoke, process kill, force-stop and reboot recovery.
- [ ] Verify emergency calls, dialer, clock and alarms remain accessible.

### Habits
- [ ] Verify create/edit/archive/delete.
- [ ] Verify daily and selected-weekday recurrence.
- [ ] Verify checkbox/count/duration targets.
- [ ] Verify reminders and notification denial.
- [ ] Verify today progress and duplicate prevention.
- [ ] Verify streak, freeze, Monday week start, DST and timezone.
- [ ] Verify heatmap TalkBack and colour-blind redundancy.
- [ ] Verify reorder and swipe alternatives.

### Planner
- [ ] Verify day/week/month navigation.
- [ ] Verify event create/edit/delete and validation.
- [ ] Verify recurrence and all-day behaviour if supported.
- [ ] Verify overlap warning and earlier-created priority.
- [ ] Verify Auto-Block consent.
- [ ] Verify exact alarm granted/denied/fallback.
- [ ] Verify boot/timezone/DST rescheduling.
- [ ] Verify event deletion cancels scheduled work.

### Notes
- [ ] Verify new note, title/body edit and autosave.
- [ ] Verify save state, retry and process death.
- [ ] Verify search, tags, pin and delete/undo.
- [ ] Verify keyboard/IME, large font and TalkBack.
- [ ] Verify export Markdown/PDF output.
- [ ] Verify no unsupported formatting/voice-input claims.
- [ ] Verify FTS index after import and migration.

### Profile, insights, settings and privacy
- [ ] Verify tower floors and level thresholds.
- [ ] Verify focus totals use actual completed minutes.
- [ ] Verify insights empty/populated/range states.
- [ ] Verify share card excludes private note content.
- [ ] Verify theme and language persistence.
- [ ] Verify sound/haptic settings and system silent mode.
- [ ] Verify permission health status is live.
- [ ] Verify OEM battery guide fallback paths.
- [ ] Verify JSON export/import staging, validation, rollback and post-import refresh.
- [ ] Verify delete-all clears local data and scheduled work.
- [ ] Verify privacy policy and Accessibility disclosure accuracy.

### Widgets
- [ ] Verify each widget at supported sizes.
- [ ] Verify direct actions and deep links.
- [ ] Verify Room-to-widget updates.
- [ ] Verify stale widget state after process kill/reboot.
- [ ] Verify accessibility descriptions and theme contrast.

### Engineering and release
- [ ] Unit tests for all pure domain rules.
- [ ] Room DAO, migration and transaction tests.
- [ ] Navigation and ViewModel tests.
- [ ] Instrumented permission and service tests where feasible.
- [ ] Screenshot tests for light/dark and major screen states.
- [ ] Macrobenchmark cold start and dial interaction.
- [ ] Baseline Profile generation and verification.
- [ ] Battery and memory profiling on a real device.
- [ ] R8 release build and mapping-file retention.
- [ ] CI green: debug build, lint, unit tests and release/R8 build.
- [ ] Verify signed AAB with private release keystore; never commit private key.
- [ ] Verify Play listing, screenshots, feature graphic, privacy URL, Data Safety and Accessibility declaration.
- [ ] Complete internal and closed testing, including required tester opt-in period for the developer account.
- [ ] Physical QA on Realme/ColorOS plus at least one other OEM.
- [ ] Publish staged rollout only after crash, ANR and blocker reliability review.

---

## 8. Definition of Done

A screen is **not done** merely because it compiles or renders. It is done only when:
1. Visual hierarchy and all states match this specification.
2. Every control performs its labelled action.
3. Loading, empty, error, denied and recovery states are implemented.
4. State survives expected process death/re-entry.
5. Unit/instrumented tests cover the relevant business rules.
6. TalkBack, font scaling, reduced motion and touch targets pass.
7. Light and dark themes pass.
8. No regression is introduced in another feature.
9. CI is green.
10. Relevant physical-device checks are recorded.

A feature is **not device-verified** until it has been installed and tested on a physical Android device. Emulator success is not a substitute for Realme/OEM validation.

---

## 9. Implementation sequence after specification approval

1. **Phase A — Repository and baseline audit:** resolve current CI failures, inventory all routes/files/data flows, record baseline APK/AAB and test status.
2. **Phase B — Design system and navigation:** token audit, reusable states, adaptive shell, logo/typography/motion consistency.
3. **Phase C — Permission and session reliability:** optional permission paths, blocker health, persisted session recovery, Parachute and NEVER_BLOCK validation.
4. **Phase D — Focus and mode polish:** Focus Home, dial, Suitcase, Blocklist, Mode Editor and Active Lock.
5. **Phase E — Habits and planner:** target/streak correctness, calendar views, recurrence and Auto-Block reliability.
6. **Phase F — Notes and data safety:** editor autosave, search, import/export, migration and delete-all.
7. **Phase G — Profile, insights, settings and widgets:** derived metrics, accessible charts, permission health and widget consistency.
8. **Phase H — Performance and accessibility:** Macrobenchmark, Baseline Profiles, memory/battery, TalkBack, font scaling and OEM tests.
9. **Phase I — Play release:** legal/disclosure review, store assets, signed AAB, testing tracks and staged rollout.

**No phase may begin by replacing a working module wholesale.** First audit and test the existing implementation; then make the smallest safe change and verify regressions.

---

## 10. Known repository baseline and open verification items

The current repository documentation reports that the app already contains the majority of the feature set, including onboarding, focus, blocker, habits, planner, notes, profile, insights, widgets and release workflows. This is a source-level inventory, not proof of complete device correctness.

Before implementation:
- Re-check PR #18 status and CI. The PR was observed open and unmerged during preparation of this document.
- Resolve the existing unit-test compilation failure before any feature work.
- Run debug, lint, unit tests and R8 release build.
- Compare actual routes and source files against S00–S29 and mark each as implemented, partial, missing or needs redesign.
- Confirm minSdk 26 impact before changing the manifest/Gradle configuration.
- Do not publish a production APK/AAB until signing and release validation are complete.

**Change control:** Any change to a locked product rule, screen scope, permission behaviour, architecture or monetization requires an explicit specification revision before implementation.
