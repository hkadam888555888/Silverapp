# PROJECT_DESIGN_PACKAGE — Reusable Design Skills & Assets Package

**Reference Application:** ChandiLab — Silver Purity Testing & Business Register (native Android / Kotlin / Jetpack Compose / Material 3)  
**Compatible With:** Google AI Studio & Gemini

## Quick Start for Gemini in Google AI Studio

1. Open and read `MASTER_Design_and_Frontend_Skill.md`.
2. Read `DOCUMENTATION/PROJECT_CONTEXT.md` and `DOCUMENTATION/AI_STUDIO_EXECUTION_GUIDE.md`.
3. Execute `MASTER_SKILLS/stage_01_discovery_and_context.md` through `stage_10_qa_and_handoff.md` **one stage at a time, in order**.
4. Save all generated stage review reports inside `QUALITY_REPORTS/`.
5. Check `DOCUMENTATION/ASSET_REGISTER.csv` before referencing any asset—never assume a missing asset exists.

## Folder Structure (14 Required Folders)

| Folder | Contents |
|---|---|
| `MASTER_SKILLS/` | 10 independent sequential stage guides + core constitution & domain references |
| `DESIGN_SYSTEM/` | Real ChandiLab dual-theme tokens JSON, typography, component & motion specs |
| `LOGOS/` | 4 unique Android adaptive launcher XML files copied from `/ChandiLab/` |
| `IMAGES/` | Image slot specification (no marketing/raster photos supplied yet) |
| `ICONS/` | Auto-extracted registry of 60 Material Icons used in ChandiLab |
| `ILLUSTRATIONS/` | Honest status note (no custom SVG/PNG illustrations supplied) |
| `ANIMATIONS_AND_MOTION/` | Compose animation inventory and timing budget |
| `FONTS/` | Typography specification (system sans + `tnum`; no `.ttf`/`.otf` bundled) |
| `COMPONENTS/` | Actual reusable Jetpack Compose UI & chart component inventory |
| `UI_SCREENS/` | All 13 ChandiLab screens & 4-tab Menu navigation architecture |
| `FRONTEND_SOURCE/` | Index & manifest of all 32 Kotlin + 10 XML files under `/ChandiLab/` |
| `DOCUMENTATION/` | Project context, AI Studio execution guide, CSV & MD asset registers |
| `EXPORTS/` | Build/export notes (APK built via GitHub Actions, not stored inside package) |
| `QUALITY_REPORTS/` | QA checklist, stage review template, ChandiLab UI audit report |

## Honest Asset Note
This package contains **only genuinely existing project assets** (the 4 unique Android launcher XMLs, real theme tokens, extracted icon/component/screen registries, and complete skill documentation). Custom PNG/SVG brand wordmarks, bundled `.ttf`/`.otf` font files, photography, custom illustrations, Lottie/Rive files, Figma `.fig` sources, and rendered APK/emulator screenshots are **not supplied in this environment** and are explicitly marked `MISSING / NOT SUPPLIED` in `DOCUMENTATION/ASSET_REGISTER.csv`.
