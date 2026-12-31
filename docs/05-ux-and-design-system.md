# UX and design system (Jetpack Compose, Material 3)

Implemented in the `:designsystem` module. Slice 0 spike S04 produces the first tokens.

## Product feel
Quiet and focused, like a good notebook with a smart assistant. Generous whitespace, one accent color, clear hierarchy, soft motion. Capture and "Now" beat everything.

## Home screen (the heart)
Top to bottom: a capture box (focused on open), a **Now** card (preset chips such as "Bus", "Train offline", "Home"; top three suggestions with reasons; "See all"), today's habits with one-tap done, today's events, recent notes. Quiet cards, no clutter.

## Navigation
Bottom bar: **Home**, **Notes**, **Plan** (tasks, habits, calendar), **Diary**, **More** (jobs, places, projects, settings, backup). A capture button is reachable everywhere. Destinations appear only when their feature exists.

## Design tokens (spec; values from S04)
- Color: Material 3 scheme from one seed accent; light and dark complete; semantic roles for success, warning, error; AA contrast.
- Type: one UI family, one monospace; scale display/title/body/label/mono; supports 130% font scale.
- Spacing: 4dp base scale (4, 8, 12, 16, 24, 32, 48) only.
- Shape: two radii (small 8dp, large 16 to 24dp).
- Elevation: tonal surfaces and hairline borders over heavy shadows.
- Motion: 150 ms state changes, 250 ms transitions; respect "remove animations".
- Icons: one outlined set, 24dp.

## Core components
Capture box, note card, task row (title, chips for time/device/internet/deadline, progress), habit row (check + minutes), Now card, relation chip and backlinks panel, event card, day timeline, tag chip, empty state, snackbar with Undo, bottom sheet, status pill, review card (proposal with confirm/edit), settings tile. Build each once in `:designsystem` with previews.

## Interaction rules
- Autosave drafts; no save buttons for text.
- Requirement chips on tasks are optional and one tap; sensible defaults (phone, anywhere, offline OK) so adding a task takes seconds.
- Review screens batch confirmations: "Confirm all" with per-item edit.
- Every destructive action has Undo for at least 5 seconds; trash is visible.
- Never show a raw error: say what happened, what is safe, what to do.
- Status shown quietly (small pill), never blocking modals.

## Empty, loading, error
Each screen defines all three; empty states teach the next action in one line plus a button.

## Accessibility
Content descriptions, 48dp targets, no color-only meaning, TalkBack basics, font scale 130%.

## Polish checklist (end of every slice)
- [ ] Light and dark look right on every touched screen
- [ ] 130% font scale: no clipping or overlap
- [ ] Empty, loading, error states exist and look intentional
- [ ] No hard-coded colors, sizes, or spacing (search the diff)
- [ ] Previews exist for each state
- [ ] Smooth on the POCO (no visible jank)
- [ ] Back gesture and keyboard behave (keyboard never covers the focused field)
- [ ] Undo exists for destructive actions
- [ ] One-handed use works for the main flow
- [ ] Screenshots (light and dark) saved to `progress/screenshots/slice-NN/`
