package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.architecture.ports.RoomRepository;
import software.ulpgc.chess.architecture.usecases.*;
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
        Clock clock = Clock.systemUTC();
        WebSocketRoomNotifier notifier = new WebSocketRoomNotifier(clock);
        RoomController controller = new RoomController(
                new CreateRoom(rooms, new RandomRoomCodeGenerator(), clock),
                new JoinRoom(rooms, notifier, clock),
                new MakeMove(rooms, notifier, clock),
                new Resign(rooms, notifier, clock),
                new OfferDraw(rooms, notifier, clock),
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