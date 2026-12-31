---
name: add-entity
description: Use when adding any new record type or table (notes, tasks, habits, events, places, jobs, expenses, and so on). Ensures sync columns, Room entity, DAO, repository, relations, search, export, migration and tests are all done.
---

# add-entity

Read `docs/02-data-model.md` (sync columns) and `docs/08-graph-and-context.md` (relations) first. Explain each step to the developer as you go.

1. **Entity:** Room `@Entity` with the standard sync columns and indexes (`updated_at`, `deleted_at`, foreign-key-like columns). Typed columns for anything filtered or sorted; a `details` JSON column for type-specific extras, with a `@Serializable` details class in `core`.
2. **Migration:** use the `write-migration` skill.
3. **DAO** (queries return `Flow` for lists) and **Repository**: create, update, soft delete, restore. Each write bumps `rev`, sets `updated_at` and `device_id`.
4. **Graph:** register the entity type name in the relation type registry so it can be linked and shows up in backlinks and the day view where relevant.
5. **Search:** if it has user text, add it to the FTS index.
6. **Export:** add to the JSON export/import mapping (F03) and the AI context-pack builder (F09) if relevant.
7. **Tests:** repository CRUD, soft delete and restore, `rev` bump, relation behavior, export round trip.
8. **Docs:** update `docs/02-data-model.md` in the same commit.
