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
    @Test fun castlingIsNotAllowedWhenRookIsMissing() {
        val game=ChessGame()
        assertTrue(game.loadFen("4k3/8/8/8/8/8/8/4K3 w KQ - 0 1"))
        val moves=game.legalMoves(60).map { it.to }
        assertFalse(62 in moves)
        assertFalse(58 in moves)
    }
    @Test fun invalidFenDoesNotReplaceCurrentPosition() {
        val game=ChessGame()
        val before=game.fen()
        assertFalse(game.loadFen("4k3/8/8/8/8/8/8/4K3 w KQ - 0 1 extra"))
        assertEquals(before,game.fen())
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
    @Test fun pawnOffersAllFourPromotionChoices() {
        val game=ChessGame()
        assertTrue(game.loadFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1"))
        val promotions=game.legalMoves(8).filter { it.to==0 }.map { it.promotion }.toSet()
        assertEquals(setOf('Q','R','B','N'),promotions)
    }
    @Test fun underpromotionToKnightIsApplied() {
        val game=ChessGame()
        assertTrue(game.loadFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1"))
        val move=game.legalMoves(8).first { it.to==0 && it.promotion=='N' }
        assertTrue(game.play(move))
        assertEquals('N',game.pieceAt(0))
        assertTrue(game.undo())
        assertEquals('P',game.pieceAt(8))
    }
    @Test fun botSearchReturnsLegalMoveWithoutChangingPosition() {
        val game=ChessGame()
        val before=game.fen()
        val move=game.bestMove(2)
        assertNotNull(move)
        assertTrue(move in game.legalMoves(move!!.from))
        assertEquals(before,game.fen())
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
    @Test fun customKnightPieceUsesItsOwnMovement() {
        val game=ChessGame()
        val mod=ChessMod("test","Test","", "4k3/8/8/8/8/8/8/A3K3 w - - 0 1",
            pieces=listOf(ModPiece("Rider",'A',"✦","KNIGHT_JUMP")))
        game.setMod(mod)
        assertTrue(game.loadFen(mod.startingFen))
        val destinations=game.legalMoves(56).map { it.to }.toSet()
        assertTrue(41 in destinations)
        assertTrue(50 in destinations)
        assertFalse(48 in destinations)
    }
    @Test fun uncapturableCustomPieceCannotBeTaken() {
        val game=ChessGame()
        val mod=ChessMod("test","Test","", "r3k3/8/8/8/8/8/A7/4K3 b - - 0 1",
            pieces=listOf(ModPiece("Immortal",'A',"✦","KNIGHT_JUMP",true)))
        game.setMod(mod)
        assertTrue(game.loadFen(mod.startingFen))
        assertFalse(game.legalMoves(0).any { it.to==48 })
    }
    @Test fun allKingsModeMakesPawnsMoveLikeKings() {
        val game=ChessGame()
        val mod=ChessMod("all","All Kings","","4k3/8/8/8/8/8/4P3/4K3 w - - 0 1",allKings=true)
        game.setMod(mod)
        assertTrue(game.loadFen(mod.startingFen))
        val destinations=game.legalMoves(52).map { it.to }.toSet()
        assertTrue(51 in destinations)
        assertTrue(43 in destinations)
    }

    @Test fun pawnCannotCaptureUncapturableCustomPiece() {
        val game=ChessGame()
        val mod=ChessMod("immune","Immune piece","", "4k3/8/8/1a6/P7/8/8/4K3 w - - 0 1",
            pieces=listOf(ModPiece("Immortal",'A',"✦","KNIGHT_JUMP",true)))
        game.setMod(mod)
        assertTrue(game.loadFen(mod.startingFen))
        assertFalse(game.legalMoves(32).any { it.to==25 })
    }

    @Test fun invalidFenCountersAreRejectedWithoutChangingPosition() {
        val game=ChessGame()
        val before=game.fen()
        assertFalse(game.loadFen("4k3/8/8/8/8/8/8/4K3 w - - nope 1"))
        assertEquals(before,game.fen())
    }
}
