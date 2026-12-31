# Commands

Created in Slice 0 and kept current. On Windows PowerShell, use `.\gradlew.bat` (or `./gradlew` in Git Bash / macOS / Linux). If `JAVA_HOME` is not set globally, point it to Android Studio's JBR: `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`.

| Task | Command |
|---|---|
| Build everything | `.\gradlew.bat build` |
| Unit tests (fast, laptop) | `.\gradlew.bat test` |
| Instrumented tests (phone) | `.\gradlew.bat connectedAndroidTest` |
| Lint | `.\gradlew.bat lintDebug` |
| Install debug build on phone | `.\gradlew.bat installDebug` |
| Run a single module's tests | `.\gradlew.bat :core:test` (or `:data:test`, `:designsystem:test`, `:app:test`) |
| Generate/export Room schemas | `.\gradlew.bat :data:kspDebugKotlin` |
| Seed synthetic data | Added in Slice 01 |
| Build release APK | `.\gradlew.bat assembleRelease` |
