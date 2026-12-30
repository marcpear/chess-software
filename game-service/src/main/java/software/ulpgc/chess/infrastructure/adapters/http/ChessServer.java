package software.ulpgc.chess.infrastructure.adapters.http;

import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.json.JavalinGson;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.NotYourTurnException;
import software.ulpgc.chess.architecture.model.RoomFullException;
import software.ulpgc.chess.architecture.model.RoomNotFoundException;
import software.ulpgc.chess.architecture.model.NotAPlayerException;

import java.util.Map;

public class ChessServer {

    public static Javalin create(RoomController rooms) {
        return Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> rule.anyHost()));
            config.jsonMapper(new JavalinGson());
            addRoutes(config, rooms);
            addErrors(config);
        });
    }

    private static void addRoutes(JavalinConfig config, RoomController rooms) {
        config.routes.post("/rooms", rooms::create);
        config.routes.get("/rooms", rooms::listWaiting);
        config.routes.get("/rooms/{code}", rooms::get);
        config.routes.get("/rooms/{code}/positions", rooms::positions);
        config.routes.post("/rooms/{code}/join", rooms::join);
        config.routes.post("/rooms/{code}/moves", rooms::move);
        config.routes.post("/rooms/{code}/resign", rooms::resign);
        config.routes.post("/rooms/{code}/draw", rooms::offerDraw);
        config.routes.ws("/ws/rooms/{code}", socket -> {
            socket.onConnect(rooms::watch);
            socket.onClose(rooms::unwatch);
        });
    }

    private static void addErrors(JavalinConfig config) {
        addError(config, JsonParseException.class, 400);
        addError(config, IllegalArgumentException.class, 400);
        addError(config, NotYourTurnException.class, 403);
        addError(config, NotAPlayerException.class, 403);
        addError(config, RoomNotFoundException.class, 404);
        addError(config, RoomFullException.class, 409);
        addError(config, IllegalStateException.class, 409);
        addError(config, MoveException.class, 422);
    }

    private static <E extends Exception> void addError(JavalinConfig config, Class<E> type, int status) {
        config.routes.exception(type, (error, context) ->
                context.status(status).json(Map.of("error", String.valueOf(error.getMessage()))));
    }


}