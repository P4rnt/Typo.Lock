# TYPO·LOCK — Complete Build Plan

> **Status:** Plan only. Build abhi shuru nahi hua hai.
> **Source of truth:** `TYPO-LOCK_Android_App_Design_Blueprint.pdf` (32 pages, v1.0 · Dec 2026)
> **Repo state (build shuru karne se pehle):** Sirf `README.md` + `LICENSE` hai. Koi code, Gradle file, Figma export ya asset abhi nahi hai.
> **Working branch:** `arena/17f24805-typo-lock` — saara build isi branch par hoga.

---

## 1. Ek Nazar Mein — App Kya Hai

**TYPO·LOCK** ek 4-in-1 **Android Native (Kotlin + Jetpack Compose)** app hai. Ek hi app, chaaron daily problems ka jawab:

| Pillar | Problem | Feature |
|---|---|---|
| **FOCUS / Blocker** | Reels / Instagram mein ghante beet jaate hain | Session timer + rotary dial + app blocking (Blockit-style detox) |
| **HABITS** | Consistency nahi rehti | Streaks + GitHub-style 12-week heatmap |
| **PLAN** | Assignments / study blocks bhool jaate hain | Smart calendar + Auto-Block (event start par lock khud chal jaye) |
| **WRITE** | Ideas kho jaate hain | Typewriter-feel notes (sound + haptics, distraction-free) |

**Design vibe:** Analog Tactile Minimalism — warm paper surfaces, keycap buttons, physical instrument jaisa feel.
**Target users:** Gen Z, students, JEE/NEET/UPSC aspirants, creators.
**Core loop (cross-pillar magic):**

```
Calendar event → Auto-Block ON → Focus session khud start
Focus session complete → linked Habit auto-tick (source = focus)
Session end → "Kuch note karna hai?" → Typewriter editor khulta hai
Sab kuch → Profile: Tower floors, hours saved, words typed, best streak
```

**Product promise (PDF rule):** Har screen par sirf **ek primary action** (orange). Sahi action obvious, distracting action slow. App kabhi coercive / trap jaisa nahi hona chahiye.

---

## 2. Locked Tech Decisions (PDF se + Plan ke additions)

| Layer | Decision | Kyun |
|---|---|---|
| Language | Kotlin 2.x | Official, coroutines built-in |
| UI | Jetpack Compose + Material 3 | Custom dial, spring animation, theming |
| Navigation | Navigation Compose (type-safe) | 4 tabs + nested graphs |
| Architecture | MVVM + Clean (UDF) | ViewModel → UseCase → Repository → Room/System |
| DI | Hilt | Modules ke beech dependency |
| Database | Room (offline-first) | Notes, habits, events, sessions — source of truth |
| Settings | Jetpack DataStore Preferences | Theme, sound, strict prefs |
| Background | WorkManager + AlarmManager | Reminders, scheduled blocks |
| Blocker engine | AccessibilityService + UsageStatsManager | Foreground app detect + usage stats |
| Foreground svc | Foreground Service (specialUse) | Active session timer notification |
| Audio | SoundPool | Zero-latency key clack / tick |
| Haptics | HapticFeedback + VibrationEffect.Composition | Dial ticks, check confirm |
| Widgets | Jetpack Glance | Home-screen Focus/Habit widgets |
| Animation | Compose `animate*AsState`, `spring()`, Lottie | Ripple, check draw, breathing |
| Cloud (later) | Firebase Auth + Firestore (PDF) — **MVP mein NAHI** | Optional backup/sync, baad mein |
| Analytics | Firebase Crashlytics (opt-in) | Crash reports only |

**Plan ke additions (PDF mein version nahi diye the — build shuru karte waqt ye lock karna hai):**

- `minSdk 21` (Android 5.0) — Java time APIs are enabled through core-library desugaring; platform-specific APIs remain guarded by version checks.
- `targetSdk` / `compileSdk` = latest stable (Android 16 / API 36, Dec 2026) — Play Store requirement.
- AGP / Gradle / Kotlin / Compose BOM — build ke din latest stable, phir lock (upgrade sirf intentional).
- **Backend MVP mein zero.** Current Android build has no cloud client or network permission. Optional auth/sync requires a separate future implementation and review.
- Fully offline-first: koi forced login nahi. Google backup optional, sirf Profile mein.

---

## 3. ⭐ CINEMATIC REVEAL — App Open Hone Ka Scene

> PDF ka S01 sirf 0.8 second ka simple key-press splash deta hai. User ne specifically **cinematic reveal** manga hai — isliye S01 ko upgrade karke ye sequence banega. Lekin ek constraint: Play Store / cold-start budget (< 1s interactive) tootna nahi chahiye — isliye reveal **skip-able** hai, aur returning users ke liye short version hai.

### 3.1 Concept: "Key-Press Unlock Reveal"

Ek physical keycap padlock ko press karke khulna — brand (keycap + padlock + orange cursor) hi animation ka hero hai. Koi video file nahi, pure Compose Canvas + spring physics (fast, chhota size, har device par same).

### 3.2 Storyboard (First Launch — kul ~1.8 second)

| Time | Scene | Detail |
|---|---|---|
| 0–150 ms | **Black frame** | Pure `#0E0E10` (Carbon Ink). System bars dark. Kuch nahi dikhta — silence. |
| 150–450 ms | **Keycap descend** | Logo keycap upar se halka sa aakar settle hota hai: scale 1.08 → 1, shadow grow. |
| ~380 ms | **Key press** | Key 1 → 0.92 → 1 (dabne jaisa). Soft `CLICK` haptic + (agar sound ON) clack. |
| 450–750 ms | **Padlock unlock** | Shackle `-12°` rotate hokar khulta hai. Orange cursor bar (`\|`) vertical draw hota hai. Diagonal light sweep keycap par chalta hai. |
| 750–1,150 ms | **Wordmark reveal** | `TYPO·LOCK` letters ek-ek karke stagger (40 ms/letter, fade + 6dp rise). Beech ka dot last mein orange pop. |
| 950–1,400 ms | **Tagline typewriter** | Courier Prime mein `Take back your brain. Type. Plan. Focus._` — 28 ms/char, blinking cursor. |
| 1,150–1,500 ms | **4 pillars** | Timer · Check · Calendar · Pen — 4 chhote icons neeche row mein fade-in. |
| 1,500–1,800 ms | **Ring expand → Focus** | Orange circular reveal logo se expand hokar Focus Home ko mask karta hai. Dial needle 0 → 45 min sweep, bottom nav staggered fade-up. |

### 3.3 Do Variants

| Variant | Kab | Duration | Content |
|---|---|---|---|
| **Full Cinematic** | Pehli baar app open (onboarding se pehle) | ~1.8s | Upar wala poora storyboard |
| **Quick Reveal** | Returning user | ~0.9s | Key press → wordmark → crossfade to Focus. Tagline/pillars skip. |

Tap anywhere = **skip** (dono variants mein). Koi bhi user 1.8s se zyada nahi roka jayega.

### 3.4 Reduced Motion + Accessibility

- Settings → Reduced Motion ON → reveal **200 ms fade only** (koi scale/sweep/stagger nahi).
- Android system `prefers-reduced-motion` bhi respect hoga.
- Sound default OFF (pehli baar bina sound). Haptic sirf key-press par, aur global Haptics OFF switch ke saath.
- TalkBack: reveal screen par koi focusable element nahi; contentDescription = "TYPO LOCK loading".

### 3.5 Implementation Notes (build time)

- Android 12+ `SplashScreen API` sirf **static** icon dikha sakta hai — cinematic ke liye ek alag **`SplashActivity` (Compose)** banegi jo splash ke baad overlay ki tarah chalti hai, aur `setKeepOnScreenCondition` se first frame ready hote hi hat jayegi.
- Logo ek **vector (Canvas-drawn)** hoga, bitmap nahi — taaki shackle rotate / keycap press animate ho sake.
- State machine: `SplashViewModel` + `LaunchedEffect` timeline (delay + spring), koi Lottie dependency nahi (ek hi screen ke liye heavy).
- Focus graph **background mein pre-warm** hoga taaki reveal ke baad navigation instant lage. Cold-start measurement (Macrobenchmark) alag se chalega — reveal ka time time-to-interactive mein count nahi hona chahiye kyunki skip + pre-warm hai.

---

## 4. Project Structure (Proposed — Clean Architecture)

```
:app                      — Application entry, DI modules, navigation graph
:core:designsystem        — Colors, Type, Theme, components, icons (ImageVector), motion helpers
:core:database            — Room DB, DAOs, entities, migrations
:core:platform            — AccessibilityService, UsageStats, ForegroundService, Alarm/Work helpers
:core:common              — Result, DateTime, Haptic/Sound helpers, extensions
:feature:onboarding       — Goal quiz, permissions trust flow
:feature:focus            — Focus home, dial, suitcase, active lock, friction pause, session complete
:feature:blocker          — Blocklist/mode picker, blocker engine logic (core:platform ke saath)
:feature:habits           — Habit list, add sheet, heatmap, streak
:feature:planner          — Day/Week/Month calendar, new block, auto-block
:feature:notes            — Notes list, typewriter editor, tags, export
:feature:profile          — Profile, tower, stats, share card, settings
:domain                   — UseCases, repository interfaces (pure Kotlin, no Android UI)
:data                     — Repository implementations
```

> Rule: UI sirf `StateFlow<UiState>` consume karegi (UDF). Koi ViewModel seedha Room/AccessibilityService nahi chhuega — hamesha UseCase → Repository se.

---

## 5. Build Order — Har Process Detail Mein

Har process ke saath: **Goal → Screens → Key files → Logic → Edge cases → Done criteria → Tests.**
Phase order **dependency order** hai — peeche wala aage wale ke bina nahi banega.

---

### PHASE 0 — Setup & Foundation (Week 1)

**Goal:** Khali project se buildable app shell.

1. Android Studio project, multi-module setup (Section 4 tree), version catalog (`libs.versions.toml`).
2. `gradle.properties`, signing config placeholder (keystore **git mein kabhi nahi** — `.gitignore` mein).
3. GitHub Actions CI: debug build + lint + unit tests har push par.
4. App ID: `com.typolock.app` (decision D1 — confirm karna hai).
5. Adaptive launcher icon (108dp canvas, 66dp safe zone, background `#141414`, foreground keycap+lock), Android 13+ themed/monochrome layer.
6. `AndroidManifest`: edge-to-edge, status bar, `BOOT_COMPLETED` receiver placeholder, notification channels placeholder.

**Done criteria:** `./gradlew assembleDebug` pass, emulator par blank dark screen khulti hai, CI green hai.
**Tests:** Smoke — app install + launch crash nahi karta.

---

### PHASE 1 — Design System & Assets (Week 1–2)

**Goal:** Ek hi jagah se colors/fonts/components — baaki sab screens isi par chalenge.

1. **Colors (PDF exact):**
   - Light "Warm Paper": bg `#F4F3EE`, card `#FFFFFF`, border `#E5E4DF`, accent `#FF4D00`, ink `#141414`, muted `#6E6E73`, green `#2E7D32`, red `#D32F2F`.
   - Dark "Carbon Ink" (AMOLED): bg `#0E0E10`, card `#1A1A1D`, border `#2C2C30`, accent `#FF5E1A`, text `#F5F5F7`, muted `#8E8E93`, green `#4CAF50`, red `#EF5350`.
   - Heatmap scale: `#E5E4DF → #FFC9AE → #FF9466 → #FF4D00`.
   - Rule: Ek screen par max 2–3 orange elements. Orange par white text sirf 16sp+ bold.
2. **Typography (4 fonts, Google Fonts, TTF bundle):** Space Grotesk (headings, caps +0.08em) · Plus Jakarta Sans (body/UI) · JetBrains Mono (timer/numbers, tabular-nums) · Courier Prime (typewriter canvas). Type scale: display 56/60, headline 24/30, title 17/24, body 15/22, label 11/14 caps, note 17/28.
3. **Spacing grid:** 4dp base · screen padding 20dp · card padding 16dp · card radius 16dp · button height 56dp · min touch target 48×48dp.
4. **Icons:** Ek hi family — **Lucide** (2px stroke, 24dp standard). SVG → Android Studio Vector Asset → `ImageVector`. Har icon-only button par `contentDescription`.
5. **Components:** Primary button (keycap: 56dp, 16dp radius, bottom shadow 4dp `#B33600`, press = 4dp down), chips (32dp), FAB (56dp orange), toggle/checkbox (28dp visual / 48dp hit, check draw 200ms), bento card (1px `#E5E4DF`, no heavy shadow), rotary dial, streak pill, tag pill, heatmap cell.
6. **Logo:** Keycap + padlock + orange cursor vector banaana padega (PDF mein sirf construction diagram hai, asset nahi) — 24dp test tak clear hona chahiye.
7. **Sounds (apne original):** key clack, carriage-return ding, session start tone, completion chime — Audacity mein record/edit. Copyrighted recordings **nahi**. Sound packs: Classic / Soft / Mechanical (Phase 9 mein wire hoga).

**Done criteria:** Theme toggle light/dark dono par component preview chal raha hai; fonts device par load hote hain.
**Tests:** Screenshot test (light/dark) component gallery ka.

---

### PHASE 2 — Navigation Shell + Cinematic Reveal (Week 1–2)

**Goal:** 4 tabs + profile ka khaali skeleton, aur Section 3 wala reveal.

1. Bottom navigation (80dp): Focus · Habits · Plan · Write — icon + label, active = orange icon + tonal pill. Nav **hide** hoga Active Lock aur Typewriter editor mein.
2. Top bar pattern har tab par: top-left title (FOCUS/HABITS/PLAN/WRITE, Space Grotesk 22sp) + context pill (streak / % today / month) · top-right quick action + 32dp avatar (hamesha sabse right). Profile 5th tab **nahi** — avatar tap → Profile.
3. `SplashActivity` + Cinematic Reveal (Section 3) — Full (1.8s) / Quick (0.9s) variants, tap-to-skip, reduced-motion fallback.
4. Shared-axis transitions: tab fade-through 180–220ms, detail slide 300ms, bottom sheet slide-up 280–300ms.
5. `UiState` pattern: har screen `Loading / Content / Empty / Error` handle karegi.

**Done criteria:** Reveal ke baad 4 tabs ke beech navigate hota hai, avatar → placeholder Profile, nav lock/editor par hide hota hai.
**Tests:** Navigation unit test (graph routes), reveal reduced-motion path.

---

### PHASE 3 — Data Layer (Week 2–3)

**Goal:** Room + DataStore — saari app ka data foundation.

**Room tables (PDF exact):**

| Table | Fields |
|---|---|
| `Habit` | id, title, iconKey, scheduleJson, targetType, targetValue, reminderAt, linkedFocusMode, archivedAt |
| `HabitLog` | id, habitId, localDate, value, source (manual/focus), completedAt |
| `FocusSession` | id, startedAt, endedAt, plannedMin, mode, status, strict, parachuteUsed |
| `BlockRule` | id, packageName, label, modeId, enabled |
| `AllowlistItem` | id, packageName, label, modeId |
| `PlannerEvent` | id, title, startAt, endAt, colourKey, reminderAt, autoBlock, modeId |
| `Note` | id, title, body, createdAt, updatedAt, pinned, wordCount |
| `Tag` / `NoteTag` | tagId, label · noteId, tagId |
| `TowerFloor` | id, sessionId, builtAt |

1. DAOs + migrations **pehli release se** (schema export on, versioning strict).
2. DataStore: theme, sound pack, haptics on/off, strict default, friction type, language, onboarding done, goals.
3. Seed data: default modes (Study/Work/Sleep), default Suitcase apps (Phone, Maps, Spotify, UPI, TYPO·LOCK khud).
4. Export/Import JSON (cloud sync se pehle) — Phase 10 mein UI, is phase mein repository method.
5. **FTS4** table notes search ke liye (Phase 9 mein use).

**Done criteria:** CRUD har entity ka unit test pass; app restart ke baad data intact.
**Tests:** Migration test, DAO instrumented tests.

---

### PHASE 4 — Onboarding + Permissions Trust Flow (Week 2–3)

**Screens:** S02 Onboarding (3 steps) · S03 Permissions.

**S02 — Goal Quiz:**
1. HorizontalPager, 3 steps: (1) Goal → (2) Default session → (3) Permissions.
2. Progress dots top-left, **Skip** top-right (kabhi force nahi).
3. Typewriter headline (Courier Prime 21sp, letter-by-letter 35ms/char, blinking cursor).
4. Goal cards 2×2 multi-select (Study JEE·NEET·Exams / Work Deep work / Less scrolling / Better sleep) — selected = orange border + tint, CLOCK_TICK haptic.
5. **Step 2 (PDF mein detail missing — Plan fix):** Default duration (25/45/60/90), default mode, sound demo (ek baar clack sunaye), Strict Mode default OFF.
6. Goals DataStore mein save; Continue CTA bottom full-width 56dp.

**S03 — Permission Trust Flow:**
1. Privacy card sabse upar: "100% On-Device — Hum sirf app ka naam dekhte hain. Screen content, messages, passwords kabhi read nahi."
2. Permission rows (icon + naam + ek-line reason + status): Usage Access · Accessibility · Notifications (optional) · Exact Alarms (sirf Auto-Block ke liye).
3. **Prominent disclosure dialog pehle**, phir Settings intent (`ACTION_USAGE_ACCESS_SETTINGS` / `ACTION_ACCESSIBILITY_SETTINGS`). `ON_RESUME` par status auto-refresh.
4. Help link — 30-sec video/GIF (kaise ON karna hai) — asset banana pending (Section 6).
5. **Not now** — bina permission ke bhi app chalega, sirf timer mode. "Ye kyun zaroori hai?" link.

**Done criteria:** Skip karke bhi Focus Home tak pahuncha jaata hai; permission dene par rows green tick, dene par bhi app crash nahi karta.
**Tests:** Permission-granted / denied dono flows emulator + real device par.

---

### PHASE 5 — Focus Home + Dial + Suitcase + Modes (Week 3–4)

**Screens:** S04 Focus Home · S05 Suitcase Sheet (+ Plan-added: Blocklist Picker + Mode CRUD — PDF mein inki alag screen spec nahi thi, blocker ke bina app adhoora rehta).

**S04 — Focus Home (command centre):**
1. Streak pill (flame + `14d` mono), Tower icon top-right, avatar sabse right.
2. Mode chips: Study / Work / Sleep / Custom — har mode ki apni blocklist + suitcase.
3. **Rotary dial:** Canvas + `pointerInput(detectDragGestures)`, 5 min – 4 hr, snap har 5 min, orange ticks fill, drag par CLOCK_TICK haptic, `spring(0.7)`. Preset chips 25/45/60/90 (accessibility alternative — dial ghumana nahi padta).
4. Suitcase card: "3 apps allowed — Phone · Maps · Spotify" → bottom sheet (S05).
5. **LOCK PHONE NOW** 56dp keycap button. Press = 4dp down + shadow kam. Release = orange circular reveal → Active Lock (S06).
6. Header info: "Ends 12:26 PM · 14 apps blocked" (computed, placeholder nahi).

**S05 — Suitcase (Allowlist Sheet):**
1. Search + installed launcher apps list (`PackageManager`), 56dp rows, M3 switch.
2. **Max 5 apps** — limit par row shake 2× + REJECT haptic.
3. Default packed: Phone, Maps, Spotify, UPI/PhonePe, TYPO·LOCK khud (system/emergency apps hamesha allowed — Phase 6 mein enforce).
4. Done CTA: "Done · 4 packed".

**Blocklist Picker (Plan addition):** Mode select karke "Block karne wali apps" — same app-list pattern, bina max-limit. Default blocklist **khaali** shuru (user khud select kare; auto-suggest sirf popular social apps, force nahi).

**Mode CRUD (Plan addition):** Mode naam, icon, default duration, blocklist, suitcase, strict on/off, friction type. Custom mode add/edit/delete.

**Done criteria:** Dial drag se duration badalta hai + haptic; Suitcase 5 se zyada nahi leta; Mode switch karne par blocklist/suitcase alag-alag apply hota hai.
**Tests:** Dial snap unit test (5-min boundaries), Suitcase max-5 validation test.

---

### PHASE 6 — Blocker Engine + Active Lock + Friction + Parachute (Week 4–6) ⭐ Sabse Critical

**Screens:** S06 Active Lock · S07 Friction Pause · S08 Session Complete.

**Blocker Engine (core:platform):**
1. `AccessibilityService` — `TYPE_WINDOW_STATE_CHANGED` event, package name match → BlockRule + active session check. **Screen content kabhi read/upload nahi** (Play policy). Debounce/throttle (ek hi app ke repeated events ko ignore).
2. `UsageStatsManager` — foreground app detect + screen-time stats + "23 baar khola" count.
3. **Foreground Service (specialUse)** — active session timer + ongoing notification ("session chal raha hai, X min bache"). Android 14+ startForeground timing rule follow.
4. Lock Activity launch: `FLAG_ACTIVITY_NEW_TASK | CLEAR_TOP`, immersive full-screen, bottom nav hidden.
5. **Strict ON** → seedha Lock Activity. **Strict OFF** → Friction Pause (S07, 5-second mindful pause).
6. Session state **persisted** (end time Room/ DataStore) — process death / reboot ke baad session recover; `BOOT_COMPLETED` receiver scheduled locks ko revive kare.
7. **Kabhi block nahi:** Phone / emergency dialer, alarms, TYPO·LOCK khud, Suitcase apps. Permission revoke par graceful fallback — sirf timer mode (lock nahi hoga, crash nahi hoga).

**S06 — Active Lock:**
1. Pure AMOLED black, mode label + orange caps, Courier quote ("Don't break Floor 15.").
2. Progress ring timer — JetBrains Mono 46sp tabular, ring har second smooth (`animateFloatAsState` + `drawArc`).
3. Tower preview — har session = 1 floor, naya floor glow.
4. Suitcase dock bottom-left — sirf allowed apps launch.
5. **Parachute** bottom-right, alag position: **3-sec long-press** ring fill → exit. **2/month** limit (calendar month reset). Hold cancel par ring 0.

**S07 — Friction Pause:**
1. Paused badge (kaunsa app roka gaya), breathing circle 3 concentric, scale 0.6↔1 (4s in / 4s out, `InfiniteTransition`).
2. Countdown 5→0, tab tak "Open anyway" disabled. Primary: **Back to focus** (bada orange). Secondary: **Open anyway (5 min pass)** — grey text, per-app 5-min pass store + expiry.
3. Challenge type: Breathing / quick math (e.g. 17×4) — Settings se choose.
4. Personal stat: "Aaj aap 23 baar Instagram khol chuke ho" — awareness, shame nahi.

**S08 — Session Complete:**
1. Success badge + check stroke draw (400ms), tower block drop + bounce.
2. Stat bento: focused time + distraction attempts.
3. **Auto-habit card** (green tint, Zap): linked habit `HabitLog(source = focus)` insert.
4. Brain dump prompt (paper card, typewriter font) → Primary CTA seedha Typewriter editor (S14) kholta hai.
5. Share → IG Story card (9:16, tower + time, watermark). Break 5m button (timer only, lock nahi).

**Done criteria:** Instagram kholne par Strict mein Lock, Non-strict mein Friction Pause; Parachute 3-sec hold se hi exit; session end par habit auto-tick + tower floor +1.
**Tests:** AccessibilityService event test (mock package events), Parachute hold/cancel test, session recovery after kill test. **Real device par** — emulator par AccessibilityService ka behaviour alag hota hai.

> ⚠️ **Honesty rule (PDF):** Marketing mein "unbreakable lock" kabhi mat likho. Strict Mode = friction + commitment tool. Normal consumer app uninstall/force-stop ko 100% rok nahi sakta.

---

### PHASE 7 — Habits + Heatmap + Streak (Week 6–7)

**Screens:** S09 Habits · S10 Add Habit (+ Habit Detail — sitemap mein hai, spec missing, Plan fix).

**S09 — Habits:**
1. Completion pill "75% today", Add (+) top-right, FAB bottom-right (dono same sheet).
2. **12-week heatmap** — GitHub-style grid (Canvas 12×7), day tap → tooltip, legend Less→More, colour-blind ke liye number tooltip.
3. Habit cards: icon · title · streak · Auto badge · 48dp square checkbox right side. Swipe-right (40% threshold) = check. Long-press drag = reorder (elevation 8dp).
4. Check tap → box fill + check draw 200ms + card tint + CONFIRM double-soft haptic.
5. All done → aaj ka heatmap cell orange pop (300ms).
6. **Streak freeze:** 1/week — missed day par guilt nahi, "freeze use karein ya fresh start?" prompt.

**S10 — Add Habit (Bottom Sheet):**
1. Name (autofocus) + suggestion chips (Water, Read, Gym). Icon picker (6 recommended + More).
2. Repeat days M–S toggles (default Daily). Target type: Yes/No · Count · Duration (segmented chips).
3. Reminder (TimePicker M3) → WorkManager periodic reminder. Focus link toggle → session complete par auto-tick.
4. Create → sheet down, naya card list mein slide-in (250ms).

**Habit Detail (Plan addition):** Habit edit, history (last 30 days), streak graph, archive/delete, reminder change.

**Logic details (PDF mein implicit — build mein define):**
- Count/Duration target: value >= target par hi complete. Manual uncheck allowed (log delete).
- Streak calculation: local date, timezone-aware. Week start = Monday (decision D6).
- Freeze sirf ek missed day ko cover karta hai; do baar use nahi.

**Done criteria:** Habit check karne se heatmap + streak update hote hain; auto-linked habit session se tick hoti hai; freeze missed day ko bachata hai.
**Tests:** Streak logic unit tests (missed day, freeze, timezone change, duplicate log).

---

### PHASE 8 — Planner + Auto-Block (Week 6–7) ✅ DONE (commit `9a9286d`, CI green)

**Screens:** S11 Plan Day Timeline · S12 New Block (+ Week/Month views — PDF mein sirf Day specced hai, Plan fix).

**S11 — Day Timeline:**
1. Month title + ▾ → month grid dropdown (dots = events). Today top-right → scroll to now.
2. Week strip 7 din (selected = orange pill, dots = events), horizontal swipe snap.
3. **Time blocks:** rounded bento, Auto-Block wale par orange left-border + lock tag. **Now line** thin orange + dot.
4. Long-press block → lift + drag, **15-min snap + soft tick** per snap. Bottom-edge drag = resize (15-min snap).
5. Extended FAB "+ Block" bottom-right.

**Week view (Plan addition):** 7-column mini timeline, day tap → Day view. **Month view:** grid + event dots, day tap → Day view. View switch shared-axis 250ms.

**S12 — New Block Sheet:**
1. Title (smart suggestion: pichle events — DSA, Mock Test). Start/End Material time picker (mono digits). Colour: 5 category colours, orange = study default.
2. **Auto-Block card** (orange tint): toggle + mode/strict/suitcase chips.
3. Save → `AlarmManager.setExactAndAllowWhileIdle` (exact alarm allowed ho to), fallback WorkManager OneTimeWork. **2 min pehle** heads-up notification "Lock shuru hone wala hai".
4. Overlap validation: do Auto-Block events overlap karein to warning (decision D7 — pehle wala ya dono?).

**Done criteria:** Block save hone par timeline mein drop hota hai; event start time par session khud shuru hota hai (consent pehle se liya gaya); reminder 2 min pehle aata hai.
**Tests:** Alarm scheduling test, overlap validation test, reboot ke baad reschedule test.
**Build notes (actual):** Day/Week/Month views + week strip + S12 sheet bane. Time selection M3 TimePicker ke bajaye custom steppers (M3 1.3.0 mein `timepicker` subpackage resolve nahi hua; minutes 15-min snap). Long-press drag/resize + now-line deferred (Phase 12 polish). Exact alarm (`canScheduleExactAlarms`) + WorkManager fallback; 2-min reminder; overlap = save refuse + warning (D7: pehle wala priority, naya block save nahi hota). BootReceiver par reschedule. Tests: `OverlapValidatorTest` (domain unit).

---

### PHASE 9 — Typewriter Notes + Editor + Export (Week 8–9) ⭐ Signature Feature ✅ DONE (commit `ec143c0`, CI green)

**Screens:** S13 Notes List · S14 Typewriter Editor.

**S13 — Notes List:**
1. Search top-right → full-text search (Room FTS4, debounce 300ms). Tag chips horizontal scroll filter.
2. Paper cards: Courier preview 2 lines, tag + date mono, pinned = orange pin.
3. FAB (pen) bottom-right → blank paper editor. Card tap → shared-element transition card → full paper (300ms).
4. Swipe-left → Archive / delete with undo Snackbar (threshold 50%).

**S14 — Typewriter Editor:**
1. Top bar: Back · date + "Saved" state · Sound toggle (orange = ON; long-press → volume/sound pack) · Export.
2. **Active line highlight:** current line par halka paper-tint bar, baaki lines 85% opacity.
3. Format bar keyboard ke upar: B · I · #Tag · Checklist · Voice · Undo + word count.
4. **Keyboard:** Standard Android IME (custom keyboard MVP mein nahi). Enter = carriage "ding" + roller scroll 1 line up (220ms).
5. **Keypress feel:** letter ink fade-in 90ms + clack (SoundPool, preloaded) + 8ms haptic, throttle 40ms. Backspace softer click.
6. Auto-save debounce 2s idle → "Saving…" → "Saved". Word count live.
7. **Sound packs:** Classic / Soft / Mechanical — default **OFF**, onboarding mein ek baar demo.

**Export (PDF mein sirf naam hai — Plan fix):** PDF export (PrintManager / PdfDocument) + Markdown (.md file share). Note share bhi.

**Done criteria:** Typing par clack + haptic lag-free; editor close karke dobara kholne par text saved; search 48 notes mein instant; export PDF/MD download hota hai.
**Tests:** Auto-save debounce test, FTS search test, export file content test.
**Build notes (actual):** S13 list (FTS4 search — notes_fts plain FTS4 hai kyunki Room 2.7.1 KSP validation content-entity FTS reject karta hai; docid sync + MATCH query NoteRepositoryImpl mein openHelper se; 300ms debounce; tag chips = hashtags jo save par body se parse hote hain) aur S14 editor (Courier paper, active-line highlight + baaki lines 85% opacity, SoundPool clack/soft-backspace/ding packs Classic/Soft/Mechanical pitch-volume mapping se, 8ms haptic 40ms throttle, cursor comfort-band typewriter scroll 220ms, format bar B/I/#tag/checklist/undo + live word count, 2s autosave debounce + back par flush). Export: PDF (PdfDocument line pagination) + Markdown (.md) + text share — FileProvider (cacheDir/notes). Deferred (Phase 12): Voice input, card swipe (abhi pin/delete icons + Undo snackbar), shared-element transition, instrumented FTS test. JVM tests: NoteTextTest (hashtags/wordcount/FTS-query), NoteExporterTest (markdown), EditorViewModelTest (debounce/flush/sound toggle).

---

### PHASE 10 — Profile / Tower / Share + Settings (Week 9–10) ✅ DONE (commit `86cef38`, CI green)

**Screens:** S15 Profile & Tower · S16 Settings.

**S15 — Profile (avatar tap):**
1. Settings gear top-right. Identity: initials avatar, naam, level badge (Novice → Focused → Monk → Zen Master, floors se unlock), weekly hours saved.
2. **Tower hero card:** har session = 1 floor. Floors stack one-by-one on enter (40ms stagger). Share → **9:16 IG Story card** (GraphicsLayer → Bitmap → share intent, watermark logo bottom-right).
3. Stats bento 2×2: Hours saved · Parachutes left · Best streak · Words typed. Count-up 600ms once.
4. Backup card: optional Google login (onboarding mein nahi — pehle value, 3rd session ke baad soft prompt "Apni streak safe rakho").

**S16 — Settings:**
1. Grouped rows (48dp): Focus & Blocking · Feel · Privacy & Data · Help · About.
2. Rows: Strict Mode (confirm dialog: "Session ke beech exit sirf Parachute se"), Friction type (Breathing/Math), Parachutes/month (2), Typewriter sound (Classic), Haptics, Theme (System/Light/Dark — circular reveal 400ms), Permissions status (2 of 3), Export all data, Delete everything.
3. Strict Mode honesty card (red-tint): "Strict Mode commitment tool hai. Emergency calls hamesha kaam karengi."
4. About: full logo + wordmark + version badge (brand placement rule).

**Done criteria:** Tower floors session count ke barabar; share card 9:16 mein generate hota hai; Export JSON download + Delete confirm ke saath data mitaata hai.
**Tests:** Stats calculation test (hours saved = completed session minutes), export/import round-trip test.
**Build notes (actual):** S15 — identity card (initials avatar, naam edit pencil se, level badge Novice/Focused/Monk/Zen Master floors thresholds par, weekly hours + next-level progress bar), Tower hero (last-14 window, 40ms stagger stack, "+N purani floors"), **9:16 share card** Bitmap 1080×1920 par direct-draw (dark ink, tower blocks, stats, watermark bottom-right) → PNG share; stats bento 2×2 (hours/parachutes-left/best-streak/words) 600ms count-up once. Backup card = soft prompt floors ≥ 3 par, action JSON export (Google login Phase 14). S16 — grouped rows (Focus & Blocking · Feel · Privacy & Data · Help · About): Strict confirm dialog + red-tint honesty card, friction/theme/sound choice dialogs, parachutes stepper 1–5, haptics switch, permissions status ("X of 3") + per-permission dialog (Usage/Accessibility/Notifications/Exact alarms), Export (JSON file share), Delete everything (confirm → sab tables + FTS wipe + reseed + settings reset), About mein Wordmark + version badge. Theme wiring: settings.themeMode ab MainActivity mein apply hota hai (System/Light/Dark → TypoLockLight/DarkTheme; circular reveal Phase 12). Tests: ProfileStatsTest (level thresholds, hours=completed minutes, weekly window, parachutes/month, initials) + DtoRoundTripTest (11 entities).

---

### PHASE 11 — Home-screen Widgets (Week 9)

> ✅ **DONE (Phase 11)** — 4 Glance widgets in `:data` widget pkg (receivers in manifest):
> Focus 4×2 (running session / next planner event via `PlannerEventDao.getNextUpcoming` /
> idle + one-tap Start via `StartFocusAction` using Settings defaults → `SessionManager.startSession`);
> Habits 2×2 (today's scheduled habits, custom check boxes tick from widget →
> `HabitRepository.toggleToday` → Room write, heatmap updates without opening app);
> Streak 2×2 (flame vector + best streak via `StreakCalculator` over all logs/freezes);
> Quote 4×1 (daily-rotating Hinglish typewriter quotes; tap creates blank note →
> deep link `EXTRA_OPEN_NOTE_ID` → `AppRoute.NoteEditor`, one-shot LaunchedEffect in NavHost).
> Styles Paper/Carbon/Orange from `Settings.widgetStyle` (new `WidgetStyle` enum + DataStore key,
> Settings → Widget style picker). Refresh: `WidgetUpdater` funnel (GlanceAppWidgetManager per-id
> update) hooked into SessionManager start/finalize, HabitRepository toggle/setTodayValue,
> PlannerRepository save/delete + 15-min `WidgetRefreshWorker` safety net (KEEP policy).
> `AppServices` now exposes `habitRepository` + `database`. Tests: `WidgetsTest` (7 tests —
> focus-state resolution priority, palette distinctness, habit rows/schedule filter, quote rotation).
> CI green run 51506941379 (4bc5bd1). Deferred: widget preview images (system icon now),
> sunrise/midnight quote rollover relies on 15-min worker.

**Screen:** S17 Widgets — Jetpack Glance.

1. **Focus widget 4×2:** Next session + one-tap Start (play).
2. **Habits widget 2×2:** Aaj ke checkboxes — widget se hi tick (optimistic update → Room write).
3. **Streak widget 2×2:** Dark card, flame + days.
4. **Quote / Quick note 4×1:** Typewriter quote; tap = naya note.
5. Styles: Paper / Carbon / Orange. Update: Room change par + WorkManager max 15 min. Deep links (actionRunCallback).

**Done criteria:** Widget se habit tick karne par app khole bina heatmap update hota hai; Focus widget Start karne par session shuru hota hai.
**Tests:** Widget action callback test.

---

### PHASE 12 — Cross-Pillar Polish + Sound/Haptic System (Week 10)

> ✅ **DONE (Phase 12)** — Cross-pillar verified + wired: Calendar→Auto-Block→session (AutoBlockHandler → SessionManager),
> Session→Habit auto-tick (finalize COMPLETED inserts log), **Session end→brain dump now wired**
> (LockActivity `openBrainDump()` creates blank note → EXTRA_OPEN_NOTE_ID deep link → editor; same path as Quote widget),
> sab→Profile stats (ProfileRepositoryImpl). Haptics: meaningful moments only — dial snap (gated CLOCK_TICK),
> habit check (HabitsViewModel: confirm on check / tick on uncheck), parachute hold (holdTick on press + CONFIRM on
> complete), session end (SessionManager COMPLETED → confirm waveform). Haptics object now has global `enabled`
> switch (synced from Settings in MainActivity) + respects system `HAPTIC_FEEDBACK_ENABLED`.
> Sound: central `AppSoundPlayer` (platform) for sound_start/sound_chime — gated by soundEnabled (synced, default OFF)
> + silent-ringer auto-mute (pure `shouldPlaySound` gate, also applied in typewriter editor). Motion audit:
> `designsystem/theme/Motion.kt` tokens (buttonPress 120, tabFade 200, detail 300, sheet 290, lockReveal 350,
> breathing 4000) applied to NavHost transitions, friction breathing loop, session-complete check-draw, and a new
> 350ms ease-out fade reveal wrapping LockActivity content. Microcopy audit: no guilt/shame copy found
> (warm Hinglish throughout — "Don't break Floor N", freeze/heal copy, calm blocked/paused lines).
> Tests: `FeedbackGatesTest` (9 tests — sound/haptic gate matrix incl. settings-default-off). CI green run 51508366181 (6f28357).

1. **Cross-pillar wiring verify:** Calendar → Auto-Block → session start; Session → Habit auto-tick; Session end → brain dump prompt; Sab → Profile stats.
2. **Haptic rules:** Sirf meaningful moments — dial snap, habit check, parachute hold, session end. System haptic setting respect + global OFF switch.
3. **Motion audit:** Saari transitions timing table (PDF Section 12) ke hisaab se — button press 100–160ms, tab fade 180–220ms, detail 300ms, sheet 280–300ms, lock reveal 350ms ease-out, breathing 4s/4s.
4. **Sound set final:** 4 sounds, silent mode mein auto-mute.
5. **Microcopy audit (Hinglish):** Empty states, blocked app, session done, missed day, parachute, notes empty — PDF Section 13 copy use karna. Guilt/shame copy kahin nahi.

**Done criteria:** Ek full day ka flow (plan → lock → habit → note) bina manual intervention ke chal jata hai.

---

### PHASE 13 — QA, OEM Tests, Play Store Launch (Week 10)

> ✅ **DONE (repo-side) (Phase 13)** — In-app OEM battery guide (Settings → Privacy & Data →
> Battery & autostart guide: brand auto-detect Xiaomi/Realme/Oppo/Vivo/Samsung, Hinglish steps,
> manufacturer-settings deep links with App-details fallback; `BatteryGuideTest`). Edge QA in code:
> BlockerPolicy NEVER_BLOCK expanded (Samsung/Xiaomi/ColorOS/Vivo dialers, clock apps, plus
> `.dialer/.incallui/.emergency./.telecom.` suffix rules — emergency/calls/alarms unblockable even
> if blocklisted; policy + streak tests incl. DST/timezone/leap/year-boundary); permission-revoke
> graceful fallback banner on Focus (ON_RESUME re-check, timer-only sessions still work, in-app
> prominent disclosure before Accessibility intent); RotaryDial perf fix (stable Unit-keyed
> pointerInput via rememberUpdatedState — was restarting per snap; trig precomputed) + TalkBack
> adjustable semantics (progressBarRangeInfo + custom actions); heatmap colour-blind redundancy
> (luminance ramp + level-2 ring + level-3 dot + numeric legend + spoken summary); 48dp targets
> (chipHeight 32→48, notes pin/delete, profile edit, habit icon/day pickers, planner swatches).
> API bump: compile/target 36. Release: R8+shrink ON with proguard rules; CI now also assembles
> unsigned release every push; signed AAB via release.yml (tag vX.Y.Z → versionCode
> major*10000+minor*100+patch, RELEASE_* secrets); keystore script + offline-backup docs.
> Play pack in docs/play-store/: listing copy + 8-shot list + 30s video script, generated
> feature-graphic.png (1024×500), Data Safety answers + reviewer notes, privacy policy (publish on a public URL), QA/closed-testing checklists.
> **Pending user-side (cannot be done in repo):** create keystore (scripts/) + add GitHub secrets;
> publish the privacy policy URL and fill contact details; capture 8 screenshots + record promo
> video on a device; run the OEM matrix on real devices; enrol 20+ closed testers and soak.
> Macrobenchmark module deferred to device availability — manual gfxinfo verification in qa.md.
> CI green run 51511243314 (1580a3f).

1. **OEM battery killers:** Xiaomi (HyperOS), Realme, Vivo, Oppo, Samsung — autostart + battery optimization guides (in-app guided screen).
2. **Edge QA:** Restart ke baad scheduled Auto-Block survive (BOOT_COMPLETED); permission revoke par graceful fallback; calls/alarms/emergency dialer kabhi block nahi; timezone/date change par streak sahi; cold start < 1s; 120Hz par dial jank-free (Macrobenchmark); TalkBack labels, 200% font scale, 48dp targets, colour-blind heatmap.
3. **Play Store:** Data Safety form, privacy policy page, Accessibility prominent disclosure (in-app + store video), closed testing track (required testers), store listing: 8 screenshots (paper aesthetic), 30-sec promo video, feature graphic.
4. **CI/CD:** GitHub Actions — signed release build, versionName/versionCode scheme, keystore backup (offline, password manager).

**Done criteria:** Closed testing build 20+ testers par crash-free; Play Console internal track par upload ho jata hai.

---

### PHASE 14 — Later / Optional (MVP ke baad) — PARTLY DONE

> ✅ **DONE (2026-12-23, CI green):** Exam mode presets — JEE Sprint (50m timer), NEET Mock (180m book-open), UPSC Deep (90m flame), Night Lock (480m moon); all strict + breathing friction, Mode form mein chips. **Insights screen** (on-device: last-7-days minute bars, 28-day totals/completion %, parachutes used, best day/top mode, 7-day habit completion %, total words — Profile chart icon se). **Planner now-line** (aaj ki timeline par orange marker, 30s refresh). **Backup import UI** (JSON file pick → destructive-confirm → replace; notes FTS rebuild + Auto-Blocks reschedule + widget refresh andar hi). **Language setting + key surfaces** — EN / Hinglish / Hindi (हिन्दी) picker Settings mein; widget quotes per-language (10 each). **Cloud sync deferred** — unfinished Supabase client/configuration was removed from the Android build; the shipped app is fully offline and does not request network access.

Still later (separate approved phase): optional cloud auth + sync UI and conflict rules (no cloud client is currently shipped); Wear OS companion; Google Calendar 2-way sync; advanced coaching / AI insights; friends challenges / leaderboards (opt-in only); study rooms (presence only, chat nahi); full string localization.

> Backend is not part of the current app. Any future cloud backend requires a separate implementation and review; current behaviour is offline-first and emergency calls/alarms are never blocked.

---

## 6. ❗ MISSING — PDF Mein Chhuta Hua (Sab Chhota-Chhota Bhi)

PDF achhi hai, lekin build shuru karne se pehle ye gaps hain. Har item ka **Fix** diya hai — ye hi Phase 5–13 mein upar include kar diye gaye hain, lekin checklist ke liye alag se list hai.

### 6.1 Design / Assets
- [ ] **Logo ka actual SVG/vector asset** — PDF sirf construction diagram deta hai. Launcher, splash, share watermark ke liye vector banana padega. *(Fix: Phase 1)*
- [ ] **Fonts ke TTF files** — PDF sirf naam deta hai. Bundle karna, fallback order (Jakarta → Inter/Roboto) define karna.
- [ ] **Lucide → Compose conversion pipeline** — SVG se ImageVector ka process + stroke/colour rules automate karna.
- [ ] **Sound files** — 4 sounds + 3 sound packs (Classic/Soft/Mechanical). Record/edit karne hain. *(Fix: Phase 1)*
- [ ] **Lottie animations** — Breathing/success ke liye koi file naam/specs nahi. *(Fix: Phase 12, ya breathing ko pure Compose mein rakho)*
- [ ] **Notification small icon** (monochrome) — PDF mein kahin nahi.
- [ ] **Permission help video/GIF** (30-sec) — S03 mein promise kiya hai, asset nahi banaya.
- [ ] **Store assets** — Feature graphic, 8 screenshots, promo video — sirf checklist mein naam hai.
- [ ] **Quote list** for Active Lock screen — sirf ek example ("Don't break Floor 15.") hai.
- [ ] **Splash/status-bar behaviour** — status bar colour, edge-to-edge, dark/light transitions define nahi hain.

### 6.2 Screens Jo Missing Hain
- [ ] **Blocklist Picker screen** — Blocker ke liye blocked apps ka selection UI kahin specced nahi hai (sirf Suitcase allowlist hai). *(Fix: Phase 5)*
- [ ] **Mode CRUD screen** — Study/Work/Sleep/Custom ka add/edit/delete, per-mode blocklist/strict.
- [ ] **Habit Detail screen** — Sitemap mein hai, spec page nahi. *(Fix: Phase 7)*
- [ ] **Week + Month calendar views** — Sirf Day view specced hai. *(Fix: Phase 8)*
- [ ] **Insights / Screen-time screen** — UsageStats aur "23 baar khola" ka stats page nahi hai (sirf friction pause mein ek line). MVP mein chhota Insights card ya Phase 14.
- [ ] **Break 5m flow** — S08 mein button hai, kya hota hai (timer only? lock re-start?) define nahi.
- [ ] **Session pause / early-end flow** — Early end par confirm dialog, partial session ka Tower floor count — define nahi.
- [ ] **Profile edit** — Naam/avatar change ka flow nahi (sirf display).
- [ ] **Onboarding Step 2 detail** — "Default session" ka content PDF mein nahi (Plan: duration + mode + sound demo). *(Fix: Phase 4)*
- [ ] **Empty / error states** — Har screen ke liye empty state copy sirf kuch screens par hai.

### 6.3 Logic / Edge Cases
- [ ] **Parachute month reset** — Calendar month vs rolling 30 days? (Plan: calendar month, Phase 6.)
- [ ] **"Open anyway 5-min pass"** — Per-app? Expiry? Dobara kholne par countdown reset? (Plan: per-app 5 min, Phase 6.)
- [ ] **Strict vs Non-strict ka exact farq** — Strict mein Friction Pause kabhi nahi, sirf Lock. (Phase 6 mein enforce.)
- [ ] **Habit target types** — Count/Duration ka completion logic, manual uncheck, duplicate log handling.
- [ ] **Streak rules** — Week start (Mon/Sun), timezone change, DST, freeze consumption, freeze ka expiry.
- [ ] **Planner overlap** — Do Auto-Block events overlap karein to kya? Recurrence (roz ka event)? All-day events? ICS import/export?
- [ ] **Notes formatting** — B/I actual rich-text implementation (BasicTextField plain hai), checklist syntax, Voice input kya karega (SpeechRecognizer?), Undo/redo scope.
- [ ] **Tower floors rule** — Har session = 1 floor chahe 5 min ho ya 4 hr? (Plan: haan, Phase 6.)
- [ ] **Hours saved calculation** — Planned minutes ya actual completed minutes? (Plan: actual completed, Phase 10.)
- [ ] **Level thresholds** — Novice/Focused/Monk/Zen Master kab unlock hote hain (floors par)? Numbers define nahi.
- [ ] **Onboarding goals ka effect** — Goal select karne se koi preset apply hota hai ya sirf DataStore mein save? (Plan: preset mode/duration suggest.)
- [ ] **3rd session ke baad soft backup prompt** — Trigger logic (session count) define nahi.
- [ ] **Auto-Block consent** — Event start par khud session chalane ke liye pehle se consent — kahaan record hoga? (Plan: S12 toggle = consent, Phase 8.)
- [ ] **App-in-foreground edge** — Session chal raha ho aur user app ko background mein rakhe to lock kaise trigger hoga? Split-screen / PiP?

### 6.4 Permissions / Platform
- [ ] **Exact alarms (Android 14+)** — `SCHEDULE_EXACT_ALARM` special access ka flow; denied ho to WorkManager fallback notification timing.
- [ ] **POST_NOTIFICATIONS (Android 13+)** — Pehli reminder ke saath maango (PDF mein hai, lekin implementation note missing).
- [ ] **Foreground Service specialUse justification** — Play Store ko likhna padega kyun specialUse type zaroori hai.
- [ ] **AccessibilityService config XML** — eventTypes, packageFilters, flags, `canRetrieveWindowContent` = **false** (privacy).
- [ ] **UsageStats throttling** — `TYPE_WINDOW_STATE_CHANGED` har app switch par aata hai; debounce bina battery drain hoga.
- [ ] **OEM autostart guides** — Xiaomi/Realme/Vivo ke liye in-app guided screen (sirf checklist mein hai).
- [ ] **Battery optimization exception** request flow (guided, optional).
- [ ] **Session recovery** — Process kill / reboot ke baad chal rahe session ko resume karna (persisted end time + BOOT_COMPLETED).
- [ ] **minSdk / targetSdk / versions** — PDF mein koi version pin nahi. *(Fix: Section 2)*
- [ ] **Dynamic color (Material You)** — Default OFF hai, lekin Settings mein optional toggle ka flow nahi likha.

### 6.5 Data / Privacy / Legal
- [ ] **Privacy policy page** — URL + content (data on-device, koi tracking nahi).
- [ ] **Data Safety form** — Play Console submission details.
- [ ] **Accessibility prominent disclosure** — In-app dialog + Play listing video dono chahiye (policy requirement).
- [ ] **Crashlytics opt-in consent** — Crash reporting ke liye user consent flow nahi likha.
- [ ] **Target audience / age rating** — Gen Z / students — 13+ policy check (Families policy).
- [ ] **Export file privacy** — JSON export mein personal data hota hai; share intent warning.
- [ ] **Delete everything flow** — Confirm dialog + Room wipe + DataStore reset (Settings mein naam hai, flow nahi).
- [ ] **Backup (Google) ka data model** — Firestore schema abhi decide nahi (Phase 14).
- [ ] **Language toggle** — EN / Hinglish / Hindi — `strings.xml` structure, Devanagari layout test. (Phase 14 mein full, MVP mein EN + Hinglish microcopy.)

### 6.6 Accessibility / UX Polish
- [ ] **Dial ki accessibility alternative** — SeekBar semantics + preset chips (preset chips hain, semantics note nahi).
- [ ] **Heatmap colour-blind** — Number tooltip hai, lekin screen-reader labels define nahi.
- [ ] **200% font scale** — Layout break na ho (screenshots mein text image nahi hai, theek hai, lekin test karna padega).
- [ ] **Landscape / foldable** — Layout sirf portrait specced hai.
- [ ] **Keyboard insets** — Editor format bar `imePadding()` ke saath test karna.
- [ ] **Reduced motion** — Splash + reveal + parallax sab jagah (Plan mein Phase 2/3 mein cover).
- [ ] **Haptic intensity** — Sirf ON/OFF; intensity levels nahi (optional).
- [ ] **Silent mode** — Sounds auto-mute rule (Phase 12 mein hai).

### 6.7 Testing / Infra
- [ ] **Test strategy** — Unit (streak, dial, heatmap), instrumented (Room, AccessibilityService), Macrobenchmark (cold start, dial), screenshot tests — PDF sirf checklist deta hai, plan nahi.
- [ ] **CI/CD** — GitHub Actions workflow, signed release, keystore management.
- [ ] **Versioning scheme** — versionName (1.0.0) + versionCode increment rule.
- [ ] **Closed testing testers** — Play Console requirement ke hisaab se testers ki list/20+ accounts.
- [ ] **Beta distribution** — Firebase App Distribution (PDF mein hai) ya Play Internal track — ek choose karna.

---

## 7. Open Decisions — Build Shuru Karne Se Pehle Confirm Karni Hai

| # | Decision | Recommended Default |
|---|---|---|
| D1 | App ID (package name) | `com.typolock.app` |
| D2 | minSdk / targetSdk | min 21 (core-library desugaring) / target 36 |
| D3 | Cinematic reveal duration | First launch 1.8s, returning 0.9s, tap-to-skip |
| D4 | Default blocklist | Khaali — user khud select kare (auto-suggest sirf popular social apps) |
| D5 | Parachute limit reset | Calendar month (1st date par reset) |
| D6 | Week start | Monday |
| D7 | Auto-Block overlap | Warning dikhao, pehle wala event priority |
| D8 | Tower floor rule | Har completed session = 1 floor (duration se independent) |
| D9 | Hours saved | Actual completed session minutes |
| D10 | Level thresholds | Novice 0 · Focused 10 · Monk 25 · Zen Master 50 floors |
| D11 | Language MVP | EN + Hinglish microcopy (full Hindi Phase 14) |
| D12 | Backend MVP | Zero — cloud sync deferred; any future backend is a separate approved phase |

> In defaults ke saath build shuru ho sakta hai. Kisi bhi default ko badalna ho to sirf yahin badlo — phases automatically follow karenge.

---

## 8. 10-Week Roadmap (PDF + Plan Fixes)

| Week | Phase | Deliverable |
|---|---|---|
| W1–2 | 0, 1, 2 | Design system, navigation shell, **Cinematic Reveal**, onboarding skeleton |
| W2–3 | 3, 4 | Room + DataStore, onboarding + permissions flow |
| W3–4 | 5 | Focus Home, dial, Suitcase, blocklist + modes |
| W4–6 | 6 | ⭐ Blocker engine, Active Lock, Friction Pause, Parachute, Session Complete |
| W6–7 | 7, 8 | Habits + heatmap, Planner + Auto-Block |
| W8–9 | 9 | Typewriter Notes + Editor + Export |
| W9 | 10, 11 | Profile/Tower/Share, Settings, Widgets |
| W10 | 12, 13 | Cross-pillar polish, QA, OEM tests, Play closed testing |

**Definition of Done (har phase):** Feature + edge cases + unit/instrumented test + TalkBack pass + light/dark screenshot + CI green. Sirf "chal raha hai" kaafi nahi.

---

## 9. Risk Register

| Risk | Impact | Mitigation |
|---|---|---|
| Play Store AccessibilityService policy rejection | App launch block | Prominent disclosure, `canRetrieveWindowContent=false`, sirf package name, disclosure video |
| OEM (Xiaomi/Realme) service kill | Session/Auto-Block fail | Foreground Service + BOOT_COMPLETED + autostart guide |
| Exact alarm permission denied (Android 14+) | Auto-Block timing miss | WorkManager fallback + in-app warning |
| Cinematic reveal cold start ko slow kare | Premium feel kharab | Pre-warm + tap-to-skip + quick variant |
| Sound files copyright issue | Legal risk | Sirf apne original sounds (Audacity) |
| Dial jank on 120Hz | Bad UX | Macrobenchmark + Canvas optimization |
| Strict Mode ko "unbreakable" samjha jaye | Trust/legal risk | Honest copy everywhere ("friction + commitment") |

---

## 10. Final Pre-Build Checklist

- [ ] D1–D12 decisions confirm (ya defaults accept)
- [ ] Android Studio + emulator + real device (Xiaomi/Samsung, kam se kam ek) ready
- [ ] Google Fonts TTF download (Space Grotesk, Jakarta, JetBrains Mono, Courier Prime)
- [ ] Logo vector + Lucide icon set export
- [ ] Sound recording plan (4 sounds + 3 packs)
- [ ] GitHub repo branch `arena/17f24805-typo-lock` par kaam shuru
- [ ] **Pehla milestone:** Phase 0 + 1 + 2 — Cinematic Reveal ke saath Focus Home shell

> **Next step:** User kehte hi Phase 0 se build shuru hoga — pehle project skeleton + design system + cinematic reveal. Baaki phases isi order mein.
