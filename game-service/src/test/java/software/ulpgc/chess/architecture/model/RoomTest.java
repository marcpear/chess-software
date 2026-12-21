package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomTest {
    private static final Instant NOW = Instant.parse("2026-12-21T10:00:00Z");
    private final Player ana = new Player("ana");
    private final Player bob = new Player("bob");

    @Test
    void a_new_room_waits_for_an_opponent_and_its_creator_plays_white() {
        Room room = newRoomCreatedBy(ana);

        assertEquals(RoomStatus.WAITING, room.status());
        assertEquals(ana, room.white());
        assertTrue(room.black().isEmpty());
    }

    @Test
    void the_player_who_joins_plays_black_and_the_game_starts() {
        Room room = newRoomCreatedBy(ana);

        room.join(bob);

        assertEquals(bob, room.black().orElseThrow());
        assertEquals(RoomStatus.IN_PROGRESS, room.status());
    }

    @Test
    void a_full_room_rejects_a_third_player() {
        Room room = newRoomCreatedBy(ana);
        room.join(bob);

        assertThrows(RoomFullException.class, () -> room.join(new Player("carla")));
    }

    @Test
    void the_creator_cannot_join_their_own_room() {
        Room room = newRoomCreatedBy(ana);

        assertThrows(IllegalArgumentException.class, () -> room.join(new Player("ana")));
    }

    @Test
    void a_player_must_have_a_name() {
        assertThrows(IllegalArgumentException.class, () -> new Player("  "));
    }

    private static Room newRoomCreatedBy(Player creator) {
        return new Room("K7Q2", creator, new Game(), NOW);
    }
}