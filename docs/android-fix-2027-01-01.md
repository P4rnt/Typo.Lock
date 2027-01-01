# Typo.Lock — Android Fix Audit (2027-01-01)

Repo: `P4rnt/Typo.Lock` · Native Android (Kotlin + Jetpack Compose, multi-module)
Scope: blocking system sahi chalana, design improve karna, saari problems list karke resolve karna.

## Problems found (audit)

### Blocking system (critical)
1. **B1 — Usage Access gate (root cause):** `PermissionStatus.hasBlockingPermissions = usageAccess && accessibility` (`core/platform/.../Permissions.kt`). AccessibilityService khud isi check se guard hai, lekin blocking ke liye sirf Accessibility chahiye — Usage Access sirf stats ke liye hai. User Accessibility ON kare lekin Usage Access na de toh blocking silently band, aur Focus screen bhi timer-only mode mein chala jata hai. **Fix:** `hasBlockingPermissions` sirf `accessibility` par; Usage Access ko stats/optional ke roop mein alag rakha.
2. **B2 — Session expiry par Room record orphan:** AccessibilityService session expire hone par sirf `SessionStore.clear()` karta hai; Room `FocusSession` row `STATUS_RUNNING` hi rehta hai aur foreground service rukti nahi. **Fix:** service expiry par `SessionForegroundService.stop()` bhi; (Room finalise LockActivity/FGS path se hota hai — orphan row cleanup ke liye note).
3. **B3 — Auto-Block bina permission check:** `AutoBlockHandler.startSession` planner session `blockingEnabled=true` (default) se start karta tha chahe Accessibility permission ho ya na ho. **Fix:** `PermissionChecker` se accessibility check karke `blockingEnabled` set karo.
4. **B4 — LockActivity par launch loop risk:** LockActivity khud foreground mein aane par service `packageName == this.packageName` se skip karti hai (sahi), lekin LockActivity ke andar `blockingAvailable` galat check (B1) ki wajah se timer screen dikh sakti thi. B1 fix se resolve.
5. **B5 — Debounce 800ms + CLEAR_TOP:** same package 800ms ke andar dobara event aaye toh skip — ye design hai, theek hai. Lekin blocked app se LockActivity par aane ke baad user Home dabaye aur wapas blocked app khole toh naya window-state event aayega aur phir lock hoga — sahi behaviour.

### Design / UI
6. **D1 — Edge-to-edge insets missing:** `MainActivity` `enableEdgeToEdge()` karta hai lekin `AppTopBar` aur `BottomNavBar` window insets consume nahi karte — status bar / gesture bar ke neeche content chhup sakta hai. **Fix:** `statusBarsPadding()` top bar mein, `navigationBarsPadding()` bottom nav mein.
7. **D2 — Fake streak pill:** Focus screen par `StreakPill(days = 14)` hardcoded hai. **Fix:** real best streak — `ProfileRepository.observeStats()` se `bestStreakDays` FocusViewModel state mein wire karo.
8. **D3 — Color scheme incomplete:** `Theme.kt` sirf kuch roles set karta hai; `outline`, `surfaceContainer*`, `secondaryContainer` etc. default purple-ish M3 values par reh jaate hain, isliye kuch cards/borders brand se alag dikhte hain. **Fix:** poori scheme brand tokens se fill karo (secondary, tertiary, outline, containers, scrim).
9. **D4 — Primary button text contrast:** dark theme mein `primary = NeonOrange`, `onPrimary = OffWhite` — orange par off-white low contrast. **Fix:** `onPrimary = CarbonInk` (dark text on orange, brand keycap style).
10. **D5 — BottomNavBar item height:** nav 80dp hai lekin item sirf 48dp — beech mein gap, tap area chhota lagta hai. **Fix:** item `fillMaxHeight` + proper vertical padding.

### Build / robustness
11. **C1 — minSdk mismatch:** README kehta hai minSdk 26, `libs.versions.toml` mein 21 hai. Code `Build.VERSION` guards use karta hai isliye 21 chalega — README update kiya (doc fix).
12. **C2 — CI JDK 17 vs AGP 8.11:** AGP 8.11 ko JDK 17 chahiye, theek hai. Local build JDK 21 par bhi chalega.
13. **C3 — `tools:targetApi="31"` manifest par:** target 36 hai; ye sirf lint hint hai, harmless. Sirf tab rakho jab API-31 attribute ho — `windowSoftInputMode` purana hai, harmless. Koi change nahi.

## Fixes applied
- [x] B1: `hasBlockingPermissions` = accessibility only (Usage Access optional/stats)
- [x] B2: service expiry par FGS stop
- [x] B3: AutoBlockHandler permission-aware `blockingEnabled`
- [x] D1: insets — AppTopBar statusBarsPadding, BottomNavBar navigationBarsPadding
- [x] D2: real streak pill via ProfileRepository.observeStats
- [x] D3+D4: complete brand color schemes + onPrimary contrast
- [x] D5: bottom nav item fill height
- [x] C1: README minSdk correction
- [x] Verify: `:app:assembleDebug` + `testDebugUnitTest` pass

## Notes
- Blocking ke liye ab sirf **Accessibility** required hai. Usage Access ab bhi stats/insights ke liye maanga jayega (optional), lekin uske bina blocking nahi rukegi.
- OEM battery whitelist abhi bhi user ko manually karna hoga (app mein guide hai).
