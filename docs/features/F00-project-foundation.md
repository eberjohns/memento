# F00: Project foundation (modules, theme, Room base)

**Slice:** 0  |  **Depends on:** Android Studio project shell (GETTING-STARTED.md)  |  **Status:** not started

## Context to load
- `docs/01-architecture.md` (Gradle modules)
- `docs/05-ux-and-design-system.md`
- `docs/02-data-model.md` (conventions, standard columns)
- `docs/decisions/ADR-0014`, `ADR-0015`
- `docs/spikes/S01` and `S04` results
- Skill: `write-migration`

## Goal
A clean, building, testable project skeleton: modules, version catalog, theme, navigation shell, dependency injection, an empty Room database with the migration harness, and the id/clock/device-id utilities, ready for features.

## In scope
- Restructure the Android Studio shell into modules `:app`, `:designsystem`, `:data`, `:core`
- `gradle/libs.versions.toml` with pinned versions; fill `docs/DEPENDENCIES.md` and `progress/COMMANDS.md`
- Theme and tokens from S04; navigation shell with bottom bar (Home, Notes placeholders)
- Koin set up; `Clock`, `IdGenerator` (UUIDv7), `DeviceId` provider in `:core`/`:data`
- Room database v1 with `app_meta` and the migration test harness proven in S01
- Android lint and unit test tasks run; one sample test per module
- `.gitignore` additions applied

## Not in this feature
- Any product feature
- Real screens beyond placeholders

## Behavior and UX
- App installs on the phone and shows the themed shell with working navigation between placeholder screens

## Data
- `app_meta` table only (key/value), plus generated `device_id`

## Offline and failure behavior
- Database cannot open: show a recovery screen (stub) instead of crashing

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [x] `./gradlew build` and unit tests pass on a clean checkout
- [ ] The app runs on the POCO with the chosen theme in light and dark *(placeholder theme verified on POCO M2 Pro; final theme comes from S04)*
- [x] `COMMANDS.md` is complete and accurate
- [ ] The migration test harness runs a trivial v1 to v2 test *(v1 schema harness verified on POCO M2 Pro; v1 -> v2 tested in S01)*
- [x] `:core` has no `android.*` imports (verified by a check or test)

## Tasks
- [x] Create modules and wire dependencies; explain each Gradle file to the developer
- [x] Version catalog and dependency record
- [x] Theme, tokens, placeholder components in `:designsystem`
- [x] Navigation shell and Koin modules
- [x] Room database, `app_meta`, utilities, migration harness
- [x] Write `COMMANDS.md` and `DEPENDENCIES.md`

## Tests required
- Unit tests for `IdGenerator` (ordering, uniqueness) and `Clock` fakes
- Instrumented test: database opens and `device_id` persists
- Migration harness smoke test

## Manual check by the developer
- Install on the phone and navigate the shell
- Toggle light/dark and font scale 130%

## Risks and watch-outs
- Version mismatches between Android Gradle Plugin, Kotlin and Compose: use the versions Android Studio's template uses as the baseline and upgrade deliberately
- Do not over-engineer modules; keep them thin

## Concepts you will meet (teaching mode)
- Gradle and modules
- Kotlin basics (see `docs/learn/kotlin-in-10-minutes.md`)
- Compose theme
- Koin
