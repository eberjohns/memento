---
name: start-task
description: Use at the start of every work session or slice. Loads only the context named in progress/CURRENT.md, checks the repo, creates the slice branch, and writes a short plan, explaining it in plain words, before any code.
---

# start-task

1. Read `progress/CURRENT.md`. Load only the files it lists, plus the last 30 lines of `progress/LOG.md`.
2. Run `git status`. If there are uncommitted changes you did not make, stop and ask.
3. Ensure you are on the slice branch named in `CURRENT.md`; create it from `main` if missing.
4. Read the active feature file fully: scope, acceptance criteria, tasks, "Not in this feature".
5. Check `progress/QUESTIONS.md` and `progress/FRICTION.md` for items tagged for this slice.
6. Append a "Session start" entry to `progress/LOG.md`: a plan of at most 8 bullets, each mapped to a task checkbox.
7. Tell the developer the plan in plain language (teaching mode), then begin with the first task.

If a feature file contradicts an ADR or invariant, stop and record the conflict in `progress/QUESTIONS.md`.
