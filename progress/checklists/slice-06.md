# Slice 06: Events, reminders, extras

**Branch:** `slice-06-events`  |  **Tag when done:** `slice-06-done`  |  **Features:** F10, F11

## Context to load (only these)
- `docs/features/F10-events-reminders.md`
- `docs/features/F11-event-extras.md`
- `docs/spikes/S03-reminders-on-miui.md (results)`
- `docs/decisions/ADR-0013-rrule-and-timezones.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] Reminders fire reliably per the S03 matrix on the phone
- [ ] Day-before alerts and carry lists work
- [ ] Expenses, certificates, photos attach to events and export
- [ ] Polish pass done (this slice ends with one)

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-06.md`
- [ ] Merged to `main`, tagged `slice-06-done`

## What to send Claude
Send your reminder hit/miss log with the phone settings used.
