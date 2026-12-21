package software.ulpgc.chess.architecture.model;

public class NotYourTurnException extends RuntimeException {
    public NotYourTurnException(Player player) {
        super(player.name() + " cannot move now");
    }
}
