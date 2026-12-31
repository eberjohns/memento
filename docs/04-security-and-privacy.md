# Security and privacy

Related ADRs: 0001, 0009.

## Principles
- Data stays on the user's devices. No cloud service or external AI API receives personal data unless the user explicitly triggers a specific action (for example sharing a context pack).
- Least privilege: request each Android permission only when its feature is first used, explain why, and degrade gracefully when denied.

## On the phone
- App-private storage for the database, attachments and backups (not world-readable). Exports and backups leave the app only when the user chooses where (Storage Access Framework or share sheet).
- `android:allowBackup` decision recorded in an ADR; default off for now so data does not silently leave via cloud backup. Our own `.memento` archive is the backup path.
- Secrets (future device tokens, OAuth tokens) in Android Keystore-backed storage, never in SQLite, logs, exports, or git.
- Optional app lock (biometric) is on the backlog; design screens so it can be added.
- `FileProvider` for sharing files; no `file://` URIs; sanitize file names; never auto-open received files.
- Release builds: no debug logging; no content in logs (invariant 13). "Copy diagnostics" produces a safe summary (versions, counts, error codes).

## Permissions used (introduced by the feature that needs it)
Notifications (`POST_NOTIFICATIONS`), exact alarms (`SCHEDULE_EXACT_ALARM`, with a settings deep link), boot completed (reschedule), photo picker (no broad storage permission), camera if capture is added later, microphone for voice (F14). No contacts, location or SMS access in v1.

## Intake safety
Shared text, URLs and images are untrusted input: never execute, never fetch URLs automatically, store as data, escape when rendering, show links as plain tappable text that opens in the browser on tap.

## Exports and AI context
Exports and context packs contain personal data: label clearly, warn before sharing, exclude secrets always, let the user choose scope.

## Later (network)
Pairing, pinned TLS, per-device tokens, rate limits, upload limits: see `03-sync-protocol.md`.

## Threats to keep in mind
Lost or stolen phone; accidental sharing of an export; logs leaking content; malicious shared files or links; stale paired device (later); notification content visible on the lock screen (offer a setting to hide details).
