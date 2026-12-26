package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static software.ulpgc.chess.architecture.model.CastlingRight.*;

class PositionTest {

    @Test
    void next_moves_the_piece_and_changes_the_turn() {
        Position next = Position.starting().next(move("e2", "e4"));
        assertEquals(Optional.empty(), next.board().pieceAt(Square.at("e2")));
        assertEquals(Optional.of(Piece.WhitePawn), next.board().pieceAt(Square.at("e4")));
        assertEquals(Color.Black, next.state().side());
    }

    @Test
    void next_does_not_modify_the_original_position() {
        Position start = Position.starting();
        start.next(move("e2", "e4"));
        assertEquals(Optional.of(Piece.WhitePawn), start.board().pieceAt(Square.at("e2")));
        assertEquals(Color.White, start.state().side());
    }

    @Test
    void castling_also_moves_the_rook() {
        Position position = whiteKingAndRooks().next(move("e1", "g1"));
        assertEquals(Optional.of(Piece.WhiteKing), position.board().pieceAt(Square.at("g1")));
        assertEquals(Optional.of(Piece.WhiteRook), position.board().pieceAt(Square.at("f1")));
        assertEquals(Optional.empty(), position.board().pieceAt(Square.at("h1")));
    }

    @Test
    void queenside_castling_moves_the_rook_to_d1() {
        Position position = whiteKingAndRooks().next(move("e1", "c1"));
        assertEquals(Optional.of(Piece.WhiteKing), position.board().pieceAt(Square.at("c1")));
        assertEquals(Optional.of(Piece.WhiteRook), position.board().pieceAt(Square.at("d1")));
    }

    @Test
    void moving_the_king_loses_both_castling_rights() {
        Position position = whiteKingAndRooks().next(move("e1", "e2"));
        assertEquals(Set.of(BLACK_KING_SIDE, BLACK_QUEEN_SIDE), position.state().castlingRights());
    }

    @Test
    void moving_a_rook_loses_the_castling_right_on_its_side() {
        Position position = whiteKingAndRooks().next(move("h1", "h2"));
        assertEquals(Set.of(WHITE_QUEEN_SIDE, BLACK_KING_SIDE, BLACK_QUEEN_SIDE), position.state().castlingRights());
    }

    @Test
    void capturing_a_rook_on_its_starting_square_removes_that_castling_right() {
        Board board = new Board(Map.of(
                Square.at("e1"), Piece.WhiteKing,
                Square.at("e8"), Piece.BlackKing,
                Square.at("h8"), Piece.BlackRook,
                Square.at("h1"), Piece.WhiteRook));
        Position position = new Position(board, State.starting()).next(move("h1", "h8"));
        assertFalse(position.state().castlingRights().contains(BLACK_KING_SIDE));
    }

    private static Position whiteKingAndRooks() {
        Board board = new Board(Map.of(
                Square.at("e1"), Piece.WhiteKing,
                Square.at("a1"), Piece.WhiteRook,
                Square.at("h1"), Piece.WhiteRook));
        return new Position(board, State.starting());
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }
}
