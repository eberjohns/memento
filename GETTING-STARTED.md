# Getting started (beginner path)

## A. Install tools (once)
1. **Android Studio** (latest stable). During setup accept the Android SDK. It includes the JDK and the emulator.
2. **Git** and a **GitHub** account; create an empty **private** repo named `lifeos`.
3. **Antigravity** (you already have it).

## B. Prepare your POCO phone (once)
1. Settings > About phone: tap the MIUI version 7 times to unlock Developer options.
2. Settings > Additional settings > Developer options: turn on **USB debugging** and **Install via USB** (and **USB debugging (Security settings)** if shown). Xiaomi may ask you to sign in to a Mi account to enable these.
3. Plug the phone into the laptop with a data cable. Accept the "Allow USB debugging" prompt on the phone.

## C. Create the project shell (Android Studio creates the Gradle files correctly)
1. Android Studio > New Project > **Empty Activity** (the Compose one).
2. Name: `LifeOS`. Package: `com.<yourname>.lifeos`. Language Kotlin. Build config: Kotlin DSL. **Minimum SDK: API 31 (Android 12)**.
3. Save it in a new folder named `lifeos`. Wait for the first Gradle sync to finish.
4. Click Run (green triangle) with your phone selected at the top. You should see "Hello Android" on the phone. If this works, your toolchain is good.

## D. Add the pack
1. Copy everything from the pack zip into the `lifeos` folder (merge; keep Android Studio's own files).
2. Open `gitignore-additions.txt`, append its lines to the project's existing `.gitignore`, then delete the txt file.
3. In a terminal in that folder: `git init`, `git add .`, `git commit -m "Project shell and build pack"`, add your GitHub remote, `git branch -M main`, `git push -u origin main`.

## E. Open in Antigravity
1. Antigravity > File > Open Folder > the `lifeos` folder (the one that directly contains `AGENTS.md`).
2. In the agent panel type: *"Without reading other files: list the rules and skills you loaded and tell me which file you must read first."* Expect: four-plus rules, nine skills, and `progress/CURRENT.md`. If skills are missing, rename `.agents` to `.agent` and ask again.

## F. Go
Paste `prompts/00-bootstrap.md`. Then follow `progress/CURRENT.md`.

## Daily commands (the agent will tell you if they differ)
- Run on phone: click Run in Android Studio, or `./gradlew installDebug`.
- Tests: `./gradlew test` (fast, on the laptop) and `./gradlew connectedAndroidTest` (on the phone).
- If something fails, copy the **first red error** into `prompts/claude-stuck.md` and send it to Claude.
