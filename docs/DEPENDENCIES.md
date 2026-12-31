# Dependencies

Created in Slice 0. Versions live in `gradle/libs.versions.toml`; this file records why each exists. Re-check licence and maintenance before adding anything.

| Library | Used for | Why this one | Added (slice) |
|---|---|---|---|
| Jetpack Compose BOM + Material 3 + UI | UI toolkit and Material 3 components | Official Android declarative UI stack (ADR-0014) | 0 |
| Navigation Compose (`androidx.navigation:navigation-compose`) | Screen navigation inside `:app` | Standard Compose navigation library (ADR-0014) | 0 |
| Activity Compose + Core KTX + Lifecycle Runtime | `ComponentActivity`, edge-to-edge, lifecycle helpers | Standard AndroidX Compose host | 0 |
| Room (`room-runtime`, `room-ktx`, `room-compiler`, `room-testing`) | Local SQLite database, DAOs, migration tests | Official Android ORM with schema export and migration harness (ADR-0003, ADR-0014) | 0 |
| Bundled SQLite (`androidx.sqlite:sqlite-bundled`) | Consistent SQLite engine across devices | Guarantees identical SQLite + FTS5 behavior on every phone and desktop (ADR-0003) | 0 |
| Koin (`koin-bom`, `koin-core`, `koin-android`, `koin-androidx-compose`) | Dependency injection | Lightweight, Kotlin-first, KMP-ready for later desktop reuse (ADR-0014) | 0 |
| `kotlinx-coroutines` (`core`, `android`, `test`) | Async work, Flows, deterministic coroutine tests | Official Kotlin concurrency library (ADR-0014) | 0 |
| `kotlinx-serialization-json` | Typed JSON serialization for `:core` detail schemas | Official multiplatform Kotlin JSON library (ADR-0014, ADR-0017) | 0 |
| JUnit 4 + AndroidX Test (`ext.junit`, `runner`, `espresso-core`) | Unit tests and on-device instrumented tests | Standard Android/JVM test runners | 0 |
| ML Kit Text Recognition (`com.google.mlkit:text-recognition`) | On-device offline Latin OCR for shared posters | Bundled offline model proven in S02 | 2 (Pilot v1) |

## Toolchain
| Tool | Version |
|---|---|
| Android Studio | Latest stable (using bundled JBR) |
| Android Gradle Plugin | 8.10.0 |
| Gradle | 8.11.1 |
| Kotlin | 2.1.20 (KSP 2.1.20-1.0.31) |
| JDK | 21 (bytecode target 17) |
| compileSdk / targetSdk / minSdk (31) | 36 / 36 / 31 |

## Models and large assets (not in git)
| Asset | Version | Size | Where stored |
|---|---|---|---|
