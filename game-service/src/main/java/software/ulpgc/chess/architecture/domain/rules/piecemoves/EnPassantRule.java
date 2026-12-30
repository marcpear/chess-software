package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

public class EnPassantRule implements Rule {
    private final Position position;

    public EnPassantRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isMovingPawn(move) && isBesideThePassedPawn(move) && goesToThePassedSquare(move);
    }

    private boolean isMovingPawn(Move move) {
        return position.board().pieceAt(move.from()).filter(Piece::isPawn).isPresent();
    }

    private boolean isBesideThePassedPawn(Move move) {
        int rank = position.state().side() == Color.White ? 4 : 3;
        return move.from().rankIndex() == rank && move.fileDifference() == 1;
    }

    private boolean goesToThePassedSquare(Move move) {
        return position.state().enPassant().filter(move.to()::equals).isPresent();
    }
}