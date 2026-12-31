# Testing strategy

Protect the user's data first, then flows, then looks. Most tests must run fast on the laptop.

| Layer | What | Where / tooling |
|---|---|---|
| Unit (pure) | Parser, ranking, recurrence, graph logic, context pack, id generation, conflict rules | `:core`, JUnit, run with `./gradlew :core:test`; fixed `Clock` |
| Database | DAOs and repositories: CRUD, soft delete, `rev` bump, relations, FTS, raw_text immutability | Room with an in-memory database; instrumented tests on the phone or emulator, or JVM tests if the agent sets up a working JVM Room test setup (record choice) |
| Migration | Open version N-1 with realistic synthetic data, migrate, assert | Room migration test helper + committed schema JSON |
| ViewModel | State transitions with fake repositories | JUnit + coroutine test utilities + Turbine for Flow |
| UI | Key flows: capture, undo delete, review proposals, Now screen | Compose UI tests |
| Manual | On the real phone each slice (listed in the checklist) | the developer |
| Device-only | Alarms and reminders, share intents, OCR | manual matrices recorded in the review request |

## Must-have tests by invariant
- `raw_text` is never changed by any repository method.
- Soft-deleted rows vanish from lists and search but stay in DB and export.
- Every write bumps `rev` and sets `updated_at`.
- Export then import into an empty DB gives identical logical content.
- Every migration preserves counts and key values.
- Auto-links are created only from explicit screen context (tests for each auto-link rule).
- Ranking is deterministic: same inputs, same order; table-driven cases from `08-graph-and-context.md`.
- Parser never returns a silent guess for ambiguous input (flags ambiguity).

## Synthetic data
A seed tool generates fake notes, tasks, habits, events, work logs and relations (unicode, long text, code). Never use real personal data in tests or screenshots.

## Benchmarks
Small scripts or tests for list scroll at 5,000 notes, FTS at 10,000, ranking at 2,000 tasks, day view with 1,000 completions, export time, startup time. Record numbers in `progress/LOG.md` when they change.

## Definition of done (every feature)
1. Acceptance criteria met, each with recorded evidence.
2. Build, lint and tests pass.
3. Schema change has migration and migration test.
4. Works offline and with AI features off.
5. Polish checklist passed for touched screens.
6. Docs and checklists updated; review request written.
7. Installed on the real phone and used for at least one real day when phone-facing.
