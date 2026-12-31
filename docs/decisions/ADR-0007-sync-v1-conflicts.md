# ADR-0007: Sync v1: row-level conflicts with base_server_seq and conflict copies for note bodies

Status: accepted

## Context
Conflicts will be rare but must never lose data.

## Decision
Clients send `base_server_seq`; the hub fast-forwards when it matches, otherwise the newer `client_updated_at` wins, the loser goes to `conflict_log`, and `notes.body` conflicts keep both. Order is by `server_seq`, never device clocks.

## Consequences
Simple and safe; field-level merge can come later.

## Alternatives considered
Field-level LWW; CRDT text; pure last-write-wins.
