# S03: Reliable reminders on the POCO (MIUI)

**Context to load:** `../features/F10-events-reminders.md`, `../04-security-and-privacy.md` (permissions). Skill: `run-spike`.
**Time box:** about half a day plus waiting time. **Needs:** the phone.

## Question
Which combination of Android APIs and phone settings makes a reminder fire exactly on time with the app closed, after reboot, and under battery saver, on this phone?

## Procedure
1. `spikes/S03/`: an app that schedules test reminders at +1, +5, +60 minutes, and one "tomorrow 07:00", using exact alarms with a notification, and a boot receiver that reschedules from a stored list.
2. Handle runtime permissions: `POST_NOTIFICATIONS`, and the exact-alarm permission (deep link to settings when needed). Record which are granted by default on this phone.
3. Test matrix (run each, note on-time / late / missed): app open; app swiped from recents; after force stop; after reboot; battery saver on; screen off for 1 hour; with MIUI "Autostart" off vs on; with battery setting "No restrictions" vs default.
4. Write down the exact MIUI settings (screen paths) that made it reliable; this becomes the in-app onboarding text in F10.

## Results (fill in)
| Scenario | +1 min | +5 min | +60 min | Notes |
|---|---|---|---|---|
| App open | | | | |
| Swiped from recents | | | | |
| After force stop | | | | |
| After reboot | | | | |
| Battery saver on | | | | |
| Autostart off | | | | |
| Autostart on + no restrictions | | | | |

## Decision rule
Exact alarms with the boot reschedule are accepted if every scenario except "after force stop" is on time with the documented settings. Force stop is a known Android limitation; document it. If reliability still fails, record what additional approach is needed and flag it to Claude.

## Output
The settings checklist for onboarding, the final alarm and receiver code snippets for F10, and the list of permissions.
