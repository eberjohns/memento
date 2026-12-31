# ADR-0006: UUIDv7 ids, sync-ready columns, soft deletes, repository-only writes

Status: accepted

## Context
Retrofitting ids and tombstones later would mean migrating real data.

## Decision
Every record table has `id`, `created_at`, `updated_at`, `deleted_at`, `device_id`, `rev`, `synced_rev`, `server_seq`. All writes go through repositories. Dirty tracking uses `rev` vs `synced_rev`; no separate change log until sync needs one. First sync pushes everything.

## Consequences
Small overhead now, big savings at sync time. Disk grows until retention cleanup exists.

## Alternatives considered
Auto-increment ids; adding columns later; a change-log table now.
