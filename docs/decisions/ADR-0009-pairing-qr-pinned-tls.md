# ADR-0009: Pairing by QR, device tokens, pinned self-signed TLS (later)

Status: accepted

## Context
Local networks can include untrusted devices; Android blocks cleartext HTTP by default; mDNS is unreliable on hotspots.

## Decision
QR carries address, port, certificate fingerprint and a one-time code; device tokens are revocable; manual address entry is the fallback.

## Consequences
Works on hotspot with no internet.

## Alternatives considered
Plain HTTP; mDNS-only.
