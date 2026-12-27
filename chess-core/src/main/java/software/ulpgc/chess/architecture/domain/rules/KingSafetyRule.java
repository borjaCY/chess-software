package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Attacks;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;

public class KingSafetyRule implements Rule {
    private final Position position;

    public KingSafetyRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        Color mover = position.board().pieceAt(move.from()).orElseThrow().color();
        return !new Attacks(position.next(move)).isKingInCheck(mover);
    }
}
