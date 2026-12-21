package software.ulpgc.chess.architecture.model;

public record Player(String name) {
    public Player{
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Player name is required");

    }
}
