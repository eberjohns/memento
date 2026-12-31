# Kotlin and Android standards

- **Stack (ADR-0014):** Kotlin, Jetpack Compose with Material 3, Navigation Compose, ViewModel + StateFlow, Room on bundled SQLite, Koin for dependency injection, kotlinx-serialization for JSON, kotlinx-coroutines + Flow, WorkManager and AlarmManager for background work, ML Kit text recognition (on-device). `minSdk = 31`. Look up current stable versions, pin them in `gradle/libs.versions.toml`, justify in `docs/DEPENDENCIES.md`.
- **Layering:** Composable screen -> ViewModel -> use case or repository -> DAO. Composables never touch repositories or DAOs. ViewModels expose immutable `UiState` as `StateFlow`.
- **`core` module is pure Kotlin:** no `android.*` imports. Parser, ranking, recurrence, graph traversal, context-pack builder, detail schemas all live there so they are fast to test on the laptop and reusable for desktop.
- **Time:** use `java.time`. Inject a `Clock` so tests control "now".
- **Coroutines:** no blocking calls on the main thread. Database and file work use `Dispatchers.IO` (Room does this for suspend DAOs). Heavy work (export, hashing, OCR) runs in WorkManager or a background coroutine, never in a Composable.
- **Errors:** repositories return typed results or throw typed exceptions; ViewModels map them to user-friendly state. No empty `catch`.
- **Immutability:** `data class` with `val`; copy to change.
- **Naming and layout:** package by feature (`feature/notes`, `feature/habits`) inside `app`; shared data code in `data`; pure logic in `core`; theme and shared widgets in `designsystem`.
- **Lint and format:** the project's ktlint/detekt (if added) and Android lint must pass; no new warnings introduced.
- **Permissions:** request in context, explain first, handle denial gracefully, never crash. Keep the manifest minimal.
- **Android-specific code** (alarms, share intents, notifications, OCR) sits behind a small Kotlin interface so the rest can be tested with fakes.
- **Dependencies:** add one only when it removes real work; check maintenance and licence; record why.
- **Comments:** explain why. Link the ADR or feature file for non-obvious decisions.
