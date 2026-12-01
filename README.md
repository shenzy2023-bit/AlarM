# AlarM

sup! welcome to AlarM (formerly Mascot) — a fork of [Hotaro26/Mascot](https://github.com/Hotaro26/Mascot): an evil open-source alarm app that literally *forces* you out of bed. if you're the type who snoozes 50 times and ends up late to everything, you kinda need this.

AlarM is a mission-locked morning alarm: it won't shut up until you finish a real cognitive or reflex task. everything runs on-device, and all of it wears the **Sweet Pink & Ribbon Coquette** design system.

### Key Features (Why this app is truly evil)
- **7 Morning Missions:** Math (classic / missing operand / comparison), Typing, Tap-the-pattern, Memory matrix, Stroop colour conflict, Shake & reflex, and a 5-step Combo chain that resets after 20 seconds of inactivity.
- **Snooze is a privilege:** pick 0–2 snoozes per alarm; once they're gone, only the mission turns the alarm off.
- **3-Minute Wake-Up Check:** after dismissing, the app checks you're actually awake — miss it and the siren comes back.
- **Anti Power-Off:** the Accessibility guard blocks the system power menu while the alarm is ringing. There is **no** Device Admin / uninstall blocker — see [Security & limitations](#security--limitations).
- **Volume Lock + Progressive Volume:** you can't sneak the volume down; the alarm gets louder instead.
- **Emergency PIN:** a PBKDF2-HMAC-SHA256 (100k iterations, per-PIN salt) escape hatch for real emergencies, with an escalating lockout (30 s → 5 min → 30 min → 1 h) after every 5 wrong tries.
- **Four themes:** Light Pink, Dark Neon Pink, a true-black **AMOLED** mode and **Court Night** (navy + burnt orange); each has OLED-specific surfaces (no washed-out grey cards, no invisible shadows).
- **Liquid glass, properly:** a Haze-backed frosted dock with a drag-to-switch blob, per-tab scroll memory and a full motion system (tab transitions, sheet choreography, rolling clock, accordion missions, animated gate progress).
- **Time tools:** stopwatch and timer live in the same app, behind the same design language.

<div align="center">
  
## Screenshots
<table>
  <tr>
    <td><img src="https://github.com/user-attachments/assets/223e8bb2-88f8-4d04-8c69-c260d872d77e" width="250"></td>
    <td><img src="https://github.com/user-attachments/assets/6c62f443-db78-4d8c-b27e-0bd910e30bdc" width="250"></td>
    <td><img src="https://github.com/user-attachments/assets/471d60ee-06d8-426a-9489-b01d1bba4781" width="250"></td>
  </tr>
  <tr>
    <td><img src="https://github.com/user-attachments/assets/294841f6-b569-48f2-87f1-814d2e0c23ba" width="250"></td>
    <td><img src="https://github.com/user-attachments/assets/8ac1e114-e1fe-4844-a83d-3970e14327ff" width="250"></td>
    <td><img src="https://github.com/user-attachments/assets/a2b01678-f239-4efd-8293-b28637ea7dd3" width="250"></td>
  </tr>
</table>

</div>

<details>
  <summary>Old Screenshots</summary>
  
## Screenshots
| | | | | |
|:---:|:---:|:---:|:---:|:---:|
| <img width="200" alt="Screenshot_20260711-215802_mascot" src="https://github.com/user-attachments/assets/cad64fa7-68c2-4c18-a707-91a6bd1e769b" /> | <img width="200" alt="Screenshot_20260711-215807_mascot" src="https://github.com/user-attachments/assets/6b74c0fb-a328-492f-bee0-4e6b016bee27" /> | <img width="200" alt="Screenshot_20260711-182217_mastco" src="https://github.com/user-attachments/assets/8cbe5b5e-1f39-4e05-9bba-2b2bf5346353" /> | <img width="200" alt="Screenshot_20260711-182400_mastco" src="https://github.com/user-attachments/assets/2b074c5d-5c27-41c6-ba2e-989f2195ca3e" /> | <img width="200" alt="Screenshot_20260711-182600_mastco" src="https://github.com/user-attachments/assets/28e67025-5613-4b23-870d-a1c92d5fe6d4" /> |
| <img width="200" alt="Screenshot_20260711-203449_System UI" src="https://github.com/user-attachments/assets/28a1df36-242c-49b8-88ba-9c51a757ef90" /> | <img width="200" alt="Screenshot_20260711-215726_mascot" src="https://github.com/user-attachments/assets/ae9b815e-7032-4385-aecd-f15c005e8a2a" /> | <img width="200" alt="Screenshot_20260711-215730_mascot" src="https://github.com/user-attachments/assets/11f45e11-27f8-4639-af57-8bf10cb1ffeb" /> | <img width="200" alt="Screenshot_20260711-215735_mascot" src="https://github.com/user-attachments/assets/e58de9a4-ffcd-402c-97c7-7a6614a6679d" /> | <img width="200" alt="Screenshot_20260711-215739_mascot" src="https://github.com/user-attachments/assets/2da14be3-66c1-4b54-946f-0d728ba749e1" /> |

## Tablet ui

| | | |
|:---:|:---:|:---:|
| <img width="300" alt="Screenshot_20260711-220644_mascot" src="https://github.com/user-attachments/assets/977a7b2d-b7d1-4492-b2cb-ad6849227eed" /> | <img width="300" alt="Screenshot_20260711-220540_mascot" src="https://github.com/user-attachments/assets/f04bb148-f266-4a79-bedc-095fc4fc0f93" /> | <img width="300" alt="Screenshot_20260711-220556_mascot" src="https://github.com/user-attachments/assets/4be1607d-bf21-49d4-9993-6eedec8916bd" /> |
| <img width="300" alt="Screenshot_20260711-220609_mascot" src="https://github.com/user-attachments/assets/eca9f55c-c7ca-4cf7-91a7-1229c392ef68" /> | <img width="300" alt="Screenshot_20260711-220629_mascot" src="https://github.com/user-attachments/assets/331936a5-c852-4a90-b157-1114ccaed223" /> | <img width="300" alt="Screenshot_20260711-220637_mascot" src="https://github.com/user-attachments/assets/7a81fbb2-2b89-4745-b681-51f3dc9c56d3" /> |
</details>


### What's under the hood?

I built this thing using some pretty cool stuff:
- **Kotlin & Jetpack Compose:** the whole UI, with a shared motion language (`ui/theme/Motion.kt`) so every screen moves at the same rhythm.
- **Haze:** real backdrop blur behind the liquid-glass dock and the floating clock header.
- **Room + DataStore:** alarms live in Room (schema v6, explicit migrations); theme, PIN hash and preferences live in DataStore.
- **Coroutines & Foreground Services:** keeps the alarm, wake-up check, timer and stopwatch alive in the background so you can't escape it.
- **AlarmManager exact scheduling** with notification fallbacks for background-start restrictions.

### How to build it locally

if you wanna mess with the code or build it yourself, it's super easy.

1. clone the repo:
   ```bash
   git clone https://github.com/shenzy2023-bit/AlarM.git
   cd AlarM
   ```
2. open the project in Android Studio (or whatever you use).
3. let Gradle sync all the dependencies.
4. hit the run button or build an APK from the command line:
   ```bash
   ./gradlew assembleDebug
   ```
5. install the APK on your phone and try not to throw it at a wall when the alarm goes off.

### Contributing

wanna add a new feature or fix a bug? bet. i'm totally down for pull requests. 
1. fork the repo.
2. create a new branch (`git checkout -b feature/your-cool-idea`).
3. make your changes and commit them.
4. push to your fork and open a PR.

just make sure your code isn't super messy and you're good to go.
## Localization:
[Help translate the AlarM App on Crowdin](https://crowdin.com/project/mascot-app)

### License

AlarM is licensed under the [MIT License](LICENSE). do whatever you want with the code, just don't blame me if you still sleep through your math problems.

## Security & limitations

- **No network, no telemetry.** the app has no `INTERNET` permission, no analytics SDK and no cloud sync; alarms, streaks and the PIN hash never leave the device (Room + DataStore only, `allowBackup=false`).
- **No Device Admin / uninstall blocker.** an earlier upstream version advertised one; this fork does not ship it, so Android's normal app-uninstall flow still works.
- **Anti Power-Off is a convenience guard, not a security boundary.** Android allows the user (or their OEM) to revoke the accessibility service at any time, and root/ADB users can always force-stop the app.
- **Emergency PIN hardening.** PINs are stored only as salted PBKDF2-HMAC-SHA256 hashes, compared in constant time, and every 5 wrong guesses trigger an escalating lockout stored in DataStore.
- **Only system-protected boot broadcasts are accepted.** the boot receiver ignores spoofable vendor "quickboot" actions, and every PendingIntent is immutable.

found a vulnerability? please read [SECURITY.md](SECURITY.md) before opening a public issue. what data the app touches is described in [PRIVACY.md](PRIVACY.md).

## Credits

- original project: [Hotaro26/Mascot](https://github.com/Hotaro26/Mascot) (MIT).
- typeface: [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans), SIL Open Font License 1.1 — bundled under `app/src/main/res/font`, license text in [`docs/licenses/PlusJakartaSans-OFL.txt`](docs/licenses/PlusJakartaSans-OFL.txt).


