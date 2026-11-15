# Sayfa 05: Görev — Cümle & Kod Yazma (`TypingMissionView`)

## 1. Sayfanın Amacı ve Açılış Akışı
Alarm çalma ekranında veya ana sayfadaki `Tatlı Görev Testi > Yazı` butonundan açılan yazma ve kelime sıralama görevidir (`TypingMissionView.tsx`). Üç alt modu vardır: `sentences`, `captcha`, `unscramble`.

## 2. Sayfa İçeriği ve Bileşen Envanteri
- `KeyboardAvoidingView` + `ScrollView` düzeni.
- Tur sayacı, mod etiketi (`Cümle & Kod Yazma`, `DİKKAT KODU`, `KELİME SIRALAMA`) ve yönerge metni.
- Karakter bazlı canlı renklendirmeli hedef metin kartı.
- `unscramble` modunda dokunulabilir kelime çipleri ve `Temizle` butonu.
- `TextInput` alanı, hata mesajı ve `"Doğrula"` butonu.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Typing & Word-Unscramble Mission Screen** (`TypingMissionView`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Pastel Rose** palette.

### Color Palette
- Card surfaces: Pure white (`#FFFFFF`) and rose-milk (`#FFF5F8`), border `#F8C4D8`
- Target sentence card: Lavender-blush (`#FFF0F5`) background with `#4A152B` typography
- Live character feedback: Mint emerald (`#10B981`) for matching characters, rose-coral (`#F43F5E`) for mismatches, `#8A4260` for pending characters
- Word chips (`unscramble` mode): `#FFE8F0` fill, `#F8C4D8` border, `#4A152B` text; `Temizle` chip accented in `#F43F5E`
- Input field: `#FFFFFF` with `#EC4899` focus border; primary `Doğrula` button in `#FF4D8D` with white text

### Required Components
1. **Header & Mode Tag:** Step counter (`Adım 1/3`), sub-mode badge (`Cümle & Kod Yazma`, `DİKKAT KODU`, `KELİME SIRALAMA`), and prompt instruction.
2. **Live Target Card:** Displays the target phrase or attention code with real-time per-character color highlighting as the user types.
3. **Word Chips (Unscramble Mode):** Tappable pink word pills to assemble the sentence quickly, plus a `Temizle` reset chip when text is present.
4. **Keyboard-Safe Input & Submit:** `KeyboardAvoidingView` + `ScrollView` wrapping the `TextInput`, error banner, and full-width pink `Doğrula` CTA.
```
