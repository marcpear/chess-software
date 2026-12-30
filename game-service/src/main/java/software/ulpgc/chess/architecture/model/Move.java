package software.ulpgc.chess.architecture.model;
import java.util.Optional;

import software.ulpgc.chess.architecture.model.board.Square;

public record Move(Square from, Square to, Optional<Promotion> promotion) {
    public Move(Square from, Square to) {
        this(from, to, Optional.empty());
    }

    public static Move of(String from, String to, String promotion) {
        return new Move(Square.at(from), Square.at(to), Optional.ofNullable(promotion).map(Promotion::of));
    }

    public String text() {
        return from.value() + to.value() + promotion.map(Promotion::symbol).map(String::valueOf).orElse("");
    }
    public int rankDifference() {
        return Math.abs(to().rankIndex() - from().rankIndex());
    }

    public int fileDifference() {
        return Math.abs(to().fileIndex() - from().fileIndex());
    }

    public boolean isStraight() {
        return isHorizontal() || isVertical();
    }

    public boolean isDiagonal() {
        return fileDifference() == rankDifference();
    }

    public boolean isVertical() {
        return fileDifference() == 0 && rankDifference() > 0;
    }

    public boolean isHorizontal() {
        return rankDifference() == 0 && fileDifference() > 0;
    }

    public boolean isSingleStep() {
        return fileDifference() <= 1 &&
                rankDifference() <= 1;
    }

    public boolean isLShape() {
        return (fileDifference() == 2 && rankDifference() == 1) ||
                (fileDifference() == 1 && rankDifference() == 2);
    }
}
