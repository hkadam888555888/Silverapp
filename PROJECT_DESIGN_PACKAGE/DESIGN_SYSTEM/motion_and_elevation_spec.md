# Motion & Elevation Specification

## Elevation Rule (Single-Boundary)
- Default cards, rows, and dropdown suggestion surfaces use **`tonalElevation = 0.dp` + `1.dp` hairline border**.
- Modal dialogs, bottom sheets, and sticky bottom action bars may use subtle platform shadow/scrim only where true z-layer separation is required (never stack heavy tonal elevation and thick border together).

## Motion Timing Budget
- Screen transitions & state toggles: `150ms–220ms` crisp ease.
- Data visualizations (`Charts.kt`): smooth entry draw animations using Compose `animateFloatAsState` (non-blocking, no looping pulses).
- Reduced-motion safety: avoid infinite shimmer/pulse dots and gratuitous bounce physics.
