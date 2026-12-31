# S04: Look and feel, theme tokens

**Context to load:** `../05-ux-and-design-system.md`, `../../.agents/rules/30-ui-standards.md`. Skills: `run-spike`, `add-screen`, `explain-concept`.
**Time box:** about half a day. **Output type:** a small themed gallery inside `:designsystem` (not a feature).

## Question
What accent color, typography and component style make Memento feel calm and good on the phone, in light and dark?

## Procedure
1. In `:designsystem` create the Material 3 theme with tokens from the UX doc (color scheme from one seed, type scale, spacing constants, shapes, motion durations).
2. A gallery screen shows: capture box, note card, task row with chips, habit row, Now card, event card, tag chip, empty state, snackbar with Undo, bottom sheet, status pill; with a light/dark toggle.
3. Offer 2 or 3 candidate seeds/fonts. The developer picks. Save screenshots to `progress/screenshots/slice-00/`.
4. Check contrast, 130% font scale, and one-handed reach on the phone.
5. Show 3 candidate product names in the app bar for reactions (name still open).

## Decision rule
The developer chooses the look and name; the agent presents options and records the choice.

## Output
Final seed color and fonts recorded in the UX doc; product name decision (or explicit "later") in `progress/ROADMAP.md`.

**Decision (2026-12-31):**
- **Seed palette:** **Sage** (`#1B6B5A`, light & dark Material 3 schemes in `:designsystem`)
- **Product name:** **Memento**
- **UI polish:** Deferred until core features are built; keep the clean Sage Material 3 tokens for now.
