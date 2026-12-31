# Review request: Slice 01 Capture, Search, Backup

**Branch / tag:** `slice-01-capture-search-backup`  |  **Commit range:** `f0fc9e2..HEAD`  |  **Date:** 2026-12-31

## Summary (3 sentences max)
Implemented F01 (quick capture on Home with draft autosave, Notes list with pin, Note detail/edit with immutable `raw_text`, Trash with Undo snackbar, and 5k synthetic seed tool), F02 (`notes_fts` FTS5 table holding its own text copy with insert/update/delete triggers on fresh install & `MIGRATION_2_3`, `tags`/`record_tags`, `#tag` capture suggestions, SearchScreen with `ORDER BY rank`, and rebuild action), and F03 (`.memento` zip export/restore with SHA-256 verification, pre-migration & pre-restore `VACUUM INTO` backups with `PRAGMA integrity_check`, and `docs/export-format.md`). All unit tests, lint, and 8 on-device instrumented tests passed on the POCO M2 Pro, including the 10k-note FTS5 `ORDER BY rank` benchmark at 75.52 ms p95.

## Acceptance criteria
| Criterion | Done? | Evidence |
|---|---|---|
| `raw_text` immutable across edits & `rev`/`updated_at`/`device_id` bumped | Yes | `RoomNoteRepositoryTest`, `NotesViewModelsTest`, `BackupRepositoryTest` |
| Pre-migration backup (`VACUUM INTO` + `PRAGMA integrity_check` + version-change guard + uncheckpointed WAL) | Yes | `DatabaseAndMigrationTest.preMigrationBackupCapturesUncheckpointedWalAndPassesIntegrityCheck` (passed on POCO) |
| FTS5 `ORDER BY rank` < 200 ms at 10k notes + `EXPLAIN QUERY PLAN` | Yes | `SearchBenchmarkTest` on POCO: **75.52 ms p95**; plan uses `SCAN notes_fts VIRTUAL TABLE` |
| FTS5 triggers (insert/update/delete/restore) + rebuild + tag rename/soft-delete | Yes | `Fts5AndTagTest` (passed on POCO) |
| `.memento` round trip + corrupt/future archive safety | Yes | `BackupRepositoryTest` (passed on POCO) |
| Daily phone usage, 5k scroll check, cold/warm startup log | Pending developer | Installed on POCO M2 Pro; awaiting developer's manual check |

## Deviations from the feature file or ADRs (and why)
- **FTS5 emoji token test:** SQLite's `unicode61` tokenizer treats emoji (`🚀`) as separators rather than word tokens, so `Fts5AndTagTest` verifies unicode word tokens (`café`) in FTS5 while keeping emoji in `raw_text` and backup round-trip tests.

## New decisions that need an ADR
- None.

## Measurements
| Metric | Target | Result | Device |
|---|---|---|---|
| 10k notes FTS5 `ORDER BY rank` p95 | < 200 ms | **75.52 ms** | POCO M2 Pro (Android 12) |
| Query plan | Uses `notes_fts` | `SCAN notes_fts VIRTUAL TABLE INDEX 32:M3 ; SEARCH n USING INDEX sqlite_autoindex_notes_1 (id=?)` | POCO M2 Pro (Android 12) |

## Risks and doubts (where I am least sure)
- Compose UI tests (`HomeAndTrashUiTest`) are not yet added; ViewModel unit tests and on-device Room/Backup/FTS5 tests cover the logic and persistence.
- `NoteDetailViewModel` and `HomeViewModel` use `combine` with `WhileSubscribed(5_000L)`; tested in unit tests, worth checking feel on the phone during fast navigation.

## Questions for Claude (numbered, specific)
1. Does the `RoomBackupRepository` `VACUUM INTO` pre-restore backup + transaction-wrapped replace look solid, or would you prefer an extra post-restore `PRAGMA integrity_check`?

## Where to look first (5 to 10 files, one line each)
- [data/src/main/kotlin/com/eberjohns/memento/data/db/PreMigrationBackup.kt](data/src/main/kotlin/com/eberjohns/memento/data/db/PreMigrationBackup.kt) — `VACUUM INTO` + `PRAGMA integrity_check` + version-change guard.
- [data/src/main/kotlin/com/eberjohns/memento/data/db/NotesFtsSchema.kt](data/src/main/kotlin/com/eberjohns/memento/data/db/NotesFtsSchema.kt) — FTS5 own-text-copy table, I/U/D triggers, and rebuild helper.
- [data/src/main/kotlin/com/eberjohns/memento/data/db/LifeOsDatabase.kt](data/src/main/kotlin/com/eberjohns/memento/data/db/LifeOsDatabase.kt) — Room v3, `MIGRATION_1_2`, `MIGRATION_2_3`, and `FTS5_CALLBACK`.
- [data/src/main/kotlin/com/eberjohns/memento/data/repository/RoomNoteRepository.kt](data/src/main/kotlin/com/eberjohns/memento/data/repository/RoomNoteRepository.kt) — enforces `raw_text` immutability and sync columns.
- [data/src/main/kotlin/com/eberjohns/memento/data/repository/RoomSearchAndTagRepository.kt](data/src/main/kotlin/com/eberjohns/memento/data/repository/RoomSearchAndTagRepository.kt) — FTS5 `ORDER BY rank`, `EXPLAIN QUERY PLAN`, and tag CRUD.
- [data/src/main/kotlin/com/eberjohns/memento/data/repository/RoomBackupRepository.kt](data/src/main/kotlin/com/eberjohns/memento/data/repository/RoomBackupRepository.kt) — `.memento` zip export/preview/restore with SHA-256.
- [app/src/main/kotlin/com/eberjohns/memento/app/feature/home/HomeScreen.kt](app/src/main/kotlin/com/eberjohns/memento/app/feature/home/HomeScreen.kt) — auto-focused capture box + `#tag` suggestions.
- [app/src/main/kotlin/com/eberjohns/memento/app/feature/backup/BackupScreen.kt](app/src/main/kotlin/com/eberjohns/memento/app/feature/backup/BackupScreen.kt) — SAF backup/restore UI + 5k seed button.

## Friction reported by the developer this week
- None reported yet.
