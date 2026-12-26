package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

import java.util.Optional;

public class OpponentCaptureRule implements Rule {
    private final Position position;

    public OpponentCaptureRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        Optional<Piece> piece = pieceToCapture(move);
        return piece.isEmpty() || piece.get().color() != sideToMove();
    }

    private Optional<Piece> pieceToCapture(Move move) {
        return position.board().pieceAt(move.to());
    }

    private Color sideToMove() {
        return position.state().side();
    }
}
