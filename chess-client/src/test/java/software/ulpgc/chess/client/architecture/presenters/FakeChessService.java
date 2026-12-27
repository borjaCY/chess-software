package software.ulpgc.chess.client.architecture.presenters;

import software.ulpgc.chess.client.architecture.model.ChessServiceException;
import software.ulpgc.chess.client.architecture.model.Session;
import software.ulpgc.chess.client.architecture.model.WaitingRoom;
import software.ulpgc.chess.client.architecture.ports.ChessService;

import java.util.List;

public class FakeChessService implements ChessService {
    public String moves = "";
    public String rejection = null;
    public Listener listener;

    @Override
    public Session createRoom(String playerName) {
        return null;
    }

    @Override
    public Session joinRoom(String roomCode, String playerName) {
        return null;
    }

    @Override
    public List<WaitingRoom> waitingRooms() {
        return List.of();
    }

    @Override
    public void move(Session session, String from, String to) {
        if (rejection != null) throw new ChessServiceException(rejection);
        moves = (moves + " " + from + to).trim();
    }

    @Override
    public String moves(String gameId) {
        return moves;
    }

    @Override
    public void listen(String roomCode, Listener listener) {
        this.listener = listener;
    }
}
