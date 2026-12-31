# Slice 04: Context and 'What can I do now?'

**Branch:** `slice-04-context`  |  **Tag when done:** `slice-04-done`  |  **Features:** F07

## Context to load (only these)
- `docs/features/F07-context-now.md`
- `docs/08-graph-and-context.md (section 4)`
- `docs/decisions/ADR-0018-deterministic-context-ranking.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] Ranking tests from the doc pass; deterministic; under 150 ms at 2,000 tasks
- [ ] Presets and trips work; an active trip supplies context
- [ ] Tuned after a day of real use; adjustments recorded in the log

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-04.md`
- [ ] Merged to `main`, tagged `slice-04-done`

## What to send Claude
Send two or three real situations (bus, train, home) with what it suggested and what you would have chosen.
