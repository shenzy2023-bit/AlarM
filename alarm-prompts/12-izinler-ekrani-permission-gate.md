# Sayfa 12: Android İzinler Kapısı (`PermissionGate`)

## 1. Sayfanın Amacı ve Açılış Akışı
Android cihazlarda uygulama açıldığında kritik alarm izinlerinden biri (`notifications`, `exactAlarm`, `fullScreenIntent`, `batteryOptimizationIgnored`) eksikse otomatik olarak ekrana gelen rehber modaldır (`PermissionGate.tsx`).

## 2. Sayfa İçeriği ve Bileşen Envanteri
- Kalkan ikonlu başlık (`"Alarm İzinleri Eksik"`) ve alt başlık.
- Dinamik eksik izin listesi (`Bildirim İzni`, `Tam Zamanlı Alarm İzni`, `Kilit Ekranı Gösterimi`, `Pil Optimizasyonu Muafiyeti`) + alt aksiyon butonları.

---

## 3. Ready-to-Use Page Prompt (English — Pink Tones)

```markdown
Design and build the **Android Permission Gate Modal** (`PermissionGate`) for the "AlarM" Expo / React Native app in a **Sweet Pink & Pastel Rose** theme.

### Color Palette
- Overlay backdrop: Translucent deep berry (`rgba(74, 21, 43, 0.48)`)
- Modal card: Pure white (`#FFFFFF`), `1.5px` pink lace border (`#F8C4D8`)
- Permission row cards: Rose-milk (`#FFF5F8`) / lavender-blush (`#FFF0F5`), left icon box in strawberry cream (`#FFE8F0`) with `#FF4D8D` icon
- Primary CTA: `#FF4D8D` with `#FFFFFF` text; secondary dismiss text in `#8A4260`

### Required Components
1. **Shield Header:** Pink-tinted shield icon badge, `"Alarm İzinleri Eksik"` title, and concise explanation of why reliable alarms require these permissions.
2. **Dynamic Missing-Permissions List:** Scrollable list rendering only missing permissions (`Bildirim İzni`, `Tam Zamanlı Alarm İzni`, `Kilit Ekranı Gösterimi`, `Pil Optimizasyonu Muafiyeti`), with an inline pink action button for battery optimization settings when needed.
3. **Footer Actions:** Full-width pink `"İzinleri Ver"` primary button and a subtle dismiss option below.
```
