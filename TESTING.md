# Testing guide

## Automated tests

From the repository root:

```bash
cd android
gradle --no-daemon :app:testDebugUnitTest
```

The current JVM tests cover opening move count, undo/redo, FEN round-trip, castling, en passant, queen promotion, checkmate, and malformed FEN rejection.

## Build a debug APK

```bash
cd android
gradle --no-daemon :app:assembleDebug
```

Expected output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Manual Android device checklist

- Install and launch the debug APK.
- Confirm the board is square and fits the available screen width.
- Play a short legal game and verify turn switching.
- Verify check, checkmate, and stalemate positions using FEN import.
- Verify castling and en passant using test FEN positions.
- Verify promotion; this preview promotes to queen automatically.
- Undo and redo several moves.
- Flip the board and confirm input coordinates remain correct.
- Cycle through all four palettes.
- Toggle coordinates, legal targets, and haptic feedback.
- Copy and import FEN; export the move list.
- Save a position, close the app, relaunch, and confirm startup restore.

## Release acceptance

Do not call the preview release build verified until GitHub Actions reports success for both `testDebugUnitTest` and `assembleDebug`, and the APK artifact is present.
