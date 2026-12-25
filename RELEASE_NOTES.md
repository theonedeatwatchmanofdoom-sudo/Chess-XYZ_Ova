# Chess XYZ_Ova v0.1.0-preview

## Preview contents
- Browser chessboard with legal standard chess rules.
- Position editor and FEN export.
- Custom piece definition editor.
- Optional WebLLM integration with model discovery and loading progress.
- Android WebView application shell.

## Known limitations
- Custom pieces are definitions only; custom movement/abilities are not yet executed by the standard chess rules engine.
- AI model loading requires WebGPU and an initial internet connection. Fully offline model startup depends on successful model caching.
- Local bot is a heuristic prototype, not a full-strength chess engine.
- A GitHub Release artifact has not been published: the available GitHub connection can commit repository files but does not expose a release/tag publishing operation.
