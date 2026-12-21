package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void after_e2_e4_the_white_pawn_is_on_e4_and_black_moves() {
        Game game = new Game().add(new Move(Square.at("e2"), Square.at("e4")));

        Position position = game.position();

        assertEquals(Optional.of(Piece.WhitePawn), position.board().pieceAt(Square.at("e4")));
        assertTrue(position.board().pieceAt(Square.at("e2")).isEmpty());
        assertEquals(Color.Black, position.state().side());
    }
}