# Stage 08 — Responsive, Accessibility & Touch Ergonomics Pass

- **Dependencies:** Stage 07 PASS
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Verify layout integrity, touch targets, keyboard safety, contrast, screen-reader labels, and color-blind accessibility across device sizes.

## Required Inputs
- Implemented source code
- Viewport matrix (360dp, 412dp, 768px, 1440px)

## Execution Process
1. Upgrade cramped icon steppers/buttons to >= 44dp on mobile (e.g., NewTestScreen pieces stepper 34dp -> 44dp)
2. Confirm soft-keyboard handling (`imePadding` / scrollable forms)
3. Verify descriptive `contentDescription` / `aria-label` on icon-only buttons
4. Check long text truncation/wrapping and contrast ratios across light & dark themes

## Expected Outputs
- `QUALITY_REPORTS/stage_08_review.md`

## Completion Checklist
- [x] No horizontal overflow
- [x] Primary mobile controls >= 44dp
- [x] Screen-reader labels verified
- [x] Reduced motion respected

## Pass / Fail Gate Conditions
PASS when zero critical ergonomic or accessibility defects remain. FAIL on tiny hit areas or unreadable contrast.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
