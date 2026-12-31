---
name: finish-task
description: Use when a session or slice is complete. Runs build, lint and tests, verifies acceptance criteria with evidence, updates checklists, log and docs, commits, pushes, tags the slice, and tells the developer how to try it.
---

# finish-task

1. Run the commands in `progress/COMMANDS.md`: build, unit tests, lint, and instrumented tests if the slice touched the database or Android services. Fix failures; never weaken tests to pass.
2. Walk each acceptance criterion. Record evidence in `progress/LOG.md` (test name, command output, screenshot path, measurement).
3. Tick task boxes (feature file and slice checklist) only with evidence. Leave others unticked and say why.
4. Run the polish checklist from `docs/05-ux-and-design-system.md` for touched screens; save screenshots to `progress/screenshots/slice-NN/` (light and dark).
5. Update drifted docs: `docs/02-data-model.md`, `docs/DEPENDENCIES.md`, `progress/COMMANDS.md`, `docs/learn/` if new concepts appeared.
6. Out-of-scope ideas go to `docs/BACKLOG.md`.
7. Commit and push the branch.
8. If the whole slice is done: run `request-review`, update `progress/ROADMAP.md` and `progress/CURRENT.md`, merge to `main`, tag `slice-NN-done`.
9. Tell the developer: what works now, how to install it on the phone, what to try first, what to report back, and one small "change it yourself" exercise (teaching mode).
