# ADR-0011: Date, time and event parser is pure Kotlin and runs on the phone

Status: accepted

## Context
Poster and text parsing must work offline and instantly.

## Decision
A rule-based English parser lives in `:core` and produces proposals with per-field provenance; ambiguity is flagged, never guessed. A large test corpus drives it.

## Consequences
Instant, offline, testable. Covers common phrases; failures are visible and become new tests.

## Alternatives considered
LLM extraction for core flow (not deterministic); laptop-only extraction.
