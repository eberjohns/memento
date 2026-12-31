# ADR-0014: Android stack defaults

Status: accepted

## Context
Need a small mainstream set of libraries the coding agent knows well.

## Decision
Jetpack Compose + Material 3, Navigation Compose, ViewModel + StateFlow, Room (bundled SQLite), Koin for DI (simple and Kotlin Multiplatform friendly), kotlinx-serialization, coroutines + Flow, WorkManager, AlarmManager, ML Kit text recognition. Versions pinned in `gradle/libs.versions.toml`.

## Consequences
Common choices with good documentation. Revisit only through a new ADR.

## Alternatives considered
Hilt (heavier annotation setup, Android-only); other DI or navigation libraries.
