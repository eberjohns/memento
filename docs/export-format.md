# Memento Export Format (`.memento`)

**Format version:** `1`  |  **Container:** ZIP archive (`.memento`)

## Archive Layout
- `manifest.json` — metadata, record counts, and per-file SHA-256 checksums.
- `notes.json` — array of all `notes` rows (including soft-deleted rows).
- `tags.json` — array of all `tags` rows (including soft-deleted rows).
- `record_tags.json` — array of all `record_tags` rows (including soft-deleted rows).

## `manifest.json` Schema
```json
{
  "formatVersion": 1,
  "appVersion": "0.1.0",
  "createdAt": 1700000000000,
  "deviceId": "01900000-...",
  "counts": {
    "notes": 42,
    "tags": 5,
    "record_tags": 12
  },
  "sha256": {
    "notes.json": "<hex>",
    "tags.json": "<hex>",
    "record_tags.json": "<hex>"
  }
}
```

## Rules
- All columns are exported verbatim, including `raw_text`, `rev`, `deleted_at`, and `details`.
- Secrets, encryption keys, and local-only tables (`app_meta`, `notes_fts`) are never exported; `notes_fts` is rebuilt on restore.
- Restore runs in **replace** mode after verifying `formatVersion <= 1` and every file's SHA-256 checksum, and after creating an automatic pre-restore backup.
