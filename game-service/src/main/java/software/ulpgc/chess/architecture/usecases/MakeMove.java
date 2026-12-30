package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.time.Clock;

public class MakeMove {
    private final RoomUpdater updater;
    private final Clock clock;

    public MakeMove(RoomRepository rooms, RoomNotifier notifier, Clock clock) {
        this.updater = new RoomUpdater(rooms, notifier, clock);
        this.clock = clock;
    }

    public Room execute(String code, String playerName, Move move) {
        return updater.update(code, room -> {
            room.move(new Player(playerName), move);
            room.pressClock(clock.instant());
        });
    }
}