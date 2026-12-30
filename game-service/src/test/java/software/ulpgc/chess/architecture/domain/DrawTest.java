package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Situation;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.architecture.model.board.Piece.*;

class DrawTest {
    private static final String KNIGHTS_GO_AND_RETURN = "g1f3 g8f6 f3g1 f6g8 ";

    @Test
    void the_third_time_that_a_position_appears_is_a_draw() {
        assertEquals(Situation.NORMAL, situationAfter(KNIGHTS_GO_AND_RETURN));
        assertEquals(Situation.REPETITION, situationAfter(KNIGHTS_GO_AND_RETURN.repeat(2)));
    }

    @Test
    void a_double_advance_that_nobody_can_capture_does_not_make_the_position_different() {
        assertEquals(Situation.REPETITION, situationAfter("e2e4 e7e5 " + KNIGHTS_GO_AND_RETURN.repeat(2)));
    }

    @Test
    void losing_the_right_to_castle_makes_the_position_different() {
        String kingsGoAndReturn = "e1e2 e8e7 e2e1 e7e8 ";

        assertEquals(Situation.NORMAL, situationAfter("e2e4 e7e5 " + kingsGoAndReturn.repeat(2)));
        assertEquals(Situation.REPETITION, situationAfter("e2e4 e7e5 " + kingsGoAndReturn.repeat(3)));
    }

    @Test
    void fifty_moves_of_each_player_without_captures_or_pawn_moves_are_a_draw() {
        Game game = new Game().add(move("e2e4"));
        for (int i = 0; i < 99; i++) game.add(move(KNIGHTS_GO_AND_RETURN.split(" ")[i % 4]));
        assertFalse(DrawDetector.hasFiftyMovesWithoutProgress(game));

        game.add(move("f6g8"));

        assertTrue(DrawDetector.hasFiftyMovesWithoutProgress(game));
    }

    @Test
    void kings_with_at_most_one_minor_piece_cannot_win() {
        assertTrue(isInsufficient(Map.of()));
        assertTrue(isInsufficient(Map.of("c1", WhiteBishop)));
        assertTrue(isInsufficient(Map.of("g8", BlackKnight)));
        assertTrue(isInsufficient(Map.of("c1", WhiteBishop, "f8", BlackBishop)));
    }

    @Test
    void any_other_material_can_still_win() {
        assertFalse(isInsufficient(Map.of("a2", WhitePawn)));
        assertFalse(isInsufficient(Map.of("a1", WhiteRook)));
        assertFalse(isInsufficient(Map.of("c1", WhiteBishop, "c8", BlackBishop)));
        assertFalse(isInsufficient(Map.of("c1", WhiteBishop, "b1", WhiteKnight)));
    }

    private static Situation situationAfter(String moves) {
        Game game = new Game().add(new MoveValidator());
        for (String move : moves.trim().split(" ")) game.add(move(move));
        return new Referee().situationOf(game);
    }

    private static boolean isInsufficient(Map<String, Piece> pieces) {
        Map<Square, Piece> board = new HashMap<>(Map.of(Square.at("e1"), WhiteKing, Square.at("e8"), BlackKing));
        pieces.forEach((square, piece) -> board.put(Square.at(square), piece));
        return DrawDetector.hasInsufficientMaterial(new Board(board));
    }

    private static Move move(String value) {
        return Move.of(value.substring(0, 2), value.substring(2), null);
    }
}