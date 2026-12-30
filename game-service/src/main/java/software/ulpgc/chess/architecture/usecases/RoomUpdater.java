package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.domain.Referee;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.time.Clock;
import java.util.function.Consumer;

class RoomUpdater {
    private final RoomRepository rooms;
    private final RoomNotifier notifier;
    private final Clock clock;

    RoomUpdater(RoomRepository rooms, RoomNotifier notifier, Clock clock) {
        this.rooms = rooms;
        this.notifier = notifier;
        this.clock = clock;
    }

    Room update(String code, Consumer<Room> change) {
        Room room = rooms.findByCode(code).orElseThrow(() -> new RoomNotFoundException(code));
        if (new Referee().situationOf(room, clock.instant()).isOver()) throw new IllegalStateException("The game is over");
        change.accept(room);
        rooms.save(room);
        notifier.roomChanged(room);
        return room;
    }
}