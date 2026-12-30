package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

class GameTest {

    @Test
    void after_e2_e4_the_white_pawn_is_on_e4_and_black_moves() {
        Game game = new Game().add(move("e2", "e4"));

        Position position = game.position();

        assertEquals(Optional.of(Piece.WhitePawn), position.board().pieceAt(Square.at("e4")));
        assertTrue(position.board().pieceAt(Square.at("e2")).isEmpty());
        assertEquals(Color.Black, position.state().side());
    }

    @Test
    void an_illegal_move_is_rejected() {
        Game game = validatedGame();

        assertThrows(MoveException.class, () -> game.add(move("e2", "e5")));
    }

    @Test
    void a_rejected_move_does_not_change_the_game() {
        Game game = validatedGame();

        assertThrows(MoveException.class, () -> game.add(move("e2", "e5")));

        assertEquals(Optional.of(Piece.WhitePawn), game.position().board().pieceAt(Square.at("e2")));
        assertEquals(Color.White, game.position().state().side());
    }

    @Test
    void the_same_color_cannot_move_twice_in_a_row() {
        Game game = validatedGame().add(move("e2", "e4"));

        assertThrows(MoveException.class, () -> game.add(move("d2", "d4")));
    }

    @Test
    void a_legal_opening_is_accepted() {
        Game game = validatedGame()
                .add(move("e2", "e4"))
                .add(move("e7", "e5"))
                .add(move("g1", "f3"));

        assertEquals(Optional.of(Piece.WhiteKnight), game.position().board().pieceAt(Square.at("f3")));
        assertEquals(Color.Black, game.position().state().side());
    }

    @Test
    void a_game_can_be_walked_from_the_start_to_the_current_position() {
        Game game = validatedGame().add(move("e2", "e4")).add(move("e7", "e5"));

        List<Position> positions = new ArrayList<>();
        for (Position position : game) positions.add(position);

        assertEquals(3, positions.size());
        assertEquals(Position.starting(), positions.getFirst());
        assertEquals(game.position(), positions.getLast());
    }

    private static Game validatedGame() {
        return new Game().add(new MoveValidator());
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }
}