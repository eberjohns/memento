# Learning log

The agent appends a line whenever a new concept appears (teaching mode). Read it to review what you have met; ask "explain X" any time.

| Date | Concept | Where in the code | Exercise tried |
|---|---|---|---|
| 2026-12-31 | Gradle and modules (`:app`, `:designsystem`, `:data`, `:core`) | `settings.gradle.kts`, `*/build.gradle.kts` | |
| 2026-12-31 | Version catalog (`libs.versions.toml`) | `gradle/libs.versions.toml` | |
| 2026-12-31 | Pure Kotlin module + `Clock` / `IdGenerator` (UUIDv7) | `core/src/main/kotlin/com/lifeos/core/` | |
| 2026-12-31 | Room database + `BundledSQLiteDriver` + schema export | `data/src/main/kotlin/com/lifeos/data/db/` | |
| 2026-12-31 | Compose Material 3 theme (`LifeOsTheme`) | `designsystem/src/main/kotlin/com/lifeos/designsystem/theme/Theme.kt` | |
| 2026-12-31 | Koin dependency injection (`startKoin`, `module`) | `LifeOsApplication.kt`, `DataModule.kt`, `AppModule.kt` | |
| 2026-12-31 | Navigation Compose (`NavHost`, `NavigationBar`) | `app/src/main/kotlin/com/lifeos/app/ui/LifeOsShell.kt` | |
| 2026-12-31 | ViewModel + `StateFlow` + `collectAsStateWithLifecycle` | `app/.../feature/home/HomeViewModel.kt`, `HomeScreen.kt` | |
| 2026-12-31 | Draft autosave (`DraftStore`) | `SharedPrefsDraftStore.kt` | |
