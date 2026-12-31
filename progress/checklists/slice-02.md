# Slice 02: Graph core

**Branch:** `slice-02-graph`  |  **Tag when done:** `slice-02-done`  |  **Features:** F04

## Context to load (only these)
- `docs/features/F04-graph-links-projects-places.md`
- `docs/08-graph-and-context.md`
- `docs/02-data-model.md`
- `docs/decisions/ADR-0017-graph-first-sqlite-json-details.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] Links work from both ends; auto-link rules behave and are tested including negative cases
- [ ] Projects and places pages work
- [ ] Graph queries meet speed targets at 20,000 relations
- [ ] Export includes relations

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-02.md`
- [ ] Merged to `main`, tagged `slice-02-done`

## What to send Claude
CHECKPOINT (mandatory). Everything else builds on this. Send the review request, the relations schema and the auto-link tests.
