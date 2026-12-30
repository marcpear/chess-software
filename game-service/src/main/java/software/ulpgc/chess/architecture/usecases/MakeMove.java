package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomRepository;
import software.ulpgc.chess.architecture.domain.Referee;

public class MakeMove {
    private final RoomRepository rooms;
    private final RoomNotifier notifier;

    public MakeMove(RoomRepository rooms, RoomNotifier notifier) {
        this.rooms = rooms;
        this.notifier = notifier;
    }

    public Room execute(String code, String playerName, Move move) {
        Room room = rooms.findByCode(code).orElseThrow(() -> new RoomNotFoundException(code));
        if (new Referee().situationOf(room.game()).isOver()) throw new IllegalStateException("The game is over");
        room.move(new Player(playerName), move);
        rooms.save(room);
        notifier.roomChanged(room);
        return room;
    }
}