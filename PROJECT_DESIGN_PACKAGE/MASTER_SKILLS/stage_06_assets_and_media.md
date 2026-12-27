# Stage 06 — Visual Assets, Brand Icons & Media Planning

- **Dependencies:** Stage 05 PASS
- **Status in ChandiLab Package:** Completed / Ready for Reuse

## Purpose
Collect, verify, deduplicate, and honestly catalog all real logos, icons, fonts, images, illustrations, animations, and optional 3D scenes.

## Required Inputs
- Real repo assets (`res/`, `public/`)
- `image-generation` rules (max 6 generated images cap when generating raster art)
- Optional `threejs` skill if 3D is requested

## Execution Process
1. Copy genuine original files into `LOGOS/`, `IMAGES/`, `ICONS/`, `ILLUSTRATIONS/`, `FONTS/`, `ANIMATIONS_AND_MOTION/`
2. Scan source code to build exact icon usage registry
3. Compute SHA-256 checksums to detect duplicates
4. Document missing assets honestly with format/purpose/status = `MISSING / NOT SUPPLIED`

## Expected Outputs
- Populated asset directories
- `ICONS/icon_register.md`
- `FONTS/font_spec.md`
- `DOCUMENTATION/ASSET_REGISTER.csv` & `.md`
- `QUALITY_REPORTS/stage_06_review.md`

## Completion Checklist
- [x] 100% disk-to-register accuracy
- [x] Zero duplicate hashes
- [x] No invented/fake assets claimed
- [x] Aspect ratios documented for missing media slots

## Pass / Fail Gate Conditions
PASS when register matches disk contents identically. FAIL if any missing asset is misrepresented as complete.

## Correction Loop
If any item fails review, log the defect (file, line, severity, rule violated, exact fix) in `QUALITY_REPORTS/`, fix the issue inside the affected files, and re-run this stage review before advancing.
