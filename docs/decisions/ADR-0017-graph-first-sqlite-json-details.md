# ADR-0017: Graph-first model on SQLite: typed tables, a relations edge table, JSON `details` columns

Status: accepted

## Context
Records have different properties (hackathons, jobs, trips), everything must connect, and AI context should be easy. Document stores were considered.

## Decision
Keep SQLite. Typed columns for what is filtered or sorted; a typed-JSON `details` column for extras; a generic `relations` table as graph edges with `origin`; an append-only `completions` history; days are queries. Recursive CTEs traverse the graph.

## Consequences
Full-text search, transactions, tested migrations and relational queries (needed by 'What can I do now?') stay available. Any record serializes to JSON for AI context. Revisit only if a spike shows real pain.

## Alternatives considered
Document database (weaker filtering, migrations, search); a graph database (overkill).
