package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.PieceMovementRule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Set;

public class CheckDetector {

    public static boolean isInCheck(Board board, Color side) {
        return board.find(kingOf(side))
                .map(square -> isAttacked(board, square, side))
                .orElse(false);
    }

    public static boolean isAttacked(Board board, Square square, Color side) {
        Board withKingThere = board.with(square, kingOf(side));
        Rule enemyMoves = new PieceMovementRule(
                new Position(withKingThere, new State(side.opposite(), Set.of())));
        return withKingThere.pieces().entrySet().stream()
                .filter(entry -> entry.getValue().color() != side)
                .map(Map.Entry::getKey)
                .anyMatch(from -> enemyMoves.isLegal(new Move(from, square)));
    }

    private static Piece kingOf(Color side) {
        return Piece.of(side, 'k');
    }
}