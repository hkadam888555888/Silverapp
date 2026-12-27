# Stage 05 — Component Specification & Visual Wireframes

- **Dependencies:** Stage 04 PASS
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Define reusable primitives, interactive filters, data rows, forms, and charts obeying zero-pill discipline and optional Figma import fidelity.

## Required Inputs
- `DESIGN_SYSTEM/design_tokens.json`
- `UI_SCREENS/screens_inventory.md`
- Optional Figma screenshots/reference (`figma-import`)

## Execution Process
1. Audit every static badge and convert informational tags to unboxed text with `·` separators
2. Keep pill/segmented styles strictly for clickable interactive filters/toggles
3. Document component props, states (default/active/loading/error/disabled), touch targets (>= 44dp mobile), and a11y labels
4. Pair color-coded purity/payment indicators with text labels for color-blind safety

## Expected Outputs
- `DESIGN_SYSTEM/component_specs.md`
- `COMPONENTS/component_inventory.md`
- `QUALITY_REPORTS/stage_05_review.md`

## Completion Checklist
- [x] Zero static pill enclosures
- [x] Interactive controls clearly distinguished
- [x] Color-blind safe redundant text labels
- [x] No badge sandwiches on cards

## Pass / Fail Gate Conditions
PASS when every screen composes from clean reusable components. FAIL if static metadata remains trapped in pill boxes.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
