# Invariants (always on)

Breaking any of these is a bug, even if tests pass.

## Data
1. **Local save first.** A save writes to the local database and returns. No network, computer, or AI call may sit in that path.
2. **Raw is sacred.** `notes.raw_text` (and any future `raw_*` column) is set at insert and never updated. Edits go to `body`. A test enforces this.
3. **Sync columns on every record table:** `id` (UUIDv7 text), `created_at`, `updated_at` (UTC epoch ms), `deleted_at` (nullable), `device_id`, `rev`, `synced_rev` (nullable), `server_seq` (nullable). See `docs/02-data-model.md`.
4. **Soft delete only.** Hard delete only in "empty trash" or a retention job.
5. **All writes go through repositories**, which bump `rev`, set `updated_at` and `device_id`. UI and ViewModels never call DAOs directly.
6. **Time:** store UTC epoch ms. Local calendar dates (habit occurrence day, diary day) are `YYYY-MM-DD` text. Events also store an IANA timezone id. Never rely on the device's current zone implicitly.
7. **Migrations:** every schema change bumps the Room version, has a migration, a migration test from the previous version with realistic data, and an automatic pre-migration backup.
8. **History is append-only where it matters:** completions (habit, task, checklist item) are rows in `completions`; unchecking adds or voids a row, it never rewrites history silently.

## Graph
9. Relations are rows in `relations` with an `origin` (`manual`, `auto`, `suggested_confirmed`). Auto links come only from explicit app context (the screen the user was on), never from guessing text. Text guesses are proposals.

## Intelligence
10. Core features work with every ML/AI feature off and no network.
11. Anything inferred (dates from a poster, event details, link suggestions, AI output) is stored as a proposal with method and confidence and applied only after the user confirms. Ambiguity is shown, never silently resolved.

## Privacy and safety
12. No secrets, tokens, real personal data, or screenshots of real data in the repo, logs, or test fixtures. Use synthetic data.
13. Logs never contain note text, transcripts, OCR text, or file contents.
14. Destructive actions offer Undo or a visible trash.
15. Nothing leaves the phone (share, export, AI context) unless the user explicitly triggers it.

## Process
16. Build only what the current feature file lists; park ideas in `docs/BACKLOG.md`.
17. Accepted ADRs are binding; change them only with a new ADR.
