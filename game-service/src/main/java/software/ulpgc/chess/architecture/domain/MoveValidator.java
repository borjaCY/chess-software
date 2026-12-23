package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.*;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.Observer;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;

public class MoveValidator implements Observer {

    // Las reglas dependen de la posición, así que se crean para la posición que toca en cada momento.
    private List<Rule> rulesFor(Position position) {
        return List.of(
            new DifferentSquareRule(),
            new MovingPieceExistsRule(position),
            new OpponentCaptureRule(position),
            new PieceMovementRule(position)
        );
    }

    public boolean isLegal(Position position, Move move) {
        return rulesFor(position).stream().allMatch(r -> r.isLegal(move));
    }

    @Override
    public void check(Position position, Move move) throws MoveException {
        if (isLegal(position, move)) return;
        throw new MoveException("...");
    }
}
