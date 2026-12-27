package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameTest {

    @Test
    void a_new_game_starts_at_the_starting_position() {
        assertEquals(Position.starting(), new Game().position());
    }

    @Test
    void legal_moves_are_stored_in_order() {
        Game game = validatedGame().add(move("e2", "e4")).add(move("e7", "e5"));
        assertEquals(List.of(move("e2", "e4"), move("e7", "e5")), game.moves());
    }

    @Test
    void position_applies_all_the_moves() {
        Game game = validatedGame().add(move("e2", "e4")).add(move("e7", "e5")).add(move("g1", "f3"));
        Position position = game.position();
        assertEquals(Optional.of(Piece.WhiteKnight), position.board().pieceAt(Square.at("f3")));
        assertEquals(Color.Black, position.state().side());
    }

    @Test
    void an_illegal_move_is_rejected_and_not_stored() {
        Game game = validatedGame().add(move("e2", "e4"));
        assertThrows(MoveException.class, () -> game.add(move("e4", "e3")));
        assertEquals(1, game.moves().size());
    }

    @Test
    void the_validator_checks_each_move_against_the_current_position() {
        Game game = validatedGame().add(move("e2", "e4"));
        assertThrows(MoveException.class, () -> game.add(move("d2", "d4")));
        game.add(move("d7", "d5")).add(move("e4", "d5"));
        assertEquals(3, game.moves().size());
    }

    @Test
    void iterating_a_game_goes_through_every_position_from_the_start() {
        Game game = validatedGame().add(move("e2", "e4")).add(move("e7", "e5"));
        List<Position> positions = new ArrayList<>();
        for (Position position : game) positions.add(position);
        assertEquals(3, positions.size());
        assertEquals(Position.starting(), positions.get(0));
        assertEquals(game.position(), positions.get(2));
    }

    private static Game validatedGame() {
        return new Game().add(new MoveValidator());
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to));
    }

    @Test
    void captured_pieces_are_the_ones_missing_from_the_board() {
        Game game = validatedGame()
                .add(move("e2", "e4")).add(move("d7", "d5"))
                .add(move("e4", "d5")).add(move("d8", "d5"));
        assertEquals(List.of(Piece.WhitePawn, Piece.BlackPawn), game.position().board().captured());
    }

    @Test
    void no_pieces_are_captured_at_the_start() {
        assertEquals(List.of(), new Game().position().board().captured());
    }
}
