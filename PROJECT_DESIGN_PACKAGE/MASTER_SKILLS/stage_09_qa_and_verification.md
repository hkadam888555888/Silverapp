# Stage 09 — Performance, Platform Compliance & QA Audit

- **Dependencies:** Stage 08 PASS
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Run rigorous automated verification appropriate to the runtime: static AST/XML/bracket/import/manifest audits for native Android, plus Playwright (`computer-use`), SEO (`applet-seo`), and PWA (`pwa-integration`) checks for web apps.

## Required Inputs
- Complete source tree
- Build/CI workflow (e.g., `.github/workflows/build-apk.yml`)

## Execution Process
1. Scan every Kotlin/TS file for balanced brackets, string/comment safety, icon imports, and helper call integrity
2. Parse every XML file cleanly; verify Manifest permissions remain minimal
3. Check anti-slop regressions (`tonalElevation` + `BorderStroke`, decorative dots, gratuitous `uppercase()`)
4. For web apps only: run headless Chromium checks via `playwright-cli` and capture desktop/mobile screenshots
5. Document environment limits transparently (e.g., no local Android SDK / emulator)

## Expected Outputs
- `QUALITY_REPORTS/CHANDILAB_UI_AUDIT_REPORT.md`
- `QUALITY_REPORTS/stage_09_review.md`

## Completion Checklist
- [x] 0 syntax/XML/manifest/import errors
- [x] CI workflow valid
- [x] Anti-slop defects resolved
- [x] Environment limitations disclosed honestly

## Pass / Fail Gate Conditions
PASS when automated audit reports 0 blocking errors. FAIL if any malformed XML, missing symbol, or unfixed major UI defect remains.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
