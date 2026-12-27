# Google AI Studio & Gemini Execution Guide

## How to Import & Run This Package
1. Upload or attach `MASTER_DESIGN_PACKAGE.zip` (or extract `PROJECT_DESIGN_PACKAGE/` and `MASTER_Design_and_Frontend_Skill.md` into your workspace).
2. Prompt Gemini: *"Read `MASTER_Design_and_Frontend_Skill.md` and `PROJECT_DESIGN_PACKAGE/DOCUMENTATION/PROJECT_CONTEXT.md`. Execute the sequential 10-stage pipeline from Stage 01 to Stage 10, saving outputs and review reports inside `PROJECT_DESIGN_PACKAGE/`. Do not skip stages or advance past a FAIL gate."*
3. For targeted UI polish of an existing app, execute **Stage 03 → 05 → 07 → 08 → 09** and log every fix in `QUALITY_REPORTS/`.
4. Always consult `DOCUMENTATION/ASSET_REGISTER.csv` first. Never fabricate missing assets.
5. When building a **web app** instead of native Android, also activate the web-specific guidance referenced in `MASTER_Design_and_Frontend_Skill.md` (`pwa-integration`, `applet-seo`, `computer-use` via `playwright-cli`, and optionally `shadcn-ui` if requested).
