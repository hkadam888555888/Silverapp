# Master Quality Assurance Checklist

- [ ] **Visual Quality:** Clean hierarchy, zero AI slop, no purple gradients/sparkle clichés, domain-authentic palette.
- [ ] **Layout Consistency:** Consistent `16dp/16px` outer padding, single-boundary cards (`border` OR `elevation`, never both), nested radii math respected.
- [ ] **Typography:** Explicit line heights, optical letter-spacing, `tnum` tabular numerals on all metrics/tables/currency, natural sentence case.
- [ ] **Colors & Dual Theme:** Independent light & dark 60-30-10 surfaces, WCAG AA contrast (`>= 4.5:1` body, `>= 3:1` large/UI), color-blind-safe text labels.
- [ ] **Spacing:** `4dp/4px` grid rhythm; outer padding `>=` inner child gap.
- [ ] **Component Consistency:** Zero static pill enclosures; interactive filters clearly differentiated; shared primitives reused.
- [ ] **Responsive Behavior:** Clean reflow across `360px`, `412px`, `768px`, `1440px`; zero clipping/overflow; `imePadding` for forms.
- [ ] **Accessibility:** Touch targets `>= 44dp` mobile (`>= 40px` desktop), `contentDescription` / `aria-label` on icon buttons, keyboard focus rings (web), reduced motion.
- [ ] **Frontend Functionality:** Every control wired, empty/error states present, domain formulas & migrations preserved.
- [ ] **Performance:** Lazy lists, tight animations (`150ms–220ms`), downsampled photos, zero unused imports or dead assets.
- [ ] **Asset Organization:** All 14 folders populated honestly, zero duplicate hashes, missing assets flagged in `ASSET_REGISTER.csv`.
