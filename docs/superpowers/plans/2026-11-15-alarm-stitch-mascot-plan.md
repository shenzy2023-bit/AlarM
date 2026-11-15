# AlarM (Stitch Coquette + Mascot Android Altyapısı) Birleşik Uygulama Planı

> **For agentic workers:** REQUIRED SUB-SKILL: Use `subagent-driven-development` (plus `dynamic-agent-orchestrator` and `dispatching-parallel-agents` for parallel waves) to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.
> **DURUM KAPISI (APPROVAL GATE):** Bu plan dosyası onay içindir. Kullanıcı açık onay vermeden **hiçbir uygulama kodu (`app/`, `build.gradle.kts`, `AndroidManifest.xml`) değiştirilmeyecektir.**

**Goal:** `Hotaro26/Mascot` yerel Android alarm/kilit servisi ve Room/DataStore altyapısını, Google Stitch `"Alarm App Design System"` (`projects/14707084489814639977`) 1-to-1 Coquette tasarım sistemi, 4 sekmeli alt dock (`Alarmlar`, `Görevler`, `Seri`, `Profil/Ayarlar`) ve yalnızca 7 görevle birleştirerek eksiksiz, hatasız ve Android emülatörde (`lumina_test`) doğrulanmış üretime hazır Kotlin/Jetpack Compose uygulamasına dönüştürmek.

**Architecture:** Tek modüllü Android (`com.hotaro.mascot`) Clean-Layered mimari: Room (`AppDatabase` v5 → v6 migration) + DataStore tabanlı kalıcı veri katmanı; `AlarmScheduler` (`AlarmManager.setAlarmClock`), `AlarmService` (foreground playback + progressive/locked volume + wake-up check zamanlayıcı), `BootReceiver` ve `AntiPowerOffService` servis katmanı; saf Kotlin test edilebilir `domain/missions/` motorları (7 görev + Zincir modu); `ui/theme/` 1-to-1 Stitch Coquette bileşenleri ve 4 sekmeli `AppDock` etrafında Compose ekranları.

**Tech Stack:** Kotlin `1.9.22` (veya JDK 21 uyumlu `1.9.24+`), Jetpack Compose BOM `2024.02.00`, Material 3 + Material Icons Extended, Room `2.6.1` (KSP), DataStore Preferences `1.0.0`, Gradle Wrapper `8.7` (Temurin JDK 21 uyumu), Android SDK (`/home/efe/Android/sdk`, AVD `lumina_test`), JUnit4 + Kotlin Coroutines Test + Compose UI Test + Robolectric (gerekirse), Google `Plus Jakarta Sans` font ailesi.

**Spec & Sources:**
- Stitch Projesi: `projects/14707084489814639977` (`DESIGN.md` + 13 DESIGN HTML ekranı: `3c85f7d3`, `db1bbc47`, `1dd0a716`, `d0bcc06e`, `04b34470`, `30f0f049`, `929ad3b5`, `e46d2650`, `32d1c9bc`, `9bc92679`, `a179c37e`, `d0e41627`, `6cafe3f5`)
- Yerel Şartname: `alarm-prompts/DESIGN.md`, `alarm-prompts/00-*.md` – `12-*.md`
- Temel Altyapı: `app/src/main/java/com/hotaro/mascot/**`

---

## Global Constraints (Değişmez Kurallar)

1. **Yalnızca 7 Görev (Kesin Kapsam):**
   - `1. Matematik Bulmacası` (`MathMissionView` — `classic`, `missing`, `comparison`)
   - `2. Cümle & Kod Yazma` (`TypingMissionView` — `sentences`, `captcha`, `unscramble` + özel niyet metni)
   - `3. Sıralı Dokunuş` (`PatternMissionView` — `ascending`, `descending`, `evens`)
   - `4. Hafıza Matrisi` (`MemoryMissionView` — `3x3`, `3x4`, `4x4`, `memorize -> recall`)
   - `5. Renk Çelişkisi (Stroop)` (`StroopMissionView` — `ink_color`, `word_meaning`, gerçek semantik mürekkep renkleri)
   - `6. Enerji & Refleks (Sallama)` (`ShakeMissionView` — `tap_burst`, `shake`, `rhythm` + 0-100% bar, 250ms/-1 decay, akselerometre)
   - `7. Karışık Zincir Modu (Combo)` (`ComboMissionView` — `math -> stroop -> memory -> pattern -> shake`, 20s hareketsizlikte başa sarma + ses artışı)
   - **Kapsam Dışı / Kaldırılacaklar:** Eski Mascot QR Kod (`QRScannerView`, `QrManagementScreen`) ve AI Kamera Nesne Tanıma (`CameraChallengeView`, ML Kit Image Labeling / Barcode, CameraX) görev seçicilerden, `ChallengeType` akışından ve `AndroidManifest.xml` zorunlu kamera akışından çıkarılır (kullanılmayan bağımlılıkların temizlenmesi APK boyutunu küçültür ve gereksiz kamera iznini ortadan kaldırır).
2. **4 Sekmeli Alt Dock (Kesin Navigasyon):**
   - Alt dock yalnızca şu 4 sekmeden oluşur: **`Alarmlar`** (`Icons.Rounded.Alarm`), **`Görevler`** (`Icons.Rounded.Extension`), **`Seri`** (`Icons.Rounded.LocalFireDepartment`), **`Profil/Ayarlar`** (`Icons.Rounded.Face3` veya `Icons.Rounded.Person`).
   - Eski Mascot `ClockOnly` / `Timer` / `Stopwatch` / `ZenMode` ana dock dışına alınır (gerekirse yalnızca `Profil/Ayarlar` altından ek araç olarak bağlanır; ana dock asla bozulmaz).
3. **Stitch Birebir (1-to-1) Tasarım Sadakati + `unslop` Türkçe Kopya:**
   - Varsayılan ana tema `Sweet Pink & Ribbon Coquette`: Arka plan `#FFF5F8`, Kart `#FFFFFF`, İkincil yüzey `#FFE8F0` / `#FFF0F5`, Kenarlık `#F8C4D8` (1dp) / `#EC4899` (aktif 2dp), Metin `#4A152B` / `#8A4260` / `#B87A93`, Vurgu `#FF4D8D` -> `#E63E7A`, Başarı `#10B981`, Tehlike `#F43F5E`.
   - İmza bileşenler: `RibbonBanner`, `MiniBowBadge` (🎀 rozeti), `LaceDivider` (dantel/noktalı bölücü), `PinkToggleSwitch`, `CoquetteCard`, `DockBar`, One UI Alarm Wallpaper Önizleme kartları (`Klasik Pembe`, `Sakura Şafağı`, `Pamuk Bulut`, `Gece Kirazı` + Stitch `Koyu Neon Pembe & Uyku Kadranı` `db1bbc47` opsiyonel koyu tema seçeneği).
   - Tüm arayüz metinleri Stitch HTML ekranlarındaki Türkçe metinlerle eşleşir; yapay zekâ klişeleri (`unslop` kuralı) yasaktır.
   - Dokunma hedefleri `>= 48.dp` (`DESIGN.md` min `44px` standardını aşar) ve font ölçeği `Plus Jakarta Sans` + `tabular-nums` (`fontFeatureSettings = "tnum"`).
4. **Düzeltilmesi Zorunlu Mascot Altyapı Hataları:**
   - **Bug #1 (`AlarmReceiver.kt`):** `MATH_OPERATIONS` ve `MATH_DIFFICULTY` (ve yeni Stitch alarm konfigürasyon alanları) `AlarmService`'e aktarılırken düşüyor; tüm alarm payload'ı `AlarmEntity` ID'si üzerinden `AlarmService` içinde Room'dan da teyit edilerek yüklenecek.
   - **Bug #2 (`StrictClockApp.kt` / kapatma akışı):** `Thread { runBlocking { ... } }` ile coroutine anti-pattern'ı ve tekrarlı alarmların kapatıldıktan sonra bir sonraki gün için yeniden kurulamaması (`scheduler.schedule(alarm)`) düzeltilecek.
   - **Bug #3 (`WakeUpScreen.kt`):** Görev ekranı alarmın kendi `difficulty`/`rounds`/`customPhrase`/`mathOperations` değerlerini yoksayıp global `SharedPreferences` okuyordu; doğrudan tetiklenen alarmın parametrelerini kullanacak.
   - **Bug #4 (`PermissionsScreen.kt`):** Android 14+ `USE_FULL_SCREEN_INTENT` (`NotificationManager.canUseFullScreenIntent()`) ve Pil Optimizasyonu Muafiyeti (`PowerManager.isIgnoringBatteryOptimizations`) kontrolleri ile `Lifecycle.Event.ON_RESUME` otomatik yenileme eksikti; 4 adımlı Stitch `PermissionGate` ile tamamlanacak.
   - **Bug #5 (Eksik Özellikler):** `AlarmEntity` şeması etiket, zorluk, tur sayısı, özel niyet cümlesi, ses modu (`melody`, `classic`, `bell`, `siren`, `custom`), kademeli ses artışı, ses kilidi, One UI duvar kâğıdı teması/URI, erteleme limiti (`0/1/2`) ve `3 Dk Uyanma Kontrolü` bayrağını içermiyordu; Room v5→v6 migrasyonu ve `WakeUpCheckReceiver` eklenecek.

---

## Multi-CLI & Subagent Orkestrasyon Matrisi

> **Canlı Kota & Hazır Durum Telemetrisi (`codexbar` & ortam kontrolü çıktısı):**
> - **Antigravity:** Gemini 5h `%89`, Gemini Weekly `%94`, Gemini 4 Argon `%99`, Claude/GPT 5h `%100` (ancak Claude/GPT Weekly `%1` — kritik kota!).
> - **Kurulu Yerel CLI'lar:** `claude 2.1.299`, `codex 0.167.0`, `kilo 7.5.15`, `opencode 1.18.34`, `hermes v0.22.5`, `ollama` (`qwen2.5-coder:14b`, `deepseek-coder-v2:latest`, `qwen3.5:latest`, `llama3.2:3b`), `codexbar`, `adb` + AVD `lumina_test`.
> - **Kota Bilinci & Fallback Kuralı:** Her dalga (Wave) başında `codexbar` çalışır. Claude/GPT haftalık kotasını korumak için ağır paralel kod üretimi **`opencode`** (ücretsiz hızlı modeller: `opencode/deepseek-v4.1-flash-free`, `opencode/glm-5.3-flash-free`, `opencode/big-pickle`) ve sıfır-maliyetli **`ollama`** (`qwen2.5-coder:14b`, `deepseek-coder-v2:latest`) üzerine dağıtılır; **`claude`** ve **`codex`** ise yüksek kaldıraçlı mimari karar, servis güvenliği, diff incelemesi ve karmaşık bug kök-neden analizine ayrılır.

| Görev Alanı / Rol | Birincil Araç (CLI / Subagent) | Model / Bayrak | Yedek (Fallback) | Neden En İyisi? |
| :--- | :--- | :--- | :--- | :--- |
| **Ana Orkestratör & Birleştirme** | Antigravity Ana Ajan (`subagent-driven-development`) | `Gemini` (`%89-94` kota) | — | İş akışı kontrolü, dalga senkronizasyonu, `worktree` birleştirme |
| **Kota & Model Yönlendirme** | `codexbar` CLI | `codexbar usage --provider all` | Manuel kontrol | Gerçek zamanlı kota okuma (`dynamic-agent-orchestrator`) |
| **Mimari & Zorlu Android Servisleri** | **`claude`** CLI + `self` subagent | `~/.local/bin/claude -p --model sonnet` | `Gemini Pro` subagent | `AlarmService`, `AntiPowerOffService`, Room migrasyon ve yaşam döngüsü derinliği |
| **Kod İnceleme & State-Machine Denetimi** | **`codex`** CLI + `code-reviewer` subagent | `~/.local/bin/codex review` / `exec` | `code-reviewer` (`flash`) | Diff bazlı deterministik hata avı, Race Condition ve Compose state sızıntısı analizi |
| **Paralel Modül & 7 Görev Motoru Üretimi** | **`opencode`** CLI + `research` / `android-engine-specialist` | `opencode run -m opencode/deepseek-v4.1-flash-free` | `opencode/glm-5.3-flash-free` | Yüksek hızlı paralel Kotlin üretimi, Antigravity kotası harcamaz |
| **Stitch UI Bileşen & Token Doğrulama** | **`kilo`** CLI + `stitch-compose-ui-artisan` (`define_subagent`) | `kilo run -m kilo/~google/gemini-pro-latest` | `opencode/big-pickle` (eğer kilo auth yoksa) | Stitch HTML/CSS hex/spacing/typography birebir Compose port kontrolü |
| **Sıfır-Maliyetli Test, Fixture & Copy Lint** | **`ollama`** CLI | `ollama run qwen2.5-coder:14b` & `deepseek-coder-v2:latest` & `qwen3.5:latest` | `llama3.2:3b` (kopya kontrol) | Sıfır token maliyetiyle PICT test matrisleri, mock veriler, Compose Preview ve `unslop` taraması |
| **Otonom Emülatör Test & Logcat Ajanı** | **`hermes`** CLI + **`adb`** (`adb-android-bridge`) | `~/.local/bin/hermes` + `adb -s emulator-5554` | `run_command` shell betiği | `lumina_test` AVD açma, APK kurulumu, izin verme, alarm tetikleme ve logcat triajı |
| **Test Stratejisi & TDD Kapısı** | **`test-engineer`** subagent | `inherit` / `flash` | `ollama qwen2.5-coder:14b` | `pypict-testing` + `test-driven-development` Red-Green-Refactor |
| **Güvenlik Denetimi** | **`security-auditor`** subagent | `pro` / `inherit` | **`claude`** + **`codex`** | AccessibilityService, Receiver exported flags, PendingIntent, PIN kilit direnci |

### Dalga (Wave) & Paralel İş Akışı Diyagramı

```
Wave 0: İzole Worktree + Gradle/JDK21/SDK Kurulumu [Antigravity + hermes/adb precheck]
   │
   ├──► Wave 1A: Room v5→v6 + DataStore + Repository [claude + test-engineer (branch worktree)]
   ├──► Wave 1B: Bug #1-#5 Servis/Receiver/WakeUpCheck Altyapısı [claude + codex review (branch worktree)]
   └──► Wave 1C: 7 Saf Kotlin Görev Motoru (`domain/missions/`) [opencode + ollama + codex (branch worktree)]
            │
            ▼ (Merge + Unit Test Gate `./gradlew testDebugUnitTest`)
   ├──► Wave 2A: Stitch 1-to-1 Design System & Coquette UI Bileşenleri (`ui/theme/`) [kilo/opencode + stitch-compose-ui-artisan]
   └──► Wave 2B: 4-Sekmeli Dock + `Alarmlar` Ana Ekran + `Yeni/Düzenle Modal` + `PermissionGate` [stitch-compose-ui-artisan + unslop]
            │
            ▼
   ├──► Wave 3A: `Alarm Çalma Ekranı` (Moon Dial + Ses Kilidi + Acil PIN) [claude + stitch-compose-ui-artisan]
   ├──► Wave 3B: 7 Görev UI Ekranı (`Math`, `Typing`, `Pattern`, `Memory`, `Stroop`, `Shake`, `Combo`) [opencode + kilo + ollama]
   └──► Wave 3C: `Görevler`, `Seri`, `Profil/Ayarlar` Sekmeleri + `WakeUpCheckModal` [opencode + stitch-compose-ui-artisan]
            │
            ▼
   Wave 4: Entegrasyon, Compose UI Testleri, Güvenlik & Kod İncelemesi [security-auditor + code-reviewer + codex review]
            │
            ▼
   Wave 5: `lumina_test` Emülatöründe Uçtan Uca ADB Doğrulaması & Ekran Görüntüsü [hermes + adb + verification-before-completion]
```

---

## Skill Kullanım Haritası

| Dalga / Aşama | Zorunlu Kullanılacak Skiller (`SKILL.md` okunarak uygulanır) |
| :--- | :--- |
| **Başlangıç & Planlama** | `using-superpowers`, `brainstorming`, `writing-plans`, `planning-and-task-breakdown`, `using-git-worktrees` |
| **Orkestrasyon & Yönlendirme** | `subagent-driven-development`, `dynamic-agent-orchestrator`, `dispatching-parallel-agents`, `codexbar`, `claude-code-agent`, `codex-agent`, `opencode-runner`, `kilo-agent`, `hermes-agent`, `ollama-runner` |
| **Geliştirme & Kalite** | `test-driven-development`, `pypict-testing` (`pict-test-designer`), `source-driven-development`, `code-simplification`, `code-review-and-quality` |
| **Tasarım & Türkçe Kopya** | `stitch-ui-design`, `unslop`, `ui-ux-pro-max` |
| **Güvenlik & Doğrulama** | `security-audit` / `defense-in-depth`, `adb-android-bridge`, `verification-before-completion`, `requesting-code-review`, `finishing-a-development-branch` |

---

## Hedef Dosya Yapısı (Tam Harita)

### Oluşturulacak / Güncellenecek Dosyalar
- **Build & Konfigürasyon:**
  - `local.properties` (`sdk.dir=/home/efe/Android/sdk`)
  - `gradle/wrapper/gradle-wrapper.properties` (Gradle `8.7-bin.zip`, JDK 21 tam desteği)
  - `build.gradle.kts`, `app/build.gradle.kts` (CameraX / MLKit kaldırılır, Compose + Font + Room + Robolectric/UI Test bağımlılıkları eklenir, `compileSdk = 36` / `targetSdk = 34` veya SDK'da kurulu platforma uyumlu ayar)
  - `app/src/main/AndroidManifest.xml` (`CAMERA` izni kaldırılır, `WakeUpCheckReceiver` eklenir, exported bayrakları sıkılaştırılır)
  - `app/src/main/res/font/plus_jakarta_sans_*.ttf` + `res/values/strings.xml` + `res/values/themes.xml`
- **Veri & Altyapı Katmanı:**
  - `app/src/main/java/com/hotaro/mascot/data/AlarmEntity.kt` (Stitch alanlarıyla genişletilmiş şema)
  - `app/src/main/java/com/hotaro/mascot/data/AppDatabase.kt` (`version = 6`, `MIGRATION_5_6`, `fallbackToDestructiveMigration` sadece güvenli son çare değil gerçek migrasyon ile)
  - `app/src/main/java/com/hotaro/mascot/data/AlarmDao.kt` & `AlarmRepository.kt`
  - `app/src/main/java/com/hotaro/mascot/data/UserPreferencesRepository.kt` (PIN acil kapatma hash/ayarı, koyu/açık Coquette tema tercihi, seri/istatistik yardımcıları)
  - `app/src/main/java/com/hotaro/mascot/service/AlarmScheduler.kt` (Alarm + erteleme + 3 dk `WakeUpCheck` zamanlama)
  - `app/src/main/java/com/hotaro/mascot/service/AlarmReceiver.kt` (Bug #1 fix: `ALARM_ID` ve tüm ekstra alanları eksiksiz iletir)
  - `app/src/main/java/com/hotaro/mascot/service/WakeUpCheckReceiver.kt` (Yeni: 3 dk sonra bildirim / tam ekran `WakeUpCheckModal` tetikleyici)
  - `app/src/main/java/com/hotaro/mascot/service/AlarmService.kt` (kademeli ses artışı 30 sn, ses kilidi, acil durum max ses + titreşim)
  - `app/src/main/java/com/hotaro/mascot/service/BootReceiver.kt` & `AntiPowerOffService.kt`
  - `app/src/main/java/com/hotaro/mascot/utils/PermissionHelper.kt` & `AlarmUtils.kt`
- **Domain / Saf Kotlin Görev Motorları (`app/src/main/java/com/hotaro/mascot/domain/missions/`):**
  - `MissionModels.kt` (`MissionType` — tam olarak 7 değer: `MATH`, `TYPING`, `PATTERN`, `MEMORY`, `STROOP`, `SHAKE`, `COMBO`; `MissionDifficulty`, sub-mode enum'ları)
  - `MathMissionEngine.kt` (`classic`, `missing`, `comparison`)
  - `TypingMissionEngine.kt` (`sentences`, `captcha`, `unscramble`, karakter-bazlı doğrulama, yapıştırma engeli yardımcısı)
  - `PatternMissionEngine.kt` (`ascending`, `descending`, `evens`, yanlış dokunuşta ızgara karıştırma)
  - `MemoryMissionEngine.kt` (`3x3`, `3x4`, `4x4`, `memorize -> recall` durum makinesi)
  - `StroopMissionEngine.kt` (`ink_color`, `word_meaning`, Türkçe renk paleti)
  - `ShakeMissionEngine.kt` (0–100 enerji, `250ms` aralıkta `-1` düşüş, dokunma/sallama artışı, 3-slot hedef kayması)
  - `ComboMissionEngine.kt` (5 aşamalı zincir: `Math -> Stroop -> Memory -> Pattern -> Shake`, 20s hareketsizlik sıfırlama)
- **Tasarım Sistemi & UI Katmanı (`app/src/main/java/com/hotaro/mascot/ui/`):**
  - `ui/theme/Color.kt`, `Type.kt`, `Theme.kt` (Stitch `Sweet Pink & Ribbon Coquette` + opsiyonel `Koyu Neon Pembe` tema desteği)
  - `ui/theme/CoquetteComponents.kt` (`RibbonBanner`, `MiniBowBadge`, `LaceDivider`, `PinkToggleSwitch`, `CoquetteCard`, `CoquetteDockBar`, `VolumeLockBadge`)
  - `ui/AlarmViewModel.kt` (tek gerçek durum kaynağı: alarmlar, 4 sekme, test modu, aktif çalma, uyanma kontrolü state'i)
  - `ui/StrictClockApp.kt` (4 sekmeli Dock + `Alarmlar`, `Görevler`, `Seri`, `Profil/Ayarlar` yönlendirme + modal/permission katmanları)
  - `ui/screens/AlarmsHomeScreen.kt` (Stitch `3c85f7d3` 1-to-1 + `db1bbc47` uyku/sıradaki alarm kartı)
  - `ui/screens/AlarmEditModal.kt` (Stitch `1dd0a716` 1-to-1 9 bölümlü tam kaydırılabilir modal + One UI duvar kâğıdı önizleme)
  - `ui/screens/MissionsHubScreen.kt` (`Görevler` sekmesi: 7 görevin açıklamalı kartları, zorluk/önizleme başlatma)
  - `ui/screens/StreakScreen.kt` (`Seri` sekmesi: uyku/uyanma serisi grafiği, ısı haritası, rozetler, Coquette tema)
  - `ui/screens/ProfileSettingsScreen.kt` (`Profil/Ayarlar` sekmesi: ses/kilit tercihleri, acil PIN ayarı, tema seçici, izin kapısı erişimi, kronometre/zamanlayıcı yardımcı çekmecesi)
  - `ui/screens/PermissionGateScreen.kt` (Stitch `6cafe3f5` 1-to-1 4 adımlı zorunlu izin kapısı)
  - `ui/screens/AlarmRingingScreen.kt` (Stitch `d0bcc06e` 1-to-1 ay/uyku kadranı + ses kilidi + acil PIN penceresi)
  - `ui/screens/WakeUpCheckModal.kt` (Stitch `d0e41627` 1-to-1 30 sn geri sayım, son 10 sn kırmızı/acil durum)
  - `ui/missions/{MathMissionView,TypingMissionView,PatternMissionView,MemoryMissionView,StroopMissionView,ShakeMissionView,ComboMissionView}.kt`
- **Silinecek / Arşivlenecek Eski Dosyalar (7-Görev Kuralı):**
  - `ui/challenges/QRScannerView.kt`, `ui/challenges/CameraChallengeView.kt`, `ui/QrManagementScreen.kt` (temizlenecek)
- **Testler (`app/src/test/java/com/hotaro/mascot/` & `app/src/androidTest/java/com/hotaro/mascot/`):**
  - `domain/missions/*EngineTest.kt` (7 motor için kapsamlı birim testleri)
  - `data/AlarmMigrationAndDaoTest.kt` (v5→v6 şema migrasyon testi)
  - `service/AlarmLogicAndBugFixTest.kt` (Bug #1, #2, #3 regresyon testleri)
  - `ui/StitchUiAndDockTest.kt` (4 sekme dock, 7 görev sınırı ve kritik Stitch etiketlerinin Compose testleri)

---

## Dalga 0: İzole Çalışma Alanı, Kota Kontrolü ve Derleme Ortamı

### Görev 0.1: Kota Kontrolü, Git Worktree ve Temiz Build Doğrulaması
- **Sorumlu CLI / Subagent:** Ana Orkestratör + `codexbar` + `using-git-worktrees`
- **Skiller:** `using-git-worktrees`, `codexbar`, `source-driven-development`
- **Dosyalar:**
  - Oluştur: `local.properties`
  - Güncelle: `gradle/wrapper/gradle-wrapper.properties`, `build.gradle.kts`, `app/build.gradle.kts`

- [ ] **Adım 1:** `codexbar usage --provider all --status` çalıştırıp aktif kotaları doğrula; Claude/GPT haftalık kotası `%10` altındaysa paralel işleri `opencode` (`deepseek-v4.1-flash-free`, `glm-5.3-flash-free`) ve `ollama` (`qwen2.5-coder:14b`) üzerine kilitle.
- [ ] **Adım 2:** `git status` kontrol et; gerekirse `git worktree add ../alarm2-stitch-merge -b feat/stitch-coquette-merge` (veya yeni çalışma dalı) oluştur (`using-git-worktrees`).
- [ ] **Adım 3:** Ortam uyumluluğunu çöz:
  - `local.properties` içine `sdk.dir=/home/efe/Android/sdk` yaz.
  - `gradle/wrapper/gradle-wrapper.properties` içinde `distributionUrl` değerini JDK 21 destekleyen `gradle-8.7-bin.zip` olarak güncelle.
  - Kurulu platform (`android-36`, `build-tools 36.0.0`) ile uyumlu olacak şekilde `app/build.gradle.kts` içinde `compileSdk = 36` (veya SDK Manager ile `platforms;android-34` kurulabiliyorsa `34`) ve `targetSdk = 34`, `minSdk = 26` ayarla; Kotlin `1.9.22` + Compose compiler `1.5.8` (veya AGP `8.4.2` / Kotlin `1.9.24` / KSP `1.9.24-1.0.20`) uyumluluğunu test et.
  - CameraX ve ML Kit (`camera-*`, `barcode-scanning`, `image-labeling`) bağımlılıklarını `app/build.gradle.kts`'den kaldır; `androidx.compose.ui:ui-text-google-fonts`, `org.jetbrains.kotlinx:kotlinx-coroutines-test`, `androidx.room:room-testing`, `androidx.test:core-ktx` ekle.
- [ ] **Adım 4:** `./gradlew testDebugUnitTest` ve `./gradlew assembleDebug` çalıştırarak temel build'in yeşil geçtiğini doğrula.
- [ ] **Adım 5:** Commit: `git commit -am "chore: configure gradle wrapper 8.7, sdk 36, and remove legacy camera/qr deps"`

---

## Dalga 1: Veri Katmanı, Altyapı Bug Düzeltmeleri ve 7 Saf Kotlin Görev Motoru (Paralel)

> **Paralel İş Paketleri:** Dalga 1A (`claude` + `test-engineer`), Dalga 1B (`claude` + `codex`) ve Dalga 1C (`opencode` + `ollama` + `codex`) ayrı `Workspace: "branch"` alt ajanlarında paralel koşar.

### Görev 1.1 (Dalga 1A): `AlarmEntity` Genişletmesi, Room v5→v6 Migrasyonu ve Repository TDD
- **Sorumlu CLI / Subagent:** **`claude`** (`~/.local/bin/claude`) + `test-engineer` (`Workspace: "branch"`)
- **Skiller:** `test-driven-development`, `claude-code-agent`
- **Dosyalar:**
  - Güncelle: `app/src/main/java/com/hotaro/mascot/data/AlarmEntity.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/data/AppDatabase.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/data/AlarmDao.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/data/AlarmRepository.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/data/UserPreferencesRepository.kt`
  - Oluştur: `app/src/test/java/com/hotaro/mascot/data/AlarmMigrationAndDaoTest.kt`

- [ ] **Adım 1 (RED):** `AlarmMigrationAndDaoTest.kt` içinde Room v5 şemasından v6 şemasına migrasyon testi (`MIGRATION_5_6`) ve eski Mascot `challengeType` değerlerinin (`MATH`, `QR_CODE`, `CAMERA`, `PUZZLE`) güvenli eşlenmesini/fallback'ini (`QR_CODE`/`CAMERA` -> `MATH` veya `COMBO`) sınayan başarısız testler yaz.
- [ ] **Adım 2:** `AlarmEntity.kt` alanlarını tanımla (eski sütunları koruyarak v6 sütunları ekle):
  ```kotlin
  @Entity(tableName = "alarms")
  data class AlarmEntity(
      @PrimaryKey(autoGenerate = true) val id: Int = 0,
      val timeHour: Int,
      val timeMinute: Int,
      val daysOfWeek: String = "Daily",       // "Never", "Daily", "Mon-Fri", "Sat-Sun", "Pzt, Çar"
      val label: String = "Tatlı Sabah Uyanışı",
      val isActive: Boolean = true,
      val challengeType: String = "MATH",     // Yalnızca 7 görev: MATH, TYPING, PATTERN, MEMORY, STROOP, SHAKE, COMBO
      val missionSubMode: String = "default", // örn. classic/missing/comparison, ascending/evens, ink_color/word_meaning
      val difficulty: String = "MEDIUM",      // EASY, MEDIUM, HARD
      val rounds: Int = 3,                    // 1..5
      val customPhrase: String = "",          // TYPING görevi özel cümlesi
      val soundName: String = "Tatlı Sabah Melodisi",
      val soundUri: String = "melody",        // melody | classic | bell | siren | content://...
      val vibrationEnabled: Boolean = true,
      val progressiveVolume: Boolean = true,
      val volumeLockEnabled: Boolean = true,
      val wallpaperTheme: String = "classic_pink", // classic_pink | sakura_dawn | cotton_cloud | night_cherry | gallery
      val wallpaperUri: String = "",
      val snoozeLimit: Int = 1,               // 0 | 1 | 2
      val snoozeUsed: Int = 0,
      val wakeUpCheckEnabled: Boolean = true,
      val mathOperations: String = "+,-"
  )
  ```
- [ ] **Adım 3:** `AppDatabase.kt` içinde `version = 6`, gerçek `MIGRATION_5_6` SQL `ALTER TABLE` + eski `QR_CODE`/`CAMERA`/`PUZZLE` satırlarını geçerli 7 görevden birine (`MATH` / `MEMORY`) güncelleyen `UPDATE` sorgusunu yaz.
- [ ] **Adım 4:** `UserPreferencesRepository.kt` içine `emergencyPinHash` (varsayılan yok veya opsiyonel SHA-256 hash), `coquetteThemeMode` (`light_pink` | `dark_neon`), `pendingWakeUpCheckAlarmId`, `pendingSnoozeCount` ekle.
- [ ] **Adım 5 (GREEN):** `./gradlew testDebugUnitTest --tests "com.hotaro.mascot.data.*"` koş ve tüm testlerin geçtiğini doğrula.
- [ ] **Adım 6:** Commit: `git commit -am "feat(data): expand AlarmEntity for Stitch specs and add Room v5->v6 migration"`

---

### Görev 1.2 (Dalga 1B): Mascot Servis Altyapısı Bug Düzeltmeleri (#1-#5) & `WakeUpCheckReceiver`
- **Sorumlu CLI / Subagent:** **`claude`** + **`codex`** (`codex review` + deterministik zamanlama analizi)
- **Skiller:** `test-driven-development`, `defense-in-depth`, `claude-code-agent`, `codex-agent`
- **Dosyalar:**
  - Güncelle: `app/src/main/java/com/hotaro/mascot/service/AlarmReceiver.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/service/AlarmScheduler.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/service/AlarmService.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/service/BootReceiver.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/service/AntiPowerOffService.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/service/WakeUpCheckReceiver.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/utils/AlarmUtils.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/utils/PermissionHelper.kt`
  - Oluştur: `app/src/test/java/com/hotaro/mascot/service/AlarmLogicAndBugFixTest.kt`

- [ ] **Adım 1 (RED — Prove-It Pattern):** `AlarmLogicAndBugFixTest.kt` içinde Bug #1–#3'ü yeniden üreten başarısız testler yaz:
  - `AlarmReceiver` intent'inin `ALARM_ID`, `CHALLENGE_TYPE`, `MATH_OPERATIONS`, `MATH_DIFFICULTY`, `ROUNDS`, `PROGRESSIVE_VOLUME`, `VOLUME_LOCK` alanlarını düşürmeden iletmesi.
  - `AlarmUtils.getNextTriggerTime` için Türkçe gün adları (`Pzt, Sal, Çar, Per, Cum, Cts, Paz`), `"Hafta İçi"`, `"Hafta Sonu"`, `"Her Gün"`, `"Tek Seferlik"` ve eski İngilizce (`"Daily"`, `"Mon-Fri"`, `"Never"`) değerlerinin tamamında doğru bir sonraki tetik zamanını hesaplaması.
  - Alarm kapatıldığında: `"Never"`/`"Tek Seferlik"` alarmların `isActive = false` yapılması, tekrarlı alarmların ise bir sonraki güne `AlarmScheduler.schedule()` ile yeniden kurulması (Bug #2).
- [ ] **Adım 2 (GREEN):**
  - `AlarmReceiver.kt`: Tüm intent extras'ları `AlarmService` intent'ine taşır; `AlarmService` ayrıca `ALARM_ID > 0` ise `AppDatabase` üzerinden taze `AlarmEntity` kaydını okuyup tek gerçek kaynağa yaslanır.
  - `AlarmService.kt`:
    - 30 saniyelik `progressiveVolume` (düşükten hedef/kilitli ses düzeyine adım adım artış).
    - `volumeLockEnabled == true` ise `AudioManager` observer/timer ile ses kısma girişimlerini geri yükler ve acil durumda `overdriveVolume()` (`%100` ses kilidi) sağlar.
    - Alarm kapatıldığında (`ACTION_DISMISS`): `snoozeUsed` sıfırlanır; tekrarlıysa sonraki gün yeniden zamanlanır; `wakeUpCheckEnabled == true` ise `AlarmScheduler.scheduleWakeUpCheck(alarmId, 3 * 60_000L)` kurulur.
  - `WakeUpCheckReceiver.kt`: 3 dk sonunda full-screen/high-priority bildirim ve aktif `MainActivity` içi `WakeUpCheckModal` akışını açar; 30 sn içinde onaylanmazsa acil durum alarmını yeniden çaldırır.
  - `PermissionHelper.kt`: 4 zorunlu kontrolü (`POST_NOTIFICATIONS`, `AlarmManager.canScheduleExactAlarms()`, `NotificationManager.canUseFullScreenIntent()`, `PowerManager.isIgnoringBatteryOptimizations()`) ve Android intent açıcılarını kapsüller.
- [ ] **Adım 3 (Review):** `codex review` ile race condition, WakeLock serbest bırakma (`finally` / `onDestroy`) ve `PendingIntent.FLAG_IMMUTABLE` kullanımını kontrol et.
- [ ] **Adım 4:** Commit: `git commit -am "fix(service): preserve alarm extras, reschedule repeating alarms, add progressive volume & wake-up check"`

---

### Görev 1.3 (Dalga 1C): 7 Saf Kotlin Görev Motoru ve PICT Test Paketi
- **Sorumlu CLI / Subagent:** **`opencode`** (`opencode/deepseek-v4.1-flash-free`) + **`ollama`** (`qwen2.5-coder:14b` test/fixture üretimi) + **`codex`** (state-machine invariant denetimi)
- **Skiller:** `test-driven-development`, `pypict-testing`, `opencode-runner`, `ollama-runner`, `codex-agent`
- **Dosyalar:**
  - Oluştur: `app/src/main/java/com/hotaro/mascot/domain/missions/MissionModels.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/domain/missions/MathMissionEngine.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/domain/missions/TypingMissionEngine.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/domain/missions/PatternMissionEngine.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/domain/missions/MemoryMissionEngine.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/domain/missions/StroopMissionEngine.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/domain/missions/ShakeMissionEngine.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/domain/missions/ComboMissionEngine.kt`
  - Oluştur: `app/src/test/java/com/hotaro/mascot/domain/missions/AllSevenMissionsEngineTest.kt`

- [ ] **Adım 1 (PICT + RED):** `test-engineer` + `ollama qwen2.5-coder:14b` ile 7 görev x 3 zorluk (`EASY`, `MEDIUM`, `HARD`) x alt-modlar için PICT eşli (pairwise) test matrisini çıkar; `AllSevenMissionsEngineTest.kt` içine failing testleri yaz:
  - `MissionType.entries.size == 7` (QR/Camera kesinlikle yok).
  - `MathMissionEngine`: `classic`, `missing` (`? + 18 = 45`), `comparison` (`15 × 3` vs `9 × 4` -> `>`, `<`, `=`) üretimi ve cevap doğrulama.
  - `TypingMissionEngine`: `sentences` (Türkçe olumlama + özel kullanıcı cümlesi), `captcha` (karışık alfanümerik), `unscramble` (kelime çipleri karıştırılmış & hedef cümleyle doğrulanabilir); karakter eşleşme durumu (`MATCH`, `MISMATCH`, `PENDING`).
  - `PatternMissionEngine`: `ascending`, `descending`, `evens` (2,4,6...); hatalı dokunuşta aynı sayıları koruyup ızgarayı karıştırdığını (`reshuffleGrid()`) ve `wrongAttempts` artırdığını doğrulama.
  - `MemoryMissionEngine`: `3x3` (4-5 hedef), `3x4` (5-6 hedef), `4x4` (6-8 hedef); `MEMORIZE -> RECALL` geçişi, hatalı karoda turun `MEMORIZE` fazına sıfırlanması.
  - `StroopMissionEngine`: `ink_color` ve `word_meaning` modlarında 5 temel renk (`Kırmızı`, `Mavi`, `Yeşil`, `Mor`, `Turuncu`), kelime ile mürekkep renginin çelişmesi (`word != inkColor`) ve doğru cevabın moda göre seçilmesi.
  - `ShakeMissionEngine`: `0..100` enerji aralığı, her `250ms` tick'te `-1` azalma, tap (`+8..+12`) ve akselerometre sallama büyüklüğü eşiği (`> 14f` -> artış) ve 3 slotlu hedef zıplaması.
  - `ComboMissionEngine`: Sıralı 5 adım (`MATH -> STROOP -> MEMORY -> PATTERN -> SHAKE`), `20_000ms` hareketsizlikte `step = 0`'a dönüş ve `volumeBoostRequested = true` sinyali.
- [ ] **Adım 2 (GREEN):** `opencode run -m opencode/deepseek-v4.1-flash-free` ile 7 saf Kotlin motorunu paralel/hızlı oluştur (Android framework bağımlılığı olmadan).
- [ ] **Adım 3:** `codex exec` ile 7 motorun deterministik sınır durumlarını (sıfıra bölme, tek karakterlik cümle, `rounds=1..5`) denetle; `./gradlew testDebugUnitTest` çalıştır.
- [ ] **Adım 4:** Commit: `git commit -am "feat(domain): implement 7 Stitch mission engines with TDD & PICT tests"`

---

## Dalga 2: Stitch 1-to-1 Coquette Tasarım Sistemi, 4 Sekmeli Dock ve Ana Akış Ekranları

> **Tasarım Kuralı:** `stitch:download_file` ile indirilen HTML/CSS tokenları ve `alarm-prompts/DESIGN.md` tek referanstır. Tüm kopyalar `ollama run qwen3.5:latest` + `unslop` kontrolünden geçirilir.

### Görev 2.1 (Dalga 2A): `Sweet Pink & Ribbon Coquette` Design System & İmza Bileşenleri
- **Sorumlu CLI / Subagent:** **`kilo`** (veya `opencode/big-pickle` fallback) + **`stitch-compose-ui-artisan`** (`define_subagent`)
- **Skiller:** `stitch-ui-design`, `unslop`, `kilo-agent`
- **Dosyalar:**
  - Ekle: `app/src/main/res/font/` (`Plus Jakarta Sans` Regular/Medium/SemiBold/Bold/ExtraBold)
  - Güncelle: `app/src/main/java/com/hotaro/mascot/ui/theme/Color.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/theme/Type.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/ui/theme/Theme.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/ui/theme/Components.kt` (Coquette bileşenleri)

- [ ] **Adım 1:** Stitch tokenlarını birebir Compose `Color.kt` / `Theme.kt` içine kodla:
  - Arka plan `#FFF5F8`, Kart `#FFFFFF`, İkincil `#FFE8F0` / `#FFF0F5`, Kenarlık `#F8C4D8`, Aktif `#EC4899`, Koyu metin `#4A152B`, İkincil metin `#8A4260`, Pasif `#B87A93`, Vurgu `#FF4D8D` -> `#E63E7A`, Başarı `#10B981`, Tehlike `#F43F5E`.
  - Stitch `db1bbc47` koyu neon tema seçicisi için `DarkNeonCoquetteTokens` (`#12080E`, `#1F0F18`, `#FF4D8D`, `#F472B6`) opsiyonel olarak `Theme.kt` içine ekle (varsayılan = Açık Stitch Coquette).
- [ ] **Adım 2:** `Components.kt` içinde birebir Coquette bileşenlerini yaz:
  - `CoquetteCard` (`RoundedCornerShape(22.dp)`, `1.dp` `#F8C4D8` kenarlık, pembe yumuşak gölge `#FAD2E2`).
  - `RibbonBanner` (kurdele/kurdele ucu süslemeli başlık rozeti).
  - `MiniBowBadge` (`🎀` + pembe pill rozet).
  - `LaceDivider` (`1.dp` kesikli/dantel `#F8C4D8` ayırıcı).
  - `PinkToggleSwitch` (özel yumuşak yaylı anahtar).
  - `CoquetteDockBar`: Tam 4 sekme (`Alarmlar`, `Görevler`, `Seri`, `Profil/Ayarlar`), alt güvenli alan (`navigationBarsPadding`), aktif sekmede pembe kapsül + `1.dp` `#F8C4D8` üst sınır.
- [ ] **Adım 3:** `res/values/strings.xml` içindeki uygulama adını `"AlarM"` olarak güncelle.

---

### Görev 2.2 (Dalga 2B): `Alarmlar` Ana Ekran (`AlarmsHomeScreen`), `AlarmEditModal` ve `PermissionGateScreen`
- **Sorumlu CLI / Subagent:** **`opencode`** + **`stitch-compose-ui-artisan`** + **`unslop`** kontrolü
- **Skiller:** `stitch-ui-design`, `unslop`, `ui-ux-pro-max`
- **Dosyalar:**
  - Güncelle: `app/src/main/java/com/hotaro/mascot/ui/AlarmViewModel.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/screens/AlarmsHomeScreen.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/screens/AlarmEditModal.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/screens/PermissionGateScreen.kt`

- [ ] **Adım 1:** `AlarmsHomeScreen.kt` (Stitch `3c85f7d3` 1-to-1 + `01-ana-sayfa-alarmlar.md`):
  - Üst başlık: `AlarM` + `MiniBowBadge` (`🎀`), canlı `HH:MM:SS` (`tabular-nums`), `İyi Gecelerrrr ✨` veya gün saatine uygun kısa selam, `🔥 X Gün Seri` rozeti.
  - Sıradaki Alarm Hero Kartı (`Sıradaki Alarm`, kalan süre `X sa Y dk kaldı`, saat `66sp`, etiket, görev özeti, melodi + ses `%`, `Uyanışı Önizle` önizleme butonu).
  - Koşullu bannerlar: aktif erteleme varsa geri sayımlı `Alarm Ertelendi` banner'ı; bekleyen 3 dk uyanma testi varsa `Uyanma Teyidi` banner'ı (`Dene` / `Şimdi Test Et`).
  - `Tatlı Görev Testi 🎀` yatay kaydırılabilir hızlı önizleme şeridi (tam 7 görev: Matematik, Yazı Teyidi, Sıralı Dokunuş, Hafıza Matrisi, Stroop Renk, Enerji & Refleks, Karışık Zincir) + `+ Yeni Alarm`.
  - `Kurulu Alarmlar` listesi (`AlarmCard`: saat, etiket, gün çipleri `Pzt..Paz`, görev özeti, ses kilidi rozeti, `Görevi Dene`, `Düzenle`, silme ve `PinkToggleSwitch`).
- [ ] **Adım 2:** `AlarmEditModal.kt` (Stitch `1dd0a716` 1-to-1 tam ekran/slide-up 9 bölüm):
  1. Saat & Dakika artır/azalt düğmeleri (`+`/`-`) + hızlı preset çipleri (`06:30`, `07:00`, `07:30`, `08:00`, `09:00`).
  2. Alarm Etiketi input (`RibbonBanner`).
  3. Tekrarlama Günleri (`Hafta İçi`, `Hafta Sonu`, `Her Gün` + `Pzt..Paz` daire düğmeleri).
  4. Zil Sesi & Güçlü Ses Kilidi (`Özel Ses Yükle .mp3/.wav` SAF picker, 4 dahili melodi + canlı `Dinle`/`Durdur` önizleme, `Kademeli Ses Artışı` switch, `Sistem Ses Kilidi` switch).
  5. One UI Tarzı Alarm Ekranı Teması canlı mini önizleme + 4 pembe tema (`Klasik Pembe`, `Sakura Şafağı`, `Pamuk Bulut`, `Gece Kirazı`) + `Galeriden Fotoğraf Seç 📸` (`ActivityResultContracts.OpenDocument` kalıcı URI izni ile).
  6. **Sabah Görevi Türü (Yalnızca 7 Görev)** seçici radyo kartları + `2. Cümle` seçildiğinde özel `Sabah Niyeti & Doğrulama Cümlesi` metin kutusu + alt mod seçici.
  7. Zorluk Seviyesi (`Kolay`, `Orta 🎀`, `Zor 🔥`) + Tur Sayısı (`1 Tur..5 Tur`).
  8. Erteleme İzni (`Kapalı (0)`, `1 Kez (5 dk)`, `2 Kez (10 dk)`).
  9. `3 Dk Sonra Uyanıklık Kontrolü` toggle + `İptal` & `Alarmı Kaydet 🎀`.
- [ ] **Adım 3:** `PermissionGateScreen.kt` (Stitch `6cafe3f5` 1-to-1):
  - `1/4`–`4/4` ilerleme, 4 kart (`Bildirim İzni`, `Tam Zamanlı Alarm İzni`, `Kilit Ekranında Gösterme`, `Pil Optimizasyonu Muafiyeti`), Xiaomi/Samsung/Huawei ipucu kutusu, `Tüm İzinleri Tek Seferde Ver 🎀` ve `Daha Sonra Hatırlat (Riskli)`.
  - `LifecycleEventEffect(Lifecycle.Event.ON_RESUME)` ile ayarlardan dönünce rozetler anında güncellenir.

---

## Dalga 3: Alarm Çalma, 7 Görev UI Ekranları, Dock Sekmeleri ve `WakeUpCheckModal`

> **Paralel İş Paketleri:** Dalga 3A, 3B ve 3C ayrık dosyalarda paralel yürütülür.

### Görev 3.1 (Dalga 3A): `AlarmRingingScreen` & `WakeUpCheckModal`
- **Sorumlu CLI / Subagent:** **`claude`** (servis bağlantısı) + **`stitch-compose-ui-artisan`**
- **Skiller:** `stitch-ui-design`, `unslop`
- **Dosyalar:**
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/screens/AlarmRingingScreen.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/screens/WakeUpCheckModal.kt`

- [ ] **Adım 1:** `AlarmRingingScreen.kt` (Stitch `d0bcc06e` 1-to-1):
  - Seçili `wallpaperTheme` veya galeri fotoğrafı arka planında yarı şeffaf pembe cam katman.
  - Üstte `🔒 Ses ve Geri Tuşları Kilitli! Alarm görevi bekliyor.` uyarı bandı (`BackHandler(enabled = true) {}` ile gerçek geri tuşu kilidi).
  - `notifications_active ALARM ÇALIYOR`, `66.sp` saat, etiket + tarih, uyku hedefi bilgi çipleri, `Ses: %XXX Kilitli 🔒` + test amaçlı/artış göstergesi + `Aşırı Titreşim Açık`.
  - Görev özet kartı (`Zorunlu Çözüm`, zorluk, tur sayısı) + birincil CTA `Görevi Başlat 🎀` + kalan hak varsa `Ertele (Son X Hak • 5 Dakika)`.
  - `Acil Kapatma İzni (PIN Kodu İle)` dialogu: kullanıcı profilde PIN tanımlamışsa doğrulayıp kapatır; tanımlamamışsa kilit açılmaz.
- [ ] **Adım 2:** `WakeUpCheckModal.kt` (Stitch `d0e41627` 1-to-1):
  - `Uyanma Kontrolü • 3 Dk Doğrulama`, `Hâlâ Uyanık mısın? ✨`, `30 -> 0 sn` geri sayım (`<= 10 sn` olduğunda `#F43F5E` acil renk ve siren uyarısı), `Evet, Tamamen Uyanığım! 🎀` (iptal + onay) ve `Görevi Tekrar Başlat` butonu. Süre 0 olursa alarmı yeniden tetikler.

---

### Görev 3.2 (Dalga 3B): 7 Görev Compose Ekranları (`ui/missions/`)
- **Sorumlu CLI / Subagent:** **`opencode`** (`opencode/glm-5.3-flash-free`) + **`kilo`** (Stitch birebir UI denetimi) + **`ollama`** (Compose `@Preview` ve sahte veri)
- **Skiller:** `stitch-ui-design`, `opencode-runner`, `kilo-agent`, `ui-ux-pro-max`
- **Dosyalar:**
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/missions/MissionCommonChrome.kt` (ortak üst bar: `X / Geri` (sadece test modunda açık, gerçek alarmda kilitli), `Adım X/Y`, `Ses: %XXX Kilitli 🔒`, ses artışı/emergency trigger, tur ilerleme göstergesi)
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/missions/MathMissionView.kt` (Stitch `04b34470`: 3 alt mod sekmesi + 3×4 sayısal tuş takımı / `< = >` kıyaslama tuşları)
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/missions/TypingMissionView.kt` (Stitch `30f0f049`: `Cümle Yazma`, `Dikkat Kodu`, `Kelime Diz` + canlı yeşil/kırmızı karakter renklendirme + yapıştırma engeli + kelime çipleri & `Temizle`)
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/missions/PatternMissionView.kt` (Stitch `929ad3b5`: `Küçükten Büyüğe`, `Büyükten Küçüğe`, `Çift Sayılar` + hatalı dokunuş banner + ızgara karıştırma animasyonu)
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/missions/MemoryMissionView.kt` (Stitch `e46d2650`: `3x3`, `Orta 3x4`, `Usta 4x4` + 2 sn `SEÇİM FAZI` parlama -> hatırlama + hatalı seçimde sıfırlama)
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/missions/StroopMissionView.kt` (Stitch `32d1c9bc`: `Harf Rengi Modu 🎀` / `Kelime Anlamı` + yüksek kontrastlı mürekkep kartı + 4 seçenek)
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/missions/ShakeMissionView.kt` (Stitch `9bc92679`: `SensorManager.TYPE_ACCELEROMETER` dinleyici + `0..100%` enerji çubuğu + `250ms` düşüş ticker + 3 slotlu `>=72.dp` zıplayan pembe `DOKUN!` hedefi)
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/missions/ComboMissionView.kt` (Stitch `a179c37e`: 5 adımlı zincir göstergesi + `20 sn` hareketsizlik geri sayımı + her etkileşimde sayacı sıfırlama + mevcut aşamanın görev UI'sını gömme)

- [ ] **Adım 1:** `MissionCommonChrome.kt` ve 7 görev ekranını Stitch HTML ekranları (`04b34470`, `30f0f049`, `929ad3b5`, `e46d2650`, `32d1c9bc`, `9bc92679`, `a179c37e`) ile renk, rozet, Türkçe metin ve alt modlar bakımından 1-to-1 kodla.
- [ ] **Adım 2:** Her görev hem **gerçek alarm modunda (`isTestMode = false`: geri tuşu kilitli, yanlışta ses artışı, tamamlanınca alarm susturma)** hem de **önizleme/test modunda (`isTestMode = true`: sol üst `Kapat`/`Geri`, ses çalmaz, bitince tebrik diyaloğu)** çalışacak şekilde bağla.

---

### Görev 3.3 (Dalga 3C): `Görevler`, `Seri`, `Profil/Ayarlar` Sekmeleri ve `StrictClockApp` Bağlantısı
- **Sorumlu CLI / Subagent:** **`opencode`** + **`stitch-compose-ui-artisan`** + **`unslop`**
- **Skiller:** `stitch-ui-design`, `unslop`, `code-simplification`
- **Dosyalar:**
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/screens/MissionsHubScreen.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/screens/StreakScreen.kt`
  - Oluştur: `app/src/main/java/com/hotaro/mascot/ui/screens/ProfileSettingsScreen.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/ui/StrictClockApp.kt`
  - Güncelle: `app/src/main/java/com/hotaro/mascot/MainActivity.kt`
  - Sil: `app/src/main/java/com/hotaro/mascot/ui/challenges/QRScannerView.kt`, `CameraChallengeView.kt`, `ui/QrManagementScreen.kt`

- [ ] **Adım 1:** `MissionsHubScreen.kt` (`Görevler` sekmesi): Yalnızca 7 görevi (`Matematik`, `Cümle & Kod Yazma`, `Sıralı Dokunuş`, `Hafıza Matrisi`, `Renk Çelişkisi`, `Enerji & Refleks`, `Karışık Zincir`) Coquette kartlarda zorluk seçimi ve tek tıkla `"Görevi Dene"` butonuyla sunar.
- [ ] **Adım 2:** `StreakScreen.kt` (`Seri` sekmesi): Mevcut Mascot `WakeUpStreakScreen` gerçek veri altyapısını (`currentStreak`, `bestStreak`, 30 günlük ısı haritası, uyanma süresi çizgisi) 1-to-1 Stitch `Sweet Pink Coquette` kartlarına, rozetlere ve Türkçe kopyaya dönüştürür.
- [ ] **Adım 3:** `ProfileSettingsScreen.kt` (`Profil/Ayarlar` sekmesi):
  - Tema seçimi (`Açık Coquette Pembe` varsayılan / `Koyu Neon Pembe`).
  - Varsayılan ses kilidi & maksimum ses düzeyi, titreşim, acil durum kapatma PIN belirleme/sıfırlama.
  - `İzinler Kapısı` (`PermissionGateScreen` durumu ve açma), `Güç/Kapatma Koruması` (Accessibility servisi kısa yolu), ve yardımcı araç çekmecesi (`Kronometre` / `Zamanlayıcı`).
- [ ] **Adım 4:** `StrictClockApp.kt` & `MainActivity.kt`: 4 sekmeli `CoquetteDockBar` bağlantısını kur; `IS_WAKE_UP`, `IS_WAKE_UP_CHECK` ve `AlarmService.isRinging` intent'lerini sorunsuz yönlendir; kullanılmayan eski QR/Kamera dosyalarını kaldır.

---

## Dalga 4: Compose UI Testleri, Güvenlik Denetimi ve Kod İncelemesi (Quality Gate)

### Görev 4.1: Compose UI Testleri (`test-engineer`)
- **Sorumlu CLI / Subagent:** **`test-engineer`** + **`ollama`** (`deepseek-coder-v2:latest`)
- **Skiller:** `test-driven-development`, `pypict-testing`
- **Dosyalar:**
  - Oluştur: `app/src/test/java/com/hotaro/mascot/ui/StitchUiAndDockTest.kt` (Robolectric + Compose test rule veya `androidTest`)

- [ ] **Adım 1:** Dock'ta tam 4 sekme (`Alarmlar`, `Görevler`, `Seri`, `Profil/Ayarlar`) bulunduğunu, `Görevler` ekranında tam 7 görev kartı olduğunu ve `QR`/`AI Kamera` bulunmadığını doğrulayan Compose UI testlerini yaz.
- [ ] **Adım 2:** `AlarmEditModal` üzerinde 7 görevin seçilebildiğini, özel cümle alanının yalnızca `Typing` seçilince göründüğünü test et.
- [ ] **Adım 3:** `./gradlew testDebugUnitTest` + `./gradlew lintDebug` çalıştır.

### Görev 4.2: Güvenlik & Kod İncelemesi (`security-auditor` + `code-reviewer` + `codex review` + `claude`)
- **Sorumlu CLI / Subagent:** **`security-auditor`** + **`code-reviewer`** + **`codex review`** + **`claude`**
- **Skiller:** `security-audit`, `defense-in-depth`, `requesting-code-review`, `code-simplification`, `codex-agent`, `claude-code-agent`

- [ ] **Adım 1:** `security-auditor` & `claude` ile denetle:
  - `AndroidManifest.xml`: Gereksiz izin yok (`CAMERA` kaldırıldı), `AlarmReceiver` & `WakeUpCheckReceiver` `exported="false"` (sadece `BOOT_COMPLETED` için uygun intent-filter), `PendingIntent` `FLAG_IMMUTABLE`.
  - `AntiPowerOffService`: Sadece `AlarmService.isRinging == true` iken güç menüsünü engeller, kullanıcı ayar ekranını sonsuz döngüye sokmaz.
  - Özel ses/fotoğraf URI picker'ları: Sadece `content://` + `takePersistableUriPermission` ve güvenli try/catch fallback (`RingtoneManager` veya `melody` yedeği).
  - Acil PIN doğrulaması: Plaintext değil SHA-256 hash karşılaştırması.
- [ ] **Adım 2:** `codex review` ve `code-reviewer` ile tüm diff'i incele (tekrar eden Compose stilleri, memory leak, coroutine scope sızıntısı); tespit edilen bulguları gider.

---

## Dalga 5: `lumina_test` Android Emülatöründe ADB Canlı Doğrulama & Kapanış

### Görev 5.1: Emülatör Kurulumu, Uçtan Uca Alarm/Görev/İzin/Uyanma Testi & Görsel Doğrulama
- **Sorumlu CLI / Subagent:** **`hermes`** + **`adb`** (`adb-android-bridge`) + Ana Orkestratör (`verification-before-completion`)
- **Skiller:** `adb-android-bridge`, `hermes-agent`, `verification-before-completion`, `finishing-a-development-branch`

- [ ] **Adım 1:** `./gradlew assembleDebug` ile APK üret (`app/build/outputs/apk/debug/app-debug.apk`).
- [ ] **Adım 2:** `adb devices` boşsa `/home/efe/Android/sdk/emulator/emulator -avd lumina_test -no-audio -no-snapshot-save` arka planda başlat ve `adb wait-for-device` + `sys.boot_completed` kontrol et.
- [ ] **Adım 3:** `adb install -r app/build/outputs/apk/debug/app-debug.apk` ve uygulamayı başlat; ilk açılışta `PermissionGate` ve 4 sekmeli dock ekranlarını (`Alarmlar`, `Görevler`, `Seri`, `Profil/Ayarlar`) test et.
- [ ] **Adım 4:** ADB üzerinden izinleri / test alarmını tetikle:
  - `adb shell am broadcast` veya UI üzerinden +1 dk alarm kur -> kilit ekranında/emülatörde `AlarmRingingScreen` açılışını ve ses kilidini doğrula -> 7 görevden her birinin hızlı test akışını çalıştır.
  - `WakeUpCheckModal` akışını test et (`Şimdi Test Et`).
- [ ] **Adım 5:** Kritik ekranların (`Alarmlar`, `Yeni Alarm Modal`, `Görevler`, `Seri`, `Profil/Ayarlar`, `Alarm Çalma`, `PermissionGate`) ekran görüntülerini `adb exec-out screencap -p` ile yakalayıp Stitch tasarımlarıyla 1-to-1 karşılaştır ve `adb logcat -d *:E` içinde crash/ANR olmadığını doğrula.
- [ ] **Adım 6:** Tüm testler ve lint yeniden koşulur (`./gradlew testDebugUnitTest lintDebug assembleDebug`), son çıktılar doğrulanır (`verification-before-completion`) ve çalışma dalı kullanıcı tercihine göre birleştirilir (`finishing-a-development-branch`).

---

## Plan İnceleme Özeti & Onay İsteği
- **Kapsam Uyumu:** Tam 7 görev, 4 sekmeli alt dock (`Alarmlar`, `Görevler`, `Seri`, `Profil/Ayarlar`), 1-to-1 Stitch Coquette tasarımı.
- **Altyapı & Güvenlik:** Mascot yerel alarm/servis/Room omurgası korunup 5 tespit edilen hata kapatılıyor.
- **Çoklu CLI & Ajan Dağılımı:** `codexbar`, `claude`, `codex`, `opencode`, `kilo`, `hermes`, `ollama`, `adb` ve Antigravity alt ajanları kota ve uzmanlıklarına göre görevlendirildi.
- **Sonraki Adım:** Kullanıcı onayından sonra Dalga 0 ile uygulamaya geçilecektir.
