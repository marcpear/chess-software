package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Color;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameClockTest {
    private static final Instant START = Instant.parse("2026-12-21T10:00:00Z");

    @Test
    void each_player_only_spends_time_in_their_own_turns() {
        GameClock clock = GameClock.startedAt(START)
                .press(afterMinutes(1))
                .press(afterMinutes(4));

        assertEquals(Duration.ofMinutes(7), clock.timeLeft(Color.White, afterMinutes(6)));
        assertEquals(Duration.ofMinutes(7), clock.timeLeft(Color.Black, afterMinutes(6)));
    }

    @Test
    void the_time_left_is_never_negative() {
        GameClock clock = GameClock.startedAt(START);

        assertEquals(Duration.ZERO, clock.timeLeft(Color.White, afterMinutes(30)));
        assertEquals(Duration.ofMinutes(10), clock.timeLeft(Color.Black, afterMinutes(30)));
    }

    private static Instant afterMinutes(int minutes) {
        return START.plus(Duration.ofMinutes(minutes));
    }
}