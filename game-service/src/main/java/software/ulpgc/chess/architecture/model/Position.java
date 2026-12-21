package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

public record Position(Board board, State state) {
    public static Position starting() {
        return new Position(Board.starting(), State.starting());
    }

    public Position next(Move move) {
        return new Position(
                board.next(move.from(), move.to()),
                new State(state.side().opposite(), state.castlingRights())
        );
    }
    public boolean canCastleKingSide() {
        CastlingRight right = state.side() == Color.White
                ? CastlingRight.WHITE_KING_SIDE
                : CastlingRight.BLACK_KING_SIDE;
        return state.castlingRights().contains(right);
    }

    public boolean canCastleQueenside() {
        CastlingRight right = state.side() == Color.White
                ? CastlingRight.WHITE_QUEEN_SIDE
                : CastlingRight.BLACK_QUEEN_SIDE;
        return state.castlingRights().contains(right);
    }

    public boolean isInCheck() {
        return false;
    }

    public boolean isSquareAttacked(Square crossedSquare) {
        return false;
    }
}
