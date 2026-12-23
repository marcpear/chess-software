package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.architecture.model.board.Piece.*;

class KingSafetyTest {

    @Test
    void the_king_cannot_move_to_an_attacked_square() {
        Position position = whiteToMove(Map.of("e1", WhiteKing, "d8", BlackRook));

        assertFalse(isLegal(position, "e1", "d1"));
        assertTrue(isLegal(position, "e1", "f1"));
    }

    @Test
    void a_pinned_piece_cannot_leave_its_king_in_check() {
        Position position = whiteToMove(Map.of("e1", WhiteKing, "e2", WhiteBishop, "e8", BlackRook));

        assertFalse(isLegal(position, "e2", "d3"));
    }

    @Test
    void when_in_check_only_moves_that_end_the_check_are_legal() {
        Position position = whiteToMove(Map.of("e1", WhiteKing, "a2", WhiteRook, "h2", WhitePawn, "e8", BlackRook));

        assertFalse(isLegal(position, "h2", "h3"));
        assertTrue(isLegal(position, "a2", "e2"));
    }

    @Test
    void the_king_can_castle_when_no_enemy_attacks_its_way() {
        assertTrue(isLegal(whiteToMove(Map.of("e1", WhiteKing, "h1", WhiteRook)), "e1", "g1"));
    }

    @Test
    void the_king_cannot_castle_out_of_through_or_into_check() {
        for (String attacker : new String[]{"e8", "f8", "g8"}) {
            Position position = whiteToMove(Map.of("e1", WhiteKing, "h1", WhiteRook, attacker, BlackRook));

            assertFalse(isLegal(position, "e1", "g1"), attacker);
        }
    }

    @Test
    void a_pawn_attacks_diagonally_and_not_forward() {
        Position position = whiteToMove(Map.of("e1", WhiteKing, "e3", BlackPawn));

        assertFalse(isLegal(position, "e1", "d2"));
        assertTrue(isLegal(position, "e1", "e2"));
    }

    private static Position whiteToMove(Map<String, Piece> pieces) {
        Map<Square, Piece> board = new HashMap<>();
        pieces.forEach((square, piece) -> board.put(Square.at(square), piece));
        return new Position(new Board(board), new State(Color.White, CastlingRight.all()));
    }

    private static boolean isLegal(Position position, String from, String to) {
        return new MoveValidator().isLegal(position, new Move(Square.at(from), Square.at(to)));
    }
}