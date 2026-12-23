package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomRepository;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QueryRoomsTest {
    private final InMemoryRoomRepository rooms = new InMemoryRoomRepository();

    @Test
    void a_room_is_retrieved_by_its_code() {
        Room room = savedRoom("K7Q2", "2026-12-21T10:00:00Z");

        assertEquals(room, new GetRoom(rooms).execute("K7Q2"));
    }

    @Test
    void retrieving_a_room_that_does_not_exist_fails() {
        assertThrows(RoomNotFoundException.class, () -> new GetRoom(rooms).execute("ZZZZ"));
    }

    @Test
    void only_waiting_rooms_are_listed_and_the_oldest_goes_first() {
        Room newest = savedRoom("NEW1", "2026-12-21T12:00:00Z");
        Room oldest = savedRoom("OLD1", "2026-12-21T10:00:00Z");
        savedRoom("FULL", "2026-12-21T11:00:00Z").join(new Player("bob"));

        assertEquals(List.of(oldest, newest), new ListWaitingRooms(rooms).execute());
    }

    private Room savedRoom(String code, String createdAt) {
        Room room = new Room(code, new Player("ana"), new Game(), Instant.parse(createdAt));
        rooms.save(room);
        return room;
    }
}