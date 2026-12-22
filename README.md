# StudentKit Pro Plus for Android

Native Kotlin/Compose shell with an offline bundled student toolkit web app (`app/src/main/assets/webapp/index.html`).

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
