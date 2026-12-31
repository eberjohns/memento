# F02: Search and tags

**Slice:** 1  |  **Depends on:** F01, S01 result  |  **Status:** not started

## Context to load
- `docs/02-data-model.md` (tags, record_tags, notes_fts)
- `docs/spikes/S01-room-fts-migrations.md` (results)
- Skill: `add-entity`

## Goal
Find anything quickly and organize lightly: full-text search and tags added in two taps.

## In scope
- FTS5 index over note title and body (`notes_fts` as an FTS5 table holding its own text copy, maintained by insert, update, and delete triggers; created on both fresh install and migrations; plus a manual 'Rebuild search index' action)
- Search screen: results as you type (`ORDER BY rank`) with highlighted snippets, recent searches
- Tags: create, rename, delete, add/remove, filter chips
- Typing `#word` in the capture box offers tags (user confirms)
- `record_tags` is generic so any record type can be tagged later

## Not in this feature
- Semantic search
- Search across tasks/events (they join the index as they are built)

## Behavior and UX
- Search icon on Home and Notes; results show a snippet, tags, date
- Typing `#` suggests existing tags; unknown tag shows 'Create #name?'

## Data
- `tags`, `record_tags` (synced); `notes_fts` (local only)

## Offline and failure behavior
- Fully offline
- Corrupt index: Settings action 'Rebuild search index'

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Search p95 under 200 ms with 10,000 seeded notes on the phone using `ORDER BY rank`, with `EXPLAIN QUERY PLAN` recorded
- [ ] Deleted notes never appear in results
- [ ] Renaming a tag updates all notes without touching `raw_text`
- [ ] Removing a tag from a note soft-deletes the `record_tags` row
- [ ] Index stays correct after edit, delete, restore

## Tasks
- [ ] Schema migration with test
- [ ] FTS table and index maintenance, rebuild action
- [ ] Search screen
- [ ] Tag CRUD, picker, filter
- [ ] `#tag` entry
- [ ] 10,000-note benchmark
- [ ] Polish pass

## Tests required
- FTS tests: insert, update, delete, restore, prefix, phrase, unicode
- Migration test from v1 with realistic data
- UI test: search and tag filter

## Manual check by the developer
- Search your real notes; list what you could not find

## Risks and watch-outs
- Index maintenance bugs show up as missing results; test thoroughly
- Tag uniqueness is case-insensitive

## Concepts you will meet (teaching mode)
- Full-text search
- Database migrations (first real one)
