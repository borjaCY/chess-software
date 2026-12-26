package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.EnumSet;
import java.util.Set;

import static software.ulpgc.chess.architecture.model.CastlingRight.*;

public record Position(Board board, State state) {
    public static Position starting() {
        return new Position(Board.starting(), State.starting());
    }

    public Position next(Move move) {
        Piece piece = board.pieceAt(move.from()).orElseThrow();
        Board nextBoard = board.next(move.from(), move.to());
        if (isCastling(piece, move)) nextBoard = moveCastlingRook(nextBoard, move);
        State nextState = new State(state.side().opposite(), remainingCastlingRights(piece, move));
        return new Position(nextBoard, nextState);
    }

    private static boolean isCastling(Piece piece, Move move) {
        return piece.isKing() && move.isHorizontal() && move.fileDifference() == 2;
    }

    private static Board moveCastlingRook(Board board, Move move) {
        boolean kingSide = move.to().fileIndex() > move.from().fileIndex();
        int rank = move.from().rankIndex();
        Square rookFrom = Square.at(kingSide ? 7 : 0, rank);
        Square rookTo = Square.at(kingSide ? 5 : 3, rank);
        return board.next(rookFrom, rookTo);
    }

    private Set<CastlingRight> remainingCastlingRights(Piece piece, Move move) {
        Set<CastlingRight> rights = state.castlingRights().isEmpty()
                ? EnumSet.noneOf(CastlingRight.class)
                : EnumSet.copyOf(state.castlingRights());
        if (piece == Piece.WhiteKing) rights.removeAll(Set.of(WHITE_KING_SIDE, WHITE_QUEEN_SIDE));
        if (piece == Piece.BlackKing) rights.removeAll(Set.of(BLACK_KING_SIDE, BLACK_QUEEN_SIDE));
        for (Square square : Set.of(move.from(), move.to())) removeRightOfRookAt(square, rights);
        return Set.copyOf(rights);
    }

    private static void removeRightOfRookAt(Square square, Set<CastlingRight> rights) {
        switch (square.value()) {
            case "h1" -> rights.remove(WHITE_KING_SIDE);
            case "a1" -> rights.remove(WHITE_QUEEN_SIDE);
            case "h8" -> rights.remove(BLACK_KING_SIDE);
            case "a8" -> rights.remove(BLACK_QUEEN_SIDE);
            default -> { }
        }
    }

    public boolean canCastleKingSide() {
        return state.castlingRights().contains(state.side() == Color.White ? WHITE_KING_SIDE : BLACK_KING_SIDE);
    }

    public boolean canCastleQueenside() {
        return state.castlingRights().contains(state.side() == Color.White ? WHITE_QUEEN_SIDE : BLACK_QUEEN_SIDE);
    }

    public boolean isInCheck() {
        return false;
    }

    public boolean isSquareAttacked(Square crossedSquare) {
        return false;
    }
}
