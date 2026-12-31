# F09: AI context pack export

**Slice:** 5  |  **Depends on:** F04, F08  |  **Status:** not started

## Context to load
- `docs/08-graph-and-context.md` section 5
- `docs/04-security-and-privacy.md` (exports and AI context)

## Goal
From any record or day, one tap builds a clean, sized context pack you can paste into an AI chat. The app never sends it anywhere itself.

## In scope
- `ContextPackBuilder` in `:core` (Markdown + machine-readable JSON, nearest-first, size cap)
- 'Copy context' and 'Share context' actions on notes, tasks, events, projects, jobs, places and days
- Options: depth (1 to 3), include diary text, include last 7 days of completions
- Clear preview with a size estimate before copying
- Records marked `[inferred]` when provenance is not user-confirmed

## Not in this feature
- Calling any AI API from the app
- Attachment contents

## Behavior and UX
- A bottom sheet shows what will be included and the approximate size; Copy or Share

## Data
- Reads everything through relations; no new tables

## Offline and failure behavior
- Offline only

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] A pack for a project includes its notes, tasks, events and work logs within the chosen depth
- [ ] Size cap respected; the pack lists what was dropped
- [ ] No secrets or file contents included; deleted records excluded
- [ ] Output matches the documented format and the JSON block parses
- [ ] Preview matches what is copied

## Tasks
- [ ] Builder with tests first
- [ ] UI actions and preview sheet
- [ ] Copy and Share intents
- [ ] Polish pass

## Tests required
- Golden-file tests for pack text from a synthetic graph
- Size-cap and ordering tests

## Manual check by the developer
- Copy a project pack into an AI chat and ask a question; judge how useful it is

## Risks and watch-outs
- Be conservative about privacy defaults (diary text off by default)

## Concepts you will meet (teaching mode)
- Text templates and golden tests
