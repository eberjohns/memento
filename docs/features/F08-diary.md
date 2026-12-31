# F08: Diary: zero-friction day view

**Slice:** 5  |  **Depends on:** F04, F05, F06, F07  |  **Status:** not started

## Context to load
- `docs/08-graph-and-context.md` section 3 (day view)
- `docs/02-data-model.md` (diary_entries, notes moments, completions)
- Skills: `add-entity`, `add-screen`

## Goal
A day is a connected view: what you did (completions, events, work, expenses, notes) plus whatever you wrote. Writing should take no effort.

## In scope
- Day screen for any date, opened from Home ('Today') and a calendar strip
- Typed diary entry with autosave, no save button; opens with the cursor in the text
- Moments: one-tap 'add a moment' timestamps a short line during the day (stored as notes of type `moment` with `occurred_at`)
- Automatic day facts (read-only, toggle to include in summary): completions, events, trips, work logs, expenses, notes created
- Everything shown links to its project/job/place
- Evening notification with an inline reply field that appends a moment or diary text without opening the app (opt-in)
- Today in numbers (counts and minutes) computed, never stored

## Not in this feature
- Mood tracking, photos in diary (later)
- AI-written summaries

## Behavior and UX
- Opening today's diary puts you in the text field immediately
- Day facts sit above or below the text in quiet cards; tapping opens the source record

## Data
- `diary_entries`, `notes` (moments), reads from other tables via `DayView`

## Offline and failure behavior
- Offline only
- Notification reply failure: keep the text as a draft and tell the user

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Diary text autosaves within 1 s of typing pause and survives app kill
- [ ] `DayView(date)` matches the spec (including DST days and midnight boundaries)
- [ ] A completed habit and a logged expense appear on the right day without retyping
- [ ] Moment capture takes one tap plus typing
- [ ] Notification inline reply creates a moment and shows on the day view
- [ ] Day view loads under 200 ms with 1,000 completions

## Tasks
- [ ] `DayView` query logic in `:core` and `:data` with tests
- [ ] Diary schema, migration, repository
- [ ] Day screen and moments
- [ ] Notification with `RemoteInput` (permission flow explained)
- [ ] Polish pass

## Tests required
- DayView tests across zone/DST and midnight
- Autosave ViewModel tests
- UI test: write, background, return

## Manual check by the developer
- Write the diary for a week; note what felt like friction

## Risks and watch-outs
- Notification permission and reply behavior vary by Android version: test on the phone
- One diary entry per local date: enforce uniqueness among non-deleted rows

## Concepts you will meet (teaching mode)
- Notifications and RemoteInput
- Date handling with `java.time`
