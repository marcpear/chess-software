package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.architecture.ports.RoomRepository;
import software.ulpgc.chess.architecture.usecases.CreateRoom;
import software.ulpgc.chess.architecture.usecases.GetRoom;
import software.ulpgc.chess.architecture.usecases.JoinRoom;
import software.ulpgc.chess.architecture.usecases.ListWaitingRooms;
import software.ulpgc.chess.architecture.usecases.MakeMove;
import software.ulpgc.chess.infrastructure.adapters.RandomRoomCodeGenerator;
import software.ulpgc.chess.infrastructure.adapters.http.ChessServer;
import software.ulpgc.chess.infrastructure.adapters.http.RoomController;
import software.ulpgc.chess.infrastructure.adapters.persistence.JsonFileRoomRepository;
import software.ulpgc.chess.infrastructure.adapters.http.WebSocketRoomNotifier;
import java.nio.file.Path;
import java.time.Clock;

public class Main {

    static void main() {
        RoomRepository rooms = new JsonFileRoomRepository(dataFolder());
        WebSocketRoomNotifier notifier = new WebSocketRoomNotifier();
        RoomController controller = new RoomController(
                new CreateRoom(rooms, new RandomRoomCodeGenerator(), Clock.systemUTC()),
                new JoinRoom(rooms, notifier),
                new MakeMove(rooms, notifier),
                new GetRoom(rooms),
                new ListWaitingRooms(rooms),
                notifier
        );
        ChessServer.create(controller).start(port());
    }

    private static Path dataFolder() {
        return Path.of(System.getenv().getOrDefault("DATA_DIR", "games"));
    }
    private static int port() {
        return Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    }
}