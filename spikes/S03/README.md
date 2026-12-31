# S03: Reliable reminders on the POCO (MIUI)

Standalone throwaway spike project (never imported by `:app`).

## How to install on the connected phone
```powershell
cd spikes\S03
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat installDebug
```

## What to test on the phone
1. Open **S03 Reminders** and check permission status (`POST_NOTIFICATIONS`, `canScheduleExactAlarms`).
2. Schedule `+1 min`, `+5 min`, `+60 min`, and `Tomorrow 07:00` across the MIUI scenarios in `docs/spikes/S03-reminders-on-miui.md`:
   - App open / Swiped from recents / After force stop / After reboot / Battery saver on / Autostart off vs on + Battery "No restrictions".
3. Read the fired log inside the app and report which fired on time.
