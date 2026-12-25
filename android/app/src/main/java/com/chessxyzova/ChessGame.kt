package com.chessxyzova

/** Compact standard-chess rules engine. Index 0 is a8; uppercase pieces are White. */
data class ChessMove(val from:Int,val to:Int,val promotion:Char='Q',val enPassant:Boolean=false,val castle:Boolean=false) {
    fun uci() = "${squareName(from)}${squareName(to)}"
}
private fun squareName(i:Int) = "${'a'+i%8}${8-i/8}"

class ChessGame {
    private var activeMod: ChessMod? = null
    fun setMod(mod: ChessMod?) { activeMod = mod }
    fun pieceGlyph(piece: Char): String = activeMod?.pieces?.firstOrNull { it.symbol == piece.uppercaseChar() }?.icon ?: piece.toString()
    private fun isUncapturable(piece: Char): Boolean = activeMod?.pieces?.firstOrNull { it.symbol == piece.uppercaseChar() }?.uncapturable == true

    private var b=CharArray(64){'.'}
    var whiteToMove=true; private set
    private var wk=true; private var wq=true; private var bk=true; private var bq=true
    private var ep=-1; private var half=0; private var full=1
    private data class State(val b:CharArray,val white:Boolean,val wk:Boolean,val wq:Boolean,val bk:Boolean,val bq:Boolean,val ep:Int,val half:Int,val full:Int,val last:ChessMove?,val moves:List<String>)
    private val past=mutableListOf<State>(); private val future=mutableListOf<State>()
    val moves=mutableListOf<String>(); var lastMove:ChessMove?=null; private set
    init{reset()}
    private fun snap()=State(b.copyOf(),whiteToMove,wk,wq,bk,bq,ep,half,full,lastMove,moves.toList())
    private fun restore(s:State){b=s.b.copyOf();whiteToMove=s.white;wk=s.wk;wq=s.wq;bk=s.bk;bq=s.bq;ep=s.ep;half=s.half;full=s.full;lastMove=s.last;moves.clear();moves.addAll(s.moves)}
    fun reset(){b=CharArray(64){'.'};val row="RNBQKBNR";for(c in 0..7){b[c]=row[c].lowercaseChar();b[8+c]='p';b[48+c]='P';b[56+c]=row[c]};whiteToMove=true;wk=true;wq=true;bk=true;bq=true;ep=-1;half=0;full=1;past.clear();future.clear();moves.clear();lastMove=null}
    fun pieceAt(i:Int)=if(i in 0..63)b[i] else '.'
    fun legalMoves(from:Int):List<ChessMove> {
        if(from !in 0..63||b[from]=='.'||b[from].isUpperCase()!=whiteToMove) return emptyList()
        val piece=b[from]
        val candidates=pseudo(from).flatMap { move ->
            if(piece.uppercaseChar()=='P' && (move.to/8==0 || move.to/8==7))
                listOf(move.copy(promotion='Q'),move.copy(promotion='R'),move.copy(promotion='B'),move.copy(promotion='N'))
            else listOf(move)
        }
        return candidates.filter { move ->
            val state=snap()
            raw(move)
            val legal=activeMod?.let { it.allKings || it.noCheck } == true || !check(!whiteToMove)
            restore(state)
            legal
        }
    }
    fun allLegalMoves()=b.indices.flatMap{legalMoves(it)}
    fun play(m:ChessMove):Boolean {
        if(m !in legalMoves(m.from)) return false
        past.add(snap())
        future.clear()
        val p=b[m.from]
        val captured=b[m.to]!='.'||m.enPassant
        val san=(if(p.uppercaseChar()=='P')"" else p.uppercaseChar().toString())+
            (if(captured)"x" else "")+squareName(m.to)+
            (if(p.uppercaseChar()=='P' && (m.to/8==0 || m.to/8==7))"=${m.promotion}" else "")
        raw(m)
        moves.add(san)
        lastMove=m
        return true
    }

    /** Alpha-beta material search. Search always restores the live game state. */
    fun bestMove(depth:Int=2):ChessMove? {
        val candidates=allLegalMoves()
        if(candidates.isEmpty()) return null
        val searchDepth=depth.coerceIn(1,3)
        var bestScore=Int.MIN_VALUE
        val best=mutableListOf<ChessMove>()
        for(move in candidates) {
            val state=snap()
            raw(move)
            val score=-search(searchDepth-1,-1000000,1000000)
            restore(state)
            if(score>bestScore) { bestScore=score; best.clear(); best.add(move) }
            else if(score==bestScore) best.add(move)
        }
        return best.random()
    }

    private fun search(depth:Int,alphaStart:Int,beta:Int):Int {
        if(depth<=0) return evaluate()
        val movesNow=allLegalMoves()
        if(movesNow.isEmpty()) return if(check(whiteToMove)) -100000 else 0
        var alpha=alphaStart
        var best=Int.MIN_VALUE
        for(move in movesNow) {
            val state=snap()
            raw(move)
            val score=-search(depth-1,-beta,-alpha)
            restore(state)
            if(score>best) best=score
            if(score>alpha) alpha=score
            if(alpha>=beta) break
        }
        return best
    }

    private fun evaluate():Int {
        var score=0
        for(i in b.indices) {
            val piece=b[i]
            if(piece=='.') continue
            val value=when(piece.uppercaseChar()) {
                'P' -> 100; 'N' -> 320; 'B' -> 335; 'R' -> 500; 'Q' -> 900; else -> 0
            }
            val row=i/8
            val col=i%8
            val centerBonus=14-(kotlin.math.abs(3-row)+kotlin.math.abs(3-col))*3
            val positional=if(piece.uppercaseChar()=='P') (if(piece.isUpperCase()) 6-row else row-1)*5 else centerBonus
            score += if(piece.isUpperCase()) value+positional else -(value+positional)
        }
        return if(whiteToMove) score else -score
    }
    fun undo():Boolean{if(past.isEmpty())return false;future.add(snap());restore(past.removeAt(past.lastIndex));return true}
    fun redo():Boolean{if(future.isEmpty())return false;past.add(snap());restore(future.removeAt(future.lastIndex));return true}
    private fun raw(m:ChessMove){val p=b[m.from];val target=b[m.to];if(p.uppercaseChar()=='K'){if(p.isUpperCase()){wk=false;wq=false}else{bk=false;bq=false};if(m.castle){when(m.to){62->{b[61]=b[63];b[63]='.'};58->{b[59]=b[56];b[56]='.'};6->{b[5]=b[7];b[7]='.'};2->{b[3]=b[0];b[0]='.'}}}}
        if(p.uppercaseChar()=='R'){if(m.from==56)wq=false;if(m.from==63)wk=false;if(m.from==0)bq=false;if(m.from==7)bk=false}
        if(target.uppercaseChar()=='R'){if(m.to==56)wq=false;if(m.to==63)wk=false;if(m.to==0)bq=false;if(m.to==7)bk=false}
        if(m.enPassant)b[if(p.isUpperCase())m.to+8 else m.to-8]='.'
        b[m.to]=if(p.uppercaseChar()=='P'&&(m.to/8==0||m.to/8==7)){if(p.isUpperCase())m.promotion else m.promotion.lowercaseChar()}else p;b[m.from]='.'
        ep=if(p.uppercaseChar()=='P'&&kotlin.math.abs(m.to-m.from)==16)(m.from+m.to)/2 else -1;half=if(p.uppercaseChar()=='P'||target!='.')0 else half+1;if(!whiteToMove)full++;whiteToMove=!whiteToMove}
    private fun pseudo(from:Int):List<ChessMove>{val p=b[from];val white=p.isUpperCase();val t=p.uppercaseChar();val r=from/8;val c=from%8;val out=mutableListOf<ChessMove>()
        fun add(rr:Int,cc:Int,extra:ChessMove?=null):Boolean{if(rr !in 0..7||cc !in 0..7)return false;val to=rr*8+cc;val q=b[to];if(q=='.')out.add(extra?:ChessMove(from,to))else if(q.isUpperCase()!=white && !isUncapturable(q))out.add(extra?:ChessMove(from,to));return q=='.'}
        if (activeMod?.allKings == true) { for(dr in -1..1)for(dc in -1..1)if(dr!=0||dc!=0)add(r+dr,c+dc);return out }
        val custom=activeMod?.pieces?.firstOrNull{it.symbol==t}
        if(custom!=null){
            val orth=listOf(-1 to 0,1 to 0,0 to -1,0 to 1);val diag=listOf(-1 to -1,-1 to 1,1 to -1,1 to 1)
            val knight=listOf(-2 to -1,-2 to 1,-1 to -2,-1 to 2,1 to -2,1 to 2,2 to -1,2 to 1)
            fun slide(ds:List<Pair<Int,Int>>){for((dr,dc) in ds){var rr=r+dr;var cc=c+dc;while(rr in 0..7&&cc in 0..7){if(!add(rr,cc))break;rr+=dr;cc+=dc}}}
            fun jump(ds:List<Pair<Int,Int>>){for((dr,dc) in ds)add(r+dr,c+dc)}
            when(custom.movement){
                "KING_STEP"->jump(orth+diag);"QUEEN_SLIDE"->slide(orth+diag);"ROOK_SLIDE"->slide(orth);"BISHOP_SLIDE"->slide(diag)
                "KNIGHT_JUMP"->jump(knight);"AMAZON"->{slide(orth+diag);jump(knight)};"ARCHBISHOP"->{slide(diag);jump(knight)};"CHANCELLOR"->{slide(orth);jump(knight)}
                "FERZ"->jump(diag);"WAZIR"->jump(orth);"ALFIL"->jump(listOf(-2 to -2,-2 to 2,2 to -2,2 to 2))
                "DABBABA"->jump(listOf(-2 to 0,2 to 0,0 to -2,0 to 2))
                "SUPER_KNIGHT"->jump(knight+listOf(-3 to -1,-3 to 1,3 to -1,3 to 1,-1 to -3,1 to -3,-1 to 3,1 to 3))
                else->jump(knight)
            };return out
        }
        when(t){'P'->{val d=if(white)-1 else 1;val start=if(white)6 else 1;if(r+d in 0..7&&b[(r+d)*8+c]=='.'){add(r+d,c);if(r==start&&b[(r+2*d)*8+c]=='.')add(r+2*d,c)};for(dc in listOf(-1,1)){val rr=r+d;val cc=c+dc;if(rr in 0..7&&cc in 0..7){val to=rr*8+cc;if(b[to]!='.'&&b[to].isUpperCase()!=white&&!isUncapturable(b[to]))add(rr,cc)else if(to==ep)out.add(ChessMove(from,to,enPassant=true))}}}
        'N'->for((dr,dc) in listOf(-2 to -1,-2 to 1,-1 to -2,-1 to 2,1 to -2,1 to 2,2 to -1,2 to 1))add(r+dr,c+dc)
        'K'->{for(dr in -1..1)for(dc in -1..1)if(dr!=0||dc!=0)add(r+dr,c+dc);if(white&&from==60&&!check(true)){if(wk&&b[63]=='R'&&b[61]=='.'&&b[62]=='.'&&!attacked(61,false)&&!attacked(62,false))out.add(ChessMove(from,62,castle=true));if(wq&&b[56]=='R'&&b[59]=='.'&&b[58]=='.'&&b[57]=='.'&&!attacked(59,false)&&!attacked(58,false))out.add(ChessMove(from,58,castle=true))};if(!white&&from==4&&!check(false)){if(bk&&b[7]=='r'&&b[5]=='.'&&b[6]=='.'&&!attacked(5,true)&&!attacked(6,true))out.add(ChessMove(from,6,castle=true));if(bq&&b[0]=='r'&&b[3]=='.'&&b[2]=='.'&&b[1]=='.'&&!attacked(3,true)&&!attacked(2,true))out.add(ChessMove(from,2,castle=true))}}
        else->{val dirs=when(t){'B'->listOf(-1 to -1,-1 to 1,1 to -1,1 to 1);'R'->listOf(-1 to 0,1 to 0,0 to -1,0 to 1);else->listOf(-1 to -1,-1 to 1,1 to -1,1 to 1,-1 to 0,1 to 0,0 to -1,0 to 1)};for((dr,dc) in dirs){var rr=r+dr;var cc=c+dc;while(rr in 0..7&&cc in 0..7){val empty=add(rr,cc);if(!empty)break;rr+=dr;cc+=dc}}}}
        return out}
    private fun king(white:Boolean)=b.indexOf(if(white)'K' else 'k')
    private fun check(white:Boolean):Boolean{val k=king(white);return k<0||attacked(k,!white)}
    private fun attacked(sq:Int,byWhite:Boolean):Boolean{val r=sq/8;val c=sq%8;for(i in b.indices){val p=b[i];if(p=='.'||p.isUpperCase()!=byWhite)continue;val custom=activeMod?.pieces?.firstOrNull{it.symbol==p.uppercaseChar()};if(custom!=null){if(pseudo(i).any{it.to==sq})return true;continue};val rr=i/8;val cc=i%8;val dr=r-rr;val dc=c-cc;when(p.uppercaseChar()){
        'P'->if(dr==(if(byWhite)-1 else 1)&&kotlin.math.abs(dc)==1)return true
        'N'->if((kotlin.math.abs(dr)==2&&kotlin.math.abs(dc)==1)||(kotlin.math.abs(dr)==1&&kotlin.math.abs(dc)==2))return true
        'K'->if(kotlin.math.max(kotlin.math.abs(dr),kotlin.math.abs(dc))==1)return true
        else->{val diagonal=kotlin.math.abs(dr)==kotlin.math.abs(dc);val straight=dr==0||dc==0;if((p.uppercaseChar()=='B'&&!diagonal)||(p.uppercaseChar()=='R'&&!straight)||(!diagonal&&!straight))continue;val sr=dr.compareTo(0);val sc=dc.compareTo(0);var x=rr+sr;var y=cc+sc;var clear=true;while(x!=r||y!=c){if(b[x*8+y]!='.'){clear=false;break};x+=sr;y+=sc};if(clear)return true}}};return false}
    fun isCheck()=if (activeMod?.let { it.allKings || it.noCheck } == true) false else check(whiteToMove)
    fun isCheckmate()=isCheck()&&allLegalMoves().isEmpty()
    fun isStalemate()=activeMod?.let { it.allKings || it.noCheck } != true && !isCheck()&&allLegalMoves().isEmpty()
    fun status()=when{isCheckmate()->"Checkmate — ${if(whiteToMove)"White" else "Black"} is mated";isStalemate()->"Draw — stalemate";isCheck()->"${if(whiteToMove)"White" else "Black"} to move · Check";else->"${if(whiteToMove)"White" else "Black"} to move"}
    fun fen():String{val rows=(0..7).joinToString("/"){r->var e=0;buildString{for(c in 0..7){val p=b[r*8+c];if(p=='.')e++ else{if(e>0){append(e);e=0};append(p)}};if(e>0)append(e)}};val castle=buildString{if(wk)append('K');if(wq)append('Q');if(bk)append('k');if(bq)append('q')};return "$rows ${if(whiteToMove)"w" else "b"} ${castle.ifEmpty{"-"}} ${if(ep<0)"-" else squareName(ep)} $half $full"}
    fun loadFen(fen: String): Boolean {
        return try {
            val fields = fen.trim().split(Regex("\\s+"))
            require(fields.size == 4 || fields.size == 6)
            val rows = fields[0].split('/')
            require(rows.size == 8)
            val next = CharArray(64) { '.' }
            for (r in 0..7) {
                var c = 0
                for (ch in rows[r]) {
                    if (ch in '1'..'8') {
                        c += ch.digitToInt()
                    } else {
                        require((ch in "KQRBNPkqrbnp" || activeMod?.pieces?.any { it.symbol == ch.uppercaseChar() } == true) && c < 8)
                        next[r * 8 + c] = ch
                        c++
                    }
                }
                require(c == 8)
            }
            require(next.count { it == 'K' } == 1 && next.count { it == 'k' } == 1)
            require(fields[1] == "w" || fields[1] == "b")
            val rights = fields[2]
            require(rights == "-" || (rights.all { it in "KQkq" } && rights.toSet().size == rights.length))
            val nextEp = if (fields[3] == "-") -1 else {
                require(fields[3].length == 2 && fields[3][0] in 'a'..'h' && fields[3][1] in '1'..'8')
                require(fields[3][1] == if (fields[1] == "w") '6' else '3')
                (8 - fields[3][1].digitToInt()) * 8 + (fields[3][0] - 'a')
            }
            val nextHalf = if (fields.size == 6) fields[4].toInt() else 0
            val nextFull = if (fields.size == 6) fields[5].toInt() else 1
            require(nextHalf >= 0 && nextFull >= 1)
            if (nextEp >= 0) {
                require(next[nextEp] == '.')
                val justMovedPawn = if (fields[1] == "w") nextEp + 8 else nextEp - 8
                require(justMovedPawn in 0..63 && next[justMovedPawn] == if (fields[1] == "w") 'p' else 'P')
            }

            // Commit parsed data only after every field has passed validation.
            b = next
            whiteToMove = fields[1] == "w"
            wk = 'K' in rights
            wq = 'Q' in rights
            bk = 'k' in rights
            bq = 'q' in rights
            ep = nextEp
            half = nextHalf
            full = nextFull
            past.clear()
            future.clear()
            moves.clear()
            lastMove = null
            true
        } catch (_: Exception) {
            false
        }
    }
    fun pgn()=moves.mapIndexed{i,m->if(i%2==0)"${i/2+1}. $m" else m}.joinToString(" ")
}
