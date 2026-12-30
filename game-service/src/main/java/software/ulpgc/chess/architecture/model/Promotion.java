package software.ulpgc.chess.architecture.model;

import java.util.stream.Stream;

public enum Promotion {
    QUEEN('q'), ROOK('r'), BISHOP('b'), KNIGHT('n');

    private final char symbol;

    Promotion(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    public static Promotion of(String symbol) {
        return Stream.of(values())
                .filter(promotion -> String.valueOf(promotion.symbol).equals(symbol))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid promotion: " + symbol));
    }
}