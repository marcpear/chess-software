package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRoomRepository implements RoomRepository {
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.code(), room);
    }

    @Override
    public Optional<Room> findByCode(String code) {
        return Optional.ofNullable(rooms.get(code));
    }

    @Override
    public List<Room> findWaiting() {
        return rooms.values().stream()
                .filter(room -> room.status() == RoomStatus.WAITING)
                .sorted(Comparator.comparing(Room::createdAt))
                .toList();
    }
}