package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

public record Position(Board board, State state) {
    public static Position starting() {
        return new Position(Board.starting(), State.starting());
    }

    public boolean canCastleKingSide() {
        return false;
    }

    public boolean canCastleQueenside() {
        return false;
    }

    public boolean isInCheck() {
        return false;
    }

    public boolean isSquareAttacked(Square crossedSquare) {
        return false;
    }
}
