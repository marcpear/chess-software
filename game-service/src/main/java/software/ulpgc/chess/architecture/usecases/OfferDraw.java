package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomRepository;

public class OfferDraw {
    private final RoomUpdater updater;

    public OfferDraw(RoomRepository rooms, RoomNotifier notifier) {
        this.updater = new RoomUpdater(rooms, notifier);
    }

    public Room execute(String code, String playerName) {
        return updater.update(code, room -> room.offerDraw(new Player(playerName)));
    }
}