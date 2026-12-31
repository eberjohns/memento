---
name: run-spike
description: Use for early experiments and any time a technical choice needs measuring before committing. Runs a time-boxed experiment from a spike file, records real measurements, and recommends a decision.
---

# run-spike

1. Read the spike file in `docs/spikes/`: question, procedure, measurements, decision rule.
2. Put throwaway code in `spikes/<id>/` as a tiny standalone Android project (own Gradle project, never imported by `:app`) with a `README.md` explaining how to run it. It may be rough but must run.
3. Measure on the **real phone**, not only an emulator. Tell the developer the exact steps (install, tap, read the screen). Never invent numbers; if you cannot measure, say "waiting for measurements".
4. Record results in the spike file's Results table with date, device, versions, raw numbers.
5. Apply the decision rule; state the recommendation and what would change it.
6. If a decision follows, use `write-adr` and stop for review.
