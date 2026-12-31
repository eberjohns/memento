# F06: Tasks with requirements

**Slice:** 3  |  **Depends on:** F04, F05  |  **Status:** not started

## Context to load
- `docs/02-data-model.md` (tasks)
- `docs/08-graph-and-context.md` section 4 (what requirements mean)
- Skill: `add-entity`

## Goal
Tasks that know what they need (device, internet, hardware, place, time) and how far along they are, so the app can match them to situations. Only unfinished work is shown by default; partly done work is grouped.

## In scope
- Task CRUD with priority, deadline, estimated minutes, progress, notes, `needs_internet`, `devices`, `hardware` list, `place_kind`
- Quick-add: type a title, optional one-tap chips (time, phone/laptop, offline/online, home/anywhere, deadline); sensible defaults
- Views: Todo (unfinished only), Partly done group, Done (hidden by default), by project
- Templates for common requirement sets (for example 'YouTube class: phone, online, 40 min')
- Completion writes `completions`; partial progress updates `progress_pct` and logs a completion row with minutes
- Optional link to a project or job

## Not in this feature
- Context ranking (F07)
- Subtasks UI beyond a simple linked checklist

## Behavior and UX
- Task row shows chips for time, device, internet, deadline and a progress bar
- Swipe to complete with Undo; tap progress to update

## Data
- `tasks`, `completions`, `relations`

## Offline and failure behavior
- Offline only

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] A task can be added in under 5 seconds with defaults
- [ ] Done tasks disappear from Todo but remain in history and search
- [ ] Partly done tasks are grouped and show progress
- [ ] Overdue tasks are clearly marked
- [ ] Requirements persist and round-trip through export

## Tasks
- [ ] Schema, migration, repository
- [ ] Task screens, chips, quick-add
- [ ] Progress and completion logging
- [ ] Templates for requirements
- [ ] Project/job linking
- [ ] Polish pass (slice 3 polish)

## Tests required
- Repository tests incl. progress and completion
- Quick-add parsing tests for chips
- UI test: add, progress, complete, undo

## Manual check by the developer
- Enter your real task list; check that adding is fast enough

## Risks and watch-outs
- Do not make requirement fields mandatory; friction kills adoption

## Concepts you will meet (teaching mode)
- Chips and filters in Compose
- Data class vs entity
