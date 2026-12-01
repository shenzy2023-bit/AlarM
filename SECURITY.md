# Security Policy

## Supported versions

Only the latest `main` branch and the newest tagged release are supported. Older APKs are not
patched.

## Reporting a vulnerability

**Do not open a public issue for a security problem.**

Use GitHub's private reporting flow: **Security → Advisories → Report a vulnerability**
(<https://github.com/shenzy2023-bit/AlarM/security/advisories/new>).

Please include:

- affected version / commit,
- Android version and device (or emulator image),
- steps to reproduce, and the impact you expect,
- any proof-of-concept code or logs (strip personal data first).

You can expect an acknowledgement within a few days. Once a fix ships, the advisory is published
with credit unless you ask to stay anonymous.

## Scope

In scope:

- the app's own components (activities, services, receivers, accessibility service),
- alarm dismissal, snooze and wake-up-check enforcement,
- the emergency PIN implementation and its lockout ladder,
- local storage (Room database, DataStore preferences, wallpaper/sound URIs),
- anything that leaks data off-device.

Out of scope:

- anything that requires root, an unlocked bootloader, a debug build, or `adb`/`run-as` access,
- a user disabling the accessibility service or revoking permissions (that is a documented,
  user-controlled action, not a bypass of the app's own boundary),
- physical-access scenarios where the attacker can already uninstall the app,
- vulnerabilities in Android itself, OEM firmware, or third-party libraries (report those upstream;
  we will still bump the dependency).

## Design notes

- No network permission, no analytics, no cloud sync: everything is local.
- Emergency PIN: PBKDF2-HMAC-SHA256, 100,000 iterations, 16-byte random salt per PIN,
  constant-time comparison, escalating lockout persisted in DataStore.
- Every `PendingIntent` is immutable; only `BOOT_COMPLETED`/`MY_PACKAGE_REPLACED` are handled by the
  exported boot receiver.
- `android:allowBackup="false"`; alarm data never leaves the device through backup or adb backup.
