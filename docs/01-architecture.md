# Architecture

Related ADRs: 0001, 0002, 0003, 0014, 0015, 0017, 0018.

## Shape (phone-first)
```
                      ANDROID APP (Kotlin, Compose)
  +--------------------------------------------------------------+
  | :app            UI screens, ViewModels, navigation, Android   |
  |                 services (alarms, notifications, share target, |
  |                 OCR, workers), Koin wiring                    |
  | :designsystem   theme tokens, shared Compose components        |
  | :data           Room database, DAOs, repositories, migrations, |
  |                 export/import, backup, relations queries       |
  | :core           PURE KOTLIN: models, detail schemas, parser,    |
  |                 ranking, recurrence, graph traversal, context   |
  |                 pack builder (no android.* imports)             |
  +--------------------------------------------------------------+
  Later: desktop app + sync host (Ktor) reuse :core and :data (ADR-0005)
```

## Gradle modules
```
Memento/
  AGENTS.md  README.md  GETTING-STARTED.md
  .agents/  docs/  progress/  prompts/  templates/
  gradle/libs.versions.toml      version catalog: all dependency versions in one file
  settings.gradle.kts  build.gradle.kts
  app/            Android application module (package by feature under feature/)
  designsystem/   Android library: theme + components
  data/           Android library: Room + repositories
  core/           Kotlin JVM library: pure logic
  spikes/         throwaway standalone Android projects (S01..S06); never imported
  worker/         Python worker (only from F18 on; empty before)
```
Rules: `app` depends on the others; `data` and `designsystem` depend on `core` only where needed; `core` depends on nothing Android. Nothing depends on `app` or `spikes`.

## Layers inside the app
Composable screen -> ViewModel (`StateFlow<UiState>`) -> use case (only when logic spans repositories) -> repository -> DAO -> Room. Android-only services sit behind interfaces in `core` or `data` with fakes for tests.

## Android services (in `:app`)
| Need | Mechanism |
|---|---|
| Reminders at exact times | `AlarmManager` exact alarms + a boot/update receiver that reschedules from the `reminders` table |
| Background jobs (OCR, export, parsing) | WorkManager |
| Share into the app | Activity intent filters (`ACTION_SEND`, `ACTION_SEND_MULTIPLE`) |
| Notifications and inline reply | Notification channels, `RemoteInput` for diary reply |
| Poster text | ML Kit on-device text recognition (English/Latin) |
| Files and photos | Photo picker, Storage Access Framework; app-private files dir for attachments |

## Data flow example: share a poster
1. User shares an image + caption from WhatsApp. Android opens `ShareReceiverActivity`.
2. A row is saved to `intake_items` immediately (raw text, image copied into app storage). Done in under a second.
3. A WorkManager job runs OCR, then the parser in `core` produces a `proposal`.
4. When all pending intake is processed the user gets one notification "3 events ready to review".
5. The review screen shows proposals; one tap confirms; events, reminders and a carry-list checklist are created and linked to the source.

## Modes the system must handle
App killed mid-write; phone reboot (alarms rescheduled); permissions denied (notifications, exact alarms); no internet; low storage; time zone or clock change. Every feature file states how it behaves.

## Performance budgets (measure on the POCO, log in `progress/LOG.md`)
- Warm start to capture field focused: under 1.0 s. Cold start: under 2.5 s.
- Save to visible in the list: under 100 ms.
- 5,000 notes scroll smoothly; search under 200 ms at 10,000 notes.
- "What can I do now?" result under 150 ms with 2,000 tasks.

## Later (not now)
Desktop: Compose Multiplatform for Desktop with `:core` and `:data` converted to Kotlin Multiplatform; Room supports this with the bundled SQLite driver. Sync host: Ktor in the desktop app. Python worker for optional ML. Each gets its own ADR when started.
