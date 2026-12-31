# ADR-0016: Incremental slices, no calendar; checkpoints at risky points

Status: accepted

## Context
The developer wants to build fast, but feedback and safety still matter.

## Decision
Work proceeds in ordered slices, each ending with something installed and used. Mandatory review checkpoints with Claude: after the graph core (slice 2), before sync (slice 11), and after any migration touching real data. Polish passes after slices 3 and 6.

## Consequences
Speed without losing safety. No dates to miss.

## Alternatives considered
Fixed weekly schedule.
