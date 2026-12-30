package software.ulpgc.chess.infrastructure.adapters.http;

import software.ulpgc.chess.architecture.domain.Referee;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;

import java.util.List;

import software.ulpgc.chess.architecture.model.Move;

record RoomResponse(String code, String status, String white, String black, String turn, String situation,
                    String board, List<String> moves, String createdAt) {

    static RoomResponse of(Room room) {
        return new RoomResponse(
                room.code(),
                room.status().name(),
                room.white().name(),
                room.black().map(Player::name).orElse(null),
                room.playerToMove().name(),
                new Referee().situationOf(room.game().position()).name(),
                BoardFen.of(room.game().position().board()),
                room.game().moves().stream().map(Move::text).toList(),
                room.createdAt().toString()
        );
    }
}