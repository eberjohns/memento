# LifeOS: Agent Entry Point

LifeOS is a local-first personal "life graph" app for Android, written in Kotlin with Jetpack Compose. It connects notes, habits, tasks, events, jobs, diary days, places and files, and answers "what should I do right now?" for the situation the developer is in. One developer, a **beginner in Kotlin and Android**, using you to build and Claude (a separate chat) to review. Desktop and sync come later.

## Read order (always)
1. `progress/CURRENT.md`: the active slice and the exact files to load.
2. Only the files it lists. **Do not bulk-read `docs/`.**
3. Need something else? Find the one file via `docs/INDEX.md`. `docs/reference/` (the original SRS) is background only.

## Hard invariants (full list: `.agents/rules/00-invariants.md`)
- Saving never depends on network, a computer, or AI.
- `notes.raw_text` is written once, never updated.
- Every record table has the sync columns; deletes are soft; IDs are UUIDv7.
- All writes go through repositories. UI never touches DAOs.
- Every schema change has a Room migration, a migration test, and an automatic pre-migration backup.
- Inferred data (parsed dates, guessed links, AI output) is a proposal until the user confirms.
- No secrets or real personal data in the repo, logs, or fixtures.

## Teaching mode (the developer is learning)
Follow `.agents/rules/05-teaching-mode.md`: explain in plain words before and after each task, define new terms once, say exactly how to run and what to look for, keep code simple and commented with the *why*.

## Working loop
`start-task` skill, then build in small steps, then `finish-task`, then `request-review`, then **stop** and tell the developer what to try and what to report.

## Rules of engagement
- Build only what the current feature file lists. New ideas go to `docs/BACKLOG.md`.
- Never invent library APIs. Check official docs for the **current** version, pin it in `gradle/libs.versions.toml`, and note why in `docs/DEPENDENCIES.md`.
- Accepted ADRs in `docs/decisions/` are binding. To change one, write a new ADR (skill `write-adr`) and stop for review.
- When unsure: write the question in `progress/QUESTIONS.md`, continue with the safest assumption, flag it in the review request.
- Tick checkboxes only with evidence in `progress/LOG.md`.

## Repo layout
See `docs/01-architecture.md`, section "Gradle modules". Build, test and run commands live in `progress/COMMANDS.md`.
