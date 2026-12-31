# Prompt 04: Fix a bug

---
Bug: <what happened, what I expected, steps, and what I saw on the phone>.

First reproduce it with a failing test (or exact manual steps if it cannot be tested). Read only the files for the failing area (find them via `docs/INDEX.md` and the feature file). Explain the root cause to me in plain words, fix the cause not the symptom, check that no invariant in `.agents/rules/00-invariants.md` is affected (especially data safety), add the test, run all checks, commit with a `fix:` message, and log it. If it was a design flaw, propose an ADR instead of patching around it.
---
