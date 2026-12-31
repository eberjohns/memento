# ADR-0005: Hub in Kotlin (Ktor) inside the desktop app; Python only as a later optional worker

Status: accepted

## Context
A second backend language doubles schemas and logic before any ML exists.

## Decision
When the desktop app starts, the sync host is a Ktor server inside it, sharing `:core` and `:data`. Python appears only in F18 as a separate worker process using the hub HTTP API.

## Consequences
One schema and one sync implementation. Sync runs only while the desktop app is open (tray, autostart).

## Alternatives considered
FastAPI from the start.
