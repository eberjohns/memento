# F12: Share intake and poster parsing

**Slice:** 7  |  **Depends on:** F10, F11, S02 result  |  **Status:** not started

## Context to load
- `docs/fixtures/whatsapp-captions.md` (four real captions with expected results; use as test corpus)
- `docs/spikes/S02-share-and-poster-ocr.md` (results)
- `docs/decisions/ADR-0011-parser-pure-kotlin-on-device.md`
- `docs/02-data-model.md` (intake_items, proposals, events)
- `docs/04-security-and-privacy.md` (intake safety)
- `.agents/rules/00-invariants.md` (rule 11)

## Goal
Share a poster, caption or link from WhatsApp, Instagram or the browser. Several shares become scheduled events with reminders and carry lists, and you confirm everything once at the end.

## In scope
- Share target for text and images (single and multiple); each share saves immediately to `intake_items` with the image copied into app storage
- WorkManager job: OCR (ML Kit, English) then parser in `:core` producing proposals (name, dates, times, venue, fee, prize, links, contacts) with per-field provenance and confidence
- Grouping: shares that look like the same event (similar title/date) merge into one proposal, keeping all sources
- Review screen: all proposals together, each editable, 'Confirm all' or per item; ambiguity highlighted, never guessed
- On confirm: create events (status confirmed), default reminders (day before, morning, travel), carry-list checklist from a template by event type (hackathon: laptop, charger, ID...), link originals as attachments and `derived_from`
- Links stay as clickable plain text; the app never fetches URLs on its own
- One notification when intake has been processed: 'N events ready to review'
- Date roles: event dates, registration deadlines and other dates are distinct fields; a deadline creates a separate "Register for ..." task with `deadline_at`
- Missing year inferred as the next occurrence relative to the received date and marked inferred; missing event date keeps the proposal `incomplete` and fills from poster OCR when found
- Fest with sub-events: parent event plus optional children (user picks which to track); the same event arriving from two posts is merged
- Money fields keep their basis (per head, per team, total, unknown); online events have no venue and get an online carry list; requirements (ID proof, laptop) feed the carry list, perks (food, certificate) become notes and an 'after' checklist item

## Not in this feature
- Fetching web pages for details
- LLM parsing

## Behavior and UX
- Sharing never needs a decision: the share sheet shows a brief 'Saved' and returns you to the source app
- Review is a swipeable list with the poster image beside the parsed fields

## Data
- `intake_items`, `proposals`, `events`, `attachments`, `relations`

## Offline and failure behavior
- Fully offline (OCR is on-device)
- OCR failure keeps the intake item and marks it for manual entry, never losing the original

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Sharing from WhatsApp with the app killed saves the item and returns quickly
- [ ] A parser test corpus of at least 150 phrases and a set of poster texts passes, including ambiguous cases flagged not guessed
- [ ] Two shares about one event produce one merged proposal with both sources linked
- [ ] Confirming creates the event, reminders and carry list, and links to the originals
- [ ] Discarding creates nothing
- [ ] Retrying a proposal never creates duplicates
- [ ] No URL is fetched automatically; no OCR text appears in logs
- [ ] All four captions in `docs/fixtures/whatsapp-captions.md` produce the expected proposals (fields, inferred-year flags, incomplete state for caption 4, the registration task for caption 4, merge of captions 2 and 3's hackathon, parent plus sub-events for caption 3)
- [ ] Contacts and phone numbers are never written to logs or fixtures

## Tasks
- [ ] Build the parser test corpus first; implement the parser in `:core`
- [ ] Share receiver activity and intake storage
- [ ] OCR worker and proposal storage
- [ ] Grouping and merge logic
- [ ] Review screen and confirm flow
- [ ] Event type templates for carry lists
- [ ] Polish pass and a real-poster trial

## Tests required
- Table-driven parser tests (relative dates, weekdays, ranges, fees, prizes, venues)
- Grouping tests
- Worker test with fake OCR
- UI test: review and confirm

## Manual check by the developer
- Share real competition messages for several days; send Claude the list of things it parsed wrongly (they become corpus tests)

## Risks and watch-outs
- WhatsApp caption delivery depends on S02 results: follow the decision made there
- Natural language has endless variety: cover common phrases well and fail visibly
- OCR confidence varies; show the poster beside the fields

## Concepts you will meet (teaching mode)
- Intent filters and share targets
- WorkManager
- On-device OCR
- Rule-based parsing
