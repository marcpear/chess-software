package software.ulpgc.chess.infrastructure.adapters.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.board.Square;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import software.ulpgc.chess.architecture.model.GameClock;

class JsonFileRoomRepositoryTest {
    private static final Instant TEN = Instant.parse("2026-12-21T10:00:00Z");
    private static final Instant ELEVEN = Instant.parse("2026-12-21T11:00:00Z");
    private final Player ana = new Player("ana");
    private final Player bob = new Player("bob");

    @TempDir
    Path folder;

    @BeforeEach
    void ana_and_bob_have_a_saved_game() {
        Room room = new Room("K7Q2", ana, new Game(), TEN);
        room.join(bob);
        room.move(ana, move("e2", "e4"));
        new JsonFileRoomRepository(folder).save(room);
    }

    @Test
    void a_saved_game_survives_a_restart() {
        Room room = afterRestart().findByCode("K7Q2").orElseThrow();

        assertEquals(ana, room.white());
        assertEquals(bob, room.black().orElseThrow());
        assertEquals(TEN, room.createdAt());
        assertEquals(List.of(move("e2", "e4")), room.game().moves());
        assertEquals(bob, room.playerToMove());
    }

    @Test
    void a_recovered_game_still_rejects_illegal_moves() {
        Room room = afterRestart().findByCode("K7Q2").orElseThrow();

        assertThrows(MoveException.class, () -> room.move(bob, move("e7", "e4")));
    }

    @Test
    void only_waiting_rooms_are_listed_and_the_oldest_goes_first() {
        new JsonFileRoomRepository(folder).save(new Room("NEW1", ana, new Game(), ELEVEN));
        new JsonFileRoomRepository(folder).save(new Room("OLD1", ana, new Game(), TEN));

        assertEquals(List.of("OLD1", "NEW1"), afterRestart().findWaiting().stream().map(Room::code).toList());
    }

    @Test
    void a_code_that_does_not_exist_or_is_not_a_valid_code_is_not_found() {
        JsonFileRoomRepository rooms = new JsonFileRoomRepository(folder.resolve("rooms"));

        assertTrue(rooms.findByCode("ZZZZ").isEmpty());
        assertTrue(rooms.findByCode("../K7Q2").isEmpty());
    }

    @Test
    void a_damaged_game_does_not_prevent_listing_the_waiting_rooms() throws Exception {
        Files.writeString(folder.resolve("BAD1.json"), """
                {"code":"BAD1","white":"ana","black":"bob","createdAt":"2026-12-21T10:00:00Z",
                 "moves":[{"from":"e2","to":"e5"}]}""");
        new JsonFileRoomRepository(folder).save(new Room("OLD1", ana, new Game(), TEN));

        assertEquals(List.of("OLD1"), afterRestart().findWaiting().stream().map(Room::code).toList());
    }

    @Test
    void the_piece_chosen_in_a_promotion_survives_a_restart() {
        Game game = new Game()
                .add(move("a2", "a4")).add(move("b7", "b5"))
                .add(move("a4", "b5")).add(move("h7", "h6"))
                .add(move("b5", "b6")).add(move("h6", "h5"))
                .add(move("b6", "a7")).add(move("h5", "h4"))
                .add(Move.of("a7", "b8", "n"));
        Room room = new Room("PROM1", ana, game, TEN);
        room.join(bob);
        new JsonFileRoomRepository(folder).save(room);

        assertEquals(game.position(), afterRestart().findByCode("PROM1").orElseThrow().game().position());
    }

    @Test
    void the_way_a_game_ended_survives_a_restart() {
        JsonFileRoomRepository rooms = new JsonFileRoomRepository(folder);
        Room resigned = startedRoom("RES1");
        resigned.resign(bob);
        rooms.save(resigned);
        Room agreed = startedRoom("DRAW1");
        agreed.offerDraw(bob);
        agreed.offerDraw(ana);
        rooms.save(agreed);

        assertEquals(bob, afterRestart().findByCode("RES1").orElseThrow().resigned().orElseThrow());
        assertTrue(afterRestart().findByCode("DRAW1").orElseThrow().isDrawAgreed());
    }

    @Test
    void the_clock_survives_a_restart_and_older_games_have_none() {
        Room room = startedRoom("CLOCK1");
        GameClock clock = GameClock.startedAt(TEN).press(ELEVEN);
        room.startClock(clock);
        new JsonFileRoomRepository(folder).save(room);

        assertEquals(clock, afterRestart().findByCode("CLOCK1").orElseThrow().clock().orElseThrow());
        assertTrue(afterRestart().findByCode("K7Q2").orElseThrow().clock().isEmpty());
    }

    private Room startedRoom(String code) {
        Room room = new Room(code, ana, new Game(), TEN);
        room.join(bob);
        return room;
    }

    private JsonFileRoomRepository afterRestart() {
        return new JsonFileRoomRepository(folder);
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }
}