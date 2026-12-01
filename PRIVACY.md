# Privacy Policy

AlarM runs entirely on your device. There is no account, no server and no telemetry.

## What the app stores (locally only)

| Data | Where | Why |
| --- | --- | --- |
| Alarms (time, days, label, mission type, difficulty, sound/wallpaper URI) | Room database (`strict_clock_database`) | to schedule and ring alarms |
| Theme, volume-lock and wake-up-check preferences | DataStore (`settings`) | to restore your settings |
| Emergency PIN (as a salted PBKDF2-HMAC-SHA256 hash), failed-attempt count, lockout deadline | DataStore (`settings`) | to verify the emergency escape hatch |
| Wake-up streak and history dates | DataStore (`settings`) | streak screen |

The PIN itself is never stored, logged or displayed. Sound and wallpaper selections are URI
references to files you picked; the app does not copy them elsewhere.

## What the app does not do

- No `INTERNET` permission: it cannot send anything anywhere, and there is no analytics, crash
  reporting, ads or cloud sync.
- No contacts, location, camera, microphone, SMS or storage-wide access.
- No device-admin privileges and no uninstall blocking.
- No backup: `android:allowBackup="false"`, so alarm data and preferences are excluded from Android
  backup and device-to-device transfer.

## Permissions and why they exist

- `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` — ring exactly on time.
- `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED` — wake the device for the alarm and re-arm alarms after a
  reboot.
- `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `FOREGROUND_SERVICE_SPECIAL_USE`,
  `POST_NOTIFICATIONS`, `USE_FULL_SCREEN_INTENT` — keep the ringing alarm and its notification alive.
- `VIBRATE` — vibration alarms.
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` — optional, only offered from the permissions screen so
  aggressive OEM battery savers do not kill the alarm.
- Accessibility service (optional, user-enabled) — blocks the power menu while an alarm is ringing.
  It receives window-state events only from the system power-menu packages and cannot read screen
  content (`canRetrieveWindowContent="false"`).

## Removing your data

Uninstalling the app deletes the Room database and DataStore. Clearing app storage in Android
settings has the same effect.

## Contact

Open an issue at <https://github.com/shenzy2023-bit/AlarM/issues> or use the private reporting flow
described in [SECURITY.md](SECURITY.md).
