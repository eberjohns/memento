# F14: Voice capture and transcript

**Slice:** 12  |  **Depends on:** F08, S05 result  |  **Status:** not started

## Context to load
- `docs/decisions/ADR-0010-stt-sherpa-onnx.md`
- `docs/spikes/S05-stt-benchmark.md` (results)
- `docs/04-security-and-privacy.md`

## Goal
Tap the mic, speak, get an editable transcript saved as a note or diary line, fully offline.

## In scope
- `SpeechRecognizer` interface in `:core`; sherpa-onnx implementation in `:app`
- Mic button on Home and in diary; record/stop; live text if the chosen model streams
- Model manager (download, size, delete; models not in git)
- Audio kept until the transcript is confirmed, then per setting (default delete)
- Transcript saved as raw text, edits go to body; `capture_method = voice`
- Microphone permission with graceful fallback to typing
- Hook for F12's parser: 'Make event' from a transcript

## Not in this feature
- Other languages
- Background recording

## Behavior and UX
- One large button, timer/waveform, stop and edit, save

## Data
- `captures` (voice), notes

## Offline and failure behavior
- Fully offline; errors keep the audio and offer retry

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Offline transcription works in airplane mode
- [ ] Failure never loses the recording
- [ ] Battery and speed match S05 within 20%
- [ ] Permission denial path is friendly

## Tasks
- [ ] Interface and implementation
- [ ] Recording service and audio storage
- [ ] Voice UI and model manager
- [ ] Retention setting
- [ ] Tests and a 20-capture accuracy log

## Tests required
- Fake recognizer for flows
- Retention and deletion tests

## Manual check by the developer
- Dictate real notes for a week

## Risks and watch-outs
- Model size and first-run download

## Concepts you will meet (teaching mode)
- Audio APIs and permissions
