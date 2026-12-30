package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.Referee;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Situation;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomRepository;

import java.time.Clock;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EndGameTest {
    private final InMemoryRoomRepository rooms = new InMemoryRoomRepository();
    private final MakeMove makeMove = new MakeMove(rooms, room -> {});
    private final Resign resign = new Resign(rooms, room -> {});
    private final OfferDraw offerDraw = new OfferDraw(rooms, room -> {});
    private final Referee referee = new Referee();

    @BeforeEach
    void ana_and_bob_are_playing() {
        new CreateRoom(rooms, () -> "K7Q2", Clock.systemUTC()).execute("ana");
        new JoinRoom(rooms, room -> {}).execute("K7Q2", "bob");
    }

    @Test
    void the_opponent_of_the_player_who_resigns_wins() {
        Room room = resign.execute("K7Q2", "ana");

        assertEquals(Situation.RESIGNATION, referee.situationOf(room));
        assertEquals(Optional.of(new Player("bob")), referee.winnerOf(room));
    }

    @Test
    void nobody_wins_a_draw_by_agreement() {
        offerDraw.execute("K7Q2", "bob");
        Room room = offerDraw.execute("K7Q2", "ana");

        assertEquals(Situation.AGREEMENT, referee.situationOf(room));
        assertEquals(Optional.empty(), referee.winnerOf(room));
    }

    @Test
    void the_player_who_gives_checkmate_wins() {
        play("ana", "f2", "f3");
        play("bob", "e7", "e5");
        play("ana", "g2", "g4");
        play("bob", "d8", "h4");

        Room room = rooms.findByCode("K7Q2").orElseThrow();
        assertEquals(Optional.of(new Player("bob")), referee.winnerOf(room));
    }

    @Test
    void nothing_can_be_done_once_the_game_is_over() {
        resign.execute("K7Q2", "ana");

        assertThrows(IllegalStateException.class, () -> play("ana", "e2", "e4"));
        assertThrows(IllegalStateException.class, () -> resign.execute("K7Q2", "bob"));
        assertThrows(IllegalStateException.class, () -> offerDraw.execute("K7Q2", "bob"));
    }

    private void play(String player, String from, String to) {
        makeMove.execute("K7Q2", player, Move.of(from, to, null));
    }
}