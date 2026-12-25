package software.ulpgc.chess.architecture.operations;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomStore;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Map;

class JoinRoomOperationTest {
    private final InMemoryRoomStore roomStore = new InMemoryRoomStore();
    private final FakeRoomNotifier notifier = new FakeRoomNotifier();
    private final JoinRoomOperation operation = new JoinRoomOperation(roomStore, notifier);

    private String existingRoom() {
        Room room = new Room("game-1", "ABC123", new Player("p1", "Borja"), null, RoomStatus.WAITING);
        roomStore.save(room);
        return room.code();
    }

    @Test
    void joins_a_waiting_room_as_black() {
        existingRoom();
        Operation.Output output = operation.execute(Map.of("roomCode", "ABC123", "playerName", "Ana")::get);
        assertEquals(200, output.status());
        assertTrue(new String(output.result()).contains("\"color\":\"BLACK\""));
        assertEquals("Ana", roomStore.find("ABC123").get().blackPlayer().name());
    }

    @Test
    void notifies_the_room_when_someone_joins(){
        existingRoom();
        Operation.Output output = operation.execute(Map.of("roomCode", "ABC123", "playerName", "Ana")::get);
        assertEquals(200, output.status());
        assertTrue(notifier.events.contains("PLAYER_JOINED"));
        assertEquals("Ana", roomStore.find("ABC123").get().blackPlayer().name());
    }

    @Test
    void a_full_room_cannot_be_joined(){
        existingRoom();
        Operation.Output output = operation.execute(Map.of("roomCode", "ABC123", "playerName", "Ana")::get);
        Operation.Output output2 = operation.execute(Map.of("roomCode", "ABC123", "playerName", "Luis")::get);
        assertEquals(200, output.status());
        assertEquals(409, output2.status());
        assertTrue(notifier.events.contains("PLAYER_JOINED"));
        assertEquals("Ana", roomStore.find("ABC123").get().blackPlayer().name());
    }

    @Test
    void a_room_that_does_not_exist_cannot_be_joined(){
        Operation.Output output = operation.execute(Map.of("roomCode", "ZZZZZZ", "playerName", "Ana")::get);
        assertEquals(404, output.status());
    }

    @Test
    void missing_data_is_rejected(){
        Operation.Output output = operation.execute(Map.<String, String>of()::get);
        assertEquals(400, output.status());
    }
}