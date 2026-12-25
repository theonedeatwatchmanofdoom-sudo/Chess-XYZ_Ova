# Chess XYZ_Ova v1.2-preview — feature report

## Redesigned native interface
1. Persistent left navigation rail for Play, Bots, Coach, Analysis, Puzzles, and Settings.
2. Dark card-based game screen with player panels and dedicated board area.
3. Four board palettes, coordinates, board flip, and legal-target markers.
4. Refined chess-piece rendering with outlines and shadows.
5. Selected-square and last-move highlighting.
6. Capture rings and quiet-move destination dots.
7. Responsive square board sizing inside a scrollable Android screen.

## Play and opponents
8. Standard legal move generation and validation.
9. Turn tracking, check, checkmate, and stalemate.
10. King-side and queen-side castling.
11. En passant.
12. Promotion selection: queen, rook, bishop, or knight.
13. Undo and redo.
14. New game confirmation.
15. Local two-player mode on one device.
16. Five selectable fictional bot opponents with names, icons, styles, and levels.
17. Offline search-based bot with material and positional evaluation.
18. Alpha-beta pruning with bounded search depth.
19. Bot thinking status and automatic reply after the human move.
20. Move history.
21. Hints and contextual coach tips.

## Coaches and customization
22. Three selectable fictional coaches with custom icons.
23. Coach specialties, greetings, contextual advice, and move reactions.
24. Four board palettes.
25. Board orientation flip.
26. Optional coordinates.
27. Optional legal destination markers.
28. Haptic feedback toggle.

## Mod Lab and custom rules
37. Persistent local mod library with create, save, select, and edit flows.
38. Validated FEN board-position editor for custom setups.
39. Custom piece creator with a name, unique symbol, and icon.
40. Thirteen movement presets, including compound fairy pieces and extended knight jumps.
41. Drag-and-drop movement blocks and tap-to-select fallback.
42. Uncapturable ability for custom pieces.
43. All Kings and No Check rule presets.
44. Mod JSON import and export for sharing or editing definitions.
45. Custom piece movement is handled by the Kotlin chess rules engine.
46. Plain-language rule descriptions map supported movement and immunity phrases to known presets (offline; not a cloud AI model).

## Tools and storage
29. FEN export and clipboard copy.
30. FEN import with validation.
31. PGN-style move-list export and clipboard copy.
32. Save current position locally.
33. Restore saved position on startup.
34. Manual load of saved position.
35. Analysis tools for undo, redo, FEN, and move export.
36. Offline-first operation; no network permission is required for core chess play.

## Automated regression tests
The JVM suite checks starting move count, undo/redo, FEN round-trip, castling, en passant, all four promotion choices, underpromotion application, bot search state safety, checkmate detection, and invalid FEN rejection.

Run:
```bash
cd android
gradle --no-daemon :app:testDebugUnitTest
```

## Known limitations
- The bot is a compact offline search engine, not Stockfish; depth is capped at three plies.
- The move list is not a full PGN/SAN implementation.
- Threefold repetition, the 50-move rule, and insufficient-material draw adjudication are not yet implemented.
- Puzzle mode, clocks, online play, and cloud accounts are not included.
- CI does not replace accessibility, rendering, and physical-device QA.
- Preview APKs are debug-signed, not Play Store signed.
