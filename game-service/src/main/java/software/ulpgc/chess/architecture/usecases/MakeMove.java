package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomRepository;

public class MakeMove {
    private final RoomUpdater updater;

    public MakeMove(RoomRepository rooms, RoomNotifier notifier) {
        this.updater = new RoomUpdater(rooms, notifier);
    }

    public Room execute(String code, String playerName, Move move) {
        return updater.update(code, room -> room.move(new Player(playerName), move));
    }
}