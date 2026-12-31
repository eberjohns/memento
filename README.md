# LifeOS Build Pack (Kotlin, Android)

Everything needed to build LifeOS with Antigravity, review it with Claude, and track it on GitHub. Built for a beginner: the agent explains as it goes.

## Roles
- **Claude (chat):** research, decisions, weekly or per-slice review, unsticking you.
- **Antigravity (IDE):** writes the code, runs the tests, commits.
- **GitHub:** shared memory for both. Code and progress notes are committed together.
- **You:** run the app on your phone, use it daily, report friction.

## Start here
Read `GETTING-STARTED.md` and follow it step by step (about 45 minutes the first time).

## How work flows (no calendar, just slices)
1. Paste `prompts/01-start-slice.md` (set the slice number).
2. Agent builds in small steps and tells you how to try each step on your phone.
3. Use it for real; write annoyances into `progress/FRICTION.md` (or use `prompts/05-friction-fix.md`).
4. Paste `prompts/03-finish-slice.md`. It runs checks, ticks evidence-backed boxes, writes a review request, tags the slice.
5. At **checkpoints** (marked in `progress/ROADMAP.md`) send Claude `prompts/claude-slice-review.md` before continuing. Between checkpoints, move on as fast as you like.

## Folder map
| Path | Purpose |
|---|---|
| `AGENTS.md` | Tiny entry point for any coding agent |
| `.agents/rules/` | Always-on rules: invariants, Kotlin standards, UI, git, teaching mode |
| `.agents/skills/` | Repeatable procedures: start, finish, review, add entity, add screen, migration, spike, ADR, explain concept |
| `docs/INDEX.md` | Routing table: "working on X, read Y" |
| `docs/0*.md` | Architecture, data model, graph and context spec, sync, security, UX, testing |
| `docs/decisions/` | ADRs (decisions already made, with reasons) |
| `docs/features/` | One file per feature: scope, acceptance criteria, tasks |
| `docs/spikes/` | Early experiments with pass/fail rules |
| `docs/learn/` | Plain-language Android and Kotlin concept notes |
| `progress/` | ROADMAP, CURRENT, per-slice checklists, LOG, FRICTION, QUESTIONS, LEARNING, review requests |
| `prompts/` | Copy-paste prompts for Antigravity and for Claude |
| `templates/` | Templates for features, ADRs, checklists, reviews |

## Why small flat files
Antigravity scans rules and skills only one folder level deep, and agents are faster and more accurate loading one small file than a whole spec. Every feature and slice file starts with a **Context** list.
