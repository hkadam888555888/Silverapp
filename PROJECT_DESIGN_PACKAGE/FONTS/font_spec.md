# Fonts Specification

## Current Bundled Assets
- **Bundled `.ttf` / `.otf` Font Files:** **NONE (`MISSING / NOT SUPPLIED`)**
- ChandiLab uses the native **Android System Sans-Serif (Roboto / device default)** configured via Compose `Typography` (`AppTypography`) in `Theme.kt`, with explicit `lineHeight`, optical `letterSpacing`, and **`fontFeatureSettings = "tnum"`** tabular numerals.

## Recommended Future Pairing (If Custom Font Bundling Is Requested)
- UI & Headings: `Inter` or `Plus Jakarta Sans` (Weights 400, 500, 600, 700)
- Tabular Numeric Display: `Inter` (`tnum`) or `JetBrains Mono` (only for chemical readings if desired, never for prose headers)
