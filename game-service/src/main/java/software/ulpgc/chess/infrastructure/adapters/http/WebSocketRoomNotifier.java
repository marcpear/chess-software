package software.ulpgc.chess.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.websocket.WsContext;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomNotifier;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WebSocketRoomNotifier implements RoomNotifier {
    private static final Gson GSON = new Gson();

    private final Map<String, Set<WsContext>> watchers = new ConcurrentHashMap<>();

    @Override
    public void roomChanged(Room room) {
        String message = messageOf(room);
        watchers.getOrDefault(room.code(), Set.of()).forEach(watcher -> watcher.send(message));
    }

    void add(WsContext watcher, Room room) {
        watcher.enableAutomaticPings();
        watchers.computeIfAbsent(room.code(), code -> ConcurrentHashMap.newKeySet()).add(watcher);
        watcher.send(messageOf(room));
    }

    void remove(WsContext watcher) {
        watchers.computeIfPresent(watcher.pathParam("code"), (code, others) -> {
            others.remove(watcher);
            return others.isEmpty() ? null : others;
        });
    }

    private static String messageOf(Room room) {
        return GSON.toJson(RoomResponse.of(room));
    }
}