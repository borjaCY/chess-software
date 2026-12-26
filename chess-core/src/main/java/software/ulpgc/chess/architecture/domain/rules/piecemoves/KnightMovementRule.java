package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class KnightMovementRule implements Rule {
    private final Position position;

    public KnightMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isMovingKnight(move) && move.isLShape();
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private boolean isMovingKnight(Move move) {
        return position.board().pieceAt(move.from()).get().isKnight();
    }
}

