---
name: request-review
description: Use at the end of a slice, or when stuck. Produces progress/reviews/slice-NN.md, a compact factual summary the developer sends to Claude with the repo link.
---

# request-review

Create `progress/reviews/slice-NN.md` from `templates/REVIEW_REQUEST_TEMPLATE.md`. Be factual and short; Claude reads the code too.

Include: acceptance criteria with evidence; deviations from the feature file or ADRs and why; new decisions that need an ADR; risks and doubts; measurements asked for in the feature file; numbered answerable questions; the 5 to 10 files most worth reviewing with one line each; first and last commit hash. Link files and line ranges using repo-relative paths (for example `[file](path/to/file.kt#L10-L20)`), never local machine paths; do not paste large code.
