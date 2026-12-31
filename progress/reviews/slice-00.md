# Review request: Slice 00 Foundation and Spikes

**Branch / tag:** `slice-00-foundation`  |  **Commit range:** `680a9bd..fa124fa` (plus this review commit)  |  **Date:** 2026-12-31

## Summary (3 sentences max)
Bootstrapped the multi-module Android project (`:app`, `:designsystem`, `:data`, `:core`) with Gradle 8.11.1, version catalog (`gradle/libs.versions.toml`), Room v1 (`app_meta`, `BundledSQLiteDriver`), Koin DI, UUIDv7 `IdGenerator`, `Clock`, and a Material 3 navigation shell installed on the POCO M2 Pro. Ran spike S01 on the phone, proving FTS5 via raw SQL + triggers on `BundledSQLiteDriver` (10.52 ms p95 vs 1,535.21 ms for `@Fts4`) and 2-hop recursive graph queries (12.07 ms p95). Built and installed S02 (share intake + bundled ML Kit OCR), S03 (exact alarms + `BootReceiver`), and S04 (design gallery); the developer chose the **Sage** palette and product name **Memento**, with full UI polish deferred until core features are built.

## Acceptance criteria
| Criterion | Done? | Evidence |
|---|---|---|
| `./gradlew build` and unit tests pass on a clean checkout | Yes | `.\gradlew.bat build lintDebug` passed (289 tasks) |
| App runs on POCO with chosen theme in light & dark | Yes | Installed on `POCO M2 Pro - 12`; light/dark + 130% font scale verified by developer |
| `COMMANDS.md` and `DEPENDENCIES.md` complete | Yes | Filled in `progress/COMMANDS.md` and `docs/DEPENDENCIES.md` |
| Migration harness + S01 v1→v2 + FTS5 + 2-hop benchmark | Yes | `:data:connectedDebugAndroidTest` (2/2) + `spikes/S01` `S01BenchmarkTest` (3/3) passed on POCO |
| `:core` has no `android.*` imports | Yes | `NoAndroidImportsTest` in `:core:test` |
| S02 WhatsApp share + OCR | Partial | WhatsApp image+caption & OCR verified on POCO; Instagram/browser/10-poster timing table deferred to F12 |
| S03 MIUI reminders | Partial | +1 min exact alarm notification fired on POCO; full reboot/Autostart/+60m matrix deferred to F10 |
| S04 look & name chosen | Yes | Sage (`#1B6B5A`) + **Memento** recorded in `docs/spikes/S04-design-tokens.md` |

## Deviations from the feature file or ADRs (and why)
- **Gradle shell created from scratch (Option A):** No Android Studio shell existed in the repo yet, so the standard Kotlin DSL multi-module structure and Gradle 8.11.1 wrapper were created directly.
- **Room 2.7.1 + `sqlite-bundled` 2.5.1 + `kotlinx-serialization-json` 1.7.3:** Room 2.8.5 hit a KSP `FieldBundle$$serializer` `AbstractMethodError` with Kotlin 2.1.20; Room 2.7.1 works cleanly.
- **S02 / S03 partial matrices:** Developer verified WhatsApp image+caption/OCR and +1 min alarm on the POCO; remaining long-running matrix cells (reboot, +60m, Instagram/browser, 10-poster timing) are deferred to F10/F12.
- **S04 UI polish:** Deferred by developer until core features are built; `:designsystem` has the Sage Material 3 tokens and `DesignGalleryScreen`.

## New decisions that need an ADR
- None required; **ADR-0003** already anticipated choosing FTS5 via raw SQL on `BundledSQLiteDriver` if Room `@Fts4` was slower or FTS5 was unavailable via `@Fts`.

## Measurements
| Metric | Target | Result | Device |
|---|---|---|---|
| Insert 10k notes + 20k relations | — | 3,455.6 ms | POCO M2 Pro (Android 12) |
| FTS5 search p95 (10k notes) | < 200 ms | **10.52 ms** (max 11.25 ms) | POCO M2 Pro (Android 12) |
| FTS4 search p95 (10k notes) | < 200 ms | 1,535.21 ms (max 1,610.96 ms) | POCO M2 Pro (Android 12) |
| 2-hop neighbors p95 (20k relations) | < 100 ms | **12.07 ms** (max 13.14 ms) | POCO M2 Pro (Android 12) |
| DB size at 10k notes + 20k relations | — | 17.32 MB | POCO M2 Pro (Android 12) |

## Risks and doubts (where I am least sure)
- Full MIUI background/reboot behavior (+60 min, Autostart off vs on, battery saver) is not yet tested on this POCO M2 Pro; we will need the full matrix before F10.
- Gallery tab (`Gallery`) is temporarily in `LifeOsShell.kt` for S04; should be removed or moved behind a debug/settings entry before F01 ships.

## Questions for Claude (numbered, specific)
1. Are you happy with using raw SQL + SQLite triggers on `BundledSQLiteDriver` for `notes_fts5` in Slice 01 (F01/F02) given the 10.52 ms vs 1,535.21 ms S01 result, or do you want any extra wrapper/test around trigger sync?
2. Is it okay to defer the remaining S02 (Instagram/browser/10-poster) and S03 (reboot/Autostart/+60m) matrix cells to F12 and F10, or should we complete them before starting Slice 01?

## Where to look first (5 to 10 files, one line each)
- [gradle/libs.versions.toml](file:///e:/git_repos/memento/gradle/libs.versions.toml) — pinned AGP, Kotlin, Room 2.7.1, Compose BOM, Koin, Coroutines versions.
- [core/src/main/kotlin/com/lifeos/core/id/IdGenerator.kt](file:///e:/git_repos/memento/core/src/main/kotlin/com/lifeos/core/id/IdGenerator.kt) — monotonic UUIDv7 generator.
- [core/src/test/kotlin/com/lifeos/core/NoAndroidImportsTest.kt](file:///e:/git_repos/memento/core/src/test/kotlin/com/lifeos/core/NoAndroidImportsTest.kt) — enforces pure-Kotlin `:core`.
- [data/src/main/kotlin/com/lifeos/data/db/LifeOsDatabase.kt](file:///e:/git_repos/memento/data/src/main/kotlin/com/lifeos/data/db/LifeOsDatabase.kt) — Room v1 with `BundledSQLiteDriver`.
- [data/src/androidTest/kotlin/com/lifeos/data/DatabaseAndMigrationTest.kt](file:///e:/git_repos/memento/data/src/androidTest/kotlin/com/lifeos/data/DatabaseAndMigrationTest.kt) — on-device DB + migration harness test.
- [designsystem/src/main/kotlin/com/lifeos/designsystem/theme/Theme.kt](file:///e:/git_repos/memento/designsystem/src/main/kotlin/com/lifeos/designsystem/theme/Theme.kt) — Sage Material 3 light/dark theme.
- [app/src/main/kotlin/com/lifeos/app/ui/LifeOsShell.kt](file:///e:/git_repos/memento/app/src/main/kotlin/com/lifeos/app/ui/LifeOsShell.kt) — navigation shell + DB recovery stub.
- [spikes/S01/app/src/androidTest/kotlin/com/lifeos/spike/s01/S01BenchmarkTest.kt](file:///e:/git_repos/memento/spikes/S01/app/src/androidTest/kotlin/com/lifeos/spike/s01/S01BenchmarkTest.kt) — FTS4 vs FTS5, v1→v2 migration + backup, 2-hop benchmark.

## Friction reported by the developer this week
- None reported yet.
