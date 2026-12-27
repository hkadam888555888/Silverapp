# Stage 07 — Frontend / UI Implementation

- **Dependencies:** Stage 06 PASS
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Implement clean production UI code using approved tokens and components without breaking domain logic or unrelated modules.

## Required Inputs
- Approved Stage 03-06 specs
- Existing source tree
- Optional `shadcn-ui` (web only) / `focus-mode` for targeted edits

## Execution Process
1. Apply theme tokens first (`Theme.kt` or global CSS)
2. Refactor shared components (`CommonComponents.kt`, `Charts.kt`)
3. Update screens surgically (`HomeScreen`, `MenuScreen`, `NewTestScreen`, `SampleDetailScreen`, `SettingsScreen`, etc.)
4. Preserve all business rules (Sikaa titration, WhatsApp sharing, contacts sync, Room migrations)
5. Remove unused imports and stale references immediately

## Expected Outputs
- Updated source files
- `FRONTEND_SOURCE/source_index.md`
- `QUALITY_REPORTS/stage_07_review.md`

## Completion Checklist
- [x] Zero stray hardcoded colors where tokens exist
- [x] Zero double elevation on cards
- [x] All click handlers wired
- [x] Zero unused imports introduced

## Pass / Fail Gate Conditions
PASS when all planned UI updates are written cleanly with existing features intact. FAIL if dead controls or broken references appear.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
