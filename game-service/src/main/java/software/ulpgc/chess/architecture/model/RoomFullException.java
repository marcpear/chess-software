package software.ulpgc.chess.architecture.model;

public class RoomFullException extends RuntimeException {
    public RoomFullException(String code) {
        super("Room " + code + " is full");
    }
}
