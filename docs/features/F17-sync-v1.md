# F17: Sync v1

**Slice:** 11  |  **Depends on:** F16  |  **Status:** not started

## Context to load
- `docs/03-sync-protocol.md`
- `docs/decisions/ADR-0006`, `ADR-0007`
- `docs/02-data-model.md`
- Skills: `add-entity`, `write-migration`

## Goal
Phone and laptop converge automatically and safely. **Checkpoint slice: Claude reviews before you rely on it.**

## In scope
- Push dirty rows, pull by cursor, tombstones, conflict copy for note bodies, `conflict_log`, hub epoch and resync
- All record types through the entity registry
- Sync status UI, manual 'Sync now', conflict review screen
- Attachment metadata plus blob transfer

## Not in this feature
- Phone-to-phone sync
- Push notifications

## Behavior and UX
- Quiet status; conflict screen shows both versions

## Data
- `synced_rev`, `server_seq`, `conflict_log`, hub tables

## Offline and failure behavior
- Laptop closed: phone unaffected; clock skew never affects ordering

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Create on phone appears on laptop and vice versa
- [ ] Offline edits on both sides to one note give a conflict copy, nothing lost
- [ ] Deletes and restores propagate
- [ ] Repeating sync changes nothing
- [ ] Interrupted sync resumes
- [ ] 3-day dogfood without discrepancy
- [ ] Hub restore triggers safe resync

## Tasks
- [ ] Contract fixtures; hub apply logic
- [ ] Client push/pull
- [ ] Integration tests with two in-process devices
- [ ] UI and diagnostics

## Tests required
- Randomized interleaving tests; failure injection at each step

## Manual check by the developer
- Edit the same note on both devices offline; delete/restore; use for days

## Risks and watch-outs
- Never advance cursors before applying; never write outside repositories

## Concepts you will meet (teaching mode)
- Sync design
