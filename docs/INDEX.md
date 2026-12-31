# Docs Index (routing table)

Load the single file you need. Feature and slice files also list their own context.

| If you are working on... | Read |
|---|---|
| What the product is, principles | `00-vision-and-principles.md` |
| Gradle modules, layers, tech stack, flows | `01-architecture.md` |
| Any table, column, enum, migration | `02-data-model.md` |
| Relations, day view, "what can I do now" scoring, AI context pack | `08-graph-and-context.md` |
| Pairing, push/pull, conflicts (later slices) | `03-sync-protocol.md` |
| Permissions, storage, secrets, privacy | `04-security-and-privacy.md` |
| Screens, Compose theme, components, polish | `05-ux-and-design-system.md` |
| Tests, benchmarks, definition of done | `06-testing-strategy.md` |
| A term you do not know | `07-glossary.md`, `learn/` |
| Why something was decided | `decisions/README.md`, then the ADR |
| A feature | `features/F##-*.md` |
| An early experiment | `spikes/S0#-*.md` |
| Real example captions for parser tests | `fixtures/whatsapp-captions.md` |
| Pinned versions and why | `DEPENDENCIES.md` |
| Ideas not in scope | `BACKLOG.md` |

## Features
| ID | Feature | Slice |
|---|---|---|
| F00 | Project foundation (modules, theme, Room base) | 0 |
| F01 | Quick capture and notes | 1 |
| F02 | Search and tags | 1 |
| F03 | Backup, export, safe migrations | 1 |
| F04 | Graph: links, backlinks, projects, places | 2 |
| F05 | Habits and checklists | 3 |
| F06 | Tasks with requirements | 3 |
| F07 | Context and "What can I do now?" (incl. trips) | 4 |
| F08 | Diary (zero friction day view) | 5 |
| F09 | AI context pack export | 5 |
| F10 | Events and reminders | 6 |
| F11 | Event extras: expenses, certificates, photos | 6 |
| F12 | Share intake and poster parsing | 7 |
| F13 | Jobs and work logs | 8 |
| F14 | Voice capture | 12 |
| F15 | Desktop app | 9 |
| F16 | Pairing and QuickDrop | 10 |
| F17 | Sync v1 | 11 |
| F18 | Processing worker (optional AI) | 13 |
| F19 | Personal Vault | 13 |
| F20 | Imports and integrations | 13 |

## Source-of-truth rules
- Tasks and acceptance criteria: the **feature file**. Slice checklists link to them.
- Decisions: **ADRs** only.
- Schema: `02-data-model.md` and Room code; fix the doc in the same commit as the code.
- Graph, ranking and context-pack rules: `08-graph-and-context.md`.
