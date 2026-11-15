# Sayfa 06: Görev — Sıralı Dokunuş (`PatternMissionView`)

## 1. Sayfanın Amacı ve Açılış Akışı
Alarm çalma ekranında veya ana sayfadaki `Tatlı Görev Testi > Sıralama` butonundan açılan görsel tarama ve sıralama görevidir (`PatternMissionView.tsx`). Üç alt modu vardır: `ascending`, `descending`, `evens`. Yanlış sayıya basılırsa ızgara yeniden karıştırılır.

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Tur sayacı, mod etiketi (`Sıralı Dokunuş` / `ÇİFT SAYILARI SEÇ`), yönerge kartı ve ilerleme sayacı.
- Karışık yerleştirilmiş dokunulabilir sayı ızgarası ve hata uyarı alanı.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Sequential Pattern Tap Mission Screen** (`PatternMissionView`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Pastel Rose** aesthetic.

### Color Palette
- Container & tiles: Pure white (`#FFFFFF`) and rose-milk (`#FFF5F8`), border `#F8C4D8`
- Instruction & progress pill: Strawberry cream (`#FFE8F0`), text `#4A152B`
- Pending number tiles: `#FFFFFF` / `#FFF0F5` with `#F8C4D8` border and bold `#4A152B` numbers
- Completed tiles: Soft mint emerald (`rgba(16, 185, 129, 0.14)` / `#10B981`) or pastel pink completed state (`#FF9EC0`)
- Mistake alert: Rose-coral (`#F43F5E`)

### Required Components
1. **Header & Sub-Mode Tag:** Step counter and active rule label (ascending, descending, or evens only).
2. **Instruction & Progress Card:** Clear single-line instruction and live sequence progress (`3 / 6`).
3. **Interactive Number Grid:** Evenly spaced, large (`16px` rounded) number tiles; tapping the right number marks it complete, while tapping the wrong number shows an error banner and reshuffles the grid.
```
