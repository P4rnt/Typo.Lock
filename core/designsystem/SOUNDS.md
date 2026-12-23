# Sound Set (Phase 1)

Four original sounds, synthesized locally (Python `wave`/`math`) — **not**
copyrighted typewriter recordings. They ship as placeholders and can be
replaced 1:1 with Audacity-recorded versions later; the SoundPool wiring
(Phase 9) only references these resource names.

| Resource | Use | Spec |
|---|---|---|
| `sound_clack.wav` | Typewriter keypress (throttle 40ms) | 45ms noise burst + 2.1kHz click |
| `sound_ding.wav` | Enter / carriage return | 880 Hz bell, 350ms |
| `sound_start.wav` | Session start | 440 → 660 Hz sweep, 220ms |
| `sound_chime.wav` | Session complete (default OFF) | C5 → G5, calm, 750ms |

Rules (PLAN §12): silent mode auto-mutes; typewriter sound default OFF;
never ship loud celebration sounds.
