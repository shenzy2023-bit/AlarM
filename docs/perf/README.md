# AlarM — Performance notes & budget

Bu klasör, performans regresyonlarını yakalamak için kullanılan ölçümleri ve bütçeyi tutar.
Ölçüm komutu: `scripts/perf.sh` (bkz. aşağıdaki "Nasıl ölçülür?").

---

## 1. Ölçülen taban (26 Kasım 2026, `emulator-5554`, debug build)

| Metrik | Düzeltme öncesi | Düzeltme sonrası | Bütçe |
|---|---|---|---|
| Soğuk açılış (debug, emülatör) | 903–995 ms | 903–995 ms | ≤ 1500 ms debug / ≤ 500 ms release |
| Boşta Home | **302 kare / 5 s** (60 fps) | **67 kare / 5 s** (13 fps, canlı saat) | ≤ 2 kare / 5 s (saat hariç) |
| Boşta Seri | **277 kare / 6 s** (46 fps) | **0 kare** | ≤ 2 kare / 5 s |
| Boşta Görevler / Profil | 0 kare | 0 kare | ≤ 2 kare / 5 s |
| Editör aç/kapa sonrası boşta (her sekme) | 0 fps (doğru ölçüm) | 0 fps | ≤ 2 kare / 5 s |
| Etkileşim jank (modern) | %5.28 | — (emülatör GPU) | ≤ %2 (fiziksel cihaz) |
| 95. persentil kare | 48 ms | — | ≤ 24 ms |
| PSS | ~110 MB | ~110 MB | ≤ 160 MB |

> Emülatörde GPU **SwiftShader** (yazılım) olduğu için mutlak kare süreleri gerçek cihazı
> yansıtmaz. Jank/persentil satırları yalnızca göreli karşılaştırma için anlamlıdır.
> `gfxinfo` sayıları tekrar üretilebilir; bu yüzden `scripts/perf.sh --check` bu metriği kullanır.
> Home'daki kalan 13 fps, saniye hanesinin kayma animasyonudur (bilinçli tasarım); bu yüzden
> bütçe kontrolü Home'u bilgi amaçlı ölçer, Görevler/Seri/Profil ve editör sonrası durumu denetler.

---

## 2. Bulunan iki gerçek sorun

### 2.1 Sonsuz dekoratif animasyonlar (Home / Seri)

`rememberInfiniteTransition` ile kurulan ping ve "nefes" animasyonları, ekran görünür olduğu
sürece **her vsync'te** kare üretiyordu:

- Home: canlı saat ping'i (2 × `animateFloat`) + ay rozeti ve boş durum ikonunun `gentleFloat`'ı.
- Seri: "bugün" hücresinin nabız kenarlığı.

**Düzeltme:** `Motion.kt` içine `rememberSettledPulse(pulses, cycleMillis, restMillis)` eklendi.
Animasyon ekrana girişte 2–3 vuruş yapıp duruyor (Home ~8.5 s, Seri ~6 s), sonra hiç kare
üretmiyor. Ayrıca `LocalMotionEnabled == false` iken hiç başlamıyor.

### 2.2 "P0: editör sonrası render döngüsü" — yanlış pozitif (metodoloji dersi)

İnceleme sırasında, editör açılıp kapandıktan sonra uygulamanın boşta ~60 fps kare ürettiği
görüldü (362 kare / 6 s, ekran görüntüleri arasında 0 farklı piksel). Bu bir **ölçüm hatasıydı**,
uygulama hatası değil:

- Test, sekmeleri **koordinatla** (`input tap x y`) değiştiriyordu.
- Editör kapandıktan sonra atılan sekme koordinatı hedefe denk gelmediği için uygulama **Home**
  sekmesinde kalıyordu.
- Home'un o zamanki sonsuz animasyonları (ping + float) tam olarak 60 fps ürettiği için
  "görünmeyen döngü" gibi okundu. `home ENTER` / `home EXIT` logları da bunu doğruladı:
  aslında Home **hâlâ ekrandaydı**.
- Aynı test, animasyonlar `rememberSettledPulse`'a çevrildikten sonra 60 fps yerine 13 fps
  gösterdi — bu da tam olarak Home'un saniyelik saat animasyonunun hızıydı.

**Doğrulama:** Ölçüm, `uiautomator` ile **metin bazlı** navigasyona çevrildi
(`scripts/ui_tap.py`) ve hem mevcut hem de bir önceki commit'te editör sonrası boşta **0 kare**
ölçüldü. Yani sızıntı yoktu.

**Kalıcı ders:** Scriptlerde koordinat yerine metin kullanılır; her ölçümden önce uygulamanın
ön planda ve doğru sekmede olduğu doğrulanır (`ui_tap.py` bunu kontrol eder).

## 3. Nasıl ölçülür?

```bash
# Debug build ile hızlı kontrol (LMK/odak çalan uygulamaları force-stop eder)
SERIAL=emulator-5554 ./scripts/perf.sh

# Bütçe kontrolü (CI için; ihlalde exit 1)
SERIAL=emulator-5554 ./scripts/perf.sh --check

# Smoke walkthrough + ekran görüntüleri
SERIAL=emulator-5554 ./scripts/adb-smoke.sh /tmp/alarm-smoke
```

Script şunları ölçer: 3× soğuk açılış (medyan), sekme başına boşta kare, editör aç/kapa sonrası
boşta kare, PSS. Eşikler bu dosyadaki bütçeden gelir.

### Ölçüm alırken dikkat

- Ölçümden önce odak çalan uygulamaları kapatın (`EXTRA_KILL_APPS="..."`).
- Nabız animasyonları bitene kadar bekleyin (`SETTLE=9` varsayılanı bunu yapar).
- Emülatörde `screenrecord` ağır; düşük RAM'li host'ta emülatörü düşürebilir.
- İki emülatör aynı anda açıksa host RAM'i yetmez; tek cihaz kullanın.

---

## 4. Kurallar (AGENTS.md ile birlikte)

1. Her zaman görünen ekranlarda `rememberInfiniteTransition` **kullanılmaz**; `rememberSettledPulse`.
2. Animasyonlar `graphicsLayer` üzerinden; layout tetikleyen animasyon yok.
3. `LocalMotionEnabled` false ise animasyon başlatılmaz (erişilebilirlik + pil).
4. Boşta kare bütçesi: herhangi bir sekmede ≤ 2 kare / 5 s.
5. Ölçüm scriptleri **metin bazlı** gezinir; koordinat sabitleri kullanılmaz.
