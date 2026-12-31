# Decisions (ADRs)

Accepted ADRs are binding. To change one write a new ADR that supersedes it (skill `write-adr`).

| ADR | Title | Status |
|---|---|---|
| [0001](ADR-0001-local-first-phone-first.md) | Local-first, phone-first | accepted |
| [0002](ADR-0002-kotlin-native-android-compose.md) | Native Android with Kotlin and Jetpack Compose | accepted |
| [0003](ADR-0003-room-sqlite-bundled.md) | Room on SQLite with the bundled driver; full-text search verified by spike | accepted |
| [0004](ADR-0004-hub-star-topology.md) | Laptop is the hub; star topology (later) | accepted |
| [0005](ADR-0005-ktor-hub-python-worker-later.md) | Hub in Kotlin (Ktor) inside the desktop app; Python only as a later optional worker | accepted |
| [0006](ADR-0006-ids-and-sync-ready-columns.md) | UUIDv7 ids, sync-ready columns, soft deletes, repository-only writes | accepted |
| [0007](ADR-0007-sync-v1-conflicts.md) | Sync v1: row-level conflicts with base_server_seq and conflict copies for note bodies | accepted |
| [0008](ADR-0008-raw-text-immutable.md) | Raw text is immutable; the note is its own capture in v1 | accepted |
| [0009](ADR-0009-pairing-qr-pinned-tls.md) | Pairing by QR, device tokens, pinned self-signed TLS (later) | accepted |
| [0010](ADR-0010-stt-sherpa-onnx.md) | Speech-to-text runtime: sherpa-onnx (Kotlin/Android API), English | accepted |
| [0011](ADR-0011-parser-pure-kotlin-on-device.md) | Date, time and event parser is pure Kotlin and runs on the phone | accepted |
| [0012](ADR-0012-file-imports-before-oauth.md) | File-based imports before OAuth connectors | accepted |
| [0013](ADR-0013-rrule-and-timezones.md) | Recurrence via RRULE; events store an IANA timezone; habits use local dates | accepted |
| [0014](ADR-0014-android-stack-defaults.md) | Android stack defaults | accepted |
| [0015](ADR-0015-gradle-modules.md) | Gradle modules: app, designsystem, data, core; spikes separate | accepted |
| [0016](ADR-0016-incremental-slices.md) | Incremental slices, no calendar; checkpoints at risky points | accepted |
| [0017](ADR-0017-graph-first-sqlite-json-details.md) | Graph-first model on SQLite: typed tables, a relations edge table, JSON `details` columns | accepted |
| [0018](ADR-0018-deterministic-context-ranking.md) | 'What can I do now?' is deterministic filtering and scoring, not AI | accepted |
| [0019](ADR-0019-beginner-teaching-mode.md) | Teaching mode for a beginner developer | accepted |
