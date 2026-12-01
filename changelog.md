# AlarM — Changelog

## 2026-11-30 — "Kort Gecesi" (Court Night) dördüncü tema
- Yeni koyu tema: lacivert zemin (`#0A101C`) + basketbol turuncusu (`#F97316`), court-line mavisi aksan (`#60A5FA`).
- `ThemePreset` (4 preset) + `CourtNightTokens` / `courtNightPalette()`; DataStore şeması değişmedi.
- `CoquettePalette.decoration` (`RIBBON` / `PLAIN`): bu temada tüm kurdele/fiyonk ve `🎀` sonekleri kapalı, pembe temalarda aynen duruyor.
- Profil > Tema Görünümü artık 2×2 grid (Açık Pembe / Koyu Neon / AMOLED Siyah / Kort Gecesi).
- Turuncu dolgu üzerinde mürekkep metin (`textInverse = #0A101C`); kontrast testi eklendi.

---

# Mascot / StrictClock v1.4 Release

## What's New 🚀
- **Stopwatch Service**: Introduced a new foreground service for the Stopwatch to keep it running smoothly in the background, complete with a persistent notification.
- **Material 3 Expressive UI Redesign**: 
  - Upgraded settings toggles and components to use a new `ExpressiveSwitch`.
  - Upgraded the Flashbang settings to use a custom animated `ExpressiveSlider`, featuring shape morphing, bold primary colors, and spring physics conforming to the latest Android 14+ / Material You Expressive guidelines.
- **Tablet UI Improvements**: Refined the layout and split-screen behavior for the WakeUpScreen on tablet devices in landscape mode.
- **Timer Persistence**: Enhanced the Timer component with `SharedPreferences` to ensure timer settings persist across app restarts.
- **Notification Improvements**: Switched app icons and notifications to use the updated `v2` channel IDs.
- **Cleanup**: Removed legacy demo alarms and optimized the `AlarmViewModel.kt`.

## Under the Hood 🛠️
- Updated `versionCode` to 5.
- Target API remains 34 (Android 14).
