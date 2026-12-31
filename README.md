<img src=".github/readme-cover.svg" width="100%" alt="StudentKit Pro+ — Keep your tools on your phone." />

[Visual tour](#tour)　·　[Features](#guide-1)　·　[Build & Test](#guide-2)

# StudentKit Pro+ for Android

A Kotlin and Jetpack Compose shell bundles the student web toolkit locally. Use Saved Exports to find a previous result by filename or file type.

> **Prefer the browser?**  
> Use the [web edition](https://github.com/HackerO112/student-kitpro-plus) to explore the tools before building the Android app.

<sub>I built this project with substantial help from AI tools, from early design through code and revisions.</sub>

---

<a name="tour"></a>

## Search the offline toolkit

<a href=".github/walkthrough.jpg"><img src=".github/walkthrough.jpg" width="100%" alt="StudentKit home screen and local results for a PDF search." /></a>

<sub>Browser captures of the web interface bundled inside the Android app. The native Android shell is outside this preview.</sub>

1. Open the toolkit and type `PDF` in the search field.
2. Select the document tool you need and save its output.
3. Return to **Saved Exports** in Android to locate the file by type or name.

<a name="guide-1"></a>

## Features
- **Saved Exports browser**: Search saved files by name, filter by type (All, PDF, Images, Video, Other), and refresh the list.
- Safe FileProvider sharing with a per-application authority (`${applicationId}.fileprovider`), so release and debug builds can coexist.
- R8-minified release builds with bundled offline assets.

<a name="guide-2"></a>

## Build & Test

```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew testDebugUnitTest --offline
```

The existing release APK and checksum are preserved under `../release/`.

Signed releases read credentials from `ZITE_STORE_PASSWORD` and `ZITE_KEY_PASSWORD`; `ZITE_KEYSTORE` and `ZITE_KEY_ALIAS` are optional overrides. Without both password variables, release artifacts are unsigned. Keep the keystore and credentials out of source control.

---

## 🆓 Free alternative to paid tools

StudentKit Pro+ for Android is free and works offline. It replaces paid mobile study and document apps with a bundled toolkit:

| Paid tool | What people pay for | Free alternative on Android |
| :--- | :--- | :--- |
| **CamScanner Pro** | Subscription for scanning, PDF creation and export | Free Photos to PDF, PDF tools and safe file exports from the bundled toolkit |
| **Adobe Acrobat Pro** | Subscription for PDF editing and presentation | Free offline PDF merge, split, compress, organize and sign tools |
| **Smallpdf Pro** | Paid document-conversion limits | Free browser-style document and image tools bundled inside the app |
| **Quizlet Plus** | Subscription for flashcards and study tools | Free flashcards, notes and semester tools available offline |
| **Notion Plus** | Paid notes and planning workspace | Free local semester dashboard with timetable, attendance, CGPA and deadlines |
| **Forest** | Paid focus timer | Free Pomodoro timer and focus streak in the offline toolkit |
