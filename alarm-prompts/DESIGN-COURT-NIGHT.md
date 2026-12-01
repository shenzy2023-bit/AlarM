---
name: Kort Gecesi — Lacivert & Turuncu
colors:
  background: '#0A101C'
  surface: '#121B2D'
  surface-container: '#1A2540'
  surface-container-low: '#162036'
  surface-container-lowest: '#0A101C'
  surface-container-high: '#1A2540'
  surface-container-highest: '#22304F'
  on-surface: '#F4F7FC'
  on-surface-variant: '#C6D2E4'
  outline: '#93A5BF'
  outline-variant: '#33456A'
  primary: '#F97316'
  primary-container: '#FB923C'
  on-primary: '#0A101C'
  on-primary-container: '#0A101C'
  secondary: '#60A5FA'
  on-secondary: '#0A101C'
  secondary-container: '#1A2540'
  tertiary: '#FDBA74'
  on-tertiary: '#0A101C'
  error: '#FF6B6B'
  on-error: '#0A101C'
  success: '#34D399'
  warning: '#FBBF24'
  scrim: '#050A12'
roundness: ROUND_TWELVE
spacing-scale: 2
typography:
  display-lg: { family: Plus Jakarta Sans, size: 64px, weight: 800, letter-spacing: -2px }
  display-md: { family: Plus Jakarta Sans, size: 44px, weight: 800, letter-spacing: -1.2px }
  headline-lg: { family: Plus Jakarta Sans, size: 25px, weight: 800, letter-spacing: -0.5px }
  headline-md: { family: Plus Jakarta Sans, size: 18px, weight: 700, letter-spacing: -0.2px }
  body-md: { family: Plus Jakarta Sans, size: 15px, weight: 500 }
  label-md: { family: Plus Jakarta Sans, size: 13px, weight: 600 }
components:
  card:
    background: '#121B2D'
    border: '#33456A'
    rounded: 22dp
    padding: 16dp
  primary-button:
    background: 'linear-gradient(90deg, #F97316, #FB923C)'
    text: '#0A101C'
    rounded: 16dp
    height: 52dp
  pill:
    background: '#1A2540'
    border: '#33456A'
    text: '#FB923C'
    rounded: 9999px
  dock:
    background: 'rgba(18,27,45,0.72)'
    border: 'rgba(255,255,255,0.14)'
    selected-blob: 'rgba(249,115,22,0.35)'
---

# Kort Gecesi — Lacivert & Turuncu (Court Night)

> AlarM'in dördüncü teması. **Layout, geometri, tipografi, animasyon süreleri ve metinler
> değişmez** — yalnız renkler ve süsleme dili değişir.

## 1. Mood

Gece maçı: floodlight altında basketbol/tenis kortu. Derin lacivert zemin, basketbol topu
turuncusu aksan, tek bir soğuk "kort çizgisi" mavisi. Erkeksi, kontrastlı, sakin.
Pembe Coquette temasının saten fiyonk dili bu temada **yoktur**.

## 2. Renk token'ları

| Token | Hex | Rol |
|---|---|---|
| `background` | `#0A101C` | Kort gecesi laciverti |
| `cardSurface` | `#121B2D` | Kart yüzeyi |
| `surfaceSecondary` | `#1A2540` | Pill, ikon rozeti, yükseltilmiş yüzey |
| `surfaceTint` | `#162036` | Chip / input dolgusu |
| `borderSubtle` | `#33456A` | Saç teli kenarlık (1.82:1) |
| `borderActive` | `#F97316` | Seçili halka, odak |
| `textPrimary` | `#F4F7FC` | 16.2:1 |
| `textSecondary` | `#C6D2E4` | 11.4:1 |
| `textMuted` | `#93A5BF` | 6.9:1 |
| `textInverse` | `#0A101C` | Turuncu dolgu üzerinde mürekkep metin (6.8–8.1:1) |
| `primary` | `#F97316` | CTA, aktif toggle, seçili çip |
| `primaryDeep` | `#FB923C` | Küçük aksan metni/ikon, gradyan ucu |
| `primarySoft` | `#FDBA74` | Pasif dolgu |
| `accentCoral` (secondary) | `#60A5FA` | Kort çizgisi mavisi |
| `success` | `#34D399` | |
| `danger` | `#FF6B6B` | |
| `warning` | `#FBBF24` | |
| `overlay` | `#B3050A12` | Modal karartma |

**Kural:** turuncu (#F97316) üzerine beyaz metin 2.9:1 olduğu için **asla** kullanılmaz; bu
temada `textInverse` mürekkep laciverttir.

## 3. Süsleme dili

- Fiyonk glifi (`CoquetteBowGlyph`), `MiniBowBadge` fiyonku, `RibbonBanner` fiyonku ve `🎀`
  emoji soneki bu temada **render edilmez**.
- Pill/şerit bileşenleri kalır; yalnız fiyonk kısmı düşer (aynı ölçü, aynı boşluk).
- `LaceDivider`, dock, kart köşeleri, gölgeler aynı kalır.

## 4. Bileşenler

- **CoquetteCard:** `#121B2D` yüzey, 22dp köşe, 1dp `#33456A` kenarlık, gölge `#05090F`.
- **Primary CTA:** `#F97316 → #FB923C` yatay gradyan, 16dp köşe, 52dp yükseklik, **mürekkep** metin.
- **Pill / seçili çip:** `#1A2540` dolgu + `#33456A` kenarlık + `#FB923C` metin.
- **Dock:** %72 opak `#121B2D` cam, beyaz %14 rim, seçili blob `rgba(249,115,22,.35)`,
  seçili metin beyaz.
- **Toggle:** açık = `#F97316`, topuz `#121B2D`.
- **Slider:** aktif `#F97316`, pasif `#1A2540`.

## 5. Tipografi

Plus Jakarta Sans (mevcut uygulama fontu) — punto, ağırlık ve letter-spacing **değişmez**.
Saatlerde tabular sayı (`tnum`) korunur.

## 6. Screens

Bu tema ayrı ekran üretmez; mevcut 4 sekme + editör + görev ekranları yalnız renk değiştirir.
Stitch'te referans ekranlar: **Profil (4'lü tema seçici)** ve **Ana Sayfa / Alarmlar**.
