# DESIGN.md — AlarM (Sweet Pink & Ribbon Coquette Edition)

> **Purpose:** Global Design System specification for **Google Stitch** screen generation across all pages, modals, and mission views of the **AlarM** mission-locked morning alarm mobile app.

---

## 1. Visual Theme & Aesthetic Direction
- **Theme Name:** Sweet Pink & Ribbon Coquette
- **Mood:** Soft, warm, tactile, and inviting—yet crisp and high-contrast enough to be effortlessly readable by sleepy eyes at 6:30 AM.
- **Form Factor:** Mobile-first (`390×844` baseline), vertical single-column flow with generous breathing room, soft rounded cards, and subtle ribbon/lace accents.
- **Language:** All generated UI labels, buttons, and copy should remain in **Turkish** as specified in each individual screen prompt.

---

## 2. Color Palette & Semantic Tokens

### Surfaces & Backgrounds
| Token | Hex | Usage |
| :--- | :--- | :--- |
| `background` | `#FFF5F8` | Primary screen canvas (soft rose-milk blush) |
| `surface` | `#FFFFFF` | Primary cards, modals, and keypad/tile surfaces |
| `surfaceElevated` | `#FFE8F0` | Active pills, icon badges, and elevated highlights (strawberry cream) |
| `surfaceSubtle` | `#FFF0F5` | Unselected chips, subtle input fills, and nested containers (lavender-blush) |
| `overlay` | `rgba(74, 21, 43, 0.48)` | Modal backdrop dimming |

### Borders & Dividers
| Token | Hex | Usage |
| :--- | :--- | :--- |
| `border` | `#F8C4D8` | Delicate `1.5px` pink lace card/tile borders |
| `borderFocus` | `#EC4899` | Active selection rings and focused text inputs |
| `ribbonLace` | `#FAD2E2` | Dashed/dotted lace dividers (`LaceDivider`) and inactive slots |

### Typography
| Token | Hex | Usage |
| :--- | :--- | :--- |
| `textPrimary` | `#4A152B` | Deep berry-cocoa for clocks, headings, and primary labels (high contrast) |
| `textSecondary` | `#8A4260` | Muted rosewood for subtitles, metadata, and descriptions |
| `textMuted` | `#B87A93` | Soft dusty pink for placeholders and disabled states |
| `textInverse` | `#FFFFFF` | Crisp white text on vibrant pink primary buttons |

### Brand, Ribbon & Semantic Accents
| Token | Hex | Usage |
| :--- | :--- | :--- |
| `accent` | `#FF4D8D` | Primary CTAs, active toggles, and key highlights (sweet vibrant pink) |
| `accentHover` | `#E03575` | Pressed button state (deeper rose) |
| `accentSubtle` | `rgba(255, 77, 141, 0.14)` | Soft pink badge/icon backgrounds |
| `ribbonPrimary` | `#FF6B9E` | Satin ribbon banners, modal accent borders, and bow loops |
| `ribbonSecondary` | `#FF9EC0` | Pastel ribbon tails and completed soft states |
| `ribbonKnot` | `#E63E7A` | Bow center knot highlight |
| `danger` | `#F43F5E` | Ringing urgency, volume overdrive (`>100%`), final 10s countdown, and errors |
| `success` | `#10B981` | Completed mission steps, correct characters, and wake-up check badge |
| `info` | `#EC4899` | Informational badges and wake-up verification highlights |

---

## 3. Typography & Hierarchy
- **Ringing Giant Clock:** `66px`, ExtraBold (`800`), `-2px` letter-spacing, tabular numerals (`HH:MM`).
- **Dashboard Clock Display:** `44px`, ExtraBold (`800`), `-1.2px` letter-spacing, tabular numerals (`HH:MM:SS`).
- **Screen / Modal Titles (`h1`):** `25px`, ExtraBold (`800`), `-0.5px` letter-spacing.
- **Section Headings (`h2`):** `18px`, Bold (`700`), `-0.2px` letter-spacing.
- **Body & Labels:** `15px`, Medium (`500`) / Bold (`700`) for interactive controls.
- **Captions & Badges:** `13px`, SemiBold (`600`).

---

## 4. Shape, Spacing & Elevation
- **Spacing Scale (`4px` base):** `xs: 4px`, `sm: 8px`, `md: 12px`, `lg: 16px`, `xl: 24px`, `xxl: 32px`.
- **Border Radius:**
  - Small controls / chips: `10px`
  - Standard buttons / tiles: `16px`
  - Main cards: `22px`
  - Modals / bottom sheets: `28px`
  - Pills / toggles / badges: `9999px` (full pill)
- **Elevation / Shadows:**
  - **Cards:** Soft rose-tinted shadow (`#D6457A` at ~9% opacity, `y: 6px`, blur `16px`).
  - **Primary Buttons:** Vibrant pink glow (`#FF4D8D` at ~25% opacity, `y: 4px`, blur `10px`).

---

## 5. Signature UI Components
- **Ribbon Banner (`RibbonBanner`):** Compact pink satin pill/ribbon header for major sections (e.g., *"Tatlı Görev Testi"*, *"Kurulu Alarmlar"*).
- **Mini Bow Badge (`MiniBowBadge`):** Subtle decorative pink bow accent next to the `"AlarM"` brand title.
- **Lace Divider (`LaceDivider`):** Thin, delicate `#FAD2E2` horizontal separator inside alarm cards and modals.
- **Pink Toggle Switch:** Rounded pill track (`#FF4D8D` when on, `#FFE8F0` with `#F8C4D8` border when off) and crisp white thumb.
- **Mission Tiles & Keypads:** Oversized (`>=48px` height), `16px` rounded tactile buttons with clear pressed feedback for fast, error-free morning tapping.

---

## 6. Google Stitch Generation Rules (Do's & Don'ts)
- **DO:** Maintain consistent `#FFF5F8` backgrounds, `#FFFFFF` cards, `#F8C4D8` borders, and `#FF4D8D` primary CTAs across every screen.
- **DO:** Ensure minimum `44×44px` touch targets on all buttons, switches, keypad keys, and grid tiles.
- **DO:** Keep Stroop test showcase ink colors and color-option swatches true to their real semantic colors (red, blue, green, etc.) for test validity, while styling the surrounding UI shell in pink.
- **DON'T:** Use generic dark-mode neon, purple-to-blue gradients, or harsh pure-black (`#000000`) text—always use `#4A152B` for dark text.
- **DON'T:** Add extra navigation tabs or unrequested marketing clutter; stick strictly to the components defined in each screen's prompt.

---

## 7. Fourth theme — Kort Gecesi (Court Night, navy + burnt orange)

The app ships a fourth, **ornament-free** theme for users who don't want the pink coquette look.
Full specification: [`DESIGN-COURT-NIGHT.md`](./DESIGN-COURT-NIGHT.md). Token source of truth:
`ui/theme/StitchCoquetteTokens.kt` → `CourtNightTokens` / `courtNightPalette()`.

| Token | Hex | Note |
| :--- | :--- | :--- |
| `background` | `#0A101C` | Night-league navy canvas |
| `cardSurface` | `#121B2D` | Card surface |
| `surfaceSecondary` | `#1A2540` | Pills, icon badges |
| `surfaceTint` | `#162036` | Chips / input fills |
| `borderSubtle` | `#33456A` | Hairline (1.82:1 on card) |
| `borderActive` | `#F97316` | Selection ring / focus |
| `textPrimary` | `#F4F7FC` | 16.2:1 |
| `textSecondary` | `#C6D2E4` | 11.4:1 |
| `textMuted` | `#93A5BF` | 6.9:1 |
| `textInverse` | `#0A101C` | Ink on orange (white would be 2.9:1) |
| `primary` | `#F97316` | CTA, toggle, selected chip |
| `primaryDeep` | `#FB923C` | Small accent text, gradient end |
| `primarySoft` | `#FDBA74` | Disabled fill |
| `accentCoral` (secondary) | `#60A5FA` | Court-line blue |
| `success` / `danger` / `warning` | `#34D399` / `#FF6B6B` / `#FBBF24` | |

**Rules**
- **No ribbons.** `CoquettePalette.decoration == ThemeDecoration.PLAIN`: no `CoquetteBowGlyph`, no
  `MiniBowBadge` bow, no `RibbonBanner` bow, no `🎀` suffix. Pills, dividers, dock, radii and copy
  stay identical to the pink themes.
- **Ink labels on orange.** Never white on `#F97316`.
- Layout, spacing, motion timing and Turkish copy are untouched — this is a re-skin, not a redesign.
