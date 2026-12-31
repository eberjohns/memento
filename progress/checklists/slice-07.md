# Slice 07: Share intake and posters

**Branch:** `slice-07-share-intake`  |  **Tag when done:** `slice-07-done`  |  **Features:** F12

## Context to load (only these)
- `docs/features/F12-share-intake-posters.md`
- `docs/spikes/S02-share-and-poster-ocr.md (results)`
- `docs/decisions/ADR-0011-parser-pure-kotlin-on-device.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] Sharing from WhatsApp works with the app killed
- [ ] 150+ phrase corpus and poster texts pass
- [ ] Several shares merge into one proposal; one batch confirmation creates events, reminders, carry lists
- [ ] No automatic URL fetching; originals kept and linked

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-07.md`
- [ ] Merged to `main`, tagged `slice-07-done`

## What to send Claude
Send the list of things it parsed wrongly; they become corpus tests.
