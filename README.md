<p align="left">
  <img src="docs/assets/kilnwork_icon.png" alt="Kilnwork" width="64" />
</p>

# Kilnwork

[![Android Release](https://github.com/oudombun/Kilnwork/actions/workflows/release.yml/badge.svg)](https://github.com/oudombun/Kilnwork/actions/workflows/release.yml)

Deep-work focus timer and habit insights Android app built with **Jetpack Compose**, **Navigation 3**, **DataStore + Google Tink**, **Room**, **Foreground Services**, and **WorkManager**.

## Screenshots

<p align="center">
  <img src="docs/assets/screenshot_focus.jpg" alt="Focus Timer" width="160" />
  <img src="docs/assets/screenshot_break.jpg" alt="Break Mode" width="160" />
  <img src="docs/assets/screenshot_insights.jpg" alt="Insights Heatmap" width="160" />
  <img src="docs/assets/screenshot_sessions.jpg" alt="Recent Sessions" width="160" />
  <img src="docs/assets/screenshot_categories.jpg" alt="Custom Categories" width="160" />
</p>

## Highlights

- **Jetpack Compose & Custom Canvas:** Phase-adaptive breathing countdown dial, calendar-aligned 12-week focus heatmap (weekday & month labels), and tappable 7-day bar chart with a daily goal line across obsidian dark & ceramic light Material 3 themes.
- **Jetpack Navigation 3 (`1.2.2`):** Developer-owned `NavBackStack` with `@Serializable NavKey` routes, `NavDisplay`, preserved top-level tab ViewModels & scroll states, and pushed stack navigation for category management.
- **Encrypted Local Storage (`datastore-tink` `1.3.0`):** Preferences and active timer snapshots encrypted at rest with `AeadSerializer` and Google Tink `AndroidKeysetManager` (AES-256-GCM via Android Keystore), replacing deprecated `EncryptedSharedPreferences`.
- **Android 14–16 Compliant Foreground Timer:** Drift-free `elapsedRealtime()` engine with `specialUse` foreground service, SystemUI Chronometer countdown notification (Pause / Resume / Reset actions), and process-death recovery.
- **Offline-First Room & Reminders:** Room single source of truth (`MIGRATION_1_2`, indexed daily aggregation queries, full CRUD custom categories with color picker) and `@HiltWorker` scheduled daily goal reminders via WorkManager.

## Tech Stack

| Layer | Technologies |
|---|---|
| **Language & Build** | Kotlin 2.2, KSP, Gradle Version Catalog, Target SDK 36 |
| **UI & Navigation** | Jetpack Compose, Material 3, Custom Canvas, Navigation 3 |
| **Architecture** | Single-module feature-packaged Clean Architecture, UDF (`StateFlow`, `Channel` effects) |
| **DI** | Hilt + `HiltWorker` |
| **Persistence & Security** | Room (`Migration`), Jetpack DataStore (`DataStore.Builder`), `datastore-tink` (`AeadSerializer`), Android Keystore |
| **Background Work** | Foreground Service (`specialUse`), WorkManager |
| **CI/CD** | GitHub Actions |

## Project Structure

```text
com.oudombun.kilnwork/
├── core/
│   ├── common/          Dispatcher qualifiers, ApplicationScope, TimeProvider
│   ├── model/           Immutable domain, category & timer models
│   ├── datastore/       DataStore.Builder + datastore-tink AeadSerializer + TinkAeadProvider
│   ├── database/        Room database (v2 + MIGRATION_1_2), entities, DAOs, schema export
│   ├── data/            Offline-first repositories
│   ├── designsystem/    Material 3 themes, typography, reusable cards
│   └── notifications/   Notification channels & Chronometer countdown builder
├── service/             TimerController (StateFlow/SharedFlow), Foreground TimerService
├── worker/              DailyGoalReminderWorker (@HiltWorker), ReminderScheduler
├── navigation/          Navigation 3 NavKeys & KilnworkApp NavDisplay
└── feature/
    ├── timer/           FocusRoute, FocusScreen, FocusViewModel, TimerRingCanvas
    ├── categories/      CategoriesRoute, CategoriesScreen, CategoriesViewModel
    ├── insights/        InsightsRoute, InsightsScreen, InsightsViewModel, FocusHeatmapCanvas
    └── settings/        SettingsRoute, SettingsScreen, SettingsViewModel
```

## Build

```bash
./gradlew assembleDebug
```

## License

Copyright 2026 Bun Monyoudom — licensed under the [Apache License 2.0](LICENSE).
