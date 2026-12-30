package software.ulpgc.chess.infrastructure.adapters.http;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.usecases.CreateRoom;
import software.ulpgc.chess.architecture.usecases.GetRoom;
import software.ulpgc.chess.architecture.usecases.JoinRoom;
import software.ulpgc.chess.architecture.usecases.ListWaitingRooms;
import software.ulpgc.chess.architecture.usecases.MakeMove;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomRepository;
import java.net.http.WebSocket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import software.ulpgc.chess.architecture.usecases.OfferDraw;
import software.ulpgc.chess.architecture.usecases.Resign;

import java.time.Instant;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ChessServerTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-21T10:00:00Z"), ZoneOffset.UTC);
    private Javalin server;

    @BeforeEach
    void start() {
        InMemoryRoomRepository rooms = new InMemoryRoomRepository();
        WebSocketRoomNotifier notifier = new WebSocketRoomNotifier(clock);
        server = ChessServer.create(new RoomController(
                new CreateRoom(rooms, () -> "K7Q2", clock),
                new JoinRoom(rooms, notifier, clock),
                new MakeMove(rooms, notifier, clock),
                new Resign(rooms, notifier, clock),
                new OfferDraw(rooms, notifier, clock),
                new GetRoom(rooms),
                new ListWaitingRooms(rooms),
                notifier
        )).start(0);
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    @Test
    void two_players_meet_in_a_room_and_play() throws Exception {
        assertEquals(201, post("/rooms", "{\"player\":\"ana\"}").statusCode());
        assertTrue(get("/rooms").body().contains("K7Q2"));
        assertEquals(200, post("/rooms/K7Q2/join", "{\"player\":\"bob\"}").statusCode());
        assertEquals(200, post("/rooms/K7Q2/moves", "{\"player\":\"ana\",\"from\":\"e2\",\"to\":\"e4\"}").statusCode());

        String room = get("/rooms/K7Q2").body();

        assertTrue(room.contains("\"moves\":[\"e2e4\"]"), room);
        assertTrue(room.contains("\"turn\":\"bob\""), room);
    }

    @Test
    void missing_or_malformed_data_is_a_400() throws Exception {
        assertEquals(400, post("/rooms", "{}").statusCode());
        assertEquals(400, post("/rooms", "").statusCode());
        assertEquals(400, post("/rooms", "{player").statusCode());
    }

    @Test
    void an_unknown_room_is_a_404() throws Exception {
        assertEquals(404, get("/rooms/ZZZZ").statusCode());
    }

    @Test
    void moving_without_an_opponent_or_joining_a_full_room_is_a_409() throws Exception {
        post("/rooms", "{\"player\":\"ana\"}");
        assertEquals(409, post("/rooms/K7Q2/moves", "{\"player\":\"ana\",\"from\":\"e2\",\"to\":\"e4\"}").statusCode());

        post("/rooms/K7Q2/join", "{\"player\":\"bob\"}");
        assertEquals(409, post("/rooms/K7Q2/join", "{\"player\":\"carla\"}").statusCode());
    }

    @Test
    void moving_out_of_turn_is_a_403_and_an_illegal_move_is_a_422() throws Exception {
        post("/rooms", "{\"player\":\"ana\"}");
        post("/rooms/K7Q2/join", "{\"player\":\"bob\"}");

        assertEquals(403, post("/rooms/K7Q2/moves", "{\"player\":\"bob\",\"from\":\"e7\",\"to\":\"e5\"}").statusCode());
        assertEquals(422, post("/rooms/K7Q2/moves", "{\"player\":\"ana\",\"from\":\"e2\",\"to\":\"e5\"}").statusCode());
    }

    @Test
    void a_web_page_from_another_origin_can_call_the_server() throws Exception {
        HttpResponse<String> response = send(request("/rooms").header("Origin", "http://localhost:8081").GET());

        assertTrue(response.headers().firstValue("Access-Control-Allow-Origin").isPresent());
    }

    @Test
    void after_a_checkmate_nobody_can_move() throws Exception {
        post("/rooms", "{\"player\":\"ana\"}");
        post("/rooms/K7Q2/join", "{\"player\":\"bob\"}");
        post("/rooms/K7Q2/moves", "{\"player\":\"ana\",\"from\":\"f2\",\"to\":\"f3\"}");
        post("/rooms/K7Q2/moves", "{\"player\":\"bob\",\"from\":\"e7\",\"to\":\"e5\"}");
        post("/rooms/K7Q2/moves", "{\"player\":\"ana\",\"from\":\"g2\",\"to\":\"g4\"}");

        String room = post("/rooms/K7Q2/moves", "{\"player\":\"bob\",\"from\":\"d8\",\"to\":\"h4\"}").body();

        assertTrue(room.contains("\"situation\":\"CHECKMATE\""), room);
        assertEquals(409, post("/rooms/K7Q2/moves", "{\"player\":\"ana\",\"from\":\"a2\",\"to\":\"a3\"}").statusCode());
    }

    @Test
    void whoever_watches_a_room_receives_its_state_and_every_change() throws Exception {
        post("/rooms", "{\"player\":\"ana\"}");
        BlockingQueue<String> messages = watch("K7Q2");
        assertTrue(next(messages).contains("\"status\":\"WAITING\""));

        post("/rooms/K7Q2/join", "{\"player\":\"bob\"}");
        assertTrue(next(messages).contains("\"black\":\"bob\""));

        post("/rooms/K7Q2/moves", "{\"player\":\"ana\",\"from\":\"e2\",\"to\":\"e4\"}");
        assertTrue(next(messages).contains("\"moves\":[\"e2e4\"]"));
    }
    @Test
    void the_positions_of_a_game_can_be_replayed() throws Exception {
        post("/rooms", "{\"player\":\"ana\"}");
        post("/rooms/K7Q2/join", "{\"player\":\"bob\"}");
        post("/rooms/K7Q2/moves", "{\"player\":\"ana\",\"from\":\"e2\",\"to\":\"e4\"}");

        assertEquals("[\"rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR\","
                + "\"rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR\"]", get("/rooms/K7Q2/positions").body());
        assertEquals(404, get("/rooms/ZZZZ/positions").statusCode());
    }

    @Test
    void a_player_can_resign_but_an_outsider_cannot() throws Exception {
        post("/rooms", "{\"player\":\"ana\"}");
        post("/rooms/K7Q2/join", "{\"player\":\"bob\"}");
        assertEquals(403, post("/rooms/K7Q2/resign", "{\"player\":\"carla\"}").statusCode());

        String room = post("/rooms/K7Q2/resign", "{\"player\":\"bob\"}").body();

        assertTrue(room.contains("\"situation\":\"RESIGNATION\",\"winner\":\"ana\""), room);
        assertEquals(409, post("/rooms/K7Q2/draw", "{\"player\":\"ana\"}").statusCode());
    }

    @Test
    void a_player_knows_when_the_opponent_connects_and_disconnects() throws Exception {
        post("/rooms", "{\"player\":\"ana\"}");
        post("/rooms/K7Q2/join", "{\"player\":\"bob\"}");
        BlockingQueue<String> messages = new LinkedBlockingQueue<>();

        connect("K7Q2?player=ana", messages);
        assertTrue(next(messages).contains("\"connected\":[\"ana\"]"));

        WebSocket bob = connect("K7Q2?player=bob", new LinkedBlockingQueue<>());
        assertTrue(next(messages).contains("\"connected\":[\"ana\",\"bob\"]"));

        bob.sendClose(WebSocket.NORMAL_CLOSURE, "");
        assertTrue(next(messages).contains("\"connected\":[\"ana\"]"));
    }

    @Test
    void the_clock_starts_when_the_opponent_joins() throws Exception {
        assertFalse(post("/rooms", "{\"player\":\"ana\"}").body().contains("clock"));

        String room = post("/rooms/K7Q2/join", "{\"player\":\"bob\"}").body();

        assertTrue(room.contains("\"clock\":{\"white\":600000,\"black\":600000}"), room);
    }

    private BlockingQueue<String> watch(String code) {
        BlockingQueue<String> messages = new LinkedBlockingQueue<>();
        connect(code, messages);
        return messages;
    }

    private WebSocket connect(String codeAndPlayer, BlockingQueue<String> messages) {
        return client.newWebSocketBuilder().buildAsync(
                URI.create("ws://localhost:" + server.port() + "/ws/rooms/" + codeAndPlayer),
                new WebSocket.Listener() {
                    private final StringBuilder text = new StringBuilder();

                    @Override
                    public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
                        text.append(data);
                        if (last) {
                            messages.add(text.toString());
                            text.setLength(0);
                        }
                        socket.request(1);
                        return null;
                    }
                }).join();
    }

    private static String next(BlockingQueue<String> messages) throws InterruptedException {
        String message = messages.poll(5, TimeUnit.SECONDS);
        assertNotNull(message, "no message arrived");
        return message;
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send(request(path).GET());
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return send(request(path).POST(HttpRequest.BodyPublishers.ofString(body)));
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path));
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}