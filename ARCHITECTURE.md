# Architecture

## Overview

Chess XYZ_Ova v1.1-preview is an offline-first Android application. The Android launcher is native Kotlin and does not create a WebView or load a web document.

## Source map

- `android/app/src/main/java/com/chessxyzova/MainActivity.kt`
  - Owns the Activity lifecycle and native control layout.
  - Handles selection, move input, board settings, clipboard, dialogs, haptics, and local persistence.
  - Contains the custom `ChessBoardView`, which draws the board and pieces with Android Canvas.
- `android/app/src/main/java/com/chessxyzova/ChessGame.kt`
  - Owns the board representation, side to move, castling rights, en-passant target, legal move filtering, check detection, terminal-state checks, FEN, and move-history snapshots.
  - Uses uppercase characters for White and lowercase characters for Black.
  - Board indexes run from 0 (a8) through 63 (h1).
- `android/app/src/test/java/com/chessxyzova/ChessGameTest.kt`
  - JVM regression tests for core rules and state transitions.
- `.github/workflows/android-apk-prerelease.yml`
  - Installs Android SDK components, runs tests, builds the debug APK, uploads the artifact, and attaches it to preview releases when a matching tag is pushed.

## Language choices

- Kotlin is the primary implementation language.
- Android framework APIs are Java APIs called from Kotlin.
- No JavaScript or HTML is used by the native Android application.
- No C++ engine is included. C++ would only be introduced for a verified native chess-engine integration, not as an unnecessary language checkbox.

## Move validation

The rules engine generates pseudo-legal moves for the selected piece, applies each candidate to a temporary state, and rejects candidates that leave the moving side's king in check. Special move handling covers castling, en passant, and queen promotion. State snapshots support undo and redo.

## Persistence and privacy

The current position is saved locally through Android SharedPreferences. FEN import is validated before the board is replaced. The Android manifest does not request internet access. No account, analytics, or remote model service is used by this native preview.

## Build configuration

- JDK 17
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Gradle 8.9
- compileSdk 35
- targetSdk 35
- minSdk 23
- Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Known engine boundaries

The engine is a compact standard-chess implementation, not a tournament-certified engine. It does not currently implement threefold repetition, the 50-move rule, insufficient-material adjudication, underpromotion choice, full SAN disambiguation, or search-based bot play.
