package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public record Position(Board board, State state) {
    public static Position starting() {
        return new Position(Board.starting(), State.starting());
    }


    public Position next(Move move) {
        return new Position(boardAfter(move), new State(
                state.side().opposite(), castlingRightsAfter(move), passedSquareOf(move)));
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

    private Board boardAfter(Move move) {
        Board next = board.next(move.from(), move.to());
        if (isCastling(move)) return withRookCastled(next, move);
        if (isPromotion(move)) return next.with(move.to(), Piece.of(state.side(), promotionOf(move).symbol()));
        if (isEnPassant(move)) return next.without(Square.at(move.to().fileIndex(), move.from().rankIndex()));
        return next;
    }

    private boolean isCastling(Move move) {
        return board.pieceAt(move.from()).filter(Piece::isKing).isPresent() && move.fileDifference() == 2;
    }

    public boolean isPawnMoveOrCapture(Move move) {
        return isPawnMove(move) || board.pieceAt(move.to()).isPresent();
    }

    public boolean isPromotion(Move move) {
        return isPawnMove(move) && move.to().isLastRank();
    }

    private boolean isEnPassant(Move move) {
        return isPawnMove(move) && state.enPassant().filter(move.to()::equals).isPresent();
    }
    private static Promotion promotionOf(Move move) {
        return move.promotion().orElse(Promotion.QUEEN);
    }

    private boolean isPawnMove(Move move) {
        return board.pieceAt(move.from()).filter(Piece::isPawn).isPresent();
    }

    private Optional<Square> passedSquareOf(Move move) {
        if (!isPawnMove(move) || move.rankDifference() != 2) return Optional.empty();
        return Optional.of(move.from().towards(move.to())).filter(square -> hasEnemyPawnBeside(move.to()));
    }

    private boolean hasEnemyPawnBeside(Square square) {
        Piece enemyPawn = Piece.of(state.side().opposite(), 'p');
        return board.pieces().entrySet().stream()
                .filter(entry -> entry.getValue() == enemyPawn)
                .map(entry -> new Move(entry.getKey(), square))
                .anyMatch(move -> move.isHorizontal() && move.fileDifference() == 1);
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