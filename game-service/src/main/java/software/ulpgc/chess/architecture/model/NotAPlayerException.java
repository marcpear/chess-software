package software.ulpgc.chess.architecture.model;

public class NotAPlayerException extends RuntimeException {
    public NotAPlayerException(Player player) {
        super(player.name() + " does not play in this room");
    }
}