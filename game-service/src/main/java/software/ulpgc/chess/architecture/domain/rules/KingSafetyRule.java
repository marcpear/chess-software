package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class KingSafetyRule implements Rule {
    private final Position position;

    public KingSafetyRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return !CheckDetector.isInCheck(position.next(move).board(), position.state().side());
    }
}