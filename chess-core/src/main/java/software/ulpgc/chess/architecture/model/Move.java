package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

public record Move(Square from, Square to) {
    public int rankDifference() {
        return Math.abs(to().rankIndex() - from().rankIndex());
    }

    public int fileDifference() {
        return Math.abs(to().fileIndex() - from().fileIndex());
    }

    public boolean isStraight() {
        return isHorizontal() || isVertical();
    }

    public boolean isDiagonal() {
        return fileDifference() == rankDifference();
    }

    public boolean isVertical() {
        return fileDifference() == 0 && rankDifference() > 0;
    }

    public boolean isHorizontal() {
        return rankDifference() == 0 && fileDifference() > 0;
    }

    public boolean isSingleStep() {
        return fileDifference() <= 1 &&
                rankDifference() <= 1;
    }

    public boolean isLShape() {
        return (fileDifference() == 2 && rankDifference() == 1) ||
                (fileDifference() == 1 && rankDifference() == 2);
    }
}
