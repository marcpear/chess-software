package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.time.Clock;

public class JoinRoom {
    private final RoomUpdater updater;
    private final Clock clock;

    public JoinRoom(RoomRepository rooms, RoomNotifier notifier, Clock clock) {
        this.updater = new RoomUpdater(rooms, notifier, clock);
        this.clock = clock;
    }

    public Room execute(String code, String playerName) {
        return updater.update(code, room -> {
            room.join(new Player(playerName));
            room.startClock(GameClock.startedAt(clock.instant()));
        });
    }
}