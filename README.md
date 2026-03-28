# Reple

Reple is a modern Android messaging app built with Jetpack Compose, Material 3, and a modular architecture. It includes chats, calls, status updates, voice-note interactions, and polished demo flows that can run even without a live backend key.

## Highlights

- Compose-first UI with a custom Reple visual system
- Modular project structure across app, core, and feature modules
- Demo-ready chats, calls, status viewer, and status creation flows
- Stream Chat and Stream Video integration points for live features
- Hilt, Room, Coroutines, and Navigation Compose

## Build

1. Open the project in Android Studio with JDK 21 available.
2. If you want live Stream-powered messaging and calling, add a `secrets.properties` file at the project root:

```properties
STREAM_API_KEY=your_key_here
```

3. Build the debug app:

```bash
./gradlew assembleDebug
```

The generated APK will be available at `app/build/outputs/apk/debug/app-debug.apk`.

## Project Structure

- `app` — application shell, navigation host, and top-level wiring
- `core` — shared models, data, navigation, design system, network, and UI state
- `features` — chat, calls, camera, status, and video experiences
- `benchmark` — benchmark and profile-related tooling

## Notes

- The app includes a polished demo mode for local previews and offline iteration.
- Live chat and video behavior activate when valid Stream configuration is supplied.

## License

Apache License 2.0
