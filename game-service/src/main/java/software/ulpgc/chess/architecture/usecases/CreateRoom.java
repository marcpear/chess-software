package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomCodeGenerator;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.time.Clock;

public class CreateRoom {
    private final RoomRepository rooms;
    private final RoomCodeGenerator codes;
    private final Clock clock;

    public CreateRoom(RoomRepository rooms, RoomCodeGenerator codes, Clock clock) {
        this.rooms = rooms;
        this.codes = codes;
        this.clock = clock;
    }

    public Room execute(String playerName) {
        Player creator = new Player(playerName);
        Game game = new Game().add(new MoveValidator());
        Room room = new Room(codes.next(), creator, game, clock.instant());
        rooms.save(room);
        return room;
    }
}