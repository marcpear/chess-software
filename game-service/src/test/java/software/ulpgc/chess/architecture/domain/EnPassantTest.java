package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnPassantTest {

    @Test
    void a_pawn_captures_the_enemy_pawn_that_has_just_passed_beside_it() {
        Board board = gameAfter("e2e4", "a7a6", "e4e5", "d7d5", "e5d6").position().board();

        assertEquals(Optional.of(Piece.WhitePawn), board.pieceAt(Square.at("d6")));
        assertEquals(Optional.empty(), board.pieceAt(Square.at("d5")));
        assertEquals(Optional.empty(), board.pieceAt(Square.at("e5")));
    }

    @Test
    void black_can_also_capture_en_passant() {
        Board board = gameAfter("a2a3", "d7d5", "a3a4", "d5d4", "e2e4", "d4e3").position().board();

        assertEquals(Optional.of(Piece.BlackPawn), board.pieceAt(Square.at("e3")));
        assertEquals(Optional.empty(), board.pieceAt(Square.at("e4")));
    }

    @Test
    void the_chance_is_lost_after_one_move() {
        Game game = gameAfter("e2e4", "a7a6", "e4e5", "d7d5", "a2a3", "a6a5");

        assertThrows(MoveException.class, () -> game.add(move("e5d6")));
    }

    @Test
    void a_pawn_that_advanced_one_square_at_a_time_cannot_be_captured_en_passant() {
        Game game = gameAfter("e2e4", "d7d6", "e4e5", "a7a6", "a2a3", "d6d5");

        assertThrows(MoveException.class, () -> game.add(move("e5d6")));
    }

    @Test
    void only_pawns_capture_en_passant() {
        Board board = gameAfter("e2e4", "a7a6", "f1b5", "a6a5", "a2a3", "c7c5", "b5c6").position().board();

        assertEquals(Optional.of(Piece.BlackPawn), board.pieceAt(Square.at("c5")));
    }

    private static Game gameAfter(String... moves) {
        Game game = new Game().add(new MoveValidator());
        for (String move : moves) game.add(move(move));
        return game;
    }

    private static Move move(String value) {
        return new Move(Square.at(value.substring(0, 2)), Square.at(value.substring(2)));
    }
}