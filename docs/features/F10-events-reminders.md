# F10: Events and reminders

**Slice:** 6  |  **Depends on:** F04, F05  |  **Status:** not started

## Context to load
- `docs/02-data-model.md` (events, reminders, trips)
- `docs/spikes/S03-reminders-on-miui.md` (results)
- `docs/decisions/ADR-0013-rrule-and-timezones.md`
- `docs/04-security-and-privacy.md` (permissions)

## Goal
A trustworthy calendar with reminders that actually fire on your phone: competitions, hackathons, classes, appointments, with day-before alerts and travel prompts.

## In scope
- Events CRUD: title, start/end, timezone, all-day, type, status, place (relation), recurrence, details (fee, prize, team, links, organizer, travel plan)
- Agenda, week and month views; today's events on Home
- Default reminder rules per event type: evening before at a configurable time (default 20:00), morning of, and travel departure when a trip exists; custom reminders
- `reminders` table rebuilt from events and habit slots; exact alarms + notification channels; reschedule on boot and app update
- Permission and MIUI onboarding from S03 results (clear, skippable)
- ICS export of an event or of all events
- Event page shows linked records, carry-list checklist, trip, expenses

## Not in this feature
- Creating events from posters (F12)
- Expenses and attachments (F11)

## Behavior and UX
- Tap a day to add; quick add by typing 'Hackathon Friday 9am' goes through the F12 parser later; for now fields are explicit
- Reminder notification shows the event, time, place and 'what to carry' checklist link

## Data
- `events`, local `reminders`; uses `trips`, `checklists` by relation

## Offline and failure behavior
- Offline only
- Notifications blocked or exact alarms denied: show a persistent, friendly warning in Settings and on the event, never fail silently

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Events display at the correct local time across time zones and DST (tests)
- [ ] Reminders fire on time with the app closed, after reboot, and under battery saver following the documented settings (matrix recorded)
- [ ] Editing a recurring event offers 'this', 'following', 'all'
- [ ] Day-before reminder at the configured time for an event next morning
- [ ] ICS export opens correctly in another calendar app
- [ ] Missed or blocked permissions are surfaced in the UI

## Tasks
- [ ] Schema, migration, repositories
- [ ] Calendar views and event editor
- [ ] Reminder scheduler service, boot receiver, rebuild logic
- [ ] Permission onboarding
- [ ] ICS export
- [ ] Tests and the device matrix
- [ ] Polish pass (slice 6 polish)

## Tests required
- Time zone and DST unit tests
- Scheduler tests with a fake clock and fake alarm service
- Instrumented test for boot reschedule logic if feasible; otherwise a documented manual matrix

## Manual check by the developer
- Create real events and rely on the reminders for several days; report any missed one with the settings in use

## Risks and watch-outs
- Xiaomi background limits are the main risk; use S03's results
- Fixed time vs all-day semantics: events are fixed in their stored time zone unless all-day

## Concepts you will meet (teaching mode)
- AlarmManager and exact alarms
- BroadcastReceiver and boot
- Notification channels and permissions
