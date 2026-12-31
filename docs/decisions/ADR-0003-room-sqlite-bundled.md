# ADR-0003: Room on SQLite with the bundled driver; full-text search verified by spike

Status: accepted

## Context
Need typed storage, migrations, reactive queries and fast search, offline.

## Decision
Room with the bundled SQLite driver (consistent SQLite across devices and ready for desktop JVM). Full-text search via FTS; spike S01 decides FTS5 vs Room's FTS4 support on the target phone.

## Consequences
Strong migration tooling and testability. If FTS5 is unavailable through Room, use FTS4 or raw SQL on the bundled driver; decided by evidence in S01.

## Alternatives considered
Realm/ObjectBox (weaker relational and migration story); raw SQLite (no typed queries).
