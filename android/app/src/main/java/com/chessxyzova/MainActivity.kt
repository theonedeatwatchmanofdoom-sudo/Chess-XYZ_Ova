package com.chessxyzova

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Vibrator
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.InputType
import kotlin.math.min

class MainActivity : Activity() {
    private val game = ChessGame()
    private lateinit var board: ChessBoardView
    private lateinit var status: TextView
    private lateinit var history: TextView
    private lateinit var botSummary: TextView
    private lateinit var coachSummary: TextView
    private lateinit var coachQuote: TextView
    private lateinit var opponentAvatarView: TextView
    private lateinit var opponentNameView: TextView
    private lateinit var opponentDetailView: TextView
    private var selected = -1
    private var targets = emptyList<ChessMove>()
    private var flipped = false
    private var coordinates = true
    private var showTargets = true
    private var sound = true
    private var theme = 0
    private var vsBot = true
    private var botIndex = 1
    private var coachIndex = 0
    private var botThinking = false
    private var activeMod: ChessMod? = null
    private val modStore by lazy { ChessModStore(prefs) }
    private val handler = Handler(Looper.getMainLooper())
    private val prefs by lazy { getSharedPreferences("chess_xyz_ova", Context.MODE_PRIVATE) }

    private data class Bot(val name: String, val icon: String, val level: Int, val style: String, val intro: String)
    private data class Coach(val name: String, val icon: String, val specialty: String, val greeting: String)
    private val bots = listOf(
        Bot("Pip", "🐣", 1, "Beginner", "Let's learn together. I'll give you room to explore."),
        Bot("Scout", "🦊", 2, "Casual", "I like active pieces and simple tactics. Ready?"),
        Bot("Nova", "🤖", 3, "Club player", "I'll look for threats and make you earn every square."),
        Bot("Atlas", "🦉", 4, "Advanced", "Expect patient plans, pressure, and precise calculation."),
        Bot("Vortex", "🐉", 5, "Expert", "I'll test your calculation. Take your time.")
    )
    private val coaches = listOf(
        Coach("Mira", "🧭", "Tactics coach", "Hi! I'm Mira. We'll spot checks, captures, and threats one move at a time."),
        Coach("Theo", "🧩", "Patient teacher", "I'm Theo. No rush—strong chess starts with asking what changed."),
        Coach("Sage", "🌟", "Strategy coach", "I'm Sage. Let's improve piece activity, king safety, and long-term plans.")
    )
    private var coachDialogue = coaches[0].greeting

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF111820.toInt()
        window.navigationBarColor = 0xFF111820.toInt()
        activeMod = modStore.builtIns().first()
        game.setMod(activeMod)
        buildUi()
        prefs.getString("saved_fen", null)?.let { if (game.loadFen(it)) coachDialogue = "Welcome back. Your saved position is ready." }
        refresh()
    }

    private fun buildUi() {
        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(0xFF111820.toInt())
        }
        val rail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            setPadding(dp(5), dp(14), dp(5), dp(10))
            setBackgroundColor(0xFF0C1218.toInt())
        }
        rail.addView(label("♞", 28f, 0xFF8BC7A4.toInt(), true).apply { gravity = Gravity.CENTER; setPadding(0, dp(2), 0, dp(22)) })
        railItem(rail, "♟", "Play") { toast("You're in Play") }
        railItem(rail, "🧩", "Mod Lab") { openModLab() }
        railItem(rail, "🤖", "Bots") { chooseBot() }
        railItem(rail, "🧭", "Coach") { chooseCoach() }
        railItem(rail, "♜", "Analysis") { showAnalysisTools() }
        railItem(rail, "▦", "Puzzles") { toast("Puzzle mode is planned for a future update") }
        railItem(rail, "⚙", "Settings") { showSettings() }
        shell.addView(rail, LinearLayout.LayoutParams(dp(66), -1))

        val scroll = ScrollView(this).apply { isFillViewport = true; overScrollMode = View.OVER_SCROLL_NEVER }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(24))
        }
        scroll.addView(page)
        shell.addView(scroll, LinearLayout.LayoutParams(0, -1, 1f))
        setContentView(shell)

        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("CHESS XYZ", 19f, 0xFFF2F5F7.toInt(), true))
        brand.addView(label("PLAY • LEARN • IMPROVE", 9f, 0xFF81919E.toInt(), true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(pill("🧩 MOD LAB", 0xFF29443A.toInt(), 0xFFC8EBD6.toInt()) { openModLab() }, LinearLayout.LayoutParams(-2, dp(42)))
        header.addView(pill("⋯", 0xFF26333D.toInt(), 0xFFE3EAF0.toInt()) { showMore() }, LinearLayout.LayoutParams(dp(46), dp(42)))
        page.addView(header)
        page.addView(space(12))

        val gameHeader = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        gameHeader.addView(label("PLAY COMPUTER", 11f, 0xFF8BC7A4.toInt(), true), LinearLayout.LayoutParams(0, -2, 1f))
        gameHeader.addView(pill(if (vsBot) "VS BOT  ▾" else "LOCAL  ▾", 0xFF25333D.toInt(), 0xFFDDE6EC.toInt()) { chooseMode() })
        page.addView(gameHeader)
        page.addView(space(10))

        val opponent = playerCard(bots[botIndex].icon, bots[botIndex].name, "${bots[botIndex].style} · Level ${bots[botIndex].level}", true) { chooseBot() }
        page.addView(opponent)
        page.addView(space(8))

        status = label("White to move", 13f, 0xFFE8EEF2.toInt(), true).apply {
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(0xFF1D2A33.toInt(), 12)
        }
        page.addView(status)
        page.addView(space(8))

        val boardFrame = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(3), dp(3), dp(3), dp(3))
            background = rounded(0xFF26343D.toInt(), 12)
        }
        board = ChessBoardView(this)
        boardFrame.addView(board, LinearLayout.LayoutParams(-1, -2))
        page.addView(boardFrame, LinearLayout.LayoutParams(-1, -2))
        page.addView(space(8))

        val you = playerCard("🙂", "You", "White · Playing", false) { toast("You're playing as White") }
        page.addView(you)
        page.addView(space(12))

        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        controls.addView(pill("↶  UNDO", 0xFF26343D.toInt(), 0xFFE7EDF1.toInt()) { if (game.undo()) { selected = -1; refresh() } }, LinearLayout.LayoutParams(0, dp(46), 1f).apply { setMargins(0, 0, dp(5), 0) })
        controls.addView(pill("NEW GAME", 0xFF79B995.toInt(), 0xFF102018.toInt()) { confirmNew() }, LinearLayout.LayoutParams(0, dp(46), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        controls.addView(pill("REDO  ↷", 0xFF26343D.toInt(), 0xFFE7EDF1.toInt()) { if (game.redo()) { selected = -1; refresh() } }, LinearLayout.LayoutParams(0, dp(46), 1f).apply { setMargins(dp(5), 0, 0, 0) })
        page.addView(controls)
        page.addView(space(14))

        val actionGrid = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actionGrid.addView(pill("💡  Hint", 0xFF20352F.toInt(), 0xFFB5E3C7.toInt()) { hint() }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(0, 0, dp(5), 0) })
        actionGrid.addView(pill("⚡  Bot move", 0xFF20313D.toInt(), 0xFFD1E2EE.toInt()) { botMove() }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        actionGrid.addView(pill("⇄  Flip", 0xFF20313D.toInt(), 0xFFD1E2EE.toInt()) { flipped = !flipped; refresh() }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(dp(5), 0, 0, 0) })
        page.addView(actionGrid)
        page.addView(space(16))

        val coachCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = rounded(0xFF1A2B2A.toInt(), 14)
        }
        val coachHead = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        coachSummary = label("${coaches[coachIndex].icon}  ${coaches[coachIndex].name} · ${coaches[coachIndex].specialty}", 13f, 0xFFB8E5CB.toInt(), true)
        coachHead.addView(coachSummary, LinearLayout.LayoutParams(0, -2, 1f))
        coachHead.addView(pill("CHANGE", 0xFF29443A.toInt(), 0xFFC8EBD6.toInt()) { chooseCoach() })
        coachCard.addView(coachHead)
        coachQuote = label(coachDialogue, 13f, 0xFFD3E3DA.toInt(), false).apply { setPadding(0, dp(9), 0, dp(2)) }
        coachCard.addView(coachQuote)
        coachCard.addView(pill("ASK FOR A TIP", 0xFF29443A.toInt(), 0xFFC8EBD6.toInt()) { coachTip() }, LinearLayout.LayoutParams(-2, dp(38)).apply { topMargin = dp(8) })
        page.addView(coachCard)
        page.addView(space(15))

        page.addView(label("MOVE HISTORY", 11f, 0xFF91A3AE.toInt(), true))
        history = label("Your moves will appear here.", 13f, 0xFFD7E0E8.toInt(), false).apply {
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(0xFF1A252D.toInt(), 12)
        }
        page.addView(space(7))
        page.addView(history)
        page.addView(space(12))
        botSummary = label("", 10f, 0xFF71838F.toInt(), false)
        page.addView(botSummary)
        page.addView(label("Offline chess · Your games stay on this device", 10f, 0xFF71838F.toInt(), false).apply { setPadding(0, dp(10), 0, 0) })
    }

    private fun openModLab() {
        // Open a dedicated full-screen workshop surface rather than a small chooser dialog.
        val dialog = Dialog(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(0xFF111820.toInt())
        }
        root.addView(label("🧩  MOD LAB", 24f, 0xFFF2F5F7.toInt(), true))
        root.addView(label("YOUR CHESS WORKSHOP", 11f, 0xFF8BC7A4.toInt(), true).apply {
            setPadding(0, dp(5), 0, dp(8))
        })
        root.addView(label("Create rule sets, edit positions, invent pieces, and move between your saved creations.", 13f, 0xFFB8C5CD.toInt(), false).apply {
            setPadding(0, 0, 0, dp(16))
        })
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val tools = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val actions = listOf(
            "📚  MY MODS · ${modStore.load().size} SAVED" to { chooseSavedMod() },
            "♟  BROWSE BUILT-IN RULE SETS" to { chooseBuiltInMod() },
            "＋  CREATE A NEW MOD" to { editMod(ChessMod("mod-" + System.currentTimeMillis(), "My new mod", "A custom chess ruleset.", game.fen())) },
            "✎  EDIT ACTIVE MOD" to { editMod(activeMod ?: modStore.builtIns().first()) },
            "▦  BOARD & POSITION EDITOR" to { editPosition() },
            "✦  CREATE CUSTOM PIECE" to { editPiece(activeMod ?: modStore.builtIns().first()) },
            "⇧  EXPORT ACTIVE MOD CODE" to { exportModCode() },
            "⇩  IMPORT MOD CODE" to { importModCode() }
        )
        actions.forEach { (title, action) ->
            tools.addView(pill(title, 0xFF243A34.toInt(), 0xFFD2EBDD.toInt()) {
                dialog.dismiss()
                action()
            }, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(9) })
        }
        scroll.addView(tools)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(pill("CLOSE WORKSHOP", 0xFF26333D.toInt(), 0xFFE3EAF0.toInt()) {
            dialog.dismiss()
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(12) })
        dialog.setContentView(root)
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(-1, -1)
    }

    private fun chooseSavedMod() {
        val mods = modStore.load()
        if (mods.isEmpty()) { toast("No saved mods yet. Create one first."); return }
        AlertDialog.Builder(this).setTitle("Your creations")
            .setItems(mods.map { "🧩 " + it.name + " · " + it.pieces.size + " custom pieces" }.toTypedArray()) { _, i -> editMod(mods[i]) }
            .setNegativeButton("Cancel", null).show()
    }

    private fun chooseBuiltInMod() {
        val mods = modStore.builtIns()
        AlertDialog.Builder(this).setTitle("Starter rule sets")
            .setItems(mods.map { "♟ " + it.name + " — " + it.description }.toTypedArray()) { _, i ->
                activeMod = mods[i]; game.setMod(activeMod)
                if (game.loadFen(activeMod!!.startingFen)) { selected = -1; targets = emptyList(); refresh(); toast(activeMod!!.name + " enabled") }
                else toast("Invalid starting position")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun editMod(source: ChessMod) {
        val name = EditText(this).apply { setSingleLine(); hint = "Mod name"; setText(source.name) }
        val description = EditText(this).apply { hint = "Describe your rules and world"; setText(source.description) }
        val fen = EditText(this).apply { hint = "Starting position (FEN)"; setText(source.startingFen); inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE }
        val allKings = CheckBox(this).apply { text = "ALL KINGS · every piece moves one square in any direction"; isChecked = source.allKings; setTextColor(0xFFE7EDF1.toInt()) }
        val noCheck = CheckBox(this).apply { text = "NO CHECK · disable check and checkmate restrictions"; isChecked = source.noCheck; setTextColor(0xFFE7EDF1.toInt()) }
        val pieceList = TextView(this).apply { setTextColor(0xFFB6DCC8.toInt()); text = "CUSTOM PIECES (" + source.pieces.size + "/40)\n" + source.pieces.joinToString("\n") { it.icon + " " + it.name + " [" + it.symbol + "] · " + it.movement + if (it.uncapturable) " · IMMUNE" else "" } }
        val addPiece = Button(this).apply { text = "＋ Add custom piece"; setOnClickListener { editPiece(source) } }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(8), dp(18), dp(8)); addView(name); addView(description); addView(fen); addView(allKings); addView(noCheck); addView(pieceList); addView(addPiece) }
        AlertDialog.Builder(this).setTitle("Mod Workshop").setView(ScrollView(this).apply { addView(content) }).setNegativeButton("Cancel", null)
            .setNeutralButton("Start mod") { _, _ ->
                val edited = source.copy(name = name.text.toString().ifBlank { "Untitled mod" }, description = description.text.toString(), startingFen = fen.text.toString(), allKings = allKings.isChecked, noCheck = noCheck.isChecked)
                game.setMod(edited)
                if (game.loadFen(edited.startingFen)) { activeMod = edited; selected = -1; targets = emptyList(); refresh(); toast("Mod started") }
                else { game.setMod(activeMod); toast("Invalid FEN. Current game was not changed.") }
            }
            .setPositiveButton("Save mod") { _, _ ->
                val edited = source.copy(name = name.text.toString().ifBlank { "Untitled mod" }, description = description.text.toString(), startingFen = fen.text.toString(), allKings = allKings.isChecked, noCheck = noCheck.isChecked)
                val validator = ChessGame().apply { setMod(edited) }
                if (!validator.loadFen(edited.startingFen)) { toast("Invalid FEN. Mod was not saved or activated."); return@setPositiveButton }
                modStore.save(modStore.load().filterNot { it.id == edited.id } + edited)
                activeMod = edited
                game.setMod(edited)
                game.loadFen(edited.startingFen)
                selected = -1; targets = emptyList(); refresh()
                toast("Saved " + edited.name)
            }.show()
    }

    private fun editPosition() {
        val input = EditText(this).apply { hint = "FEN position"; setText(game.fen()); inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE }
        AlertDialog.Builder(this).setTitle("Board & position editor").setMessage("Arrange, replace, duplicate or remove pieces by editing the board FEN. The position is validated before it is applied.").setView(input).setNegativeButton("Cancel", null)
            .setPositiveButton("Apply position") { _, _ -> if (game.loadFen(input.text.toString())) { selected = -1; targets = emptyList(); refresh(); toast("Custom position applied") } else toast("Invalid position; board left unchanged") }.show()
    }

    private fun editPiece(mod: ChessMod) {
        val name = EditText(this).apply { hint = "Piece name"; setText("My piece") }
        val symbol = EditText(this).apply { hint = "Unique letter A-Z or Greek (not K Q R B N P)"; setText("A"); filters = arrayOf(android.text.InputFilter.LengthFilter(1)) }
        val icon = EditText(this).apply { hint = "Piece icon (emoji or symbol)"; setText("✦") }
        val ruleDescription = EditText(this).apply { hint = "Describe the piece: e.g. moves like a queen and knight; cannot be captured" }
        val labels = listOf("Knight jump" to "KNIGHT_JUMP","King step" to "KING_STEP","Queen slide" to "QUEEN_SLIDE","Rook slide" to "ROOK_SLIDE","Bishop slide" to "BISHOP_SLIDE","Amazon" to "AMAZON","Archbishop" to "ARCHBISHOP","Chancellor" to "CHANCELLOR","Ferz" to "FERZ","Wazir" to "WAZIR","Alfil" to "ALFIL","Dabbaba" to "DABBABA","Super Knight" to "SUPER_KNIGHT")
        var selectedMovement = "KNIGHT_JUMP"
        val dropZone = TextView(this).apply {
            text = "DROP A MOVEMENT BLOCK HERE  ·  Knight jump"
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(14), dp(8), dp(14))
            setTextColor(0xFFEAF4F8.toInt())
            background = rounded(0xFF243847.toInt(), 12)
            setOnDragListener { _, event ->
                if (event.action == android.view.DragEvent.ACTION_DROP) {
                    val id = event.clipData.getItemAt(0).text.toString()
                    if (labels.any { it.second == id }) { selectedMovement = id; text = "✓ MOVEMENT: " + labels.first { it.second == id }.first }
                }
                true
            }
        }
        val palette = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        labels.forEach { pair ->
            val block = TextView(this).apply {
                text = "▦  " + pair.first
                setTextColor(0xFFD7E7F0.toInt())
                setPadding(dp(10), dp(8), dp(10), dp(8))
                background = rounded(0xFF1C2A34.toInt(), 9)
                isClickable = true
                setOnClickListener { selectedMovement = pair.second; dropZone.text = "✓ MOVEMENT: " + pair.first }
                setOnLongClickListener { startDrag(ClipData.newPlainText("movement", pair.second), View.DragShadowBuilder(this), null, 0); true }
            }
            palette.addView(block, LinearLayout.LayoutParams(-1, dp(38)).apply { bottomMargin = dp(4) })
        }
        val immune = CheckBox(this).apply { text = "Uncapturable · opponents cannot capture this piece"; setTextColor(0xFFE7EDF1.toInt()) }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(8), dp(18), dp(8))
            addView(name); addView(symbol); addView(icon); addView(label("DESCRIBE THE RULE (offline phrase interpreter)", 11f, 0xFF9CB3C2.toInt(), true)); addView(ruleDescription)
            addView(label("MOVEMENT BLOCK PALETTE · tap or drag a block", 11f, 0xFF9CB3C2.toInt(), true))
            addView(ScrollView(this@MainActivity).apply { addView(palette) }, LinearLayout.LayoutParams(-1, dp(180)))
            addView(dropZone); addView(immune)
        }
        AlertDialog.Builder(this).setTitle("Piece Creator")
            .setMessage("Create a named, iconed piece with custom movement and a special ability. Each mod can hold up to 40 custom symbols, including Greek letters.")
            .setView(ScrollView(this).apply { addView(content) }).setNegativeButton("Cancel", null)
            .setPositiveButton("Add piece") { _, _ ->
                val s = symbol.text.toString().uppercase().firstOrNull()
                if (s == null || !s.isLetter() || s in "KQRBNP") { toast("Choose an unused letter other than K, Q, R, B, N or P"); return@setPositiveButton }
                val ruleText = ruleDescription.text.toString().trim()
                val normalized = ruleText.lowercase()
                val inferred = when {
                    ("queen" in normalized && "knight" in normalized) || "amazon" in normalized -> "AMAZON"
                    ("bishop" in normalized && "knight" in normalized) || "archbishop" in normalized -> "ARCHBISHOP"
                    ("rook" in normalized && "knight" in normalized) || "chancellor" in normalized -> "CHANCELLOR"
                    "queen" in normalized -> "QUEEN_SLIDE"
                    "rook" in normalized -> "ROOK_SLIDE"
                    "bishop" in normalized -> "BISHOP_SLIDE"
                    "knight" in normalized -> "KNIGHT_JUMP"
                    "king" in normalized -> "KING_STEP"
                    "ferz" in normalized || "diagonal one" in normalized -> "FERZ"
                    "wazir" in normalized || "orthogonal one" in normalized -> "WAZIR"
                    else -> selectedMovement
                }
                val immunity = immune.isChecked || "uncapturable" in normalized || "cannot be captured" in normalized || "immune" in normalized
                val piece = ModPiece(name.text.toString().ifBlank { "Custom piece" }, s, icon.text.toString().ifBlank { "✦" }, inferred, immunity, ruleText)
                val updated = mod.copy(pieces = (mod.pieces.filterNot { it.symbol == s } + piece).take(40))
                activeMod = updated; game.setMod(updated); modStore.save(modStore.load().filterNot { it.id == updated.id } + updated)
                refresh(); toast(piece.name + " added to " + updated.name); handler.post { editMod(updated) }
            }.show()
    }

    private fun exportModCode() {
        val mod = activeMod ?: modStore.builtIns().first()
        copy(mod.toJson().toString(2), "Mod JSON copied — share or edit this code")
    }

    private fun importModCode() {
        val input = EditText(this).apply { hint = "Paste a Chess XYZ_Ova mod JSON"; inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE }
        AlertDialog.Builder(this).setTitle("Import mod code").setMessage("Paste an exported mod JSON. Imported code is treated as data; the app only accepts supported movement presets and abilities.")
            .setView(input).setNegativeButton("Cancel", null)
            .setPositiveButton("Import") { _, _ ->
                try {
                    val imported = ChessMod.fromJson(org.json.JSONObject(input.text.toString()))
                    require(imported.name.isNotBlank() && imported.pieces.size <= 40)
                    val old = activeMod
                    game.setMod(imported)
                    if (!game.loadFen(imported.startingFen)) { game.setMod(old); throw IllegalArgumentException("Invalid starting FEN") }
                    modStore.save(modStore.load().filterNot { it.id == imported.id } + imported)
                    activeMod = imported; selected = -1; targets = emptyList(); refresh(); toast("Imported " + imported.name)
                } catch (_: Exception) { toast("That mod code is invalid or uses unsupported rules") }
            }.show()
    }

    private fun playerCard(icon: String, name: String, detail: String, opponent: Boolean, click: () -> Unit): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = rounded(0xFF1B2730.toInt(), 12)
            isClickable = true
            setOnClickListener { click() }
        }
        val avatar = label(icon, 25f, 0xFFF0F3F5.toInt(), true).apply {
            gravity = Gravity.CENTER
            background = rounded(if (opponent) 0xFF31443E.toInt() else 0xFF344353.toInt(), 10)
        }
        card.addView(avatar, LinearLayout.LayoutParams(dp(42), dp(42)))
        val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
        val nameView = label(name, 14f, 0xFFF0F4F6.toInt(), true)
        val detailView = label(detail, 11f, 0xFF91A1AC.toInt(), false)
        details.addView(nameView)
        details.addView(detailView)
        if (opponent) { opponentAvatarView = avatar; opponentNameView = nameView; opponentDetailView = detailView }
        card.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(label(if (opponent) "CHANGE  ›" else "● ONLINE", 9f, if (opponent) 0xFF9ED5B5.toInt() else 0xFF82BFA0.toInt(), true))
        return card
    }

    private fun railItem(parent: LinearLayout, icon: String, title: String, action: () -> Unit) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(10))
            isClickable = true
            isFocusable = true
            descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
            contentDescription = title
            setOnClickListener { action() }
        }
        item.addView(label(icon, 21f, 0xFFB5C2CA.toInt(), true).apply { gravity = Gravity.CENTER; isClickable = false })
        item.addView(label(title, 9f, 0xFF8999A4.toInt(), true).apply { gravity = Gravity.CENTER; isClickable = false; setPadding(0, dp(3), 0, 0) })
        parent.addView(item, LinearLayout.LayoutParams(-1, dp(68)))
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun pill(text: String, backgroundColor: Int, textColor: Int, action: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 11f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(textColor)
            setPadding(dp(9), dp(7), dp(9), dp(7))
            background = rounded(backgroundColor, 10)
            isClickable = true
            setOnClickListener { action() }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private fun refresh() {
        status.text = when {
            botThinking -> "${bots[botIndex].icon}  ${bots[botIndex].name} is thinking…"
            game.isCheckmate() -> "Checkmate · ${if (game.whiteToMove) "White" else "Black"} is mated"
            game.isStalemate() -> "Draw · Stalemate"
            game.isCheck() -> "${if (game.whiteToMove) "White" else "Black"} to move · Check!"
            else -> "${if (game.whiteToMove) "White" else "Black"} to move"
        }
        if (activeMod != null && activeMod!!.id != "classic") status.text = status.text.toString() + "  ·  " + activeMod!!.name
        history.text = if (game.moves.isEmpty()) "Your moves will appear here." else game.moves.mapIndexed { i, move ->
            if (i % 2 == 0) "${i / 2 + 1}. $move" else move
        }.joinToString("     ")
        opponentAvatarView.text = bots[botIndex].icon
        opponentNameView.text = bots[botIndex].name
        opponentDetailView.text = "${bots[botIndex].style} · Level ${bots[botIndex].level}"
        botSummary.text = "OPPONENT  ${bots[botIndex].icon} ${bots[botIndex].name}  ·  ${bots[botIndex].style}  ·  Search depth ${bots[botIndex].level}"
        coachSummary.text = "${coaches[coachIndex].icon}  ${coaches[coachIndex].name} · ${coaches[coachIndex].specialty}"
        coachQuote.text = coachDialogue
        board.invalidate()
    }

    private fun onSquare(index: Int) {
        if (botThinking || game.isCheckmate() || game.isStalemate()) return
        if (vsBot && !game.whiteToMove) return
        if (selected >= 0) {
            val move = targets.firstOrNull { it.to == index }
            if (move != null) {
                val piece = game.pieceAt(move.from)
                if (piece.uppercaseChar() == 'P' && (move.to / 8 == 0 || move.to / 8 == 7)) {
                    choosePromotion(move)
                } else playMove(move)
                return
            }
        }
        if (game.pieceAt(index) != '.' && game.pieceAt(index).isUpperCase() == game.whiteToMove) {
            selected = index
            targets = game.legalMoves(index)
        } else {
            selected = -1
            targets = emptyList()
        }
        refresh()
    }

    private fun choosePromotion(move: ChessMove) {
        val choices = arrayOf("♕   Queen", "♖   Rook", "♗   Bishop", "♘   Knight")
        val pieces = charArrayOf('Q', 'R', 'B', 'N')
        AlertDialog.Builder(this)
            .setTitle("Choose your promotion")
            .setItems(choices) { _, which -> playMove(move.copy(promotion = pieces[which])) }
            .setOnCancelListener { refresh() }
            .show()
    }

    private fun playMove(move: ChessMove) {
        val captured = game.pieceAt(move.to) != '.' || move.enPassant
        if (!game.play(move)) return
        selected = -1
        targets = emptyList()
        feedback()
        coachDialogue = coachReaction(move, false, captured)
        refresh()
        if (vsBot && !game.whiteToMove && !game.isCheckmate() && !game.isStalemate()) {
            botThinking = true
            refresh()
            handler.postDelayed({ runBotTurn() }, 320)
        }
    }

    private fun runBotTurn() {
        if (!vsBot || game.whiteToMove || game.isCheckmate() || game.isStalemate()) {
            botThinking = false
            refresh()
            return
        }
        val move = game.bestMove(bots[botIndex].level.coerceIn(1, 4))
        botThinking = false
        if (move != null) {
            val captured = game.pieceAt(move.to) != '.' || move.enPassant
            game.play(move)
            coachDialogue = coachReaction(move, true, captured)
            feedback()
        }
        selected = -1
        targets = emptyList()
        refresh()
    }

    private fun botMove() {
        if (game.isCheckmate() || game.isStalemate()) return
        if (!vsBot) {
            toast("Two-player mode: Black makes the next move")
            return
        }
        if (game.whiteToMove) {
            toast("Make your move first")
            return
        }
        botThinking = true
        refresh()
        handler.postDelayed({ runBotTurn() }, 100)
    }

    private fun coachReaction(move: ChessMove, bot: Boolean, capture: Boolean): String {
        val line = when (coachIndex) {
            0 -> if (capture) "Good awareness of the capture. Before your next move, scan for checks and hanging pieces." else "Pause and scan the whole board: what is attacked, and what changed after that move?"
            1 -> if (game.isCheck()) "Notice the check. First find every legal king response, block, or capture." else "Nice. Ask yourself: did that move improve a piece or create a weakness?"
            else -> if (game.isCheck()) "King safety takes priority. Calculate forcing replies before making a plan." else "Think about your least active piece and how you can bring it into the game."
        }
        return if (bot) "${coaches[coachIndex].icon} ${coaches[coachIndex].name}: ${bots[botIndex].name} played. $line" else "${coaches[coachIndex].icon} ${coaches[coachIndex].name}: $line"
    }

    private fun chooseBot() {
        val options = bots.map { "${it.icon}  ${it.name}  ·  ${it.style} (Level ${it.level})" }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Choose your opponent")
            .setSingleChoiceItems(options, botIndex) { dialog, which ->
                botIndex = which
                coachDialogue = bots[which].intro
                dialog.dismiss()
                refresh()
                toast("Opponent changed to ${bots[which].name}")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun chooseCoach() {
        val options = coaches.map { "${it.icon}  ${it.name}  ·  ${it.specialty}" }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Choose your coach")
            .setSingleChoiceItems(options, coachIndex) { dialog, which ->
                coachIndex = which
                coachDialogue = coaches[which].greeting
                dialog.dismiss()
                refresh()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun chooseMode() {
        val options = arrayOf("Play against a bot", "Two players on this device")
        AlertDialog.Builder(this).setTitle("Game mode")
            .setSingleChoiceItems(options, if (vsBot) 0 else 1) { dialog, which ->
                vsBot = which == 0
                dialog.dismiss()
                confirmNew()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun coachTip() {
        coachDialogue = when {
            game.isCheck() -> "${coaches[coachIndex].name}: Your king is in check. Find all legal ways to respond before considering anything else."
            game.moves.isEmpty() -> "${coaches[coachIndex].name}: Start by controlling the centre, developing knights and bishops, and keeping your king safe."
            selected >= 0 -> {
                val move = targets.maxByOrNull { scoreCapture(game.pieceAt(it.to)) }
                if (move == null) "${coaches[coachIndex].name}: This piece has no legal moves." else "${coaches[coachIndex].name}: Consider ${square(move.from)} to ${square(move.to)}. Check whether it leaves another piece undefended."
            }
            else -> "${coaches[coachIndex].name}: Look for checks, captures, and direct threats. Then check whether your opponent has a stronger reply."
        }
        refresh()
    }

    private fun hint() {
        if (selected < 0) {
            coachTip()
            return
        }
        val best = targets.maxByOrNull { scoreCapture(game.pieceAt(it.to)) }
        if (best == null) toast("No legal moves for this piece")
        else {
            coachDialogue = "${coaches[coachIndex].name}: Try ${square(best.from)} → ${square(best.to)}. Before playing it, check what your opponent can do next."
            refresh()
        }
    }

    private fun scoreCapture(piece: Char) = when (piece.uppercaseChar()) {
        'Q' -> 90; 'R' -> 50; 'B', 'N' -> 30; 'P' -> 10; else -> 0
    }

    private fun square(index: Int) = "${'a' + index % 8}${8 - index / 8}"

    private fun confirmNew() {
        AlertDialog.Builder(this).setTitle("Start a new game?")
            .setMessage("The current board and move history will be reset.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Start") { _, _ ->
                handler.removeCallbacksAndMessages(null)
                botThinking = false
                game.reset()
                activeMod?.let { game.setMod(it); game.loadFen(it.startingFen) }
                selected = -1
                targets = emptyList()
                coachDialogue = bots[botIndex].intro
                refresh()
            }.show()
    }

    private fun showMore() {
        val items = arrayOf("Copy FEN", "Import FEN", "Export PGN", "Save position", "Load saved position", "Board appearance", "Settings")
        AlertDialog.Builder(this).setTitle("Game tools").setItems(items) { _, which ->
            when (which) {
                0 -> copy(game.fen(), "FEN copied")
                1 -> importFen()
                2 -> copy(game.pgn(), "Move list copied")
                3 -> { prefs.edit().putString("saved_fen", game.fen()).apply(); toast("Position saved on this device") }
                4 -> loadSaved()
                5 -> { theme = (theme + 1) % 4; refresh() }
                6 -> showSettings()
            }
        }.show()
    }

    private fun showAnalysisTools() {
        val options = arrayOf("Copy FEN", "Export move list", "Undo", "Redo")
        AlertDialog.Builder(this).setTitle("Analysis tools").setItems(options) { _, which ->
            when (which) {
                0 -> copy(game.fen(), "FEN copied")
                1 -> copy(game.pgn(), "Move list copied")
                2 -> if (game.undo()) { selected = -1; refresh() }
                3 -> if (game.redo()) { selected = -1; refresh() }
            }
        }.show()
    }

    private fun showSettings() {
        val options = arrayOf("Change board colours", "Toggle coordinates", "Toggle legal move hints", "Toggle haptic feedback", "Flip board")
        AlertDialog.Builder(this).setTitle("Settings").setItems(options) { _, which ->
            when (which) {
                0 -> theme = (theme + 1) % 4
                1 -> coordinates = !coordinates
                2 -> showTargets = !showTargets
                3 -> sound = !sound
                4 -> flipped = !flipped
            }
            refresh()
        }.show()
    }

    private fun importFen() {
        val input = EditText(this).apply {
            hint = "Paste standard chess FEN"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            setText(game.fen())
        }
        AlertDialog.Builder(this).setTitle("Import position").setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Load") { _, _ ->
                if (game.loadFen(input.text.toString())) {
                    selected = -1
                    targets = emptyList()
                    refresh()
                    toast("Position loaded")
                } else toast("That FEN position is invalid")
            }.show()
    }

    private fun loadSaved() {
        val saved = prefs.getString("saved_fen", null)
        if (saved == null) toast("No saved position yet")
        else if (game.loadFen(saved)) {
            selected = -1
            targets = emptyList()
            refresh()
            toast("Saved position loaded")
        }
    }

    private fun copy(value: String, message: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Chess XYZ_Ova", value))
        toast(message)
    }

    private fun feedback() {
        if (sound) try { (getSystemService(VIBRATOR_SERVICE) as Vibrator).vibrate(18) } catch (_: Exception) { }
    }

    private inner class ChessBoardView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val glyphs = mapOf(
            'K' to "♔", 'Q' to "♕", 'R' to "♖", 'B' to "♗", 'N' to "♘", 'P' to "♙",
            'k' to "♚", 'q' to "♛", 'r' to "♜", 'b' to "♝", 'n' to "♞", 'p' to "♟"
        )
        private val palettes = arrayOf(
            intArrayOf(0xFFE9DCC8.toInt(), 0xFF789477.toInt()),
            intArrayOf(0xFFE4E9EE.toInt(), 0xFF71879B.toInt()),
            intArrayOf(0xFFE8E3D3.toInt(), 0xFF9B8065.toInt()),
            intArrayOf(0xFFE9DCE4.toInt(), 0xFF8B6C83.toInt())
        )

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val size = MeasureSpec.getSize(widthMeasureSpec)
            setMeasuredDimension(size, size)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cell = min(width, height) / 8f
            val colors = palettes[theme % palettes.size]
            for (row in 0..7) for (col in 0..7) {
                val index = if (flipped) (7 - row) * 8 + (7 - col) else row * 8 + col
                val x = col * cell
                val y = row * cell
                paint.style = Paint.Style.FILL
                paint.color = colors[(row + col) % 2]
                canvas.drawRect(x, y, x + cell, y + cell, paint)
                if (game.lastMove?.from == index || game.lastMove?.to == index) {
                    paint.color = 0x5579C99B
                    canvas.drawRect(x, y, x + cell, y + cell, paint)
                }
                if (index == selected) {
                    paint.color = 0x8879C99B.toInt()
                    canvas.drawRect(x, y, x + cell, y + cell, paint)
                }
                if (showTargets && targets.any { it.to == index }) {
                    val capture = game.pieceAt(index) != '.'
                    paint.color = 0xAA233D32.toInt()
                    if (capture) {
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = cell * .055f
                        canvas.drawCircle(x + cell / 2, y + cell / 2, cell * .39f, paint)
                        paint.style = Paint.Style.FILL
                    } else canvas.drawCircle(x + cell / 2, y + cell / 2, cell * .105f, paint)
                }
                val piece = game.pieceAt(index)
                if (piece != '.') {
                    val glyph = glyphs[piece] ?: game.pieceGlyph(piece)
                    paint.textAlign = Paint.Align.CENTER
                    paint.textSize = cell * .76f
                    paint.typeface = Typeface.create("serif", Typeface.NORMAL)
                    paint.style = Paint.Style.FILL
                    paint.color = if (piece.isUpperCase()) 0xFFFDFCF7.toInt() else 0xFF172029.toInt()
                    paint.setShadowLayer(cell * .035f, cell * .015f, cell * .035f, 0x88000000.toInt())
                    canvas.drawText(glyph, x + cell / 2, y + cell * .78f, paint)
                    paint.clearShadowLayer()
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = cell * .012f
                    paint.color = if (piece.isUpperCase()) 0xFF65716C.toInt() else 0xFFDFE5E8.toInt()
                    canvas.drawText(glyph, x + cell / 2, y + cell * .78f, paint)
                    paint.style = Paint.Style.FILL
                }
                if (coordinates && col == 0) {
                    paint.textAlign = Paint.Align.LEFT
                    paint.textSize = cell * .14f
                    paint.typeface = Typeface.DEFAULT_BOLD
                    paint.color = if ((row + col) % 2 == 0) 0xFF4D6250.toInt() else 0xFFF4F1E9.toInt()
                    canvas.drawText((if (flipped) row + 1 else 8 - row).toString(), x + 3, y + cell - 3, paint)
                }
                if (coordinates && row == 7) {
                    paint.textAlign = Paint.Align.RIGHT
                    paint.textSize = cell * .14f
                    paint.typeface = Typeface.DEFAULT_BOLD
                    paint.color = if ((row + col) % 2 == 0) 0xFF4D6250.toInt() else 0xFFF4F1E9.toInt()
                    canvas.drawText(('a' + if (flipped) 7 - col else col).toString(), x + cell - 3, y + cell - 3, paint)
                }
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action == MotionEvent.ACTION_UP) {
                val cell = width / 8f
                val col = (event.x / cell).toInt().coerceIn(0, 7)
                val row = (event.y / cell).toInt().coerceIn(0, 7)
                val index = if (flipped) (7 - row) * 8 + (7 - col) else row * 8 + col
                onSquare(index)
                performClick()
                return true
            }
            return true
        }

        override fun performClick(): Boolean {
            super.performClick()
            return true
        }
    }
}
