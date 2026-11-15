# Sayfa 10: Görev — Karışık Zincir Modu (`combo`)

## 1. Sayfanın Amacı ve Açılış Akışı
Alarm çalma ekranında (görev türü `combo` ise) veya ana sayfadaki `Tatlı Görev Testi > Karışık` butonundan açılan çoklu görev zinciridir (`AlarmRingingScreen.tsx`, `COMBO_ROTATION`: `math` -> `stroop` -> `memory` -> `pattern` -> `shake`).

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Üst görev çubuğu (`Geri` butonu, ortada `Zincir X/Y` rozeti, sağda `Ses: %XXX Kilitli` rozeti).
- Dinamik görev alanı (sırayla her görevden 1 tur) ve 20 sn hareketsizlikte başa sıfırlama.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Combo Chain Mission Container Screen** (`combo` mode inside `AlarmRingingScreen`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Pastel Rose** aesthetic.

### Color Palette
- Top bar & badges: Pure white (`#FFFFFF`) and strawberry cream (`#FFE8F0`), border `#F8C4D8`
- `Zincir X/Y` progress pill: Lavender-blush (`#FFF0F5`), `#FF4D8D` infinite icon, `#4A152B` text
- Volume lock readout: `#FF4D8D` in normal state, `#F43F5E` when volume overdrive exceeds 100%

### Required Components
1. **Top Control Bar:** Left `Geri` back button (returns to ringing screen), center `Zincir X/Y` step badge (with optional pink step dots showing remaining stages), and right `Ses: %XXX Kilitli` volume-lock pill.
2. **Dynamic Mission Stage:** Smoothly renders one round each across `Math` -> `Stroop` -> `Memory` -> `Pattern` -> `Reflex` as the user completes steps.
3. **Inactivity Reset Cue:** Subtle visual cue reminding the user that 20 seconds of inactivity boosts alarm volume and resets the chain to step 1.
```
