# ADR-0008: Raw text is immutable; the note is its own capture in v1

Status: accepted

## Context
Preserving the original must coexist with editing.

## Decision
`notes.raw_text` is written once; edits change `body`. A separate captures table arrives with voice and processing (F14, F18).

## Consequences
Original always recoverable; small duplication.

## Alternatives considered
Separate captures table now.
