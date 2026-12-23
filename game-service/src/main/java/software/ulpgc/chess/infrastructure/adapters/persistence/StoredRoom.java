package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.board.Square;

import java.time.Instant;
import java.util.List;

record StoredRoom(String code, String white, String black, String createdAt, List<StoredMove> moves) {

    record StoredMove(String from, String to) {}

    static StoredRoom of(Room room) {
        return new StoredRoom(
                room.code(),
                room.white().name(),
                room.black().map(Player::name).orElse(null),
                room.createdAt().toString(),
                room.game().moves().stream()
                        .map(move -> new StoredMove(move.from().value(), move.to().value()))
                        .toList()
        );
    }

    Room toRoom() {
        Game game = new Game().add(new MoveValidator());
        for (StoredMove move : moves) game.add(new Move(Square.at(move.from()), Square.at(move.to())));
        Room room = new Room(code, new Player(white), game, Instant.parse(createdAt));
        if (black != null) room.join(new Player(black));
        return room;
    }
}