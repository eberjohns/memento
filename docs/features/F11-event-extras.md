# F11: Event extras: expenses, certificates, photos

**Slice:** 6  |  **Depends on:** F10  |  **Status:** not started

## Context to load
- `docs/02-data-model.md` (expenses, attachments)
- `docs/04-security-and-privacy.md`

## Goal
Everything around an event in one place: what it cost, what you won, the certificates, the photos at the venue, the result.

## In scope
- Expenses: amount, currency, category, date, note, receipt photo; linked to an event or job; per-event and per-month totals
- Attachments: photos, certificates (PDF or image), posters; added via photo picker or file picker; stored in app-private storage with a sha256; viewable in-app and shareable
- Event result (`participated|won|placed|none`), prize money (an income item) and notes
- Event 'after' checklist (collect certificate, submit bill, upload photos) from a template
- Export includes attachments and expenses

## Not in this feature
- Reimbursement workflows
- Cloud storage

## Behavior and UX
- From an event page: Add expense, Add photo, Add certificate, Set result, in one bottom sheet

## Data
- `expenses`, `attachments`, `relations` (`for_event`, `attached_to`)

## Offline and failure behavior
- Offline only
- Low storage: warn before copying large files

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] An expense added on an event shows in the event total and the monthly total
- [ ] Attachments survive app restart and appear in export and restore
- [ ] Deleting an attachment is soft with Undo; files are removed only on empty trash
- [ ] Photos are not loaded at full size in lists (thumbnails)
- [ ] No broad storage permission is requested (photo picker used)

## Tasks
- [ ] Schema, migration, repositories
- [ ] Attachment storage service (copy, hash, thumbnails)
- [ ] Event extras UI
- [ ] Totals and summaries
- [ ] Export mapping and archive `attachments/` folder
- [ ] Polish pass

## Tests required
- Repository tests; hash and dedupe tests
- Export round trip with attachments
- UI test for add expense

## Manual check by the developer
- Log the expenses and photos of a real event

## Risks and watch-outs
- Image memory use: decode downscaled thumbnails only

## Concepts you will meet (teaching mode)
- Photo picker and scoped storage
- FileProvider
