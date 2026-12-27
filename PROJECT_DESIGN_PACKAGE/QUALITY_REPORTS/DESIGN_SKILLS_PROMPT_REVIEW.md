# ChandiLab Design Critique, Council Verdict & WCAG 2.2 Audit

Applied from attached prompt: **`design-skills-prompt_17aa7c58.md`** (Steps 2, 3, 4, 5, 8, and 11).

---

## Step 3 — Design Critique & Krug's Five Checks

- **Context:** Silver assay lab operator working at a busy shop counter on an Android phone (often one-handed, dark workshop or bright daylight). Core job: run a Sikaa titration (`Touch = (sikaa * testWeightG) / chemicalReading`), keep the test sample weight (Test Only `2.5–3.0 g` vs. Certificate `4.5–5.0 g`), save a certificate photo, and send it to the customer's WhatsApp.
- **Five-second scan (`HomeScreen`):** Clear lab identity + silver rate top row, period selector (`Today`, `This Month`, `All Time`), one dominant blue summary hero card (samples, retained silver earnings, fine silver, net profit), optional dues alert, 14-day trend sparkline, and recent test rows.
- **Krug's five checks:**
  1. *Can users scan it?* Yes — unboxed metadata, tabular numerals (`tnum`), single hero card.
  2. *Pick the right option without thinking?* Yes — secondary tools live inside `Menu` leaving 4 primary tabs (`Home`, `Records`, `Customers`, `Menu`) + `New Test`.
  3. *Is it self-evident?* Yes — button labels now state actions directly (`Take & send certificate`, `Select date`).
  4. *Do they know where they are?* Yes — active tab + TopAppBar titles with labeled Back buttons.
  5. *Does it respect them?* Yes — offline private storage, no fake telemetry, no nag banners.

---

## Step 4 — Design Council (Five Lenses)

1. **Jony Ive (Material truth):** The hero card uses deep indigo/gold reflecting bullion assay craft; the PDF header preview in `SettingsScreen` intentionally keeps fixed white print-paper tones so it matches the exported PDF honestly.
2. **Dieter Rams (Honest restraint):** Removed the generic `AutoAwesome` sparkle icon (`BusinessToolsScreens.kt`), decorative dots, boxed static pills, and redundant `HomeScreen` shortcut tiles.
3. **Zaha Hadid (Fluid space):** Consistent `16dp` outer rhythm, single-boundary `1dp` hairline cards (`tonalElevation = 0.dp`), smooth `animateFloatAsState` retained-silver progress bar.
4. **Bjarke Ingels (Pragmatic delight):** Kept-sample earnings appear right inside the summary hero and each row; certificate capture flows directly to WhatsApp sharing.
5. **Don Norman (Mental model):** Labeled Back/Close/Edit/Delete buttons for assistive tech, clear active verb CTAs (`Select date`, `Take & send certificate`), and `44dp` thumb-safe touch targets (`CustomersScreen` Call button & `NewTestScreen` pieces stepper).

**Panel verdict:**  
- *Most helpful change:* Fixing Dark `primary`/`error` foreground contrast (`#0B1220` on `#60A5FA` = `7.36:1` AAA; `#2A0808` on `#F26666` = `6.04:1` AA) and raising input `outline` contrast past `3:1`.  
- *Strength to keep:* Calm 4-tab layout with single-boundary hairline cards and tabular numerals (`tnum`) throughout the silver register.

---

## Step 5 — WCAG 2.2 Accessibility Audit (Before → After)

| Criterion | Issue Found | Severity | Fix Applied | Verified Ratio / Status |
|---|---|---|---|---|
| 1.4.3 Contrast (Minimum) | Dark `onPrimary` white on `#4A7DF7` button (`3.77:1`) | Blocks/Hard (AA) | Dark `primary = #60A5FA`, `onPrimary = #0B1220` | **`7.36:1` (AAA)** |
| 1.4.3 Contrast (Minimum) | Dark `onError` white on `#F26666` & `MenuScreen` dues badge (`3.06:1`) | Hard (AA) | Dark `onError = #2A0808`; `MenuScreen` badge uses `onError` | **`6.04:1` (AA)** |
| 1.4.3 Contrast (Minimum) | Light `gold` `#9E6904` on `#FCF4E3` (`4.29:1`) | Hard (AA) | Deepened Light `gold` to `#8F5B02` | **`5.24:1` (AA)** |
| 1.4.3 Contrast (Minimum) | Light `purityGreen` `#15803D` on `#E8F5ED` (`4.47:1`) | Hard (AA) | Deepened Light `purityGreen` to `#146C34` | **`5.80:1` (AA)** |
| 1.4.11 Non-text Contrast | Dark `outline` `#303B4A` (`1.55:1`) & Light `outline` `#CBD5E1` (`1.48:1`) | Hard (AA) | Dark `outline = #5D6E84` (`3.39:1`), Light `outline = #738297` (`3.91:1`) | **Both `>= 3:1` (AA)** |
| 2.5.8 Target Size (Enhanced) | `CustomersScreen` Call button `36.dp` | Hard (Mobile) | Enlarged to `44.dp` (`12.dp` radius) | **>= 44dp** |
| 4.1.2 Name, Role, Value | 7 `IconButton` icons had `contentDescription = null` | Hard (A11y) | Added `"Back"`, `"Clear search"`, `"Edit expense"`, `"Delete expense"` | **0 unlabeled IconButtons** |

---

## Step 8 & Step 11 — Design Systems & Specialist Fixes

- **Design Systems (`Theme.kt` → `HomeScreen.kt`):** Promoted `heroInk`, `heroMuted`, `heroGold`, `heroPositive`, and `heroNegative` to `AssayPalette`, removing all `10` raw `Color(0x...)` literals from `HomeScreen.kt`.
- **Content Strategist:** Changed generic `Text("OK")` → `Text("Select date")` (`CommonComponents.kt`) and arrow-appended `Capture Certificate → Send on WhatsApp` → `Take & send certificate` (`SampleDetailScreen.kt`).
- **Craft / Typography:** Standardized metadata separators to middle dot (`·`) across `HomeScreen.kt` and `SettingsScreen.kt`.
- **Visual Restraint:** Replaced `Icons.Default.AutoAwesome` sparkle icon in `BusinessToolsScreens.kt` with `Icons.Default.TrendingUp`.

*Note: Ratios above are calculated directly from Theme.kt sRGB hex values (rule-based WCAG 2.2 luminance formula). Panel opinions in Step 4 are design judgments. Local Gradle/emulator visual testing is unavailable in this container.*
