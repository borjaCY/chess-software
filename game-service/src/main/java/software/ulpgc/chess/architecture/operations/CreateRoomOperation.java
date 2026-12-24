package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class CreateRoomOperation implements Operation {
    private final GameStore gameStore;
    private final RoomStore roomStore;
    public CreateRoomOperation(GameStore gameStore, RoomStore roomStore) {
        this.gameStore = gameStore;
        this.roomStore = roomStore;
    }

    @Override
    public Output execute(Input input) {
        String playerName = input.get("playerName");
        if(playerName == null || playerName.isBlank()) return output(400, "{\"error\":\"MISSING_DATA\",\"message\":\"playerName is required\"}");
        Player player = new Player(UUID.randomUUID().toString(), playerName);
        String gameId = UUID.randomUUID().toString();
        gameStore.save(gameId, "");
        Room room = new Room(gameId, newRoomCode(), player, null, RoomStatus.WAITING);
        roomStore.save(room);
        return output(201, "{\"roomCode\":\"" + room.code() + "\",\"gameId\":\"" + gameId
                + "\",\"playerId\":\"" + player.id() + "\",\"color\":\"WHITE\"}");
    }
    private static String newRoomCode() {
        String characters = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++)
            code.append(characters.charAt(ThreadLocalRandom.current().nextInt(characters.length())));
        return code.toString();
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
