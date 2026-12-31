# F07: Context and 'What can I do now?' (with trips)

**Slice:** 4  |  **Depends on:** F05, F06  |  **Status:** not started

## Context to load
- `docs/08-graph-and-context.md` sections 4
- `docs/decisions/ADR-0018-deterministic-context-ranking.md`
- `docs/02-data-model.md` (trips, context_presets, tasks, habits)
- `docs/05-ux-and-design-system.md` (Home, Now card)

## Goal
Tell the app your situation in one tap, and see every fitting task and habit in priority order with reasons. Trips (train, bus) supply the situation automatically.

## In scope
- `NowContext`, the filter and the scoring function in `:core` with named weight constants
- Presets (built-in plus user-defined): Bus to college, Train no internet, At home with laptop, Waiting 10 min
- Manual chips to adjust minutes, devices, online, place, carried hardware
- Trips: occasion, mode, from, to, boarded at, train number or label, depart/arrive, what I am carrying; active trip supplies the context
- Now card on Home and a full 'What can I do now?' screen with grouping (Partly done first) and reasons
- Explain mode: tap an item to see why it ranked where it did

## Not in this feature
- Location-based automatic context (backlog)
- AI ranking

## Behavior and UX
- One tap on a preset updates the list instantly
- 'Show all that fit', never only the top item
- If nothing fits, say why and suggest the nearest options (for example 'needs internet')

## Data
- `trips`, `context_presets`; uses `tasks`, `habits`, `completions`

## Offline and failure behavior
- Fully offline and instant

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Filtering honors devices, internet, place, hardware and time exactly as specified in the graph doc
- [ ] Ranking is deterministic: same input and clock give the same order (table-driven tests from the doc)
- [ ] Ranking 2,000 tasks completes under 150 ms on the phone
- [ ] Reasons shown match the real factors
- [ ] Starting a trip and opening Now uses the trip's context without extra taps
- [ ] Changing weights is a one-file change with tests

## Tasks
- [ ] Write the table-driven test cases first from the doc
- [ ] Implement filter, score, reasons in `:core`
- [ ] Presets and trips schema, migration, repositories
- [ ] Now card and full screen
- [ ] Trips UI
- [ ] Tune constants after a day of real use; record in the log

## Tests required
- Table-driven ranking tests (overdue, fit, momentum, offline-only, device-only, hardware, place)
- Property test: filtering never returns an ineligible item
- Performance test at 2,000 tasks

## Manual check by the developer
- On the bus: set 'Bus to college' and see whether the list matches what you would actually do; report mismatches

## Risks and watch-outs
- Over-clever scoring: keep it simple and explainable
- Context staleness: show when the context was set and offer a refresh

## Concepts you will meet (teaching mode)
- Pure functions and testability
- Data-driven tests
