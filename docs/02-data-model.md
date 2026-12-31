# Data model (graph-first, SQLite via Room)

Related ADRs: 0003, 0006, 0008, 0013, 0017. The Room code is authoritative; update this file in the same commit as any schema change. Why SQLite and not a document database: ADR-0017.

## Conventions
- IDs: UUIDv7 as TEXT, created on the device.
- Timestamps: INTEGER UTC epoch ms. Local calendar dates (occurrence day, diary day): TEXT `YYYY-MM-DD`.
- Booleans INTEGER 0/1. Enums stored as TEXT names. Money as integer minor units plus currency code.
- `details` columns: JSON TEXT for type-specific extras, each with a `@Serializable` class in `core` (so extras stay typed and versioned, `v` field inside). Anything you filter or sort by must be a real column, not inside `details`.

## Standard record columns (every record table)
| Column | Meaning |
|---|---|
| `id` | UUIDv7 primary key |
| `created_at`, `updated_at` | epoch ms; `updated_at` set by the repository |
| `deleted_at` | soft delete (tombstone) |
| `device_id` | device that wrote the last change |
| `rev` | +1 on every write |
| `synced_rev` | last `rev` the hub accepted; NULL if never synced. Dirty when `synced_rev IS NULL OR synced_rev < rev`. Unused until sync slices |
| `server_seq` | hub-assigned order; NULL until synced |

## Core records
**notes**: `title?`, `raw_text` (immutable), `body`, `note_type` (`generic|moment|song|media|research|reference|diary_extra`), `capture_method` (`typed|voice|shared|import`), `occurred_at` (when it happened; defaults to `created_at`; used by the day view), `pinned`, `details`.
**tags**, **record_tags** (`record_type`, `record_id`, `tag_id`).
**projects**: `title`, `description`, `status` (`active|paused|done|archived`), `details`.
**places**: `name`, `kind` (`home|college|shop|venue|station|other`), `address?`, `lat?`, `lng?`, `details`.
**jobs**: `title`, `kind` (for example `camera_work`), `status` (`active|paused|ended`), `details`. A job links to places and shops through relations.
**work_logs**: `job_id`, `work_date`, `started_at?`, `ended_at?`, `summary`, `counts` (JSON map such as `{"videos":3}`), `earnings_minor?`, `currency?`, `details`. Place via relation `located_at`.
**habits**: `title`, `schedule` (JSON: weekdays or RRULE), `target_minutes?`, `slot_start_min?`, `slot_end_min?` (optional time slot, minutes from midnight), `active`, `details`.
**tasks**: `title`, `status` (`todo|doing|done|cancelled`), `priority` (0 to 3), `progress_pct` (0 to 100), `est_minutes?`, `deadline_at?`, `deadline_all_day`, `devices` (set: `phone`, `laptop`), `needs_internet?` (NULL = any), `place_kind?` (NULL = anywhere; for example `home`), `hardware` (JSON list, for example `["camera","guitar"]`), `notes`, `completed_at?`, `details`.
**checklists**: `title`, `kind` (`template|instance`), `template_id?`, `details`. Instances attach to something by relation (an event's carry list, a work log's job checklist). **checklist_items**: `checklist_id`, `text`, `position`, `checked_at?`.
**completions** (append-only history): `subject_type` (`habit|task|checklist_item`), `subject_id`, `occurrence_date?`, `completed_at`, `minutes?`, `progress_pct?`, `note?`, `voided_at?`. Habit streaks, "done today", the diary and AI context all read from here.
**events**: `title`, `start_at`, `end_at?`, `tz`, `all_day`, `event_type` (`competition|hackathon|meeting|academic|appointment|personal|deadline|job`), `status` (`proposed|confirmed|attended|missed|cancelled`), `rrule?`, `result?` (`participated|won|placed|none`), `details` (typed JSON: `mode` online|offline|hybrid, `fee_minor`, `fee_basis` per_person|per_team|total|unknown, `prize_pool_minor`, `team_min`, `team_max`, `organizer`, `partners`, `links` list, `contacts` list of name+phone (personal data: never logged), `requirements` list such as ID proof, `perks` such as food and certificate, `registration_deadline_at`, `travel plan`), `reminder_rules` (JSON). A registration deadline also creates a separate **task** ("Register for ...") so it ranks in "What can I do now?". Sub-events link to a parent fest event with relation `part_of`.
**trips**: `title` (occasion), `mode` (`train|bus|car|walk|other`), `from_place_id?`, `to_place_id?`, `depart_at?`, `arrive_at?`, `vehicle_label?` (for example train number), `boarded_at_text?`, `carrying` (JSON list), `status` (`planned|active|done`), `details`. Event link by relation.
**context_presets**: `name`, `minutes`, `devices` (set), `online`, `place_kind?`, `builtin`. Built-ins: "Bus to college", "Train, no internet", "At home with laptop", "Waiting 10 min".
**expenses**: `amount_minor`, `currency`, `category`, `paid_at`, `description`, `details`; linked to events or jobs by relation.
**diary_entries**: `entry_date` (unique among non-deleted), `body`, `details`. Days themselves are not stored; they are queries (see `08-graph-and-context.md`).
**attachments**: `kind` (`poster|certificate|photo|receipt|audio|other`), `file_name`, `mime`, `size_bytes`, `sha256`, `local_path`; owner via relation `attached_to`.
**intake_items**: `source_app?`, `received_at`, `text?`, `uris` (JSON), `status` (`new|processing|parsed|confirmed|discarded|failed`), `group_id?`, `parsed` (JSON).
**proposals**: `target_type`, `fields` (JSON), `field_provenance` (JSON per field: `deterministic|ocr|ml|user`, plus confidence), `source_refs` (JSON), `status` (`needs_review|confirmed|dismissed`), `resulting_record_id?`.
**relations** (the graph edges): `source_type`, `source_id`, `target_type`, `target_id`, `relation_type`, `origin` (`manual|auto|suggested_confirmed`). Unique per (source, target, type) among non-deleted. Vocabulary in `08-graph-and-context.md`.

## Local-only tables (not synced)
`notes_fts` (search index), `reminders` (materialized alarms rebuilt from events/habits; fields: `subject_type`, `subject_id`, `kind` (`day_before|morning|travel|slot|custom`), `fire_at`, `status`), `app_meta` (key/value: schema info, `device_id`, settings), `conflict_log` (sync slices).

## Later tables
captures and processing jobs (voice, F14/F18), vault_entries (F19), sources and import_jobs (F20), devices and quickdrop (F16).

## Rules
- Adding a table: skill `add-entity`. Changing one: skill `write-migration`.
- Never store derived data without provenance (method, version, confirmation).
- Relations are rows, not foreign keys, so any record can link to any other and the export stays portable. Real foreign keys are used only for tight ownership (`checklist_items.checklist_id`, `work_logs.job_id`).
- Deleting a record soft-deletes it and leaves its relations; queries ignore relations whose endpoint is deleted.
