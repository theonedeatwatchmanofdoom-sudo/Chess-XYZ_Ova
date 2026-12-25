package com.chessxyzova

import org.junit.Assert.*
import org.junit.Test

class ChessGameTest {
    @Test fun openingHasTwentyLegalMoves() {
        val game=ChessGame()
        assertEquals(20,game.allLegalMoves().size)
    }
    @Test fun undoAndRedoRestorePosition() {
        val game=ChessGame()
        val before=game.fen()
        val e4=game.allLegalMoves().first { it.from==52 && it.to==36 }
        assertTrue(game.play(e4))
        assertNotEquals(before,game.fen())
        assertTrue(game.undo())
        assertEquals(before,game.fen())
        assertTrue(game.redo())
        assertNotEquals(before,game.fen())
    }
    @Test fun fenRoundTrips() {
        val game=ChessGame()
        val fen=game.fen()
        val other=ChessGame()
        assertTrue(other.loadFen(fen))
        assertEquals(fen,other.fen())
    }
    @Test fun bothCastlingSidesAreGeneratedWhenClear() {
        val game=ChessGame()
        assertTrue(game.loadFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"))
        val moves=game.legalMoves(60).map { it.to }
        assertTrue(62 in moves)
        assertTrue(58 in moves)
    }
    @Test fun enPassantCaptureIsGenerated() {
        val game=ChessGame()
        assertTrue(game.loadFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1"))
        val capture=game.legalMoves(28).firstOrNull { it.to==19 }
        assertNotNull(capture)
        assertTrue(capture!!.enPassant)
        assertTrue(game.play(capture))
        assertEquals('.',game.pieceAt(27))
        assertEquals('P',game.pieceAt(19))
    }
    @Test fun pawnCanPromoteToQueen() {
        val game=ChessGame()
        assertTrue(game.loadFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1"))
        val move=game.legalMoves(8).first { it.to==0 }
        assertTrue(game.play(move))
        assertEquals('Q',game.pieceAt(0))
    }
    @Test fun checkmateIsDetected() {
        val game=ChessGame()
        assertTrue(game.loadFen("7k/6Q1/6K1/8/8/8/8/8 b - - 0 1"))
        assertTrue(game.isCheckmate())
    }
    @Test fun invalidFenIsRejected() {
        val game=ChessGame()
        assertFalse(game.loadFen("not a fen"))
    }
}
