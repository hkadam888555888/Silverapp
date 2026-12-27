# Component Design Specifications

- **`AssayCard`**: Single-boundary surface (`tonalElevation = 0.dp`, `BorderStroke(1.dp, cardBorder)`, `RoundedCornerShape(16.dp)`). Used across Home, Menu, Records, Settings, and Business Tools.
- **`PurityBadge`**: Zero-pill unboxed display rendering high-contrast bold purity `%` followed by quiet band label (`· Sterling`, `· Standard`, etc.). Color-blind safe.
- **`PaymentBadge`**: Zero-pill crisp semantic text (`Paid` in purityGreen, `Due ₹X` in purityRed).
- **`PurityScaleBar`**: Horizontal linear track mapping 0–100% purity with semantic indicator color.
- **`CustomerAvatar`**: Circular monogram tile derived deterministically from customer name across 6 curated hues.
- **`SectionHeader`**: Calm sentence-case title (`onSurface`) with optional right-aligned text action.
- **`KpiTile`**: Compact numeric metric card with `tnum` headline, quiet label, and optional delta trend arrow.
- **`EmptyStateView`**: Centered icon + friendly title + helpful single-line subtitle + optional CTA button.
- **`ConfirmDialog`**: Material 3 modal dialog requiring explicit action for destructive deletes/clears.
- **Interactive Controls vs. Static Metadata:** Filter chips (`Certificate`, payment filters, kept-sample quick weight chips) are interactive controls; dates, counts, rates, and labels (`· Certificate`) remain unboxed text.
