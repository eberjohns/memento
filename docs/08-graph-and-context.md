# Graph, day view, "What can I do now?", and AI context pack

Related ADRs: 0017, 0018. Implemented mostly in `:core` (pure logic) with queries in `:data`.

## 1. Relations (edges)
| relation_type | Meaning (source -> target) | Typical |
|---|---|---|
| `belongs_to` | record is part of a container | note -> project, task -> project, work_log -> job |
| `links_to` | generic reference | note -> note |
| `mentions` | text mentions a record | diary_entry -> event |
| `derived_from` | created from another | event -> intake_item, conflict copy -> note |
| `located_at` | where something happened | event -> place, work_log -> place, trip -> place |
| `part_of` | step or sub-item | task -> task, event -> event (sub-event of a fest) |
| `for_event` / `for_job` | checklist or expense belongs to | checklist -> event, expense -> event |
| `attended` | participation | event -> place or trip |
| `attached_to` | file belongs to | attachment -> event/note |
| `evidence_for` | supports a claim | attachment/note -> vault entry |

`origin`: `manual` (user linked), `auto` (created because of the app screen context), `suggested_confirmed` (a suggestion the user accepted).

**Auto-link rules (deterministic, never from guessing text):**
- Creating a record while viewing a project/job/event page links it `belongs_to`/`for_*` that record.
- Completing a task or habit from within a project page links the completion's subject to the project.
- Starting a work log from a job page links it. Logging an expense from an event links it.
- Text-based guesses (a note mentions "Anita" or "hackathon") become **suggestions** the user can accept; accepting writes `suggested_confirmed`.

## 2. Graph queries (in `:data`, logic in `:core`)
- `neighbors(type, id, depth = 1..3, types = all)` via recursive CTE; ignores deleted endpoints; returns edges and nodes with `relation_type`.
- `backlinks(type, id)`: incoming edges grouped by relation type.
- `related(type, id)`: ranked neighbors within depth 2 (closer and more recent first).

## 3. Day view (a query, never stored)
`DayView(date)` returns, for local date D:
1. `diary_entries` for D (typed text) and `notes` with `note_type = moment` and `occurred_at` on D.
2. `completions` on D (habits, tasks, checklist items) with minutes and progress.
3. `events` overlapping D (and `trips`).
4. `work_logs` on D, `expenses` paid on D.
5. Notes created on D (other types) and attachments added on D.
6. For each item, its project/job/place via relations (for grouping and display).
The screen lets the user type in the diary entry and add moments; everything else is read-only facts that may be toggled "include in summary".

## 4. "What can I do now?" ranking
**Input `NowContext`:** `minutes` (time available), `devices` (set of `phone`, `laptop`), `online` (bool), `place_kind?` (home, college, ...), `now`. Built from a preset (one tap), a trip, or manual chips.

**Step 1: filter (hard requirements).** A task or habit is eligible when ALL hold:
- status is `todo` or `doing`; for habits, due today and not completed today
- its `devices` set is a subset of the context devices (a phone-only task is OK when you carry both)
- `needs_internet` is NULL or false, OR the context is online
- `place_kind` is NULL or matches the context place
- every `hardware` item is in the context's carried items (when hardware is specified at all)
- `est_minutes` is NULL or at most `minutes` (items that need more may still appear in a "Would need X min" group when they have partial progress and a useful chunk fits; never hidden silently)

**Step 2: score (higher is better).** Weighted sum, weights are named constants in one file with tests:
- urgency: overdue maximum; due within 24 h high; within 3 days medium; decays after
- priority: 0 to 3 mapped to points
- fit: how well `est_minutes` fills the available minutes (a perfect fit scores highest, tiny tasks in a long window score lower)
- momentum: partially done tasks (progress between 1 and 99) get a bonus
- habit slot: a habit whose optional time slot contains now gets a bonus; a missed slot gets a small one
- staleness: small bonus for tasks untouched for a long time

**Step 3: present.** All eligible items, sorted by score. Group "Partly done" first. Each row shows reasons ("due tomorrow, 20 min, works offline"). Ties break by earlier deadline, then older creation. Everything is deterministic and unit-tested with a fixed clock.

**Trips:** an active trip supplies a `NowContext` (mode, minutes until arrival, `carrying`). "Asking what to do" from the trip screen applies it automatically.

## 5. AI context pack (F09)
Built by `ContextPackBuilder` in `:core`. Output is plain text the user copies or shares; the app never sends it anywhere itself.
```
# Memento context
Generated: <local time>   Subject: <type> "<title>"   Depth: 2   Items: N

## Instructions for the assistant
You are helping with the subject below. Use only the provided records; say when information is missing. Records marked [inferred] were not confirmed by the user.

## Subject
<record rendered as Markdown with key fields>

## Connected records (nearest first)
- [event] "Hackathon X" (2026-12-14) via belongs_to ...
...

## Recent completions and diary lines (last 7 days, if requested)

## Machine-readable
```json
{ "subject": {...}, "records": [...], "relations": [...] }
```
```
Rules: size capped (default about 6,000 words; drop furthest/oldest first and say what was dropped); IDs and provenance included; secrets and attachments' file contents never included; user picks depth and whether to include diary text.
