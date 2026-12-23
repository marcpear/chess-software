package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.ports.RoomRepository;

public class JoinRoom {
    private final RoomRepository rooms;

    public JoinRoom(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public Room execute(String code, String playerName) {
        Room room = rooms.findByCode(code).orElseThrow(() -> new RoomNotFoundException(code));
        room.join(new Player(playerName));
        rooms.save(room);
        return room;
    }
}