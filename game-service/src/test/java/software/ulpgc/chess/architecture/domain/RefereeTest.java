package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Situation;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.architecture.model.board.Piece.*;

class RefereeTest {

    @Test
    void the_starting_position_is_normal() {
        assertEquals(Situation.NORMAL, situationAfter());
    }

    @Test
    void an_attacked_king_that_can_be_saved_is_in_check() {
        assertEquals(Situation.CHECK, situationAfter("e2e4", "f7f6", "d1h5"));
    }

    @Test
    void an_attacked_king_that_cannot_be_saved_is_checkmated() {
        assertEquals(Situation.CHECKMATE, situationAfter("f2f3", "e7e5", "g2g4", "d8h4"));
    }

    @Test
    void a_player_without_legal_moves_and_not_in_check_is_stalemated() {
        Board board = new Board(Map.of(
                Square.at("a8"), BlackKing, Square.at("b6"), WhiteQueen, Square.at("h1"), WhiteKing));

        assertEquals(Situation.STALEMATE,
                new Referee().situationOf(new Position(board, new State(Color.Black, Set.of()))));
    }

    private static Situation situationAfter(String... moves) {
        Position position = Position.starting();
        for (String move : moves)
            position = position.next(new Move(Square.at(move.substring(0, 2)), Square.at(move.substring(2))));
        return new Referee().situationOf(position);
    }
}