# TYPO·LOCK — QA & closed-testing checklist (Phase 13)

Done criteria for Phase 13 in PLAN.md: *closed-testing build on 20+
testers, crash-free; uploadable to the Play Console internal/closed
track.* This file is the executable checklist. Items marked **[auto]**
are covered by CI/unit tests; the rest need a real device pass.

## 1. OEM battery-killer matrix

In-app guide: Settings → Privacy & Data → **Battery & autostart guide**
(auto-detects brand, steps + deep links per OEM).

| OEM | Device/OS to test | Autostart ON | Battery = Unrestricted/No restrictions | Reboot → Auto-Block survives | Notes |
|---|---|---|---|---|---|
| Xiaomi / HyperOS | _TODO device_ | ☐ | ☐ | ☐ | Lock app in Recents too |
| Realme (ColorOS) | _TODO_ | ☐ | ☐ | ☐ | Auto-launch + background activity |
| Oppo (ColorOS) | _TODO_ | ☐ | ☐ | ☐ | Same flow as Realme |
| Vivo (Funtouch) | _TODO_ | ☐ | ☐ | ☐ | High background power |
| Samsung (One UI) | _TODO_ | ☐ | ☐ | ☐ | Never sleeping apps |
| Pixel / stock | _TODO_ | n/a | ☐ | ☐ | Control device |

Reboot test **[manual]**: create an Auto-Block event 10 min in the
future → reboot phone → alarm still fires at the right time
(`BootReceiver` + `rescheduleAutoBlocks`). Also: start a session →
reboot mid-session → foreground notification returns, strict lock still
enforced after unlock. **[auto]** `rescheduleAutoBlocks` logic is
unit-covered via repository tests done in Phase 8; the reboot delivery
itself is Android-external.

## 2. Edge QA

- [ ] **Permission revoked mid-flow**: revoke Accessibility while a
  session runs → no crash; Focus screen shows the timer-only banner
  (Phase 13) and sessions still complete as timers. Revoke Usage Access
  → same banner, no dead-end. **[auto]** banner logic re-checks on
  `ON_RESUME`.
- [ ] **Emergency always works**: during a strict session with the
  dialer/clock blocklisted, place a call, open emergency dialer, open
  alarm app → never blocked. **[auto]** `BlockerPolicyTest` — every
  `NEVER_BLOCK` package + OEM variants (Samsung/Xiaomi/ColorOS dialers,
  `.incallui`, `.emergency.`, `.telecom.`, clock apps) allowed even when
  blocklisted.
- [ ] **Timezone/date change**: travel-simulate (change zone in
  Settings, e.g. IST → Pacific/Kiritimati) → today's habit date and
  streak follow the new wall clock. **[auto]** `StreakCalculatorTest`
  DST spring-forward/fall-back (America/New_York), leap day, year
  boundary, and same-instant/different-zone cases.
- [ ] **Exact alarm revoked**: turn off "Alarms & reminders" special
  access → Auto-Block falls back to WorkManager (fires within minutes,
  heads-up still sent). No crash.
- [ ] **Notifications off**: session still completes; heads-ups absent;
  daily habit reminders silently skip. No crash.
- [ ] **Process death**: kill the app process during a strict session →
  reopening the blocked app re-locks instantly (session lives in
  SessionStore, not memory).

## 3. Performance

- [ ] **Cold start < 1s to first frame** on a mid-range device:
  `adb shell am start -W -n com.typolock.app/.SplashActivity`
  (TotalTime). Splash keeps the system splash until first Compose frame;
  quick reveal ~0.9s for returning users (PLAN §3).
- [ ] **Dial on 120Hz**: drag the rotary dial fast for 20s — no dropped
  snap events, smooth tick redraw, CLOCK_TICK haptics keep up.
  Phase 13 removed the per-snap `pointerInput` restart and precomputed
  tick trig — verify on a 120Hz panel with `adb shell dumpsys gfxinfo
  com.typolock.app framestats` (janksys: look for >16ms frames during
  drag). Macrobenchmark formalisation (StartupTiming + FrameTiming
  metrics) is a follow-up once a benchmark device is available:
  `:benchmark` module with `MacrobenchmarkRule` measuring SplashActivity
  cold start and a circular swipe on the dial; run via
  `./gradlew :benchmark:connectedBenchmarkReleaseAndroidTest`.
- [ ] **Frame budget in editor**: type fast for 60s (sound + haptic per
  keypress, throttled haptics 40ms) — no keyboard lag on a mid device.

## 4. Accessibility

- [ ] **TalkBack pass**: onboarding → Focus (dial announces "Focus
  duration N minutes" + Decrease/Increase actions) → Habits (heatmap
  summary announces completions, not colours) → Lock screen parachute
  ("Parachute emergency exit", 3s hold described).
- [ ] **Font scale 200%** (Settings → Display → Font size): complete the
  full day flow — no clipped primary buttons, heatmap legend readable,
  dial number legible.
- [ ] **Touch targets ≥48dp**: chips (now 48dp), icon buttons, colour
  swatches, day-repeat circles, habit icon picker — spot-check with
  layout bounds overlay (`adb shell setprop debug.layout true`).
- [ ] **Colour-blind heatmap**: simulate deuteranopia — level is still
  readable via luminance ramp + level-2 inner ring + level-3 centre dot
  + numeric legend ("0 · 1 · 2 · 3 done"). Orange ramp was chosen
  luminance-first for exactly this.
- [ ] **Reduced motion**: animator-duration-scale = 0 → splash collapses
  to 200ms fade, no parallax loops.

## 5. Closed testing (20+ testers)

Play requires closed-test engagement before production for new personal
developer accounts (confirm the current tester count/duration in Play
Console — policies change). Recruit 20+ testers with Android devices
(mix of the OEMs above), enrol their Google accounts in the closed
track, and have each run the **full-day flow**:

1. Plan a block → Auto-Block fires with 2-min heads-up → session locks.
2. Blocked app → friction/strict screen → parachute once (verify the
   monthly count drops), session completes normally another time.
3. Habit auto-ticks on completion; tick one manually from the widget.
4. Brain-dump note from Session Complete; export a note PDF.
5. Reboot phone → next Auto-Block still fires.
6. Revoke a permission → banner shows, timer-only session works.

Track: crash-free sessions in Play Console → Android vitals, plus a
shared sheet for the OEM matrix above. Ship criteria: 0 crashes in
closed track over the soak period, all OEM rows checked, listing assets
(`listing.md`) captured.

## 6. Store submission checklist

- [ ] AAB from `release.yml` uploaded to Closed testing track
- [ ] Privacy policy URL live (host `privacy-policy.md`, e.g. GitHub Pages)
- [ ] Data Safety filled from `data-safety.md`
- [ ] Content rating questionnaire completed
- [ ] Ads declaration: contains no ads
- [ ] Accessibility declaration: use the disclosure text in `listing.md`
- [ ] App access instructions for reviewers (see `data-safety.md`)
- [ ] Feature graphic uploaded (`assets/feature-graphic.png`)
- [ ] 8 screenshots captured per `listing.md` shot list
- [ ] Promo video (30s script in `listing.md`) — optional at launch,
      add after closed testing if time permits
- [ ] Developer contact email + website in Main store listing
