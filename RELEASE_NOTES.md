# Chess XYZ_Ova v1.2-preview

## Highlights
- Rebuilt the main screen into a native game layout with a persistent left navigation rail.
- Added player cards, opponent selection, five original bot characters, and bot levels.
- Replaced capture-only random bot moves with bounded alpha-beta search and positional evaluation.
- Added three original coach characters with selectable specialties, greetings, contextual tips, and move reactions.
- Added a promotion chooser for queen, rook, bishop, and knight.
- Improved board rendering with new palettes, piece outlines and shadows, quiet-move dots, capture rings, and move highlights.
- Added local two-player mode and retained FEN, PGN-style export, save/load, undo/redo, and settings.
- Added regression tests for underpromotion and bot state safety.

## Preview caveats
The bot is an offline lightweight engine, not Stockfish. Online play, puzzle mode, clocks, complete draw adjudication, full PGN/SAN, accessibility review, and physical-device QA remain future work. This is a debug-signed preview APK.
