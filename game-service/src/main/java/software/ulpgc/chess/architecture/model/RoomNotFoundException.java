package software.ulpgc.chess.architecture.model;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(String code) {
        super("Room " + code + " does not exist");
    }
}