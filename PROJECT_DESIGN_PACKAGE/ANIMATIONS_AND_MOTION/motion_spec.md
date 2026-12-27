# Animations & Motion Inventory

## Real Compose Animation Usage in `/ChandiLab/`
- `Charts.kt`: `tween`
- `CommonComponents.kt`: `animateFloatAsState`, `tween`
- `AppNavigation.kt`: `tween`
- `HomeScreen.kt`: `animateFloatAsState`, `tween`
- `NewTestScreen.kt`: `AnimatedVisibility`

## Missing / Not Supplied
- Lottie / Rive JSON motion files — **MISSING / NOT SUPPLIED** (intentionally omitted to keep APK lightweight and 100% offline).
- Recorded `.webm` / `.mp4` UI motion demos — **MISSING / NOT SUPPLIED** (no Android emulator in this environment).

## Timing Rules
- Interactive state transitions: `150ms–220ms`.
- No infinite pulsing dots or distracting background loops.
