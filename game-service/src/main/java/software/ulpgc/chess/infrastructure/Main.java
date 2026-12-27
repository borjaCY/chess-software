package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.operations.*;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.notification.WebSocketRoomNotifier;
import software.ulpgc.chess.infrastructure.adapters.persistence.SqliteGameStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.SqliteRoomStore;
import software.ulpgc.chess.infrastructure.adapters.serialization.MoveListGameSerializer;

public class Main {
    private static final String DATABASE = "jdbc:sqlite:" + setting("CHESS_DB", "chess.db");
    private static final GameStore store = new SqliteGameStore(DATABASE);
    private static final RoomStore roomStore = new SqliteRoomStore(DATABASE);
    private static final WebSocketRoomNotifier notifier = new WebSocketRoomNotifier();
    private static final MoveListGameSerializer serializer = new MoveListGameSerializer();

    static void main() {
        Javalin.create(Main::init).start(Integer.parseInt(setting("CHESS_PORT", "8080")));
    }

    private static void init(JavalinConfig config) {
        config.routes.get("/", c->execute(c, new RetrieveGameOperation(store)));
        config.routes.post("/", c->execute(c, new CreateGameOperation(store)));
        config.routes.get("/rooms", c->execute(c, new ListRoomsOperation(roomStore)));
        config.routes.post("/rooms", c->execute(c, new CreateRoomOperation(store, roomStore)));
        config.routes.post("/rooms/{roomCode}/join", c->execute(c, new JoinRoomOperation(roomStore, notifier)));
        config.routes.post("/rooms/{roomCode}/moves", c->execute(c, new AddMoveOperation(roomStore, store, serializer, serializer, notifier)));
        config.routes.ws("/rooms/{roomCode}/events", ws -> {
            ws.onConnect(ctx -> notifier.join(ctx.pathParam("roomCode"), ctx));
            ws.onClose(ctx -> notifier.leave(ctx.pathParam("roomCode"), ctx));
        });
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = run(context, operation);
        context.contentType("application/json");
        context.result(output.result());
        context.status(output.status());
    }

    private static Operation.Output run(Context context, Operation operation) {
        try {
            return operation.execute(new JavalinContextInput(context));
        } catch (Exception e) {
            return Operation.Output.error(500, "INTERNAL_ERROR", "Unexpected server error");
        }
    }

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
