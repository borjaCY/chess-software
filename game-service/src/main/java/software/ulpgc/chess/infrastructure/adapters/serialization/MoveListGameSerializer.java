package software.ulpgc.chess.infrastructure.adapters.serialization;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.MoveNotation;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;

public class MoveListGameSerializer implements GameSerializer, GameDeserializer {
    @Override
    public String serialize(Game game) {
        return MoveNotation.format(game.moves());
    }

    @Override
    public Game deserialize(String data) {
        return MoveNotation.parse(data);
    }
}
