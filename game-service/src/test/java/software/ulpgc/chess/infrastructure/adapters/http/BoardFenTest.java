package software.ulpgc.chess.infrastructure.adapters.http;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardFenTest {

    @Test
    void the_starting_board_is_written_from_rank_8_to_rank_1() {
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR", BoardFen.of(Board.starting()));
    }

    @Test
    void consecutive_empty_squares_are_written_as_a_number() {
        Board board = Board.starting().next(Square.at("e2"), Square.at("e4"));

        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR", BoardFen.of(board));
    }
}