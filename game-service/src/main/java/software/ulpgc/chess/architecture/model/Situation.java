package software.ulpgc.chess.architecture.model;

public enum Situation {
    NORMAL, CHECK, CHECKMATE, STALEMATE, INSUFFICIENT_MATERIAL, REPETITION, FIFTY_MOVES,
    RESIGNATION, AGREEMENT, TIMEOUT;

    public boolean isOver() {
        return this != NORMAL && this != CHECK;
    }
}