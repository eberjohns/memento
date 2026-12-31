# Sync protocol (hub and phone): LATER slices (F15 to F17)

Do not build before the phone app is solid. This file exists so earlier design (sync columns, repositories) stays compatible. Related ADRs: 0004, 0005, 0006, 0007, 0009.

## Roles
The laptop is the **hub** (canonical copy), running an HTTPS server (Ktor) inside the desktop app. The phone is a **client**. The phone pulls laptop changes when it next connects; the hub does not push.

## Dirty tracking (no separate change log)
A row is dirty when `synced_rev IS NULL OR synced_rev < rev`. The first sync pushes every row (initial snapshot). Because every write goes through repositories (invariant 5), this is reliable. Tombstones (`deleted_at`) sync like any row.

## Pairing (F16)
Desktop shows a QR: protocol version, hub id, addresses, port, certificate SHA-256 fingerprint, one-time pair code (expires in 2 minutes). Phone scans, verifies the fingerprint, exchanges the code for a device token (stored hashed on the hub, in Android Keystore-backed storage on the phone). Manual address entry is the fallback. Self-signed TLS with a pinned fingerprint; Android blocks cleartext HTTP by default.

## Endpoints (under `/api/v1`)
`GET /health`, `POST /pair`, `POST /sync/push` (batches of 200), `GET /sync/pull?since=<server_seq>`, `POST|GET /blobs/{sha256}` (range requests, resumable), `POST|GET|DELETE /drop` (QuickDrop).

## Change envelope
```json
{ "change_id": "uuidv7", "entity": "notes", "entity_id": "uuidv7",
  "base_server_seq": 41, "device_id": "uuidv7", "client_updated_at": 1790000000000,
  "data": { "...row..." } }
```

## Hub apply rules (idempotent)
1. Already-applied `change_id`: return stored result.
2. Hub row's `server_seq` equals `base_server_seq` (or row is new): accept and assign the next `server_seq`.
3. Else conflict: for `notes.body` keep both (newer stays; older becomes "Conflict copy of ..." linked by `derived_from`); for others the newer `client_updated_at` wins and the loser goes to `conflict_log`. Order is by `server_seq`, never device clocks.

## Client rules
Push dirty rows oldest first, mark `synced_rev` only after acceptance; pull until `has_more` is false; advance the cursor only after applying a batch; blobs transfer separately by sha256 and are verified after download. Hub restored from backup bumps `hub_epoch`; clients offer a safe full resync.

## Windows specifics
Request a firewall rule (private networks) on first run; hotspot IPs change so always show current addresses.
