# F16: Pairing and QuickDrop

**Slice:** 10  |  **Depends on:** F15, S06 result  |  **Status:** not started

## Context to load
- `docs/03-sync-protocol.md`
- `docs/04-security-and-privacy.md`
- `docs/spikes/S06-lan-connectivity.md` (results)
- `docs/decisions/ADR-0009`

## Goal
Pair phone and laptop once; send text, code and files between them quickly.

## In scope
- Ktor HTTPS host in the desktop app (off by default, clear on/off state), certificate generation
- QR pairing, device tokens, revoke
- QuickDrop text/code/files with resumable blob transfer, expiry, progress
- Phone: Android share target routes to QuickDrop as an option

## Not in this feature
- Data sync (F17)

## Behavior and UX
- Status pill; 'Laptop not reachable' never blocks anything

## Data
- `devices`, `quickdrop_items`, `attachments`

## Offline and failure behavior
- Laptop off: queue and retry

## Acceptance criteria (record evidence for each in `progress/LOG.md`)
- [ ] Pairing under 30 s on hotspot with internet off
- [ ] Wrong fingerprint or expired code rejected
- [ ] Revoked device gets 401
- [ ] 500 MB file resumes after interruption with bounded memory
- [ ] No content in logs

## Tasks
- [ ] Host, pairing, token store
- [ ] Phone client and pinned TLS
- [ ] QuickDrop UI both sides
- [ ] Tests and security review (checkpoint with Claude)

## Tests required
- Auth, rate limit, size limit tests; resume tests

## Manual check by the developer
- Pair for real; send code both ways; revoke and re-pair

## Risks and watch-outs
- Android cleartext rules; Windows Firewall prompt

## Concepts you will meet (teaching mode)
- Networking and certificates
