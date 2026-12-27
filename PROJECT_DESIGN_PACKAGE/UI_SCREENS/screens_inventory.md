# UI Screens & Navigation Architecture

## 4-Tab Bottom Navigation Bar
1. **Home** (`HomeScreen`) — Today summary hero card, silver rate, kept-sample earnings, recent tests, primary New Test action
2. **Records** (`RecordsScreen`) — Full searchable/filterable ledger including `Certificate` quick filter chip & batch export
3. **Customers** (`CustomersScreen` → `CustomerDetailScreen`) — Customer directory, `Sync Phone` bulk import, WhatsApp direct contact
4. **Menu** (`MenuScreen`) — Clean grouped hub (with pending dues badge) linking to dedicated full pages:
   - `AnalyticsScreen` (Business Analytics)
   - `RegisterSummaryScreen` (Daily & Monthly Register)
   - `DuesScreen` (Pending Dues)
   - `ExpensesScreen` (Shop Expenses)
   - `DaybookScreen` (Daily Daybook)
   - `SettingsScreen` (Sikaa defaults, kept-sample presets, backup/restore, PIN lock)

## Dedicated Task & Detail Routes
- `NewTestScreen` — Single Sikaa formula calculator (`Touch = (sikaa * testWeightG) / chemicalReading`), Test Only vs. Certificate kept-weight presets, Contacts picker, Certificate photo capture, post-save WhatsApp share dialog
- `SampleDetailScreen` (+ `FullScreenImageViewer`) — Full assay breakdown, Certificate photo gallery, one-tap WhatsApp resend, PDF share, edit/duplicate/delete
- `PinLockScreen` — Optional local PIN security lock

## Screen Source Inventory
| File | Composable Entry Points |
|---|---|
| `BusinessToolsScreens.kt` | `AnalyticsScreen`, `RegisterSummaryScreen`, `DuesScreen`, `ExpensesScreen`, `DaybookScreen` |
| `CustomersScreen.kt` | `CustomersScreen`, `CustomerDetailScreen` |
| `HomeScreen.kt` | `HomeScreen`, `SampleListRow` |
| `MenuScreen.kt` | `MenuScreen` |
| `NewTestScreen.kt` | `NewTestScreen` |
| `PinLockScreen.kt` | `PinLockScreen` |
| `RecordsScreen.kt` | `RecordsScreen` |
| `SampleDetailScreen.kt` | `SampleDetailScreen`, `FullScreenImageViewer` |
| `SettingsScreen.kt` | `SettingsScreen` |

## Missing Rendered Screenshots
Emulator/device PNG captures of all 13 screens are **MISSING / NOT SUPPLIED** because this container does not include an Android SDK or emulator.
