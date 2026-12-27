package software.ulpgc.chess.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.infrastructure.adapters.persistence.InMemoryRoomStore;
import software.ulpgc.chess.infrastructure.adapters.serialization.MoveListGameSerializer;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddMoveOperationTest {
    private final InMemoryRoomStore roomStore = new InMemoryRoomStore();
    private final FakeGameStore gameStore = new FakeGameStore();
    private final MoveListGameSerializer serializer = new MoveListGameSerializer();
    private final FakeRoomNotifier notifier = new FakeRoomNotifier();
    private final AddMoveOperation operation = new AddMoveOperation(roomStore, gameStore, serializer, serializer, notifier);

    private void startedGame() {
        roomStore.save(new Room("game-1", "ABC123", new Player("white", "Ana"), new Player("black", "Luis"), RoomStatus.PLAYING));
        gameStore.save("game-1", "");
    }

    private Operation.Output move(String playerId, String from, String to) {
        return operation.execute(Map.of("roomCode", "ABC123", "playerId", playerId, "from", from, "to", to)::get);
    }

    @Test
    void white_can_make_the_first_move() {
        startedGame();
        Operation.Output output = move("white", "e2", "e4");
        assertEquals(200, output.status());
        assertEquals("e2e4", gameStore.load("game-1"));
        assertTrue(notifier.events.contains("MOVE_MADE"));
    }

    @Test
    void black_cannot_move_first() {
        startedGame();
        Operation.Output output = move("black", "e7", "e5");
        assertEquals(403, output.status());
        assertEquals("", gameStore.load("game-1"));
    }

    @Test
    void players_take_turns() {
        startedGame();
        move("white", "e2", "e4");
        Operation.Output output = move("black", "e7", "e5");
        assertEquals(200, output.status());
        assertEquals("e2e4 e7e5", gameStore.load("game-1"));
    }

    @Test
    void an_illegal_move_is_rejected(){
        startedGame();
        Operation.Output output = move("white", "e2", "e5");
        assertEquals(400, output.status());
        assertEquals("", gameStore.load("game-1"));
    }


    @Test
    void a_stranger_cannot_move(){
        startedGame();
        Operation.Output output = move("someone", "e2", "e4");
        assertEquals(403, output.status());

    }

    @Test
    void a_game_without_opponent_cannot_start(){
        roomStore.save(new Room("game-1", "ABC123", new Player("white", "Ana"), null, RoomStatus.WAITING));
        gameStore.save("game-1", "");
        Operation.Output output = move("white", "e2", "e4");
        assertEquals(409, output.status());
    }

    @Test
    void checkmate_finishes_the_game() {
        startedGame();
        move("white", "f2", "f3");
        move("black", "e7", "e5");
        move("white", "g2", "g4");
        move("black", "d8", "h4");
        assertTrue(notifier.events.contains("GAME_OVER"));
        assertEquals(RoomStatus.FINISHED, roomStore.find("ABC123").get().status());
        assertEquals(409, move("white", "a2", "a3").status());
    }
}
