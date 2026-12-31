# S01: Room, full-text search, and migrations on the phone

**Context to load:** `../02-data-model.md`, `../06-testing-strategy.md`, `../decisions/ADR-0003-room-sqlite-bundled.md`, `../decisions/ADR-0006-ids-and-sync-ready-columns.md`. Skills: `run-spike`, `write-migration`, `explain-concept`.
**Time box:** about 1 day. **Needs:** the phone.

## Question
Does Room with the bundled SQLite driver give us fast full-text search (FTS5, or FTS4 as fallback), working migrations with an automatic backup, and recursive graph queries at realistic size?

## Procedure
1. `spikes/S01/`: a tiny standalone Android project with `notes` (sync columns per the data model) and `relations`, plus an FTS table.
2. Check which full-text module works through Room with the bundled driver (FTS5 and FTS4). Record exactly what configuration was needed.
3. Schema v1 to v2 (add a nullable column) with the migration test and the pre-migration backup copy from the `write-migration` skill.
4. Seed 10,000 synthetic notes (avg 300 chars, a few 20k) and 20,000 relations. Measure insert time, search time (prefix, phrase), and a 2-hop `neighbors` recursive query, on the phone.
5. Confirm UUIDv7 generation (library or small own implementation) and a test that enforces `raw_text` immutability in a repository.

## Results (fill in)
*Measured on 2026-12-31 on POCO M2 Pro (Android 12), Room 2.7.1, `sqlite-bundled` 2.5.1.*

| Check | Result | Notes |
|---|---|---|
| FTS5 via Room + bundled driver | Pass (via raw SQL on `BundledSQLiteDriver`) | `CREATE VIRTUAL TABLE notes_fts5 USING fts5(note_id UNINDEXED, title, body, tokenize='unicode61')` + `AFTER INSERT` trigger via `useWriterConnection` / `useReaderConnection` |
| FTS4 via Room | Pass (slow) | `@Fts4(contentEntity = NoteEntity::class)` works, but p95 was 1,535.21 ms |
| Migration v1 to v2 test passes | Pass | Additive `ALTER TABLE notes ADD COLUMN priority INTEGER` + `PreMigrationBackup` preserved unicode & soft-deleted rows |
| 10k notes search p95 | **10.52 ms** (FTS5) / 1,535.21 ms (FTS4) | 30 prefix + phrase queries; FTS5 max 11.25 ms (budget: < 200 ms) |
| 2-hop neighbors query p95 (20k relations) | **12.07 ms** | 30 recursive CTE queries; max 13.14 ms (budget: < 100 ms) |
| DB size at 10k notes | **17.32 MB** | Includes 10k notes + 20k relations + FTS4 + FTS5 tables |

## Decision rule
Pass if some FTS option gives p95 search under 200 ms at 10,000 notes and the 2-hop query is under 100 ms. Prefer FTS5 if both work equally. If neither works through Room, record the raw-SQL route that does and write an ADR.

**Decision (2026-12-31):** **PASS — use FTS5 via raw SQL + triggers on `BundledSQLiteDriver`** (`10.52 ms` p95 vs `1,535.21 ms` p95 for `@Fts4`). ADR-0003 is confirmed.

## Output
Verified library set and versions for `DEPENDENCIES.md`; reusable migration-test setup copied into `:data` in F00.
