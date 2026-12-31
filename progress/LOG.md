# Dev log (append-only)

Format per session:
```
## YYYY-MM-DD HH:MM  Slice NN  <short title>
Plan: ...
Done: ...
Evidence: <test names / command output / screenshot paths>
Decisions: ...
Next: ...
```

---


## 2026-12-31 12:30  Slice 00  Session start (F00: Project foundation)
Plan:
- Set up `slice-00-foundation` branch, `.gitignore`, and `gradle/libs.versions.toml`
- Create multi-module Gradle structure (`:app`, `:designsystem`, `:data`, `:core`)
- Implement `:core` utilities (`IdGenerator` UUIDv7, `Clock`, `DeviceId`) + unit tests + no-android-imports check
- Implement `:data` Room v1 (`app_meta`, bundled SQLite driver), `DeviceIdProvider`, Koin wiring, and migration test harness
- Implement `:designsystem` placeholder Material 3 theme (light/dark) and `:app` navigation shell (Home, Notes) + DB recovery stub
- Fill `docs/DEPENDENCIES.md` and `progress/COMMANDS.md`; run `./gradlew build` and unit tests
- Commit in small steps, push, and update `progress/LOG.md` and `progress/LEARNING.md`

## 2026-12-31 13:38  Slice 00  F00 Project foundation complete (pending phone run)
Done:
- Created Gradle wrapper (8.11.1), `gradle/libs.versions.toml`, `settings.gradle.kts`, root `build.gradle.kts`, and modules `:core`, `:data`, `:designsystem`, `:app`
- Implemented `:core` (`Clock`, `SystemClock`, `IdGenerator`, `UuidV7Generator`, `DeviceIdProvider`) + unit tests + `NoAndroidImportsTest`
- Implemented `:data` (`LifeOsDatabase` v1 with `BundledSQLiteDriver`, `AppMetaEntity`, `AppMetaDao`, `RoomDeviceIdProvider`, `dataModule`, schema export to `data/schemas/`, and `DatabaseAndMigrationTest` instrumented tests)
- Implemented `:designsystem` (`LifeOsTheme` placeholder light/dark Material 3 theme, `PlaceholderBanner`) + smoke test
- Implemented `:app` (`LifeOsApplication`, `MainActivity`, `LifeOsShell` with Home/Notes bottom navigation, `DatabaseRecoveryScreen` stub) + smoke test
- Filled `docs/DEPENDENCIES.md` and `progress/COMMANDS.md`
Evidence:
- `.\gradlew.bat build lintDebug --console=plain`: `BUILD SUCCESSFUL in 16m 33s` (289 actionable tasks: `:core:test`, `:data:test`, `:designsystem:test`, `:app:test`, `lintDebug`, `assembleDebug`, `assembleRelease` all passed)
Decisions:
- Used AGP 8.10.0 + Gradle 8.11.1 + Kotlin 2.1.20 + KSP 2.1.20-1.0.31 + Compose BOM 2025.05.00 + Navigation 2.9.0 to match local Android SDK 36
- Pinned Room 2.7.1 + SQLite Bundled 2.5.1 + kotlinx-serialization-json 1.7.3 (Room 2.8.5 hit a KSP `FieldBundle$$serializer` `AbstractMethodError` with Kotlin 2.1.20)
Next:
- Developer to install & run on POCO phone (`.\gradlew.bat installDebug` and `.\gradlew.bat connectedAndroidTest`), then start spikes (`docs/spikes/S01`..`S04`)

## 2026-12-31 16:30  Slice 00  F00 On-device verification on POCO M2 Pro
Done:
- Fixed `DatabaseAndMigrationTest` for Room 2.7.1 `MigrationTestHelper` with `BundledSQLiteDriver()` and `kotlinx-coroutines-test`
Evidence:
- `.\gradlew.bat installDebug`: installed on `POCO M2 Pro - 12`; Home and Notes screens verified by developer
- `.\gradlew.bat connectedAndroidTest`: `Starting 2 tests on POCO M2 Pro - 12`, `Finished 2 tests on POCO M2 Pro - 12`, `BUILD SUCCESSFUL in 21s`
Next:
- Run spikes `S01-room-fts-migrations.md`, `S02-share-and-poster-ocr.md`, `S03-reminders-on-miui.md`, `S04-design-tokens.md`

## 2026-12-31 16:37  Slice 00  Spike S01 complete on POCO M2 Pro
Done:
- Built standalone `spikes/S01/` project and ran `S01BenchmarkTest` on `POCO M2 Pro - 12`
Evidence:
- `.\gradlew.bat connectedAndroidTest`: 3/3 tests passed (`BUILD SUCCESSFUL in 1m 36s`)
- `S01_BENCHMARK`: Insert 10k notes + 20k relations: `3455.6 ms`; FTS4 p95: `1535.21 ms`; FTS5 p95: `10.52 ms`; 2-hop neighbors p95: `12.07 ms`; DB size: `17.32 MB`
Decisions:
- Use FTS5 via raw SQL + triggers on `BundledSQLiteDriver` (confirms ADR-0003; well within < 200 ms search and < 100 ms 2-hop budgets)
Next:
- Build `spikes/S02/` (Share intake + ML Kit poster OCR)

## 2026-12-31 16:41  Slice 00  Spikes S02, S03, and S04 installed on POCO M2 Pro
Done:
- Built & installed `spikes/S02/` (Share intake inspector + bundled ML Kit Latin OCR `16.0.1`)
- Built & installed `spikes/S03/` (Exact alarm + `BootReceiver` + MIUI permission shortcuts + event log)
- Built S04 design tokens & `DesignGalleryScreen` in `:designsystem`, wired into **LifeOS** `Gallery` tab, and installed on `POCO M2 Pro - 12`
Evidence:
- `spikes/S02`: `.\gradlew.bat installDebug` passed (`BUILD SUCCESSFUL in 1m 19s`)
- `spikes/S03`: `.\gradlew.bat installDebug` passed (`BUILD SUCCESSFUL in 1m 6s`)
- Root `:designsystem:test :app:test :app:installDebug` passed (`BUILD SUCCESSFUL in 33s`)
Next:
- Developer to test S02 (share from WhatsApp/Instagram/browser + 10 posters offline), S03 (MIUI alarm matrix), and S04 (pick seed palette & product name) on the POCO M2 Pro

## 2026-12-31 16:43  Slice 00  S04 decision recorded
Done:
- Recorded S04 choices: **Sage** (`#1B6B5A`) seed palette and product name **Memento**; final UI polish deferred until core features are built
- Updated `app/src/main/res/values/strings.xml` (`app_name = Memento`) and `docs/spikes/S04-design-tokens.md`
Next:
- Waiting for developer's S02 (share/OCR) and S03 (MIUI reminders) phone test results, then wrap up Slice 00 review (`request-review`).

## 2026-12-31 16:53  Slice 00  Wrap-up and review request
Done:
- Recorded developer's S02 (WhatsApp image+caption & OCR worked) and S03 (+1 min alarm fired) phone test results
- Updated `progress/checklists/slice-00.md`, `progress/ROADMAP.md` (marked Slice 00 `[~]`), and created `progress/reviews/slice-00.md`
Next:
- Developer to send `progress/reviews/slice-00.md` to Claude for Slice 00 checkpoint review; then merge `slice-00-foundation` to `main`, tag `slice-00-done`, and start Slice 01.

## 2026-12-31 17:04  Slice 00  Cleanup, package rename, and closeout
Done:
- Renamed `applicationId`, namespaces, and packages to `com.eberjohns.memento` (leaving `spikes/` untouched), DB file to `memento.db`, backup extension to `.memento`, and `LifeOS` mentions in `docs/` and `prompts/` to `Memento`
- Gated the Design Gallery tab in `LifeOsShell` on `BuildConfig.DEBUG`
- Updated `docs/features/F02-search-tags.md` (FTS5 own text copy, I/U/D triggers, fresh + migration creation, rebuild action, `ORDER BY rank` + query plan benchmark) and `docs/features/F03-backup-export-migrations.md` (`VACUUM INTO`/WAL checkpoint, `PRAGMA integrity_check`, version-change-only guard, uncheckpointed WAL test)
- Updated `.agents/skills/request-review/SKILL.md` and `progress/reviews/slice-00.md` to use repo-relative links
- Marked Slice 00 `[x]` in `progress/ROADMAP.md` and updated `progress/CURRENT.md` to Slice 01

## 2026-12-31 17:12  Slice 01  Session start (F01, F02, F03: Capture, Search, Backup)
Plan (0 open items in `progress/FRICTION.md` and `progress/QUESTIONS.md`):
- [F01: Entity, DAO, repository, migration for notes] Add `notes` Room entity (sync columns + `raw_text`), DAO, `NoteRepository` enforcing `raw_text` immutability, v1→v2 migration with pre-migration backup (`VACUUM INTO` / WAL checkpoint + `PRAGMA integrity_check`), and repository/migration tests
- [F01: Capture box and save flow with ViewModel] Build focused capture box on Home + `HomeViewModel` (`StateFlow`), draft autosave/recovery, and recent notes list
- [F01: Notes list, detail/edit, pin] Build Notes screen (pinned first, newest first), note detail/edit screen, and pin toggle
- [F01: Trash and Undo] Add soft delete with 5s+ Undo snackbar, Trash screen (reachable from More) with restore & empty-trash confirmation
- [F02: FTS table and index maintenance, rebuild action] Add `notes_fts` (FTS5 own text copy + I/U/D triggers on fresh install and migration), `tags` + `record_tags` entities/DAOs/repositories, and manual 'Rebuild search index' action
- [F02: Search screen, Tag CRUD, `#tag` entry, 10k benchmark] Build Search screen (`ORDER BY rank` + snippets), tag picker/filter chips, `#tag` suggestion/creation in capture box, and 10,000-note search benchmark + `EXPLAIN QUERY PLAN`
- [F03: Backup/export engine, recovery screen, UI] Write `docs/export-format.md`, build `.memento` zip export/restore + pre-restore backup + recovery screen + Settings backup/restore UI + uncheckpointed WAL & round-trip tests
- [F01/F02/F03: Seed tool, polish, phone check] Add synthetic seed tool (5k/10k notes), verify smooth scroll & startup times on POCO M2 Pro, run `build lintDebug` and `connectedAndroidTest`

## 2026-12-31 17:40  Slice 01  F01, F02, F03 built and verified on POCO M2 Pro
Done:
- **F01:** `notes` Room v2 table + `MIGRATION_1_2` + `PreMigrationBackup` (`VACUUM INTO` + `PRAGMA integrity_check` + version-change guard), `HomeScreen` + `HomeViewModel` + `SharedPrefsDraftStore`, `NotesListScreen`, `NoteDetailScreen` (edit, pin, delete), `TrashScreen` (restore, empty trash) + 10s Undo snackbar, `MoreScreen`, and 5,000-note synthetic seed tool.
- **F02:** `notes_fts` (FTS5 own text copy + I/U/D triggers on fresh install & `MIGRATION_2_3`), `tags` + `record_tags`, `RoomSearchAndTagRepository` (`ORDER BY rank`, `EXPLAIN QUERY PLAN`, `rebuildSearchIndex`), `SearchScreen`, `#tag` capture suggestions, and tag chips on `NoteDetailScreen`.
- **F03:** `docs/export-format.md`, `RoomBackupRepository` (`.memento` zip export/preview/restore with SHA-256 + pre-restore backup), and `BackupScreen` (SAF CreateDocument/OpenDocument + preview dialog).
Evidence:
- `.\gradlew.bat build lintDebug installDebug`: `BUILD SUCCESSFUL` (294 tasks), installed on `POCO M2 Pro - 12`
- `.\gradlew.bat :data:connectedDebugAndroidTest`: **8/8 tests passed** on `POCO M2 Pro - 12` (`DatabaseAndMigrationTest`, `Fts5AndTagTest`, `BackupRepositoryTest`, `SearchBenchmarkTest`)
- `F02_BENCHMARK` on POCO M2 Pro: 10k notes FTS5 `ORDER BY rank` p95 = **75.52 ms** (budget < 200 ms); `EXPLAIN QUERY PLAN`: `SCAN notes_fts VIRTUAL TABLE INDEX 32:M3 ; SEARCH n USING INDEX sqlite_autoindex_notes_1 (id=?)`
Next:
- Developer to test daily capture, search, 5,000-note seed/scroll, and `.memento` backup/restore on the POCO M2 Pro, then review `progress/reviews/slice-01.md`.

## 2026-12-31 19:55  Slice 02 (Pilot v1)  UX/UI upgrade + Memento app icon
Done:
- Added Sage (`#1B6B5A`) adaptive app icon (`ic_launcher`, `ic_launcher_round`, monochrome)
- Upgraded **Home** capture (collapsed `+ Title` chip, `+ Time` chip, haptic save)
- Upgraded **Diary** (450ms debounced auto-save, automatic `- ` bullet continuation on Enter, one-tap `+ HH:mm - ` timestamp bullet)
- Built real **Month Grid Calendar** in **Plan → Calendar** (event dots, Today circle, Selected ring, Agenda filter, `+` FAB with Material 3 `DatePicker` + `TimePicker` + reminder chips)
- Upgraded **Plan → Today** (Habit cards with 7-day momentum dots vs Checklist circular checkboxes with strike-through)
Evidence:
- `.\gradlew.bat build lintDebug`: `BUILD SUCCESSFUL in 1m 20s` (293 tasks)
