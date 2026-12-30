package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomRepository;
import software.ulpgc.chess.architecture.model.MoveException;
import java.util.ArrayList;
import java.util.List;

import java.time.Clock;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import software.ulpgc.chess.architecture.model.Move;

class MakeMoveTest {
    private final InMemoryRoomRepository rooms = new InMemoryRoomRepository();
    private final List<Room> notified = new ArrayList<>();
    private final MakeMove makeMove = new MakeMove(rooms, notified::add, Clock.systemUTC());
    @BeforeEach
    void ana_and_bob_are_playing() {
        new CreateRoom(rooms, () -> "K7Q2", Clock.systemUTC()).execute("ana");
        new JoinRoom(rooms, notified::add, Clock.systemUTC()).execute("K7Q2", "bob");    }

    @Test
    void the_move_is_registered_in_the_saved_room() {
        makeMove.execute("K7Q2", "ana", move("e2", "e4"));

        Room saved = rooms.findByCode("K7Q2").orElseThrow();
        assertEquals(Optional.of(Piece.WhitePawn), saved.game().position().board().pieceAt(Square.at("e4")));
        assertEquals(new Player("bob"), saved.playerToMove());
    }

    @Test
    void moving_in_a_room_that_does_not_exist_fails() {
        assertThrows(RoomNotFoundException.class, () -> makeMove.execute("ZZZZ", "ana", move("e2", "e4")));
    }

    @Test
    void a_square_outside_the_board_is_rejected() {
        assertThrows(IllegalArgumentException.class, () -> makeMove.execute("K7Q2", "ana", move("e2", "e9")));
    }

    @Test
    void joining_and_moving_are_notified_but_a_rejected_move_is_not() {
        makeMove.execute("K7Q2", "ana", move("e2", "e4"));
        assertThrows(MoveException.class, () -> makeMove.execute("K7Q2", "bob", move("e7", "e4")));

        assertEquals(List.of("K7Q2", "K7Q2"), notified.stream().map(Room::code).toList());
    }

    @Test
    void nobody_can_move_after_a_draw() {
        for (int i = 0; i < 2; i++) {
            makeMove.execute("K7Q2", "ana", move("g1", "f3"));
            makeMove.execute("K7Q2", "bob", move("g8", "f6"));
            makeMove.execute("K7Q2", "ana", move("f3", "g1"));
            makeMove.execute("K7Q2", "bob", move("f6", "g8"));
        }

        assertThrows(IllegalStateException.class, () -> makeMove.execute("K7Q2", "ana", move("e2", "e4")));
    }

    private static Move move(String from, String to) {
        return Move.of(from, to, null);
    }


}