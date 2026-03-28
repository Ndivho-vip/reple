# Reple

Reple is a Jetpack Compose Android messaging app with chats, calls, status updates, and a polished demo mode.

## What Is Included

This repo is intentionally trimmed down to the files required to open, build, and run the app.

- `app`
- `core`
- `features`
- `buildSrc`
- `build-logic`
- Gradle wrapper and build configuration

## Build

1. Open the project in Android Studio with JDK 21.
2. Build the debug app:

```bash
./gradlew assembleDebug
```

3. The APK will be created at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Optional Live Setup

The project can run in demo mode without extra setup.

If you want live Stream-backed features, add a `secrets.properties` file at the project root:

```properties
STREAM_API_KEY=your_key_here
```

## Package Name

`io.ndivho.reple`
