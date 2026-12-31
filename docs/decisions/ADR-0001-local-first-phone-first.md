# ADR-0001: Local-first, phone-first

Status: accepted

## Context
The developer captures most information on the phone, often offline. Core use must not need internet, a computer, or AI.

## Decision
Each device keeps a full local SQLite database. Saves never wait on a network. The phone app is built to be complete first; desktop and sync come after.

## Consequences
The phone app is useful from the first slice. Sync must be compatible from day one (ADR-0006) but is built later.

## Alternatives considered
Cloud-first backend (privacy, offline, cost); laptop-first (capture happens on the phone).
