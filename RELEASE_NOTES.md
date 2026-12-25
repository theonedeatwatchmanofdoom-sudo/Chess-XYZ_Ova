# Chess XYZ_Ova v1.1-preview

Download the APK from the GitHub [Releases page](https://github.com/theonedeatwatchmanofdoom-sudo/Chess-XYZ_Ova/releases) after the preview release is published.

## Major rewrite

The Android application has been remade as a native Kotlin app. The previous WebView wrapper and web runtime are no longer used by the Android launcher. The native app has no network permission and does not need internet access to play chess.

## Added

- Native Canvas chessboard and Android controls.
- Self-contained Kotlin standard-chess rules engine.
- Legal moves, check, checkmate, stalemate, castling, en passant, and queen promotion.
- Undo/redo, move history, last-move highlighting, hints, and a capture-prioritizing bot.
- Board flip, four palettes, coordinates, legal target markers, and haptic feedback control.
- FEN import/export, PGN-style export, local save/load, and startup restore.
- Eight JVM regression tests for core chess behavior.
- GitHub Actions updated to checkout@v5 and setup-java@v5, install SDK packages individually, run tests, and build a named preview APK.
- README, feature report, architecture notes, and test guide.

## Verification status

The APK has **not** been declared ready until the v1.1 workflow succeeds. The build workflow runs tests before assembling the debug APK. The published artifact will be debug-signed and intended for preview testing.

## Known limitations

The local bot is a one-ply capture-prioritizing prototype, promotion defaults to queen, full draw rules are incomplete, and PGN output is lightweight rather than a full PGN implementation. See [FEATURES.md](FEATURES.md) for the complete list.
