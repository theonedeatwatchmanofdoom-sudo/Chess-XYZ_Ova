# Chess XYZ_Ova

**Chess XYZ_Ova v1.3-preview** is a native Android chess app written in Kotlin. This release adds a redesigned game screen, persistent side navigation, selectable opponents, coach dialogue, and a promotion chooser.

## Get the APK
Preview builds are published on the GitHub [Releases page](https://github.com/theonedeatwatchmanofdoom-sudo/Chess-XYZ_Ova/releases) after the release workflow completes. Successful Actions builds also upload temporary APK artifacts. Preview APKs are debug-signed and are not Google Play releases.

## Game experience
- Native dark card-based interface with a persistent side navigation rail.
- Custom chessboard with four palettes, outlined/shadowed pieces, legal-move dots, capture rings, last-move highlights, coordinates, and board flip.
- Five fictional bot opponents with distinct names, icons, play styles, and search levels.
- Offline search-based bot using material and positional evaluation with alpha-beta pruning.
- Three selectable fictional coaches with custom icons, specialties, greetings, move reactions, and contextual tips.
- Promotion dialog lets the player choose queen, rook, bishop, or knight.
- Undo/redo, new game, local two-player mode, move history, hints, haptics, FEN import/export, PGN-style export, and local save/restore.

## Mod Lab and custom creations
- Create, save, select and edit local mods.
- Edit custom starting positions with validated FEN.
- Create up to 26 named and iconed custom piece types per mod.
- Give custom pieces their own movement from 13 presets: king, queen, rook, bishop, knight, Amazon, Archbishop, Chancellor, Ferz, Wazir, Alfil, Dabbaba and Super Knight.
- Add the uncapturable ability to custom pieces.
- Drag movement blocks into the piece builder, or tap a block to select it.
- Describe supported piece rules in plain language; the offline phrase interpreter maps recognized movement and immunity phrases to safe rule presets. Arbitrary AI-generated rules are not yet supported.
- Export and import mod definitions as JSON code.
- Starter rulesets include Classic Chess, All Kings and No Check.
- Mods are stored locally on the device; no account or network permission is needed.

## Native technology
Kotlin and Android framework APIs power the activity, UI, board, chess engine, dialogs, and local storage. No WebView, HTML, JavaScript runtime, or network chess service is used.

## Build locally
Use JDK 17, Android SDK 35, and Gradle 8.9:
```bash
cd android
gradle --no-daemon :app:testDebugUnitTest
gradle --no-daemon :app:assembleDebug
```
APK output: `android/app/build/outputs/apk/debug/app-debug.apk`.

## Automated builds
GitHub Actions runs tests and builds an APK on pushes to main and pull requests targeting main. Tags matching `v*-preview` publish a GitHub prerelease. The workflow uses Node 24-compatible action generations.

## Limitations
The local bot is a lightweight engine, not Stockfish; search depth is capped for mobile performance. Puzzle mode, online multiplayer, clocks, complete draw adjudication, full PGN/SAN, accessibility review, and physical-device QA remain future work. The interface uses original Chess XYZ_Ova styling and original characters rather than copying proprietary chess-platform artwork.
