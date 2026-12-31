# ADR-0018: 'What can I do now?' is deterministic filtering and scoring, not AI

Status: accepted

## Context
The result must be predictable, explainable, instant and offline.

## Decision
Hard-requirement filter plus a weighted score (urgency, priority, fit, momentum, habit slot, staleness) defined in `docs/08-graph-and-context.md`, implemented in `:core`, unit-tested with a fixed clock, with reasons shown per item.

## Consequences
Trustworthy and tunable; weights are constants that can be adjusted after real use.

## Alternatives considered
LLM ranking (opaque, slow, offline-unfriendly).
