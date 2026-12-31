# F19: Personal Vault

**Slice:** 13  |  **Depends on:** F04  |  **Status:** not started

## Context to load
- `docs/02-data-model.md`
- `docs/08-graph-and-context.md`

## Goal
Long-lived personal records (education, skills, achievements, experience, goals) with dates, evidence links and verification status; feeds context packs and resumes.

## In scope
- Vault entries with categories, date ranges, tags
- Evidence via relations; verification status enum
- Timeline view; context pack export

## Not in this feature
- Resume templates
- AI summaries

## Behavior and UX
- Calm timeline; source and verification chip on each entry

## Data
- `vault_entries`, `relations`

## Offline and failure behavior
- Offline only

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Entries export and restore
- [ ] Verification status never changes automatically

## Tasks
- [ ] Plan with Claude when reached

## Tests required
- Standard repository and export tests

## Manual check by the developer
- Enter your real history; try a context pack

## Risks and watch-outs
- Keep it a note-like record, not a new subsystem

## Concepts you will meet (teaching mode)
- Reuse of the graph
