package software.ulpgc.chess.infrastructure.adapters.notification;

import io.javalin.websocket.WsContext;
import software.ulpgc.chess.architecture.ports.RoomNotifier;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WebSocketRoomNotifier implements RoomNotifier {
    private final Map<String, Set<WsContext>> listeners = new ConcurrentHashMap<>();

    public void join(String roomCode, WsContext context) {
        listeners.computeIfAbsent(roomCode, code -> ConcurrentHashMap.newKeySet()).add(context);
    }

    public void leave(String roomCode, WsContext context) {
        Set<WsContext> contexts = listeners.get(roomCode);
        if (contexts != null) contexts.remove(context);
    }

    @Override
    public void publish(String roomCode, String eventHappened, String details) {
        String message = "{\"event\":\"" + eventHappened + "\",\"details\":" + details + "}";
        listeners.getOrDefault(roomCode, Set.of()).forEach(context -> context.send(message));
    }
}