# Mobile Touch Apps Reference (Active for ChandiLab)

Source: `frontend-design/references/10_mobile_touch_apps.md`.

- **Minimum Touch Targets:** `>= 44dp` (Android) / `>= 44px` (web mobile) for primary buttons, steppers, icon actions, and list rows.
- **Thumb-Zone Navigation:** Bottom bar with `<= 4–5` clear destinations; high-frequency creation CTA positioned near thumb reach.
- **Single-Column Focus:** Prefer clean stacked single-column cards (`16dp` outer padding) on `360dp–412dp` phones instead of cramped multi-column micro-grids.
- **Keyboard & IME Safety:** Wrap long entry forms in scrollable containers with `imePadding()` / bottom action bar clearance so submit buttons remain accessible when numeric keypads open.
- **Offline Clarity & Restraint:** Present calm offline reassurance once (e.g., quiet footer caption in `MenuScreen`) without repeating status banners on every card.
