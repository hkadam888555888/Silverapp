# Stage 03 — Design System & Token Architecture

- **Dependencies:** Stage 02 PASS
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Codify reproducible color, semantic, surface, typography, spacing, corner radius, and single-boundary elevation tokens for both dark and light themes.

## Required Inputs
- Aesthetic direction from Stage 02
- Existing theme code (`Theme.kt` or global CSS)

## Execution Process
1. Tune dark and light 60-30-10 surface deltas independently (never naive inversion)
2. Verify WCAG AA contrast (>= 4.5:1 text, >= 3:1 large text/borders)
3. Define explicit `fontSize`, `lineHeight`, `fontWeight`, optical `letterSpacing`, and `tnum` tabular numerals
4. Enforce `4dp/4px` spacing grid and `r_inner = r_outer - padding` radius math
5. Ban double elevation (never `tonalElevation > 0` + hairline border on same card)

## Expected Outputs
- `DESIGN_SYSTEM/design_tokens.json`
- `DESIGN_SYSTEM/color_and_typography_spec.md`
- `DESIGN_SYSTEM/motion_and_elevation_spec.md`
- `QUALITY_REPORTS/stage_03_review.md`

## Completion Checklist
- [x] Both dark & light palettes complete
- [x] Explicit line heights & `tnum` set
- [x] Single-boundary card elevation codified
- [x] Contrast verified

## Pass / Fail Gate Conditions
PASS when tokens are complete, legible, and free of placeholder values. FAIL on missing theme pairs or unreadable contrast.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
