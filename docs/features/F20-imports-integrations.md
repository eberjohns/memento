# F20: Imports and integrations

**Slice:** 13  |  **Depends on:** F04  |  **Status:** not started

## Context to load
- `docs/decisions/ADR-0012-file-imports-before-oauth.md`
- `docs/04-security-and-privacy.md`

## Goal
Bring data in from exported files (ICS, Spotify data download, Google Takeout) with provenance; OAuth connectors only where file import falls short and only after re-checking provider terms.

## In scope
- ICS import with duplicate detection
- Spotify account-data and Google Takeout importers (formats re-checked first)
- Sources table and import jobs; 'where did this come from' view
- Integration manager for any later OAuth connector (disconnect stops access immediately)

## Not in this feature
- Continuous sync

## Behavior and UX
- Wizard: choose file, preview, confirm, summary

## Data
- `sources`, `import_jobs`

## Offline and failure behavior
- Offline for file imports

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Re-importing creates no duplicates
- [ ] Every imported record shows its source
- [ ] Unsupported items are reported, not skipped silently
- [ ] Tokens never in DB, logs, exports or git

## Tasks
- [ ] Plan with Claude; check current export formats and API terms first

## Tests required
- Fixture-based importer tests with synthetic files

## Manual check by the developer
- Import a real export and spot-check

## Risks and watch-outs
- Provider policy and format changes

## Concepts you will meet (teaching mode)
- File parsing
