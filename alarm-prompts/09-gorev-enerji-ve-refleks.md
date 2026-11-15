# Sayfa 09: Görev — Enerji & Refleks (`ShakeMissionView`)

## 1. Sayfanın Amacı ve Açılış Akışı
Alarm çalma ekranında veya ana sayfadaki `Tatlı Görev Testi > Refleks` butonundan açılan hızlı tepki ve enerji doldurma görevidir (`ShakeMissionView.tsx`).

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Başlık & açıklama, yüzde göstergeli canlı enerji barı (`%0`–`%100`, her 250ms'de 1 azalır) ve 3 slotlu hareketli hedef alanı.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Energy & Reflex Tap Mission Screen** (`ShakeMissionView`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Pastel Rose** palette.

### Color Palette
- Card surface: Pure white (`#FFFFFF`) over rose-milk (`#FFF5F8`), border `#F8C4D8`
- Energy bar track: Strawberry cream (`#FFE8F0`)
- Energy bar fill: Sweet vibrant pink (`#FF4D8D`), shifting to rose-coral (`#F43F5E`) near 80%+ and mint emerald (`#10B981`) at 100%
- Moving target button: `#FF4D8D` fill, `#FFFFFF` flash/spark icon, soft pink shadow (`#FF4D8D`)
- Inactive slots: Dashed or subtle pastel pink outline (`#FAD2E2`)

### Required Components
1. **Header & Instruction:** Brief, direct copy reminding the user that energy decays continuously unless they tap fast.
2. **Live Energy Progress Bar:** Large `%XX` percentage readout and smooth animated fill bar.
3. **3-Slot Reflex Arena:** Three horizontal/balanced target slots where the active pink target button jumps to a different random slot on every tap (`min 72px` touch target).
```
