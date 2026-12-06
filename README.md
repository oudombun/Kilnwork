<p align="left">
  <img src="docs/assets/kilnwork_icon.png" alt="Kilnwork" width="64" />
</p>

# Kilnwork

[![Android Release](https://github.com/oudombun/Kilnwork/actions/workflows/release.yml/badge.svg)](https://github.com/oudombun/Kilnwork/actions/workflows/release.yml)

Offline focus timer and session tracker for Android.

## Screenshots

<p align="center">
  <img src="docs/assets/screenshot_focus.jpg" alt="Focus Timer" width="160" />
  <img src="docs/assets/screenshot_break.jpg" alt="Break Mode" width="160" />
  <img src="docs/assets/screenshot_insights.jpg" alt="Insights Heatmap" width="160" />
  <img src="docs/assets/screenshot_sessions.jpg" alt="Recent Sessions" width="160" />
  <img src="docs/assets/screenshot_categories.jpg" alt="Custom Categories" width="160" />
</p>

## Features

- UI built with Jetpack Compose, Material 3, and custom `Canvas` (timer ring, 12-week heatmap, 7-day chart)
- Navigation with Jetpack Navigation 3 (`1.2.2`)
- Encrypted local storage using Jetpack DataStore, `datastore-tink` (`1.3.0`), and Android Keystore
- Offline persistence with Room (`MIGRATION_1_2` and schema export)
- Background timer via `specialUse` Foreground Service with live countdown notification controls
- Daily reminders scheduled with WorkManager and `@HiltWorker`
- Hilt DI, Kotlin 2.2, KSP, Target SDK 36, and GitHub Actions signed release builds

## Project Structure

```text
com.oudombun.kilnwork/
├── core/
│   ├── common/
│   ├── model/
│   ├── datastore/
│   ├── database/
│   ├── data/
│   ├── designsystem/
│   └── notifications/
├── service/
├── worker/
├── navigation/
└── feature/
    ├── timer/
    ├── categories/
    ├── insights/
    └── settings/
```

## License

Copyright 2026 Bun Monyoudom — licensed under the [Apache License 2.0](LICENSE).
