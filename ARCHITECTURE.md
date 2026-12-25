# Architecture

## Overview
Chess XYZ_Ova v1.2-preview is an offline-first native Android chess application. UI, board, bot, rules, and local storage are implemented in Kotlin and Android framework APIs. No WebView, HTML, JavaScript, or network chess service is used.

## Source map
- `android/app/src/main/java/com/chessxyzova/MainActivity.kt`: native screen composition, persistent navigation rail, player panels, board, controls, coach card, move history, bot/coach selection, promotion dialog, clipboard, haptics, and local persistence. Contains the custom Canvas chessboard renderer.
- `android/app/src/main/java/com/chessxyzova/ChessGame.kt`: board state, legal move filtering, check detection, castling, en passant, promotion variants, FEN, undo/redo snapshots, and bounded alpha-beta search with material and positional evaluation.
- `android/app/src/test/java/com/chessxyzova/ChessGameTest.kt`: JVM regression tests for rules, promotions, history, FEN, and bot state safety.
- `.github/workflows/android-apk-prerelease.yml`: tests and APK builds on main pushes and pull requests; publishes preview tags as GitHub prereleases.

## UI design
The app uses native Android Views and Canvas. The navigation rail keeps core destinations visible while the main scrollable screen prioritizes the board. Player cards, bot selection, coach dialogue, and compact game actions are native controls. The board is drawn locally with original palette and piece rendering.

## Chess engine
Legal moves are generated from pseudo-legal candidates and filtered by king safety. Promotion moves expand into queen, rook, bishop, and knight choices. The bot evaluates material and simple positional bonuses and searches to a bounded depth using alpha-beta pruning. Search snapshots are restored after each candidate so analysis does not mutate the visible game.

## Persistence and privacy
The current position is saved locally through Android SharedPreferences. FEN import validates the board before replacing the current position. Core gameplay requires no internet permission, account, or remote model.

## Build configuration
- JDK 17; Android Gradle Plugin 8.7.3; Kotlin 2.0.21; Gradle 8.9.
- compileSdk 35; targetSdk 35; minSdk 23.
- Preview version 1.2.
