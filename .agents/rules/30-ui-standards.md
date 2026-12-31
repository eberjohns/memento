# UI standards (Jetpack Compose)

Details: `docs/05-ux-and-design-system.md`.

- Use only theme tokens from the `designsystem` module (colors, typography, spacing, shapes). No hard-coded colors, text sizes, or magic spacing numbers.
- Capture and "Now" are one tap from anywhere. Primary actions sit in thumb reach (bottom half).
- Every list/screen has empty, loading and error states. Add `@Preview` for each screen state (light and dark).
- Light and dark themes both work. Check at 130% font scale.
- Touch targets at least 48dp. Content descriptions on icon buttons.
- Destructive action: Undo snackbar preferred over confirm dialogs.
- Animations under 300 ms, purposeful, never block input.
- Keep screens stateless where possible: state in the ViewModel, events up, state down.
- Speed is UI: opening the app to a focused capture field must feel instant. Measure on the POCO and log it.
- Before finishing a screen run the polish checklist in the UX doc.
