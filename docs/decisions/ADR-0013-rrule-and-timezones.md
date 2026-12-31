# ADR-0013: Recurrence via RRULE; events store an IANA timezone; habits use local dates

Status: accepted

## Context
Recurrence must be deterministic and portable.

## Decision
`java.time` everywhere. RFC 5545 RRULE strings for recurring events and habit schedules. Evaluate a Kotlin/JVM recurrence library in F05 and record it.

## Consequences
ICS import/export is natural; DST edge cases need tests.

## Alternatives considered
Custom recurrence model.
