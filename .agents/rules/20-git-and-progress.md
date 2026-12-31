# Git and progress tracking

- **Branch per slice:** `slice-NN-short-name` from `main`. Merge to `main` after the review request is written; tag `slice-NN-done`.
- **Commits:** small, imperative, prefixed `feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`. One logical change each. Never commit build output, `local.properties`, keystores, or secrets.
- **Push** at the end of every session so the developer and Claude can see progress.
- **Progress files to keep current:**
  - `progress/LOG.md`: append-only; per session: date, what changed, evidence, next step.
  - Feature file task boxes and `progress/checklists/slice-NN.md`: tick only with evidence in the log.
  - `progress/QUESTIONS.md`, `progress/FRICTION.md`, `progress/LEARNING.md`.
  - `progress/CURRENT.md`: always points at the active slice and its files.
- **Review request** at the end of each slice: `progress/reviews/slice-NN.md` (template in `templates/`).
- Never rewrite pushed history; never force-push `main`.
