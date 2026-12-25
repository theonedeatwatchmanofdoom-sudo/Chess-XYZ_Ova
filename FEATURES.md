# Chess XYZ_Ova — Feature report

## Implemented in this preview
- Responsive chessboard UI and move selection.
- Standard legal chess rules through chess.js: check, checkmate, stalemate, castling, en passant, promotion and draw detection.
- Move history, undo, restart and board flip.
- Local opponent move picker with four selectable heuristic presets; corrected side-to-move evaluation so it scores from the mover's perspective (not a grandmaster engine).
- Board setup editor: place/remove standard pieces and export FEN.
- Custom piece-definition library: name, icon, movement preset, custom offset text and ability description; saved in localStorage.
- Optional WebLLM controller with init, ask, stop and reset; dynamic prebuilt model selection; progress reporting; temperature and system prompt controls.
- Service worker and web app manifest for app-shell caching.
- Android WebView shell project.
- GitHub Actions workflow to build a debug APK and attach it to a GitHub pre-release on matching preview tags.

## Important current limitations
- This is an early preview, not a full Chess.com replacement. Proprietary Chess.com bots, branding, bot identities and assets are not copied.
- Custom piece definitions are stored and displayed, but arbitrary movement, immunity and AI-generated abilities are not yet wired into the legal move engine.
- The setup editor edits the chess.js board. For unusual positions, use FEN export; chess.js enforces standard chess constraints.
- WebLLM requires WebGPU and an initial network download of its JS/model weights. Model weights are cached by the WebLLM runtime where supported; offline startup depends on cache persistence and the selected browser/WebView. The app shell service worker does not guarantee that third-party model weights are cached.
- The UI displays generated explanations, not private chain-of-thought. It does not expose hidden internal reasoning.
- The current bot is a lightweight material-scoring prototype, not a complete Stockfish integration.

## Roadmap
- Integrate a full chess engine and validated custom-variant rules layer.
- Add editable movement masks, triggers, capture immunities and promotion rules.
- Add visual drag-and-drop rule blocks and import/exportable variant packs.
- Add curated original bot personalities and difficulty calibration.
- Add local multiplayer, clocks, themes, puzzles, analysis and accessibility improvements.
- Add production Android signing and automated UI/rules regression tests.
