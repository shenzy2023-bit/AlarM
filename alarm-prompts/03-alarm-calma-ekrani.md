# Sayfa 03: Alarm Çalma Ekranı (Ringing Mode)

## 1. Sayfanın Amacı ve Açılış Akışı
Alarm çalma zamanı geldiğinde, kilit ekranı üzerinde veya ana sayfadaki `Dene` butonuna basıldığında açılan tam ekran acil durum ekranıdır (`AlarmRingingScreen.tsx`, `mode === 'ringing'`).

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Tam ekran duvar kağıdı (özel fotoğraf veya 4 dahili pembe/gül geometrik tema).
- Ses kısma / geri tuşu engellendiğinde çıkan üst uyarı banner'ı (`volumeLockWarning`).
- `"ALARM ÇALIYOR"` rozeti, dev `HH:MM` saati (`66px`), alarm etiketi.
- `Ses: %XXX Kilitli` butonu ve `+%5 Artış Test` butonu.
- Gerekli görev özet kartı (görev ikonu, adı, açıklaması, `LaceDivider`, zorluk/tur/arka plan/uyanıklık kontrolü rozetleri).
- Alt aksiyonlar: `"Görevi Başlat"` ana CTA butonu ve `"Ertele (X kaldı)"` ikincil butonu (veya `"Erteleme hakkı kalmadı"`).

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the full-screen **Alarm Ringing Screen** (`AlarmRingingScreen` — ringing mode) for the "AlarM" Expo / React Native app, balancing high morning urgency with a **Sweet Pink & Rose-Coral** aesthetic.

### Color Palette & Visual Atmosphere
- Full-screen wallpaper layer: Supports custom gallery photos or built-in pink/rose geometric themes (`Klasik Tatlı Pembe` `#FFF5F8`, `Sakura Şafağı` `#FFE4EC`, `Pamuk Bulutlar` `#FDF2F8`, `Gece Kirazı` `#3B0A20`) with a soft readability overlay
- Urgency & overdrive accents: Rose-coral (`#F43F5E`) and vibrant pink (`#FF4D8D`)
- Glass/card surfaces: Translucent pure white (`#FFFFFF`) with pink lace borders (`#F8C4D8`)
- Typography: Deep berry-cocoa (`#4A152B`) for the giant clock and titles, muted rosewood (`#8A4260`) for secondary text

### Required Screen Components
1. **Top Volume-Lock Warning Banner (Conditional):** Appears at the top when the user attempts to mute, lower volume, or press hardware back.
2. **Urgent Header & Giant Live Clock:**
   - Top badge reading `"ALARM ÇALIYOR"` with an alarm icon.
   - Centered `66px` bold `HH:MM` live clock and the alarm label underneath.
3. **Volume Lock & Overdrive Controls:**
   - Interactive `Ses: %XXX Kilitli` pill (switches to `#F43F5E` overdrive styling above 100%) and a `+%5 Artış Test` button.
4. **Required Mission Summary Card:**
   - Displays the assigned mission icon, title, short description, a `LaceDivider`, and metadata badges for difficulty, round count (`X Tur`), active wallpaper name, and `Uyanıklık Kontrolü` (if enabled).
5. **Bottom Action Area:**
   - Large, high-contrast pink primary CTA: `"Görevi Başlat"` (switches to mission-solving mode).
   - Secondary snooze button (`"Ertele (X kaldı)"`) when snoozes remain, or a muted locked indicator (`"Erteleme hakkı kalmadı"`) when exhausted.

### UX Priority
- Instant legibility for sleepy eyes with oversized typography and unmistakable primary action targets.
```
