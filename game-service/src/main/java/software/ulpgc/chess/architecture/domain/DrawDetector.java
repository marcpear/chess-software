package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

public class DrawDetector {
    private static final int FIFTY_MOVES_OF_EACH_PLAYER = 100;

    public static boolean isRepeatedThreeTimes(Game game) {
        Position current = game.position();
        int times = 0;
        for (Position position : game) if (position.equals(current)) times++;
        return times >= 3;
    }

    public static boolean hasFiftyMovesWithoutProgress(Game game) {
        Position position = Position.starting();
        int quietMoves = 0;
        for (Move move : game.moves()) {
            quietMoves = position.isPawnMoveOrCapture(move) ? 0 : quietMoves + 1;
            position = position.next(move);
        }
        return quietMoves >= FIFTY_MOVES_OF_EACH_PLAYER;
    }

    public static boolean hasInsufficientMaterial(Board board) {
        Map<Square, Piece> pieces = board.piecesBesidesKings();
        if (pieces.size() <= 1) return pieces.values().stream().allMatch(DrawDetector::isMinor);
        return pieces.values().stream().allMatch(Piece::isBishop) && areOnTheSameColor(pieces);
    }

    private static boolean isMinor(Piece piece) {
        return piece.isKnight() || piece.isBishop();
    }

    private static boolean areOnTheSameColor(Map<Square, Piece> pieces) {
        return pieces.keySet().stream()
                .map(square -> (square.fileIndex() + square.rankIndex()) % 2)
                .distinct()
                .count() == 1;
    }
}