package software.ulpgc.chess.infrastructure.adapters.http;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class BoardFen {

    static String of(Board board) {
        List<String> ranks = new ArrayList<>();
        for (int rank = 7; rank >= 0; rank--) ranks.add(rankOf(board, rank));
        return String.join("/", ranks);
    }

    private static String rankOf(Board board, int rank) {
        StringBuilder result = new StringBuilder();
        int empty = 0;
        for (int file = 0; file < 8; file++) {
            Optional<Piece> piece = board.pieceAt(Square.at(file, rank));
            if (piece.isEmpty()) {
                empty++;
                continue;
            }
            if (empty > 0) result.append(empty);
            empty = 0;
            result.append(piece.get().symbol());
        }
        if (empty > 0) result.append(empty);
        return result.toString();
    }
}