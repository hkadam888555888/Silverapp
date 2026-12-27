# Color & Typography Specification (ChandiLab)

Source: `ChandiLab/app/src/main/java/com/chandilab/app/ui/theme/Theme.kt`

## 60-30-10 Palette Discipline
- **Dark Workshop Default:** 60% `#0B0F14` canvas, 30% `#131922` cards / `#1B232E` surfaceVariant, 10% `#4A7DF7` primary blue, `#E8B949` gold earnings accent, and semantic purity hues (`#34D399` green, `#F5A623` amber, `#F26666` red). Hairline borders `#25303E`, dividers `#1F2835`.
- **Daylight Light Theme:** 60% `#F4F6F9` canvas, 30% `#FFFFFF` crisp cards / `#EBEEF3` surfaceVariant, 10% `#1D4ED8` primary blue, `#9E6904` gold accent, `#15803D` green, `#B45309` amber, `#B91C1C` red. Hairline borders `#DCE3EC`, dividers `#EAEFF5`.

## Purity Semantics (Color-Blind Safe)
| Touch % | Band Label | Dark Hue | Light Hue |
|---|---|---|---|
| >= 99.9% | `Fine 999` | `#34D399` | `#15803D` |
| >= 92.5% | `Sterling` | `#34D399` | `#15803D` |
| >= 80.0% | `Standard` | `#F5A623` | `#B45309` |
| >= 60.0% | `Medium` | `#F26666` | `#B91C1C` |
| < 60.0% | `Low` | `#F26666` | `#B91C1C` |

Always display the band text next to purity `%` so color is never the sole indicator.

## Typography Scale
Every numeric style carries `fontFeatureSettings = "tnum"` (tabular numerals) so currency, grams, Sikaa readings, and touch `%` stay cleanly column-aligned.
- `headlineLarge`: 30sp / 36sp Bold, `-0.5sp` tracking (`tnum`)
- `headlineMedium`: 22sp / 28sp Bold, `-0.25sp` tracking (`tnum`)
- `titleLarge`: 18sp / 24sp SemiBold, `-0.1sp` tracking (`tnum`)
- `titleMedium`: 15sp / 21sp SemiBold, `0.05sp` tracking (`tnum`)
- `bodyLarge`: 15sp / 22sp Normal, `0.1sp` tracking
- `bodyMedium`: 13.5sp / 19sp Normal, `0.1sp` tracking
- `labelLarge`: 13sp / 18sp SemiBold, `0.1sp` tracking (`tnum`)
- `labelMedium`: 12sp / 16sp Medium, `0.15sp` tracking (`tnum`)
- `labelSmall`: 11sp / 15sp Medium, `0.15sp` tracking (`tnum`)
