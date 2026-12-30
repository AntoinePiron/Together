# Together

A native Android app for managing shared home life as a couple — meals & groceries, shared calendar, activity idea box, and joint budget tracking.

## Planned Stack

- **UI**: Kotlin, Jetpack Compose, Material 3 (Warm & Cozy light/dark theme)
- **Architecture**: Single-activity MVVM + Unidirectional Data Flow (Coroutines & `StateFlow`, Navigation 3, planned Hilt DI)
- **Backend**: Firebase Auth + Cloud Firestore (offline-first, multi-household schema)
- **Calendar**: Shared Google Calendar sync
- **i18n**: English default (`values/strings.xml`) & French (`values-fr/strings.xml`) with Android 13+ per-app language support

## Development Setup

- Requires **JDK 21** (or 17) and **Android SDK Platform 36** (`sdk.dir` configured in gitignored `local.properties`).
- Run unit tests and build debug APK:
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
- Firebase is **not** wired yet in Phase 0, so the project builds cleanly without `google-services.json`.

## Documentation

- [Technical Architecture & Implementation Plan](docs/architecture-plan.md)
