package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.GameSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;

public class AddMoveOperation implements Operation {
    private final Game game;
    private final GameStore store;
    private final GameSerializer serializer;

    public AddMoveOperation(Game game, GameStore store, GameSerializer serializer) {
        this.game = game;
        this.store = store;
        this.serializer = serializer;
    }


    @Override
    public Output execute(Input input) {
        Move move = new Move(fromIn(input), toIn(input));
        game.add(new MoveValidator(game.position()));
        try {
            store.save(input.get("id"), serializer.serialize(game.add(move)));
            return output();
        }
        catch (MoveException e) {
            return output();
        }
    }

    private Output output() {
        return null;
    }

    private static Square toIn(Input input) {
        return Square.at(input.get("to"));
    }

    private static Square fromIn(Input input) {
        return Square.at(input.get("from"));
    }

}
