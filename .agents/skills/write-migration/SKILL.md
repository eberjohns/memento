---
name: write-migration
description: Use for any Room schema change. Bumps the version, writes the migration, ensures an automatic backup before migrating, and adds a migration test using realistic data from the previous version.
---

# write-migration

The developer uses the app daily with real data, so a bad migration is the most expensive bug in this project.

1. Bump the Room database version and keep exported schema JSON files (`room.schemaLocation`) committed so migrations can be tested.
2. Write a `Migration(from, to)`. Prefer additive changes (new nullable column, new table). For reshaping, copy to a new table then swap. Never use destructive fallback migration.
3. **Backup first:** before opening the database at a newer version, copy the database file to `backups/pre-migration-vN-<timestamp>.db`; keep the last 5; abort if the copy fails.
4. **Test** with Room's migration test helper: create a database at the old version with realistic synthetic rows (soft-deleted rows, unicode, very long text), migrate, assert counts and key values, and that `raw_text` is unchanged.
5. **Failure path:** if migration throws, show a recovery screen offering to restore the latest backup; never open a half-migrated database.
6. Update `docs/02-data-model.md` and log the version bump.
7. Explain to the developer in plain words what a migration is and why it matters.
