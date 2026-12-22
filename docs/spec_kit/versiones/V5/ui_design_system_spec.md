# UI Spec: Design System (Sport Editorial Minimal)

**Platform:** Android (Native / Edge-to-Edge)
**Theme:** High-contrast Dark (Default) + Material 3 refined structure.
**Core Rule:** Flat, typography-driven, zero visual clutter. Content (crests, scores, streaks) is the only focal point.

## 1. Color Tokens
- **Background (Canvas):** `#0F1115` (Do NOT use `#000000` or navy).
- **Surface / Cards:** `#171A21`
- **Subtle Border:** `1px solid #252A34` (Use tone shifts + 1px borders instead of shadows).
- **Text Primary:** `#F3F4F6`
- **Text Secondary:** `#9CA3AF`
- **Accent (Functional Only):** Single color (e.g., `#22C55E` electric turf green, `#F59E0B` amber, or `#EF4444` coral red). Reserved strictly for `LIVE` states, positive/negative trends, and active nav indicator.
- **Dynamic Header:** On Match/Team detail screens, subtly tint top header background with the club's primary color fading to `#0F1115`.

## 2. Typography
- **Display / Scores / Headers:** Condensed or geometric font (`Barlow Condensed`, `Oswald`, `Space Grotesk`, or `Anton`).
- **Body / Tables / Stats:** High-legibility sans (`Inter`, `Plus Jakarta Sans`, or `Roboto Flex`).
- **Numbers:** MUST enable `font-variant-numeric: tabular-nums` on all scores, times, and standings tables for vertical alignment.

## 3. Shape & Elevation
- **Radius Hierarchy:**
  - Main cards: `12px`
  - Buttons / Toggles: `8px`
  - Badges / Pills: `4px`–`6px`
- **Elevation:** `0dp` / No heavy drop shadows. Separate sections by background surface step (`#0F1115` -> `#171A21`).

## 4. Iconography
- Monochromatic linear icons (`Lucide` or `Material Symbols Rounded`, thin stroke).
- **No emojis** in UI labels or section headers.
- Color comes solely from team crests and live/status indicators.