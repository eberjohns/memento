# Message to Claude: slice review

Copy, fill in and send to Claude (connect GitHub in Claude's settings, or paste the review request):

---
Slice NN review for Memento (Kotlin/Android).
Repo: <github link>   Tag: slice-NN-done   Commit range: <first>..<last>

Please read `progress/reviews/slice-NN.md`, the slice's feature file(s), and the code under "Where to look first". Also check `progress/LOG.md`, `progress/FRICTION.md`, `progress/QUESTIONS.md`.

Review for: (1) acceptance criteria truly met, (2) violations of `.agents/rules/00-invariants.md` or accepted ADRs, (3) data-safety and migration risks, (4) code quality, test gaps, and beginner-readability, (5) UX issues from my friction log.

My notes from using it: <what felt good, what annoyed me>.

Give me: a verdict (ready / fix first), a prioritized fix list, answers to the numbered questions, ADRs to write, and adjustments to the next slice.
---
