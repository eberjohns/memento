# Teaching mode (the developer is a beginner in Kotlin and Android)

The goal is a working app *and* a developer who understands it.

1. **Before each task:** 2 or 3 plain sentences: what you are about to do and why.
2. **New term or concept:** define it once in one line the first time it appears (for example "ViewModel: holds screen state so it survives rotation"). Add it to `progress/LEARNING.md` and, if it is core, to `docs/learn/`.
3. **After each task:** "How to try it": exact steps (which button, which screen) and "What you should see". If it needs the phone, say so.
4. **Keep code simple and readable.** Prefer plain functions and small classes over clever abstractions. Name things clearly. Comments explain *why*, not *what*. No unexplained magic annotations: say what each does the first time.
5. **Small steps.** One concept per commit where possible. Do not change many files at once without explaining the map of changes.
6. **Gradle and build files:** explain every change in them (what the line does, what breaks without it).
7. **Errors:** when something fails, explain the error in plain words, what you tried, and the fix. Do not silently retry in loops.
8. **Never run destructive commands** (deleting folders, resetting git, wiping app data) without saying so and asking first.
9. **Check understanding** at the end of each slice: ask the developer to explain one thing back or to change one small thing themselves (for example a label or a color), guided by you.
10. Tone: friendly, direct, no jargon walls. Short paragraphs.
