# Prompt 00: Bootstrap (run once)

Prerequisite: the Android Studio project shell exists in this folder, the pack is merged in, and it ran "Hello Android" on your phone (see `GETTING-STARTED.md`). Paste into Antigravity:

---
You are building Memento with me. I am a beginner in Kotlin and Android, so follow `.agents/rules/05-teaching-mode.md`: explain in plain words, define new terms, tell me how to run things.

Read, in order: `AGENTS.md`, everything in `.agents/rules/`, `docs/INDEX.md`, `progress/CURRENT.md`, `progress/checklists/slice-00.md`, `docs/features/F00-project-foundation.md`. Read nothing else yet.

Task: do the F00 project foundation only. No product features.
1. Inspect the existing Android Studio project (Gradle files, versions of AGP, Kotlin, Compose). Tell me what you found and keep those versions as the baseline.
2. Restructure into modules exactly as in `docs/01-architecture.md` ("Gradle modules"): `:app`, `:designsystem`, `:data`, `:core` (pure Kotlin, no android imports). Use a version catalog `gradle/libs.versions.toml`. Explain each Gradle change to me.
3. Add the libraries from ADR-0014 as needed for F00 only (Compose Material 3, Navigation Compose, Room with the bundled SQLite driver, Koin, kotlinx-serialization, coroutines). Look up current stable versions yourself; do not guess APIs. Record each with a one-line reason in `docs/DEPENDENCIES.md`.
4. Build the empty database with `app_meta`, the `IdGenerator` (UUIDv7), `Clock`, `DeviceId`, and the migration test harness.
5. Create the placeholder navigation shell with a placeholder theme (final look comes from spike S04).
6. Fill `progress/COMMANDS.md` with real commands. Run build and tests.
7. Commit in small steps on branch `slice-00-foundation`, push, and add a session entry to `progress/LOG.md` and concept lines to `progress/LEARNING.md`.
8. Stop and tell me: what exists, how to run it on my phone, and what to do next (the spikes in `docs/spikes/`).

If anything is unclear or conflicts with an ADR, write it in `progress/QUESTIONS.md` and continue with the safest assumption.
---
