# Sayfa 11: Uyanma Kontrolü Modalı (`WakeUpCheckModal`)

## 1. Sayfanın Amacı ve Açılış Akışı
`wakeUpCheck` açık olan bir alarm kapatıldıktan 3 dakika sonra (veya ana sayfadaki bekleme banner'ında `"Şimdi Test Et"` butonuna basıldığında) açılan doğrulama penceresidir (`WakeUpCheckModal.tsx`).

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Karartılmış arka plan (`rgba(74, 21, 43, 0.48)`), `2px` pembe kenarlıklı merkez kart.
- Güneş ikon rozeti, başlık, açıklama, `LaceDivider`, geri sayım kutusu (`XX sn` — son 10 sn acil durum) ve `"Evet, Uyanığım"` butonu.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Post-Dismissal Wake-Up Check Modal** (`WakeUpCheckModal`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Ribbon Coquette** palette.

### Color Palette
- Overlay backdrop: Translucent deep berry (`rgba(74, 21, 43, 0.48)`)
- Modal card: Pure white (`#FFFFFF`), `2px` satin pink border (`#FF6B9E`), `28px` radius
- Normal state accent: Vibrant pink (`#FF4D8D`)
- Urgent state (last 10 seconds): Rose-coral (`#F43F5E`) with subtle coral fill (`rgba(244, 63, 94, 0.13)`)
- Typography: `#4A152B` (title/countdown), `#8A4260` (body)

### Required Components
1. **Sun Icon Badge:** Circular strawberry cream (`#FFE8F0`) badge with a sun icon (shifts to urgent coral in the final 10 seconds).
2. **Title, Body & Lace Divider:** Crisp wake-up verification message separated from the timer by a delicate `LaceDivider`.
3. **Live Countdown Box:** Prominent `XX sn` timer and `"Kalan Süre"` label.
4. **Primary Confirmation CTA:** Full-width pink button (`"Evet, Uyanığım"`) that confirms alertness and closes the check.
```
