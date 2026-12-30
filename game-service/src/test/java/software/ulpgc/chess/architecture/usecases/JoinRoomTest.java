package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JoinRoomTest {
    private static final Instant NOW = Instant.parse("2026-12-21T10:00:00Z");

    private final InMemoryRoomRepository rooms = new InMemoryRoomRepository();
    private final CreateRoom createRoom = new CreateRoom(rooms, () -> "K7Q2", Clock.fixed(NOW, ZoneOffset.UTC));
    private final JoinRoom joinRoom = new JoinRoom(rooms, room -> {}, Clock.fixed(NOW, ZoneOffset.UTC));    @Test
    void the_player_who_joins_plays_black_and_the_game_starts() {
        createRoom.execute("ana");

        Room room = joinRoom.execute("K7Q2", "bob");

        assertEquals(new Player("bob"), room.black().orElseThrow());
        assertEquals(RoomStatus.IN_PROGRESS, room.status());
    }

    @Test
    void a_room_that_has_started_is_no_longer_listed_as_waiting() {
        createRoom.execute("ana");

        joinRoom.execute("K7Q2", "bob");

        assertTrue(rooms.findWaiting().isEmpty());
    }

    @Test
    void joining_a_room_that_does_not_exist_fails() {
        assertThrows(RoomNotFoundException.class, () -> joinRoom.execute("ZZZZ", "bob"));
    }
}