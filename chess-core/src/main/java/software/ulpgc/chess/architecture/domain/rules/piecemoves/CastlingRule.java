package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Attacks;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Square;

public class CastlingRule implements Rule {
    private final Position position;

    public CastlingRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isCastlingMove(move)
                && hasCastlingRights(move)
                && isPathClear(move)
                && !isKingInCheck()
                && !passesThroughAttackedSquare(move);
    }

    private boolean isCastlingMove(Move move) {
        return isMovingKing(move)
                && move.isHorizontal()
                && move.fileDifference() == 2;
    }

    private boolean hasCastlingRights(Move move) {
        return isKingside(move)
                ? position.canCastleKingSide()
                : position.canCastleQueenside();
    }

    private boolean isPathClear(Move move) {
        Square rookSquare = rookSquareFor(move);
        return position.board().isPathClear(move.from(), rookSquare);
    }

    private boolean isKingInCheck() {
        return new Attacks(position).isKingInCheck(position.state().side());
    }

    private boolean passesThroughAttackedSquare(Move move) {
        Square crossedSquare = crossedSquareFor(move);
        return new Attacks(position).isAttacked(crossedSquare, position.state().side().opposite());
    }

    private boolean isKingside(Move move) {
        return move.to().fileIndex() > move.from().fileIndex();
    }

    private Square crossedSquareFor(Move move) {
        int step = isKingside(move) ? 1 : -1;
        return Square.at(move.from().fileIndex() + step, move.from().rankIndex());
    }

    private Square rookSquareFor(Move move) {
        int rookFile = isKingside(move) ? 7 : 0;
        return Square.at(rookFile, move.from().rankIndex());
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private boolean isMovingKing(Move move) {
        return position.board().pieceAt(move.from()).get().isKing();
    }
}
