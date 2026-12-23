package software.ulpgc.chess.architecture.model.board;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SquareTest {

    @Test
    void a_valid_text_is_converted_into_a_square() {
        assertEquals(Square.at(File.E, Rank.Four), Square.at("e4"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "e", "e9", "z1", "e44"})
    void an_invalid_text_is_rejected(String value) {
        assertThrows(IllegalArgumentException.class, () -> Square.at(value));
    }
}