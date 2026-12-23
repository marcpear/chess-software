package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.ports.RoomRepository;

public class GetRoom {
    private final RoomRepository rooms;

    public GetRoom(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public Room execute(String code) {
        return rooms.findByCode(code).orElseThrow(() -> new RoomNotFoundException(code));
    }
}