package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Promotion;
import software.ulpgc.chess.architecture.model.Room;

import java.time.Instant;
import java.util.List;

record StoredRoom(String code, String white, String black, String createdAt, List<StoredMove> moves) {

    record StoredMove(String from, String to, String promotion) {
        static StoredMove of(Move move) {
            return new StoredMove(move.from().value(), move.to().value(),
                    move.promotion().map(Promotion::symbol).map(String::valueOf).orElse(null));
        }
    }

    static StoredRoom of(Room room) {
        return new StoredRoom(
                room.code(),
                room.white().name(),
                room.black().map(Player::name).orElse(null),
                room.createdAt().toString(),
                room.game().moves().stream()
                        .map(StoredMove::of)
                        .toList()
        );
    }

    Room toRoom() {
        Game game = new Game().add(new MoveValidator());
        for (StoredMove move : moves) game.add(Move.of(move.from(), move.to(), move.promotion()));
        Room room = new Room(code, new Player(white), game, Instant.parse(createdAt));
        if (black != null) room.join(new Player(black));
        return room;
    }
}