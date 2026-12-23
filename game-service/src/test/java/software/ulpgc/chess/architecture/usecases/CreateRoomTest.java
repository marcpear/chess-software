package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateRoomTest {
    private static final Instant NOW = Instant.parse("2026-12-21T10:00:00Z");

    private final InMemoryRoomRepository rooms = new InMemoryRoomRepository();
    private final CreateRoom createRoom = new CreateRoom(rooms, () -> "K7Q2", Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void creates_a_waiting_room_where_the_creator_plays_white() {
        Room room = createRoom.execute("ana");

        assertEquals("K7Q2", room.code());
        assertEquals(new Player("ana"), room.white());
        assertEquals(RoomStatus.WAITING, room.status());
        assertEquals(NOW, room.createdAt());
    }

    @Test
    void the_new_room_is_saved_and_can_be_found_by_its_code() {
        createRoom.execute("ana");

        assertTrue(rooms.findByCode("K7Q2").isPresent());
    }

    @Test
    void a_room_without_a_player_name_is_not_created() {
        assertThrows(IllegalArgumentException.class, () -> createRoom.execute(" "));

        assertTrue(rooms.findWaiting().isEmpty());
    }
}