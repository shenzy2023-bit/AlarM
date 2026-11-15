# Sayfa 08: Görev — Renk Çelişkisi / Stroop (`StroopMissionView`)

## 1. Sayfanın Amacı ve Açılış Akışı
Alarm çalma ekranında veya ana sayfadaki `Tatlı Görev Testi > Renk Testi` butonundan açılan dikkat ve algı görevidir (`StroopMissionView.tsx`). İki modu vardır: `ink_color` ve `word_meaning`.

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Tur sayacı ve mod rozeti (`HARF RENGİ MODU` / `KELİME ANLAMI MODU`).
- Soru banner'ı, büyük vitrin kelime kartı (çelişkili `inkColorHex` rengiyle) ve renk seçenek butonları.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Stroop Color Conflict Mission Screen** (`StroopMissionView`) for the "AlarM" Expo / React Native app, framed in a **Sweet Pink & Pastel Rose** UI shell.

### Color Palette (UI Shell)
- Surface & showcase card: Pure white (`#FFFFFF`) over rose-milk (`#FFF5F8`), border `#F8C4D8`
- Mode badge & question banner: Strawberry cream (`#FFE8F0`), text `#4A152B`
- Note: The conflicting ink color (`inkColorHex`) on the showcase word and the color swatches on option buttons must remain true, high-contrast test colors for Stroop validity, while the surrounding cards, borders, and button containers follow the pink theme.

### Required Components
1. **Header & Mode Pill:** Step counter (`Adım 1/3`) and prominent mode pill (`HARF RENGİ MODU` or `KELİME ANLAMI MODU`).
2. **Question Banner:** Pink-framed banner clarifying whether the user must pick the ink color or the word meaning.
3. **Word Showcase Card:** Centered oversized word rendered in a conflicting ink color.
4. **Color Choice Grid:** Large, easy-to-tap pink-bordered option cards, each showing a color dot and color name.
```
