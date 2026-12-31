# F04: Graph: links, backlinks, projects, places

**Slice:** 2  |  **Depends on:** F01, F02  |  **Status:** not started

## Context to load
- `docs/08-graph-and-context.md` sections 1 and 2
- `docs/02-data-model.md` (relations, projects, places)
- `docs/decisions/ADR-0017`
- Skills: `add-entity`, `add-screen`

## Goal
Connect everything. Any record can link to any other, links are visible from both ends, and links are created automatically from where you are in the app. **Checkpoint slice: send Claude a review before moving on.**

## In scope
- `relations` entity and repository with origin and type vocabulary
- Projects and places (CRUD, pages that list what belongs to them)
- Link picker ('Link to...' with search), backlinks panel on every record, related-records list (depth 2)
- Auto-link rules from screen context (create inside a project page links it; and so on)
- Suggestions for text mentions (accept writes `suggested_confirmed`)
- `neighbors`, `backlinks`, `related` queries and logic with tests
- Relation display chips used by all later features

## Not in this feature
- Graph visualization UI
- AI-assisted link suggestions beyond simple text matching

## Behavior and UX
- From any record: a Links section (outgoing and incoming) and an 'Add link' button
- Project page doubles as a dashboard: notes, tasks, events, work logs that belong to it
- Place page: everything that happened there

## Data
- `projects`, `places`, `relations` per data model

## Offline and failure behavior
- Offline only
- Deleted endpoints are ignored in queries; relations remain for restore

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] A link made from either end shows on both ends
- [ ] Creating a note inside a project page auto-links it with origin `auto`; creating from Home does not
- [ ] Deleting a record hides it from backlinks; restoring brings the link back
- [ ] 2-hop `neighbors` query under 100 ms at 20,000 relations on the phone
- [ ] Project page opens under 300 ms with 1,000 related records
- [ ] Export/import includes relations

## Tasks
- [ ] Relations schema and migration
- [ ] Graph queries and `:core` traversal logic
- [ ] Link picker and backlinks UI
- [ ] Projects and places screens
- [ ] Auto-link rules + tests for each rule
- [ ] Suggestion chips for text mentions
- [ ] Export/import mapping and polish

## Tests required
- Table-driven tests for each auto-link rule and for the negative cases
- Traversal tests (depth, cycles, deleted nodes)
- UI test for linking

## Manual check by the developer
- Link your real project notes; check whether finding things is easier

## Risks and watch-outs
- Cycles in the graph: traversal must terminate
- Keep relations generic; do not add per-type join tables

## Concepts you will meet (teaching mode)
- Recursive SQL queries
- Graph data modeling
