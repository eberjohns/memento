# Slice 01: Capture, search, backup

**Branch:** `slice-01-capture`  |  **Tag when done:** `slice-01-done`  |  **Features:** F01, F02, F03

## Context to load (only these)
- `docs/features/F01-quick-capture-notes.md`
- `docs/features/F02-search-tags.md`
- `docs/features/F03-backup-export-migrations.md`
- `docs/02-data-model.md`
- `docs/05-ux-and-design-system.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] Installed on the phone and used daily for real notes
- [ ] F01 to F03 acceptance criteria all have evidence
- [ ] Startup times measured and logged
- [ ] Backup and restore proven on a spare install; migration backup verified by test
- [ ] `docs/export-format.md` written

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-01.md`
- [ ] Merged to `main`, tagged `slice-01-done`

## What to send Claude
Optional review of the backup/migration code (data safety). Send your top 3 friction items.
