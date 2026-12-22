# UI Spec: Navigation, Screens & Constraints

## 1. Navigation Architecture
- **Type:** Fixed Bottom Navigation Bar (4 tabs max). No hamburger menus.
- **Android Native Patterns:**
  - **Edge-to-Edge:** Content scrolls beneath translucent status bar and gesture bar.
  - **Modal Bottom Sheets:** Use for quick interactions (filters, lineups, player quick-stats) instead of pushing full new routes.

## 2. Core Screens
### Tab 1: Partidos (Home)
- **Top:** Horizontal scrollable Matchday / Date selector.
- **Body:** Vertical list of compact match cards (NO 2-column grids).
- **Card Layout:** `[Crest Left]` | `[Score / Time Center - Large Tabular]` | `[Crest Right]`.
- **Live State:** Small pulsing accent dot on left edge + `LIVE` minute badge.

### Tab 2: Clasificación (Standings)
- **Top:** Segmented toggle: `General` | `Local` | `Visitante` | `Forma`.
- **Table Columns:** `POS`, `Equipo` (crest + short name), `PJ`, `DG`, `PTS` (bold, highlighted).
- **Zone Indicators:** `3px` vertical color bar on the left edge of the row (playoffs, relegation, etc.). Never tint the entire row background.
- **Form Indicators:** Compact circular badges (`V`, `E`, `D`) for last 5 matches.

### Tab 3: Estadísticas (Leaders)
- Ranking lists for Goals, Assists, Clean Sheets.
- Highlight #1 leader in a compact horizontal card at the top of each category.

### Tab 4: Liga / Noticias
- Editorial feed for transfers, suspensions, or league announcements.
- Clean cards: `16:9` thumbnail, short headline, date.

## 3. Strict Anti-Patterns (Avoid "AI-Generated" Look)
- **NO** purple/blue/cyan neon gradients on backgrounds, buttons, or borders.
- **NO** heavy glassmorphism (`backdrop-filter: blur`) overuse.
- **NO** heavy diffused drop shadows.
- **NO** uniform `24px` border-radius on every element.
- **NO** cluttered mini-charts on the Home screen. Prioritize: *Who plays? Score? Standings?*