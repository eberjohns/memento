# Learn: Android and Kotlin in plain words

Short notes tied to this project. The agent adds to these when a concept first appears (skill `explain-concept`). Read the one you need, not all.

| Concept | One-line meaning | First used in |
|---|---|---|
| Gradle and modules | The build system; modules split the app into parts that build separately | F00 |
| Kotlin basics | `val`, `var`, `data class`, null safety, extension functions | F00 |
| Jetpack Compose | Describe the UI with functions; the UI redraws when state changes | F00, F01 |
| State and ViewModel | The screen's data lives in a ViewModel so it survives rotation | F01 |
| Flow and coroutines | Streams of values over time; run slow work without freezing the UI | F01 |
| Room | The database library; Entity = table, DAO = queries, Database = the whole thing | F00, F01 |
| Migrations | Safe upgrades of the database when its shape changes | F03 |
| Dependency injection (Koin) | Giving classes the things they need instead of creating them inside | F00 |
| Navigation | Moving between screens with routes | F00 |
| Manifest, intents, permissions | How Android knows what your app can do and be asked to do | F07 onward |
| WorkManager and AlarmManager | Background jobs vs exact-time alarms | F10, F12 |
| ML Kit text recognition | On-device OCR for posters | F12 |
| Testing | Unit tests on the laptop vs instrumented tests on the phone | F01 |

## How to learn here
After every slice the agent gives you a tiny "change it yourself" exercise. Do it. Break it on purpose, read the error, fix it. That is the fastest way.
