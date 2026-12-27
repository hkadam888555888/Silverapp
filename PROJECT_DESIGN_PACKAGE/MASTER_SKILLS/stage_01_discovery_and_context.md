# Stage 01 — Discovery, Context & Source Audit

- **Dependencies:** None (Entry Stage)
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Capture exact product scope, runtime framework, protected features, user workflows, and real on-disk asset inventory.

## Required Inputs
- User prompt and requirements
- Existing repository structure
- Attached Figma specs/screenshots if supplied
- AndroidManifest.xml / package.json / res/ directory

## Execution Process
1. Inspect project tree without guessing filenames
2. Verify target platform (e.g., native Android Kotlin/Compose vs. web React/Vite)
3. Document domain math & workflows (e.g., ChandiLab Sikaa formula, kept weights, certificate photo -> WhatsApp, contact sync)
4. List every real asset found on disk and mark every absent asset as MISSING / NOT SUPPLIED
5. Write `DOCUMENTATION/PROJECT_CONTEXT.md` and initial `DOCUMENTATION/ASSET_REGISTER.csv`

## Expected Outputs
- `DOCUMENTATION/PROJECT_CONTEXT.md`
- Initial `DOCUMENTATION/ASSET_REGISTER.csv`
- `QUALITY_REPORTS/stage_01_review.md`

## Completion Checklist
- [x] Target runtime confirmed
- [x] Existing features listed as protected
- [x] Real files scanned accurately
- [x] Missing assets honestly flagged

## Pass / Fail Gate Conditions
PASS when project scope, framework, and disk inventory match reality. FAIL if framework is assumed wrongly or unverified assets are listed as present.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
