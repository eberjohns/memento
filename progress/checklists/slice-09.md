# Slice 09: Desktop app (Kotlin Multiplatform)

**Branch:** `slice-09-desktop`  |  **Tag when done:** `slice-09-done`  |  **Features:** F15

## Context to load (only these)
- `docs/features/F15-desktop-app.md`
- `docs/01-architecture.md`
- `docs/decisions/ADR-0002-kotlin-native-android-compose.md`
- `docs/decisions/ADR-0015-gradle-modules.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] ADR for the KMP migration written and accepted after a spike
- [ ] Phone app unchanged and green after migration
- [ ] Desktop app captures, searches, shows the graph, hotkey works

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-09.md`
- [ ] Merged to `main`, tagged `slice-09-done`

## What to send Claude
CHECKPOINT. Claude reviews the KMP migration ADR and result before sync work starts.
