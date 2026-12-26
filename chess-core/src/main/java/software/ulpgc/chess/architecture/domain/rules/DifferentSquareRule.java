package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;

public class DifferentSquareRule implements Rule {
    @Override
    public boolean isLegal(Move move) {
        return !move.from().equals(move.to());
    }
}
