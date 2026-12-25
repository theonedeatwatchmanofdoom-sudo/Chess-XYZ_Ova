# Chess XYZ_Ova v1.1-preview — feature report

## Native Android app

The Android application is now implemented as a native Kotlin Activity and custom Canvas chessboard. It does not load HTML, JavaScript, WebView content, remote scripts, model weights, or network chess libraries. The app can play standard chess without an internet connection.

## Implemented features

1. Native Android launch screen and controls.
2. Custom Canvas-rendered 8×8 chessboard.
3. Tap-to-select pieces.
4. Legal destination highlighting.
5. Legal move validation.
6. Turn tracking for White and Black.
7. Check detection.
8. Checkmate detection.
9. Stalemate detection.
10. King-side castling.
11. Queen-side castling.
12. En passant.
13. Automatic queen promotion.
14. Undo last move.
15. Redo undone move.
16. Last-move highlighting.
17. Move history display.
18. Capture-prioritizing local bot move.
19. Destination hint for a selected piece.
20. Board orientation flip.
21. Four board color palettes.
22. Optional rank/file coordinates.
23. Toggle legal-target markers.
24. Haptic feedback toggle.
25. FEN export and clipboard copy.
26. FEN import with validation.
27. Lightweight PGN-style move export and clipboard copy.
28. Save current position to Android SharedPreferences.
29. Restore the saved position on startup.
30. Manual load of the saved position.
31. Confirm-before-reset new game dialog.
32. Offline-first operation with no network permission required.

## Automated regression tests

The JVM test suite checks:
- 20 legal moves from the starting position.
- Undo and redo restoration.
- FEN round-tripping.
- Both castling options in an open position.
- En passant generation and capture.
- Pawn promotion.
- Checkmate detection.
- Invalid FEN rejection.

Run with:

```bash
cd android
gradle --no-daemon :app:testDebugUnitTest
```

## Known limitations

- Bot strength is intentionally modest: one-ply material/capture scoring with a small random tie-breaker. It is not a search engine.
- The promotion choice is always queen.
- Threefold repetition, 50-move draw, insufficient-material draw, and repetition-aware search are not implemented.
- The move list is human-readable but not a complete PGN implementation; SAN disambiguation, tags, comments, and variations are not supported.
- The board editor, custom-piece lab, and WebLLM experiment from the old browser prototype are not part of this native release.
- Automated tests do not replace installation and interaction tests on physical Android devices.
- The release APK is debug-signed, not Play Store signed.

## Planned next work

- Promotion chooser and full draw-rule support.
- Search-based engine integration with configurable difficulty.
- Timed games and clock controls.
- Puzzle mode and local training positions.
- Accessibility labels, larger-piece options, and improved screen-reader support.
- Android instrumentation tests and device-size QA.
- Optional C++ engine bridge only after its build, licensing, and Android ABI packaging are verified.
