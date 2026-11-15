# Sayfa 07: Görev — Hafıza Matrisi (`MemoryMissionView`)

## 1. Sayfanın Amacı ve Açılış Akışı
Alarm çalma ekranında veya ana sayfadaki `Tatlı Görev Testi > Hafıza` butonundan açılan görsel hafıza görevidir (`MemoryMissionView.tsx`). İki aşamalıdır: `memorize` ve `recall`.

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Tur sayacı + faz rozeti (`İZLEME FAZI` / `SEÇİM FAZI`).
- Faz açıklaması ve bulunan kutu sayacı (`X / Y`).
- 3x3 veya 3x4 dokunulabilir matris ızgarası + hata mesajı alanı.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Memory Matrix Mission Screen** (`MemoryMissionView`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Pastel Rose** palette.

### Color Palette
- Matrix frame: Pure white (`#FFFFFF`), pink lace border (`#F8C4D8`)
- Neutral hidden tiles: Lavender-blush (`#FFF0F5`), border `#F8C4D8`
- Highlighted target tiles (`memorize` phase): Vibrant sweet pink (`#FF4D8D`) with soft pink glow shadow (`#FF6B9E`)
- Correctly recalled tiles (`recall` phase): Mint emerald (`#10B981`) or bright pink check state
- Wrong tile alert: Rose-coral (`#F43F5E`)

### Required Components
1. **Header & Phase Badge:** Step counter (`Adım 1/3`) and live phase pill (`İZLEME FAZI` vs `SEÇİM FAZI`).
2. **Instruction & Found Counter:** Clear prompt ("Parlayan pembe kutuları aklında tut!" / "Az önce parlayan kutuları seç") with a found-tiles counter (`2 / 4`).
3. **3x3 or 3x4 Matrix Grid:** Large square tiles; during `memorize`, target tiles glow pink and input is locked; during `recall`, tapping a wrong tile triggers an error banner and resets the round back to `memorize`.
```
