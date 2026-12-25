package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.ports.RoomNotifier;

import java.util.ArrayList;
import java.util.List;

public class FakeRoomNotifier implements RoomNotifier {
    public final List<String> events = new ArrayList<>();

    @Override
    public void publish(String roomCode, String eventHappened, String details) {
        events.add(eventHappened);
    }
}