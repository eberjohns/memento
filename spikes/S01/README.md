# S01: Room, FTS5/FTS4, Migrations & Graph Benchmark

Standalone throwaway spike project (never imported by `:app`).

## How to run on the connected phone
```powershell
cd spikes\S01
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat connectedAndroidTest --info
```
Check the `S01_BENCHMARK` lines in the output (or `adb logcat -s S01_BENCHMARK`) for the measured p95 timings and DB size.
