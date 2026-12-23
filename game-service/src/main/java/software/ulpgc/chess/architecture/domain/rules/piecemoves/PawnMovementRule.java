package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

public class PawnMovementRule implements Rule {
    private final Position position;

    public PawnMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isMovingPawn(move) && (isSingleAdvance(move) || isDoubleAdvance(move) || isCapture(move));
    }

    private boolean isSingleAdvance(Move move) {
        return move.isVertical() &&
                move.rankDifference() == 1 &&
                directionOf(move) == directionOf(side()) &&
                isDestinationEmpty(move);
    }

    private boolean isDoubleAdvance(Move move) {
        return move.isVertical() &&
                isAtStartingRank(move) &&
                move.rankDifference() == 2 &&
                directionOf(move) == directionOf(side()) &&
                isPathClear(move) &&
                isDestinationEmpty(move);
    }

    // Captura: una casilla en diagonal hacia delante, con una pieza rival en el destino.
    private boolean isCapture(Move move) {
        return move.fileDifference() == 1 &&
                move.rankDifference() == 1 &&
                directionOf(move) == directionOf(side()) &&
                hasEnemyPieceAtDestination(move);
    }

    private int directionOf(Color side) {
        return side == Color.White ? 1 : -1;
    }

    private Color side() {
        return position.state().side();
    }

    // Hacia dónde va el movimiento: +1 hacia la fila 8, -1 hacia la fila 1.
    private int directionOf(Move move) {
        return Integer.signum(move.to().rankIndex() - move.from().rankIndex());
    }

    private boolean isAtStartingRank(Move move) {
        int startingRank = pawnAtOrigin(move).isWhite() ? 1 : 6;
        return move.from().rankIndex() == startingRank;
    }

    private boolean isDestinationEmpty(Move move) {
        return position.board().pieceAt(move.to()).isEmpty();
    }

    private boolean hasEnemyPieceAtDestination(Move move) {
        return position.board().pieceAt(move.to())
                .map(target -> target.isWhite() != pawnAtOrigin(move).isWhite())
                .orElse(false);
    }

    private boolean isPathClear(Move move) {
        return position.board().isPathClear(move.from(), move.to());
    }

    private boolean isMovingPawn(Move move) {
        return position.board().pieceAt(move.from()).map(Piece::isPawn).orElse(false);
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private Piece pawnAtOrigin(Move move) {
        return position.board().pieceAt(move.from()).get();
    }
}

