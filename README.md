# Chess XYZ_Ova

A customizable chess sandbox with a browser app, Android WebView wrapper, board editor, custom piece-definition lab, and optional local WebLLM assistant.

## Status

Early preview. See [FEATURES.md](FEATURES.md) for implemented features and limitations.

## Run in a browser

Serve the repository root over HTTP and open `index.html`. The first run needs internet to load the pinned chess rules library and optional WebLLM model. Cached model use offline depends on browser storage and WebGPU support.

## Android APK

A GitHub Actions workflow builds a debug APK and attaches it to a GitHub **pre-release** when a tag matching `v*-preview` is pushed.

1. Open the repository's **Actions** tab and check the latest Android APK workflow.
2. When the workflow succeeds, open **Releases** and download `app-debug.apk`.
3. This is a debug-signed preview APK, not a Play Store production-signed build.

The workflow uses JDK 17, Android SDK, and Gradle 8.9. You can also open the `android` folder in Android Studio and build the `app` debug variant.

## Notes

- The initial chess.js and WebLLM downloads require internet.
- WebLLM needs WebGPU; many Android WebViews do not expose compatible WebGPU, so the local AI feature may be unavailable on some phones.
- The built-in bot is a lightweight heuristic prototype, not Stockfish or a Chess.com bot.
- Custom piece definitions are saved locally but are not yet executable in standard chess rules.
