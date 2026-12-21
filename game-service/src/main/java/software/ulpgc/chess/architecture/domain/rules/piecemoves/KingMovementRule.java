package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class KingMovementRule implements Rule {
    private final Position position;

    public KingMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isMovingKing(move) && move.isSingleStep();
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private boolean isMovingKing(Move move) {
        return position.board().pieceAt(move.from()).get().isKing();
    }
}

