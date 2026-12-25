package software.ulpgc.chess.infrastructure.adapters.serialization;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.GameDeserializer;
import software.ulpgc.chess.architecture.ports.GameSerializer;

import java.util.stream.Collectors;

public class MoveListGameSerializer implements GameSerializer, GameDeserializer {
    @Override
    public String serialize(Game game) {
        return game.moves().stream()
                .map(move -> move.from().value() + move.to().value())
                .collect(Collectors.joining(" "));
    }

    @Override
    public Game deserialize(String data) {
        Game game = new Game();
        for (String move : data.split(" ")) {
            if (move.isBlank()) continue;
            add(game, new Move(Square.at(move.substring(0, 2)), Square.at(move.substring(2, 4))));
        }
        return game;
    }

    private static void add(Game game, Move move) {
        try {
            game.add(move);
        } catch (MoveException e) {
            throw new IllegalStateException(e);
        }
    }
}