# Design System — Wizhy Expense

Airy, modern **Lavender-Purple Light** fintech Material 3 design system (default), with full **Dark Lavender** and **System Default** theme support.

## 1. Visual Direction
- **Light Lavender default:** Crisp off-white canvas (`#F6F6FA`), pure white rounded cards (`#FFFFFF`), soft violet hero gradients (`#8B5CF6` → `#B59CFF` → `#ECE6FF`), and subtle hairline borders (`#EAEAF0`).
- **Dark Lavender option:** Deep charcoal-violet canvas (`#0F0E17`), elevated cards (`#1A1826`), and soft purple accent (`#9D84FF`).
- **Navigation Shell:** 4 primary tabs (`Home`, `Report`, `Plan`, `Settings`) with a centered floating circular Lavender `+` FAB overlapping the top edge of the bottom bar.
- **Iconography:** Vibrant rounded-square tinted icon tiles (`WizhyIconTile` + `WizhyIcons`) mapped to every category, account type, and savings goal.

## 2. Semantic Color Tokens

### Light Theme (Default)
| Token | Hex | Usage |
|---|---|---|
| `backgroundPrimary` | `#F6F6FA` | Main screen canvas |
| `surfaceCard` | `#FFFFFF` | Cards, list containers, bottom bar |
| `surfaceElevated` | `#F0EFF5` | Pill toggles, chips, inactive bars |
| `borderSubtle` | `#EAEAF0` | Hairline card outlines & dividers |
| `accentPrimary` | `#7C5CFC` | Primary purple CTAs, active tabs, `+` FAB |
| `heroGradientStart/Mid/End` | `#8B5CF6` / `#B59CFF` / `#ECE6FF` | Curved Home hero & soft screen headers |
| `incomeMint` | `#10B981` | Income amounts & positive deltas |
| `expenseCoral` | `#EF4444` | Expense amounts & negative deltas |
| `warningAmber` | `#F97316` | Goal behind-schedule strip & alerts |
| `transferCyan` | `#2E90FA` | Transfers, donut segments, progress bars |
| `textPrimary` | `#111318` | Bold headings & amounts |
| `textSecondary` | `#6B7280` | Labels, timestamps, subtitles |

### Dark Theme
| Token | Hex | Usage |
|---|---|---|
| `backgroundPrimary` | `#0F0E17` | Main screen canvas |
| `surfaceCard` | `#1A1826` | Standard cards |
| `surfaceElevated` | `#242134` | Pill toggles & sheets |
| `borderSubtle` | `#2E2A42` | Hairline card outlines |
| `accentPrimary` | `#9D84FF` | Accessible violet accent |
| `incomeMint` | `#34D399` | Income amounts |
| `expenseCoral` | `#F87171` | Expense amounts |
| `textPrimary` | `#F5F3FF` | Primary text |
| `textSecondary` | `#A1A1B5` | Secondary text |

## 3. Typography, Spacing & Shape Tokens
- **Typography:** Material 3 scale with tabular numerals (`fontFeatureSettings = "tnum"`) for all amounts, plus split-opacity decimals (`WizhySplitAmountText`) on hero totals.
- **Spacing Scale:** `4dp` (`xs`), `8dp` (`sm`), `12dp` (`md`), `16dp` (`lg`), `24dp` (`xl`), `32dp` (`xxl`).
- **Corner Radii:** `14dp` (small/chips), `20dp` (medium/cards), `28dp` (large/hero & bottom sheets), `999dp` (pills/buttons).
- **Accessibility:** Minimum `48dp x 48dp` touch targets and clear TalkBack `contentDescription` on all controls.
