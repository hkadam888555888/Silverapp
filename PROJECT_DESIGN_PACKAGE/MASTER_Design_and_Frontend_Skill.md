# MASTER Design & Frontend Skill Specification

**Version:** 1.0.0  
**Package:** `PROJECT_DESIGN_PACKAGE/`  
**Compatibility:** Google AI Studio & Gemini (web and native Android/Compose adaptation)  
**Primary Reference Project:** ChandiLab — Silver Purity Testing & Business Register (offline native Android: Kotlin, Jetpack Compose, Material 3, Room, DataStore)

---

## Purpose & How To Use This Master File

This document centralizes every genuinely available design, visual asset, UI architecture, accessibility, performance, and verification skill into one **independent, sequential 10-stage workflow**. Do not collapse these skills into one generic prompt. Each stage is executed independently, writes its own output artifacts into `PROJECT_DESIGN_PACKAGE/`, produces a review report inside `PROJECT_DESIGN_PACKAGE/QUALITY_REPORTS/`, and must pass its gate before the next stage begins.

### Rules for Gemini in Google AI Studio

1. **Read First:** Read this file (`MASTER_Design_and_Frontend_Skill.md`) and `PROJECT_DESIGN_PACKAGE/DOCUMENTATION/PROJECT_CONTEXT.md` before designing or editing any screen.
2. **Execute Stages Sequentially:** Start at Stage 01 and proceed through Stage 10. Do not skip a stage without recording a concrete written reason (for example, "No 3D scene requested — Stage 06 WebGL module marked Not Applicable").
3. **Gate Enforcement:** Do not enter Stage `N + 1` until Stage `N` has a completed checklist and a `PASS` review report in `PROJECT_DESIGN_PACKAGE/QUALITY_REPORTS/`.
4. **Honesty Rule for Assets:** Never invent, hallucinate, or claim an asset exists unless it was genuinely supplied or generated and saved inside `PROJECT_DESIGN_PACKAGE/`. Mark missing items explicitly as `MISSING / NOT SUPPLIED` in `DOCUMENTATION/ASSET_REGISTER.csv`.
5. **Preserve Existing App Architecture:** When styling an existing project (such as ChandiLab's native Kotlin/Compose app under `/ChandiLab/`), never replace its framework with a starter web template or delete existing features.
6. **Resolve Conflicts by Priority (§0 Order of Resolution):** Always apply rules in strict priority order: Function → Legibility & Accessibility → Layout Integrity → Spatial & Typographic Math → Aesthetic Direction.

---

## §0. Order of Resolution & First Principles

Whenever design requirements conflict, resolve them strictly in this order. A lower-priority aesthetic rule never justifies violating a higher-priority functional or accessibility requirement.

1. **Function** — Every interactive control must have a working handler; no dead clicks, mock stubs, or fake placeholder boxes.
2. **Legibility & Accessibility** — WCAG AA contrast (4.5:1 body text, 3:1 large text and UI boundaries), visible keyboard focus rings (`focus-visible`), minimum touch targets (`>= 40px` desktop, `>= 44dp/44px` mobile primary touch controls), color-blind-safe redundant text/shape cues, and `prefers-reduced-motion` compliance.
3. **Layout Integrity** — Desktop baseline `1440px` (`900px–1200px` centered container or full-width sidebar layout); mobile baseline `360px–412px` single-column stack with zero horizontal overflow, clipped text, or wrapped single-line controls.
4. **Spatial & Typographic Math** — Outer container padding `>=` inner child gap (minimum `16px/16dp` outer padding). Button horizontal padding roughly `2×` vertical (`py-2 px-4`). Nested corner radius math: `r_inner = r_outer - padding`.
5. **Aesthetic Direction** — Domain-native visual language, restrained 60-30-10 surface palette, crisp typographic hierarchy, tabular numerals (`tnum`), and zero AI slop.

---

## Available Skills Inventory (Source of Truth)

Every skill bundled into this package corresponds to a real skill available in this Google AI Studio environment:

| Skill | Role in Workflow | Stage(s) |
|---|---|---|
| `frontend-design` | Universal design constitution, anti-slop rules, zero-pill discipline, dual-theme contrast, top bar contract, asset cap, pre-flight checklist | Stages 02, 03, 04, 05, 07, 10 |
| `frontend-design/references/10_mobile_touch_apps.md` | Mobile touch targets, thumb-zone navigation, single-column focus, keyboard safety, native Android/Compose ergonomics | Stages 04, 05, 07, 08 |
| `frontend-design/references/3_saas_dashboard.md` | Dense operational dashboard layout, tabular numerals, single-boundary cards, calm status semantics, clear KPI hierarchy | Stages 03, 04, 05, 07 |
| `frontend-design/references/*` (all 10 domain guides) | Domain routing for e-commerce, landing/marketing, SaaS dashboards, 2D games, 3D spatial, educational sims, portfolios, science/biotech, museum/editorial, mobile touch | Stage 02, Stage 05 |
| `image-generation` (and `frontend-design` §3) | Photographic/raster asset planning, aspect ratio matching, prompt discipline, max 6-call platform cap, honest fallback to typography/vector | Stage 06 |
| `figma-import` | Porting attached Figma PNG screenshots + React/Tailwind reference specs faithfully into the target framework | Stage 01, Stage 05 |
| `shadcn-ui` | Optional web-only component scaffolding (never applied unless explicitly requested for web) | Stage 07 (Web only) |
| `focus-mode` | Precision CSS-selector or element-scoped UI refinement without rewriting unrelated code | Stage 07, Stage 09 |
| `threejs` | 3D/WebGL/WebGPU spatial scenes, lighting, PBR materials, resource disposal, frame budgeting (when 3D is requested) | Stage 06/07 (Optional) |
| `pwa-integration` | Installable web app manifest, maskable icons, offline caching, iOS PNG touch icon rules (web apps only) | Stage 08/09 (Web only) |
| `applet-seo` | Branded `<title>`, meta descriptions, OpenGraph/Twitter cards, JSON-LD structured data (web apps only) | Stage 09 (Web only) |
| `computer-use` | Headless Chromium visual verification, accessibility snapshots, console/network audit, screenshots | Stage 09, Stage 10 |

---

## Core Quality Standards (Applied Across Every Stage)

### 1. Visual Quality & Anti-Slop Rules
- **Zero-Pill Discipline:** Never wrap static metadata (dates, tags, categories, purity bands, counts, certificate indicators) in bordered pill capsules or colored candy chips. Render static metadata as quiet unboxed text with typographic separators (`·`, `/`, `-`). Reserve rounded chip/button containers exclusively for **interactive controls** with real click handlers (filters, segmented tabs, toggles).
- **No Badge Sandwich:** Cards lead with the primary title or a quiet 1-line sentence-case kicker—never stacked pill badges.
- **No Decorative Status Dots:** Do not place glowing or pulsing colored circles next to greetings, headers, or section titles unless tied to an actual live real-time stream.
- **No Mechanical Pseudo-Technical Clutter:** Ban code-comment prefixes (`// 01`, `>_`), `UPPER_SNAKE_CASE` labels, fake telemetry IDs, and gratuitous `ALL CAPS` micro-labels. Use natural sentence case or clean editorial numbering (`01. Customer`, `02. Ornament`).
- **No Sparkle / Purple-Gradient Clichés:** Avoid generic purple-pink gradients, neon glows on dark backgrounds, and arbitrary sparkle icons unless domain-authentic.

### 2. Color, Surface & Dual-Theme Standards
- Follow the **60-30-10 rule**: 60% calm background canvas, 30% elevated container surfaces separated by clear luminance delta, 10% purposeful brand/semantic accents.
- **Single-Boundary Elevation:** Never combine a thick shadow/tonal elevation AND a `1px/1dp` border on the same card surface. Choose either one hairline border with zero tonal elevation, OR clean tonal separation without a border.
- **Dual-Theme Discipline:** Light and dark themes must be independently tuned (never naive color inversion). In dark mode avoid pure `#000000` black + `#FFFFFF` glare (use deep charcoal like `#0B0F14` canvas, `#131922` surface, `#F1F5F9` ink). In light mode use soft cool canvas (`#F4F6F9`), crisp `#FFFFFF` surface, `#0F172A` ink.
- **Semantic Purity & Status Colors:** Always pair green/amber/red indicators with text labels (e.g., `Sterling`, `Standard`, `Paid`, `Due ₹500`) so color-blind users retain full meaning.

### 3. Typography Standards
- Establish explicit `fontSize`, `lineHeight`, `fontWeight`, and optical `letterSpacing` on every scale step.
- Enable **tabular numerals (`tnum`)** on every number displayed in registers, KPIs, prices, weights, chemical readings, percentages, and charts so vertical columns align cleanly.
- Keep body copy comfortable (`14px–16px` / `13.5sp–15sp`, generous line height `1.4×–1.5×`). Avoid sub-`11sp`/`11px` micro-text.

### 4. Spacing, Shape & Component Consistency
- Base spacing grid: `4dp/4px` increments (`4, 8, 12, 16, 20, 24, 32`).
- Outer screen horizontal padding: minimum `16dp/16px`.
- Consistent nested radii: inner thumbnails, buttons, and rows subtract container padding from outer card radius (`r_inner = r_outer - padding`, minimum `6dp/8dp`).
- Limit icon weight and family to one coherent family (e.g., Material Icons Filled / AutoMirrored in Compose).

### 5. Responsive Design Standards
- **Mobile (`360px–480px`):** Single-column layout, thumb-reachable bottom bar (max 4–5 items) or primary bottom action bar, `>= 44dp` touch targets, `imePadding` / safe-area insets for soft keyboards and system bars.
- **Tablet / Compact Desktop (`768px–1024px`):** Reflow 2-column grids gracefully; preserve readable line lengths (`<= 72ch`).
- **Desktop (`1280px–1440px+`):** Centered `900px–1200px` content column or structured sidebar + workspace split with zero unintended full-bleed stretching of forms or prose.

### 6. Accessibility Requirements
- Contrast `>= 4.5:1` for normal text, `>= 3:1` for large text and essential borders/icons.
- Descriptive `contentDescription` (Compose) or `aria-label` / `alt` (Web) on every icon-only button and non-decorative image; `null` / `aria-hidden` for decorative visuals.
- Keyboard navigation and visible focus rings on web; predictable tab order and logical TalkBack/screen-reader grouping on Android.
- Reduced motion support (`prefers-reduced-motion` on web; subtle short animations `<= 220ms` with no jarring loops on Android).

### 7. Frontend Implementation Standards
- Modular, cohesive components separated from domain logic and data layers.
- Typed state models, explicit loading/empty/error states, zero dead buttons.
- For native Android / Jetpack Compose: Material 3 `ColorScheme` + custom `CompositionLocal` palette (`LocalAssayPalette`), `collectAsStateWithLifecycle()`, Room migrations preserving user data, offline-first design with minimal permissions.
- For Web (React/Vite/Tailwind): Semantic HTML, Tailwind CSS utility tokens, zero inline style hacks, safe JSX bindings.

### 8. Performance Requirements
- Minimize overdraw, deeply nested containers, and unnecessary recompositions/re-renders.
- Downsample and compress camera/gallery photos off the UI thread before saving/displaying.
- Keep animation durations tight (`120ms–250ms` for state transitions; avoid blocking main thread).
- Lazy lists (`LazyColumn` / virtualized rows) for records, customers, and history views.
- Zero unused imports, zero dead assets, zero orphaned dependencies.

### 9. Review & Correction Procedure
1. Execute the stage checklist line by line.
2. Record every defect with **File / Screen**, **Severity** (`Critical`, `Major`, `Minor`), **Violated Rule**, and **Exact Fix**.
3. If ANY `Critical` or `Major` defect remains, mark the stage **`FAIL`**.
4. Fix all failed items strictly within the affected module(s).
5. Re-run the stage review and write a fresh dated result (`PASS` or `FAIL`) inside `PROJECT_DESIGN_PACKAGE/QUALITY_REPORTS/`.
6. Never move to the next stage until the current stage passes.

---

## Sequential 10-Stage Design Pipeline

> **Dependencies Overview:**  
> `01` → `02` → `03` → `04` → `05` → `06` → `07` → `08` → `09` → `10`  
> Each stage has a standalone instruction file inside `PROJECT_DESIGN_PACKAGE/MASTER_SKILLS/`.

### Stage 01 — Discovery, Context & Source Audit
- **Skill File:** `MASTER_SKILLS/stage_01_discovery_and_context.md`
- **Dependencies:** None (Entry stage)
- **Purpose:** Capture exact user goals, platform/framework constraints, core domain workflows, existing features that must be preserved, and real inventory of existing assets/files.
- **Required Inputs:** User brief, existing repo structure, attached Figma files (if any, following `figma-import`), existing resources/manifests.
- **Execution Process:** Inspect project tree, catalog every real screen/component/asset, confirm domain formulas and workflows, document missing assets honestly, draft `PROJECT_CONTEXT.md`.
- **Expected Outputs:** `DOCUMENTATION/PROJECT_CONTEXT.md`, initial `DOCUMENTATION/ASSET_REGISTER.csv`, `QUALITY_REPORTS/stage_01_review.md`.
- **Completion Checklist:** Platform confirmed; core user journeys listed; existing non-negotiable features protected; every existing asset recorded with format & source; missing assets explicitly flagged.
- **Pass / Fail Gate:** `PASS` if scope, target runtime, and real asset inventory are verified without guesswork. `FAIL` if framework assumptions are wrong or fabricated assets are listed.

### Stage 02 — Aesthetic Direction & Domain Skill Routing
- **Skill File:** `MASTER_SKILLS/stage_02_aesthetic_direction.md`
- **Dependencies:** Stage 01 `PASS`
- **Purpose:** Select the right domain-specific design references from the 10 `frontend-design` guides and define a distinctive, authentic visual personality free of generic AI patterns.
- **Required Inputs:** `PROJECT_CONTEXT.md`, domain reference list (`1_ecommerce_retail.md` through `10_mobile_touch_apps.md`).
- **Execution Process:** Pick primary + secondary domain references (e.g., for ChandiLab: `10_mobile_touch_apps.md` + `3_saas_dashboard.md`), define mood, density, light/dark preference, and anti-slop bans tailored to the domain.
- **Expected Outputs:** Domain selection record, aesthetic direction brief, anti-slop guardrail list, `QUALITY_REPORTS/stage_02_review.md`.
- **Completion Checklist:** Primary and secondary references named; generic cliché list banned; brand personality matches real-world users (e.g., bullion testing counter readability).
- **Pass / Fail Gate:** `PASS` if aesthetic choices are grounded in user ergonomics and domain reality. `FAIL` if generic gradients/slop defaults are proposed.

### Stage 03 — Design System & Token Architecture
- **Skill File:** `MASTER_SKILLS/stage_03_design_system_tokens.md`
- **Dependencies:** Stage 02 `PASS`
- **Purpose:** Define reproducible color, surface, semantic, typography, spacing, radius, and elevation tokens for both dark and light themes.
- **Required Inputs:** Aesthetic direction brief, existing theme source (if refactoring).
- **Execution Process:** Build 60-30-10 dark & light palettes, verify contrast ratios, define explicit typography scale with `lineHeight`, optical `letterSpacing`, and `tnum`, formalize `4dp/4px` spacing and nested radius math, enforce single-boundary elevation.
- **Expected Outputs:** `DESIGN_SYSTEM/design_tokens.json`, `DESIGN_SYSTEM/color_and_typography_spec.md`, `DESIGN_SYSTEM/motion_and_elevation_spec.md`, `QUALITY_REPORTS/stage_03_review.md`.
- **Completion Checklist:** Dual themes defined separately; contrast checked; `tnum` applied to numeric styles; single-boundary card elevation rule codified.
- **Pass / Fail Gate:** `PASS` if tokens are complete, contrast-safe, and free of placeholder hexes. `FAIL` if light/dark contrast falls below WCAG AA or typography lacks explicit line height.

### Stage 04 — Information Architecture & Navigation Flow
- **Skill File:** `MASTER_SKILLS/stage_04_information_architecture.md`
- **Dependencies:** Stage 03 `PASS`
- **Purpose:** Organize frequent daily actions vs. occasional management tools into a calm, low-clutter navigation hierarchy and thumb-zone mobile architecture.
- **Required Inputs:** Core workflows from Stage 01, mobile touch rules (`10_mobile_touch_apps.md`).
- **Execution Process:** Separate high-frequency tasks (e.g., `Home`, `Records`, `Customers`, primary `New Test` CTA) from secondary tools placed under a grouped `Menu` with dedicated sub-pages. Define top bar contract, back behavior, modal dialogs, and empty/error states.
- **Expected Outputs:** `UI_SCREENS/screens_inventory.md`, navigation graph, top-bar & bottom-bar contract, `QUALITY_REPORTS/stage_04_review.md`.
- **Completion Checklist:** `<= 4–5` primary nav tabs; secondary tools offloaded to clean sub-pages; single clear primary CTA per view; zero circular or dead routes.
- **Pass / Fail Gate:** `PASS` if a first-time user can complete the primary task in minimal taps with zero navigation clutter. `FAIL` if primary chrome is overcrowded or links lead nowhere.

### Stage 05 — Component Specification & Visual Wireframes
- **Skill File:** `MASTER_SKILLS/stage_05_component_specs.md`
- **Dependencies:** Stage 04 `PASS`
- **Purpose:** Specify reusable UI components, data cards, forms, interactive filter controls, charts, and empty states enforcing zero-pill discipline and Figma fidelity (when Figma inputs exist).
- **Required Inputs:** `design_tokens.json`, `screens_inventory.md`, optional `figma-import` screenshots/reference.
- **Execution Process:** Define anatomy, states (default, active, disabled, loading, error), padding, radius math, touch target sizing, and accessibility labels for every reusable component (`AssayCard`, `PurityBadge`, `PaymentBadge`, charts, dialogs, form steppers).
- **Expected Outputs:** `DESIGN_SYSTEM/component_specs.md`, `COMPONENTS/component_inventory.md`, `QUALITY_REPORTS/stage_05_review.md`.
- **Completion Checklist:** Zero static pill enclosures; interactive filters clearly differentiated; touch targets `>= 44dp` on mobile; charts include legible legends/labels.
- **Pass / Fail Gate:** `PASS` if every screen composes strictly from documented reusable primitives. `FAIL` if components duplicate styling or rely on static pill badges.

### Stage 06 — Visual Assets, Brand Icons & Media Planning
- **Skill File:** `MASTER_SKILLS/stage_06_assets_and_media.md`
- **Dependencies:** Stage 05 `PASS`
- **Purpose:** Collect, verify, audit, and honestly register every real visual asset (logos, icons, fonts, images, illustrations, animations, optional 3D assets via `threejs`).
- **Required Inputs:** Real repository asset files, `image-generation` guidelines (max 6 generated images cap where applicable), icon usage audit.
- **Execution Process:** Copy genuine original assets into `LOGOS/`, `IMAGES/`, `ICONS/`, `ILLUSTRATIONS/`, `FONTS/`, `ANIMATIONS_AND_MOTION/`; run automated icon registry scan; plan aspect-ratio-safe raster slots; explicitly mark missing/unsupplied assets instead of inventing them.
- **Expected Outputs:** Populated asset folders, `ICONS/icon_register.md`, `FONTS/font_spec.md`, `ANIMATIONS_AND_MOTION/motion_spec.md`, updated `DOCUMENTATION/ASSET_REGISTER.csv` & `.md`, `QUALITY_REPORTS/stage_06_review.md`.
- **Completion Checklist:** Every claimed asset exists on disk; no duplicate hashes/filenames; missing assets explicitly labeled; zero placeholder links or fake URLs.
- **Pass / Fail Gate:** `PASS` if the register matches disk contents 100%. `FAIL` if any file is falsely claimed as existing or mismatched in format/purpose.

### Stage 07 — Frontend / UI Implementation
- **Skill File:** `MASTER_SKILLS/stage_07_frontend_implementation.md`
- **Dependencies:** Stage 06 `PASS`
- **Purpose:** Implement or refactor real production UI code using the approved tokens, components, typography, and motion budgets (Compose/Material 3 for Android; React/Tailwind/optional `shadcn-ui` for Web; `focus-mode` for targeted refinements).
- **Required Inputs:** Approved Stage 03–06 artifacts, existing source files.
- **Execution Process:** Update theme tokens first, then shared components, then individual screens/sub-pages. Preserve every business rule, database migration, and real integration. Avoid unrelated refactors.
- **Expected Outputs:** Updated source code (`FRONTEND_SOURCE/source_index.md` updated), `QUALITY_REPORTS/stage_07_review.md`.
- **Completion Checklist:** Theme tokens wired globally; zero hardcoded stray colors/double borders; all handlers wired; zero unused imports introduced; no broken helper calls.
- **Pass / Fail Gate:** `PASS` if implementation compiles/parses cleanly with zero missing references and faithfully reflects Stage 03–05 specs. `FAIL` on dead handlers, unused imports, or broken references.

### Stage 08 — Responsive, Accessibility & Touch Ergonomics Pass
- **Skill File:** `MASTER_SKILLS/stage_08_responsive_and_a11y.md`
- **Dependencies:** Stage 07 `PASS`
- **Purpose:** Audit and refine responsive sizing, keyboard/IME behavior, minimum touch targets, contrast ratios, screen-reader labels, and color-blind safety across form factors.
- **Required Inputs:** Implemented UI code, device baseline matrix (`360px`, `412px`, `768px`, `1440px`).
- **Execution Process:** Verify steppers/buttons `>= 44dp` on mobile, check long-string truncation and wrapping, confirm `imePadding` / safe-area insets, confirm semantic labels accompany every green/amber/red state, check `contentDescription` / `aria-label` coverage.
- **Expected Outputs:** Responsive & a11y fix log inside `QUALITY_REPORTS/stage_08_review.md`.
- **Completion Checklist:** Zero horizontal overflow; `>= 44dp` key mobile controls; WCAG AA contrast verified; color-blind text pairings present; reduced-motion friendly.
- **Pass / Fail Gate:** `PASS` if zero critical layout/a11y blockers remain. `FAIL` on clipping, unreachable buttons, or low-contrast text.

### Stage 09 — Performance, Platform Compliance & Static/Runtime QA
- **Skill File:** `MASTER_SKILLS/stage_09_qa_and_verification.md`
- **Dependencies:** Stage 08 `PASS`
- **Purpose:** Validate code integrity, assets, runtime behavior, SEO/PWA metadata (web apps via `applet-seo` / `pwa-integration`), headless browser screenshots/DOM checks (`computer-use` for web apps), or deep static Kotlin/XML/Manifest audit (native Android when no local SDK is present).
- **Required Inputs:** Complete source tree, manifest, build workflow files.
- **Execution Process:** Run bracket/syntax/import/resource/icon audits; verify workflow YAML and Room migrations; for web apps launch `playwright-cli` checks (desktop + mobile screenshots, console errors, network requests). Clearly disclose any environment limits (e.g., no local Gradle/Android emulator).
- **Expected Outputs:** `QUALITY_REPORTS/CHANDILAB_UI_AUDIT_REPORT.md` (or project audit report), `QUALITY_REPORTS/stage_09_review.md`.
- **Completion Checklist:** 0 syntax/XML/manifest/import errors; no double elevation or stray anti-slop defects; all platform permissions minimal and justified; environment verification limits stated honestly.
- **Pass / Fail Gate:** `PASS` if automated checks return 0 errors and all major defects are resolved. `FAIL` if any crash-prone reference, malformed XML, or missing resource remains.

### Stage 10 — Packaging, Asset Reconciliation & Final Handoff
- **Skill File:** `MASTER_SKILLS/stage_10_qa_and_handoff.md`
- **Dependencies:** Stage 09 `PASS`
- **Purpose:** Bundle, verify, and ship the complete reusable design package, zip archive, updated asset register, README, and concise handoff inventory.
- **Required Inputs:** All artifacts from Stages 01–09, `EXPORTS/` instructions.
- **Execution Process:** Generate ZIP archive (`MASTER_DESIGN_PACKAGE.zip`), test archive integrity (`testzip()`), verify all 14 required subfolders exist, confirm Markdown/JSON/CSV/XML files are readable, scan for missing or duplicated files, output concise inventory.
- **Expected Outputs:** `MASTER_DESIGN_PACKAGE.zip`, final `README.md`, `DOCUMENTATION/ASSET_REGISTER.csv`, `QUALITY_REPORTS/stage_10_review.md`.
- **Completion Checklist:** ZIP passes integrity check; all 14 folders present; zero duplicate asset hashes; every documented file actually exists in ZIP; concise honest summary delivered.
- **Pass / Fail Gate:** `PASS` only when archive verification passes with zero missing or falsely claimed items.

---

## Domain Reference Routing Table (from `frontend-design`)

Select the matching guide(s) during **Stage 02**:

1. `1_ecommerce_retail.md` — Storefronts, product grids, carts, merchandising
2. `2_landing_marketing.md` — Launch pages, editorial hero storytelling, conversion sections
3. `3_saas_dashboard.md` — Operational tools, registers, analytics, tables, KPI clarity (**Active for ChandiLab**)
4. `4_games_2d_casual.md` — Canvas/DOM 2D games, tactile feedback, HUD restraint
5. `5_threejs_3d_spatial.md` — WebGL/WebGPU spatial scenes, lighting, camera controls
6. `6_education_simulations.md` — Interactive labs, calculators, visual explainers
7. `7_portfolio_photography.md` — Curated galleries, typography-forward editorial showcases
8. `8_science_space_biotech.md` — Precision instrumentation, telemetry aesthetics, dark scientific palettes
9. `9_museum_editorial_institutional.md` — Archival institutions, exhibitions, disciplined reading typography
10. `10_mobile_touch_apps.md` — Thumb-zone navigation, single-column focus, touch targets, native ergonomics (**Active for ChandiLab**)

---

## Central Directory Layout (`PROJECT_DESIGN_PACKAGE/`)

```text
PROJECT_DESIGN_PACKAGE/
├── README.md
├── MASTER_Design_and_Frontend_Skill.md
├── MASTER_SKILLS/            # 10 independent stage specs + core constitution references
├── DESIGN_SYSTEM/            # Real tokens JSON, color/type specs, motion & component specs
├── LOGOS/                    # Genuine launcher XMLs + README noting missing PNG/SVG wordmarks
├── IMAGES/                   # Visual slot spec (honestly notes no raster photos supplied)
├── ICONS/                    # Exact Material Icons registry extracted from source
├── ILLUSTRATIONS/            # Explicitly documented as none supplied
├── ANIMATIONS_AND_MOTION/    # Motion timing budget & Compose animation inventory
├── FONTS/                    # Typography spec (honestly notes no .ttf/.otf bundled)
├── COMPONENTS/               # Reusable Compose component inventory
├── UI_SCREENS/               # All 13 ChandiLab screens & navigation flow
├── FRONTEND_SOURCE/          # Index & file manifest of real ChandiLab Kotlin/XML files
├── DOCUMENTATION/            # Project context, AI Studio execution guide, CSV/MD asset register
├── EXPORTS/                  # Export guidance (APK built via GitHub Actions, not bundled)
└── QUALITY_REPORTS/          # QA checklist, review template, real ChandiLab UI audit report
```
