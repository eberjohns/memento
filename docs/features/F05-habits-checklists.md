# F05: Habits and checklists

**Slice:** 3  |  **Depends on:** F04  |  **Status:** not started

## Context to load
- `docs/02-data-model.md` (habits, checklists, checklist_items, completions)
- `docs/decisions/ADR-0013-rrule-and-timezones.md`
- Skills: `add-entity`, `add-screen`

## Goal
Daily habits (30 min exercise, 30 min guitar, German practice, with optional time slots) and reusable checklists (job and event templates), with append-only completion history.

## In scope
- Habits: title, schedule (daily or chosen weekdays; RRULE support evaluated and recorded), target minutes, optional time slot, active flag
- Today list on Home with one-tap done and optional minutes; streaks and weekly view from `completions`
- Checklists: templates and instances; items; instance linked to an event, job or work log by relation
- Completions are append-only; unchecking voids the row
- Habit slot reminders are prepared as rows in `reminders` (firing in F10)

## Not in this feature
- Reminders firing (F10)
- Task logic (F06)

## Behavior and UX
- Habit rows show title, target, slot and a check; long-press for minutes and a note
- Checklist screen: items with checkboxes, add item inline, 'Save as template'
- History screen per habit: calendar dots and streak

## Data
- `habits`, `checklists`, `checklist_items`, `completions`

## Offline and failure behavior
- Offline only; all logic on-device

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] A daily habit appears each scheduled day and not on others (tests across month ends and DST)
- [ ] Completing logs a `completions` row with minutes; undo voids it; history is intact
- [ ] Streak counts are computed correctly after missed days
- [ ] Checklist instance created from a template keeps its own item states
- [ ] Habit completion shows on the day view data (F08)

## Tasks
- [ ] Schema, migration, repositories
- [ ] Schedule evaluation in `:core` (choose and record a recurrence library or a simple weekday model first)
- [ ] Habits UI and Today list
- [ ] Checklists UI with templates and instances
- [ ] Completion history and streak logic
- [ ] Export mapping and polish

## Tests required
- Schedule evaluation table tests
- Streak tests with fixed clock
- Repository tests for completions (append-only, void)
- UI test: complete and undo

## Manual check by the developer
- Use your real three daily habits for a few days

## Risks and watch-outs
- Time zone and midnight rollover: occurrence dates are local dates
- Do not generate unbounded future occurrences

## Concepts you will meet (teaching mode)
- Append-only logs
- Recurrence rules
