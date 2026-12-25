# Architecture

## Overview
Chess XYZ_Ova v1.3-preview is an offline-first native Android chess application. UI, board, bot, rules, Mod Lab, and local storage are implemented in Kotlin and Android framework APIs. No WebView, HTML, JavaScript, or network chess service is used.

## Source map
- `MainActivity.kt`: native screen, navigation rail, board, bot/coach selection, promotion, Mod Lab, FEN position editor, custom piece workshop, drag-and-drop movement blocks, JSON import/export, clipboard, haptics and local persistence.
- `ChessGame.kt`: board state, standard legal move generation, custom movement presets, uncapturable custom pieces, All Kings/No Check handling, FEN, undo/redo and bounded alpha-beta search.
- `ChessMod.kt`: mod and custom-piece data models, JSON serialization, local mod persistence and built-in starter rulesets.
- `ChessGameTest.kt`: JVM regression tests for standard rules, promotions, history, FEN, bot safety and custom-mod behavior.
- `.github/workflows/android-apk-prerelease.yml`: tests and APK builds on main pushes and pull requests; publishes preview tags as GitHub prereleases.

## Mod system
Mods are stored locally as structured JSON. A mod defines its title, description, starting FEN, All Kings/No Check switches and up to 40 custom piece definitions. Custom pieces carry a unique alphabetic board symbol, display icon, movement preset, uncapturable flag and optional rule description. The editor supports tap-to-select and Android drag-and-drop movement blocks. JSON import is validated before applying the mod. The phrase interpreter maps a limited set of named movement descriptions to built-in rule presets; it does not execute arbitrary code or call a remote AI.

## Chess engine
Standard legal moves are generated from pseudo-legal candidates and filtered by king safety. Custom pieces use the selected movement presets. Promotion moves expand into queen, rook, bishop and knight choices. The bot evaluates material and positional bonuses and searches to a bounded depth using alpha-beta pruning. Search snapshots are restored after each candidate so analysis does not mutate the visible game.

## Persistence and privacy
Positions and custom mods are saved locally through Android SharedPreferences. FEN import validates the board before replacing the current position. Core gameplay requires no internet permission, account or remote model.

## Build configuration
- JDK 17; Android Gradle Plugin 8.7.3; Kotlin 2.0.21; Gradle 8.9.
- compileSdk 35; targetSdk 35; minSdk 23.
- Preview version 1.3.
