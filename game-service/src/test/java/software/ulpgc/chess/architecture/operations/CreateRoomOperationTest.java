package software.ulpgc.chess.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomStore;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateRoomOperationTest {
    private final InMemoryRoomStore roomStore = new InMemoryRoomStore();
    private final CreateRoomOperation operation = new CreateRoomOperation(new FakeGameStore(), roomStore);

    @Test
    void creates_a_room_waiting_for_an_opponent() {
        Operation.Output output = operation.execute(Map.of("playerName", "Borja")::get);

        assertEquals(201, output.status());
        assertTrue(new String(output.result()).contains("\"color\":\"WHITE\""));
        assertEquals(1, roomStore.waitingRooms().size());
    }

    @Test
    void missing_player_name_is_rejected() {
        Operation.Output output = operation.execute(Map.<String, String>of()::get);
        assertEquals(400, output.status());
        assertEquals(0, roomStore.waitingRooms().size());
    }

    @Test
    void blank_player_name_is_rejected() {
        Operation.Output output = operation.execute(Map.of("playerName", "    ")::get);
        assertEquals(400, output.status());
        assertEquals(0, roomStore.waitingRooms().size());
    }
}