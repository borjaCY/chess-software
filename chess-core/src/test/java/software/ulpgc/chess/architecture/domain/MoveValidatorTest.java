package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.MoveException;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveValidatorTest {
    private final MoveValidator validator = new MoveValidator();

    @Test
    void same_square_message() {
        assertEquals("Origin and destination are the same square", messageFor("e2", "e2"));
    }

    @Test
    void empty_origin_message() {
        assertEquals("There is no piece on e4", messageFor("e4", "e5"));
    }

    @Test
    void wrong_turn_message() {
        assertEquals("It is White's turn", messageFor("e7", "e5"));
    }

    @Test
    void own_piece_capture_message() {
        assertEquals("You cannot capture your own piece on d2", messageFor("d1", "d2"));
    }

    @Test
    void illegal_piece_movement_message() {
        assertEquals("The knight cannot move from b1 to b3", messageFor("b1", "b3"));
    }

    private String messageFor(String from, String to) {
        Move move = new Move(Square.at(from), Square.at(to));
        return assertThrows(MoveException.class, () -> validator.check(Position.starting(), move)).getMessage();
    }
}
