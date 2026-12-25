# Chess XYZ_Ova v0.1.0-preview

## Preview contents
- Browser chessboard with legal standard chess rules through chess.js.
- Position editor and FEN export.
- Custom piece definition editor (definitions are saved locally).
- Optional WebLLM integration with model discovery and loading progress.
- Android WebView application shell.
- Automated GitHub Actions build for a debug APK; matching preview tags publish a GitHub pre-release with the APK attached.
- Corrected the local bot's side-to-move evaluation and clarified that its presets are heuristic rather than search-based.

## Known limitations
- Custom pieces are definitions only; custom movement and abilities are not yet executed by the standard chess rules engine.
- AI model loading requires WebGPU and an initial internet connection. Fully offline model startup depends on successful model caching and browser support.
- Local bot is a heuristic prototype, not a full-strength chess engine.
- The Android output is a debug-signed preview APK, not a production/Play Store signed build.
- The APK build has not yet been confirmed successful by a GitHub Actions run. Push a tag such as `v0.1.0-preview` to trigger the workflow and automatic pre-release publication.
