package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class PromotionRule implements Rule {
    private final Position position;

    public PromotionRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return move.promotion().isEmpty() || position.isPromotion(move);
    }
}