package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Set;

public enum CastlingRight {
    WHITE_KING_SIDE("e1", "h1"), WHITE_QUEEN_SIDE("e1", "a1"),
    BLACK_KING_SIDE("e8", "h8"), BLACK_QUEEN_SIDE("e8", "a8");

    private final Set<Square> squares;

    CastlingRight(String king, String rook) {
        this.squares = Set.of(Square.at(king), Square.at(rook));
    }

    public static Set<CastlingRight> all() {
        return Set.of(values());
    }

    boolean isLostWith(Move move) {
        return squares.contains(move.from()) || squares.contains(move.to());
    }
}