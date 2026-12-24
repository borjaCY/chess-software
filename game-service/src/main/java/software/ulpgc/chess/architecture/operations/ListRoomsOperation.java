package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.List;
import java.util.stream.Collectors;

public class ListRoomsOperation implements Operation {
    private final RoomStore roomStore;

    public ListRoomsOperation(RoomStore roomStore) {
        this.roomStore = roomStore;
    }

    @Override
    public Output execute(Input input) {
        List<Room> roomsAvailable = roomStore.waitingRooms();
        String json = roomsAvailable.stream()
                .map(room -> "{\"roomCode\":\"" + room.code() + "\",\"host\":\"" + room.whitePlayer().name() + "\"}")
                .collect(Collectors.joining(",", "[", "]"));
        return output(200, json);
    }
    private static Output output(int status, String result) {
        return new Output() {
            @Override
            public int status() {
                return status;
            }

            @Override
            public byte[] result() {
                return result.getBytes();
            }
        };
    }
}
