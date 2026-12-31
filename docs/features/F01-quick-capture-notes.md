# F01: Quick capture and notes

**Slice:** 1  |  **Depends on:** F00  |  **Status:** not started

## Context to load
- `docs/02-data-model.md` (notes, standard columns)
- `docs/05-ux-and-design-system.md`
- `docs/decisions/ADR-0006`, `ADR-0008`
- Skills: `add-entity`, `add-screen`, `write-migration`

## Goal
Open the app, type a thought, save in seconds, see it in a list, edit it, and recover deleted notes. The first real daily-use build.

## In scope
- Home with a focused capture box and recent notes
- Save a note (title optional) with `raw_text` and `body`
- Notes list (pinned first, newest first), detail and edit, pin
- Soft delete to Trash with Undo; Trash screen with restore; empty trash with confirmation
- Draft autosave and recovery after the app is killed
- Repository enforcing raw_text immutability and the standard columns
- Room schema v1 additions, empty/loading/error states, previews
- Seed tool for synthetic notes

## Not in this feature
- Search and tags (F02)
- Links (F04)
- Voice, attachments, formatting toolbar

## Behavior and UX
- Opening the app focuses the capture box and raises the keyboard
- Save is one tap; the note appears instantly
- Plain text editor only
- Delete shows an Undo snackbar for at least 5 s; Trash is reachable from More
- Empty state: 'Type anything. It saves instantly.'

## Data
- `notes` per data model with `note_type` default `generic`, `capture_method = typed`, `occurred_at` = created_at

## Offline and failure behavior
- Everything works in airplane mode
- App killed while typing: draft restored on next open

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] A note typed offline survives app kill and phone reboot
- [ ] `raw_text` equals the first saved text after many edits (test)
- [ ] Delete then Undo restores; Trash restore works after restart
- [ ] Cold and warm start times measured on the POCO and logged
- [ ] 5,000 seeded notes scroll smoothly
- [ ] Light/dark and 130% font scale checked
- [ ] Each create/edit/delete bumps `rev` and sets `updated_at` and `device_id`

## Tasks
- [ ] Entity, DAO, repository, migration for notes
- [ ] Capture box and save flow with ViewModel
- [ ] Notes list, detail/edit, pin
- [ ] Trash and Undo
- [ ] Draft autosave and recovery
- [ ] Seed tool and 5,000-note check
- [ ] Polish pass; install on phone

## Tests required
- Repository tests: create, edit, delete, restore, immutability, rev bump
- ViewModel test with fake repository
- Compose UI test: capture and save; delete with Undo

## Manual check by the developer
- Use it for real notes; log annoyances in `progress/FRICTION.md`
- Capture one-handed while walking

## Risks and watch-outs
- Keep the editor simple; resist formatting features
- Do not let composables touch DAOs

## Concepts you will meet (teaching mode)
- ViewModel and StateFlow
- Room Entity, DAO, Flow
- Compose lists (`LazyColumn`)
- Coroutines
