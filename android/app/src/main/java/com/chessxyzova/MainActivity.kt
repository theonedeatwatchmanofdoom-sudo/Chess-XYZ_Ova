package com.chessxyzova

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.os.Vibrator
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import android.text.InputType
import kotlin.math.min

class MainActivity : Activity() {
    private val game=ChessGame()
    private lateinit var board:ChessBoardView
    private lateinit var status:TextView
    private lateinit var history:TextView
    private lateinit var fenLabel:TextView
    private var selected=-1
    private var targets=emptyList<ChessMove>()
    private var flipped=false
    private var coordinates=true
    private var showTargets=true
    private var sound=true
    private var theme=0
    private val prefs by lazy{getSharedPreferences("chess_xyz_ova",Context.MODE_PRIVATE)}
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=0xFF101820.toInt();window.navigationBarColor=0xFF101820.toInt();buildUi();val saved=prefs.getString("saved_fen",null);if(saved!=null&&game.loadFen(saved))toast("Restored saved position");refresh()}
    private fun buildUi(){
        val scroll=ScrollView(this);val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(12),dp(14),dp(18));setBackgroundColor(0xFF101820.toInt())};scroll.addView(root);setContentView(scroll)
        root.addView(TextView(this).apply{text="♟  CHESS XYZ_OVA";textSize=23f;setTextColor(0xFFF2F5F7.toInt());typeface=Typeface.DEFAULT_BOLD})
        root.addView(TextView(this).apply{text="Native Kotlin chess · v1.1-preview";textSize=13f;setTextColor(0xFF9FB0BE.toInt());setPadding(0,dp(3),0,dp(10))})
        status=TextView(this).apply{textSize=16f;typeface=Typeface.DEFAULT_BOLD;setTextColor(0xFF79D4B0.toInt());setPadding(0,dp(8),0,dp(8))};root.addView(status)
        board=ChessBoardView(this);root.addView(board,LinearLayout.LayoutParams(-1,dp(360)))
        row(root,"UNDO" to {if(game.undo()){selected=-1;feedback();refresh()}},"REDO" to {if(game.redo()){selected=-1;feedback();refresh()}},"NEW GAME" to {confirmNew()})
        row(root,"FLIP BOARD" to {flipped=!flipped;refresh()},"HINT" to {hint()},"BOT MOVE" to {botMove()})
        row(root,"COPY FEN" to {copy(game.fen(),"FEN copied")},"IMPORT FEN" to {importFen()},"EXPORT PGN" to {copy(game.pgn(),"PGN copied")})
        row(root,"SAVE" to {prefs.edit().putString("saved_fen",game.fen()).apply();toast("Saved on this device")},"LOAD" to {loadSaved()},"THEME" to {theme=(theme+1)%4;refresh()})
        row(root,"COORDINATES" to {coordinates=!coordinates;refresh()},"LEGAL TARGETS" to {showTargets=!showTargets;refresh()},"HAPTICS" to {sound=!sound;toast(if(sound)"Haptic feedback on" else "Haptic feedback off")})
        root.addView(TextView(this).apply{text="MOVE HISTORY";textSize=12f;typeface=Typeface.DEFAULT_BOLD;setTextColor(0xFF9FB0BE.toInt());setPadding(0,dp(14),0,dp(5))})
        history=TextView(this).apply{textSize=14f;setTextColor(0xFFD7E0E8.toInt());setPadding(dp(10),dp(10),dp(10),dp(10));setBackgroundColor(0xFF1A2732.toInt())};root.addView(history)
        fenLabel=TextView(this).apply{textSize=10f;setTextColor(0xFF7F929F.toInt());setPadding(0,dp(8),0,0)};root.addView(fenLabel)
        root.addView(TextView(this).apply{text="Included: legal moves, check/checkmate, stalemate, castling, en passant, queen promotion, undo/redo, material bot, hints, flip, themes, coordinates, target highlights, local save/load, FEN import/export and PGN export.";textSize=12f;setTextColor(0xFF9FB0BE.toInt());setPadding(0,dp(12),0,dp(8))})
    }
    private fun row(parent:LinearLayout,vararg actions:Pair<String,()->Unit>){val line=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;setPadding(0,dp(4),0,dp(4))};actions.forEach{(label,action)->val button=Button(this).apply{text=label;textSize=10f;isAllCaps=false;setOnClickListener{action()}};line.addView(button,LinearLayout.LayoutParams(0,dp(48),1f).apply{setMargins(dp(2),0,dp(2),0)})};parent.addView(line)}
    private fun refresh(){status.text=game.status();history.text=if(game.moves.isEmpty())"No moves yet" else game.moves.mapIndexed{i,m->if(i%2==0)"${i/2+1}. $m" else m}.joinToString("   ");fenLabel.text="FEN  ${game.fen()}";board.invalidate()}
    private fun onSquare(index:Int){
        if(selected>=0){val move=targets.firstOrNull{it.to==index};if(move!=null){if(game.play(move)){selected=-1;targets= emptyList();feedback();refresh();return}}}
        if(game.pieceAt(index)!='.'&&game.pieceAt(index).isUpperCase()==game.whiteToMove){selected=index;targets=game.legalMoves(index)}else{selected=-1;targets= emptyList()};refresh()
    }
    private fun botMove(){if(game.isCheckmate()||game.isStalemate())return;val candidates=game.allLegalMoves();if(candidates.isEmpty())return;val best=candidates.maxByOrNull{m->valuesFor(game.pieceAt(m.to))+(if(m.enPassant)1 else 0)+kotlin.random.Random.nextInt(0,2)}?:return;game.play(best);selected=-1;targets= emptyList();feedback();refresh()}
    private fun hint(){if(selected<0){toast("Select one of your pieces first");return};val best=targets.maxByOrNull{valuesFor(game.pieceAt(it.to))};if(best==null)toast("No legal moves for this piece")else toast("Try ${square(best.from)} → ${square(best.to)}")}
    private fun valuesFor(piece:Char)=mapOf('P' to 1,'N' to 3,'B' to 3,'R' to 5,'Q' to 9,'K' to 0)[piece.uppercaseChar()]?:0
    private fun square(i:Int)="${'a'+i%8}${8-i/8}"
    private fun confirmNew(){AlertDialog.Builder(this).setTitle("Start a new game?").setMessage("Current move history will be cleared.").setNegativeButton("Cancel",null).setPositiveButton("New game"){_,_->game.reset();selected=-1;targets= emptyList();refresh()}.show()}
    private fun importFen(){val input=EditText(this).apply{hint="Paste standard chess FEN";inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE;setText(game.fen())};AlertDialog.Builder(this).setTitle("Import FEN").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Load"){_,_->if(game.loadFen(input.text.toString())){selected=-1;targets= emptyList();refresh();toast("Position loaded")}else toast("Invalid FEN position")}.show()}
    private fun loadSaved(){val saved=prefs.getString("saved_fen",null);if(saved==null)toast("No saved position yet")else if(game.loadFen(saved)){selected=-1;targets= emptyList();refresh();toast("Saved position loaded")}}
    private fun copy(value:String,message:String){val clip=getSystemService(CLIPBOARD_SERVICE) as ClipboardManager;clip.setPrimaryClip(ClipData.newPlainText("Chess XYZ_Ova",value));toast(message)}
    private fun feedback(){if(sound)try{(getSystemService(VIBRATOR_SERVICE) as Vibrator).vibrate(18)}catch(_:Exception){}}
    private fun toast(message:String)=Toast.makeText(this,message,Toast.LENGTH_SHORT).show()
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    private inner class ChessBoardView(context:Context):View(context){
        private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
        private val glyphs=mapOf('K' to "♔",'Q' to "♕",'R' to "♖",'B' to "♗",'N' to "♘",'P' to "♙",'k' to "♚",'q' to "♛",'r' to "♜",'b' to "♝",'n' to "♞",'p' to "♟")
        override fun onMeasure(w:Int,h:Int){val width=MeasureSpec.getSize(w);setMeasuredDimension(width,width)}
        override fun onDraw(canvas:Canvas){super.onDraw(canvas);val cell=min(width,height)/8f;val colors=when(theme){0->intArrayOf(0xFFE7D7B8.toInt(),0xFF8A674D.toInt());1->intArrayOf(0xFFE6E9EF.toInt(),0xFF65758B.toInt());2->intArrayOf(0xFFD4E8D2.toInt(),0xFF52765D.toInt());else->intArrayOf(0xFFF0D2D2.toInt(),0xFF9B626A.toInt())}
            for(r in 0..7)for(c in 0..7){val index=if(flipped)(7-r)*8+(7-c)else r*8+c;val x=c*cell;val y=r*cell;paint.color=colors[(r+c)%2];canvas.drawRect(x,y,x+cell,y+cell,paint)
                if(index==selected){paint.color=0x8879D4B0.toInt();canvas.drawRect(x,y,x+cell,y+cell,paint)}
                if(game.lastMove?.from==index||game.lastMove?.to==index){paint.color=0x66F5D76E.toInt();canvas.drawRect(x,y,x+cell,y+cell,paint)}
                if(showTargets&&targets.any{it.to==index}){paint.color=0xAA236B55.toInt();canvas.drawCircle(x+cell/2,y+cell/2,cell*.13f,paint)}
                val p=game.pieceAt(index);if(p!='.'){paint.textAlign=Paint.Align.CENTER;paint.textSize=cell*.72f;paint.typeface=Typeface.create("serif",Typeface.NORMAL);paint.color=if(p.isUpperCase())0xFFFCFCFC.toInt()else 0xFF18202A.toInt();paint.setShadowLayer(2f,1f,2f,if(p.isUpperCase())0xFF202020.toInt()else 0xFFE5E5E5.toInt());canvas.drawText(glyphs[p]?:p.toString(),x+cell/2,y+cell*.77f,paint);paint.clearShadowLayer()}
                if(coordinates&&c==0){paint.textAlign=Paint.Align.LEFT;paint.textSize=cell*.15f;paint.color=if((r+c)%2==0)0xFF654B36.toInt()else 0xFFF1E8D8.toInt();canvas.drawText((if(flipped)r+1 else 8-r).toString(),x+3,y+cell-3,paint)}
                if(coordinates&&r==7){paint.textAlign=Paint.Align.RIGHT;paint.textSize=cell*.15f;paint.color=if((r+c)%2==0)0xFF654B36.toInt()else 0xFFF1E8D8.toInt();canvas.drawText(('a'+if(flipped)7-c else c).toString(),x+cell-3,y+cell-3,paint)}
            }}
        override fun onTouchEvent(event:MotionEvent):Boolean{if(event.action==MotionEvent.ACTION_UP){val cell=width/8f;val c=(event.x/cell).toInt().coerceIn(0,7);val r=(event.y/cell).toInt().coerceIn(0,7);val index=if(flipped)(7-r)*8+(7-c)else r*8+c;onSquare(index);performClick();return true};return true}
        override fun performClick():Boolean{super.performClick();return true}
    }
}
