package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Room;

public interface RoomNotifier {
    void roomChanged(Room room);
}