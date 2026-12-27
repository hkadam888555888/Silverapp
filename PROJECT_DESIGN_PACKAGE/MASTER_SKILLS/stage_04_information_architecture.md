# Stage 04 — Information Architecture & Navigation Flow

- **Dependencies:** Stage 03 PASS
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Separate high-frequency daily actions from occasional tools so primary navigation stays uncluttered and thumb-reachable.

## Required Inputs
- Protected workflows from Stage 01
- `mobile_touch_reference.md`

## Execution Process
1. Limit bottom navigation bar to <= 4-5 destinations (ChandiLab: Home, Records, Customers, Menu)
2. Group secondary tools (Analytics, Register, Dues, Expenses, Daybook, Settings) inside Menu linking to dedicated sub-pages with TopAppBar + Back
3. Reserve prominent primary CTA for core daily action (New Test)
4. Map deep links, modal dialogs, empty states, and back-stack handling

## Expected Outputs
- `UI_SCREENS/screens_inventory.md`
- Navigation route table
- `QUALITY_REPORTS/stage_04_review.md`

## Completion Checklist
- [x] Primary nav <= 5 items
- [x] Secondary tools offloaded to clean sub-pages
- [x] Clear back navigation on every sub-page
- [x] No dead routes

## Pass / Fail Gate Conditions
PASS when core task requires minimal taps and primary chrome feels calm. FAIL if primary bar/home grid is crowded.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
