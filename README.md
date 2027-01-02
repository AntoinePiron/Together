# Together

A native Android app for managing shared home life as a couple — meals & groceries, shared calendar, activity idea box, and joint budget tracking.

## Planned Stack

- **UI**: Kotlin, Jetpack Compose, Material 3 (Warm & Cozy light/dark theme)
- **Architecture**: Single-activity MVVM + Unidirectional Data Flow (Phase 0 uses a Compose tab state holder; Coroutines, `StateFlow`, Navigation, and Hilt DI arrive as features are wired in Phases 1+)
- **Backend**: Firebase Auth + Cloud Firestore (offline-first, multi-household schema)
- **Calendar**: Shared Google Calendar sync
- **i18n**: English default (`values/strings.xml`) & French (`values-fr/strings.xml`) with Android 13+ per-app language support

## Development Setup

- Requires **JDK 17+** (compilation targets `jvmToolchain(17)`) and **Android SDK Platform 36** (`sdk.dir` configured in gitignored `local.properties`).
- Run unit tests and build debug APK:
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
- Verify R8 minified release build:
  ```bash
  ./gradlew assembleRelease
  ```
- Firebase is **not** wired yet in Phase 0, so the project builds cleanly without `google-services.json`.

## Documentation

- [Technical Architecture & Implementation Plan](docs/architecture-plan.md)
