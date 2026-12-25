package software.ulpgc.chess.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomStore;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListRoomsOperationTest {
    private final InMemoryRoomStore roomStore = new InMemoryRoomStore();
    private final ListRoomsOperation operation = new ListRoomsOperation(roomStore);

    private void existingRoom(String code, String host) {
        roomStore.save(new Room("game-" + code, code, new Player("p-" + code, host), null, RoomStatus.WAITING));
    }

    @Test
    void no_waiting_rooms_gives_an_empty_list(){
        Operation.Output output = operation.execute(Map.<String, String>of()::get);
        assertEquals(200, output.status());
        assertEquals("[]", new String(output.result()));
    }

    @Test
    void lists_every_waiting_room() {
        existingRoom("ABC123", "Pepe");
        existingRoom("XYZ789", "Gregorio");
        Operation.Output output = operation.execute(Map.<String, String>of()::get);
        String result = new String(output.result());
        assertTrue(result.contains("ABC123"));
        assertTrue(result.contains("XYZ789"));
    }

    @Test
    void full_rooms_are_not_listed() {
        roomStore.save(new Room("game-1", "FUL123", new Player("p1", "Blanca"), new Player("p2", "Andrés"), RoomStatus.PLAYING));
        Operation.Output output = operation.execute(Map.<String, String>of()::get);
        assertEquals("[]", new String(output.result()));
    }
}
