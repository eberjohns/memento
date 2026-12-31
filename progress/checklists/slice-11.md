# Slice 11: Sync v1

**Branch:** `slice-11-sync`  |  **Tag when done:** `slice-11-done`  |  **Features:** F17

## Context to load (only these)
- `docs/features/F17-sync-v1.md`
- `docs/03-sync-protocol.md`
- `docs/decisions/ADR-0007-sync-v1-conflicts.md`
- `docs/02-data-model.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] All F17 acceptance criteria with evidence
- [ ] Randomized and failure-injection tests pass
- [ ] 3-day dogfood without data discrepancy

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-11.md`
- [ ] Merged to `main`, tagged `slice-11-done`

## What to send Claude
CHECKPOINT (mandatory). Highest-risk slice. Do not rely on sync until Claude has reviewed conflict handling and tests.
