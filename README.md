# AlarM

Görev kilidiyle çalışan bir Android çalar saat: alarmı susturmanın tek yolu, seni gerçekten uyandıran
bir görevi tamamlamak. Her şey cihazda kalır — ağ izni yok, hesap yok, bulut yok.

[![Lisans: MIT](https://img.shields.io/badge/lisans-MIT-ff6fae)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white)](app/build.gradle.kts)
[![minSdk](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)](app/build.gradle.kts)
[![Gizlilik](https://img.shields.io/badge/a%C4%9F%20izni-yok-2ea44f)](PRIVACY.md)

AlarM, [Hotaro26/Mascot](https://github.com/Hotaro26/Mascot) projesinden çatallanmıştır (MIT). Bu çatal
Kotlin + Jetpack Compose ile yeniden yazıldı, yedi görev motoruna ayrıldı ve **Sweet Pink & Ribbon
Coquette** tasarım sistemiyle (artı 3 koyu tema) birleştirildi.

---

## Ekran görüntüleri

> Bu bölümdeki dosyalar `docs/assets/screenshots/` altına eklendiğinde galeri otomatik olarak dolar.
> Dosya adları ve içerikleri [`docs/assets/screenshots/README.md`](docs/assets/screenshots/README.md)
> içinde listelenmiştir; yeni görüntüler geldiğinde bu tablo `<img>` etiketleriyle galeriye çevrilir.

### Temalar

| Tema | Dosya | Ne gösterir |
| --- | --- | --- |
| Açık Pembe | `theme-light-pink.png` | ana ekran, açık pembe, kurdeleli başlık, cam dock |
| Koyu Neon Pembe | `theme-dark-neon.png` | ana ekran, neon pembe koyu yüzeyler |
| AMOLED Siyah | `theme-amoled.png` | saf siyah zemin, rim-light kartlar, gölgesiz yüzeyler |
| Kort Gecesi | `theme-court-night.png` | lacivert + turuncu, kurdelasız (PLAIN) varyant |

### Akışlar

| Ekran | Dosya |
| --- | --- |
| Ana ekran (alarm kartları + haftalık şerit) | `home.png` |
| Yeni alarm / düzenleme modalı | `alarm-editor.png` |
| Çalan alarm ekranı (görev özeti + ses kilidi) | `alarm-ringing.png` |
| Görevler sekmesi | `missions-hub.png` |
| Acil kapatma PIN diyaloğu | `emergency-pin.png` |
| Uyanma kontrolü modalı | `wakeup-check.png` |
| İzinler ekranı | `permission-gate.png` |
| Profil (tema 2×2 seçici, ayarlar) | `profile.png` |
| Uyanma serisi | `streak.png` |
| Kronometre | `stopwatch.png` |
| Zamanlayıcı | `timer.png` |

### Görevler

| Görev | Dosya |
| --- | --- |
| Matematik (klasik / eksik terim / karşılaştırma) | `mission-math.png` |
| Yazma (cümle / dikkat kodu / captcha / karışık) | `mission-typing.png` |
| Sıralı dokunuş | `mission-pattern.png` |
| Hafıza matrisi | `mission-memory.png` |
| Stroop (kelime vs. renk) | `mission-stroop.png` |
| Sarsma / refleks enerjisi | `mission-shake.png` |
| Karışık zincir (5 adım) | `mission-combo.png` |

---

## Ne yapar?

- **Yedi görev motoru:** matematik, yazma, sıralı dokunuş, hafıza matrisi, Stroop renk çelişkisi,
  sarsma/refleks ve beş adımlı karışık zincir. Her görev EASY / MEDIUM / HARD zorluk ve tur sayısıyla
  gelir; karışık zincir 20 saniye hareketsizlikte başa döner.
- **Erteleme bir ayrıcalıktır:** alarm başına 0–2 erteleme. Hak bittiğinde alarm yalnızca görev
  tamamlanınca susar; limit UI’da değil, `SnoozePolicy` ile servis katmanında da zorlanır.
- **Üç dakikalık uyanma kontrolü:** alarmı kapattıktan 3 dakika sonra teyit gelir. Kaçırırsan
  35 saniyelik geri sayım sonunda HARD zorlukta siren alarmı yeniden başlar.
- **Ses kilidi + kademeli ses:** çalarken ses kısılamaz; alarm kademeli olarak yükselir.
- **Acil durum PIN’i:** gerçek acil durumlar için kaçış kapısı. PIN’ler yalnızca
  PBKDF2-HMAC-SHA256 (100.000 tur, PIN başına tuz) olarak saklanır; 5 hatalı denemede kilit
  30 sn → 5 dk → 30 dk → 1 saat olarak artar.
- **Güç menüsü koruması:** alarm çalarken SystemUI güç menüsü erişilebilirlik servisiyle kapatılır
  (kullanıcı tarafından her an iptal edilebilir bir kolaylık, güvenlik sınırı değil).
- **Uyanma serisi ve geçmiş:** kaçırmadığın sabahlar seriye ve takvime işlenir.
- **Kronometre ve zamanlayıcı:** aynı tasarım diliyle, aynı uygulamada.
- **Dört tema, tek token seti:** aşağıdaki tabloya bak.

## Temalar

| Tema | Palet | Notlar |
| --- | --- | --- |
| **Açık Pembe** | Şeker pembe yüzeyler, koyu pembe metin | Kurdele/fiyonk süslemeleri açık |
| **Koyu Neon Pembe** | `#2E1422` yüzeyler, neon vurgular | Gece kullanımı için varsayılan koyu tema |
| **AMOLED Siyah** | Saf siyah zemin, near-black kartlar | Gölge yok; ayrım rim-light kenarlıkla |
| **Kort Gecesi** | Lacivert `#0A101C` + basketbol turuncusu `#F97316` | `PLAIN` süsleme: fiyonk ve `🎀` soneki yok |

Tüm renkler `ui/theme/StitchCoquetteTokens.kt` içindeki `CoquettePalette` token’larından gelir;
hiçbir ekranda gömülü renk yok. Kontrast bütçesi (WCAG AA) `StitchUiAndDockTest` ile test edilir,
tema geçişleri `Motion.kt` eğrileriyle 320 ms’de çapraz geçiş yapar.

## Teknoloji

- **Dil / UI:** Kotlin 1.9.24, Jetpack Compose (BOM 2024.02.00), Material 3
- **Durum:** `StateFlow` + tek aktivite (`MainActivity`), manuel DI (`StrictClockApplication`)
- **Depolama:** Room 2.6.1 (şema v6, açık migrasyonlar) + DataStore Preferences
- **Arka plan:** `AlarmManager` exact alarm, ön plan servisleri (alarm / zamanlayıcı / kronometre),
  uyanma kontrolü alıcısı, erişilebilirlik tabanlı güç menüsü koruması
- **Tipografi:** Plus Jakarta Sans (APK’ya gömülü, SIL OFL 1.1)
- **Efekt:** Haze ile gerçek arka plan bulanıklığı (liquid glass dock ve saat başlığı)

## Derleme

```bash
git clone https://github.com/shenzy2023-bit/AlarM.git
cd AlarM
./gradlew assembleDebug            # app/build/outputs/apk/debug/app-debug.apk
```

Sürüm derlemesi imzalama gerektirir: `keys/matco-release.jks` dosyasını koyup `KEYSTORE_PASSWORD`,
`KEY_ALIAS`, `KEY_PASSWORD` ortam değişkenlerini tanımla. Anahtarlar repoya girmez (`.gitignore`).

Gereksinimler: JDK 17+, Android SDK `compileSdk 36` (`local.properties` içinde `sdk.dir`).

## Test ve performans

```bash
./gradlew testDebugUnitTest --no-daemon   # birim, Room migrasyon ve Compose UI testleri
./gradlew lintDebug                       # Android lint
SERIAL=<cihaz> ./scripts/adb-smoke.sh     # dört sekme + editör duman testi
SERIAL=<cihaz> ./scripts/perf.sh --check  # bütçe kontrolü (idle kare, PSS, soğuk açılış)
```

Bütçe ve ölçüm yöntemi: [`docs/perf/README.md`](docs/perf/README.md).

## Gizlilik ve güvenlik

- **Ağ yok:** uygulama `INTERNET` izni istemez; analitik, reklam, bulut senkronizasyonu yoktur.
  Alarmlar, seri ve PIN hash’i cihazdan çıkmaz (`allowBackup=false`).
- **Cihaz yöneticisi yok:** kaldırma engeli yok; Android’in normal kaldırma akışı çalışır.
- **Güç menüsü koruması bir kolaylıktır:** kullanıcı erişilebilirlik servisini kapatabilir,
  root/ADB erişimi olan biri uygulamayı her zaman durdurabilir.
- Ayrıntılar: [`SECURITY.md`](SECURITY.md) (bildirim süreci) ve [`PRIVACY.md`](PRIVACY.md) (veri tablosu).

## Katkı

1. Depoyu çatalla, `feature/kisa-ad` gibi bir dal aç.
2. `./gradlew testDebugUnitTest --no-daemon` ve `./gradlew assembleDebug` yeşil olsun.
3. Tasarım/mimari kuralları için [`AGENTS.md`](AGENTS.md), ekran spesifikasyonları için
   [`alarm-prompts/`](alarm-prompts) klasörüne bak.
4. PR açarken hangi görevi/temayı etkilediğini ve testleri nasıl çalıştırdığını yaz.

## Krediler ve lisans

- Orijinal proje: [Hotaro26/Mascot](https://github.com/Hotaro26/Mascot) (MIT, Copyright (c) 2026 Hotaro)
- Tipografi: [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans), SIL OFL 1.1 —
  lisans metni: [`docs/licenses/PlusJakartaSans-OFL.txt`](docs/licenses/PlusJakartaSans-OFL.txt)
- Bu çatal MIT lisansı altındadır: [`LICENSE`](LICENSE)
