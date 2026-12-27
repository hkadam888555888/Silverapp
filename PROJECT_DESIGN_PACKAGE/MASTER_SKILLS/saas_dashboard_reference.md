# Operational Dashboard & Register Reference (Active for ChandiLab)

Source: `frontend-design/references/3_saas_dashboard.md`.

- **Tabular Numerals Everywhere:** KPIs, rupees, grams, Sikaa readings, and touch percentages must use `fontFeatureSettings = "tnum"` so figures align vertically without jitter.
- **Calm Hero Hierarchy:** One primary headline summary card per dashboard showing today's core metrics (tests run, kept silver earnings, fees/dues).
- **Single-Boundary Cards:** Use crisp `1dp` hairline border with `tonalElevation = 0.dp` (no doubled shadow + stroke).
- **High-Signal Rows:** Each list row prioritizes Title / Name, Purity % + Band label, Ornament + Weight, Date, and Payment status—zero wrapped pill clusters.
- **Separate Analytical Sub-Pages:** Offload dense charts, daybook, expenses, dues, and registers into dedicated full-screen routes linked cleanly from `Menu`.
