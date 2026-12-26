package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

import java.util.Optional;

public class MovingPieceExistsRule implements Rule {
    private final Position position;

    public MovingPieceExistsRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        Color side = position.state().side();
        Optional<Piece> piece = position.board().pieceAt(move.from());
        return piece.isPresent() && piece.get().color().equals(side);
    }
}
