# S02: Share intake probe & ML Kit poster OCR

Standalone throwaway spike project (never imported by `:app`).

## How to install on the connected phone
```powershell
cd spikes\S02
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat installDebug
```

## What to test on the phone
1. Share from **WhatsApp** (image+caption, text/link, 2 images), **Instagram**, **Browser**, and **Gallery screenshot** to **S02 Spike**.
2. Turn on **Airplane Mode** and tap **Pick Poster(s) for OCR** to test 10 posters offline.
3. Report the intent fields and OCR results (Name, Date, Time, Venue, Fee, Prize, URL, ms).
