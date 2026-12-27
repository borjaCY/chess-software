package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.Referee;
import software.ulpgc.chess.architecture.domain.Result;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.RoomStatus;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.RoomNotifier;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.Optional;

public class AddMoveOperation implements Operation {
    private final RoomStore roomStore;
    private final GameStore gameStore;
    private final GameSerializer serializer;
    private final GameDeserializer deserializer;
    private final RoomNotifier notifier;

    public AddMoveOperation(RoomStore roomStore, GameStore gameStore, GameSerializer serializer, GameDeserializer deserializer, RoomNotifier notifier) {
        this.roomStore = roomStore;
        this.gameStore = gameStore;
        this.serializer = serializer;
        this.deserializer = deserializer;
        this.notifier = notifier;
    }

    @Override
    public Output execute(Input input) {
        String roomCode = input.get("roomCode");
        String playerId = input.get("playerId");
        String from = input.get("from");
        String to = input.get("to");
        if (roomCode == null || playerId == null || !isSquare(from) || !isSquare(to)) return Output.error(400, "MISSING_DATA", "roomCode, playerId, from and to are required");
        Optional<Room> found = roomStore.find(roomCode);
        if (found.isEmpty()) return Output.error(404, "ROOM_NOT_FOUND", "Room does not exist");
        Room room = found.get();
        if (room.status() == RoomStatus.FINISHED) return Output.error(409, "GAME_FINISHED", "The game is over");
        if (room.status() != RoomStatus.PLAYING) return Output.error(409, "GAME_NOT_STARTED", "Waiting for an opponent");
        Optional<Color> color = colorOf(room, playerId);
        if (color.isEmpty()) return Output.error(403, "NOT_IN_ROOM", "Player is not in this room");
        Game game = deserializer.deserialize(gameStore.load(room.gameId()));
        if (game.position().state().side() != color.get()) return Output.error(403, "NOT_YOUR_TURN", "It is not your turn");
        try {
            game.add(new MoveValidator()).add(new Move(Square.at(from), Square.at(to)));
        } catch (MoveException e) {
            return Output.error(400, "ILLEGAL_MOVE", e.getMessage());
        }
        gameStore.save(room.gameId(), serializer.serialize(game));
        String move = "{\"from\":\"" + from + "\",\"to\":\"" + to + "\"}";
        notifier.publish(roomCode, "MOVE_MADE", move);
        Result result = new Referee().resultOf(game.position());
        if (result != Result.ONGOING) finish(room, result);
        return Output.of(200, move);
    }

    private void finish(Room room, Result result) {
        roomStore.save(new Room(room.gameId(), room.code(), room.whitePlayer(), room.blackPlayer(), RoomStatus.FINISHED));
        notifier.publish(room.code(), "GAME_OVER", "{\"result\":\"" + result + "\"}");
    }

    private static boolean isSquare(String value) {
        return value != null && value.matches("[a-h][1-8]");
    }

    private static Optional<Color> colorOf(Room room, String playerId) {
        if (room.whitePlayer().id().equals(playerId)) return Optional.of(Color.White);
        if (room.isFull() && room.blackPlayer().id().equals(playerId)) return Optional.of(Color.Black);
        return Optional.empty();
    }
}