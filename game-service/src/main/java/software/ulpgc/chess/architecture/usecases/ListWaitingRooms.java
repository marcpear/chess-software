package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.util.List;

public class ListWaitingRooms {
    private final RoomRepository rooms;

    public ListWaitingRooms(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public List<Room> execute() {
        return rooms.findWaiting();
    }
}