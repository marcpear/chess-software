package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Promotion;
import software.ulpgc.chess.architecture.model.Room;

import java.time.Instant;
import java.util.List;

record StoredRoom(String code, String white, String black, String createdAt, List<StoredMove> moves,
                  String resigned, String drawOffer, boolean drawAgreed) {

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
                        .toList(),
                room.resigned().map(Player::name).orElse(null),
                room.drawOffer().map(Player::name).orElse(null),
                room.isDrawAgreed()
        );
    }

    Room toRoom() {
        Game game = new Game().add(new MoveValidator());
        for (StoredMove move : moves) game.add(Move.of(move.from(), move.to(), move.promotion()));
        Room room = new Room(code, new Player(white), game, Instant.parse(createdAt));
        if (black != null) room.join(new Player(black));
        if (drawOffer != null) room.offerDraw(new Player(drawOffer));
        if (drawAgreed) room.offerDraw(room.opponentOf(new Player(drawOffer)));
        if (resigned != null) room.resign(new Player(resigned));
        return room;
    }
}