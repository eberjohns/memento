# ADR-0010: Speech-to-text runtime: sherpa-onnx (Kotlin/Android API), English

Status: accepted

## Context
Need offline English STT on a mid-range phone, later also on the laptop.

## Decision
Use sherpa-onnx behind a `SpeechRecognizer` interface. Spike S05 (before voice work) picks the model (streaming Zipformer vs Whisper tiny/base.en) by measuring on the phone. Vosk is the fallback.

## Consequences
One runtime across devices; model choice waits for measurements.

## Alternatives considered
Android system recognizer (not guaranteed offline); Vosk alone.
