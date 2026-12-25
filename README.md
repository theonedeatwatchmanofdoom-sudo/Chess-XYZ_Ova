# Chess XYZ_Ova

A customizable chess sandbox with a local Android WebView shell, browser-based board, modding tools, and optional on-device AI.

## Status

Early development / pre-release. This repository starts as an empty project. See `FEATURES.md` for the implementation scope and `android/` for the Android wrapper.

## Run in a browser

Serve the repository root over HTTP (for example, with Python's built-in static server) and open `index.html`. The first run needs internet to load the pinned chess rules library and optional WebLLM model. After assets and model weights are cached, offline use is supported subject to browser storage availability.

## Android

Open the `android` directory in Android Studio and build the app. The WebView loads the bundled `index.html` from app assets. The initial AI model download requires internet; subsequent use depends on the WebView cache being retained.

## Note on bots

This project does not copy Chess.com's proprietary bots, names, artwork, or implementation. It provides original difficulty presets and an extensible bot interface.
