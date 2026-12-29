# Together

A native Android app for managing shared home life as a couple — meals & groceries, shared calendar, activity idea box, and joint budget tracking.

## Planned Stack

- **UI**: Kotlin, Jetpack Compose, Material 3 (Warm & Cozy light/dark theme)
- **Architecture**: Single-activity MVVM + Unidirectional Data Flow (Coroutines & `StateFlow`, Hilt, Navigation Compose)
- **Backend**: Firebase Auth + Cloud Firestore (offline-first, multi-household schema)
- **Calendar**: Shared Google Calendar sync
- **i18n**: English default (`values/strings.xml`) & French (`values-fr/strings.xml`)

## Documentation

- [Technical Architecture & Implementation Plan](docs/architecture-plan.md)
