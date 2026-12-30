package software.ulpgc.chess.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.websocket.WsCloseContext;
import io.javalin.websocket.WsConnectContext;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.usecases.CreateRoom;
import software.ulpgc.chess.architecture.usecases.GetRoom;
import software.ulpgc.chess.architecture.usecases.JoinRoom;
import software.ulpgc.chess.architecture.usecases.ListWaitingRooms;
import software.ulpgc.chess.architecture.usecases.MakeMove;
import software.ulpgc.chess.architecture.usecases.OfferDraw;
import software.ulpgc.chess.architecture.usecases.Resign;

import java.util.ArrayList;
import java.util.List;

public class RoomController {
    private static final Gson GSON = new Gson();

    private final CreateRoom createRoom;
    private final JoinRoom joinRoom;
    private final MakeMove makeMove;
    private final Resign resign;
    private final OfferDraw offerDraw;
    private final GetRoom getRoom;
    private final ListWaitingRooms listWaitingRooms;
    private final WebSocketRoomNotifier watchers;

    public RoomController(CreateRoom createRoom, JoinRoom joinRoom, MakeMove makeMove,
                          Resign resign, OfferDraw offerDraw,
                          GetRoom getRoom, ListWaitingRooms listWaitingRooms,
                          WebSocketRoomNotifier watchers) {
        this.createRoom = createRoom;
        this.joinRoom = joinRoom;
        this.makeMove = makeMove;
        this.resign = resign;
        this.offerDraw = offerDraw;
        this.getRoom = getRoom;
        this.listWaitingRooms = listWaitingRooms;
        this.watchers = watchers;
    }

    synchronized void create(Context context) {
        PlayerRequest request = body(context, PlayerRequest.class);
        context.status(201).json(responseOf(createRoom.execute(request.player())));
    }

    synchronized void join(Context context) {
        PlayerRequest request = body(context, PlayerRequest.class);
        context.json(responseOf(joinRoom.execute(context.pathParam("code"), request.player())));
    }

    synchronized void move(Context context) {
        MoveRequest request = body(context, MoveRequest.class);
        context.json(responseOf(makeMove.execute(
                context.pathParam("code"), request.player(), request.toMove())));
    }

    synchronized void resign(Context context) {
        PlayerRequest request = body(context, PlayerRequest.class);
        context.json(responseOf(resign.execute(context.pathParam("code"), request.player())));
    }

    synchronized void offerDraw(Context context) {
        PlayerRequest request = body(context, PlayerRequest.class);
        context.json(responseOf(offerDraw.execute(context.pathParam("code"), request.player())));
    }

    synchronized void get(Context context) {
        context.json(responseOf(getRoom.execute(context.pathParam("code"))));
    }

    synchronized void positions(Context context) {
        List<String> boards = new ArrayList<>();
        for (Position position : getRoom.execute(context.pathParam("code")).game())
            boards.add(BoardFen.of(position.board()));
        context.json(boards);
    }

    synchronized void listWaiting(Context context) {
        context.json(listWaitingRooms.execute().stream().map(this::responseOf).toList());
    }

    synchronized void watch(WsConnectContext context) {
        Room room = getRoom.execute(context.pathParam("code"));
        watchers.add(context);
        watchers.roomChanged(room);
    }

    synchronized void unwatch(WsCloseContext context) {
        String code = context.pathParam("code");
        watchers.remove(context);
        if (watchers.isWatched(code)) watchers.roomChanged(getRoom.execute(code));
    }

    private RoomResponse responseOf(Room room) {
        return RoomResponse.of(room, watchers.connectedTo(room.code()));
    }

    private static <T> T body(Context context, Class<T> type) {
        T body = GSON.fromJson(context.body(), type);
        if (body == null) throw new IllegalArgumentException("A JSON body is required");
        return body;
    }

    record PlayerRequest(String player) {}

    record MoveRequest(String player, String from, String to, String promotion) {
        Move toMove() {
            return Move.of(from, to, promotion);
        }
    }
}