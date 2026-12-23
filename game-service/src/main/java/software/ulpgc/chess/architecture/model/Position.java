package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Set;
import java.util.stream.Collectors;

public record Position(Board board, State state) {
    public static Position starting() {
        return new Position(Board.starting(), State.starting());
    }

    public Position next(Move move) {
        return new Position(boardAfter(move), new State(state.side().opposite(), castlingRightsAfter(move)));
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

    private Board boardAfter(Move move) {
        Board next = board.next(move.from(), move.to());
        if (isCastling(move)) return withRookCastled(next, move);
        if (isPromotion(move)) return next.with(move.to(), Piece.of(state.side(), 'q'));
        return next;
    }

    private boolean isCastling(Move move) {
        return board.pieceAt(move.from()).filter(Piece::isKing).isPresent() && move.fileDifference() == 2;
    }

    private boolean isPromotion(Move move) {
        return board.pieceAt(move.from()).filter(Piece::isPawn).isPresent() && move.to().isLastRank();
    }

    private static Board withRookCastled(Board board, Move move) {
        boolean isKingSide = move.to().fileIndex() > move.from().fileIndex();
        int rank = move.from().rankIndex();
        return board.next(Square.at(isKingSide ? 7 : 0, rank), Square.at(isKingSide ? 5 : 3, rank));
    }

    private Set<CastlingRight> castlingRightsAfter(Move move) {
        return state.castlingRights().stream()
                .filter(right -> !right.isLostWith(move))
                .collect(Collectors.toUnmodifiableSet());
    }
}