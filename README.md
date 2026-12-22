# StudentKit Pro Plus for Android

**StudentKit Pro+ for Android** is a free, offline student toolkit for Android. It bundles ~40 study, PDF, image, code and lab-file tools in a native Kotlin/Jetpack Compose shell (`app/src/main/assets/webapp/index.html`), so students can work without an internet connection.

Native Kotlin/Compose shell with an offline bundled student toolkit web app.

## Features
- **Saved Exports browser**: Search saved files by name, filter by type (All, PDF, Images, Video, Other), and refresh the list.
- Safe FileProvider sharing with a per-application authority (`${applicationId}.fileprovider`), so release and debug builds can coexist.
- R8-minified release builds with bundled offline assets.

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
