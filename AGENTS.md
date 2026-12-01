# AGENTS.md

This file provides guidance to AI coding agents and contributors working in this repository.

## Project Overview

**AlarM** (package `com.efe.alarm`) is an Android alarm clock application built with Kotlin, Jetpack Compose, and Material 3. It enforces wake-up accountability through 7 cognitive/reflex dismissal missions, volume lock, progressive volume, optional 3-minute wake-up re-verification, and an Accessibility-based anti-power-off guard. There is **no** Device Admin/uninstall blocker and **no** network access: everything is on-device.

The codebase evolved from `Hotaro26/Mascot` and was recently unified with the Google Stitch **"Sweet Pink & Ribbon Coquette"** UI (`feat/stitch-coquette-merge`).

> **Note on `README.md`:** the README is the Turkish, user-facing overview (all UI copy is Turkish; code and docs stay English). It must only embed screenshots captured from this app: no hotlinked images from other repositories. Capture them with `SERIAL=<device> ./scripts/screenshots.sh <name>`, which writes an optimized 720 px WebP (quality 88) into `docs/assets/screenshots/` using the file names listed in `docs/assets/screenshots/README.md`. Raw PNGs are never committed. Legacy Mascot features (ML Kit object detection, QR scanning, Flashbang, Device Admin "Invincible Mode") are gone and replaced by the 7 missions in `MissionType`. Always treat the code in `app/src/` and the specs in `alarm-prompts/` as the source of truth. Security posture and data handling are documented in `SECURITY.md` and `PRIVACY.md` — keep them in sync when permissions or storage change.

---

## Tech Stack & Build Configuration

- **Language / UI:** Kotlin `1.9.24`, Jetpack Compose (BOM `2024.02.00`), Material 3, Compose Compiler `1.5.14`
- **Build System:** Gradle `8.7`, Android Gradle Plugin `8.4.2`, KSP `1.9.24-1.0.20`
- **SDK Targets:** `compileSdk = 36`, `minSdk = 26`, `targetSdk = 34`, `jvmTarget = 1.8`
- **Persistence:**
  - Room `2.6.1` (`strict_clock_database`, schema version `6`)
  - Jetpack DataStore Preferences `1.0.0` (`settings`)
- **Testing:** JUnit 4, `kotlinx-coroutines-test`, `room-testing`, Robolectric `4.12.2`, `androidx.compose.ui:ui-test-junit4`
  - Unit tests run with `isIncludeAndroidResources = true` and forced `en-US` JVM locale (`app/build.gradle.kts`).

---

## Common Commands

Run from the repository root:

```bash
# Run all unit & Robolectric/Compose UI tests
./gradlew testDebugUnitTest --no-daemon

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires keys/matco-release.jks and KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD env vars)
./gradlew assembleRelease

# Run Android lint checks
./gradlew lintDebug
```

---

## Architecture & Directory Structure

The app uses manual dependency injection via `StrictClockApplication` (lazy singletons) and `AlarmViewModelFactory`, with unidirectional data flow (`StateFlow` + Jetpack Compose).

```
app/src/main/java/com/efe/alarm/
├── StrictClockApplication.kt     # App-level singletons: database, repository, scheduler, userPreferencesRepository, ThemeManager init
├── MainActivity.kt               # Single-activity host, lock-screen flags (showWhenLocked/turnScreenOn/keepScreenOn), intent state
├── data/
│   ├── AlarmEntity.kt            # Room @Entity("alarms") with v6 Stitch Coquette fields
│   ├── AlarmDao.kt               # Room DAO (Flow<List<AlarmEntity>> + sync queries)
│   ├── AlarmRepository.kt        # Repository wrapping AlarmDao
│   ├── AppDatabase.kt            # Room DB v6 with MIGRATION_4_5 and MIGRATION_5_6
│   └── UserPreferencesRepository.kt # DataStore prefs + PBKDF2-HMAC-SHA256 Emergency PIN hashing & lockout
├── domain/missions/
│   ├── MissionModels.kt          # MissionType (7 missions) & MissionDifficulty (EASY, MEDIUM, HARD)
│   ├── MissionShuffleUtils.kt    # Shared non-identical shuffle + rotation fallback helper
│   ├── SnoozePolicy.kt           # Single source of truth for "snooze is a privilege" (UI + action path)
│   ├── MathMissionEngine.kt      # Classic, Missing operand, Comparison sub-modes
│   ├── TypingMissionEngine.kt    # Phrase / attention code typing
│   ├── PatternMissionEngine.kt   # Sequential tap ordering
│   ├── MemoryMissionEngine.kt    # Highlighted grid recall
│   ├── StroopMissionEngine.kt    # Word meaning vs. ink color conflict
│   ├── ShakeMissionEngine.kt     # Rapid tap / accelerometer energy fill
│   └── ComboMissionEngine.kt     # 5-step chain (MATH -> STROOP -> MEMORY -> PATTERN -> SHAKE) with 20s inactivity reset
├── service/
│   ├── NotificationIds.kt        # Centralized notification IDs (ALARM, TIMER, FALLBACK_ALARM, WAKE_UP_CHECK, STOPWATCH)
│   ├── AlarmScheduler.kt         # AlarmManager exact scheduling (alarm, snooze, wake-up check, wake-up timeout)
│   ├── AlarmReceiver.kt          # Triggers AlarmService when alarm fires
│   ├── AlarmService.kt           # Foreground mediaPlayback service; holds active alarm StateFlows, progressive volume & volume lock
│   ├── WakeUpCheckReceiver.kt    # 3-min post-dismissal check + 35s timeout -> HARD siren alarm
│   ├── BootReceiver.kt           # Reschedules active alarms after BOOT_COMPLETED
│   ├── AntiPowerOffService.kt    # AccessibilityService blocking SystemUI power menu while AlarmService.isRinging
│   ├── StopwatchManager.kt / StopwatchService.kt
│   └── TimerManager.kt / TimerService.kt
├── ui/
│   ├── StrictClockApp.kt         # Top-level UI router (priority: Ringing -> WakeUpCheck -> PermissionGate -> MissionPreview -> Utility -> Dock)
│   ├── AlarmViewModel.kt         # Main ViewModel managing alarms, modals, streak, PIN, and wake-up checks
│   ├── StopwatchScreen.kt / TimerScreen.kt
│   ├── missions/                 # MissionRunnerRouter.kt, MissionCommonChrome.kt, and 7 *MissionView.kt composables
│   ├── screens/                  # AlarmsHomeScreen (+ AlarmCardComponents, HomeHeaderAndBanners),
│   │                             # AlarmEditModal (+ AlarmEditSections, AlarmSoundAndWallpaperPickers),
│   │                             # AlarmRingingScreen (+ AlarmRingingComponents, EmergencyPinDialog),
│   │                             # MissionsHubScreen, StreakScreen, ProfileSettingsScreen,
│   │                             # PermissionGateScreen (+ PermissionGateComponents), WakeUpCheckModal
│   └── theme/                    # StitchCoquetteTokens.kt, CoquetteComponents.kt, Theme.kt, ThemeManager.kt, Motion.kt, Type.kt
└── utils/
    ├── AlarmUtils.kt             # Next trigger time calculation & formatting
    ├── MediaUtils.kt             # Ringtone/sound playback helpers
    └── PermissionHelper.kt       # Exact alarm, notifications, battery optimization, accessibility checks
```

### Reference & Design Directories
- `alarm-prompts/`: Turkish UI/UX design specifications (`DESIGN.md`, `00`–`12`) for each screen and mission.
- `docs/licenses/`: third-party license texts (e.g. `PlusJakartaSans-OFL.txt` for the bundled typeface).
- `docs/assets/`: source artwork (mascot icons) plus `docs/assets/screenshots/` (README gallery shots, captured with `scripts/screenshots.sh`).
- `SECURITY.md` / `PRIVACY.md`: vulnerability reporting process and the on-device-only data story.
- `docs/perf/`: performance budget, measurement method and the regressions fixed in review.
- `docs/superpowers/plans/`: Architectural and merge implementation plans.
- `app/src/test/java/com/efe/alarm/`:
  - `data/AlarmMigrationAndDaoTest.kt`
  - `domain/missions/AllSevenMissionsEngineTest.kt`
  - `service/AlarmLogicAndBugFixTest.kt`
  - `ui/StitchUiAndDockTest.kt`

---

## Core Conventions & Guardrails

### 1. The 7-Mission Contract
Only the 7 `MissionType` values (`MATH`, `TYPING`, `PATTERN`, `MEMORY`, `STROOP`, `SHAKE`, `COMBO`) are supported.
- Legacy values (`QR_CODE`, `CAMERA`, `AI_CAMERA`, `PUZZLE`, `REFLEX`, `NONE`) are mapped safely in `MissionType.fromStorageKey` and `AppDatabase.MIGRATION_5_6`.
- If you add or modify fields on `AlarmEntity`, you **must** increment the `@Database(version = ...)` in `AppDatabase.kt`, provide an explicit `Migration`, and update `AlarmMigrationAndDaoTest.kt`.

### 2. Design System & Theming
- The app supports **Light Pink** (`StitchLightTokens`), **Dark Neon Pink** (`StitchDarkNeonTokens`), **AMOLED Black** (`StitchAmoledTokens`) and **Court Night** (`CourtNightTokens`, navy + burnt orange) via `LocalCoquettePalette.current` (`CoquettePalette`). Theme selection is modelled by `ThemePreset` (4 presets) while storage stays `theme_mode` + `is_amoled` in DataStore — no preference migration.
- **Ornament flag:** `CoquettePalette.decoration` (`ThemeDecoration.RIBBON` / `PLAIN`) is the single switch for coquette ribbons. `PLAIN` themes (Court Night) render no bow glyph and no `🎀` suffix: use `palette.showsRibbons` / `palette.bowSuffix`, never a literal `🎀` in a label.
- **Do not hardcode colors** in UI composables; always use `LocalCoquettePalette.current` tokens and `StitchTextStyles` / `CoquetteComponents`.
- **Court Night contrast:** `textInverse` is ink (`#0A101C`) because white on `#F97316` is only 2.9:1; ink is 6.8–8.1:1 across the CTA gradient. `StitchUiAndDockTest.courtNightPalette_meetsContrastBudget` enforces it.
- **AMOLED rules** (`palette.isOled == true`): true-black `background`, near-black `cardSurface`, **no drop shadows** (invisible on OLED), separation comes from the rim-light border baked into `CoquetteCard` / `PrimaryPinkButton` / dock, and `surfaceSecondary` must stay near-black (`#170B12`) instead of the neon `#2E1422`. Any new surface that uses `shadow()` or a `linearGradient(cardSurface, surfaceSecondary)` must branch on `isOled`.
- **Contrast budget:** AMOLED text tokens are tuned to clear WCAG AA on the near-black card (`TextMuted` 5.6:1, `PrimaryDeep` 6.5:1). `StitchUiAndDockTest` asserts these values — update the test only together with the token.
- **Theme switching** cross-fades *all* palette tokens (320 ms) through `CoquetteTheme`; only `isDark` / `isOled` snap.
- **Language:** All user-facing UI strings, labels, and notifications are in **Turkish**. Code symbols, KDoc comments, and tests should remain in **English**.

### 3. Motion System
- All animation timing/easing lives in `ui/theme/Motion.kt`. **Never** invent ad-hoc durations in a screen; use `Motion.Instant/Fast/Base/Emphasized/Slow` and `Motion.Standard/Decelerate/Accelerate`.
- Respect reduced motion: read `LocalMotionEnabled` (provided by `CoquetteTheme` from `ValueAnimator.areAnimatorsEnabled()`) and fall back to `snap()` / `tween(0)`.
- Animate only through `graphicsLayer` (translation/scale/alpha). No layout-thrashing animations in lists.
- **Critical path** (ringing dismiss, PIN, permission actions) may fade in but must never delay a tap; entrance animations are capped at `Motion.Slow` and only touch the graphics layer.
- Tab changes use `AnimatedContent` in `StrictClockApp` (direction = `DockTab.ordinal` delta). Full-screen surfaces (mission preview, alarm editor, stopwatch/timer) are **overlays above the tab host** so both open and close transitions play — do not reintroduce early `return`s for them.
- Snackbars must use `CoquetteSnackbar` (the Material default renders a white slab on dark/AMOLED palettes).
- **No infinite decorative loops** on always-visible screens. Use
  `rememberSettledPulse(...)` from `Motion.kt` so the animation runs a few cycles and rests.

### 4. Performance Budget
- Idle frame production: **≤ 2 frames / 5 s** on every tab (measured with `scripts/perf.sh`).
- PSS: ≤ 160 MB. Modal (alarm editor) open/close must not leak (5× open/close, then idle).
- Cold start: ≤ 1500 ms on a debug build, ≤ 500 ms on release.
- Verify with `SERIAL=<device> ./scripts/perf.sh --check` before shipping UI work.
- Measure with **text-based** navigation (`scripts/ui_tap.py`). Coordinate taps silently measured
  the wrong tab during review and produced a false "render loop" (see `docs/perf/README.md`).
- Full numbers, method and known emulator caveats: `docs/perf/README.md`.

### 5. Compose Layout & State Rules
- **Avoid nested `verticalScroll`:** `ComboMissionView` embeds individual mission views as steps. Never wrap an embedded mission view in an unbounded `verticalScroll` inside another scrollable container (causes Compose measurement crashes; see `0bd5c14`).
- **UI Routing Priority:** `StrictClockApp.kt` enforces a strict priority stack (`AlarmRingingScreen` > `WakeUpCheckModal` > `PermissionGateScreen` > `MissionRunnerScreen` preview > `UtilityOverlay` > `CoquetteDockBar` tabs). Preserve this order so active alarms cannot be bypassed.

### 6. Background Services, Security & Permissions
- **Emergency PIN (`UserPreferencesRepository`):** new PINs must be at least `MIN_PIN_LENGTH` (6) characters and are stored only as `PBKDF2WithHmacSHA256` hashes (100,000 iterations, 16-byte per-PIN salt, constant-time `MessageDigest.isEqual` compare). Legacy unsalted SHA-256 values migrate on first successful verification via `writePinHash` (which intentionally skips the length rule so short legacy PINs still upgrade). `recordPinAttemptResult` keeps an escalating ladder in DataStore — 5 wrong guesses per level, waits of 30 s → 5 min → 30 min → 1 h — and ignores attempts while a lockout is active.
- **Snooze limit (`SnoozePolicy`):** `AlarmViewModel.snoozeRingingAlarm` must check `SnoozePolicy.canSnooze(...)` *before* `stopService`. Hiding the button in the UI is never enough; without the guard an alarm could be dismissed for free.
- **No network / no cloud:** the app must not declare `INTERNET` or add analytics/Firebase unless a privacy review lands with it. There is no `google-services.json` and no `firestore.rules` to keep in sync today.
- **Fonts are bundled:** `res/font/plus_jakarta_sans_*.ttf` (SIL OFL, see `docs/licenses/`) back `PlusJakartaSansFontFamily`. Do **not** reintroduce `ui-text-google-fonts` / `GoogleFont.Provider` with `certificates = emptyList()`.
- **Notifications:** alarm notifications use `VISIBILITY_PRIVATE`, so the user-defined alarm label stays off the lock screen. Keep it private unless a public version is supplied.
- **Accessibility scope:** `accessibility_service_config.xml` restricts `packageNames` to the SystemUI power-menu packages and keeps `canRetrieveWindowContent="false"`; widen it only with a matching `AntiPowerOffService` change.
- **Anti-Power-Off (`AntiPowerOffService`):** Only intercepts `com.android.systemui` power/shutdown dialogs when `AlarmService.isRinging` is `true`, throttled to 500ms. **Never** intercept events where `event.packageName == this.packageName`, or internal dialogs like `EmergencyPinDialog` will be dismissed.
- **BroadcastReceivers (`AlarmReceiver`, `WakeUpCheckReceiver`):** Use `goAsync()` with `withTimeout` when accessing Room/DataStore, and always fall back to a high-priority notification if `startForegroundService` throws on background restrictions.
- **Launcher Aliases:** `MainActivity` is launched through 5 `activity-alias` entries (`AliasIcon1`..`AliasIcon5`) in `AndroidManifest.xml` to support dynamic mascot app icons. Keep `MainActivity` `exported="false"` and preserve the aliases.

---

## Verification Expectations

Before finishing any code change:
1. Run `./gradlew testDebugUnitTest --no-daemon` and confirm all unit, Room migration, and Compose UI tests pass.
2. If modifying `AndroidManifest.xml`, services, or Compose layouts, verify `./gradlew assembleDebug` succeeds cleanly.
