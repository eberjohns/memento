# F18: Processing worker (optional AI)

**Slice:** 13  |  **Depends on:** F17  |  **Status:** not started

## Context to load
- `docs/01-architecture.md`
- `docs/03-sync-protocol.md`
- `docs/decisions/ADR-0005`
- `docs/02-data-model.md`

## Goal
A Python worker on the laptop enriches captures (classification, link suggestions, summaries) and returns proposals. Fully optional. Plan scope with Claude before starting.

## In scope
- Worker process using the hub API, job queue and statuses, optional local LLM sized for 4 GB VRAM with CPU fallback
- Review inbox for proposals
- Model and version recorded on every proposal

## Not in this feature
- Cloud AI
- Auto-accept

## Behavior and UX
- AI off switch; everything works when the worker is absent

## Data
- `processing_jobs`, `proposals`

## Offline and failure behavior
- Laptop off: captures wait; on-device parser still works

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Disabling the worker changes nothing in core features
- [ ] Retries never duplicate records

## Tasks
- [ ] Planning session with Claude, then ADR for packaging

## Tests required
- Worker unit tests with fake models

## Manual check by the developer
- Decide with Claude

## Risks and watch-outs
- Python packaging on Windows; model sizes

## Concepts you will meet (teaching mode)
- Processes and APIs
