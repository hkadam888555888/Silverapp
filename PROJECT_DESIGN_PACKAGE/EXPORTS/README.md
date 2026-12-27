# Exports

## Build & Distribution Notes
- **Release / Debug APK:** Built automatically via GitHub Actions (`/.github/workflows/build-apk.yml`), NOT bundled in this design package because this container does not include Android SDK / Gradle.
- **CSV & PDF Exports (Runtime):** Generated offline inside ChandiLab on-device via `CsvExporter.kt` and `PdfReportGenerator.kt`.
