package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.DifferentSquareRule;
import software.ulpgc.chess.architecture.domain.rules.MovingPieceExistsRule;
import software.ulpgc.chess.architecture.domain.rules.OpponentCaptureRule;
import software.ulpgc.chess.architecture.domain.rules.PieceMovementRule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.Observer;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.domain.rules.KingSafetyRule;
import software.ulpgc.chess.architecture.domain.rules.PromotionRule;

import java.util.List;

public class MoveValidator implements Observer {

    public boolean isLegal(Position position, Move move) {
        return rulesFor(position).stream().allMatch(r -> r.isLegal(move));
    }

    @Override
    public void check(Position position, Move move) throws MoveException {
        if (isLegal(position, move)) return;
        throw new MoveException("Illegal move: " + move.from().value() + "-" + move.to().value());
    }

    private List<Rule> rulesFor(Position position) {
        return List.of(
                new DifferentSquareRule(),
                new MovingPieceExistsRule(position),
                new OpponentCaptureRule(position),
                new PieceMovementRule(position),
                new PromotionRule(position),
                new KingSafetyRule(position)
        );
    }
}