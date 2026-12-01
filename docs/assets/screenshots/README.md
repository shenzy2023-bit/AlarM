# Ekran görüntüleri

Bu klasördeki görseller README galerisine beslenir. Kurallar:

- **Hiçbir görsel başka bir depodan hotlink edilmez.** Her dosya bu depoda, bu uygulamadan alınmış
  olmalıdır.
- Tüm görüntüler aynı cihazdan, aynı yazı tipi ölçeğinden ve aynı dilden (Türkçe) alınmalıdır.
- **Release derlemesi** kullan: debug derlemede çalan alarm ekranında ekstra ses ayarı düğmeleri
  görünür ve galeriye yanlış şey girer.
- Kişisel bilgi (gerçek alarm etiketleri, isim, bildirim içeriği) içermemeli; örnek metinler kullan.
- Yayınlanan dosya **WebP** (720 px genişlik, kalite 88). `scripts/screenshots.sh` yakalama +
  optimizasyonu birlikte yapar, ham PNG depoya girmez.

## Yakalama

```bash
SERIAL=emulator-5554 ./scripts/screenshots.sh home

# doğrudan: ham PNG'yi optimize etmek için Pillow gerekir
python3 -m pip install pillow
```

Cihaz hazırlığı (tutarlı kareler için):

```bash
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell settings put system time_12_24 24
```

## Galerideki dosyalar

### Temalar (ana ekran, aynı alarm listesiyle)

| Dosya | Tema | İçerik |
| --- | --- | --- |
| `theme-light-pink.webp` | Açık Pembe | Kurdeleli başlık, cam dock, açık pembe kartlar |
| `theme-dark-neon.webp` | Koyu Neon Pembe | Neon vurgular, koyu yüzeyler |
| `theme-amoled.webp` | AMOLED Siyah | Saf siyah zemin, rim-light kartlar |
| `theme-court-night.webp` | Kort Gecesi | Lacivert + turuncu, fiyonk yok |

İpucu: aynı alarm listesini kullan (en az 3 alarm: hafta içi, tek seferlik, hafta sonu) ki temalar
yalnızca renk farkıyla karşılaştırılabilsin.

### Akışlar

| Dosya | İçerik |
| --- | --- |
| `home.webp` | Ana ekran: sıradaki alarm kartı, uyanma teyidi, görev testi, alarm listesi |
| `alarm-editor.webp` | Yeni alarm modalı: saat kadranı, tekrar günleri, duvar kağıdı, görev türü |
| `alarm-ringing.webp` | Çalan alarm: kilitli görev özeti, ses kilidi, erteleme hakkı |
| `missions-hub.webp` | Görevler sekmesi: yedi görev, zorluk ve tur seçimi |
| `emergency-pin.webp` | Acil kapatma PIN diyaloğu, hatalı deneme uyarısı görünür |
| `wakeup-check.webp` | Üç dakikalık uyanma kontrolü, geri sayım görünür |
| `permission-gate.webp` | İzinler ekranı: bildirim, exact alarm, tam ekran, pil |
| `profile.webp` | Profil: 2×2 tema seçici, ses kilidi, acil PIN kartı |
| `streak.webp` | Uyanma serisi ve 30 günlük takvim |
| `stopwatch.webp` | Kronometre, tur listesi dolu |
| `timer.webp` | Zamanlayıcı, çalışır durumda |

### Görevler (görev ekranı açıkken)

| Dosya | Görev |
| --- | --- |
| `mission-math.webp` | Matematik — klasik işlem + tuş takımı |
| `mission-typing.webp` | Yazma — cümle yazma |
| `mission-pattern.webp` | Sıralı dokunuş |
| `mission-memory.webp` | Hafıza matrisi (vurgulama fazı) |
| `mission-stroop.webp` | Stroop renk çelişkisi |
| `mission-shake.webp` | Enerji & refleks |
| `mission-combo.webp` | Karışık zincir, adım ve süre göstergesi |

## Güncelleme

Yeni bir görsel eklerken aynı dosya adını kullan (README onu otomatik gösterir). Yeni bir ekran
ekliyorsan README'deki ilgili `<table>` bloğuna bir `<td>` satırı ekle.
