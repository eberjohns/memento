# Slice 00: Foundation and spikes

**Branch:** `slice-00-foundation`  |  **Tag when done:** `slice-00-done`  |  **Features:** F00, S01, S02, S03, S04

## Context to load (only these)
- `docs/features/F00-project-foundation.md`
- `docs/spikes/S01-room-fts-migrations.md`
- `docs/spikes/S02-share-and-poster-ocr.md`
- `docs/spikes/S03-reminders-on-miui.md`
- `docs/spikes/S04-design-tokens.md`
- `docs/01-architecture.md`
- `GETTING-STARTED.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] Project builds and installs on the phone; modules, version catalog, theme, navigation shell in place
- [ ] `progress/COMMANDS.md` and `docs/DEPENDENCIES.md` filled in
- [ ] S01 results: FTS choice, migration test, query speeds recorded; ADR-0003 confirmed or updated
- [ ] S02 results: what WhatsApp/Instagram/browser deliver; OCR accuracy on 10 posters
- [ ] S03 results: reminder reliability matrix and MIUI settings list
- [ ] S04: look and product name chosen by the developer (or explicitly deferred)
- [ ] Spike code lives only under `spikes/`

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-00.md`
- [ ] Merged to `main`, tagged `slice-00-done`

## What to send Claude
CHECKPOINT. Send Claude the S01, S02, S03 result tables and S04 screenshots before starting Slice 01.
