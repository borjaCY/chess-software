package software.ulpgc.chess.client.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.client.architecture.model.ChessServiceException;
import software.ulpgc.chess.client.architecture.model.Session;
import software.ulpgc.chess.client.architecture.model.WaitingRoom;
import software.ulpgc.chess.client.architecture.ports.ChessService;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class HttpChessService implements ChessService {
    private final String baseUrl;
    private final HttpClient client = HttpClient.newHttpClient();
    private final List<WebSocket> sockets = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService pinger = Executors.newSingleThreadScheduledExecutor(HttpChessService::daemon);

    public HttpChessService(String baseUrl) {
        this.baseUrl = baseUrl;
        pinger.scheduleAtFixedRate(this::ping, 15, 15, TimeUnit.SECONDS);
    }

    @Override
    public Session createRoom(String playerName) {
        return sessionFrom(post("/rooms?playerName=" + encode(playerName)));
    }

    @Override
    public Session joinRoom(String roomCode, String playerName) {
        return sessionFrom(post("/rooms/" + encode(roomCode) + "/join?playerName=" + encode(playerName)));
    }

    @Override
    public List<WaitingRoom> waitingRooms() {
        List<WaitingRoom> rooms = new ArrayList<>();
        for (JsonElement element : JsonParser.parseString(get("/rooms")).getAsJsonArray()) {
            JsonObject room = element.getAsJsonObject();
            rooms.add(new WaitingRoom(room.get("roomCode").getAsString(), room.get("host").getAsString()));
        }
        return rooms;
    }

    @Override
    public void move(Session session, String from, String to) {
        post("/rooms/" + encode(session.roomCode()) + "/moves?playerId=" + encode(session.playerId())
                + "&from=" + encode(from) + "&to=" + encode(to));
    }

    @Override
    public String moves(String gameId) {
        return get("/?id=" + encode(gameId));
    }

    @Override
    public void listen(String roomCode, Listener listener) {
        URI uri = URI.create(baseUrl.replaceFirst("^http", "ws") + "/rooms/" + encode(roomCode) + "/events");
        sockets.add(client.newWebSocketBuilder().buildAsync(uri, new EventListener(listener)).join());
    }

    private void ping() {
        sockets.forEach(socket -> socket.sendPing(ByteBuffer.allocate(0)));
    }

    private static Thread daemon(Runnable task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        return thread;
    }

    private String get(String path) {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build());
    }

    private String post(String path) {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path)).POST(HttpRequest.BodyPublishers.noBody()).build());
    }

    private String send(HttpRequest request) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) throw new ChessServiceException(errorIn(response));
            return response.body();
        } catch (IOException e) {
            throw new ChessServiceException("Cannot reach the server");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ChessServiceException("Request interrupted");
        }
    }

    private static String errorIn(HttpResponse<String> response) {
        try {
            return JsonParser.parseString(response.body()).getAsJsonObject().get("message").getAsString();
        } catch (RuntimeException e) {
            return "Server error " + response.statusCode();
        }
    }

    private static Session sessionFrom(String body) {
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        return new Session(
                json.get("roomCode").getAsString(),
                json.get("gameId").getAsString(),
                json.get("playerId").getAsString(),
                json.get("color").getAsString().equals("WHITE") ? Color.White : Color.Black);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static class EventListener implements WebSocket.Listener {
        private final Listener listener;
        private final StringBuilder buffer = new StringBuilder();

        EventListener(Listener listener) {
            this.listener = listener;
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                JsonObject message = JsonParser.parseString(buffer.toString()).getAsJsonObject();
                buffer.setLength(0);
                listener.on(message.get("event").getAsString(), message.get("details").toString());
            }
            webSocket.request(1);
            return null;
        }
    }
}
