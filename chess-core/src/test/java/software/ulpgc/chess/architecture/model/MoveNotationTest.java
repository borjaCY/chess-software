package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MoveNotationTest {

    @Test
    void moves_are_written_as_squares_separated_by_spaces() {
        List<Move> moves = List.of(new Move(Square.at("e2"), Square.at("e4")), new Move(Square.at("e7"), Square.at("e5")));
        assertEquals("e2e4 e7e5", MoveNotation.format(moves));
    }

    @Test
    void reading_and_writing_gives_the_same_text() {
        assertEquals("e2e4 e7e5 g1f3", MoveNotation.format(MoveNotation.parse("e2e4 e7e5 g1f3").moves()));
    }

    @Test
    void an_empty_text_is_a_new_game() {
        assertEquals(Position.starting(), MoveNotation.parse("").position());
    }
}
