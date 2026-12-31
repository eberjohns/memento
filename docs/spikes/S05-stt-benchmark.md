# S05: Speech-to-text benchmark (run just before F14, English only)

**Context to load:** `../decisions/ADR-0010-stt-sherpa-onnx.md`, `../features/F14-voice-capture.md`. Skill: `run-spike`.
**Time box:** 1 day. **Needs:** the phone and the developer's voice.

## Question
Which sherpa-onnx English model gives the best mix of accuracy (especially names, dates, times), speed, memory and battery on this phone? Is live streaming text worth it?

## Candidates (check the current sherpa-onnx model list)
A. Streaming Zipformer English (small, int8)  B. Whisper tiny.en (int8)  C. Whisper base.en (int8)  D. Vosk small English (fallback)

## Test set
30 recordings (5 to 20 s) of the developer: 10 event phrases ("Schedule the project review next Friday at 7 PM"), 8 notes with technical terms and names, 6 tasks with deadlines, 6 free thoughts of 30+ words, plus 5 in noise. Audio and reference transcripts stay outside git.

## Procedure
Standalone Android project in `spikes/S05/`: pick a model, record or load a clip, show transcript, time, memory. Record per model and clip: transcript, real-time factor, peak RAM, size on disk; compute WER overall, and exact-match rates for date/time tokens and names; 5-minute battery test per model; time to first partial for streaming.

## Results (fill in)
| Model | WER | Date/time exact | Names exact | RTF | Peak RAM | Size | Battery (5 min) |
|---|---|---|---|---|---|---|---|
| | | | | | | | |

## Decision rule
Pick the model with date/time exactness at least 90% and RTF under 1.0; among those the lowest WER. If streaming is within 5 points of the best non-streaming WER, prefer streaming. If none reach 90%, keep the best and rely on the review screen; flag to Claude.
