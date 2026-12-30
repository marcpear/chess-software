package software.ulpgc.chess.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.websocket.WsContext;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomNotifier;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WebSocketRoomNotifier implements RoomNotifier {
    private static final Gson GSON = new Gson();

    private final Map<String, Set<WsContext>> watchers = new ConcurrentHashMap<>();

    @Override
    public void roomChanged(Room room) {
        String message = GSON.toJson(RoomResponse.of(room, connectedTo(room.code())));
        watchersOf(room.code()).forEach(watcher -> watcher.send(message));
    }

    void add(WsContext watcher) {
        watcher.enableAutomaticPings();
        watchers.computeIfAbsent(watcher.pathParam("code"), code -> ConcurrentHashMap.newKeySet()).add(watcher);
    }

    void remove(WsContext watcher) {
        watchers.computeIfPresent(watcher.pathParam("code"), (code, others) -> {
            others.remove(watcher);
            return others.isEmpty() ? null : others;
        });
    }

    boolean isWatched(String code) {
        return watchers.containsKey(code);
    }

    List<String> connectedTo(String code) {
        return watchersOf(code).stream()
                .map(watcher -> watcher.queryParam("player"))
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    private Set<WsContext> watchersOf(String code) {
        return watchers.getOrDefault(code, Set.of());
    }
}