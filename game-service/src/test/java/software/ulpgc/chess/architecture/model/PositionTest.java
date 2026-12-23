package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.architecture.model.board.Piece.*;

class PositionTest {

    @Test
    void castling_king_side_also_moves_the_rook() {
        Board board = whiteToMove(Map.of(Square.at("e1"), WhiteKing, Square.at("h1"), WhiteRook))
                .next(move("e1", "g1")).board();

        assertEquals(Map.of(Square.at("g1"), WhiteKing, Square.at("f1"), WhiteRook), board.pieces());
    }

    @Test
    void castling_queen_side_also_moves_the_rook() {
        Board board = whiteToMove(Map.of(Square.at("e1"), WhiteKing, Square.at("a1"), WhiteRook))
                .next(move("e1", "c1")).board();

        assertEquals(Map.of(Square.at("c1"), WhiteKing, Square.at("d1"), WhiteRook), board.pieces());
    }

    @Test
    void moving_a_rook_loses_the_right_to_castle_on_that_side_only() {
        Position position = Position.starting().next(move("h1", "h3"));

        assertFalse(position.state().castlingRights().contains(CastlingRight.WHITE_KING_SIDE));
        assertTrue(position.state().castlingRights().contains(CastlingRight.WHITE_QUEEN_SIDE));
    }

    @Test
    void moving_the_king_loses_both_rights_to_castle() {
        Position position = Position.starting().next(move("e1", "e2"));

        assertEquals(Set.of(CastlingRight.BLACK_KING_SIDE, CastlingRight.BLACK_QUEEN_SIDE),
                position.state().castlingRights());
    }

    @Test
    void a_pawn_that_reaches_the_last_rank_becomes_a_queen() {
        Board board = whiteToMove(Map.of(Square.at("a7"), WhitePawn)).next(move("a7", "a8")).board();

        assertEquals(Optional.of(WhiteQueen), board.pieceAt(Square.at("a8")));
    }

    private static Position whiteToMove(Map<Square, Piece> pieces) {
        return new Position(new Board(pieces), new State(Color.White, CastlingRight.all()));
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }
}