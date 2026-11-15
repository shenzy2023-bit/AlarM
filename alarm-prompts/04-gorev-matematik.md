# Sayfa 04: Görev — Matematik (`MathMissionView`)

## 1. Sayfanın Amacı ve Açılış Akışı
Alarm çalma ekranında `"Görevi Başlat"` butonuna basıldığında (görev türü `math` ise) veya ana sayfadaki `Tatlı Görev Testi > Matematik` butonuna tıklandığında açılan bilişsel görev ekranıdır (`MathMissionView.tsx`). Üç alt moda sahiptir: `classic`, `missing`, `comparison`.

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Tur sayacı (`Adım X/Y`) ve aktif alt mod etiketi (`Matematik`, `EKSİK SAYI`, `KARŞILAŞTIRMA`).
- Klasik / Eksik Sayı modunda denklem kartı + `?` cevap kutusu + özel 3x4 sayısal tuş takımı (`0-9`, `Sil`, `Onayla`).
- Karşılaştırma modunda `Sol Taraf` vs `Sağ Taraf` kartları, `VS` rozeti ve 3 büyük seçim butonu (`Sol Büyük`, `Eşit`, `Sağ Büyük`).

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Math Mission Screen** (`MathMissionView`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Pastel Rose** palette.

### Color Palette
- Surface & problem cards: Pure white (`#FFFFFF`) over rose-milk (`#FFF5F8`), `2px` pink lace border (`#F8C4D8`)
- Answer box & `VS` badge: Strawberry cream (`#FFE8F0`) with `#FF4D8D` focus border
- Custom keypad keys: Lavender-blush (`#FFF0F5`) / white keys with `#4A152B` bold digits; `Onayla` submit key in vibrant pink (`#FF4D8D`) with white text
- Error feedback: Rose-coral (`#F43F5E`); success feedback: Mint emerald (`#10B981`)

### Required Components
1. **Header & Step Progress:** Calculator icon, step counter (`Adım 1/3`), and sub-mode label (`Matematik`, `EKSİK SAYI`, or `KARŞILAŞTIRMA`).
2. **Problem Showcase (3 Sub-Modes):**
   - **Classic & Missing Number:** Large, crisp equation card with an interactive `?` answer box.
   - **Comparison:** Side-by-side `Sol Taraf` and `Sağ Taraf` expression cards separated by a centered pink `VS` badge.
3. **Input Controls:**
   - For numeric modes: Thumb-friendly custom 3x4 keypad (`1-9`, `Sil`, `0`, `Onayla`) with hardware keyboard support.
   - For comparison mode: 3 large choice buttons (`Sol Büyük`, `Eşit`, `Sağ Büyük`).

### UX Requirements
- Crisp tap feedback on every key, clear inline error state on wrong answers, and smooth transition between rounds.
```
