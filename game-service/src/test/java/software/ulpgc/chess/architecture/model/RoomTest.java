package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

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

    @Test
    void the_white_player_makes_the_first_move_and_then_it_is_blacks_turn() {
        Room room = startedRoom();

        room.move(ana, move("e2", "e4"));

        assertEquals(Optional.of(Piece.WhitePawn), room.game().position().board().pieceAt(Square.at("e4")));
        assertEquals(bob, room.playerToMove());
    }

    @Test
    void black_cannot_move_on_whites_turn() {
        Room room = startedRoom();

        assertThrows(NotYourTurnException.class, () -> room.move(bob, move("e7", "e5")));
    }

    @Test
    void white_cannot_move_black_pieces_on_blacks_turn() {
        Room room = startedRoom();
        room.move(ana, move("e2", "e4"));

        assertThrows(NotYourTurnException.class, () -> room.move(ana, move("e7", "e5")));
    }

    @Test
    void someone_outside_the_room_cannot_move() {
        Room room = startedRoom();

        assertThrows(NotYourTurnException.class, () -> room.move(new Player("carla"), move("e2", "e4")));
    }

    @Test
    void nobody_can_move_before_the_opponent_joins() {
        Room room = newRoomCreatedBy(ana);

        assertThrows(IllegalStateException.class, () -> room.move(ana, move("e2", "e4")));
    }

    @Test
    void an_illegal_move_is_rejected_even_on_your_turn() {
        Room room = startedRoom();

        assertThrows(MoveException.class, () -> room.move(ana, move("e2", "e5")));
    }

    @Test
    void a_draw_needs_both_players() {
        Room room = startedRoom();

        room.offerDraw(ana);
        room.offerDraw(ana);
        assertFalse(room.isDrawAgreed());

        room.offerDraw(bob);
        assertTrue(room.isDrawAgreed());
    }

    @Test
    void a_draw_offer_is_rejected_when_the_opponent_moves() {
        Room room = startedRoom();
        room.offerDraw(ana);

        room.move(ana, move("e2", "e4"));
        assertEquals(Optional.of(ana), room.drawOffer());

        room.move(bob, move("e7", "e5"));
        assertEquals(Optional.empty(), room.drawOffer());
    }

    @Test
    void only_the_players_of_a_started_game_can_resign_or_offer_a_draw() {
        assertThrows(IllegalStateException.class, () -> newRoomCreatedBy(ana).resign(ana));
        assertThrows(NotAPlayerException.class, () -> startedRoom().resign(new Player("carla")));
        assertThrows(NotAPlayerException.class, () -> startedRoom().offerDraw(new Player("carla")));
    }

    private static Room newRoomCreatedBy(Player creator) {
        return new Room("K7Q2", creator, new Game().add(new MoveValidator()), NOW);
    }

    private Room startedRoom() {
        Room room = newRoomCreatedBy(ana);
        room.join(bob);
        return room;
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }
}