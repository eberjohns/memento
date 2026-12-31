# Slice 12: Voice capture

**Branch:** `slice-12-voice`  |  **Tag when done:** `slice-12-done`  |  **Features:** F14, S05

## Context to load (only these)
- `docs/features/F14-voice-capture.md`
- `docs/spikes/S05-stt-benchmark.md`
- `docs/decisions/ADR-0010-stt-sherpa-onnx.md`
- Tasks and acceptance criteria live in the feature file(s); this checklist adds the gates.

## Definition of done for the slice
- [ ] S05 results recorded and model chosen
- [ ] Offline transcription works; failures never lose audio
- [ ] Accuracy log of 20 real captures

## Standard gates
- [ ] Build, lint and tests pass (`progress/COMMANDS.md`)
- [ ] New or changed schema has a migration and a migration test
- [ ] Works with network off and AI off where relevant
- [ ] Polish checklist passed for touched screens (`docs/05-ux-and-design-system.md`)
- [ ] Installed on the real phone and used for at least one real day
- [ ] `progress/LOG.md`, feature checklists, `progress/ROADMAP.md`, `docs/` and `progress/LEARNING.md` updated
- [ ] Teaching exercise given and done (a small change the developer makes themselves)
- [ ] Review request written at `progress/reviews/slice-12.md`
- [ ] Merged to `main`, tagged `slice-12-done`

## What to send Claude
Send the accuracy log and battery observations. (Voice is independent of desktop and sync; you may do this slice earlier if you want.)
