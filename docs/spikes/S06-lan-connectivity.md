# S06: Phone to laptop connectivity (run just before F16, later)

**Context to load:** `../03-sync-protocol.md`, `../04-security-and-privacy.md`, `../decisions/ADR-0009-pairing-qr-pinned-tls.md`. Skill: `run-spike`.

## Question
Can the phone reach a small HTTPS server in the desktop app over home Wi-Fi and over a hotspot, with a pinned self-signed certificate?

## Procedure
Standalone Ktor server (JVM) with a generated self-signed cert, `GET /api/v1/health`, `POST /echo`; and a phone app that pins the fingerprint and calls it. Test: same Wi-Fi; laptop on the phone's hotspot; phone on the laptop's hotspot; wrong fingerprint must fail. Record Windows Firewall behavior, round-trip time, 50 MB upload, behavior with the app backgrounded.

## Results (fill in)
| Setup | Reachable | Pin works | Firewall steps | RTT | 50 MB upload | Notes |
|---|---|---|---|---|---|---|
| | | | | | | |

## Decision rule
ADR-0009 stays if reachable on Wi-Fi and at least one hotspot setup. Otherwise write a new ADR with the measured failure.
