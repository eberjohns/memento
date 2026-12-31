---
name: write-adr
description: Use when a technical or product decision is made or must change. Creates a numbered ADR in docs/decisions/ from the template and updates the ADR list.
---

# write-adr

1. Copy `templates/ADR_TEMPLATE.md` to `docs/decisions/ADR-NNNN-short-title.md` with the next free number.
2. Fill context, decision, alternatives, consequences, evidence.
3. Status `proposed` until the developer or Claude accepts it; do not build on a proposed ADR beyond a spike.
4. To change an accepted ADR, write a new one that supersedes it; edit only the old one's status line.
5. Add a line to `docs/decisions/README.md` and, if review is needed, to `progress/QUESTIONS.md`.
