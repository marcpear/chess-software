package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomRepository;

public class JoinRoom {
    private final RoomRepository rooms;
    private final RoomNotifier notifier;

    public JoinRoom(RoomRepository rooms, RoomNotifier notifier) {
        this.rooms = rooms;
        this.notifier = notifier;
    }

    public Room execute(String code, String playerName) {
        Room room = rooms.findByCode(code).orElseThrow(() -> new RoomNotFoundException(code));
        room.join(new Player(playerName));
        rooms.save(room);
        notifier.roomChanged(room);
        return room;
    }
}