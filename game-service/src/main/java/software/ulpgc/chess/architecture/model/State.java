package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;
import java.util.Set;

public record State(Color side, Set<CastlingRight> castlingRights, Optional<Square> enPassant) {

    public State(Color side, Set<CastlingRight> castlingRights) {
        this(side, castlingRights, Optional.empty());
    }

    public static State starting() {
        return new State(Color.White, CastlingRight.all());
    }
}