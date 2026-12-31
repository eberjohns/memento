# F15: Desktop app (Windows)

**Slice:** 9  |  **Depends on:** F01 to F13 stable  |  **Status:** not started

## Context to load
- `docs/01-architecture.md` (Later)
- `docs/decisions/ADR-0002`, `ADR-0005`, `ADR-0015`

## Goal
A Windows app sharing the same logic, with quick capture by global hotkey. Starts with an ADR for the Kotlin Multiplatform migration of `:core` and `:data`.

## In scope
- ADR: convert `:core` and `:data` to Kotlin Multiplatform (Android + JVM desktop), Room KMP with the bundled driver
- Compose Multiplatform desktop app: two-pane layout, tray, hotkey, single instance
- Its own database file; backup/export work on desktop

## Not in this feature
- Sync (F17)
- iOS

## Behavior and UX
- Keyboard-first desktop layout; same design tokens

## Data
- Same schema; separate database file

## Offline and failure behavior
- Offline

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Phone app keeps working unchanged after the KMP migration (all tests green)
- [ ] Desktop app can capture, search, and view the graph with its own data
- [ ] Hotkey capture works across apps

## Tasks
- [ ] Write the KMP ADR with a spike first
- [ ] Migrate modules incrementally with tests green at each step
- [ ] Desktop shell, tray, hotkey
- [ ] Packaging as an installer or zip

## Tests required
- All shared tests run on both targets

## Manual check by the developer
- Use it for real laptop work

## Risks and watch-outs
- The KMP migration is the risk: do it in small, reviewable steps; checkpoint review with Claude

## Concepts you will meet (teaching mode)
- Kotlin Multiplatform
