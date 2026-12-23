package software.ulpgc.chess.architecture.ports;

public interface RoomNotifier {
    void publish(String roomCode, String eventHappened, String details);
}
