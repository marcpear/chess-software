package software.ulpgc.chess.infrastructure.adapters.http;

import software.ulpgc.chess.architecture.domain.Referee;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;

import java.util.List;

record RoomResponse(String code, String status, String white, String black, String turn, String situation,
                    String winner, String drawOffer,
                    String board, List<String> moves, String createdAt,
                    List<String> connected) {

    static RoomResponse of(Room room, List<String> connected) {
        return new RoomResponse(
                room.code(),
                room.status().name(),
                room.white().name(),
                room.black().map(Player::name).orElse(null),
                room.playerToMove().name(),
                new Referee().situationOf(room).name(),
                new Referee().winnerOf(room).map(Player::name).orElse(null),
                room.drawOffer().map(Player::name).orElse(null),
                BoardFen.of(room.game().position().board()),
                room.game().moves().stream().map(Move::text).toList(),
                room.createdAt().toString(),
                connected
        );
    }
}