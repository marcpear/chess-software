package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.RoomRepository;

public class MakeMove {
    private final RoomRepository rooms;

    public MakeMove(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public Room execute(String code, String playerName, String from, String to) {
        Room room = rooms.findByCode(code).orElseThrow(() -> new RoomNotFoundException(code));
        room.move(new Player(playerName), new Move(Square.at(from), Square.at(to)));
        rooms.save(room);
        return room;
    }
}