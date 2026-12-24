# TYPO·LOCK — Play Store listing pack (Phase 13)

## App identity

| Field | Value |
|---|---|
| App name (≤30 chars) | `TYPO·LOCK: Focus, Habits & Notes` (31 — use `TYPO·LOCK: Focus & Notes`, 24) |
| Package | `com.typolock.app` |
| Category | Productivity |
| Tags | focus, pomodoro, habit tracker, notes, digital wellbeing, study |
| Contact email | _TODO (user-provided before submit)_ |
| Website / privacy policy URL | _TODO — host `privacy-policy.md` (GitHub Pages) and paste URL_ |
| Default language | English (India) |

## Short description (≤80 chars)

`Focus timer, habit streaks, planner & typewriter notes — offline, calm.` (72)

## Full description

TYPO·LOCK is a 4-in-1 calm productivity instrument in the analog tactile
minimalism style — no feeds, no streak-shaming, no cloud account. Everything
stays on your phone.

**FOCUS & BLOCKER**
Pick a mode (Study, Work, Sleep…), set the dial, and lock the phone. Blocked
apps stay paused behind a breathing screen or a math puzzle; strict sessions
show a full-screen timer. A 3-second "Parachute" hold is always available if
you truly need out — commitment, never a trap. Emergency calls, the dialer
and alarms are never blocked.

**HABITS**
Daily habits with streaks, one freeze per week, and a 12-week consistency
heatmap. Tick today's habits from the home-screen widget without opening
the app. Completing a focus session can auto-tick a linked habit.

**PLAN**
Time-block your day. Auto-Block starts the right focus session at the
scheduled time (exact alarm, WorkManager fallback after reboot too) with a
2-minute heads-up.

**WRITE**
A typewriter notes studio — Courier Prime paper, mechanical key sounds,
word counts, tags, search and PDF/Markdown export. Tap the quote widget or
finish a session and brain-dump straight into a new note.

**WIDGETS & STYLES**
Focus (one-tap start), Habits, Streak and Quote widgets with Paper, Carbon
and Orange looks. Optional sounds and haptics respect silent mode and your
settings.

Honest by design: TYPO·LOCK is a commitment tool, not an unbreakable lock —
and it says so in-app. 100% offline, no ads, no analytics, no account.

## Feature graphic

`assets/feature-graphic.png` — 1024×500, Carbon Ink + Signal Orange.
The editable 1080×1350 social poster source is `assets/promo-poster.svg`;
it uses the app's real four pillars and focus dial motif for launch posts.

## Screenshots (8) — shot list

Capture on a real device or emulator at 1080×1920 (or 1440×2560), phone
status bar clean, paper/light theme for shots 1–4 and carbon/dark for 5–8
so both looks show. Suggested captions (Play displays them under each shot
only on some surfaces — keep text in-image minimal):

1. **Focus home** — rotary dial at 45 min, mode chips, "LOCK PHONE NOW".
   Caption: `Set the dial. Lock the phone.`
2. **Active lock (strict)** — AMOLED ring timer, suitcase dock, parachute.
   Caption: `Strict mode, calm screen.`
3. **Friction pause** — breathing circle + distraction count.
   Caption: `A pause, not a punishment.`
4. **Habits** — 12-week heatmap + today cards.
   Caption: `Streaks with a weekly freeze.`
5. **Planner** — day timeline with coloured blocks + Auto-Block note.
   Caption: `Plan it. Auto-Block runs it.`
6. **Write** — typewriter editor mid-line, paper card.
   Caption: `Typewriter notes, zero noise.`
7. **Profile tower** — floor tower hero + stats.
   Caption: `Every session builds a floor.`
8. **Widgets** — home screen with the four widgets placed.
   Caption: `Tick habits from your home screen.`

## Promo video (30s) — shot script

Record screen capture (1080×1920) with the in-app sounds ON:

| Time | Shot | On-screen text |
|---|---|---|
| 0–4s | Cinematic reveal → Focus home | `TYPO·LOCK` |
| 4–8s | Dial spins to 45, LOCK PHONE NOW tap | `Focus` |
| 8–12s | Blocked app opens → friction pause → back | `A pause, not punishment` |
| 12–16s | Session completes → tower floor builds | `Floor built` |
| 16–20s | Habits heatmap ticks today | `Habits` |
| 20–24s | Planner block → Auto-Block fires | `Plan` |
| 24–28s | Typewriter editor, keys clack | `Write` |
| 28–30s | Home screen widgets | `Phone door, dhyaan paas.` |

No voiceover needed; add captions burned in. Export MP4 ≤100MB, 16:9 or
9:16 both accepted — 9:16 preferred for this cut.

## Content rating questionnaire (expected answers)

- Violence/sex/gambling/drugs: **None**
- User-generated content: **No** (notes never leave the device unless the
  user exports them)
- Digital purchases: **None** (MVP, no billing)
- Shares location/personal data: **No**
- Accessibility API: **Yes** — prominent disclosure is in-app (onboarding +
  Settings) and mirrored in the store listing below + Data Safety.

**Accessibility disclosure (paste into listing + the Accessibility
declaration form):**

> TYPO·LOCK uses an AccessibilityService for one purpose only: to notice
> which app is in the foreground during a focus session so blocked apps can
> be paused. It reads only the foreground app's package name — never screen
> content, messages, photos or passwords — and that data never leaves your
> phone. The in-app prominent disclosure explains this before the system
> permission is ever requested.

## Closed testing

See `qa.md` (tester checklist, OEM matrix, reboot/permission/timezone
tests). Done criteria: 20+ testers on the closed track, crash-free
sessions, then promote to production.
