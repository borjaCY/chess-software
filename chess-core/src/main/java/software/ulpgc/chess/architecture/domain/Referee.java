package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

public class Referee {
    private final MoveValidator validator = new MoveValidator();

    public Result resultOf(Position position) {
        if (hasLegalMove(position)) return Result.ONGOING;
        Color side = position.state().side();
        if (!new Attacks(position).isKingInCheck(side)) return Result.DRAW;
        return side == Color.White ? Result.BLACK_WINS : Result.WHITE_WINS;
    }

    private boolean hasLegalMove(Position position) {
        for (Square from : squares())
            if (isOwnPiece(position, from))
                for (Square to : squares())
                    if (validator.isLegal(position, new Move(from, to))) return true;
        return false;
    }

    private static boolean isOwnPiece(Position position, Square square) {
        return position.board().pieceAt(square).map(piece -> piece.color() == position.state().side()).orElse(false);
    }

    private static Square[] squares() {
        Square[] squares = new Square[64];
        for (int index = 0; index < 64; index++) squares[index] = Square.at(index % 8, index / 8);
        return squares;
    }
}
