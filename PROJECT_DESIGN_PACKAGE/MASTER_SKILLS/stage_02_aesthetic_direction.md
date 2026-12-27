# Stage 02 — Aesthetic Direction & Domain Skill Routing

- **Dependencies:** Stage 01 PASS
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Select the appropriate domain references from `frontend-design/references/` and define an authentic, anti-slop visual direction.

## Required Inputs
- `DOCUMENTATION/PROJECT_CONTEXT.md`
- List of 10 `frontend-design` domain references

## Execution Process
1. Choose primary + secondary domain reference guides (ChandiLab: `10_mobile_touch_apps.md` + `3_saas_dashboard.md`)
2. Define lighting/theme mood (ChandiLab: high-contrast dark workshop default + crisp daylight light theme)
3. List domain-specific anti-slop bans (zero pills for static metadata, no decorative status dots, no fake telemetry IDs, no purple gradients)
4. Document rationale tied to real user context (bullion shop counter readability, fast thumb entry)

## Expected Outputs
- Updated aesthetic section in `DOCUMENTATION/PROJECT_CONTEXT.md`
- Reference notes in `MASTER_SKILLS/mobile_touch_reference.md` and `saas_dashboard_reference.md`
- `QUALITY_REPORTS/stage_02_review.md`

## Completion Checklist
- [x] Primary & secondary domain guides chosen
- [x] Anti-slop bans explicitly stated
- [x] Visual personality fits domain users

## Pass / Fail Gate Conditions
PASS when aesthetic decisions reflect real user ergonomics. FAIL if default AI-slop templates or generic gradients are proposed.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
