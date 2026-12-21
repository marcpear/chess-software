package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.architecture.model.board.Piece.*;

class MoveValidatorTest {

    @Test
    void rook_can_capture_an_enemy_piece_with_a_clear_path() {
        Position position = position(Color.White, Map.of("a1", WhiteRook, "a5", BlackPawn));

        assertTrue(isLegal(position, "a1", "a5"));
    }

    @Test
    void bishop_can_capture_an_enemy_piece_with_a_clear_path() {
        Position position = position(Color.White, Map.of("c1", WhiteBishop, "g5", BlackKnight));

        assertTrue(isLegal(position, "c1", "g5"));
    }

    @Test
    void queen_can_capture_an_enemy_piece_with_a_clear_path() {
        Position position = position(Color.White, Map.of("d1", WhiteQueen, "d8", BlackRook));

        assertTrue(isLegal(position, "d1", "d8"));
    }

    @Test
    void rook_cannot_jump_over_a_piece() {
        Position position = position(Color.White, Map.of("a1", WhiteRook, "a3", BlackPawn));

        assertFalse(isLegal(position, "a1", "a5"));
    }

    @Test
    void pawn_captures_one_square_diagonally_forward() {
        Position position = position(Color.White, Map.of("e4", WhitePawn, "d5", BlackPawn));

        assertTrue(isLegal(position, "e4", "d5"));
    }

    @Test
    void pawn_cannot_capture_straight_forward() {
        Position position = position(Color.White, Map.of("e4", WhitePawn, "e5", BlackPawn));

        assertFalse(isLegal(position, "e4", "e5"));
    }


    @Test
    void white_pawn_cannot_move_backwards() {
        Position position = position(Color.White, Map.of("e3", WhitePawn));

        assertFalse(isLegal(position, "e3", "e2"));
    }

    @Test
    void black_pawn_cannot_move_backwards() {
        Position position = position(Color.Black, Map.of("e6", BlackPawn));

        assertFalse(isLegal(position, "e6", "e7"));
    }


    private static Position position(Color side, Map<String, Piece> pieces) {
        Map<Square, Piece> board = new HashMap<>();
        pieces.forEach((square, piece) -> board.put(Square.at(square), piece));
        return new Position(new Board(board), new State(side, Set.of()));
    }

    private static boolean isLegal(Position position, String from, String to) {
        return new MoveValidator().isLegal(position, new Move(Square.at(from), Square.at(to)));
    }
}