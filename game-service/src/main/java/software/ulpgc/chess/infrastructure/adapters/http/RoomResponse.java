package software.ulpgc.chess.infrastructure.adapters.http;

import software.ulpgc.chess.architecture.domain.Referee;
import software.ulpgc.chess.architecture.model.GameClock;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.board.Color;

import java.time.Instant;
import java.util.List;

record RoomResponse(String code, String status, String white, String black, String turn, String situation,
                    String winner, String drawOffer,
                    String board, List<String> moves, String createdAt,
                    List<String> connected, ClockResponse clock) {

    record ClockResponse(long white, long black) {
        static ClockResponse of(GameClock clock, Instant now) {
            return new ClockResponse(
                    clock.timeLeft(Color.White, now).toMillis(),
                    clock.timeLeft(Color.Black, now).toMillis());
        }
    }

    static RoomResponse of(Room room, List<String> connected, Instant now) {
        return new RoomResponse(
                room.code(),
                room.status().name(),
                room.white().name(),
                room.black().map(Player::name).orElse(null),
                room.playerToMove().name(),
                new Referee().situationOf(room, now).name(),
                new Referee().winnerOf(room, now).map(Player::name).orElse(null),
                room.drawOffer().map(Player::name).orElse(null),
                BoardFen.of(room.game().position().board()),
                room.game().moves().stream().map(Move::text).toList(),
                room.createdAt().toString(),
                connected,
                room.clock().map(clock -> ClockResponse.of(clock, now)).orElse(null)
        );
    }
}