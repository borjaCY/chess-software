package software.ulpgc.chess.client.architecture.ports;

import software.ulpgc.chess.client.architecture.model.Session;
import software.ulpgc.chess.client.architecture.model.WaitingRoom;

import java.util.List;

public interface ChessService {
    Session createRoom(String playerName);
    Session joinRoom(String roomCode, String playerName);
    List<WaitingRoom> waitingRooms();
    void move(Session session, String from, String to);
    String moves(String gameId);
    void listen(String roomCode, Listener listener);

    interface Listener {
        void on(String event, String details);
    }
}
