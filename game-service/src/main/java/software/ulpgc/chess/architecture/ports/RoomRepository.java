package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    void save(Room room);
    Optional<Room> findByCode(String code);
    List<Room> findWaiting();
}