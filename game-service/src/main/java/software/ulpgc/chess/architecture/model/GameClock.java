package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public record GameClock(List<Instant> presses) {
    public static final Duration TIME_PER_PLAYER = Duration.ofMinutes(10);

    public static GameClock startedAt(Instant start) {
        return new GameClock(List.of(start));
    }

    public GameClock press(Instant now) {
        List<Instant> presses = new ArrayList<>(this.presses);
        presses.add(now);
        return new GameClock(List.copyOf(presses));
    }

    public Duration timeLeft(Color side, Instant now) {
        Duration timeLeft = TIME_PER_PLAYER;
        for (int turn = side == Color.White ? 0 : 1; turn < presses.size(); turn += 2)
            timeLeft = timeLeft.minus(Duration.between(presses.get(turn), endOf(turn, now)));
        return timeLeft.isNegative() ? Duration.ZERO : timeLeft;
    }

    private Instant endOf(int turn, Instant now) {
        return turn + 1 < presses.size() ? presses.get(turn + 1) : now;
    }
}