# RunTrack

A mobile-first running journal inspired by my half-marathon preparation. Log distance and duration, calculate weighted average pace, review sessions and track the days remaining until 4 April 2027. The web prototype persists records in localStorage. Seed records are fictional and can be reset.

## Run locally
Start `python -m http.server 8000` and open http://localhost:8000. No external dependencies. Run `npm test` with Node.js 20+ for unit tests of validation, pace and countdown.

## Android (Kotlin)
The `android/` directory contains a native Android Activity, local storage, date picker, training history and unit-tested pace/countdown logic. Open this directory as a project in Android Studio with JDK 17, SDK 34 and Gradle 8.7. Or run `gradle -p android :app:testDebugUnitTest :app:assembleDebug` with those tools installed. The Android workflow builds a debug APK as an Actions artifact. An emulator/device smoke test is still required; not published to Google Play.

## Scope
This is a responsive browser application, the web companion to the native Android source. It does not collect GPS data or prescribe training. All data stays in the browser; there is no cloud synchronization.
