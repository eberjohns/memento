# F03: Backup, export, and safe migrations

**Slice:** 1  |  **Depends on:** F01  |  **Status:** not started

## Context to load
- `docs/02-data-model.md`
- `docs/06-testing-strategy.md`
- Skill: `write-migration`

## Goal
The data is never trapped or lost: automatic pre-migration backup, one-tap manual backup, a tested restore, and a documented JSON export.

## In scope
- Pre-migration backup (keep last 5; abort migration if the backup fails) and the recovery screen:
  - Uses `VACUUM INTO` or a full WAL checkpoint (`PRAGMA wal_checkpoint(TRUNCATE)`) before copying
  - Runs `PRAGMA integrity_check` on the backup copy before proceeding
  - Only runs when the database version is actually changing (not on normal app launches)
- Manual 'Back up now' producing one `.memento` archive (zip: `manifest.json`, one JSON file per entity, `attachments/` later)
- Versioned export format with checksums; `docs/export-format.md`
- Restore (replace mode) with preview of counts and a final confirmation; automatic pre-restore backup
- Save/share the archive through the Android share sheet or Storage Access Framework
- Export is table-driven: each new entity registers itself (see skill `add-entity`)

## Not in this feature
- Merge restore (decide at sync time)
- Encrypted backups (backlog)
- Scheduled automatic backups (later slice, optional)

## Behavior and UX
- Backup screen shows size and counts; restore preview shows what changes
- Errors say what is safe: 'Your current data was not changed.'

## Data
- `manifest.json`: `format_version`, `app_version`, `created_at`, `device_id`, counts, sha256 per file
- One JSON file per entity type, all columns, including soft-deleted rows
- Secrets never included

## Offline and failure behavior
- Works offline
- Interrupted export leaves no half file visible
- Low storage: fail early and clearly

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Round trip: export, wipe a test DB, import: identical logical content
- [ ] Corrupt or future-format archive fails safely with a clear message
- [ ] Migration test proves the backup is created first and restoring it works
- [ ] Export of 10,000 notes runs off the main thread without freezing the UI
- [ ] `raw_text` preserved exactly

## Tasks
- [ ] Write `docs/export-format.md`
- [ ] Backup hook and recovery screen
- [ ] Export/import engine in `:data`
- [ ] Backup and restore UI in Settings
- [ ] Round-trip and failure tests
- [ ] Polish pass

## Tests required
- Round trip for every entity present
- Archive validation tests (bad checksum, missing manifest, future version)
- Migration backup test with uncheckpointed WAL data (verifying `VACUUM INTO` / WAL checkpoint + `PRAGMA integrity_check` on the copy)

## Manual check by the developer
- Make a backup, restore it on a spare install or emulator, confirm your real notes appear

## Risks and watch-outs
- Keep export code generic so later entities register themselves

## Concepts you will meet (teaching mode)
- Storage Access Framework and share sheet
- WorkManager (for long exports)
- JSON serialization
