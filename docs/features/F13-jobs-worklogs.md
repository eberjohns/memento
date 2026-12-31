# F13: Jobs and work logs

**Slice:** 8  |  **Depends on:** F05, F10, F11  |  **Status:** not started

## Context to load
- `docs/02-data-model.md` (jobs, work_logs, checklists, expenses)
- `docs/08-graph-and-context.md`

## Goal
Track different jobs (for example camera work): where you worked, what you did, how many videos, job checklists, and a history you can look back on.

## In scope
- Jobs CRUD with kind, status, default places/shops (relations)
- Work logs: date, place/shop, start/end or duration, summary, counts (for example videos), earnings (optional)
- Job checklist templates instantiated per work log; completion history
- Job page: totals and history by shop, by month; recent logs
- Expenses and attachments can attach to a work log
- Quick start: 'Start work log' from a job page or from the Home Now card

## Not in this feature
- Invoicing
- Team or client management

## Behavior and UX
- A work log can be added in under 20 seconds with defaults copied from the last one

## Data
- `jobs`, `work_logs`, `checklists`, `completions`, `expenses`, `relations`

## Offline and failure behavior
- Offline only

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Logging a day's camera work records place, counts and checklist states
- [ ] Monthly totals per job and per shop are correct
- [ ] Job checklist template changes do not alter past instances
- [ ] Work logs appear on the day view and in context packs

## Tasks
- [ ] Schema, migration, repositories
- [ ] Job and work-log screens, quick start
- [ ] Template instantiation
- [ ] Statistics queries
- [ ] Polish pass

## Tests required
- Statistics query tests
- Template/instance independence tests
- UI test: quick log

## Manual check by the developer
- Log real work for a week and check the totals

## Risks and watch-outs
- Keep counts flexible (a JSON map) but validate keys per job kind

## Concepts you will meet (teaching mode)
- Aggregation queries
