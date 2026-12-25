# Chess XYZ_Ova

**Chess XYZ_Ova v1.1-preview** is a native Android chess app written in **Kotlin**. The Android app no longer uses a WebView, JavaScript, an HTML page, a service worker, or a network-loaded chess library. The board, interface, move validation, and local storage run on-device.

## Get the APK

The official preview downloads are published on the GitHub **[Releases page](https://github.com/theonedeatwatchmanofdoom-sudo/Chess-XYZ_Ova/releases)**. Look for **Chess XYZ_Ova v1.1-preview** and download `Chess-XYZ_Ova-v1.1-preview.apk` when the release is published.

You can also open the [Android APK build workflow](https://github.com/theonedeatwatchmanofdoom-sudo/Chess-XYZ_Ova/actions/workflows/android-apk-prerelease.yml) to download a temporary build artifact after a successful run.

> Preview builds are debug-signed. They are for testing and are not signed for Google Play distribution.

## Native technology

- **Kotlin** — Android activity, native interface, board rendering, controls, storage, and chess rules.
- **Android SDK / Java APIs** — Canvas rendering, dialogs, clipboard, preferences, and haptic feedback.
- **Java** — Android platform APIs are Java-based and are called directly from Kotlin.
- **C++** — no C++ engine is bundled in this preview. A native Stockfish integration would be a separate, tested component; this build does not claim to include one.
- **No HTML / JavaScript runtime** — the Android application is native.

## Features

See [FEATURES.md](FEATURES.md) for the complete implemented feature list and [ARCHITECTURE.md](ARCHITECTURE.md) for the source layout and design.

The preview includes standard legal move generation, check and mate detection, castling, en passant, queen promotion, undo/redo, move history, a simple capture-prioritizing bot, hints, four board palettes, board flipping, coordinates, FEN import/export, PGN export, and on-device save/load.

## Build locally

Open the `android/` directory in Android Studio, or use a local Android SDK and Gradle 8.9:

```bash
cd android
gradle --no-daemon :app:testDebugUnitTest
gradle --no-daemon :app:assembleDebug
```

The APK is generated at:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

The project uses JDK 17, Android platform 35, build-tools 35.0.0, Android Gradle Plugin 8.7.3, and Kotlin 2.0.21. Minimum Android version is API 23.

## Automated builds and releases

GitHub Actions uses `actions/checkout@v5` and `actions/setup-java@v5` (Node.js 24-compatible action generations), installs Android SDK packages as separate command-line arguments, runs the Kotlin regression tests, builds the debug APK, and uploads a 30-day artifact.

- A push to `main` creates a workflow artifact.
- A tag matching `v*-preview` builds the same APK and publishes it as a GitHub pre-release asset.
- The intended release tag for this version is `v1.1-preview`.

## Important preview limitations

- The built-in bot is a one-ply, capture-prioritizing move picker. It is not Stockfish and does not provide grandmaster-level play.
- Promotion currently defaults to a queen; a promotion-choice dialog is not included yet.
- The rules engine covers ordinary move legality, check, checkmate, stalemate, castling, and en passant. Draw adjudication for threefold repetition, the 50-move rule, and insufficient material is not implemented yet.
- PGN export is a lightweight move-history export, not a complete standards-compliant PGN parser/exporter with full SAN disambiguation and metadata.
- The app has automated JVM regression tests, but device-specific rendering and accessibility still need manual testing.
- A debug APK is not a production-signed release. Do not share signing keys or passwords in chat; production signing should use protected CI secrets.
