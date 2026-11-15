# Sayfa 02: Yeni Alarm ve Alarm Düzenleme Modalı

## 1. Sayfanın Amacı ve Açılış Akışı
Ana sayfadaki `+ Yeni Alarm` butonuna veya herhangi bir `AlarmCard` üzerindeki `Düzenle` butonuna tıklandığında alttan yukarı açılan (`slide`) tam kapsamlı alarm yapılandırma sayfasıdır (`AlarmEditModal.tsx`).

## 2. Sayfa İçeriği ve Bileşen Envanteri
- **Üst Başlık & Alt Sabit Footer:** `"Yeni Alarm"` / `"Alarmı Düzenle"`, kapat (`X`) butonu, `LaceDivider` ve altta `İptal` / `Kaydet` butonları.
- **9 Yapılandırma Bölümü:** Saat & Dakika stepper + hızlı presetler (`06:30`–`09:00`), Alarm Etiketi, Tekrar Günleri (`Hafta İçi`, `Hafta Sonu`, `Her Gün` + 7 gün), Ses & Dosya Erişimi (özel ses seçici, 4 dahili ton + `Dinle`, `Kademeli Ses Artışı`, `Sistem Ses Kilidi`), Canlı Arka Plan Önizleme (Samsung One UI stili + 4 pembe tema + galeri fotoğrafı), Sabah Görevi Türü (7 görev + `typing` için özel cümle), Zorluk (`Kolay`/`Orta`/`Zor`), Tur Sayısı (`1-5`), Erteleme İzni & Uyanma Kontrolü.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Create / Edit Alarm Modal** (`AlarmEditModal`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Ribbon Coquette** theme.

### Color Palette & Surface Hierarchy
- Backdrop overlay: Translucent deep berry (`rgba(74, 21, 43, 0.42)`)
- Modal sheet: Pure white (`#FFFFFF`), `28px` top-left and top-right radius, `1.5px` pink lace border (`#F8C4D8`)
- Section cards & unselected pills: Rose-milk (`#FFF5F8`) and lavender-blush (`#FFF0F5`)
- Selected states (days, presets, mission cards, difficulty, themes): Strawberry cream (`#FFE8F0`) or vibrant pink (`#FF4D8D`) fill with `#EC4899` focus border
- Primary CTAs (`Kaydet`, file & photo pickers): `#FF4D8D` with `#FFFFFF` text
- Typography: `#4A152B` (headings/values), `#8A4260` (labels/descriptions), `#B87A93` (placeholders)

### Required Sections & Controls
1. **Modal Header & Sticky Footer:**
   - Top bar with `"Yeni Alarm"` or `"Alarmı Düzenle"` title, close (`X`) button, and a delicate lace divider.
   - Sticky bottom bar with secondary `İptal` and primary pink `Kaydet` buttons.
2. **Time Stepper & Quick Presets:**
   - `SAAT` (-1 / +1) and `DAKİKA` (-5 / +5) steppers with large digital display, plus quick preset pills (`06:30`, `07:00`, `07:30`, `08:00`, `09:00`).
3. **Alarm Label:** Clean `TextInput` for custom alarm names (e.g., `"Sabah Alarmı"`).
4. **Repeat Days:** Quick-select links (`Hafta İçi`, `Hafta Sonu`, `Her Gün`) and 7 circular/pill day toggles.
5. **Sound & System Volume Lock:**
   - Custom audio file picker button (`.mp3`, `.wav`) with permission/file status pill.
   - 4 built-in ringtones (`Tatlı Sabah Melodisi`, `Klasik Dijital Saat`, `Kristal Çan Sesi`, `Acil Durum Sireni`) plus a custom file row, each with radio selection and a `Dinle` preview button.
   - Switch cards for `Kademeli Ses Artışı` (progressive volume) and `Xiaomi / Sistem Ses Kilidi` (volume lock).
6. **Live Wallpaper Background Picker (One UI Style):**
   - Live preview card showing the selected `HH:MM` time and label over the chosen wallpaper, plus memory/cache badge.
   - Gallery photo picker button and preset theme cards (`Klasik Tatlı Pembe`, `Sakura Şafağı`, `Pamuk Bulutlar`, `Gece Kirazı`).
7. **Morning Mission Type:**
   - 7 selectable mission cards (`Matematik`, `Cümle & Kod Yazma`, `Sıralı Dokunuş`, `Hafıza Matrisi`, `Renk Çelişkisi`, `Enerji & Refleks`, `Karışık`).
   - Conditional custom intention phrase `TextInput` when `Cümle & Kod Yazma` is selected.
8. **Difficulty, Rounds, Snooze & Wake-Up Check:**
   - Difficulty pills (`Kolay`, `Orta`, `Zor`), round count pills (`1`–`5`), snooze limit pills (`Kapalı (0)`, `1 kez (5 dk)`, `2 kez (10 dk)`), and a `Uyanma Kontrolü` switch card.

### UX & Polish
- Generous vertical spacing (`24px` between sections), clear active states, and smooth scroll behavior with keyboard persistence.
```
