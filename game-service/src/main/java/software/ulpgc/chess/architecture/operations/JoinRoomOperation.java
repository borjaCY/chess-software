package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.Optional;
import java.util.UUID;

public class JoinRoomOperation implements Operation {
    private final RoomStore roomStore;
    private final RoomNotifier roomNotifier;
    public JoinRoomOperation(RoomStore roomStore, RoomNotifier roomNotifier) {
        this.roomStore = roomStore;
        this.roomNotifier = roomNotifier;
    }

    @Override
    public Output execute(Input input) {
        String roomCode = input.get("roomCode");
        String playerName = input.get("playerName");
        if(roomCode == null || roomCode.isBlank() || playerName == null || playerName.isBlank()) return Output.of(400, "{\"error\":\"MISSING_DATA\",\"message\":\"roomCode and playerName are required\"}");
        Optional<Room> found = roomStore.find(roomCode);
        if (found.isEmpty()) return Output.of(404, "{\"error\":\"ROOM_NOT_FOUND\",\"message\":\"Room does not exist\"}");
        Room room = found.get();
        if (room.isFull()) return Output.of(409, "{\"error\":\"ROOM_FULL\",\"message\":\"Room is full\"}");
        Player blackPlayer = new Player(UUID.randomUUID().toString(),  playerName);
        Room joined = new Room(room.gameId(), room.code(), room.whitePlayer(), blackPlayer, RoomStatus.PLAYING);
        roomStore.save(joined);
        roomNotifier.publish(roomCode, "PLAYER_JOINED", "{\"name\":\"" + playerName + "\"}");
        return Output.of(200, "{\"roomCode\":\"" + joined.code() + "\",\"gameId\":\"" + joined.gameId()
                + "\",\"playerId\":\"" + blackPlayer.id() + "\",\"color\":\"BLACK\"}");
    }


}
