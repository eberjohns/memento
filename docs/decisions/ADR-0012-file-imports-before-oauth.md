# ADR-0012: File-based imports before OAuth connectors

Status: accepted

## Context
Spotify development mode needs Premium for the app owner, limited users and fewer endpoints; YouTube cannot read the native Watch Later list, and external apps in Testing status get refresh tokens that expire after 7 days (checked Dec 2026).

## Decision
Implement ICS import and account data exports (Spotify data download, Google Takeout) first; OAuth connectors only where file import falls short (F20).

## Consequences
No token handling early; imports are snapshots with provenance.

## Alternatives considered
OAuth first.
