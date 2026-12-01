# Ekran görüntüleri

Bu klasördeki görseller README galerisine beslenir. Kurallar:

- **Hiçbir görsel başka bir depodan hotlink edilmez.** Her dosya bu depoda, bu uygulamadan alınmış
  olmalıdır.
- Tüm görüntüler aynı cihazdan, aynı yazı tipi ölçeğinden ve aynı dilden (Türkçe) alınmalıdır.
- Tercih edilen çözünürlük: 1080×2424 (dikey). Farklı bir cihaz kullanırsan hepsini aynı cihazla al.
- Mağaza/README görseli olduğu için **release derlemesi** kullan (debug derlemede çalan alarm
  ekranında ekstra ses ayarı düğmeleri görünür).
- Kişisel bilgi (saat dilimi, bildirim içeriği, gerçek alarm etiketi, isim) içermemeli; etiketleri
  örnek metinlerle doldur.

## Yakalama

```bash
# tek kare
SERIAL=emulator-5554 ./scripts/screenshots.sh home

# ya da doğrudan
adb exec-out screencap -p > docs/assets/screenshots/home.png
```

## Beklenen dosyalar

### Temalar (ana ekran, aynı alarm listesiyle)

| Dosya | Tema | İçerik |
| --- | --- | --- |
| `theme-light-pink.png` | Açık Pembe | Kurdeleli başlık, cam dock, açık pembe kartlar |
| `theme-dark-neon.png` | Koyu Neon Pembe | Neon vurgular, koyu yüzeyler |
| `theme-amoled.png` | AMOLED Siyah | Saf siyah zemin, rim-light kartlar |
| `theme-court-night.png` | Kort Gecesi | Lacivert + turuncu, fiyonk yok |

İpucu: aynı alarm listesini (en az 3 alarm: bir aktif, bir tek seferlik, bir pasif) kullan ki
temalar yalnızca renk farkıyla karşılaştırılabilsin.

### Akışlar

| Dosya | İçerik |
| --- | --- |
| `home.png` | Ana ekran: saat başlığı, haftalık şerit, alarm kartları, dock |
| `alarm-editor.png` | Yeni alarm modalı: saat kadranı, gün seçimi, görev kartı |
| `alarm-ringing.png` | Çalan alarm: görev özeti, ses kilidi rozeti, erteleme durumu |
| `missions-hub.png` | Görevler sekmesi: yedi görev kartı, zorluk seçimi |
| `emergency-pin.png` | Acil kapatma PIN diyaloğu (hatalı deneme uyarısı görünür) |
| `wakeup-check.png` | Üç dakikalık uyanma kontrolü modalı, geri sayım görünür |
| `permission-gate.png` | İzinler ekranı: exact alarm, bildirim, pil, erişilebilirlik satırları |
| `profile.png` | Profil: 2×2 tema seçici + acil PIN kartı |
| `streak.png` | Uyanma serisi ekranı |
| `stopwatch.png` | Kronometre, tur listesi dolu |
| `timer.png` | Zamanlayıcı, çalışır durumda |

### Görevler (görev ekranı açıkken)

| Dosya | Görev |
| --- | --- |
| `mission-math.png` | Matematik — klasik işlem |
| `mission-typing.png` | Yazma — cümle veya captcha |
| `mission-pattern.png` | Sıralı dokunuş |
| `mission-memory.png` | Hafıza matrisi (vurgulama anı) |
| `mission-stroop.png` | Stroop renk çelişkisi |
| `mission-shake.png` | Sarsma/refleks enerji çubuğu |
| `mission-combo.png` | Karışık zincir, adım göstergesi görünür |

## Galeriye bağlama

Dosyalar eklendikten sonra README’deki tablolar `<img>` galerisine çevrilir:

```html
<img src="docs/assets/screenshots/theme-light-pink.png" width="220" alt="Açık Pembe tema" />
```
