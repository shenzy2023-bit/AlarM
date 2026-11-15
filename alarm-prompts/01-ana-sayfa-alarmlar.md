# Sayfa 01: Ana Sayfa / Alarmlar Paneli (Dashboard)

## 1. Sayfanın Amacı ve Açılış Akışı
Kullanıcı uygulamayı açtığında karşısına çıkan ana kontrol merkezidir (`App.tsx`, `Header.tsx`, `AlarmCard.tsx`, `RibbonDecor.tsx`). Canlı dijital saati gösterir, sıradaki alarmı ve günlük uyanma serisini (streak) takip eder, 7 farklı görevi tek dokunuşla test etmeyi sağlar ve kurulu alarmları listeler.

## 2. Sayfa İçeriği ve Bileşen Envanteri
- **Üst Marka & Saat Alanı (`Header`):** Marka rozeti (`AlarM` + `MiniBowBadge` + alt başlık) ve sağda canlı `HH:MM:SS` dijital saat kutusu.
- **Durum & Seri Şeridi:** Sıradaki alarm geri sayımı ve sağda `X Gün Seri` rozeti.
- **Tatlı Görev Testi Kartı:** `RibbonBanner` ("Tatlı Görev Testi"), `+ Yeni Alarm` CTA butonu ve 7 hızlı görev test butonu (`Matematik`, `Yazı`, `Sıralama`, `Hafıza`, `Renk Testi`, `Refleks`, `Karışık`).
- **Koşullu Durum Banner'ları:** Erteleme banner'ı (`Alarm Ertelendi` — `Çaldır` / `İptal`) ve Uyanma Kontrolü bekleme banner'ı (`Uyanma Kontrolü Beklemede` — `Şimdi Test Et`).
- **Kurulu Alarmlar Listesi:** Bölüm başlığı (`Kurulu Alarmlar` + `X alarm` sayaç hapı), boş durum kartı veya `AlarmCard` listesi (saat, etiket, switch, tekrar günleri, `LaceDivider`, rozetler ve `Dene` / `Düzenle` / `Sil` butonları).

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Main Dashboard (Alarms Home Screen)** for the "AlarM" mission-locked mobile alarm app (Expo / React Native) in a cohesive **Sweet Pink & Ribbon Coquette** aesthetic.

### Color Palette & Visual Atmosphere
- Primary background: Soft rose-milk blush (`#FFF5F8`)
- Card surfaces: Pure white (`#FFFFFF`) with delicate pink lace borders (`#F8C4D8`, `1.5px`)
- Elevated pills & badges: Strawberry cream (`#FFE8F0`) and lavender-blush (`#FFF0F5`)
- Primary accent & CTAs: Sweet vibrant pink (`#FF4D8D`), pressed state (`#E03575`)
- Typography: High-contrast deep berry-cocoa (`#4A152B`), secondary muted rosewood (`#8A4260`), muted dusty pink (`#B87A93`)
- Ribbon & bow accents: Satin pink (`#FF6B9E`, `#FF9EC0`, `#E63E7A`, `#FAD2E2`)
- Soft pink-tinted shadows (`#D6457A`) and `22px` rounded card corners

### Required Screen Sections & Components
1. **Brand Header & Live Digital Clock:**
   - Left: Pink-tinted alarm badge, bold app title ("AlarM") paired with a miniature ribbon bow badge, and subtitle ("Görev kilitli sabah alarmı").
   - Right: Crisp live `HH:MM:SS` digital clock pill.
2. **Next Alarm & Streak Bar:**
   - Countdown text for the next active alarm (or "Açık alarm yok") on the left, and a flame-icon streak pill (`X Gün Seri`) on the right.
3. **Quick Mission Test Panel ("Tatlı Görev Testi"):**
   - Header row with a ribbon banner title and primary `+ Yeni Alarm` CTA button.
   - Grid of 7 quick-launch mission test buttons (`Matematik`, `Yazı`, `Sıralama`, `Hafıza`, `Renk Testi`, `Refleks`, `Karışık`), each with a pastel pink icon container.
4. **Conditional Status Banners:**
   - **Snooze Banner:** Shown when an alarm is snoozed ("Alarm Ertelendi" + 5-min countdown) with `Çaldır` and dismiss (`X`) buttons.
   - **Wake-Up Check Pending Banner:** Shown when post-dismissal verification is pending, displaying countdown seconds and a `Şimdi Test Et` button.
5. **Scheduled Alarms List ("Kurulu Alarmlar"):**
   - Section header with ribbon banner and total alarm count pill (`X alarm`).
   - Empty state card with icon, clear message, and `+ Yeni Alarm` CTA when no alarms exist.
   - `AlarmCard` items featuring: large `HH:MM` time, alarm label, animated pink toggle switch, repeat-days summary, lace divider, metadata badges (mission type, sound tone, difficulty, round count, wake-up check), and bottom action buttons (`Dene`, `Düzenle`, `Sil`).

### UX & Quality Requirements
- Minimum 44px touch targets, clear visual hierarchy, and crisp Turkish UI copy without generic fluff.
```
