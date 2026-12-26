package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static software.ulpgc.chess.architecture.model.board.Piece.*;

class PieceMovementTest {
    private final MoveValidator validator = new MoveValidator();

    @Test
    void pawn_can_advance_one_or_two_squares_from_starting_rank() {
        Position position = Position.starting();
        assertTrue(validator.isLegal(position, move("e2", "e3")));
        assertTrue(validator.isLegal(position, move("e2", "e4")));
    }

    @Test
    void pawn_cannot_advance_three_squares() {
        assertFalse(validator.isLegal(Position.starting(), move("e2", "e5")));
    }

    @Test
    void pawn_cannot_move_backwards() {
        Position position = position(Color.White, "e4", WhitePawn);
        assertFalse(validator.isLegal(position, move("e4", "e3")));
    }

    @Test
    void pawn_cannot_advance_into_an_occupied_square() {
        Position position = position(Color.White, "e4", WhitePawn, "e5", BlackPawn);
        assertFalse(validator.isLegal(position, move("e4", "e5")));
    }

    @Test
    void pawn_captures_one_square_diagonally_forward() {
        Position position = position(Color.White, "e4", WhitePawn, "d5", BlackPawn);
        assertTrue(validator.isLegal(position, move("e4", "d5")));
    }

    @Test
    void pawn_cannot_move_diagonally_without_capturing() {
        Position position = position(Color.White, "e4", WhitePawn);
        assertFalse(validator.isLegal(position, move("e4", "d5")));
    }

    @Test
    void black_pawn_moves_towards_rank_one() {
        Position position = position(Color.Black, "e5", BlackPawn);
        assertTrue(validator.isLegal(position, move("e5", "e4")));
        assertFalse(validator.isLegal(position, move("e5", "e6")));
    }

    @Test
    void knight_moves_in_l_shape_and_can_jump() {
        Position position = Position.starting();
        assertTrue(validator.isLegal(position, move("g1", "f3")));
        assertFalse(validator.isLegal(position, move("g1", "g3")));
    }

    @Test
    void bishop_moves_diagonally() {
        Position position = position(Color.White, "c1", WhiteBishop);
        assertTrue(validator.isLegal(position, move("c1", "h6")));
        assertFalse(validator.isLegal(position, move("c1", "c4")));
    }

    @Test
    void rook_moves_in_straight_lines() {
        Position position = position(Color.White, "a1", WhiteRook);
        assertTrue(validator.isLegal(position, move("a1", "a8")));
        assertTrue(validator.isLegal(position, move("a1", "h1")));
        assertFalse(validator.isLegal(position, move("a1", "b2")));
    }

    @Test
    void queen_moves_in_straight_lines_and_diagonals() {
        Position position = position(Color.White, "d1", WhiteQueen);
        assertTrue(validator.isLegal(position, move("d1", "d8")));
        assertTrue(validator.isLegal(position, move("d1", "h5")));
        assertFalse(validator.isLegal(position, move("d1", "e3")));
    }

    @Test
    void king_moves_one_square() {
        Position position = position(Color.White, "e1", WhiteKing);
        assertTrue(validator.isLegal(position, move("e1", "e2")));
        assertFalse(validator.isLegal(position, move("e1", "e3")));
    }

    @Test
    void sliding_pieces_cannot_jump_over_pieces() {
        Position position = Position.starting();
        assertFalse(validator.isLegal(position, move("a1", "a3")));
        assertFalse(validator.isLegal(position, move("c1", "e3")));
        assertFalse(validator.isLegal(position, move("d1", "d3")));
    }

    @Test
    void sliding_pieces_can_capture_an_opponent_piece() {
        Position position = position(Color.White, "a1", WhiteRook, "a7", BlackPawn);
        assertTrue(validator.isLegal(position, move("a1", "a7")));
    }

    @Test
    void no_piece_can_capture_a_piece_of_its_own_color() {
        Position position = position(Color.White, "a1", WhiteRook, "a7", WhitePawn);
        assertFalse(validator.isLegal(position, move("a1", "a7")));
    }

    @Test
    void only_the_side_to_move_can_move() {
        Position position = Position.starting();
        assertFalse(validator.isLegal(position, move("e7", "e5")));
    }

    @Test
    void a_move_needs_a_piece_on_the_origin_square() {
        assertFalse(validator.isLegal(Position.starting(), move("e4", "e5")));
    }

    @Test
    void origin_and_destination_must_be_different() {
        assertFalse(validator.isLegal(Position.starting(), move("e2", "e2")));
    }

    @Test
    void king_can_castle_when_the_path_is_clear() {
        Position position = position(Color.White, "e1", WhiteKing, "h1", WhiteRook, "a1", WhiteRook);
        assertTrue(validator.isLegal(position, move("e1", "g1")));
        assertTrue(validator.isLegal(position, move("e1", "c1")));
    }

    @Test
    void king_cannot_castle_with_pieces_in_between() {
        assertFalse(validator.isLegal(Position.starting(), move("e1", "g1")));
    }

    @Test
    void king_cannot_castle_without_castling_rights() {
        Board board = board("e1", WhiteKing, "h1", WhiteRook);
        Position position = new Position(board, new State(Color.White, Set.of()));
        assertFalse(validator.isLegal(position, move("e1", "g1")));
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }

    private static Position position(Color side, Object... squaresAndPieces) {
        return new Position(board(squaresAndPieces), new State(side, State.starting().castlingRights()));
    }

    private static Board board(Object... squaresAndPieces) {
        Map<Square, Piece> pieces = new HashMap<>();
        for (int i = 0; i < squaresAndPieces.length; i += 2)
            pieces.put(Square.at((String) squaresAndPieces[i]), (Piece) squaresAndPieces[i + 1]);
        return new Board(pieces);
    }
}
