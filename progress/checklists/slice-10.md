# Slice 10: Pairing and QuickDrop

**Branch:** `slice-10-pairing`  |  **Tag when done:** `slice-10-done`  |  **Features:** F16, S06

## Context to load (only these)
- `docs/features/F16-pairing-quickdrop.md`
- `docs/03-sync-protocol.md`
- `docs/04-security-and-privacy.md`
- `docs/spikes/S06-lan-connectivity.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] S06 results recorded
- [ ] Paired over hotspot with internet off
- [ ] Revoke and re-pair work
- [ ] Large file transfer resumes after interruption

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-10.md`
- [ ] Merged to `main`, tagged `slice-10-done`

## What to send Claude
CHECKPOINT. Claude reviews the pairing and auth code line by line.
