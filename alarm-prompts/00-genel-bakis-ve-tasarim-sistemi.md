# AlarM (Uyanık) — Genel Bakış ve Pembe Tasarım Sistemi

Bu klasör, `/home/efe/project/alarm` (Expo / React Native) projesindeki **her ekran, modal, sekme/hızlı erişim butonu ve görev alt sayfası** için ayrı ayrı hazırlanmış detaylı sayfa incelemelerini ve **pembe tonlarında** hazır tasarım/geliştirme promptlarını içerir.

## Sayfa ve Sekme Haritası

| Dosya | Ekran / Sayfa | Kaynak Bileşen | Nasıl Açılır? |
| :--- | :--- | :--- | :--- |
| [01-ana-sayfa-alarmlar.md](./01-ana-sayfa-alarmlar.md) | Ana Sayfa (Alarmlar Paneli) | `App.tsx`, `Header.tsx`, `AlarmCard.tsx` | Uygulama açılış ekranı |
| [02-yeni-alarm-ve-duzenleme-modali.md](./02-yeni-alarm-ve-duzenleme-modali.md) | Yeni Alarm / Düzenle Modalı | `AlarmEditModal.tsx` | `+ Yeni Alarm` veya kart üzerindeki `Düzenle` |
| [03-alarm-calma-ekrani.md](./03-alarm-calma-ekrani.md) | Alarm Çalma Ekranı | `AlarmRingingScreen.tsx` (`ringing`) | Alarm tetiklendiğinde veya karttaki `Dene` ile |
| [04-gorev-matematik.md](./04-gorev-matematik.md) | Görev: Matematik | `MathMissionView.tsx` | `Görevi Başlat` veya `Tatlı Görev Testi > Matematik` |
| [05-gorev-yazi-ve-kod-yazma.md](./05-gorev-yazi-ve-kod-yazma.md) | Görev: Cümle & Kod Yazma | `TypingMissionView.tsx` | `Görevi Başlat` veya `Tatlı Görev Testi > Yazı` |
| [06-gorev-sirali-dokunus.md](./06-gorev-sirali-dokunus.md) | Görev: Sıralı Dokunuş | `PatternMissionView.tsx` | `Görevi Başlat` veya `Tatlı Görev Testi > Sıralama` |
| [07-gorev-hafiza-matrisi.md](./07-gorev-hafiza-matrisi.md) | Görev: Hafıza Matrisi | `MemoryMissionView.tsx` | `Görevi Başlat` veya `Tatlı Görev Testi > Hafıza` |
| [08-gorev-renk-celiskisi-stroop.md](./08-gorev-renk-celiskisi-stroop.md) | Görev: Renk Çelişkisi (Stroop) | `StroopMissionView.tsx` | `Görevi Başlat` veya `Tatlı Görev Testi > Renk Testi` |
| [09-gorev-enerji-ve-refleks.md](./09-gorev-enerji-ve-refleks.md) | Görev: Enerji & Refleks | `ShakeMissionView.tsx` | `Görevi Başlat` veya `Tatlı Görev Testi > Refleks` |
| [10-gorev-karisik-zincir-modu.md](./10-gorev-karisik-zincir-modu.md) | Görev: Karışık Zincir Modu | `AlarmRingingScreen.tsx` (`combo`) | `Görevi Başlat` veya `Tatlı Görev Testi > Karışık` |
| [11-uyanma-kontrolu-modali.md](./11-uyanma-kontrolu-modali.md) | Uyanma Kontrolü Modalı | `WakeUpCheckModal.tsx` | Alarm kapandıktan sonra veya `Şimdi Test Et` |
| [12-izinler-ekrani-permission-gate.md](./12-izinler-ekrani-permission-gate.md) | Android İzinler Kapısı | `PermissionGate.tsx` | Android'de eksik izin varsa açılışta |

## Ortak Pembe Tonları Tasarım Sistemi (`src/constants/theme.ts`)

Tüm promptlarda tutarlılık için kullanılan **Sweet Pink & Ribbon Coquette** renk paleti:

- **Ana Arka Plan (Rose-Milk Blush):** `#FFF5F8`
- **Kart Yüzeyi (Saf Beyaz):** `#FFFFFF`
- **Yükseltilmiş Yüzey (Strawberry Cream):** `#FFE8F0`
- **Hafif Dolgu (Lavender-Blush):** `#FFF0F5`
- **Dantel Kenarlık (Pink Lace Border):** `#F8C4D8`
- **Odak Kenarlığı (Vibrant Rose):** `#EC4899`
- **Ana Vurgu / CTA (Sweet Vibrant Pink):** `#FF4D8D` (basılı: `#E03575`)
- **Kurdele / Fiyonk Tonları:** `#FF6B9E` (saten), `#FF9EC0` (pastel), `#E63E7A` (düğüm), `#FAD2E2` (dantel)
- **Metin Hiyerarşisi:**
  - Ana metin (Deep Berry-Cocoa): `#4A152B`
  - İkincil metin (Muted Rosewood): `#8A4260`
  - Soluk / ipucu metni (Soft Dusty Pink): `#B87A93`
  - Ters metin (buton içi): `#FFFFFF`
- **Anlamsal Renkler:**
  - Uyarı / Çalma (Rose-Coral): `#F43F5E`
  - Başarı (Mint Emerald): `#10B981`
  - Bilgi Rozeti: `#EC4899`
- **Köşe Yuvarlaklığı:** `sm: 10`, `md: 16`, `lg: 22`, `xl: 28`, `full: 9999`
- **Gölgeler:** Pembe alt tonlu yumuşak gölge (`shadowColor: '#D6457A'` / `#FF4D8D`)
