# ADR-0002: Native Android with Kotlin and Jetpack Compose

Status: accepted

## Context
The near-term app is Android-only and depends heavily on Android features: share-sheet intake, exact alarms and notifications, background work, on-device text recognition. The developer wants these to be solid.

## Decision
Build the phone app natively in Kotlin with Jetpack Compose (Material 3), minSdk 31. Keep domain logic in a pure-Kotlin `:core` module so it can move to Kotlin Multiplatform when the desktop app starts. Supersedes the earlier Flutter plan.

## Consequences
Most direct access to Android APIs and ML Kit; fewer layers between code and phone quirks (MIUI). Desktop later needs Compose Multiplatform plus a KMP migration of `:core` and `:data`, not a UI copy-paste.

## Alternatives considered
Flutter (cross-platform, but Android features need native glue anyway); React Native (rejected).
