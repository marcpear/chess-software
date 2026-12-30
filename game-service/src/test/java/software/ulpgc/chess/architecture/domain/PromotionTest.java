package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromotionTest {

    @Test
    void a_pawn_becomes_the_piece_chosen_by_the_player() {
        assertEquals(Optional.of(Piece.WhiteKnight), pieceOnB8AfterPromotingTo("n"));
        assertEquals(Optional.of(Piece.WhiteRook), pieceOnB8AfterPromotingTo("r"));
    }

    @Test
    void a_pawn_becomes_a_queen_when_nothing_is_chosen() {
        assertEquals(Optional.of(Piece.WhiteQueen), pieceOnB8AfterPromotingTo(null));
    }

    @Test
    void a_pawn_cannot_become_a_king_or_stay_a_pawn() {
        assertThrows(IllegalArgumentException.class, () -> Move.of("a7", "b8", "k"));
        assertThrows(IllegalArgumentException.class, () -> Move.of("a7", "b8", "p"));
    }

    @Test
    void a_move_that_is_not_a_promotion_cannot_choose_a_piece() {
        Game game = new Game().add(new MoveValidator());

        assertThrows(MoveException.class, () -> game.add(Move.of("e2", "e4", "q")));
    }

    private static Optional<Piece> pieceOnB8AfterPromotingTo(String promotion) {
        Game game = new Game().add(new MoveValidator())
                .add(Move.of("a2", "a4", null)).add(Move.of("b7", "b5", null))
                .add(Move.of("a4", "b5", null)).add(Move.of("h7", "h6", null))
                .add(Move.of("b5", "b6", null)).add(Move.of("h6", "h5", null))
                .add(Move.of("b6", "a7", null)).add(Move.of("h5", "h4", null))
                .add(Move.of("a7", "b8", promotion));
        return game.position().board().pieceAt(Square.at("b8"));
    }
}