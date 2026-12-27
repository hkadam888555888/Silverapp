# Project Context — ChandiLab

- **App Name:** ChandiLab — Silver Purity Testing & Business Register
- **Platform:** 100% offline native Android (`Kotlin`, `Jetpack Compose`, `Material 3`, `Room` v2 with lossless `MIGRATION_1_2`, `DataStore`)
- **Build System:** GitHub Actions (`/.github/workflows/build-apk.yml`) — produces APK remotely; no local Android SDK/Gradle in this container.
- **Core Business Logic (MUST PRESERVE):**
  - Single titration formula: **`Touch = (sikaa * testWeightG) / chemicalReading`**
  - Editable kept-sample presets: **Test Only (2.5–3.0 g)** vs. **With Certificate (4.5–5.0 g)** — kept silver weight is the lab's earnings and editable per test
  - Certificate photo capture stored locally in Room (`isCertificate = true`) + direct WhatsApp image/caption share (`com.whatsapp` / `com.whatsapp.w4b`, fallback chooser; Android requires 1 manual tap on Send in WhatsApp)
  - Contact picker (`PickContact()`) + bulk phone contact sync (`READ_CONTACTS`)
  - Minimal permissions (`READ_CONTACTS`, WhatsApp `<queries>`, zero `INTERNET`, zero `CAMERA` permission required via system intent)
  - Clean 4-tab bottom bar (`Home`, `Records`, `Customers`, `Menu`) with separate full sub-pages
